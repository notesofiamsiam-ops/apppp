package com.ringzone.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat

class VolumeAutomationService : Service() {

    companion object {
        const val CHANNEL_ID = "ringzone_monitor"
        const val NOTIF_ID = 401
        const val ACTION_REEVALUATE = "com.ringzone.ACTION_REEVALUATE"
    }

    private lateinit var wifiMonitor: WifiMonitor
    private val handler = Handler(Looper.getMainLooper())
    private var currentSsid: String? = null
    private var pendingOutsideRunnable: Runnable? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIF_ID, buildNotification("Monitoring Wi-Fi and location"))

        GeofenceHelper.registerGeofences(this)

        wifiMonitor = WifiMonitor(this) { ssid ->
            currentSsid = ssid
            val prefs = getSharedPreferences("ringzone_state", Context.MODE_PRIVATE)
            prefs.edit().putString("connected_ssid", ssid ?: "").apply()
            evaluateAndApply()
        }
        wifiMonitor.start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        evaluateAndApply()
        return START_STICKY
    }

    override fun onDestroy() {
        pendingOutsideRunnable?.let { handler.removeCallbacks(it) }
        wifiMonitor.stop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun evaluateAndApply() {
        val prefs = getSharedPreferences("ringzone_state", Context.MODE_PRIVATE)
        val inHomeGps = prefs.getBoolean("in_home_geofence", false)
        val inWorkGps = prefs.getBoolean("in_work_geofence", false)

        val ssidNormalized = currentSsid?.trim()?.lowercase()
        val onHomeWifi = ssidNormalized != null &&
            ConfigDefaults.HOME_SSIDS.any { it.lowercase() == ssidNormalized }
        val onWorkWifi = ConfigDefaults.WORK_ZONE_ENABLED &&
            ssidNormalized != null &&
            ConfigDefaults.WORK_SSIDS.any { it.lowercase() == ssidNormalized }

        val isHome = when (ConfigDefaults.TRIGGER_MODE) {
            TriggerLogicMode.WIFI_OR_GPS -> onHomeWifi || (ConfigDefaults.HOME_GEOFENCE_ENABLED && inHomeGps)
            TriggerLogicMode.WIFI_AND_GPS -> onHomeWifi && (!ConfigDefaults.HOME_GEOFENCE_ENABLED || inHomeGps)
            TriggerLogicMode.WIFI_PRIMARY_GPS_FALLBACK -> onHomeWifi || inHomeGps
        }

        val isWork = ConfigDefaults.WORK_ZONE_ENABLED && !isHome && (onWorkWifi || inWorkGps)

        if (VolumeController.isWithinQuietHours() && (!ConfigDefaults.QUIET_ONLY_AT_HOME || isHome)) {
            cancelPendingOutside()
            val quietProfile = VolumeProfile(
                ringtonePercent = ConfigDefaults.QUIET_RINGTONE_PERCENT,
                notificationPercent = ConfigDefaults.QUIET_RINGTONE_PERCENT,
                mediaPercent = ConfigDefaults.HOME_PROFILE.mediaPercent,
                vibrate = ConfigDefaults.QUIET_VIBRATE
            )
            VolumeController.applyProfile(this, ZoneId.QUIET, quietProfile)
            updateNotification("Quiet Hours · Ringtone ${ConfigDefaults.QUIET_RINGTONE_PERCENT}%")
            return
        }

        if (isHome) {
            cancelPendingOutside()
            VolumeController.applyProfile(this, ZoneId.HOME, ConfigDefaults.HOME_PROFILE)
            updateNotification("Home Zone · Ringtone ${ConfigDefaults.HOME_PROFILE.ringtonePercent}%")
            return
        }

        if (isWork) {
            cancelPendingOutside()
            VolumeController.applyProfile(this, ZoneId.WORK, ConfigDefaults.WORK_PROFILE)
            updateNotification("Work Zone · Ringtone ${ConfigDefaults.WORK_PROFILE.ringtonePercent}%")
            return
        }

        // Debounce transition to loud Outside profile
        if (pendingOutsideRunnable == null) {
            val runnable = Runnable {
                pendingOutsideRunnable = null
                VolumeController.applyProfile(this, ZoneId.OUTSIDE, ConfigDefaults.OUTSIDE_PROFILE)
                updateNotification("Outside Zone · Ringtone ${ConfigDefaults.OUTSIDE_PROFILE.ringtonePercent}%")
            }
            pendingOutsideRunnable = runnable
            handler.postDelayed(runnable, ConfigDefaults.EXIT_DEBOUNCE_MS)
        }
    }

    private fun cancelPendingOutside() {
        pendingOutsideRunnable?.let {
            handler.removeCallbacks(it)
            pendingOutsideRunnable = null
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Ringtone Automation",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun updateNotification(text: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIF_ID, buildNotification(text))
    }

    private fun buildNotification(content: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(ConfigDefaults.APP_NAME)
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setOngoing(true)
            .build()
    }
}
