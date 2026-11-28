package org.mnweather.data

import kotlin.math.roundToInt

/** Temperature unit. Everything is stored in °C; this only changes what is shown. */
enum class TempUnit { CELSIUS, FAHRENHEIT }

/** Wind speed unit. Sources give m/s (or are converted to it); this only changes what is shown. */
enum class WindUnit(val perMs: Double) { MS(1.0), KMH(3.6), MPH(3600 / 1609.344), KNOTS(3600 / 1852.0) }

/** Pressure unit, with how many of it make one hectopascal and how many decimals it needs. */
enum class PressureUnit(val perHpa: Double, val decimals: Int) {
    HPA(1.0, 0),
    /** Millimetres of mercury: 1 hPa = 0.750062 mmHg. */
    MMHG(0.750062, 0),
    /** Inches of mercury: 1 hPa = 0.0295300 inHg; a day's change is a few hundredths. */
    INHG(0.0295300, 2),
}

/** The units the user chose. Data stays metric everywhere; conversion happens only for display. */
data class Units(
    val temp: TempUnit = TempUnit.CELSIUS,
    val wind: WindUnit = WindUnit.MS,
    val pressure: PressureUnit = PressureUnit.HPA,
) {
    fun wind(ms: Double): Double = ms * wind.perMs

    fun pressure(hpa: Double): Double = hpa * pressure.perHpa

    /** The number only, such as "1021", "766" or "30.15"; the label comes from the strings. */
    fun pressureNumber(hpa: Double): String =
        if (pressure.decimals == 0) pressure(hpa).roundToInt().toString() else "%.${pressure.decimals}f".format(java.util.Locale.ROOT, pressure(hpa))

    fun temp(celsius: Double): Double = if (temp == TempUnit.FAHRENHEIT) celsius * 9 / 5 + 32 else celsius

    /** A whole-degree reading such as "-12°"; the unit itself is chosen in Settings. */
    fun tempText(celsius: Double): String = "${temp(celsius).roundToInt()}°"
}
