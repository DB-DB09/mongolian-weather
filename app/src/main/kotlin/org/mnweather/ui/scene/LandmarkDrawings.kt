package org.mnweather.ui.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import org.mnweather.data.Condition
import org.mnweather.data.Landmark
import kotlin.math.min

/**
 * City and country buildings for the weather picture, drawn in code like the ger.
 * Coordinates are in building units: x from the building's centre, y up from the ground.
 * Colors darken at night and grey under cloud, the same way the hills do, while windows
 * and floodlit parts glow at night.
 */
internal fun DrawScope.drawLandmark(spec: SceneSpec) {
    val p = Pen(size.width * 0.27f, size.height * 0.86f, min(size.width, size.height) * 0.1f, spec)
    when (spec.landmark) {
        Landmark.GER -> Unit // drawn by drawGer, which also adds stove smoke
        Landmark.TEMPLE_OF_HEAVEN -> templeOfHeaven(p)
        Landmark.PAGODA -> pagoda(p)
        Landmark.SAINT_BASILS -> saintBasils(p)
        Landmark.ONION_DOMES -> onionDomeChurch(p)
        Landmark.BAYTEREK -> bayterek(p)
        Landmark.COLOSSEUM -> colosseum(p)
        Landmark.BIG_BEN -> bigBen(p)
        Landmark.EIFFEL_TOWER -> eiffelTower(p)
        Landmark.TOWN -> town(p)
    }
}

private class Pen(val cx: Float, val gy: Float, val s: Float, val spec: SceneSpec) {
    val night get() = !spec.isDay

    fun at(x: Float, y: Float) = Offset(cx + x * s, gy - y * s)

    /** A building color under today's sky. */
    fun color(argb: Long): Color {
        var c = Color(argb)
        if (spec.condition !in OPEN_SKY) c = lerp(c, Color(0xFF6B7380), 0.2f)
        if (night) c = lerp(c, Color(0xFF0B1226), 0.6f)
        return c
    }

    /** Dark glass by day, warm light at night. */
    val window get() = if (night) Color(0xFFFFC56B) else color(0xFF4A4540)

    private companion object {
        val OPEN_SKY = setOf(Condition.CLEAR, Condition.PARTLY_CLOUDY, Condition.WIND, Condition.HAZE)
    }
}

private fun DrawScope.box(p: Pen, x0: Float, y0: Float, x1: Float, y1: Float, c: Color) =
    drawRect(c, p.at(x0, y1), Size((x1 - x0) * p.s, (y1 - y0) * p.s))

private fun pathOf(p: Pen, points: List<Pair<Float, Float>>) = Path().apply {
    points.forEachIndexed { i, (x, y) ->
        val o = p.at(x, y)
        if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
    }
    close()
}

private fun DrawScope.shape(p: Pen, c: Color, vararg points: Pair<Float, Float>) = drawPath(pathOf(p, points.toList()), c)

/** A shape that's the same on both sides: give the left half, bottom to top, ending on the centre line. */
private fun symmetric(left: List<Pair<Float, Float>>): List<Pair<Float, Float>> =
    left + left.dropLast(1).reversed().map { (x, y) -> -x to y }

private fun DrawScope.circle(p: Pen, c: Color, x: Float, y: Float, r: Float) = drawCircle(c, r * p.s, p.at(x, y))

/** A Chinese roof: sides that sag inward, so the eaves flare out. A top half-width of 0 makes a cone. */
private fun DrawScope.flaredRoof(p: Pen, c: Color, baseHalf: Float, baseY: Float, topHalf: Float, topY: Float) {
    val sag = (baseHalf - topHalf) * 0.15f
    val lift = baseY + (topY - baseY) * 0.35f
    val path = Path().apply {
        val a = p.at(-baseHalf, baseY)
        moveTo(a.x, a.y)
        val l = p.at(-topHalf - sag, lift)
        val tl = p.at(-topHalf, topY)
        quadraticTo(l.x, l.y, tl.x, tl.y)
        val tr = p.at(topHalf, topY)
        lineTo(tr.x, tr.y)
        val r = p.at(topHalf + sag, lift)
        val b = p.at(baseHalf, baseY)
        quadraticTo(r.x, r.y, b.x, b.y)
        close()
    }
    drawPath(path, c)
}

