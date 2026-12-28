package com.ringzone.app

enum class ZoneId { HOME, OUTSIDE, WORK, QUIET }

enum class TriggerLogicMode {
    WIFI_OR_GPS,
    WIFI_AND_GPS,
    WIFI_PRIMARY_GPS_FALLBACK
}

data class VolumeProfile(
    val ringtonePercent: Int,
    val notificationPercent: Int,
    val mediaPercent: Int,
    val vibrate: Boolean
)

object ConfigDefaults {
    const val APP_NAME = "RingZone"
    val TRIGGER_MODE = TriggerLogicMode.WIFI_OR_GPS
    const val EXIT_DEBOUNCE_MS = 45000L

    val HOME_SSIDS = setOf("HomeFiber_5G", "HomeFiber_2.4G")
    val WORK_SSIDS = setOf("StudioOffice_Corp")

    const val HOME_GEOFENCE_ENABLED = true
    const val HOME_LAT = 37.774900
    const val HOME_LNG = -122.419400
    const val HOME_RADIUS_METERS = 150.0f

    const val WORK_ZONE_ENABLED = false
    const val WORK_GEOFENCE_ENABLED = true
    const val WORK_LAT = 37.789700
    const val WORK_LNG = -122.401400
    const val WORK_RADIUS_METERS = 120.0f

    val HOME_PROFILE = VolumeProfile(
        ringtonePercent = 35,
        notificationPercent = 30,
        mediaPercent = 50,
        vibrate = true
    )

    val OUTSIDE_PROFILE = VolumeProfile(
        ringtonePercent = 95,
        notificationPercent = 85,
        mediaPercent = 65,
        vibrate = true
    )

    val WORK_PROFILE = VolumeProfile(
        ringtonePercent = 0,
        notificationPercent = 10,
        mediaPercent = 20,
        vibrate = true
    )

    const val QUIET_HOURS_ENABLED = true
    const val QUIET_START = "23:00"
    const val QUIET_END = "07:00"
    const val QUIET_ONLY_AT_HOME = true
    const val QUIET_RINGTONE_PERCENT = 10
    const val QUIET_VIBRATE = false
}
