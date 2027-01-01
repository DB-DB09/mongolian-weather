package org.mnweather.ui.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * Shapes the landmark drawings are built from, in building units like [Pen]: domes, arches,
 * rocks, mountains, water, towers and animals.
 */

/** Floodlit at night, and an ordinary building color by day. */
internal fun Pen.lit(day: Long, night: Long): Color = if (this.night) Color(night) else color(day)

internal fun DrawScope.line(p: Pen, c: Color, x0: Float, y0: Float, x1: Float, y1: Float, w: Float = 0.04f) =
    drawLine(c, p.at(x0, y0), p.at(x1, y1), w * p.s, StrokeCap.Round)

/** An ellipse around ([x], [y]). */
internal fun DrawScope.oval(p: Pen, c: Color, x: Float, y: Float, rx: Float, ry: Float) =
    drawOval(c, p.at(x - rx, y + ry), Size(2 * rx * p.s, 2 * ry * p.s))

/** The upper half of an ellipse standing on [y]. */
internal fun DrawScope.dome(p: Pen, c: Color, x: Float, y: Float, rx: Float, ry: Float = rx) =
    drawArc(c, 180f, 180f, true, p.at(x - rx, y + ry), Size(2 * rx * p.s, 2 * ry * p.s))

/** A doorway or window with a round top, [h] tall in all. */
internal fun DrawScope.arch(p: Pen, c: Color, x: Float, y: Float, half: Float, h: Float) {
    box(p, x - half, y, x + half, y + h - half + 0.005f, c)
    dome(p, c, x, y + h - half, half)
}

/** A doorway with a pointed top, as in Islamic and Gothic buildings. */
internal fun DrawScope.pointedArch(p: Pen, c: Color, x: Float, y: Float, half: Float, h: Float) {
    val spring = y + h * 0.6f
    val path = Path().apply {
        val a = p.at(x - half, y); moveTo(a.x, a.y)
        val b = p.at(x - half, spring); lineTo(b.x, b.y)
        val c1 = p.at(x - half * 0.9f, y + h * 0.88f); val tip = p.at(x, y + h); quadraticTo(c1.x, c1.y, tip.x, tip.y)
        val c2 = p.at(x + half * 0.9f, y + h * 0.88f); val d = p.at(x + half, spring); quadraticTo(c2.x, c2.y, d.x, d.y)
        val e = p.at(x + half, y); lineTo(e.x, e.y)
        close()
    }
    drawPath(path, c)
}

/** A smooth line through [points], without its ends joined. */
internal fun smooth(p: Pen, points: List<Pair<Float, Float>>) = Path().apply {
    val o = points.map { (x, y) -> p.at(x, y) }
    moveTo(o[0].x, o[0].y)
    for (i in 1 until o.size - 1) {
        val end = if (i == o.size - 2) o[i + 1] else (o[i] + o[i + 1]) / 2f
        quadraticTo(o[i].x, o[i].y, end.x, end.y)
    }
}

/** A rounded shape standing on the ground, from its left foot over the top to its right foot. */
internal fun DrawScope.hump(p: Pen, c: Color, vararg points: Pair<Float, Float>) =
    drawPath(smooth(p, points.toList()).apply { close() }, c)

internal fun DrawScope.curve(p: Pen, c: Color, w: Float, vararg points: Pair<Float, Float>) =
    drawPath(smooth(p, points.toList()), c, style = Stroke(w * p.s, cap = StrokeCap.Round))

/** [n] posts or columns from [x0] to [x1]. */
internal fun DrawScope.posts(p: Pen, c: Color, x0: Float, x1: Float, n: Int, y0: Float, y1: Float, w: Float) {
    for (k in 0 until n) {
        val x = x0 + (x1 - x0) * k / (n - 1)
        box(p, x - w / 2, y0, x + w / 2, y1, c)
    }
}

internal fun DrawScope.cone(p: Pen, c: Color, x: Float, y: Float, half: Float, h: Float) =
    shape(p, c, x - half to y, x + half to y, x to y + h)

