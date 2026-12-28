package com.ringzone.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            GeofenceHelper.registerGeofences(context)
            context.startForegroundService(
                Intent(context, VolumeAutomationService::class.java)
            )
        }
    }
}
