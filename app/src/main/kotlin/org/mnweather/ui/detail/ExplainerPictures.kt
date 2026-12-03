package org.mnweather.ui.detail

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mnweather.i18n.ExplainerPicture
import org.mnweather.i18n.Strings
import org.mnweather.ui.home.AqiStops
import org.mnweather.ui.home.UvStops
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.PI
import org.mnweather.ui.scene.ConditionIcon
import org.mnweather.data.Condition

/** The picture for an explainer section, drawn in code like the app's other pictures. */
@Composable
internal fun ExplainerPictureView(picture: ExplainerPicture, s: Strings) {
    when (picture) {
        ExplainerPicture.MASKS -> MaskPicture(s)
        ExplainerPicture.PM_SIZES -> ParticleSizes(s)
        ExplainerPicture.HIGH_LOW -> HighAndLow(s)
        ExplainerPicture.SHADOW_RULE -> ShadowRule(s)
        ExplainerPicture.DEW_POINT -> ScaleTable(
            // The guide's figures are all °C, pictures included, so a page never mixes units.
            listOf(Color(0xFF6DBE6A), Color(0xFFE6C84F), Color(0xFFD9453A)).zip(listOf("≤ 13°", "13–18°", "> 18°"))
                .mapIndexed { i, (color, range) -> Triple(color, range, s.dewLevels[i]) },
        )
        ExplainerPicture.AQI_SCALE -> ScaleTable(
            listOf("0–50", "51–100", "101–150", "151–200", "201–300", "301+").mapIndexed { i, range ->
                Triple(AqiStops[i], range, s.aqiLevels[i])
            },
        )
        ExplainerPicture.UV_SCALE -> ScaleTable(
            listOf("0–2", "3–5", "6–7", "8–10", "11+").mapIndexed { i, range -> Triple(UvStops[i], range, s.uvLevels[i]) },
        )
        ExplainerPicture.FROSTBITE -> FrostbiteChart(s)
        ExplainerPicture.LAYERS -> LayersPicture()
    }
}

/** A color key: one row per level, with its range and name. */
@Composable
private fun ScaleTable(rows: List<Triple<Color, String, String>>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // The whole scale as one bar, then the key.
        Row(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))) {
            rows.forEach { (color, _, _) -> Box(Modifier.weight(1f).height(10.dp).background(color)) }
        }
        rows.forEach { (color, range, name) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(color))
                Text(range, style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(64.dp))
                Text(name, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private class FrostRow(val range: String, val minutes: String, val longest: Float, val color: Color)

/**
 * How soon exposed skin can freeze at each wind chill, after Environment and Climate Change
 * Canada: bars shrink as the time does.
 */
@Composable
private fun FrostbiteChart(s: Strings) {
    val rows = listOf(
        FrostRow("−28 … −39°", "10–30 ${s.minuteUnit}", 30f, Color(0xFF6FA8DC)),
        FrostRow("−40 … −47°", "5–10 ${s.minuteUnit}", 10f, Color(0xFF4A7FC1)),
        FrostRow("−48 … −54°", "2–5 ${s.minuteUnit}", 5f, Color(0xFF7457B8)),
        FrostRow("−55° ↓", "< 2 ${s.minuteUnit}", 2f, Color(0xFF8E3B8E)),
    )
    val label = MaterialTheme.colorScheme.onSurface
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(132.dp)
            .semantics { contentDescription = rows.joinToString(". ") { "${it.range}: ${it.minutes}" } },
    ) {
        val rangeWidth = 92.dp.toPx()
        val timeWidth = 70.dp.toPx()
        val barMax = size.width - rangeWidth - timeWidth
        val rowH = size.height / rows.size
        rows.forEachIndexed { i, r ->
            val y = i * rowH
            val rangeText = measurer.measure(r.range, style.copy(color = label))
            drawText(rangeText, topLeft = Offset(0f, y + (rowH - rangeText.size.height) / 2))
            val w = barMax * (r.longest / 30f)
            drawRoundRect(r.color, Offset(rangeWidth, y + rowH * 0.22f), Size(w, rowH * 0.56f), CornerRadius(rowH * 0.2f))
            val timeText = measurer.measure(r.minutes, style.copy(color = label, fontWeight = FontWeight.Bold))
            drawText(timeText, topLeft = Offset(rangeWidth + w + 8.dp.toPx(), y + (rowH - timeText.size.height) / 2))
        }
    }
}

