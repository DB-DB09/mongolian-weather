package org.mnweather.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import org.mnweather.data.AirQuality
import org.mnweather.i18n.LocalStrings
import org.mnweather.i18n.aqiLevel
import org.mnweather.ui.home.AqiStops
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.text.sideways
import kotlin.math.cos
import kotlin.math.sin

/** The gauge runs from 0 to this; anything higher fills it. 301+ is "hazardous" on the US scale. */
private const val GAUGE_TOP = 300.0

/** The US AQI bands the arc is divided into, as on the scale card below it. */
private val GaugeBands = listOf(0.0 to 50.0, 50.0 to 100.0, 100.0 to 150.0, 150.0 to 200.0, 200.0 to 300.0)

/**
 * Air quality at a glance, as Breezy Weather shows it: a 270° arc divided into the coloured bands, filled up
 * to the present index in its band's colour, with the number in the middle. The level and what to do follow.
 */
@Composable
internal fun AqiGauge(air: AirQuality) {
    val s = LocalStrings.current
    val level = aqiLevel(air.usAqi)
    DetailCard {
        val gauge: @Composable () -> Unit = { Gauge(air.usAqi, Modifier.size(220.dp)) }
        if (sideways()) gauge() else Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { gauge() }
        ScriptText(s.aqiLevels[level], style = MaterialTheme.typography.titleLarge, color = AqiStops[level])
        ScriptText(s.aqiAdvice[level], style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Gauge(aqi: Int, modifier: Modifier) {
    val s = LocalStrings.current
    val level = aqiLevel(aqi)
    val measurer = rememberTextMeasurer()
    val numberStyle = MaterialTheme.typography.displayMedium.copy(color = MaterialTheme.colorScheme.onSurface)
    val unitStyle = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val endStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val surface = MaterialTheme.colorScheme.surface
    Canvas(modifier.semantics { contentDescription = "US AQI $aqi · ${s.aqiLevels[level]}" }) {
        val width = 18.dp.toPx()
        val inset = width / 2 + 2.dp.toPx()
        val box = Size(size.width - 2 * inset, size.height - 2 * inset)
        val topLeft = Offset(inset, inset)
        val start = 135f
        val sweep = 270f
        fun angle(value: Double) = start + sweep * (value.coerceIn(0.0, GAUGE_TOP) / GAUGE_TOP).toFloat()

        // The bands, faint, with a hair's gap between them.
        GaugeBands.forEachIndexed { i, (lo, hi) ->
            val a = angle(lo) + if (i == 0) 0f else 1f
            drawArc(AqiStops[i].copy(alpha = 0.28f), a, angle(hi) - a, false, topLeft, box, style = Stroke(width))
        }
        // The present value, in its band's colour.
        val end = angle(aqi.toDouble())
        drawArc(AqiStops[level], start, (end - start).coerceAtLeast(0.5f), false, topLeft, box, style = Stroke(width, cap = StrokeCap.Round))
        // A marker where it stops.
        val r = box.width / 2
        val c = Offset(size.width / 2, size.height / 2)
        val rad = Math.toRadians(end.toDouble())
        val tip = Offset(c.x + r * cos(rad).toFloat(), c.y + r * sin(rad).toFloat())
        drawCircle(surface, width * 0.42f, tip)
        drawCircle(AqiStops[level], width * 0.28f, tip)

        // The number, and the scale it is on.
        val number = measurer.measure(aqi.toString(), numberStyle)
        drawText(number, topLeft = Offset(c.x - number.size.width / 2, c.y - number.size.height / 2 - 6.dp.toPx()))
        val unit = measurer.measure("US AQI", unitStyle)
        drawText(unit, topLeft = Offset(c.x - unit.size.width / 2, c.y + number.size.height / 2 - 4.dp.toPx()))
        // The ends of the scale, under the arc's two ends.
        val low = measurer.measure("0", endStyle)
        val high = measurer.measure("${GAUGE_TOP.toInt()}+", endStyle)
        val endY = c.y + r * sin(Math.toRadians(start.toDouble())).toFloat() + width
        drawText(low, topLeft = Offset(c.x - r * 0.72f - low.size.width / 2, endY))
        drawText(high, topLeft = Offset(c.x + r * 0.72f - high.size.width / 2, endY))
    }
}