/** An onion dome sitting on [baseY]; its tip is at baseY + 2.2r. */
private fun DrawScope.onion(p: Pen, c: Color, x: Float, baseY: Float, r: Float) {
    val path = Path().apply {
        val b0 = p.at(x - r * 0.7f, baseY)
        moveTo(b0.x, b0.y)
        val c1 = p.at(x - r * 1.35f, baseY + r * 0.7f)
        val c2 = p.at(x - r * 0.1f, baseY + r * 1.4f)
        val tip = p.at(x, baseY + r * 2.2f)
        cubicTo(c1.x, c1.y, c2.x, c2.y, tip.x, tip.y)
        val d1 = p.at(x + r * 0.1f, baseY + r * 1.4f)
        val d2 = p.at(x + r * 1.35f, baseY + r * 0.7f)
        val b1 = p.at(x + r * 0.7f, baseY)
        cubicTo(d1.x, d1.y, d2.x, d2.y, b1.x, b1.y)
        close()
    }
    drawPath(path, c)
    // A soft highlight on the left of the bulb.
    circle(p, Color.White.copy(alpha = if (p.night) 0.08f else 0.22f), x - r * 0.35f, baseY + r * 0.8f, r * 0.22f)
}

private fun DrawScope.cross(p: Pen, c: Color, x: Float, y: Float, height: Float) {
    val w = 0.035f * p.s
    drawLine(c, p.at(x, y), p.at(x, y + height), w, StrokeCap.Round)
    drawLine(c, p.at(x - height * 0.25f, y + height * 0.65f), p.at(x + height * 0.25f, y + height * 0.65f), w, StrokeCap.Round)
}

// ---- Beijing: the Hall of Prayer for Good Harvests ----

private fun DrawScope.templeOfHeaven(p: Pen) {
    val marble = p.color(0xFFEDEAE2)
    val marbleShade = p.color(0xFFD3CEC2)
    val red = p.color(0xFFA8322A)
    val blue = p.color(0xFF2F5597)
    val gold = p.color(0xFFE0B04A)
    // Three round marble terraces.
    box(p, -1.6f, 0f, 1.6f, 0.12f, marbleShade)
    box(p, -1.4f, 0.12f, 1.4f, 0.24f, marble)
    box(p, -1.2f, 0.24f, 1.2f, 0.36f, marbleShade)
    // Red walls with lattice doors, under three blue roofs.
    box(p, -0.85f, 0.36f, 0.85f, 0.78f, red)
    for (i in -3..3) box(p, i * 0.22f - 0.025f, 0.42f, i * 0.22f + 0.025f, 0.72f, gold.copy(alpha = 0.55f))
    box(p, -0.14f, 0.36f, 0.14f, 0.66f, p.window)
    flaredRoof(p, blue, 1.25f, 0.76f, 0.72f, 1.0f)
    box(p, -0.68f, 1.0f, 0.68f, 1.24f, red)
    flaredRoof(p, blue, 1.0f, 1.22f, 0.52f, 1.46f)
    box(p, -0.48f, 1.46f, 0.48f, 1.66f, red)
    flaredRoof(p, blue, 0.78f, 1.64f, 0f, 2.08f)
    box(p, -0.025f, 2.04f, 0.025f, 2.14f, gold)
    circle(p, gold, 0f, 2.18f, 0.08f)
}

// ---- China: a pagoda ----

