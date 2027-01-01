package org.mnweather.ui.detail

import org.mnweather.ui.text.sideways
import org.mnweather.ui.distanceText
import org.mnweather.ui.label
import org.mnweather.ui.windText
import org.mnweather.i18n.ExplainerPicture
import org.mnweather.data.TempUnit
import org.mnweather.ui.LocalUnits
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import org.mnweather.data.AirSourceId
import org.mnweather.data.AirChartStyle
import org.mnweather.data.AppLang
import org.mnweather.i18n.Topic
import org.mnweather.i18n.explainer
import org.mnweather.i18n.stringsFor
import org.mnweather.ui.text.VerticalText
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mnweather.data.WeatherData
import org.mnweather.data.trimmedTo
import org.mnweather.data.zone
import org.mnweather.data.nextHours
import org.mnweather.i18n.LocalStrings
import org.mnweather.i18n.Strings
import org.mnweather.i18n.aqiLevel
import org.mnweather.ui.level
import org.mnweather.ui.scale
import org.mnweather.i18n.compassIndex
import org.mnweather.i18n.uvLevel
import org.mnweather.ui.home.AqiStops
import org.mnweather.ui.home.SunArc
import org.mnweather.ui.home.UvStops
import org.mnweather.ui.home.WindCompass
import org.mnweather.ui.settings.ScreenFrame
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.theme.designSurface
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sin

/** The tiles on the home screen that open a page of their own. */
enum class Detail { AIR, UV, WIND, HUMIDITY, SUN, PRESSURE, VISIBILITY }

fun Detail.title(s: Strings): String = when (this) {
    Detail.AIR -> s.airQuality
    Detail.UV -> s.uv
    Detail.WIND -> s.wind
    Detail.HUMIDITY -> s.humidity
    Detail.SUN -> s.sunrise
    Detail.PRESSURE -> s.pressure
    Detail.VISIBILITY -> s.visibility
}

/**
 * One measure in depth, as Breezy Weather's detail pages do: what it is now and what that
 * means, how it changes over the next 24 hours, and more where the data allows.
 */
@Composable
fun DetailScreen(weather: WeatherData?, detail: Detail, onBack: () -> Unit) {
    val s = LocalStrings.current
    var about by rememberSaveable { mutableStateOf(false) }
    BackHandler(about) { about = false }
    if (about) {
        ScreenFrame("${s.about} · ${detail.title(s)}", onBack = { about = false }) { AboutPage(Topic.valueOf(detail.name)) }
        return
    }
    ScreenFrame(detail.title(s), onBack) {
        val w = weather?.trimmedTo(System.currentTimeMillis()) ?: return@ScreenFrame
        DetailLayout {
            AboutLink(detail.title(s)) { about = true }
            when (detail) {
                Detail.AIR -> AirDetail(w)
                Detail.UV -> UvDetail(w)
                Detail.WIND -> WindDetail(w)
                Detail.HUMIDITY -> HumidityDetail(w)
                Detail.SUN -> SunDetail(w)
                Detail.PRESSURE -> PressureDetail(w)
                Detail.VISIBILITY -> VisibilityDetail(w)
            }
        }
    }
}

// ---- Layout: cards stack down the page, or run left to right for vertical script ----

