package org.mnweather.ui.detail

import org.mnweather.ui.text.sideways
import org.mnweather.ui.text.SharedHeightLabel
import org.mnweather.ui.text.rememberSharedHeight
import org.mnweather.ui.precipText
import org.mnweather.ui.windText
import org.mnweather.ui.LocalUnits
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import org.mnweather.data.Day
import org.mnweather.data.Hour
import org.mnweather.data.hoursOn
import org.mnweather.ui.home.HourCells
import java.time.Instant
import org.mnweather.data.WeatherData
import org.mnweather.data.trimmedTo
import org.mnweather.data.zone
import org.mnweather.i18n.LocalStrings
import org.mnweather.i18n.Topic
import org.mnweather.i18n.compassIndex
import org.mnweather.i18n.uvLevel
import org.mnweather.ui.home.UvStops
import org.mnweather.ui.scene.ConditionIcon
import org.mnweather.ui.settings.ScreenFrame
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.theme.LocalDesign
import java.time.ZoneId
import kotlin.math.roundToInt

/**
 * The days ahead, as Breezy Weather's daily page: a trend of highs and lows across the week,
 * and everything known about the selected day.
 */
@Composable
fun WeekScreen(weather: WeatherData?, selected: Int, onSelect: (Int) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    var about by rememberSaveable { mutableStateOf<Topic?>(null) }
    BackHandler(about != null) { about = null }
    about?.let { topic ->
        ScreenFrame("${s.about} · ${topic.title(s)}", onBack = { about = null }) { AboutPage(topic) }
        return
    }
    ScreenFrame(s.daily, onBack) {
        val w = weather?.trimmedTo(System.currentTimeMillis()) ?: return@ScreenFrame
        if (w.daily.isEmpty()) return@ScreenFrame
        val index = selected.coerceIn(w.daily.indices)
        val zone = w.zone()
        DetailLayout {
            DetailCard { WeekTrend(w.daily, zone, index, onSelect) }
            val day = w.daily[index]
            DayDetails(day, zone, w.hoursOn(Instant.ofEpochSecond(day.epochSec).atZone(zone).toLocalDate()))
            AboutLink(s.precipitation) { about = Topic.PRECIPITATION }
            AboutLink(s.coldAndHeat) { about = Topic.COLD_HEAT }
        }
    }
}

/** One column per day: name, icon, the high and low joined day to day, and the chance of precipitation. */
@Composable
private fun WeekTrend(days: List<Day>, zone: ZoneId, selected: Int, onSelect: (Int) -> Unit) {
    val s = LocalStrings.current
    val units = LocalUnits.current
    val lo = days.minOf { it.minC }
    val hi = days.maxOf { it.maxC }
    val span = (hi - lo).takeIf { it > 0 } ?: 1.0
    val high = MaterialTheme.colorScheme.primary
    val low = MaterialTheme.colorScheme.onSurfaceVariant
    val measurer = rememberTextMeasurer()
    val valueStyle = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurface)
    val chosen = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    val shape = LocalDesign.current.option
    val nameHeight = rememberSharedHeight()
    val row: @Composable () -> Unit = {
        days.forEachIndexed { i, d ->
            Column(
                Modifier
                    .width(64.dp)
                    .clip(shape)
                    .background(if (i == selected) chosen else Color.Transparent)
                    .clickable { onSelect(i) }
                    .semantics {
                        role = Role.Tab
                        this.selected = i == selected
                    }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SharedHeightLabel(nameHeight) {
                    ScriptText(shortDayName(d.epochSec, zone, s), style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                Spacer(Modifier.height(6.dp))
                ConditionIcon(d.condition, true, Modifier.size(30.dp))
                Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                    val top = 22.dp.toPx()
                    val bottom = size.height - 22.dp.toPx()
                    fun y(t: Double) = bottom - ((t - lo) / span).toFloat() * (bottom - top)
                    val mid = size.width / 2
                    fun line(color: Color, value: (Day) -> Double) {
                        val here = Offset(mid, y(value(d)))
                        days.getOrNull(i - 1)?.let { drawLine(color, Offset(0f, (here.y + y(value(it))) / 2), here, 2.dp.toPx(), StrokeCap.Round) }
                        days.getOrNull(i + 1)?.let { drawLine(color, here, Offset(size.width, (here.y + y(value(it))) / 2), 2.dp.toPx(), StrokeCap.Round) }
                        drawCircle(color, 3.5.dp.toPx(), here)
                    }
                    line(high) { it.maxC }
                    line(low) { it.minC }
                    val hiText = measurer.measure(units.tempText(d.maxC), valueStyle)
                    drawText(hiText, topLeft = Offset(mid - hiText.size.width / 2, y(d.maxC) - hiText.size.height - 4.dp.toPx()))
                    val loText = measurer.measure(units.tempText(d.minC), valueStyle.copy(color = low))
                    drawText(loText, topLeft = Offset(mid - loText.size.width / 2, y(d.minC) + 4.dp.toPx()))
                }
                Text(
                    d.precipPct?.takeIf { it > 0 }?.let { "$it%" } ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF6FB3F2),
                )
            }
        }
    }
    // Vertical script scrolls the whole page sideways, so the trend doesn't scroll on its own there.
    if (sideways()) {
        Row { row() }
    } else {
        val scroll = rememberScrollState()
        val density = LocalDensity.current
        // Keep the selected day in view, including when the page opens on a later day.
        LaunchedEffect(selected) {
            val columnPx = with(density) { 64.dp.toPx() }
            scroll.animateScrollTo(((selected - 1) * columnPx).toInt().coerceAtLeast(0))
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(scroll)) { row() }
    }
}

