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
import kotlin.math.cosh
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
        Landmark.STATUE_OF_LIBERTY -> statueOfLiberty(p)
        Landmark.GOLDEN_GATE -> goldenGate(p)
        Landmark.CAPITOL -> capitol(p)
        Landmark.SPACE_NEEDLE -> spaceNeedle(p)
        Landmark.GATEWAY_ARCH -> gatewayArch(p)
        Landmark.WILLIS_TOWER -> willisTower(p)
        Landmark.PALMS -> palms(p)
        Landmark.SKYLINE -> skyline(p)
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

// ---- United States ----

/** Rows and columns of windows: dark by day; at night most are lit, in a fixed pattern. */
private fun DrawScope.windowGrid(p: Pen, x0: Float, x1: Float, y0: Float, y1: Float, cols: Int, rows: Int, seed: Int = 0) {
    val cw = (x1 - x0) / cols
    val rh = (y1 - y0) / rows
    val unlit = p.color(0xFF3E444C).copy(alpha = 0.55f)
    for (c in 0 until cols) {
        for (r in 0 until rows) {
            val lit = p.night && (c * 7 + r * 13 + seed) % 5 != 0
            val color = if (lit) Color(0xFFFFD58A) else if (p.night) Color.Transparent else unlit
            val x = x0 + c * cw
            val y = y0 + r * rh
            box(p, x + cw * 0.25f, y + rh * 0.25f, x + cw * 0.75f, y + rh * 0.7f, color)
        }
    }
}

// New York: the Statue of Liberty on her pedestal.
private fun DrawScope.statueOfLiberty(p: Pen) {
    val stone = p.color(0xFFC9BBA0)
    val stoneShade = p.color(0xFFB2A385)
    val copper = p.color(0xFF6FA58F)
    val copperShade = p.color(0xFF578C77)
    val flame = if (p.night) Color(0xFFFFC94D) else p.color(0xFFE8B04A)
    box(p, -1.0f, 0f, 1.0f, 0.18f, stoneShade)
    box(p, -0.38f, 0.18f, 0.38f, 1.2f, stone)
    box(p, -0.46f, 1.12f, 0.46f, 1.28f, stoneShade)
    box(p, -0.1f, 0.45f, 0.1f, 0.85f, p.window)
    // Robe, tablet arm and the raised torch arm.
    shape(p, copper, -0.27f to 1.28f, 0.27f to 1.28f, 0.17f to 2.3f, -0.17f to 2.3f)
    drawLine(copperShade, p.at(-0.06f, 1.32f), p.at(-0.03f, 2.2f), 0.03f * p.s)
    drawLine(copperShade, p.at(0.1f, 1.32f), p.at(0.07f, 2.2f), 0.03f * p.s)
    box(p, -0.34f, 1.85f, -0.14f, 2.18f, copperShade)
    drawLine(copper, p.at(0.12f, 2.22f), p.at(0.3f, 3.0f), 0.11f * p.s, StrokeCap.Round)
    box(p, 0.25f, 2.98f, 0.37f, 3.08f, copper)
    if (p.night) {
        drawCircle(
            Brush.radialGradient(listOf(flame.copy(alpha = 0.5f), Color.Transparent), p.at(0.31f, 3.16f), 0.5f * p.s),
            0.5f * p.s,
            p.at(0.31f, 3.16f),
        )
    }
    circle(p, flame, 0.31f, 3.15f, 0.08f)
    // Head with the seven-rayed crown.
    circle(p, copper, 0f, 2.42f, 0.12f)
    for (k in 0 until 7) {
        val a = Math.toRadians(20.0 + k * 23.0)
        val dx = kotlin.math.cos(a).toFloat()
        val dy = kotlin.math.sin(a).toFloat()
        drawLine(copper, p.at(dx * 0.1f, 2.45f + dy * 0.1f), p.at(dx * 0.26f, 2.45f + dy * 0.26f), 0.035f * p.s, StrokeCap.Round)
    }
}