private fun DrawScope.pagoda(p: Pen) {
    val stone = p.color(0xFFCFC7B8)
    val wall = p.color(0xFFB4473A)
    val roof = p.color(0xFF3E4B48)
    val gold = p.color(0xFFD9A93A)
    box(p, -0.9f, 0f, 0.9f, 0.14f, stone)
    var y = 0.14f
    for (i in 0 until 5) {
        val half = 0.6f - i * 0.08f
        val h = 0.42f - i * 0.03f
        box(p, -half, y, half, y + h, wall)
        box(p, -0.08f, y + 0.06f, 0.08f, y + h * 0.7f, p.window)
        y += h
        val eave = half + 0.38f
        flaredRoof(p, roof, eave, y - 0.04f, half * 0.75f, y + 0.16f)
        // Upturned eave tips.
        shape(p, roof, (-eave - 0.08f) to (y + 0.06f), (-eave + 0.16f) to (y - 0.04f), (-eave + 0.2f) to (y + 0.03f))
        shape(p, roof, (eave + 0.08f) to (y + 0.06f), (eave - 0.16f) to (y - 0.04f), (eave - 0.2f) to (y + 0.03f))
        y += 0.16f
    }
    box(p, -0.03f, y, 0.03f, y + 0.45f, gold)
    for (k in 1..3) circle(p, gold, 0f, y + k * 0.1f, 0.07f)
}

// ---- Moscow: Saint Basil's Cathedral ----

private fun DrawScope.saintBasils(p: Pen) {
    val brick = p.color(0xFFB0503A)
    val white = p.color(0xFFEDE6DA)
    val gold = p.color(0xFFD9A93A)
    box(p, -1.6f, 0f, 1.6f, 0.55f, brick)
    box(p, -1.6f, 0.5f, 1.6f, 0.57f, white)
    for (k in 0..6) {
        val x = -1.2f + k * 0.4f
        box(p, x - 0.06f, 0.15f, x + 0.06f, 0.38f, p.window)
    }
    // The tall tent-roofed tower in the middle, behind the domes.
    box(p, -0.28f, 0.55f, 0.28f, 1.5f, brick)
    box(p, -0.28f, 1.2f, 0.28f, 1.26f, white)
    shape(p, p.color(0xFF3F7F5A), -0.32f to 1.5f, 0.32f to 1.5f, 0f to 2.3f)
    onion(p, gold, 0f, 2.22f, 0.1f)
    // Four domes, each a different color.
    listOf(
        Triple(-1.15f, 1.0f, 0xFF2E8B57),
        Triple(-0.6f, 1.25f, 0xFF2F6DB5),
        Triple(0.6f, 1.2f, 0xFFE0B43A),
        Triple(1.15f, 0.95f, 0xFFC0392B),
    ).forEach { (x, top, color) ->
        box(p, x - 0.17f, 0.55f, x + 0.17f, top, brick)
        box(p, x - 0.17f, top - 0.1f, x + 0.17f, top - 0.05f, white)
        onion(p, p.color(color), x, top, 0.23f)
        cross(p, gold, x, top + 0.5f, 0.22f)
    }
}

// ---- Russia: a white church with golden domes ----

private fun DrawScope.onionDomeChurch(p: Pen) {
    val wall = p.color(0xFFF2EFE8)
    val gold = p.color(0xFFD9A93A)
    val roof = p.color(0xFF4E6B5A)
    box(p, -1.1f, 0f, 1.1f, 0.85f, wall)
    shape(p, roof, -1.18f to 0.85f, 1.18f to 0.85f, 0.9f to 1.0f, -0.9f to 1.0f)
    listOf(-0.7f, -0.35f, 0.35f, 0.7f).forEach { x -> box(p, x - 0.07f, 0.3f, x + 0.07f, 0.62f, p.window) }
    box(p, -0.14f, 0f, 0.14f, 0.45f, p.color(0xFF6B4A33))
    listOf(-0.72f, 0.72f).forEach { x ->
        box(p, x - 0.15f, 1.0f, x + 0.15f, 1.3f, wall)
        onion(p, gold, x, 1.3f, 0.22f)
        cross(p, gold, x, 1.3f + 0.48f, 0.24f)
    }
    box(p, -0.3f, 1.0f, 0.3f, 1.5f, wall)
    box(p, -0.05f, 1.15f, 0.05f, 1.38f, p.window)
    onion(p, gold, 0f, 1.5f, 0.4f)
    cross(p, gold, 0f, 1.5f + 0.86f, 0.34f)
}

// ---- Astana: Bayterek ----