internal fun DrawScope.glow(p: Pen, c: Color, x: Float, y: Float, r: Float) =
    drawCircle(Brush.radialGradient(listOf(c.copy(alpha = 0.45f), Color.Transparent), p.at(x, y), r * p.s), r * p.s, p.at(x, y))

/** A plain city block with windows. */
internal fun DrawScope.block(p: Pen, x0: Float, x1: Float, h: Float, c: Color, seed: Int) {
    box(p, x0, 0f, x1, h, c)
    windowGrid(p, x0 + 0.04f, x1 - 0.04f, 0.06f, h - 0.06f, ((x1 - x0) / 0.15f).toInt().coerceAtLeast(2), (h / 0.17f).toInt().coerceAtLeast(2), seed)
}

/** Water from the building's foot to the bottom of the picture, with the lights above it mirrored at night. */
internal fun DrawScope.water(p: Pen, day: Long = 0xFF5B84A6, lights: List<Float> = emptyList()) {
    val frozen = p.spec.band <= org.mnweather.data.TempBand.FREEZING
    val c = if (frozen) lerp(p.color(day), p.color(0xFFE3EEF6), 0.55f) else p.color(day)
    val depth = size.height - p.gy
    drawRect(c, Offset(0f, p.gy), Size(size.width, depth))
    for (k in 0 until 16) {
        val y = p.gy + (k + 1) * depth / 17f
        val x = ((k * 0.37f) % 1f) * size.width
        drawLine(Color.White.copy(alpha = if (p.night) 0.08f else 0.2f), Offset(x, y), Offset(x + p.s * (0.4f + 0.5f * (k % 3)), y), 0.02f * p.s)
    }
    if (p.night) lights.forEach { x ->
        val o = p.at(x, 0f)
        drawRect(
            Brush.verticalGradient(listOf(Color(0x66FFC56B), Color.Transparent), o.y, o.y + p.s * 1.1f),
            Offset(o.x - p.s * 0.1f, o.y), Size(p.s * 0.2f, p.s * 1.1f),
        )
    }
}

/** A snow-capped mountain: lit on its left, shaded on its right, snow down to [snow] of its height. */
internal fun DrawScope.summit(p: Pen, x: Float, left: Float, right: Float, h: Float, snow: Float = 0.5f, rock: Long = 0xFF7C8794) {
    val face = p.color(rock)
    val shade = lerp(face, Color.Black, 0.22f)
    shape(p, face, x - left to -0.03f, x - left * 0.55f to h * 0.42f, x - left * 0.3f to h * 0.74f, x to h, x + right * 0.28f to h * 0.7f, x + right * 0.6f to h * 0.38f, x + right to -0.03f)
    val dark = pathOf(p, listOf(x to h, x + right * 0.28f to h * 0.7f, x + right * 0.6f to h * 0.38f, x + right to -0.03f, x + right * 0.1f to -0.03f, x + right * 0.18f to h * 0.3f, x - left * 0.02f to h * 0.55f, x + right * 0.08f to h * 0.78f))
    drawPath(dark, shade)
    val white = if (p.night) lerp(Color(0xFFF4F7FB), Color(0xFF0B1226), 0.42f) else p.color(0xFFF7FAFD)
    val y = h * (1 - snow)
    fun l(q: Float) = x - left * (if (q > 0.74f) (1 - q) / 0.26f * 0.3f else 0.3f + (0.74f - q) / 0.32f * 0.25f)
    fun r(q: Float) = x + right * (if (q > 0.7f) (1 - q) / 0.3f * 0.28f else 0.28f + (0.7f - q) / 0.32f * 0.32f)
    val q = 1 - snow
    shape(
        p, white, l(q) to y, l((q + 1) / 2) to (y + h) / 2, x to h, r((q + 1) / 2) to (y + h) / 2, r(q) to y,
        x + (r(q) - x) * 0.6f to y + h * 0.1f, x + (r(q) - x) * 0.25f to y - h * 0.06f, x to y + h * 0.1f,
        x + (l(q) - x) * 0.35f to y - h * 0.08f, x + (l(q) - x) * 0.65f to y + h * 0.08f,
    )
    drawPath(pathOf(p, listOf(x to h, r((q + 1) / 2) to (y + h) / 2, r(q) to y, x + (r(q) - x) * 0.6f to y + h * 0.1f, x + right * 0.05f to y + h * 0.25f)), shade.copy(alpha = 0.3f))
}

