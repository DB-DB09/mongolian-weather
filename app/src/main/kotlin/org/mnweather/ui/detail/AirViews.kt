package org.mnweather.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.geometry.CornerRadius
import org.mnweather.data.Pollutant
import kotlin.math.roundToInt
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
import org.mnweather.ui.AirScale
import org.mnweather.ui.home.AqiStops
import org.mnweather.ui.index
import org.mnweather.ui.level
import org.mnweather.ui.scale
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.text.sideways
import org.mnweather.ui.text.downwardScript
import kotlin.math.cos
import kotlin.math.sin

/** The air chart style chosen in Settings, provided by MainActivity. */
val LocalAirChart = androidx.compose.runtime.staticCompositionLocalOf { org.mnweather.data.AirChartStyle.LINE }

/**
 * Air quality at a glance, as Breezy Weather shows it: a 270° arc divided into the coloured bands, filled up
 * to the present index in its band's colour, with the number in the middle. The level and what to do follow.
 */
@Composable
internal fun AqiGauge(air: AirQuality) {
    val s = LocalStrings.current
    DetailCard {
        val gauge: @Composable () -> Unit = { Gauge(air.index, air.scale, Modifier.size(220.dp)) }
        if (sideways()) gauge() else Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { gauge() }
        ScriptText(air.scale.names(s)[air.level], style = MaterialTheme.typography.titleLarge, color = AqiStops[air.level])
        // The advice is the US EPA's, so it always goes by the US AQI.
        ScriptText(s.aqiAdvice[aqiLevel(air.usAqi)], style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Gauge(aqi: Int, scale: AirScale, modifier: Modifier) {
    val s = LocalStrings.current
    val level = scale.level(aqi)
    // Anything above the last limit fills the gauge.
    val top = scale.limits.last().toDouble()
    val measurer = rememberTextMeasurer()
    val numberStyle = MaterialTheme.typography.displayMedium.copy(color = MaterialTheme.colorScheme.onSurface)
    val unitStyle = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val endStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val surface = MaterialTheme.colorScheme.surface
    Canvas(modifier.semantics { contentDescription = "${scale.label} $aqi · ${scale.names(s)[level]}" }) {
        val width = 18.dp.toPx()
        val inset = width / 2 + 2.dp.toPx()
        val box = Size(size.width - 2 * inset, size.height - 2 * inset)
        val topLeft = Offset(inset, inset)
        val start = 135f
        val sweep = 270f
        fun angle(value: Double) = start + sweep * (value.coerceIn(0.0, top) / top).toFloat()

        // The bands, faint, with a hair's gap between them.
        scale.limits.zipWithNext().forEachIndexed { i, (lo, hi) ->
            val a = angle(lo.toDouble()) + if (i == 0) 0f else 1f
            drawArc(AqiStops[i].copy(alpha = 0.28f), a, angle(hi.toDouble()) - a, false, topLeft, box, style = Stroke(width))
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
        val unit = measurer.measure(scale.label, unitStyle)
        drawText(unit, topLeft = Offset(c.x - unit.size.width / 2, c.y + number.size.height / 2 - 4.dp.toPx()))
        // The ends of the scale, under the arc's two ends.
        val low = measurer.measure("0", endStyle)
        val high = measurer.measure("${top.toInt()}+", endStyle)
        val endY = c.y + r * sin(Math.toRadians(start.toDouble())).toFloat() + width
        drawText(low, topLeft = Offset(c.x - r * 0.72f - low.size.width / 2, endY))
        drawText(high, topLeft = Offset(c.x + r * 0.72f - high.size.width / 2, endY))
    }
}

/**
 * Each pollutant the source gives, as Breezy Weather lists them: its symbol and name, the amount now, and a bar
 * against the WHO guideline. The bar's track is four times the guideline, with a tick at the guideline itself;
 * its colour follows how many times over the guideline the amount is ([Pollutant.band]).
 */
@Composable
internal fun PollutantsCard(air: AirQuality) {
    val s = LocalStrings.current
    val present = Pollutant.entries.mapNotNull { p -> p.amountIn(air)?.let { p to it } }
    if (present.isEmpty()) return
    DetailCard(s.pollutants) {
        present.forEach { (p, amount) ->
            if (sideways()) PollutantColumn(p, amount, s.pollutantNames[p.ordinal]) else PollutantRow(p, amount, s.pollutantNames[p.ordinal])
        }
        ScriptText(s.pollutantsNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** "2.1 × WHO guideline", with one decimal below 10 and none above. */
private fun timesText(ratio: Double, s: org.mnweather.i18n.Strings): String = ratioText(ratio) + s.whoTimes

private fun ratioText(ratio: Double): String =
    if (ratio < 10) "%.1f".format(java.util.Locale.ROOT, ratio) else "%.0f".format(java.util.Locale.ROOT, ratio)

private fun amountText(ugm3: Double): String = "${ugm3.roundToInt()} µg/m³"

@Composable
private fun PollutantRow(p: Pollutant, amount: Double, name: String) {
    val s = LocalStrings.current
    val ratio = p.ratio(amount)
    if (downwardScript()) {
        // Vertical script down the page: the name stands upright beside the bar, and the ratio stays short
        // ("0.8 × WHO"; the note under the list says what it means), so a row isn't stretched by vertical text.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ScriptText(name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    Text(p.symbol, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(amountText(amount), style = MaterialTheme.typography.bodyMedium)
                }
                GuidelineBar(ratio, Modifier.fillMaxWidth().height(10.dp), horizontal = true)
                Text(ratioText(ratio) + " × WHO", style = MaterialTheme.typography.labelSmall, color = AqiStops[Pollutant.band(ratio)])
            }
        }
        return
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(p.symbol, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.width(8.dp))
            ScriptText(
                name,
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(amountText(amount), style = MaterialTheme.typography.bodyMedium)
        }
        GuidelineBar(ratio, Modifier.fillMaxWidth().height(10.dp), horizontal = true)
        ScriptText(timesText(ratio, s), style = MaterialTheme.typography.labelSmall, color = AqiStops[Pollutant.band(ratio)])
    }
}

/** Sideways the page runs left to right, so each pollutant is a column with an upright bar. */
@Composable
private fun PollutantColumn(p: Pollutant, amount: Double, name: String) {
    val s = LocalStrings.current
    val ratio = p.ratio(amount)
    Column(
        Modifier.fillMaxHeight().width(72.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(p.symbol, style = MaterialTheme.typography.titleMedium)
        Text(amountText(amount), style = MaterialTheme.typography.labelSmall)
        GuidelineBar(ratio, Modifier.width(10.dp).weight(1f), horizontal = false)
        ScriptText(timesText(ratio, s), style = MaterialTheme.typography.labelSmall, color = AqiStops[Pollutant.band(ratio)])
        ScriptText(name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Track up to four times the guideline, filled to the amount, with a tick at the guideline. */
@Composable
private fun GuidelineBar(ratio: Double, modifier: Modifier, horizontal: Boolean) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val tick = MaterialTheme.colorScheme.onSurface
    val fill = AqiStops[Pollutant.band(ratio)]
    Canvas(modifier) {
        val thick = if (horizontal) size.height else size.width
        val long = if (horizontal) size.width else size.height
        val corner = CornerRadius(thick / 2)
        drawRoundRect(track, cornerRadius = corner)
        val filled = (long * (ratio / 4).coerceIn(0.0, 1.0).toFloat()).coerceAtLeast(thick)
        if (horizontal) {
            drawRoundRect(fill, size = Size(filled, thick), cornerRadius = corner)
            val x = long / 4
            drawLine(tick, Offset(x, -3.dp.toPx()), Offset(x, thick + 3.dp.toPx()), 2.dp.toPx())
        } else {
            drawRoundRect(fill, topLeft = Offset(0f, long - filled), size = Size(thick, filled), cornerRadius = corner)
            val y = long - long / 4
            drawLine(tick, Offset(-3.dp.toPx(), y), Offset(thick + 3.dp.toPx(), y), 2.dp.toPx())
        }
    }
}