/** A person dressed in three layers, outermost largest, each numbered as in the text. */
@Composable
private fun LayersPicture() {
    val outline = MaterialTheme.colorScheme.onSurfaceVariant
    val badge = MaterialTheme.colorScheme.primary
    val onBadge = MaterialTheme.colorScheme.onPrimary
    val measurer = rememberTextMeasurer()
    Canvas(Modifier.fillMaxWidth().height(190.dp).semantics { contentDescription = "1, 2, 3" }) {
        val u = min(size.width, size.height) / 2.2f
        val c = Offset(size.width * 0.42f, size.height * 0.56f)
        val layers = listOf(
            1.0f to Color(0xFF2F5A7A), // 3: wind- and snowproof shell
            0.84f to Color(0xFFE08A3C), // 2: warm fleece or wool
            0.7f to Color(0xFF9CC7E8), // 1: base layer
        )
        layers.forEach { (scale, color) -> drawTorso(c, u * scale, color) }
        drawTorso(c, u * 0.58f, Color(0xFFE8C4A0)) // skin
        // Head with a hat, and a scarf.
        val head = c + Offset(0f, -u * 0.98f)
        drawCircle(Color(0xFFE8C4A0), u * 0.26f, head)
        drawArc(Color(0xFFC0392B), 180f, 180f, true, head - Offset(u * 0.28f, u * 0.3f), Size(u * 0.56f, u * 0.5f))
        drawCircle(Color(0xFFC0392B), u * 0.07f, head + Offset(0f, -u * 0.3f))
        drawRoundRect(Color(0xFF4E7F52), head + Offset(-u * 0.24f, u * 0.14f), Size(u * 0.48f, u * 0.16f), CornerRadius(u * 0.06f))
        // Badges along the right edge of each layer, outermost first.
        listOf(Triple("3", 1.0f, -0.45f), Triple("2", 0.84f, -0.05f), Triple("1", 0.7f, 0.35f)).forEach { (n, scale, dy) ->
            val edge = c + Offset(u * 0.62f * scale, u * dy)
            val at = Offset(size.width * 0.82f, edge.y)
            drawLine(outline, edge, at, 1.5.dp.toPx(), StrokeCap.Round)
            drawCircle(outline, 2.5.dp.toPx(), edge)
            drawCircle(badge, 13.dp.toPx(), at)
            val text = measurer.measure(n, TextStyle(color = onBadge, fontSize = 14.sp, fontWeight = FontWeight.Bold))
            drawText(text, topLeft = at - Offset(text.size.width / 2f, text.size.height / 2f))
        }
    }
}

/** Shoulders, body and arms, centred on [c], [r] across from the middle to the shoulder. */
private fun DrawScope.drawTorso(c: Offset, r: Float, color: Color) {
    val body = Path().apply {
        moveTo(c.x - r * 0.5f, c.y - r * 0.7f)
        lineTo(c.x + r * 0.5f, c.y - r * 0.7f)
        quadraticTo(c.x + r * 0.66f, c.y - r * 0.66f, c.x + r * 0.62f, c.y - r * 0.4f)
        lineTo(c.x + r * 0.55f, c.y + r * 0.8f)
        lineTo(c.x - r * 0.55f, c.y + r * 0.8f)
        lineTo(c.x - r * 0.62f, c.y - r * 0.4f)
        quadraticTo(c.x - r * 0.66f, c.y - r * 0.66f, c.x - r * 0.5f, c.y - r * 0.7f)
        close()
    }
    drawPath(body, color)
    listOf(-1f, 1f).forEach { side ->
        drawLine(
            color,
            Offset(c.x + side * r * 0.56f, c.y - r * 0.5f),
            Offset(c.x + side * r * 0.86f, c.y + r * 0.55f),
            r * 0.26f,
            StrokeCap.Round,
        )
    }
    drawPath(body, Color.Black.copy(alpha = 0.12f), style = Stroke(1.5f))
}

/**
 * A hair seen end on, cut across, with particles drawn to the same scale inside it: one PM10 particle, and a row
 * of PM2.5 particles from edge to edge. A hair is about 50–70 µm across (US EPA), drawn here at 70 µm, so 28
 * particles of 2.5 µm span it. The key beside it says what each is and where it comes from.
 */