/** Low rises in the ground's own color over the feet of a mountain, so it grows out of the land. */
internal fun DrawScope.foothills(p: Pen, x0: Float, x1: Float) {
    val n = ((x1 - x0) / 0.7f).toInt()
    val tops = (0..n).map { k -> x0 + (x1 - x0) * k / n to (if (k == 0 || k == n) -0.1f else 0.1f + (k * 5 % 3) * 0.13f) }
    hump(p, landColors(p.spec).third, x0 to -0.35f, *tops.toTypedArray(), x1 to -0.35f)
}

/** A dark larch or spruce. */
internal fun DrawScope.spruce(p: Pen, x: Float, y: Float, h: Float) {
    val c = p.color(0xFF2F5240)
    box(p, x - h * 0.04f, y, x + h * 0.04f, y + h * 0.2f, p.color(0xFF4A3A2C))
    cone(p, c, x, y + h * 0.14f, h * 0.27f, h * 0.5f)
    cone(p, lerp(c, Color.White, 0.06f), x, y + h * 0.38f, h * 0.2f, h * 0.42f)
    cone(p, lerp(c, Color.White, 0.1f), x, y + h * 0.6f, h * 0.14f, h * 0.4f)
}

/** Bands of color across a cliff or wall: each pair is a height and a color, filling up from there. */
internal fun DrawScope.strata(p: Pen, outline: Path, bands: List<Pair<Float, Color>>) {
    drawPath(outline, bands.first().second)
    clipPath(outline) {
        bands.drop(1).forEach { (y, c) ->
            val wavy = (0..24).map { i -> -6f + i * 0.5f to y + 0.05f * sin(i * 1.9f + y * 5) }
            drawPath(pathOf(p, wavy + listOf(6f to 9f, -6f to 9f)), c)
        }
    }
}

/** A horse with its rider up, or any four-legged animal: see the callers for what makes each one itself. */
internal fun DrawScope.beast(
    p: Pen, x: Float, y: Float, k: Float, dir: Float, coat: Color, dark: Color,
    leg: Float = 0.46f, girth: Float = 0.17f, neckX: Float = 0.66f, neckY: Float = 1.0f, neckW: Float = 0.16f, head: Float = 0.2f, headDrop: Float = 0.12f,
) {
    fun at(dx: Float, dy: Float) = p.at(x + dir * dx * k, y + dy * k)
    fun ln(c: Color, x0: Float, y0: Float, x1: Float, y1: Float, w: Float) = drawLine(c, at(x0, y0), at(x1, y1), w * k * p.s, StrokeCap.Round)
    ln(dark, -0.3f, leg, -0.35f, 0.02f, 0.06f)
    ln(dark, 0.28f, leg, 0.33f, 0.02f, 0.06f)
    ln(coat, -0.38f, leg + 0.05f, -0.4f, 0.02f, 0.07f)
    ln(coat, 0.36f, leg + 0.05f, 0.36f, 0.02f, 0.07f)
    val by = leg + girth * 0.8f
    oval(p, coat, x, y + by * k, 0.46f * k, girth * k)
    oval(p, coat, x - dir * 0.3f * k, y + (by + 0.02f) * k, 0.18f * k, girth * 0.95f * k)
    ln(coat, 0.34f, by + girth * 0.2f, neckX, neckY, neckW)
    ln(coat, neckX, neckY, neckX + head, neckY - headDrop, neckW * 0.72f)
    ln(dark, neckX - 0.02f, neckY + 0.04f, neckX - 0.03f, neckY + 0.12f, 0.04f)
}

