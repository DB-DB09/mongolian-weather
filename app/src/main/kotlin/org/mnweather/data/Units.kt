package org.mnweather.data

import kotlin.math.roundToInt

/** Temperature unit. Everything is stored in °C; this only changes what is shown. */
enum class TempUnit { CELSIUS, FAHRENHEIT }

/** Wind speed unit. Sources give m/s (or are converted to it); this only changes what is shown. */
enum class WindUnit(val perMs: Double) { MS(1.0), KMH(3.6), MPH(3600 / 1609.344), KNOTS(3600 / 1852.0) }

/** The units the user chose. Data stays metric everywhere; conversion happens only for display. */
data class Units(val temp: TempUnit = TempUnit.CELSIUS, val wind: WindUnit = WindUnit.MS) {
    fun wind(ms: Double): Double = ms * wind.perMs

    fun temp(celsius: Double): Double = if (temp == TempUnit.FAHRENHEIT) celsius * 9 / 5 + 32 else celsius

    /** A whole-degree reading such as "-12°"; the unit itself is chosen in Settings. */
    fun tempText(celsius: Double): String = "${temp(celsius).roundToInt()}°"
}