// San Francisco: the Golden Gate Bridge over the water.
private fun DrawScope.goldenGate(p: Pen) {
    val orange = p.color(0xFFC0432F)
    val water = p.color(0xFF5F86A8)
    box(p, -6f, -1.2f, 8f, 0.1f, water)
    val deckY = 0.85f
    val towers = listOf(-1.1f, 1.7f)
    val top = 2.7f
    // Main cable between the towers, and the side cables down to the shore.
    val cable = Path().apply {
        val a = p.at(-5f, deckY + 0.1f)
        moveTo(a.x, a.y)
        val c0 = p.at(-2.4f, deckY + 0.4f)
        val t0 = p.at(towers[0], top)
        quadraticTo(c0.x, c0.y, t0.x, t0.y)
        val mid = p.at((towers[0] + towers[1]) / 2, deckY - 1.0f)
        val t1 = p.at(towers[1], top)
        quadraticTo(mid.x, mid.y, t1.x, t1.y)
        val c1 = p.at(3.2f, deckY + 0.4f)
        val b = p.at(6f, deckY + 0.1f)
        quadraticTo(c1.x, c1.y, b.x, b.y)
    }
    // Hangers: thin vertical lines from cable to deck across the main span.
    var x = towers[0] + 0.15f
    while (x < towers[1] - 0.1f) {
        val u = (x - towers[0]) / (towers[1] - towers[0])
        // The quadratic's height at u, with its control point at deckY - 1.0.
        val y = (1 - u) * (1 - u) * top + 2 * u * (1 - u) * (deckY - 1.0f) + u * u * top
        drawLine(orange.copy(alpha = 0.7f), p.at(x, deckY), p.at(x, y), 0.015f * p.s)
        x += 0.14f
    }
    drawPath(cable, orange, style = Stroke(0.05f * p.s))
    box(p, -6f, deckY - 0.1f, 8f, deckY, orange)
    towers.forEach { t ->
        box(p, t - 0.2f, -0.2f, t - 0.08f, top, orange)
        box(p, t + 0.08f, -0.2f, t + 0.2f, top, orange)
        listOf(1.35f, 1.95f, 2.5f).forEach { y -> box(p, t - 0.2f, y, t + 0.2f, y + 0.1f, orange) }
    }
    if (p.night) {
        var lx = -5f
        while (lx < 6f) {
            circle(p, Color(0xFFFFD58A), lx, deckY + 0.03f, 0.025f)
            lx += 0.3f
        }
    }
}

// Washington, D.C.: the Capitol.
private fun DrawScope.capitol(p: Pen) {
    // Floodlit at night, so it stays pale instead of darkening with the hills.
    val white = if (p.night) Color(0xFFD9D3C3) else p.color(0xFFF2F0EA)
    val shade = if (p.night) Color(0xFFB3AC9A) else p.color(0xFFD6D2C8)
    box(p, -2.0f, 0f, 2.0f, 0.55f, white)
    box(p, -2.0f, 0.5f, 2.0f, 0.58f, shade)
    windowGrid(p, -1.9f, -0.75f, 0.05f, 0.5f, 6, 2, seed = 1)
    windowGrid(p, 0.75f, 1.9f, 0.05f, 0.5f, 6, 2, seed = 4)
    box(p, -0.7f, 0f, 0.7f, 0.8f, white)
    for (k in 0..6) {
        val x = -0.54f + k * 0.18f
        box(p, x - 0.025f, 0.05f, x + 0.025f, 0.72f, shade)
    }
    shape(p, shade, -0.55f to 0.8f, 0.55f to 0.8f, 0f to 1.0f)
    // The dome: a tall oval half hidden by the colonnaded drum below it.
    drawOval(white, p.at(-0.46f, 2.0f), Size(0.92f * p.s, 1.1f * p.s))
    box(p, -0.5f, 0.95f, 0.5f, 1.45f, white)
    for (k in 0..8) {
        val x = -0.44f + k * 0.11f
        box(p, x - 0.018f, 1.0f, x + 0.018f, 1.4f, shade)
    }
    box(p, -0.52f, 1.4f, 0.52f, 1.47f, shade)
    box(p, -0.07f, 1.96f, 0.07f, 2.18f, white)
    circle(p, shade, 0f, 2.22f, 0.05f)
}