/** A rider in a deel, facing [dir], on a horse standing at ([x], [y]); [k] is about the horse's length. */
internal fun DrawScope.rider(p: Pen, x: Float, y: Float, k: Float, dir: Float, horse: Color, horseDark: Color, deel: Color, sash: Color, hat: Color) {
    beast(p, x, y, k, dir, horse, horseDark)
    fun at(dx: Float, dy: Float) = x + dir * dx * k to y + dy * k
    line(p, horseDark, at(-0.45f, 0.62f).first, at(0f, 0.62f).second, at(-0.56f, 0.2f).first, at(0f, 0.2f).second, 0.07f * k)
    shape(p, deel, at(-0.16f, 0.62f), at(0.16f, 0.62f), at(0.11f, 1.12f), at(-0.1f, 1.12f))
    line(p, deel, at(0.04f, 0.7f).first, at(0f, 0.7f).second, at(0.1f, 0.36f).first, at(0f, 0.36f).second, 0.12f * k)
    box(p, x - 0.14f * k, y + 0.76f * k, x + 0.14f * k, y + 0.82f * k, sash)
    circle(p, p.color(0xFFC89470), x + dir * 0.01f * k, y + 1.21f * k, 0.085f * k)
    oval(p, hat, x + dir * 0.01f * k, y + 1.27f * k, 0.13f * k, 0.045f * k)
    dome(p, hat, x + dir * 0.01f * k, y + 1.28f * k, 0.08f * k, 0.1f * k)
}

/** A big wheel with [n] cabins. */
internal fun DrawScope.wheel(p: Pen, x: Float, y: Float, r: Float, n: Int, rim: Color, cabin: Color) {
    for (k in 0 until n) {
        val a = (2 * PI * k / n).toFloat()
        line(p, rim.copy(alpha = rim.alpha * 0.6f), x, y, x + cos(a) * r, y + sin(a) * r, 0.018f)
    }
    drawCircle(rim, r * p.s, p.at(x, y), style = Stroke(0.05f * p.s))
    drawCircle(rim, r * 0.9f * p.s, p.at(x, y), style = Stroke(0.02f * p.s))
    for (k in 0 until n) {
        val a = (2 * PI * k / n).toFloat()
        val cx = x + cos(a) * r
        val cy = y + sin(a) * r
        box(p, cx - 0.065f, cy - 0.11f, cx + 0.065f, cy + 0.02f, cabin)
    }
    circle(p, rim, x, y, 0.08f)
}

/** A slim round tower with balconies and a pointed or domed cap. */
internal fun DrawScope.minaret(p: Pen, x: Float, h: Float, w: Float, c: Color, cap: Color, domed: Boolean = false) {
    shape(p, c, x - w to 0f, x + w to 0f, x + w * 0.75f to h, x - w * 0.75f to h)
    box(p, x - w * 1.35f, h * 0.82f, x + w * 1.35f, h * 0.82f + 0.05f, c)
    if (domed) onion(p, cap, x, h, w * 1.1f) else cone(p, cap, x, h, w, w * 4.5f)
}

/** A square tower with a pointed roof. */
internal fun DrawScope.steeple(p: Pen, x: Float, half: Float, y0: Float, y1: Float, tip: Float, wall: Color, roof: Color) {
    box(p, x - half, y0, x + half, y1, wall)
    shape(p, roof, x - half * 1.12f to y1, x + half * 1.12f to y1, x to tip)
}

/** A small boat: hull, and a sail if [sail] is given. */
internal fun DrawScope.boat(p: Pen, x: Float, y: Float, k: Float, hull: Color, sail: Color? = null) {
    shape(p, hull, x - 0.5f * k to y + 0.16f * k, x + 0.55f * k to y + 0.18f * k, x + 0.36f * k to y - 0.04f * k, x - 0.36f * k to y - 0.04f * k)
    sail?.let {
        line(p, hull, x, y + 0.15f * k, x, y + 1.0f * k, 0.03f * k)
        shape(p, it, x + 0.03f * k to y + 0.26f * k, x + 0.42f * k to y + 0.26f * k, x + 0.03f * k to y + 0.98f * k)
        shape(p, it, x - 0.03f * k to y + 0.26f * k, x - 0.3f * k to y + 0.26f * k, x - 0.03f * k to y + 0.85f * k)
    }
}
