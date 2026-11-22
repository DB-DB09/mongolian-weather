package org.mnweather.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.mnweather.i18n.Strings
import kotlin.math.min

private val Good = Color(0xFF3FA34D)
private val Bad = Color(0xFFD9534F)

/**
 * A respirator that seals (N95, KN95, FFP2) beside a surgical or cloth mask that lets air
 * around its edges, drawn in code like the rest of the app's pictures.
 */
@Composable
fun MaskPicture(s: Strings) {
    val outline = MaterialTheme.colorScheme.onSurfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .semantics { contentDescription = "N95 / KN95 / FFP2: ${s.recommended}. ${s.maskSurgical}: ${s.notEnough}." },
        ) {
            val half = size.width / 2
            respirator(Offset(half / 2, size.height * 0.5f), min(half, size.height) * 0.42f, outline)
            surgicalMask(Offset(half * 1.5f, size.height * 0.5f), min(half, size.height) * 0.42f, outline)
        }
        Row(Modifier.fillMaxWidth()) {
            Caption("N95 · KN95 · FFP2", s.recommended, Good, Modifier.weight(1f))
            Caption(s.maskSurgical, s.notEnough, Bad, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Caption(name: String, verdict: String, color: Color, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(name, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        Text(verdict, style = MaterialTheme.typography.bodySmall, color = color, textAlign = TextAlign.Center)
    }
}

/** A cup-shaped respirator with head straps and a metal nose strip. */
private fun DrawScope.respirator(c: Offset, r: Float, outline: Color) {
    val stroke = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round)
    // Head straps run back from the sides.
    drawLine(outline, c + Offset(-r * 0.95f, -r * 0.25f), c + Offset(-r * 1.45f, -r * 0.75f), 2.dp.toPx(), StrokeCap.Round)
    drawLine(outline, c + Offset(r * 0.95f, -r * 0.25f), c + Offset(r * 1.45f, -r * 0.75f), 2.dp.toPx(), StrokeCap.Round)
    drawLine(outline, c + Offset(-r * 0.9f, r * 0.35f), c + Offset(-r * 1.45f, r * 0.55f), 2.dp.toPx(), StrokeCap.Round)
    drawLine(outline, c + Offset(r * 0.9f, r * 0.35f), c + Offset(r * 1.45f, r * 0.55f), 2.dp.toPx(), StrokeCap.Round)
    // The cup.
    val cup = Path().apply {
        moveTo(c.x - r, c.y)
        cubicTo(c.x - r, c.y - r * 0.85f, c.x + r, c.y - r * 0.85f, c.x + r, c.y)
        cubicTo(c.x + r, c.y + r * 0.95f, c.x - r, c.y + r * 0.95f, c.x - r, c.y)
        close()
    }
    drawPath(cup, Color(0xFFF2F1EC))
    drawPath(cup, outline, style = stroke)
    // Centre seam and the moulded edge.
    drawLine(outline.copy(alpha = 0.5f), c + Offset(0f, -r * 0.62f), c + Offset(0f, r * 0.7f), 1.dp.toPx())
    // Metal nose strip across the top.
    drawArc(
        Color(0xFF9AA3AD), 200f, 140f, false,
        topLeft = c + Offset(-r * 0.55f, -r * 0.7f), size = Size(r * 1.1f, r * 0.5f),
        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round),
    )
    badge(c + Offset(r * 0.85f, r * 0.7f), r * 0.3f, Good, tick = true)
}

/** A flat, pleated mask with ear loops, with arrows where air gets around its edges. */
private fun DrawScope.surgicalMask(c: Offset, r: Float, outline: Color) {
    val stroke = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round)
    val w = r * 1.9f
    val h = r * 1.15f
    val topLeft = c - Offset(w / 2, h / 2)
    // Ear loops.
    drawOval(outline, topLeft + Offset(-r * 0.45f, h * 0.1f), Size(r * 0.6f, h * 0.8f), style = stroke)
    drawOval(outline, topLeft + Offset(w - r * 0.15f, h * 0.1f), Size(r * 0.6f, h * 0.8f), style = stroke)
    drawRoundRect(Color(0xFFBFD9EE), topLeft, Size(w, h), CornerRadius(r * 0.12f))
    drawRoundRect(outline, topLeft, Size(w, h), CornerRadius(r * 0.12f), style = stroke)
    // Pleats.
    for (k in 1..3) {
        val y = topLeft.y + h * k / 4f
        drawLine(Color(0xFF8DB4D4), Offset(topLeft.x + w * 0.06f, y), Offset(topLeft.x + w * 0.94f, y), 1.5.dp.toPx())
    }
    // Air leaking round the top corners and the bottom.
    leak(Offset(topLeft.x + w * 0.15f, topLeft.y - r * 0.05f), -1f, r, outline)
    leak(Offset(topLeft.x + w * 0.85f, topLeft.y - r * 0.05f), 1f, r, outline)
    leak(Offset(c.x, topLeft.y + h + r * 0.35f), 0f, r, outline)
    badge(c + Offset(w / 2 - r * 0.1f, h / 2 + r * 0.05f), r * 0.3f, Bad, tick = false)
}

/** A short arrow showing air escaping: sideways for [side] ±1, downwards for 0. */
private fun DrawScope.leak(from: Offset, side: Float, r: Float, color: Color) {
    val end = if (side == 0f) from + Offset(0f, r * 0.35f) else from + Offset(side * r * 0.3f, -r * 0.35f)
    val c = color.copy(alpha = 0.8f)
    val wpx = 1.5.dp.toPx()
    drawLine(c, from, end, wpx, StrokeCap.Round)
    val d = (end - from).let { it / it.getDistance() }
    val side1 = Offset(-d.y, d.x)
    val head = r * 0.12f
    drawLine(c, end, end - d * head + side1 * head * 0.7f, wpx, StrokeCap.Round)
    drawLine(c, end, end - d * head - side1 * head * 0.7f, wpx, StrokeCap.Round)
}

/** A round badge with a tick (good) or a cross (not enough). */
private fun DrawScope.badge(c: Offset, r: Float, color: Color, tick: Boolean) {
    drawCircle(color, r, c)
    val wpx = 2.5.dp.toPx()
    if (tick) {
        val path = Path().apply {
            moveTo(c.x - r * 0.45f, c.y)
            lineTo(c.x - r * 0.1f, c.y + r * 0.35f)
            lineTo(c.x + r * 0.5f, c.y - r * 0.35f)
        }
        drawPath(path, Color.White, style = Stroke(wpx, cap = StrokeCap.Round))
    } else {
        val a = r * 0.4f
        drawLine(Color.White, c + Offset(-a, -a), c + Offset(a, a), wpx, StrokeCap.Round)
        drawLine(Color.White, c + Offset(-a, a), c + Offset(a, -a), wpx, StrokeCap.Round)
    }
}