// Seattle: the Space Needle.
private fun DrawScope.spaceNeedle(p: Pen) {
    val white = p.color(0xFFEEF0F2)
    val shade = p.color(0xFFC9CED4)
    val gold = p.color(0xFFD9A441)
    val tower = pathOf(
        p,
        symmetric(listOf(-0.45f to 0f, -0.07f to 1.55f, -0.07f to 2.0f, -0.16f to 2.6f, 0f to 2.6f)),
    )
    val gap = pathOf(p, listOf(-0.3f to 0f, 0.3f to 0f, 0f to 1.25f))
    drawPath(Path.combine(PathOperation.Difference, tower, gap), white)
    // The waist ring.
    box(p, -0.25f, 1.48f, 0.25f, 1.55f, shade)
    // The saucer top house.
    shape(p, white, *symmetric(listOf(-0.32f to 2.55f, -0.8f to 2.72f, -0.74f to 2.84f, -0.28f to 2.98f, 0f to 2.98f)).toTypedArray())
    box(p, -0.62f, 2.7f, 0.62f, 2.76f, p.window)
    shape(p, gold, -0.28f to 2.98f, 0.28f to 2.98f, 0.1f to 3.08f, -0.1f to 3.08f)
    box(p, -0.02f, 3.08f, 0.02f, 3.6f, shade)
}

// St. Louis: the Gateway Arch, a weighted catenary.
private fun DrawScope.gatewayArch(p: Pen) {
    val steel = if (p.night) Color(0xFFB7C0CC) else p.color(0xFFC7CDD3)
    val highlight = Color.White.copy(alpha = if (p.night) 0.15f else 0.45f)
    fun curve(halfWidth: Float, height: Float, steps: Int = 30): List<Pair<Float, Float>> {
        val k = 1.6f
        val edge = cosh(k * halfWidth) - 1
        return (0..steps).map { i ->
            val x = -halfWidth + 2 * halfWidth * i / steps
            x to height * (1 - (cosh(k * x) - 1) / edge)
        }
    }
    val outer = curve(1.45f, 3.1f)
    val inner = curve(1.2f, 2.85f).reversed()
    drawPath(pathOf(p, outer + inner), steel)
    // A light edge along the sunlit side.
    val line = curve(1.33f, 2.98f)
    for (i in 0 until line.size / 2) {
        val (x0, y0) = line[i]
        val (x1, y1) = line[i + 1]
        drawLine(highlight, p.at(x0, y0), p.at(x1, y1), 0.03f * p.s)
    }
}

// Chicago: Willis Tower, black and stepped, with two antennas.
private fun DrawScope.willisTower(p: Pen) {
    val black = p.color(0xFF2D2F33)
    val grey = p.color(0xFF7D8590)
    val greyLight = p.color(0xFFA4ABB4)
    box(p, -1.25f, 0f, -0.65f, 1.1f, greyLight)
    windowGrid(p, -1.2f, -0.7f, 0.05f, 1.05f, 3, 7, seed = 2)
    box(p, 0.6f, 0f, 1.05f, 1.5f, grey)
    windowGrid(p, 0.63f, 1.02f, 0.05f, 1.45f, 2, 9, seed = 3)
    box(p, 1.1f, 0f, 1.55f, 0.85f, greyLight)
    windowGrid(p, 1.13f, 1.52f, 0.05f, 0.8f, 2, 5, seed = 5)
    box(p, -0.5f, 0f, 0.5f, 1.7f, black)
    box(p, -0.5f, 1.7f, 0.2f, 2.4f, black)
    box(p, -0.22f, 2.4f, 0.2f, 3.05f, black)
    box(p, -0.22f, 3.05f, 0.0f, 3.3f, black)
    windowGrid(p, -0.45f, 0.45f, 0.08f, 1.65f, 5, 12, seed = 7)
    windowGrid(p, -0.45f, 0.15f, 1.75f, 2.35f, 3, 5, seed = 8)
    windowGrid(p, -0.18f, 0.16f, 2.45f, 3.0f, 2, 4, seed = 9)
    val antenna = p.color(0xFFE8E9EB)
    box(p, -0.17f, 3.3f, -0.14f, 3.95f, antenna)
    box(p, -0.05f, 3.3f, -0.02f, 3.85f, antenna)
    if (p.night) {
        circle(p, Color(0xFFFF5A4A), -0.155f, 3.97f, 0.04f)
        circle(p, Color(0xFFFF5A4A), -0.035f, 3.87f, 0.04f)
    }
}

