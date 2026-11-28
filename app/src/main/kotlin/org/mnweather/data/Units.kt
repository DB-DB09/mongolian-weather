package org.mnweather.data

import kotlin.math.roundToInt

/** Temperature unit. Everything is stored in °C; this only changes what is shown. */
enum class TempUnit { CELSIUS, FAHRENHEIT }

/** The units the user chose. Data stays metric everywhere; conversion happens only for display. */
data class Units(val temp: TempUnit = TempUnit.CELSIUS) {
    fun temp(celsius: Double): Double = if (temp == TempUnit.FAHRENHEIT) celsius * 9 / 5 + 32 else celsius

    /** A whole-degree reading such as "-12°"; the unit itself is chosen in Settings. */
    fun tempText(celsius: Double): String = "${temp(celsius).roundToInt()}°"
}
