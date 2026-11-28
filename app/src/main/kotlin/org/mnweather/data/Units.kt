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

/** Visibility unit: kilometres or miles (1 mile = 1.609344 km). */
enum class DistanceUnit(val perKm: Double) { KM(1.0), MI(1 / 1.609344) }

/** Precipitation unit: millimetres or inches (1 inch = 25.4 mm), with the decimals each needs. */
enum class PrecipUnit(val perMm: Double, val decimals: Int) { MM(1.0, 1), IN(1 / 25.4, 2) }

/** The units the user chose. Data stays metric everywhere; conversion happens only for display. */
data class Units(
    val temp: TempUnit = TempUnit.CELSIUS,
    val wind: WindUnit = WindUnit.MS,
    val pressure: PressureUnit = PressureUnit.HPA,
    val distance: DistanceUnit = DistanceUnit.KM,
    val precip: PrecipUnit = PrecipUnit.MM,
) {
    fun distance(km: Double): Double = km * distance.perKm

    /** Whole numbers from 10 up; one decimal below, so fog reads "0.3", not "0". */
    fun distanceNumber(km: Double): String {
        val v = distance(km)
        return if (v >= 10) v.roundToInt().toString() else "%.1f".format(java.util.Locale.ROOT, v)
    }

    fun precipNumber(mm: Double): String = "%.${precip.decimals}f".format(java.util.Locale.ROOT, mm * precip.perMm)

    companion object {
        /** Mongolia's own units, and the app's defaults. */
        val METRIC = Units()

        /** The US customary set. */
        val IMPERIAL = Units(TempUnit.FAHRENHEIT, WindUnit.MPH, PressureUnit.INHG, DistanceUnit.MI, PrecipUnit.IN)
    }

    fun wind(ms: Double): Double = ms * wind.perMs

    fun pressure(hpa: Double): Double = hpa * pressure.perHpa

    /** The number only, such as "1021", "766" or "30.15"; the label comes from the strings. */
    fun pressureNumber(hpa: Double): String =
        if (pressure.decimals == 0) pressure(hpa).roundToInt().toString() else "%.${pressure.decimals}f".format(java.util.Locale.ROOT, pressure(hpa))

    fun temp(celsius: Double): Double = if (temp == TempUnit.FAHRENHEIT) celsius * 9 / 5 + 32 else celsius

    /** A whole-degree reading such as "-12°"; the unit itself is chosen in Settings. */
    fun tempText(celsius: Double): String = "${temp(celsius).roundToInt()}°"
}
