package com.ringzone.app

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                RingZoneDashboard()
            }
        }
    }
}

@Composable
fun RingZoneDashboard() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("ringzone_state", Context.MODE_PRIVATE) }
    var activeZone by remember { mutableStateOf(prefs.getString("active_zone", "OUTSIDE") ?: "OUTSIDE") }
    var ringPercent by remember { mutableIntStateOf(prefs.getInt("active_ringtone_percent", ConfigDefaults.OUTSIDE_PROFILE.ringtonePercent)) }
    var currentSsid by remember { mutableStateOf(prefs.getString("connected_ssid", "") ?: "") }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        GeofenceHelper.registerGeofences(context)
        context.startForegroundService(Intent(context, VolumeAutomationService::class.java))
    }

    val backgroundLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        GeofenceHelper.registerGeofences(context)
    }

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val hasDndPolicy = notificationManager.isNotificationPolicyAccessGranted

    val hasFineLocation = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(ConfigDefaults.APP_NAME, style = MaterialTheme.typography.headlineMedium)

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Active Zone: $activeZone", style = MaterialTheme.typography.titleMedium)
                    Text("Ringtone Volume: $ringPercent%", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        if (currentSsid.isBlank()) "Wi-Fi: Not on tracked network" else "Wi-Fi: $currentSsid",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (!hasFineLocation) {
                Button(
                    onClick = {
                        val perms = mutableListOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            perms.add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        permissionLauncher.launch(perms.toTypedArray())
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Grant Location & Notification Permissions")
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_BACKGROUND_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Button(
                    onClick = { backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Allow Background Location (All the time)")
                }
            }

            if (!hasDndPolicy) {
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Grant Do Not Disturb / Ringer Policy Access")
                }
            }

            Button(
                onClick = {
                    context.startForegroundService(Intent(context, VolumeAutomationService::class.java))
                    activeZone = prefs.getString("active_zone", activeZone) ?: activeZone
                    ringPercent = prefs.getInt("active_ringtone_percent", ringPercent)
                    currentSsid = prefs.getString("connected_ssid", "") ?: ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start / Refresh Automation Service")
            }
        }
    }
}