/** A palm tree whose trunk leans [lean] and whose crown is [height] above the ground. */
private fun DrawScope.palm(p: Pen, x: Float, height: Float, lean: Float) {
    val trunk = p.color(0xFF8A6A4A)
    val leaf = p.color(0xFF3F8A4E)
    val top = p.at(x + lean, height)
    val trunkPath = Path().apply {
        val b = p.at(x, 0f)
        moveTo(b.x, b.y)
        val c = p.at(x + lean * 0.2f, height * 0.6f)
        quadraticTo(c.x, c.y, top.x, top.y)
    }
    drawPath(trunkPath, trunk, style = Stroke(0.09f * p.s, cap = StrokeCap.Round))
    // Fronds arc out from the crown and droop at the ends.
    listOf(-0.75f to -0.35f, -0.55f to 0.05f, -0.15f to 0.25f, 0.2f to 0.22f, 0.6f to 0.0f, 0.8f to -0.4f).forEach { (dx, dy) ->
        val frond = Path().apply {
            moveTo(top.x, top.y)
            val c = p.at(x + lean + dx * 0.6f, height + 0.3f + dy * 0.3f)
            val end = p.at(x + lean + dx, height + dy)
            quadraticTo(c.x, c.y, end.x, end.y)
        }
        drawPath(frond, leaf, style = Stroke(0.07f * p.s, cap = StrokeCap.Round))
    }
    circle(p, p.color(0xFF6B4A2E), x + lean, height - 0.03f, 0.06f)
}

// Los Angeles, Miami and Honolulu: palms in front of low pastel buildings.
private fun DrawScope.palms(p: Pen) {
    box(p, -1.7f, 0f, -0.5f, 0.6f, p.color(0xFFF1D9A6))
    windowGrid(p, -1.65f, -0.55f, 0.05f, 0.55f, 5, 2, seed = 1)
    box(p, 0.2f, 0f, 1.7f, 0.85f, p.color(0xFFE8B4A8))
    windowGrid(p, 0.25f, 1.65f, 0.05f, 0.8f, 6, 3, seed = 6)
    box(p, 0.2f, 0.85f, 1.7f, 0.92f, p.color(0xFFF7F1E6))
    palm(p, -1.1f, 1.9f, 0.25f)
    palm(p, 0.05f, 2.4f, -0.2f)
    palm(p, 1.0f, 1.6f, 0.15f)
}

// Any other American city: downtown towers of different heights.
private fun DrawScope.skyline(p: Pen) {
    listOf(
        Triple(-1.7f to -1.2f, 1.2f, 0xFF9AA3AD),
        Triple(-1.15f to -0.6f, 2.1f, 0xFF6F7A87),
        Triple(-0.55f to -0.05f, 1.55f, 0xFFB5BCC4),
        Triple(0.0f to 0.6f, 2.7f, 0xFF56616E),
        Triple(0.65f to 1.1f, 1.8f, 0xFF8792A0),
        Triple(1.15f to 1.7f, 1.0f, 0xFFA7AFB8),
    ).forEachIndexed { i, (span, h, color) ->
        val (x0, x1) = span
        box(p, x0, 0f, x1, h, p.color(color))
        windowGrid(p, x0 + 0.04f, x1 - 0.04f, 0.06f, h - 0.08f, 3, (h / 0.16f).toInt(), seed = i * 3)
    }
    // A spire on the tallest.
    box(p, 0.28f, 2.7f, 0.32f, 3.2f, p.color(0xFF56616E))
}