private fun DrawScope.bayterek(p: Pen) {
    val white = p.color(0xFFEFF2F5)
    val shade = p.color(0xFFC3CBD4)
    val gold = Color(0xFFF0B941).let { if (p.night) it else p.color(0xFFF0B941) }
    box(p, -0.6f, 0f, 0.6f, 0.1f, p.color(0xFFBFC6CE))
    // A slim trunk opening into branches that hold the golden sphere.
    val trunk = symmetric(
        listOf(
            -0.24f to 0.1f, -0.12f to 1.4f, -0.09f to 2.3f, -0.2f to 2.7f, -0.45f to 2.95f,
            -0.62f to 3.08f, -0.55f to 3.12f, -0.3f to 2.97f, 0f to 2.88f,
        ),
    )
    drawPath(pathOf(p, trunk), white)
    // Lattice lines down the trunk.
    for (k in 0 until 7) {
        val y = 0.25f + k * 0.3f
        drawLine(shade, p.at(-0.2f + k * 0.012f, y), p.at(0.18f - k * 0.012f, y + 0.22f), 0.025f * p.s)
    }
    if (p.night) {
        drawCircle(
            Brush.radialGradient(listOf(gold.copy(alpha = 0.45f), Color.Transparent), p.at(0f, 3.2f), 0.9f * p.s),
            0.9f * p.s,
            p.at(0f, 3.2f),
        )
    }
    circle(p, gold, 0f, 3.2f, 0.32f)
    circle(p, Color.White.copy(alpha = 0.35f), -0.1f, 3.3f, 0.09f)
}

// ---- Rome: the Colosseum ----

private fun DrawScope.colosseum(p: Pen) {
    val stone = p.color(0xFFD9C49C)
    val arch = if (p.night) Color(0xFFE8A85A) else p.color(0xFF8C7653)
    // The outer wall stands full height on the left and is broken away on the right.
    shape(
        p, stone,
        -1.8f to 0f, -1.8f to 1.5f, 0.3f to 1.5f, 0.38f to 1.3f, 0.55f to 1.22f, 0.8f to 1.18f,
        0.88f to 0.98f, 1.35f to 0.88f, 1.42f to 0.66f, 1.8f to 0.55f, 1.8f to 0f,
    )
    fun wallTop(x: Float) = when {
        x < 0.3f -> 1.5f
        x < 0.8f -> 1.18f
        x < 1.35f -> 0.88f
        else -> 0.55f
    }
    val rows = listOf(0.08f to 0.4f, 0.5f to 0.82f, 0.92f to 1.2f)
    var x = -1.62f
    while (x < 1.7f) {
        rows.forEach { (y0, y1) ->
            if (y1 < wallTop(x) - 0.04f) {
                box(p, x - 0.11f, y0, x + 0.11f, y1 - 0.1f, arch)
                circle(p, arch, x, y1 - 0.1f, 0.11f)
            }
        }
        // The solid top storey has small square windows instead of arches.
        if (1.42f < wallTop(x) - 0.04f && ((x + 1.62f) / 0.36f).toInt() % 2 == 0) {
            box(p, x - 0.06f, 1.28f, x + 0.06f, 1.38f, arch)
        }
        x += 0.36f
    }
}

// ---- London: Big Ben and the Houses of Parliament ----

