package org.mnweather.layers

/**
 * One observation at one spot on the map. Providers fill these from nearby
 * cities/stations; layers render them into the viewport. `value` holds degrees
 * Celsius in the temperature layer and AQI in the air-quality layer, so it is
 * nullable (a station can go dark) and never unit-converted here — display
 * units stay a screen-side concern, like everywhere else in the app.
 */
data class MapPoint(
    val latitude: Double,
    val longitude: Double,
    val value: Double? = null,
    val label: String = "",
)