@Composable
private fun ParticleSizes(s: Strings) {
    val hair = Color(0xFF7A5A3C)
    val dust = Color(0xFFE0B477)
    val smoke = Color(0xFFB9BCC8)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Canvas(
                Modifier
                    .size(150.dp)
                    .semantics { contentDescription = "${s.humanHair} 70 µm, PM10 10 µm, PM2.5 2.5 µm. ${s.pmAcross}" },
            ) {
                val perMicron = size.width / 70f
                val c = center
                // The hair, cut across: a darker rim around the inside.
                drawCircle(hair, size.width / 2, c)
                drawCircle(Color.Black.copy(alpha = 0.18f), size.width / 2, c, style = Stroke(3.dp.toPx()))
                drawCircle(Color.White.copy(alpha = 0.06f), size.width * 0.36f, c)
                // 28 PM2.5 particles side by side, edge to edge across the middle.
                val r25 = 2.5f * perMicron / 2
                for (k in 0 until 28) {
                    drawCircle(smoke, r25 * 0.9f, Offset(r25 * (2 * k + 1), c.y))
                }
                // One PM10 particle above them.
                drawCircle(dust, 10 * perMicron / 2, Offset(c.x, c.y - 22 * perMicron))
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SizeKey(hair, "${s.humanHair} · 50–70 µm", null, 14.dp)
                SizeKey(dust, "PM10 · 10 µm", s.pm10Kind, 10.dp)
                SizeKey(smoke, "PM2.5 · 2.5 µm", s.pm25Kind, 6.dp)
            }
        }
        Text(s.pmAcross, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
        Text(s.toScale, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        HowDeep(s, dust, smoke)
    }
}

/**
 * How far each size gets into the body, top to bottom: PM10 is mostly stopped in the nose, throat and upper
 * airways; PM2.5 reaches deep into the lungs and can pass into the blood (US EPA, WHO).
 */
@Composable
private fun HowDeep(s: Strings, dust: Color, smoke: Color) {
    val zoneHeight = 40.dp
    val gap = 4.dp
    val trackWidth = 64.dp
    val deep = Color(0xFFD9534F)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(s.pmDepthTitle, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
        Row(verticalAlignment = Alignment.Bottom) {
            Spacer(Modifier.weight(1f))
            listOf("PM10" to dust, "PM2.5" to smoke).forEach { (name, color) ->
                Box(Modifier.width(trackWidth), contentAlignment = Alignment.Center) {
                    Text(name, style = MaterialTheme.typography.labelLarge, color = color)
                }
            }
        }
        Row {
            // The zones, redder the deeper they are.
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(gap)) {
                s.pmDepthZones.forEachIndexed { i, zone ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(zoneHeight)
                            .clip(RoundedCornerShape(8.dp))
                            .background(deep.copy(alpha = 0.12f + 0.12f * i))
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) { Text(zone, style = MaterialTheme.typography.bodyMedium) }
                }
            }
            // An arrow per particle size, ending in the deepest zone it reaches.
            Canvas(
                Modifier
                    .width(trackWidth * 2)
                    .height(zoneHeight * 4 + gap * 3)
                    .semantics { contentDescription = "PM10: ${s.pmDepthZones[1]}. PM2.5: ${s.pmDepthZones[3]}." },
            ) {
                fun middleOf(zone: Int) = (zoneHeight * zone + gap * zone + zoneHeight / 2).toPx()
                fun arrow(x: Float, endZone: Int, color: Color) {
                    val end = middleOf(endZone)
                    val w = 4.dp.toPx()
                    drawLine(color, Offset(x, 4.dp.toPx()), Offset(x, end - 8.dp.toPx()), w, StrokeCap.Round)
                    val head = Path().apply {
                        moveTo(x - 8.dp.toPx(), end - 12.dp.toPx())
                        lineTo(x + 8.dp.toPx(), end - 12.dp.toPx())
                        lineTo(x, end + 2.dp.toPx())
                        close()
                    }
                    drawPath(head, color)
                }
                arrow((trackWidth / 2).toPx(), 1, dust)
                arrow((trackWidth * 1.5f).toPx(), 3, smoke)
            }
        }
    }
}

/** One line of the particle key: a dot in the particle's colour, its name and size, and where it comes from. */
@Composable
private fun SizeKey(color: Color, title: String, from: String?, dot: androidx.compose.ui.unit.Dp) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.padding(top = 4.dp).size(14.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(dot).clip(CircleShape).background(color))
        }
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge)
            from?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

