package org.mnweather.ui.map

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import org.mnweather.data.TemperaturePoint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor

/** Temperatures in °C and their colors: violet and blue for frost, green near 10°, red for heat. */
private val Stops: List<Pair<Double, Color>> = listOf(
    -40.0 to Color(0xFF7A57B5),
    -30.0 to Color(0xFF5566C4),
    -20.0 to Color(0xFF4A8AD4),
    -10.0 to Color(0xFF5BB2DC),
    0.0 to Color(0xFF7CC9B4),
    10.0 to Color(0xFF8BC46E),
    20.0 to Color(0xFFE6C84F),
    30.0 to Color(0xFFEE8F3A),
    40.0 to Color(0xFFD9453A),
)

private fun smoothColor(tempC: Double): Color {
    val i = Stops.indexOfLast { it.first <= tempC }.coerceIn(0, Stops.size - 2)
    val (low, high) = Stops[i] to Stops[i + 1]
    return lerp(low.second, high.second, ((tempC - low.first) / (high.first - low.first)).toFloat().coerceIn(0f, 1f))
}

/** How many degrees share a color, so the map reads as a few plain areas instead of a blur. */
private const val BAND = 4

internal const val COLDEST = -40
internal const val WARMEST = 40

/** The bands' colors from [COLDEST] to [WARMEST]. */
internal val TemperatureBands: List<Color> =
    (COLDEST until WARMEST step BAND).map { smoothColor(it + BAND / 2.0) }

internal fun temperatureColor(tempC: Double): Color =
    TemperatureBands[floor((tempC - COLDEST) / BAND).toInt().coerceIn(TemperatureBands.indices)]

/**
 * The temperature at [lat], [lon], judged from every point by how near it is. The softening keeps
 * one point from making a ring of its own.
 */
internal fun temperatureAt(points: List<TemperaturePoint>, lat: Double, lon: Double): Double {
    val narrowing = cos(lat * PI / 180)
    var sum = 0.0
    var weights = 0.0
    for (p in points) {
        val dy = p.lat - lat
        val dx = (p.lon - lon) * narrowing
        val near = dx * dx + dy * dy + SOFTENING
        val weight = 1 / (near * near)
        sum += weight * p.tempC
        weights += weight
    }
    return sum / weights
}

/** In square degrees: about 50 km. */
private const val SOFTENING = 0.2