private fun DrawScope.bigBen(p: Pen) {
    val stone = p.color(0xFFCDB27E)
    val stoneShade = p.color(0xFFB0965F)
    val roof = p.color(0xFF3D4756)
    val face = if (p.night) Color(0xFFFFE6A3) else p.color(0xFFF4F1E8)
    // Parliament, low and long behind the tower.
    box(p, 0.3f, 0f, 2.0f, 0.95f, stone)
    var x = 0.5f
    // Stop while a window still fits inside the building's right end.
    while (x + 0.2f < 1.95f) {
        shape(p, stone, (x - 0.05f) to 0.95f, (x + 0.05f) to 0.95f, x to 1.15f)
        box(p, x + 0.12f, 0.2f, x + 0.2f, 0.45f, p.window)
        box(p, x + 0.12f, 0.58f, x + 0.2f, 0.8f, p.window)
        x += 0.35f
    }
    // The tower.
    box(p, -0.32f, 0f, 0.32f, 2.4f, stone)
    box(p, -0.13f, 0.1f, -0.08f, 2.3f, stoneShade)
    box(p, 0.08f, 0.1f, 0.13f, 2.3f, stoneShade)
    box(p, -0.4f, 2.4f, 0.4f, 3.0f, stone)
    circle(p, face, 0f, 2.7f, 0.27f)
    drawCircle(roof, 0.27f * p.s, p.at(0f, 2.7f), style = Stroke(0.035f * p.s))
    drawLine(roof, p.at(0f, 2.7f), p.at(-0.1f, 2.8f), 0.03f * p.s, StrokeCap.Round)
    drawLine(roof, p.at(0f, 2.7f), p.at(0.15f, 2.79f), 0.025f * p.s, StrokeCap.Round)
    box(p, -0.32f, 3.0f, 0.32f, 3.35f, stone)
    box(p, -0.2f, 3.07f, -0.06f, 3.28f, roof)
    box(p, 0.06f, 3.07f, 0.2f, 3.28f, roof)
    shape(p, roof, -0.38f to 3.35f, 0.38f to 3.35f, 0.22f to 3.7f, 0f to 4.25f, -0.22f to 3.7f)
    listOf(-0.36f, 0.36f).forEach { cx -> shape(p, roof, (cx - 0.05f) to 3.35f, (cx + 0.05f) to 3.35f, cx to 3.62f) }
}

// ---- Paris: the Eiffel Tower ----

private fun DrawScope.eiffelTower(p: Pen) {
    // Floodlit gold at night.
    val iron = if (p.night) Color(0xFFC9913A) else p.color(0xFF6E5444)
    val outline = Path().apply {
        addPath(
            pathOf(
                p,
                symmetric(
                    listOf(
                        -1.05f to 0f, -0.78f to 0.5f, -0.6f to 0.95f, -0.38f to 1.9f, -0.2f to 2.8f,
                        -0.08f to 3.6f, -0.03f to 3.9f, 0f to 3.9f,
                    ),
                ),
            ),
        )
    }
    val center = p.at(0f, 0f)
    val arch = Path().apply {
        addOval(Rect(center, Size(1.24f * p.s, 1.2f * p.s)).translate(-0.62f * p.s, -0.6f * p.s))
    }
    drawPath(Path.combine(PathOperation.Difference, outline, arch), iron)
    // Lattice crossings between the first and second platforms.
    val lattice = lerp(iron, Color.White, 0.25f).copy(alpha = 0.6f)
    drawLine(lattice, p.at(-0.55f, 1.0f), p.at(0.36f, 1.86f), 0.025f * p.s)
    drawLine(lattice, p.at(0.55f, 1.0f), p.at(-0.36f, 1.86f), 0.025f * p.s)
    box(p, -0.72f, 0.92f, 0.72f, 1.02f, iron)
    box(p, -0.45f, 1.88f, 0.45f, 1.96f, iron)
    box(p, -0.12f, 3.55f, 0.12f, 3.62f, iron)
    box(p, -0.015f, 3.9f, 0.015f, 4.3f, iron)
}

// ---- Anywhere else: a few houses ----

private fun DrawScope.town(p: Pen) {
    listOf(
        listOf(-1.35f, 0.7f, 0.55f) to (0xFFE8DFCF to 0xFF9C5B45),
        listOf(-0.45f, 0.95f, 0.85f) to (0xFFD9CDB8 to 0xFF6E6A73),
        listOf(0.55f, 0.65f, 0.5f) to (0xFFEFE8DA to 0xFFA86B4A),
        listOf(1.35f, 0.8f, 0.7f) to (0xFFDCD3C2 to 0xFF5F6A78),
    ).forEach { (dims, colors) ->
        val (x, w, h) = dims
        val half = w / 2
        box(p, x + half * 0.4f, h, x + half * 0.65f, h + w * 0.42f, p.color(0xFF7A6E66)) // chimney
        box(p, x - half, 0f, x + half, h, p.color(colors.first))
        shape(p, p.color(colors.second), (x - half - 0.08f) to h, (x + half + 0.08f) to h, x to (h + w * 0.45f))
        box(p, x - 0.09f, h * 0.45f, x + 0.09f, h * 0.75f, p.window)
    }
}