@Composable
internal fun DetailLayout(content: @Composable () -> Unit) {
    if (sideways()) {
        Row(
            Modifier.fillMaxHeight().horizontalScroll(rememberScrollState()).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    } else {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}

@Composable
internal fun DetailCard(title: String? = null, content: @Composable () -> Unit) {
    if (sideways()) {
        Row(
            Modifier.fillMaxHeight().designSurface().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            title?.let { ScriptText(it, style = MaterialTheme.typography.titleSmall) }
            content()
        }
    } else {
        Column(
            Modifier.fillMaxWidth().designSurface().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            title?.let { ScriptText(it, style = MaterialTheme.typography.titleSmall) }
            content()
        }
    }
}

/** The big value, then its level and what it means. */
@Composable
internal fun Summary(value: String, level: String?, explanation: String?, levelColor: Color? = null) {
    val vertical = sideways()
    DetailCard {
        Text(value, style = MaterialTheme.typography.displaySmall)
        level?.let {
            if (vertical) {
                ScriptText(it, style = MaterialTheme.typography.titleMedium)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    levelColor?.let { c -> Box(Modifier.size(12.dp).clip(CircleShape).background(c)) }
                    ScriptText(it, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        explanation?.let {
            ScriptText(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A label and its value: side by side normally, label above value for vertical script. */
@Composable
internal fun InfoRow(label: String, value: String, highlight: Boolean = false, dot: Color? = null) {
    val weight = if (highlight) FontWeight.SemiBold else FontWeight.Normal
    if (sideways()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            dot?.let { Box(Modifier.size(10.dp).clip(CircleShape).background(it)) }
            Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = weight))
            ScriptText(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = weight))
        }
    } else {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            dot?.let {
                Box(Modifier.size(10.dp).clip(CircleShape).background(it))
                Box(Modifier.width(10.dp))
            }
            ScriptText(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = weight))
            ScriptText(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = weight))
        }
    }
}

// ---- The pages ----

@Composable
private fun AirDetail(w: WeatherData) {
    val s = LocalStrings.current
    val air = w.air ?: return
    AqiGauge(air)
    // Say where the reading came from when it isn't the usual model.
    when {
        air.standInFor != null -> DetailCard { ScriptText(s.airStandIn.format(if (air.standInFor == AirSourceId.AGAAR.id) "agaar.mn" else s.namemShort), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
        air.sourceId == AirSourceId.AGAAR.id -> DetailCard { ScriptText(s.airFromAgaar, style = MaterialTheme.typography.bodyMedium) }
        air.sourceId == AirSourceId.NAMEM.id -> DetailCard { ScriptText(s.airFromNamem, style = MaterialTheme.typography.bodyMedium) }
    }
    PollutantsCard(air)
    // Stations report only the present, so there is no chart then.
    if (air.hourly.isNotEmpty()) ChartCard(
        points = air.hourly.map { ChartPoint(it.epochSec, it.usAqi.toDouble()) },
        zone = w.zone(),
        // A line like the temperature's by default; bars can be chosen in Settings.
        bars = LocalAirChart.current == AirChartStyle.BARS,
        minTop = 100.0,
        format = { it.roundToInt().toString() },
        colorFor = { AqiStops[aqiLevel(it.roundToInt())] },
    )
    DetailCard(s.scale) {
        air.scale.ranges.forEachIndexed { i, range ->
            InfoRow(air.scale.names(s)[i], range, highlight = i == air.level, dot = AqiStops[i])
        }
    }
}

@Composable
private fun UvDetail(w: WeatherData) {
    val s = LocalStrings.current
    val uv = w.current.uvIndex ?: return
    val level = uvLevel(uv)
    Summary(uv.roundToInt().toString(), s.uvLevels[level], s.uvAdvice[level], UvStops[level])
    ChartCard(
        points = w.nextHours().mapNotNull { h -> h.uvIndex?.let { ChartPoint(h.epochSec, it) } },
        zone = w.zone(),
        bars = true,
        minTop = 3.0,
        format = { it.roundToInt().toString() },
        colorFor = { UvStops[uvLevel(it)] },
    )
    val days = w.daily.filter { it.uvMax != null }
    if (days.isNotEmpty()) {
        DetailCard(s.comingDays) {
            val zone = w.zone()
            days.forEach { d ->
                val max = d.uvMax!!
                InfoRow(dayName(d.epochSec, zone, s), "${max.roundToInt()} · ${s.uvLevels[uvLevel(max)]}", dot = UvStops[uvLevel(max)])
            }
        }
    }
    DetailCard(s.scale) {
        listOf("0–2", "3–5", "6–7", "8–10", "11+").forEachIndexed { i, range ->
            InfoRow(s.uvLevels[i], range, highlight = i == level, dot = UvStops[i])
        }
    }
}

@Composable
private fun WindDetail(w: WeatherData) {
    val s = LocalStrings.current
    val speed = w.current.windMs ?: return
    val from = w.current.windFromDeg
    val units = LocalUnits.current
    Summary(units.windText(speed, s), from?.let { s.compass[compassIndex(it)] }, null)
    from?.let { DetailCard { WindCompass(it, Modifier.size(160.dp)) } }
    val hours = w.nextHours().filter { it.windMs != null }
    ChartCard(
        points = hours.map { ChartPoint(it.epochSec, units.wind(it.windMs!!)) },
        zone = w.zone(),
        bars = false,
        minTop = units.wind(5.0),
        format = { it.roundToInt().toString() },
        arrows = hours.map { it.windFromDeg },
    )
}

@Composable
private fun HumidityDetail(w: WeatherData) {
    val s = LocalStrings.current
    val humidity = w.current.humidityPct ?: return
    Summary("${humidity.roundToInt()}%", null, null)
    DetailCard { InfoRow(s.dewPoint, LocalUnits.current.tempText(dewPointC(w.current.tempC, humidity))) }
    ChartCard(
        points = w.nextHours().mapNotNull { h -> h.humidityPct?.let { ChartPoint(h.epochSec, it) } },
        zone = w.zone(),
        bars = false,
        fixedRange = 0.0..100.0,
        format = { "${it.roundToInt()}%" },
    )
}

@Composable
private fun SunDetail(w: WeatherData) {
    val s = LocalStrings.current
    val zone = w.zone()
    val today = w.daily.firstOrNull() ?: return
    val rise = today.sunriseSec ?: return
    val set = today.sunsetSec ?: return
    DetailCard {
        SunArc(rise, set, System.currentTimeMillis() / 1000, Modifier.fillMaxWidth().height(90.dp).width(260.dp))
        InfoRow(s.sunrise, clock(rise, zone))
        InfoRow(s.sunset, clock(set, zone))
        InfoRow(s.daylight, duration(set - rise, s))
    }
    val days = w.daily.drop(1).filter { it.sunriseSec != null && it.sunsetSec != null }
    if (days.isNotEmpty()) {
        DetailCard(s.comingDays) {
            days.forEach { d ->
                InfoRow(
                    dayName(d.epochSec, zone, s),
                    "${clock(d.sunriseSec!!, zone)} – ${clock(d.sunsetSec!!, zone)} · ${duration(d.sunsetSec - d.sunriseSec, s)}",
                )
            }
        }
    }
}

@Composable
private fun PressureDetail(w: WeatherData) {
    val s = LocalStrings.current
    val pressure = w.current.pressureHpa ?: return
    val hours = w.nextHours().filter { it.pressureHpa != null }
    // The trend over the next three hours, as barometers show it.
    val later = hours.firstOrNull { it.epochSec >= (hours.firstOrNull()?.epochSec ?: 0) + 3 * 3600 }?.pressureHpa
    val trend = later?.let {
        when {
            it - pressure > 1 -> s.pressureRising
            pressure - it > 1 -> s.pressureFalling
            else -> s.pressureSteady
        }
    }
    val units = LocalUnits.current
    Summary("${units.pressureNumber(pressure)} ${units.pressure.label(s)}", trend, null)
    // Points in the chosen unit; the trend above is judged in hPa, as barometers are.
    ChartCard(
        points = hours.map { ChartPoint(it.epochSec, units.pressure(it.pressureHpa!!)) },
        zone = w.zone(),
        bars = false,
        format = { if (units.pressure.decimals == 0) it.roundToInt().toString() else "%.2f".format(java.util.Locale.ROOT, it) },
    )
}

@Composable
private fun VisibilityDetail(w: WeatherData) {
    val s = LocalStrings.current
    val visibility = w.current.visibilityKm ?: return
    val units = LocalUnits.current
    Summary(units.distanceText(visibility, s), null, null)
    ChartCard(
        points = w.nextHours().mapNotNull { h -> h.visibilityKm?.let { ChartPoint(h.epochSec, units.distance(it)) } },
        zone = w.zone(),
        bars = false,
        minTop = units.distance(10.0),
        format = { it.roundToInt().toString() },
    )
}

// ---- About pages ----

/** A card that opens the page explaining this measure. */
@Composable
internal fun AboutLink(title: String, onClick: () -> Unit) {
    val s = LocalStrings.current
    val content: @Composable () -> Unit = {
        Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        ScriptText("${s.about} · $title", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    }
    val modifier = Modifier.designSurface().clickable(onClick = onClick).padding(16.dp)
    if (sideways()) {
        Column(modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
    } else {
        Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) { content() }
    }
}

/**
 * What a measure is and what it means for health. The text is horizontal in every script:
 * traditional script shows the Cyrillic text, with a note saying so.
 */
@Composable
internal fun AboutPage(topic: Topic) {
    val s = LocalStrings.current
    val textLang = if (s.lang == AppLang.TRADITIONAL) AppLang.CYRILLIC else s.lang
    val text = explainer(topic, textLang)
    val captions = stringsFor(textLang)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (s.explainerScriptNote.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                VerticalText(s.explainerScriptNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        // The guide's figures are written in °C; say so rather than leave "−30°" ambiguous.
        val quotesTemps = text.sections.any { sec -> sec.body.any { '°' in it } || sec.picture == ExplainerPicture.FROSTBITE }
        if (LocalUnits.current.temp == TempUnit.FAHRENHEIT && quotesTemps) {
            Text(captions.guideInCelsius, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        text.sections.forEach { section ->
            Column(
                Modifier.fillMaxWidth().designSurface().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(section.heading, style = MaterialTheme.typography.titleSmall)
                section.picture?.let { ExplainerPictureView(it, captions) }
                section.body.forEach { line ->
                    if (line.startsWith("•")) {
                        // A numbered item ("• 1. …") shows its number in place of the bullet.
                        val item = line.removePrefix("•").trim()
                        val number = Regex("^(\\d+)\\.\\s").find(item)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(number?.groupValues?.get(1)?.plus(".") ?: "•", style = MaterialTheme.typography.bodyMedium)
                            Text(number?.let { item.substring(it.range.last + 1) } ?: item, style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        Text(line, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Text(text.sources, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ---- Chart ----

private class ChartPoint(val epochSec: Long, val value: Double)

/** The next 24 hours of a measure, or a note when the source doesn't give it hour by hour. */
@Composable
private fun ChartCard(
    points: List<ChartPoint>,
    zone: ZoneId,
    bars: Boolean,
    format: (Double) -> String,
    minTop: Double = 0.0,
    fixedRange: ClosedFloatingPointRange<Double>? = null,
    colorFor: ((Double) -> Color)? = null,
    arrows: List<Double?>? = null,
) {
    val s = LocalStrings.current
    DetailCard(s.next24Hours) {
        val first = points.firstOrNull()?.epochSec
        val day = if (first == null) emptyList() else points.filter { it.epochSec < first + 24 * 3600 }
        if (day.size < 2) {
            ScriptText(s.noHourly, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            return@DetailCard
        }
        val chart: @Composable (Modifier) -> Unit = { m ->
            HourChart(day, zone, bars, format, minTop, fixedRange, colorFor, arrows?.take(day.size), m)
        }
        val width = (day.size * 44).dp
        if (sideways()) {
            // The page itself scrolls sideways here, so the chart doesn't scroll on its own.
            chart(Modifier.width(width).height(190.dp))
        } else {
            Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                chart(Modifier.width(width).height(190.dp))
            }
        }
    }
}

@Composable
private fun HourChart(
    points: List<ChartPoint>,
    zone: ZoneId,
    bars: Boolean,
    format: (Double) -> String,
    minTop: Double,
    fixedRange: ClosedFloatingPointRange<Double>?,
    colorFor: ((Double) -> Color)?,
    arrows: List<Double?>?,
    modifier: Modifier,
) {
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val valueStyle = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
    val line = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    // NAMEM's steps are three hours long; hourly data is labelled every third hour.
    val step = if (points.size > 1) points[1].epochSec - points[0].epochSec else 3600
    val labelEvery = if (step >= 3 * 3600) 1 else 3
    val values = points.map { it.value }
    val low = fixedRange?.start ?: if (bars) 0.0 else values.min()
    val high = fixedRange?.endInclusive ?: maxOf(values.max(), if (bars) minTop else values.min() + minTop / 5)
    val span = (high - low).takeIf { it > 0 } ?: 1.0

    Canvas(modifier) {
        val cell = size.width / points.size
        val top = 34.dp.toPx() + if (arrows != null) 18.dp.toPx() else 0f
        val bottom = size.height - 28.dp.toPx()
        fun y(v: Double) = bottom - ((v - low) / span).toFloat().coerceIn(0f, 1f) * (bottom - top)
        val centers = points.indices.map { cell * it + cell / 2 }

        if (bars) {
            points.forEachIndexed { i, p ->
                val barWidth = cell * 0.55f
                drawRoundRect(track, Offset(centers[i] - barWidth / 2, top), Size(barWidth, bottom - top), CornerRadius(barWidth / 2))
                // A zero still shows as a dot, kept inside the chart above the time labels.
                val barTop = minOf(y(p.value), bottom - barWidth)
                drawRoundRect(
                    colorFor?.invoke(p.value) ?: line,
                    Offset(centers[i] - barWidth / 2, barTop),
                    Size(barWidth, bottom - barTop),
                    CornerRadius(barWidth / 2),
                )
            }
        } else {
            if (colorFor == null) {
                val path = Path()
                points.forEachIndexed { i, p ->
                    if (i == 0) path.moveTo(centers[i], y(p.value)) else path.lineTo(centers[i], y(p.value))
                }
                drawPath(path, line, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                points.forEachIndexed { i, p -> drawCircle(line, 3.dp.toPx(), Offset(centers[i], y(p.value))) }
            } else {
                // Each stretch of the line, and each point, in the colour of its level (air quality's bands).
                for (i in 0 until points.size - 1) {
                    val a = Offset(centers[i], y(points[i].value))
                    val b = Offset(centers[i + 1], y(points[i + 1].value))
                    drawLine(colorFor(maxOf(points[i].value, points[i + 1].value)), a, b, 2.5.dp.toPx(), StrokeCap.Round)
                }
                points.forEachIndexed { i, p ->
                    drawCircle(track, 5.dp.toPx(), Offset(centers[i], y(p.value)))
                    drawCircle(colorFor(p.value), 3.5.dp.toPx(), Offset(centers[i], y(p.value)))
                }
            }
        }

        points.forEachIndexed { i, p ->
            val showValue = bars || i % 2 == 0 || points.size <= 12
            if (showValue) {
                val text = measurer.measure(format(p.value), valueStyle)
                val ty = (if (bars) top else y(p.value)) - text.size.height - 6.dp.toPx()
                drawText(text, topLeft = Offset(centers[i] - text.size.width / 2, ty.coerceAtLeast(0f)))
            }
            arrows?.getOrNull(i)?.let { from -> drawArrow(Offset(centers[i], 9.dp.toPx()), from, 7.dp.toPx(), line) }
            if (i % labelEvery == 0) {
                val time = DateTimeFormatter.ofPattern("HH:mm").format(Instant.ofEpochSecond(p.epochSec).atZone(zone))
                val text = measurer.measure(time, labelStyle)
                drawText(text, topLeft = Offset(centers[i] - text.size.width / 2, size.height - text.size.height))
            }
        }
    }
}

/** An arrow pointing where the wind blows to, the opposite of where it comes from. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawArrow(center: Offset, fromDeg: Double, half: Float, color: Color) {
    val a = Math.toRadians(fromDeg + 90).toFloat()
    val d = Offset(cos(a), sin(a))
    val tip = center + d * half
    val tail = center - d * half
    val side = Offset(-d.y, d.x)
    val w = 1.5.dp.toPx()
    drawLine(color, tail, tip, w, StrokeCap.Round)
    drawLine(color, tip, tip - d * (half * 0.6f) + side * (half * 0.45f), w, StrokeCap.Round)
    drawLine(color, tip, tip - d * (half * 0.6f) - side * (half * 0.45f), w, StrokeCap.Round)
}

// ---- Small helpers ----

internal fun clock(sec: Long, zone: ZoneId): String =
    DateTimeFormatter.ofPattern("HH:mm").format(Instant.ofEpochSecond(sec).atZone(zone))

internal fun duration(seconds: Long, s: Strings): String {
    val minutes = seconds / 60
    return "${minutes / 60} ${s.hourUnit} ${minutes % 60} ${s.minuteUnit}"
}

internal fun dayName(epochSec: Long, zone: ZoneId, s: Strings): String {
    val date = Instant.ofEpochSecond(epochSec).atZone(zone).toLocalDate()
    return if (date == LocalDate.now(zone)) s.today else s.weekdays[date.dayOfWeek.value - 1]
}

/** Dew point from temperature and relative humidity (Magnus formula, accurate to about 0.4 °C). */
internal fun dewPointC(tempC: Double, humidityPct: Double): Double {
    val a = 17.62
    val b = 243.12
    val gamma = ln(humidityPct.coerceIn(1.0, 100.0) / 100) + a * tempC / (b + tempC)
    return b * gamma / (a - gamma)
}
