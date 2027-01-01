package org.mnweather.ui

import org.mnweather.data.AirQuality
import org.mnweather.data.agaarLevel
import org.mnweather.i18n.Strings
import org.mnweather.i18n.aqiLevel

/**
 * The scale an air quality number is on: the US AQI, or agaar.mn's own index when the number is
 * agaar.mn's. Both have six levels and share their colors, but not their limits or names.
 */
internal enum class AirScale(
    /** Shown under the number. */
    val label: String,
    /** Where each level starts, up to where a gauge ends. */
    val limits: List<Int>,
    val ranges: List<String>,
) {
    US("US AQI", listOf(0, 50, 100, 150, 200, 300), listOf("0–50", "51–100", "101–150", "151–200", "201–300", "301+")),
    AGAAR("agaar.mn", listOf(0, 50, 100, 200, 300, 400, 500), listOf("0–50", "51–100", "101–200", "201–300", "301–400", "401+"));

    fun level(index: Int): Int = if (this == US) aqiLevel(index) else agaarLevel(index)

    fun names(s: Strings): List<String> = if (this == US) s.aqiLevels else s.agaarLevels

    /** How far along a bar of evenly spaced level colors the index is, 0 to 1. */
    fun fraction(index: Int): Float {
        if (this == US) return (index / 350f).coerceAtMost(1f)
        val level = level(index)
        val (low, high) = limits[level] to limits[level + 1]
        return (level + ((index - low) / (high - low).toFloat()).coerceAtMost(1f)) / 6
    }
}

internal val AirQuality.scale: AirScale get() = if (agaarIndex != null) AirScale.AGAAR else AirScale.US

/** The number to show, on [scale]. */
internal val AirQuality.index: Int get() = agaarIndex ?: usAqi

internal val AirQuality.level: Int get() = scale.level(index)
