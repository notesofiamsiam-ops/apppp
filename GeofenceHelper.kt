package com.ringzone.app

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices

object GeofenceHelper {
    const val HOME_GEOFENCE_ID = "HOME_ZONE"
    const val WORK_GEOFENCE_ID = "WORK_ZONE"

    fun registerGeofences(context: Context) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted) return

        val geofences = mutableListOf<Geofence>()

        if (ConfigDefaults.HOME_GEOFENCE_ENABLED) {
            geofences.add(
                Geofence.Builder()
                    .setRequestId(HOME_GEOFENCE_ID)
                    .setCircularRegion(
                        ConfigDefaults.HOME_LAT,
                        ConfigDefaults.HOME_LNG,
                        ConfigDefaults.HOME_RADIUS_METERS
                    )
                    .setExpirationDuration(Geofence.NEVER_EXPIRE)
                    .setTransitionTypes(
                        Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT
                    )
                    .build()
            )
        }

        if (ConfigDefaults.WORK_ZONE_ENABLED && ConfigDefaults.WORK_GEOFENCE_ENABLED) {
            geofences.add(
                Geofence.Builder()
                    .setRequestId(WORK_GEOFENCE_ID)
                    .setCircularRegion(
                        ConfigDefaults.WORK_LAT,
                        ConfigDefaults.WORK_LNG,
                        ConfigDefaults.WORK_RADIUS_METERS
                    )
                    .setExpirationDuration(Geofence.NEVER_EXPIRE)
                    .setTransitionTypes(
                        Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT
                    )
                    .build()
            )
        }

        if (geofences.isEmpty()) return

        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofences(geofences)
            .build()

        val client = LocationServices.getGeofencingClient(context)
        client.addGeofences(request, geofencePendingIntent(context))
    }

    private fun geofencePendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, GeofenceReceiver::class.java)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getBroadcast(context, 1001, intent, flags)
    }
}
