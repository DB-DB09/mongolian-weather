package org.mnweather.data

import kotlin.math.roundToInt

/**
 * Converting between air quality indexes and concentrations, for sources that don't give the
 * US AQI the app shows. Only fine and coarse particles are used: they are what drives the
 * index in Mongolia, and the other pollutants' US AQI needs averaging periods the sources
 * don't report.
 */
object Aqi {
    private val usLevels = listOf(0, 50, 100, 150, 200, 300, 500)

    /** US EPA PM2.5 breakpoints (µg/m³, 24-hour) as revised in 2024. */
    private val usPm25 = listOf(0.0, 9.0, 35.4, 55.4, 125.4, 225.4, 325.4)

    /** US EPA PM10 breakpoints (µg/m³, 24-hour). */
    private val usPm10 = listOf(0.0, 54.0, 154.0, 254.0, 354.0, 424.0, 604.0)

    fun usFromPm25(ugm3: Double): Int = usIndex(ugm3, usPm25)

    fun usFromPm10(ugm3: Double): Int = usIndex(ugm3, usPm10)

    /** The worst of the particle indexes, or null when neither is known. */
    fun usFrom(pm25: Double?, pm10: Double?): Int? =
        listOfNotNull(pm25?.let(::usFromPm25), pm10?.let(::usFromPm10)).maxOrNull()

    /** Linear between breakpoints, as the EPA does; above the top breakpoint the last segment is extended. */
    private fun usIndex(c: Double, breakpoints: List<Double>): Int {
        if (c <= 0) return 0
        val i = (1 until breakpoints.size).firstOrNull { c <= breakpoints[it] } ?: (breakpoints.size - 1)
        val (cLo, cHi) = breakpoints[i - 1] to breakpoints[i]
        val (iLo, iHi) = usLevels[i - 1] to usLevels[i]
        return (iLo + (c - cLo) / (cHi - cLo) * (iHi - iLo)).roundToInt().coerceAtLeast(0)
    }

    private val mnLevels = listOf(0.0, 50.0, 100.0, 200.0, 300.0, 400.0, 500.0)

    /** Mongolia's index breakpoints (agaar.mn, as used by Breezy Weather's NAMEM source), µg/m³. */
    private val mnPm25 = listOf(0.0, 35.0, 50.0, 150.0, 250.0, 350.0, 500.0)
    private val mnPm10 = listOf(0.0, 50.0, 100.0, 300.0, 420.0, 500.0, 600.0)

    fun pm25FromMongolian(index: Double): Double? = concentration(index, mnPm25)

    fun pm10FromMongolian(index: Double): Double? = concentration(index, mnPm10)

    private fun concentration(index: Double, breakpoints: List<Double>): Double? {
        if (index < 0) return null
        if (index == 0.0) return 0.0
        val i = (1 until mnLevels.size).firstOrNull { index <= mnLevels[it] } ?: (mnLevels.size - 1)
        val (iLo, iHi) = mnLevels[i - 1] to mnLevels[i]
        return breakpoints[i - 1] + (index - iLo) / (iHi - iLo) * (breakpoints[i] - breakpoints[i - 1])
    }
}
