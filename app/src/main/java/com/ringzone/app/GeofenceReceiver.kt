package com.ringzone.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

class GeofenceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return

        val transition = event.geofenceTransition
        val ids = event.triggeringGeofences?.map { it.requestId } ?: emptyList()

        val prefs = context.getSharedPreferences("ringzone_state", Context.MODE_PRIVATE)
        val editor = prefs.edit()

        if (ids.contains(GeofenceHelper.HOME_GEOFENCE_ID)) {
            editor.putBoolean(
                "in_home_geofence",
                transition == Geofence.GEOFENCE_TRANSITION_ENTER
            )
        }
        if (ids.contains(GeofenceHelper.WORK_GEOFENCE_ID)) {
            editor.putBoolean(
                "in_work_geofence",
                transition == Geofence.GEOFENCE_TRANSITION_ENTER
            )
        }
        editor.apply()

        val serviceIntent = Intent(context, VolumeAutomationService::class.java).apply {
            action = VolumeAutomationService.ACTION_REEVALUATE
        }
        context.startForegroundService(serviceIntent)
    }
}