/**
 * A high and a low side by side, as in the Northern Hemisphere: wind spiralling clockwise and
 * outward around the high, where the sky is clear, and anticlockwise and inward around the low,
 * where cloud forms.
 */
@Composable
private fun HighAndLow(s: Strings) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        PressureCentre(s.pressureHigh, Condition.CLEAR, Color(0xFF3F7CC0), clockwise = true)
        PressureCentre(s.pressureLow, Condition.RAIN, Color(0xFFC0504A), clockwise = false)
    }
}

@Composable
private fun PressureCentre(label: String, condition: Condition, color: Color, clockwise: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(132.dp).semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2, size.height / 2)
                val big = size.minDimension / 2
                drawCircle(color.copy(alpha = 0.12f), big * 0.95f, c)
                // Four arrows: outward for the high, inward for the low; each turns 50°.
                for (k in 0 until 4) {
                    val a0 = (k * 90.0 + 20.0) * PI / 180
                    val turn = (if (clockwise) 50.0 else -50.0) * PI / 180
                    val (r0, r1) = if (clockwise) big * 0.42f to big * 0.88f else big * 0.88f to big * 0.42f
                    val pts = (0..10).map { i ->
                        val f = i / 10f
                        val a = a0 + turn * f
                        val r = r0 + (r1 - r0) * f
                        Offset(c.x + (cos(a) * r).toFloat(), c.y + (sin(a) * r).toFloat())
                    }
                    val path = Path().apply { pts.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) } }
                    drawPath(path, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                    val tip = pts.last()
                    val dir = (tip - pts[8]).let { it / it.getDistance() }
                    val side = Offset(-dir.y, dir.x)
                    val head = 8.dp.toPx()
                    drawPath(Path().apply {
                        moveTo(tip.x + dir.x * head * 0.4f, tip.y + dir.y * head * 0.4f)
                        lineTo(tip.x - dir.x * head + side.x * head * 0.6f, tip.y - dir.y * head + side.y * head * 0.6f)
                        lineTo(tip.x - dir.x * head - side.x * head * 0.6f, tip.y - dir.y * head - side.y * head * 0.6f)
                        close()
                    }, color)
                }
            }
            ConditionIcon(condition, isDay = true, modifier = Modifier.size(40.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = color)
    }
}

/**
 * The shadow rule: the same person under a low sun, with a long shadow and low UV, and under a
 * high sun, with a shadow shorter than they are and strong UV.
 */
@Composable
private fun ShadowRule(s: Strings) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ShadowPanel(sunHigh = false, label = s.uvLevels[0], color = UvStops[0], modifier = Modifier.weight(1f))
        ShadowPanel(sunHigh = true, label = s.uvLevels[3], color = UvStops[3], modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ShadowPanel(sunHigh: Boolean, label: String, color: Color, modifier: Modifier) {
    // A light ground, so the shadow shows in dark themes too.
    val ground = androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.surfaceContainerHighest, MaterialTheme.colorScheme.onSurface, 0.35f)
    val person = MaterialTheme.colorScheme.onSurface
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.fillMaxWidth().height(120.dp).semantics { contentDescription = label }) {
            val gy = size.height * 0.82f
            drawRect(ground, Offset(0f, gy), Size(size.width, size.height - gy))
            val px = size.width * (if (sunHigh) 0.5f else 0.3f)
            val h = size.height * 0.46f
            // The shadow lies on the ground away from the sun: long when it is low, short when high.
            val shadow = if (sunHigh) h * 0.45f else h * 1.9f
            drawOval(Color.Black.copy(alpha = 0.7f), Offset(px - 4.dp.toPx(), gy - 2.dp.toPx()), Size(shadow + 8.dp.toPx(), 12.dp.toPx()))
            // A simple standing figure.
            drawLine(person, Offset(px, gy), Offset(px, gy - h * 0.72f), 7.dp.toPx(), StrokeCap.Round)
            drawCircle(person, h * 0.13f, Offset(px, gy - h * 0.88f))
            val sun = if (sunHigh) Offset(px - 6.dp.toPx(), size.height * 0.12f) else Offset(size.width * 0.08f, gy - h * 0.55f)
            drawCircle(Color(0xFFFFC94D), 11.dp.toPx(), sun)
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = color)
    }
}

