package com.ringzone.app

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.os.Build
import java.time.LocalTime
import kotlin.math.roundToInt

object VolumeController {

    fun applyProfile(context: Context, zone: ZoneId, profile: VolumeProfile) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val hasPolicyAccess = notificationManager.isNotificationPolicyAccessGranted

        if (profile.ringtonePercent <= 0) {
            if (hasPolicyAccess) {
                audioManager.ringerMode = if (profile.vibrate) {
                    AudioManager.RINGER_MODE_VIBRATE
                } else {
                    AudioManager.RINGER_MODE_SILENT
                }
            }
        } else {
            if (hasPolicyAccess && audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
                audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
            }
            setStreamPercent(audioManager, AudioManager.STREAM_RING, profile.ringtonePercent)
        }

        setStreamPercent(audioManager, AudioManager.STREAM_NOTIFICATION, profile.notificationPercent)
        setStreamPercent(audioManager, AudioManager.STREAM_MUSIC, profile.mediaPercent)

        val prefs = context.getSharedPreferences("ringzone_state", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("active_zone", zone.name)
            .putInt("active_ringtone_percent", profile.ringtonePercent)
            .putLong("last_updated_ms", System.currentTimeMillis())
            .apply()
    }

    private fun setStreamPercent(audioManager: AudioManager, streamType: Int, percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        val maxVol = audioManager.getStreamMaxVolume(streamType)
        val minVol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            audioManager.getStreamMinVolume(streamType)
        } else {
            0
        }
        val target = (minVol + ((maxVol - minVol) * (clamped / 100f))).roundToInt()
            .coerceIn(minVol, maxVol)

        try {
            audioManager.setStreamVolume(streamType, target, 0)
        } catch (_: SecurityException) {
            // Requires Notification Policy Access when DND is active
        }
    }

    fun isWithinQuietHours(now: LocalTime = LocalTime.now()): Boolean {
        if (!ConfigDefaults.QUIET_HOURS_ENABLED) return false
        val start = LocalTime.parse(ConfigDefaults.QUIET_START)
        val end = LocalTime.parse(ConfigDefaults.QUIET_END)
        return if (start.isBefore(end)) {
            !now.isBefore(start) && now.isBefore(end)
        } else {
            !now.isBefore(start) || now.isBefore(end)
        }
    }
}