/** English day names are cut to three letters to fit a column; Mongolian ones already fit. */
private fun shortDayName(epochSec: Long, zone: ZoneId, s: org.mnweather.i18n.Strings): String =
    dayName(epochSec, zone, s).let { if (s.lang == org.mnweather.data.AppLang.ENGLISH && it != s.today) it.take(3) else it }

@Composable
private fun DayDetails(d: Day, zone: ZoneId, hours: List<Hour>) {
    val s = LocalStrings.current
    val units = LocalUnits.current
    Summary(
        "${units.tempText(d.maxC)} / ${units.tempText(d.minC)}",
        "${dayName(d.epochSec, zone, s)} · ${s.conditions.getValue(d.condition)}",
        null,
    )
    // That day hour by hour, as on the home screen. Hidden past the last forecast hour.
    if (hours.isNotEmpty()) {
        DetailCard(s.hourly) {
            // Sideways the whole page scrolls, so the hours sit in one row without their own scrolling.
            if (sideways()) {
                Row { HourCells(hours, zone) }
            } else {
                Row(Modifier.horizontalScroll(rememberScrollState())) { HourCells(hours, zone) }
            }
        }
    }
    DetailCard {
        if (d.feelsMaxC != null && d.feelsMinC != null) {
            InfoRow(s.feelsLike, "${units.tempText(d.feelsMaxC)} / ${units.tempText(d.feelsMinC)}")
        }
        d.precipPct?.let { InfoRow(s.precipChance, "$it%") }
        d.precipMm?.let { InfoRow(s.precipitation, units.precipText(it, s)) }
        d.windMaxMs?.let { wind ->
            val direction = d.windFromDeg?.let { " · ${s.compass[compassIndex(it)]}" }.orEmpty()
            InfoRow(s.wind, "${units.windText(wind, s)}$direction")
        }
        d.uvMax?.let { uv -> InfoRow(s.uv, "${uv.roundToInt()} · ${s.uvLevels[uvLevel(uv)]}", dot = UvStops[uvLevel(uv)]) }
    }
    val rise = d.sunriseSec
    val set = d.sunsetSec
    if (rise != null && set != null) {
        DetailCard {
            InfoRow(s.sunrise, clock(rise, zone))
            InfoRow(s.sunset, clock(set, zone))
            InfoRow(s.daylight, duration(set - rise, s))
        }
    }
}
