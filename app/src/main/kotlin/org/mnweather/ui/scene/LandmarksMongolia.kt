package org.mnweather.ui.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/* Mongolia's sights, province by province, and those of the Mongolian and Siberian lands around it. */

private fun Pen.stone() = lit(0xFFD8D1C2, 0xFFCFC8B8)
private fun Pen.whitewash() = lit(0xFFF1EEE6, 0xFFD8D2C4)
private fun Pen.plasterShade() = lit(0xFFD3CEC2, 0xFFAFA899)
private fun Pen.gold() = lit(0xFFE0B04A, 0xFFFFC94D)
private fun Pen.templeRed() = lit(0xFF9A3B2A, 0xFF9A3B2A)
private val Pen.skyBlue get() = lit(0xFF2F7FD0, 0xFF3E78B8)

/** A hillside in the land's own color, a shade darker so its outline shows. */
private fun Pen.hillside(darker: Float = 0.14f) = lerp(landColors(spec).second, Color.Black, darker)

/** A stone cairn with a pole of blue silk scarves. */
private fun DrawScope.cairn(p: Pen, x: Float, y: Float, k: Float) {
    hump(p, p.color(0xFF8F8A80), x - 0.5f * k to y, x - 0.3f * k to y + 0.3f * k, x to y + 0.62f * k, x + 0.3f * k to y + 0.3f * k, x + 0.5f * k to y)
    listOf(-0.22f to 0.08f, 0.05f to 0.2f, 0.2f to 0.07f, -0.05f to 0.05f).forEach { (dx, dy) ->
        oval(p, p.color(0xFF6F6A62), x + dx * k, y + dy * k, 0.08f * k, 0.045f * k)
    }
    line(p, p.color(0xFF6B4A33), x, y + 0.3f * k, x, y + 1.1f * k, 0.05f * k)
    listOf(1.02f to 0.34f, 0.9f to -0.3f, 0.78f to 0.26f).forEach { (dy, dx) ->
        curve(p, p.skyBlue, 0.07f * k, x to y + dy * k, x + dx * 0.5f * k to y + (dy - 0.02f) * k, x + dx * k to y + (dy - 0.22f) * k)
    }
}

/** A temple hall under one or two Chinese-style roofs. */
private fun DrawScope.hall(p: Pen, x: Float, y: Float, half: Float, wall: Color, roof: Color, upper: Boolean = true) {
    val h = half * 0.72f
    box(p, x - half, y, x + half, y + h, wall)
    posts(p, lerp(wall, Color.Black, 0.25f), x - half * 0.9f, x + half * 0.9f, 6, y, y + h, half * 0.07f)
    box(p, x - half * 0.16f, y, x + half * 0.16f, y + h * 0.7f, p.window)
    flaredRoof(p, roof, half * 1.35f, y + h * 0.96f, half * 0.68f, y + h + half * 0.42f, cx = x)
    var top = y + h + half * 0.42f
    if (upper) {
        box(p, x - half * 0.6f, top - 0.01f, x + half * 0.6f, top + half * 0.3f, wall)
        top += half * 0.3f
        flaredRoof(p, roof, half * 0.95f, top - 0.02f, half * 0.34f, top + half * 0.36f, cx = x)
        top += half * 0.36f
    }
    line(p, p.gold(), x, top, x, top + half * 0.2f, 0.04f)
    circle(p, p.gold(), x, top + half * 0.22f, 0.045f)
}

// ---- Ulaanbaatar ----

// The Choijin Lama Temple, a small monastery now standing among the city's glass towers.
internal fun DrawScope.choijinLama(p: Pen) {
    block(p, -1.95f, -1.3f, 2.3f, p.color(0xFF8DA3B8), 3)
    block(p, 1.0f, 1.75f, 3.1f, p.color(0xFF6F8BA8), 8)
    shape(p, p.color(0xFF5E7894), 1.0f to 3.1f, 1.75f to 3.1f, 1.75f to 3.45f)
    val roof = p.color(0xFF3F7A66)
    hall(p, 0f, 0.2f, 0.95f, p.templeRed(), roof)
    hall(p, -1.35f, 0.15f, 0.42f, p.templeRed(), roof, upper = false)
    hall(p, 1.35f, 0.15f, 0.42f, p.templeRed(), roof, upper = false)
    // The grey brick wall with its gate, in front.
    val brick = p.color(0xFF8F8B84)
    box(p, -2.1f, 0f, 2.1f, 0.34f, brick)
    box(p, -2.14f, 0.34f, 2.14f, 0.4f, roof)
    box(p, -0.3f, 0f, 0.3f, 0.5f, p.templeRed())
    arch(p, p.window, 0f, 0f, 0.12f, 0.34f)
    flaredRoof(p, roof, 0.46f, 0.48f, 0.2f, 0.7f)
}

// The Bogd Khan's Winter Palace: the Andimen, a gate built without a single nail, and the
// white two-storey European house the last ruler lived in.
internal fun DrawScope.bogdKhanPalace(p: Pen) {
    val white = p.whitewash()
    // The winter house, to the right and behind.
    box(p, 0.95f, 0f, 2.3f, 1.05f, white)
    box(p, 0.9f, 1.03f, 2.35f, 1.1f, p.plasterShade())
    shape(p, p.color(0xFF4F7A5C), 0.88f to 1.1f, 2.37f to 1.1f, 2.1f to 1.42f, 1.15f to 1.42f)
    for (k in 0..4) for (r in 0..1) box(p, 1.08f + k * 0.25f, 0.18f + r * 0.48f, 1.2f + k * 0.25f, 0.46f + r * 0.48f, p.window)
    val red = p.templeRed()
    val roof = p.color(0xFF2F7F78)
    val beam = p.color(0xFF2F5F9A)
    box(p, -2.2f, 0f, 1.0f, 0.1f, p.stone())
    listOf(-1.75f, -1.05f, 0.05f, 0.75f).forEach { x -> box(p, x - 0.06f, 0.1f, x + 0.06f, 1.35f, red) }
    listOf(-1.4f to 0.35f, 0.4f to 0.35f).forEach { (x, half) ->
        box(p, x - half, 1.0f, x + half, 1.25f, beam)
        box(p, x - half, 1.1f, x + half, 1.14f, p.gold())
        flaredRoof(p, roof, half + 0.25f, 1.24f, half * 0.6f, 1.55f, cx = x)
    }
    box(p, -1.05f, 1.35f, 0.05f, 1.7f, beam)
    box(p, -1.0f, 1.5f, 0.0f, 1.55f, p.gold())
    box(p, -0.75f, 1.42f, -0.25f, 1.64f, p.color(0xFFC0392B))
    flaredRoof(p, roof, 0.85f, 1.68f, 0.42f, 2.08f, cx = -0.5f)
    circle(p, p.gold(), -0.5f, 2.14f, 0.06f)
    // Flag poles on each side.
    listOf(-2.05f, 0.95f).forEach { x ->
        line(p, red, x, 0f, x, 2.3f, 0.05f)
        circle(p, p.gold(), x, 2.34f, 0.05f)
    }
}

// Damdin Sükhbaatar on horseback in the middle of his square, one arm raised.
internal fun DrawScope.sukhbaatarStatue(p: Pen) {
    val stone = p.stone()
    val shade = p.lit(0xFFB0A898, 0xFFA59E8E)
    val bronze = p.lit(0xFF7D8078, 0xFFAFAE9E)
    val dark = p.lit(0xFF5C5F58, 0xFF85847A)
    // The square's far side: the opera's pink front with its white columns.
    box(p, -2.2f, 0f, -0.85f, 0.95f, p.lit(0xFFD79A8C, 0xFFC88A7C))
    posts(p, p.whitewash(), -2.0f, -1.05f, 6, 0.1f, 0.75f, 0.07f)
    shape(p, p.whitewash(), -2.15f to 0.92f, -0.9f to 0.92f, -1.52f to 1.3f)
    // Steps, then a tall plinth with a relief.
    box(p, -0.95f, 0f, 1.25f, 0.12f, shade)
    box(p, -0.75f, 0.12f, 1.05f, 0.24f, stone)
    shape(p, stone, -0.5f to 0.24f, 0.8f to 0.24f, 0.68f to 1.45f, -0.38f to 1.45f)
    box(p, -0.3f, 0.6f, 0.6f, 1.0f, shade)
    box(p, -0.46f, 1.43f, 0.76f, 1.53f, shade)
    beast(p, 0.12f, 1.53f, 1.15f, 1f, bronze, dark)
    line(p, dark, -0.4f, 2.2f, -0.6f, 1.8f, 0.09f)
    shape(p, bronze, -0.06f to 2.2f, 0.28f to 2.2f, 0.24f to 2.8f, 0.0f to 2.8f)
    line(p, bronze, 0.14f, 2.3f, 0.26f, 1.9f, 0.13f)
    circle(p, bronze, 0.13f, 2.93f, 0.11f)
    cone(p, dark, 0.13f, 2.98f, 0.12f, 0.16f)
    line(p, bronze, 0.2f, 2.7f, 0.66f, 3.05f, 0.09f)
}

// Gorkhi-Terelj: Turtle Rock, granite weathered into the shape of a giant tortoise.
internal fun DrawScope.turtleRock(p: Pen) {
    val rock = p.color(0xFFB3A48F)
    val light = p.color(0xFFC9BBA5)
    val dark = p.color(0xFF897B69)
    spruce(p, -2.0f, 0f, 1.0f)
    spruce(p, -1.7f, 0f, 0.75f)
    spruce(p, 2.15f, 0f, 0.9f)
    hump(p, dark, -1.7f to 0f, -1.6f to 0.7f, -0.9f to 0.75f, 0.2f to 0.8f, 1.2f to 0.75f, 1.5f to 0.4f, 1.5f to 0f)
    // The shell, stacked slabs with deep joints between them.
    hump(p, rock, -1.5f to 0.55f, -1.55f to 1.2f, -1.0f to 1.95f, -0.1f to 2.25f, 0.6f to 1.85f, 0.85f to 1.1f, 0.8f to 0.55f)
    hump(p, light, -1.25f to 1.2f, -1.1f to 1.75f, -0.35f to 2.1f, 0.1f to 1.95f, -0.3f to 1.5f)
    curve(p, dark, 0.05f, -1.45f to 1.15f, -0.5f to 1.35f, 0.8f to 1.1f)
    curve(p, dark, 0.04f, -0.5f to 1.3f, -0.4f to 1.8f, -0.6f to 2.1f)
    curve(p, dark, 0.04f, 0.25f to 1.2f, 0.3f to 1.6f, 0.2f to 2.05f)
    // Neck and head, reaching out and up to the right.
    hump(p, rock, 0.55f to 0.5f, 0.65f to 1.2f, 1.1f to 1.35f, 1.2f to 1.85f, 1.65f to 2.0f, 1.95f to 1.7f, 1.75f to 1.35f, 1.5f to 1.1f, 1.35f to 0.5f)
    hump(p, light, 1.25f to 1.7f, 1.4f to 1.95f, 1.7f to 1.9f, 1.6f to 1.7f)
    circle(p, dark, 1.66f, 1.68f, 0.04f)
    listOf(-1.2f, -0.3f, 0.7f).forEach { x -> hump(p, rock, x - 0.4f to 0f, x - 0.35f to 0.45f, x to 0.6f, x + 0.4f to 0.4f, x + 0.45f to 0f) }
}

// ---- The provinces ----

// Zuunmod: Manzushir Monastery under the forested cliffs of Bogd Khan mountain.
internal fun DrawScope.manzushir(p: Pen) {
    hump(p, p.hillside(0.2f), -2.9f to -0.05f, -1.9f to 1.1f, -0.9f to 2.2f, 0.1f to 2.55f, 1.0f to 1.9f, 2.0f to 1.0f, 2.9f to -0.05f)
    val cliff = p.color(0xFF9B958A)
    listOf(-0.7f to 1.9f, -0.2f to 2.15f, 0.4f to 1.95f).forEach { (x, y) ->
        hump(p, cliff, x - 0.35f to y - 0.35f, x - 0.25f to y + 0.1f, x + 0.05f to y + 0.3f, x + 0.3f to y, x + 0.35f to y - 0.35f)
    }
    listOf(-2.1f to 0.5f, -1.75f to 0.8f, -1.4f to 1.15f, -1.1f to 0.75f, -0.75f to 1.15f, -0.35f to 1.3f, 0.05f to 1.25f, 0.45f to 1.3f, 0.8f to 1.1f, 1.15f to 1.05f, 1.5f to 0.8f, 1.85f to 0.55f, 2.2f to 0.35f)
        .forEachIndexed { i, (x, y) -> spruce(p, x, y, 0.5f + (i % 3) * 0.08f) }
    hall(p, 0f, 0.1f, 0.72f, p.whitewash(), p.templeRed())
    box(p, -1.0f, 0f, 1.0f, 0.1f, p.stone())
    // What's left of the other temples' walls.
    val ruin = p.color(0xFFB79A78)
    shape(p, ruin, -2.0f to 0f, -2.0f to 0.42f, -1.7f to 0.5f, -1.65f to 0.3f, -1.35f to 0.34f, -1.3f to 0f)
    shape(p, ruin, 1.3f to 0f, 1.35f to 0.5f, 1.6f to 0.36f, 1.9f to 0.46f, 1.95f to 0f)
}

// Selenge: Amarbayasgalant, the great northern monastery, with the white stupa on the hill behind.
internal fun DrawScope.amarbayasgalant(p: Pen) {
    hump(p, p.hillside(), -2.8f to -0.05f, -1.5f to 0.9f, 0f to 1.75f, 1.5f to 1.0f, 2.8f to -0.05f)
    stupa(p, 1.15f, 0.75f, p.whitewash(), p.plasterShade(), p.gold(), baseY = 1.1f)
    val roof = p.color(0xFF7E8B5A)
    val roofGold = p.color(0xFFC79A3E)
    hall(p, 0f, 0.25f, 0.95f, p.templeRed(), roofGold)
    hall(p, -1.5f, 0.15f, 0.5f, p.templeRed(), roof)
    hall(p, 1.5f, 0.15f, 0.5f, p.templeRed(), roof)
    val wall = p.lit(0xFFB5503C, 0xFF9E4535)
    box(p, -2.45f, 0f, 2.45f, 0.3f, wall)
    box(p, -2.5f, 0.3f, 2.5f, 0.36f, roof)
    listOf(-0.5f, 0f, 0.5f).forEach { x -> arch(p, p.window, x, 0f, 0.09f, 0.25f) }
}

// Bulgan: the extinct volcano Uran Togoo, its crater full of trees.
internal fun DrawScope.uranTogoo(p: Pen) {
    val slope = p.hillside(0.2f)
    val dark = lerp(slope, Color.Black, 0.2f)
    shape(p, slope, -2.7f to -0.04f, -1.6f to 0.75f, -0.8f to 1.75f, -0.62f to 1.9f, 0.62f to 1.82f, 0.85f to 1.65f, 1.65f to 0.7f, 2.7f to -0.04f)
    shape(p, dark, 0.62f to 1.82f, 0.85f to 1.65f, 1.65f to 0.7f, 2.7f to -0.04f, 0.9f to -0.04f, 0.6f to 0.9f)
    // Looking into the crater.
    oval(p, p.color(0xFF5B4A42), 0f, 1.84f, 0.62f, 0.15f)
    for (k in 0..6) spruce(p, -0.48f + k * 0.16f, 1.7f, 0.3f + (k % 2) * 0.06f)
    drawArc(slope, 0f, 180f, true, p.at(-0.62f, 1.93f), Size(1.24f * p.s, 0.3f * p.s))
    listOf(-0.35f to 0.9f, 0.1f to 0.7f, 0.4f to 1.0f, -0.05f to 1.1f).forEach { (x, y) -> line(p, dark, x, y + 0.35f, x - 0.08f, y, 0.03f) }
    listOf(-1.9f to 0.2f, -1.5f to 0.45f, -1.15f to 0.3f, -0.9f to 0.75f, -0.5f to 0.25f, 0.1f to 0.15f, 0.9f to 0.3f, 1.35f to 0.35f, 1.8f to 0.15f)
        .forEach { (x, y) -> spruce(p, x, y, 0.5f) }
}

// Arkhangai: Taikhar Rock, a lone granite block standing in the Tamir valley.
internal fun DrawScope.taikharRock(p: Pen) {
    val rock = p.color(0xFF9C9286)
    val light = p.color(0xFFB8AE9F)
    val dark = p.color(0xFF756C62)
    hump(p, rock, -1.05f to 0f, -1.15f to 0.9f, -0.95f to 1.9f, -0.6f to 2.45f, 0.1f to 2.6f, 0.65f to 2.3f, 0.95f to 1.5f, 1.05f to 0.7f, 1.0f to 0f)
    hump(p, light, -0.95f to 0.4f, -1.0f to 1.2f, -0.75f to 2.0f, -0.45f to 2.4f, -0.35f to 1.6f, -0.5f to 0.8f)
    curve(p, dark, 0.05f, -0.25f to 0.05f, -0.3f to 0.9f, -0.1f to 1.7f, -0.2f to 2.45f)
    curve(p, dark, 0.05f, 0.35f to 0.05f, 0.4f to 0.8f, 0.25f to 1.5f, 0.45f to 2.35f)
    curve(p, dark, 0.035f, -1.0f to 1.2f, -0.5f to 1.3f, 0.1f to 1.2f)
    curve(p, dark, 0.035f, 0.3f to 1.05f, 0.65f to 1.1f, 0.95f to 1.0f)
    // Writing in many scripts covers its foot.
    for (k in 0..6) line(p, dark, -0.75f + k * 0.2f, 0.35f + (k % 3) * 0.12f, -0.65f + k * 0.2f, 0.36f + (k % 3) * 0.12f, 0.025f)
    cairn(p, 0.05f, 2.48f, 0.5f)
    listOf(-1.5f to 0.26f, 1.45f to 0.32f, 1.85f to 0.18f).forEach { (x, r) -> dome(p, rock, x, 0f, r * 1.3f, r) }
}

// Övörkhangai: the Orkhon waterfall, Ulaan Tsutgalan, dropping into its basalt gorge.
internal fun DrawScope.orkhonWaterfall(p: Pen) {
    val basalt = p.color(0xFF5A544F)
    val light = p.color(0xFF756D66)
    val grass = p.hillside(0.06f)
    box(p, -2.6f, 0f, 2.6f, 1.8f, basalt)
    hump(p, grass, -2.9f to 1.65f, -2.2f to 1.95f, -0.6f to 1.9f, -0.35f to 1.72f)
    hump(p, grass, 0.35f to 1.72f, 0.6f to 1.9f, 2.2f to 1.95f, 2.9f to 1.65f)
    // Columns of cooled lava.
    for (k in 0..24) {
        val x = -2.5f + k * 0.21f
        if (x < -0.42f || x > 0.38f) {
            val top = 1.66f - (k * 7 % 5) * 0.05f
            box(p, x, 0.15f * (k * 3 % 4), x + 0.13f, top, if (k % 2 == 0) light else lerp(light, basalt, 0.5f))
        }
    }
    listOf(-1.9f, -1.2f, 1.1f, 1.8f).forEach { x -> spruce(p, x, 1.85f, 0.6f) }
    listOf(-1f, 1f).forEach { d -> hump(p, grass, d * 1.75f to -0.04f, d * 2.05f to 0.7f, d * 2.3f to 1.75f, d * 2.8f to 1.95f, d * 3.6f to 1.1f, d * 4.8f to -0.04f) }
    val fall = p.lit(0xFFEAF3FA, 0xFF9FB4CC)
    shape(p, fall, -0.34f to 1.84f, 0.3f to 1.84f, 0.4f to 0.1f, -0.42f to 0.1f)
    for (k in 0..4) line(p, p.color(0xFFB4CDE2), -0.26f + k * 0.13f, 1.7f, -0.3f + k * 0.15f, 0.25f, 0.025f)
    oval(p, p.color(0xFF4F86A8), 0f, 0.02f, 1.5f, 0.2f)
    listOf(-0.35f, -0.1f, 0.18f, 0.38f).forEach { x -> oval(p, Color.White.copy(alpha = if (p.night) 0.25f else 0.7f), x, 0.1f, 0.24f, 0.12f) }
}

// Khövsgöl: the blue lake under the Khoridol Saridag mountains, with the old lake steamer.
internal fun DrawScope.khuvsgulLake(p: Pen) {
    water(p, 0xFF2F7FB4)
    hump(p, p.hillside(), -3.2f to -0.02f, -2.4f to 0.28f, -1.3f to 0.16f, -0.7f to -0.02f)
    listOf(-2.6f, -2.25f, -1.95f, -1.6f).forEachIndexed { i, x -> spruce(p, x, 0.1f, 0.75f + (i % 2) * 0.2f) }
    // The Sükhbaatar: white cabin, black and red hull, one funnel.
    val y = -0.32f
    shape(p, p.color(0xFF2E3238), -0.45f to y + 0.26f, 1.85f to y + 0.32f, 1.6f to y, -0.25f to y)
    box(p, -0.28f, y, 1.6f, y + 0.07f, p.color(0xFFA8322A))
    box(p, -0.1f, y + 0.27f, 1.2f, y + 0.55f, p.whitewash())
    box(p, 0.15f, y + 0.55f, 0.95f, y + 0.78f, p.whitewash())
    for (k in 0..5) circle(p, p.window, 0.02f + k * 0.21f, y + 0.41f, 0.05f)
    for (k in 0..2) box(p, 0.24f + k * 0.24f, y + 0.6f, 0.38f + k * 0.24f, y + 0.72f, p.window)
    box(p, 0.42f, y + 0.78f, 0.62f, y + 1.12f, p.color(0xFFB0472F))
    line(p, p.color(0xFF6B6F76), 1.4f, y + 0.3f, 1.4f, y + 1.2f, 0.03f)
}

// Northern Khövsgöl: the Tsaatan, reindeer herders, and their birch-pole tents.
internal fun DrawScope.reindeerCamp(p: Pen) {
    listOf(-2.3f to 1.1f, -1.95f to 1.4f, 0.55f to 1.2f, 2.3f to 1.3f).forEach { (x, h) -> spruce(p, x, 0f, h) }
    val canvas = p.lit(0xFFE6DDC9, 0xFFE0B778)
    listOf(Triple(-1.1f, 0.85f, 1.75f), Triple(1.5f, 0.6f, 1.25f)).forEach { (x, half, h) ->
        for (k in -2..2) line(p, p.color(0xFF7A6248), x + k * 0.03f, h - 0.1f, x + k * 0.09f, h + 0.26f, 0.035f)
        cone(p, canvas, x, 0f, half, h)
        shape(p, lerp(canvas, Color.Black, 0.14f), x to h, x + half to 0f, x + half * 0.35f to 0f)
        shape(p, p.color(0xFF6B5A45), x - 0.16f to 0f, x + 0.12f to 0f, x - 0.01f to h * 0.48f)
    }
    reindeer(p, 0.25f, -0.12f, 0.85f, 1f)
    reindeer(p, -1.75f, -0.2f, 0.65f, -1f)
}

private fun DrawScope.reindeer(p: Pen, x: Float, y: Float, k: Float, dir: Float) {
    val coat = p.color(0xFF9A8674)
    val dark = p.color(0xFF6E5D4E)
    beast(p, x, y, k, dir, coat, dark, neckX = 0.58f, neckY = 0.86f, neckW = 0.18f)
    oval(p, p.color(0xFFE4DCCF), x + dir * 0.46f * k, y + 0.68f * k, 0.1f * k, 0.15f * k)
    val horn = p.color(0xFFC9B694)
    fun pt(dx: Float, dy: Float) = x + dir * dx * k to y + dy * k
    listOf(0f, 0.09f).forEach { o ->
        curve(p, horn, 0.045f * k, pt(0.56f + o, 0.94f), pt(0.34f + o, 1.2f), pt(0.5f + o, 1.52f))
        listOf(1.12f to 0.3f, 1.3f to 0.28f, 1.42f to 0.34f).forEach { (h, dx) ->
            line(p, horn, pt(0.42f + o, 0f).first, y + h * k, pt(0.42f + dx * 0.55f + o, 0f).first, y + (h + 0.1f) * k, 0.035f * k)
        }
    }
}

// South Gobi: Bayanzag, the Flaming Cliffs, where the first dinosaur eggs were found.
internal fun DrawScope.flamingCliffs(p: Pen) {
    val red = p.color(0xFFC4512E)
    val light = p.color(0xFFE07C45)
    val dark = p.color(0xFF9A3C24)
    val back = pathOf(p, listOf(-3.0f to 0f, -2.9f to 1.2f, -2.2f to 1.42f, -1.0f to 1.35f, 0.1f to 1.45f, 0.5f to 1.05f, 1.1f to 0.95f, 1.5f to 0.5f, 2.6f to 0f))
    strata(p, back, listOf(0f to lerp(red, light, 0.3f), 0.35f to light, 0.6f to red, 0.95f to light, 1.2f to lerp(light, Color.White, 0.25f)))
    // Buttresses worn into the face, and a tower left standing alone.
    listOf(Triple(-2.3f, 0.5f, 1.15f), Triple(-1.45f, 0.45f, 1.2f), Triple(-0.6f, 0.5f, 1.28f), Triple(0.2f, 0.42f, 0.95f)).forEach { (x, w, h) ->
        shape(p, red, x - w to 0f, x - w * 0.5f to h * 0.6f, x - w * 0.25f to h, x + w * 0.1f to h * 0.95f, x + w * 0.45f to h * 0.5f, x + w to 0f)
        shape(p, dark, x + w * 0.1f to h * 0.95f, x + w * 0.45f to h * 0.5f, x + w to 0f, x + w * 0.25f to 0f)
    }
    val tower = pathOf(p, listOf(1.3f to 0f, 1.5f to 0.7f, 1.45f to 1.25f, 1.62f to 1.5f, 1.95f to 1.45f, 2.0f to 1.1f, 2.05f to 0.6f, 2.35f to 0f))
    strata(p, tower, listOf(0f to red, 0.4f to light, 0.75f to red, 1.1f to light, 1.35f to lerp(light, Color.White, 0.25f)))
    shape(p, dark.copy(alpha = 0.45f), 1.85f to 1.46f, 1.95f to 1.45f, 2.0f to 1.1f, 2.05f to 0.6f, 2.35f to 0f, 1.9f to 0f)
    // A nest of eggs in the sand.
    listOf(-0.35f, -0.2f, -0.05f).forEach { x -> oval(p, p.color(0xFFF0E3CC), x, -0.28f, 0.06f, 0.09f) }
}

// South Gobi: the singing sands of Khongor, and two-humped camels.
internal fun DrawScope.khongorDunes(p: Pen) {
    val sand = lerp(landColors(p.spec).third, p.color(0xFFEBC27C), 0.55f)
    val shade = lerp(sand, Color.Black, 0.2f)
    fun dune(x: Float, w: Float, h: Float, c: Color, s: Color) {
        hump(p, c, x - w to -0.04f, x - w * 0.5f to h * 0.3f, x - w * 0.1f to h * 0.95f, x + w * 0.08f to h * 1.06f, x + w * 0.35f to h * 0.5f, x + w to -0.04f)
        hump(p, s, x + w * 0.02f to h * 0.98f, x + w * 0.1f to h * 1.0f, x + w * 0.35f to h * 0.5f, x + w to -0.04f, x + w * 0.2f to -0.04f, x + w * 0.24f to h * 0.35f, x - w * 0.02f to h * 0.6f)
    }
    dune(-1.7f, 1.9f, 1.5f, lerp(sand, shade, 0.25f), shade)
    dune(1.5f, 2.1f, 1.75f, lerp(sand, shade, 0.2f), shade)
    dune(-0.2f, 2.3f, 1.25f, sand, lerp(shade, sand, 0.2f))
    camel(p, -0.75f, -0.12f, 0.95f, 1f)
    camel(p, 0.75f, -0.18f, 0.85f, 1f)
}

private fun DrawScope.camel(p: Pen, x: Float, y: Float, k: Float, dir: Float) {
    val coat = p.color(0xFFA8713F)
    val dark = p.color(0xFF7A4E2A)
    beast(p, x, y, k, dir, coat, dark, leg = 0.5f, neckX = 0.68f, neckY = 1.08f, neckW = 0.12f, head = 0.16f, headDrop = 0.03f)
    listOf(-0.2f, 0.16f).forEach { dx -> cone(p, coat, x + dir * dx * k, y + 0.7f * k, 0.17f * k, 0.34f * k) }
    oval(p, dark, x - dir * 0.02f * k, y + 0.78f * k, 0.14f * k, 0.07f * k)
    // The woolly throat.
    line(p, dark, x + dir * 0.46f * k, y + 0.62f * k, x + dir * 0.62f * k, y + 0.9f * k, 0.07f * k)
}

// Middle Gobi: Tsagaan Suvarga, the White Stupa, sea-bed cliffs in white, pink and violet.
internal fun DrawScope.tsagaanSuvarga(p: Pen) {
    val white = p.color(0xFFF1E7DA)
    val cream = p.color(0xFFE6CFB0)
    val pink = p.color(0xFFDB9C86)
    val violet = p.color(0xFFAE7F8C)
    val bands = listOf(0f to violet, 0.25f to pink, 0.45f to cream, 0.7f to pink, 0.85f to white, 1.25f to cream, 1.4f to white)
    strata(
        p,
        pathOf(p, listOf(-2.9f to 0f, -2.7f to 1.0f, -2.35f to 1.5f, -1.8f to 1.55f, -1.5f to 1.3f, -1.15f to 1.75f, -0.5f to 1.8f, -0.1f to 1.5f, 0.3f to 1.85f, 0.95f to 1.8f, 1.25f to 1.3f, 1.7f to 1.4f, 2.1f to 0.9f, 2.9f to 0f)),
        bands,
    )
    // Gullies cut by the rain, and cones of washed-down clay at the foot.
    val gully = p.color(0xFF9C8478).copy(alpha = 0.55f)
    for (k in 0..12) {
        val x = -2.45f + k * 0.38f
        line(p, gully, x, 1.3f - (k * 3 % 4) * 0.1f, x - 0.08f + (k % 3) * 0.08f, 0.15f, 0.03f)
    }
    listOf(-2.0f to 0.55f, -1.2f to 0.7f, -0.4f to 0.6f, 0.5f to 0.75f, 1.4f to 0.5f).forEach { (x, h) ->
        strata(p, pathOf(p, listOf(x - h * 0.75f to -0.02f, x - h * 0.15f to h, x + h * 0.15f to h, x + h * 0.75f to -0.02f)), listOf(0f to pink, h * 0.4f to white, h * 0.75f to cream))
    }
}

// East Gobi: the Shambhala energy centre at Khamar Monastery, a square of white stupas.
internal fun DrawScope.shambhala(p: Pen) {
    val white = p.whitewash()
    val shade = p.plasterShade()
    val sand = p.color(0xFFB5533A)
    for (k in 0..14) stupa(p, -2.25f + k * 0.32f, 0.62f, white, shade, p.gold(), baseY = 0.25f)
    box(p, -2.5f, 0f, 2.5f, 0.27f, sand)
    // The gate: two great pillars with painted eyes, and a stupa each.
    listOf(-0.62f, 0.62f).forEach { x ->
        box(p, x - 0.36f, 0f, x + 0.36f, 1.15f, white)
        box(p, x - 0.42f, 1.1f, x + 0.42f, 1.2f, shade)
        curve(p, p.color(0xFF2B3A55), 0.035f, x - 0.24f to 0.78f, x to 0.95f, x + 0.24f to 0.78f)
        oval(p, p.color(0xFF3A6FB0), x, 0.76f, 0.09f, 0.07f)
        circle(p, p.color(0xFF1D2430), x, 0.76f, 0.035f)
        curve(p, p.color(0xFF2B3A55), 0.03f, x - 0.24f to 0.76f, x to 0.66f, x + 0.24f to 0.76f)
        stupa(p, x, 0.8f, white, shade, p.gold(), baseY = 1.18f)
    }
    cairn(p, 0f, 0f, 0.55f)
}

// Western Mongolia: the glaciers of Altai Tavan Bogd, the Five Saints.
internal fun DrawScope.altaiPeaks(p: Pen) {
    summit(p, -2.0f, 1.2f, 1.2f, 1.65f, 0.6f)
    summit(p, 2.0f, 1.3f, 1.2f, 1.7f, 0.6f)
    summit(p, 1.05f, 1.2f, 1.2f, 2.2f, 0.65f)
    summit(p, -1.0f, 1.3f, 1.2f, 2.3f, 0.65f)
    summit(p, 0.05f, 1.4f, 1.4f, 2.95f, 0.65f)
    // The Potanin glacier winding down between them.
    val ice = p.lit(0xFFDDEAF4, 0xFF8FA5C0)
    hump(p, ice, -0.75f to 0.9f, -0.2f to 1.0f, 0.55f to 0.85f, 0.45f to 0.4f, 1.1f to 0f, -0.7f to 0f, -0.25f to 0.45f)
    curve(p, p.color(0xFF8FA0AE), 0.035f, -0.2f to 0.85f, 0.1f to 0.5f, 0.0f to 0.05f)
    curve(p, p.color(0xFF8FA0AE), 0.03f, 0.3f to 0.8f, 0.35f to 0.45f, 0.5f to 0.05f)
    foothills(p, -3.6f, 3.6f)
}

// Bayan-Ölgii: a Kazakh eagle hunter with his golden eagle.
internal fun DrawScope.eagleHunter(p: Pen) {
    hump(p, p.hillside(0.08f), -2.6f to -0.04f, -1.4f to 0.35f, 0f to 0.42f, 1.4f to 0.3f, 2.6f to -0.04f)
    val fur = p.color(0xFF3B2A20)
    rider(p, -0.1f, 0.36f, 1.55f, 1f, p.color(0xFF6B4226), p.color(0xFF3E2817), fur, p.color(0xFFC0392B), p.color(0xFFB5482F))
    oval(p, fur, -0.09f, 2.27f, 0.21f, 0.07f)
    // His arm on its wooden rest, and the eagle opening her wings.
    line(p, fur, 0.02f, 1.95f, 0.55f, 2.05f, 0.14f)
    line(p, p.color(0xFF9B7A52), 0.5f, 2.0f, 0.42f, 1.25f, 0.045f)
    val brown = p.color(0xFF5A3B22)
    val wing = p.color(0xFF7A5532)
    hump(p, wing, 0.62f to 2.35f, 0.3f to 2.75f, 0.15f to 3.15f, -0.25f to 3.3f, 0.2f to 2.75f, 0.45f to 2.3f)
    hump(p, wing, 0.7f to 2.35f, 1.05f to 2.75f, 1.2f to 3.15f, 1.6f to 3.25f, 1.2f to 2.65f, 0.85f to 2.3f)
    oval(p, brown, 0.66f, 2.3f, 0.12f, 0.24f)
    circle(p, p.color(0xFF8A6238), 0.68f, 2.56f, 0.085f)
    shape(p, p.gold(), 0.74f to 2.6f, 0.86f to 2.53f, 0.74f to 2.52f)
}

// Zavkhan: Otgontenger, the sacred snow mountain, over Lake Badarkhundaga.
internal fun DrawScope.otgontenger(p: Pen) {
    // A broad dome of ice rather than a sharp peak.
    hump(p, p.color(0xFF7C8794), -2.3f to 0f, -1.3f to 1.1f, -0.8f to 2.0f, -0.2f to 2.6f, 0.5f to 2.6f, 0.95f to 1.9f, 1.5f to 1.0f, 2.4f to 0f)
    val snow = p.lit(0xFFF7FAFD, 0xFF98A9C0)
    hump(p, snow, -1.0f to 1.55f, -0.75f to 2.05f, -0.2f to 2.62f, 0.5f to 2.62f, 0.9f to 2.0f, 1.15f to 1.5f, 0.8f to 1.65f, 0.55f to 1.2f, 0.25f to 1.6f, -0.1f to 1.15f, -0.45f to 1.6f, -0.7f to 1.3f)
    hump(p, p.color(0xFFB9CBDC), 0.35f to 2.6f, 0.6f to 2.5f, 0.9f to 2.0f, 1.15f to 1.5f, 0.75f to 1.7f)
    foothills(p, -3.0f, 3.0f)
    oval(p, p.color(0xFF2F7FB4), 0f, -0.05f, 2.0f, 0.17f)
    oval(p, Color.White.copy(alpha = if (p.night) 0.08f else 0.25f), -0.1f, 0.0f, 0.9f, 0.05f)
    cairn(p, 2.2f, -0.05f, 0.6f)
}

// Khentii: Burkhan Khaldun, the mountain Chinggis Khaan prayed to.
internal fun DrawScope.burkhanKhaldun(p: Pen) {
    val slope = p.hillside(0.24f)
    hump(p, lerp(slope, Color.White, 0.1f), -3.0f to -0.05f, -2.1f to 0.9f, -1.1f to 1.3f, 0f to 0.9f, 3.0f to -0.05f)
    hump(p, slope, -2.5f to -0.05f, -1.3f to 0.9f, -0.5f to 1.9f, 0.25f to 2.35f, 0.9f to 1.9f, 1.7f to 0.9f, 2.8f to -0.05f)
    hump(p, p.color(0xFF9A948A), -0.45f to 1.75f, -0.15f to 2.1f, 0.25f to 2.36f, 0.65f to 2.1f, 0.95f to 1.7f, 0.5f to 1.85f, 0.2f to 1.65f, -0.1f to 1.85f)
    listOf(-1.7f to 0.35f, -1.35f to 0.6f, -1.0f to 0.85f, -0.7f to 1.1f, -0.35f to 1.15f, 0f to 1.1f, 0.35f to 1.15f, 0.7f to 1.15f, 1.0f to 0.95f, 1.3f to 0.7f, 1.65f to 0.45f, 2.0f to 0.2f, -1.2f to 0.15f, -0.6f to 0.45f, 0.5f to 0.5f, 1.05f to 0.3f)
        .forEachIndexed { i, (x, y) -> spruce(p, x, y, 0.45f + (i % 3) * 0.07f) }
    cairn(p, 0.25f, 2.28f, 0.45f)
    cairn(p, -0.1f, -0.02f, 1.0f)
}

// Sükhbaatar: Altan Ovoo at Dariganga, a small volcano with a white stupa on top.
internal fun DrawScope.altanOvoo(p: Pen) {
    val slope = p.hillside(0.12f)
    shape(p, slope, -2.6f to -0.04f, -1.3f to 0.85f, -0.5f to 1.45f, 0.5f to 1.45f, 1.3f to 0.85f, 2.6f to -0.04f)
    shape(p, lerp(slope, Color.Black, 0.12f), 0.2f to 1.45f, 0.5f to 1.45f, 1.3f to 0.85f, 2.6f to -0.04f, 0.9f to -0.04f)
    // Steps up to it, and the ring of smaller stupas.
    shape(p, p.stone(), -0.18f to 0f, 0.18f to 0f, 0.08f to 1.45f, -0.08f to 1.45f)
    for (k in 0..8) line(p, p.plasterShade(), -0.15f + k * 0.01f, 0.12f + k * 0.15f, 0.15f - k * 0.01f, 0.12f + k * 0.15f, 0.02f)
    listOf(-0.62f, -0.4f, 0.4f, 0.62f).forEach { x -> stupa(p, x, 0.4f, p.whitewash(), p.plasterShade(), p.gold(), baseY = 1.36f) }
    if (p.night) glow(p, p.gold(), 0f, 2.4f, 0.9f)
    stupa(p, 0f, 1.35f, p.whitewash(), p.plasterShade(), p.gold(), baseY = 1.43f)
}

// Dornod: white-tailed gazelles crossing the eastern steppe in their thousands.
internal fun DrawScope.gazelles(p: Pen) {
    val far = lerp(p.color(0xFFC9A26E), landColors(p.spec).second, 0.35f)
    for (k in 0..15) {
        val x = -2.4f + k * 0.32f
        val y = 0.28f + (k * 5 % 4) * 0.09f
        oval(p, far, x, y + 0.1f, 0.1f, 0.045f)
        line(p, far, x - 0.06f, y + 0.08f, x - 0.08f, y, 0.02f)
        line(p, far, x + 0.06f, y + 0.08f, x + 0.08f, y, 0.02f)
        line(p, far, x + 0.08f, y + 0.12f, x + 0.14f, y + 0.2f, 0.03f)
    }
    gazelle(p, -1.5f, 0.02f, 0.85f, 1f)
    gazelle(p, 1.35f, 0.02f, 0.85f, 1f)
    gazelle(p, -0.15f, -0.12f, 1.25f, 1f)
}

private fun DrawScope.gazelle(p: Pen, x: Float, y: Float, k: Float, dir: Float) {
    val coat = p.color(0xFFC99A63)
    val white = p.color(0xFFF4EEE2)
    beast(p, x, y, k, dir, coat, p.color(0xFFA67B4C), leg = 0.52f, girth = 0.14f, neckX = 0.52f, neckY = 1.0f, neckW = 0.1f, head = 0.17f, headDrop = 0.05f)
    oval(p, white, x + dir * 0.02f * k, y + 0.55f * k, 0.34f * k, 0.06f * k)
    oval(p, white, x - dir * 0.45f * k, y + 0.64f * k, 0.07f * k, 0.11f * k)
    val horn = p.color(0xFF2F2A26)
    fun pt(dx: Float, dy: Float) = x + dir * dx * k to y + dy * k
    curve(p, horn, 0.035f * k, pt(0.52f, 1.05f), pt(0.42f, 1.2f), pt(0.46f, 1.38f))
    curve(p, horn, 0.035f * k, pt(0.57f, 1.05f), pt(0.5f, 1.2f), pt(0.54f, 1.38f))
}

// Govi-Altai and Khustai: takhi, the last wild horses, brought home from zoos.
internal fun DrawScope.takhi(p: Pen) {
    hump(p, p.hillside(0.08f), -2.7f to -0.04f, -1.5f to 0.6f, 0.2f to 0.5f, 1.4f to 0.75f, 2.7f to -0.04f)
    wildHorse(p, -1.55f, 0.1f, 1.0f, 1f)
    wildHorse(p, 1.5f, 0.02f, 1.15f, -1f)
    wildHorse(p, 0.75f, -0.12f, 0.7f, -1f)
    wildHorse(p, -0.35f, -0.15f, 1.5f, 1f)
}

private fun DrawScope.wildHorse(p: Pen, x: Float, y: Float, k: Float, dir: Float) {
    val coat = p.color(0xFFC79A62)
    val dark = p.color(0xFF4E3826)
    beast(p, x, y, k, dir, coat, dark, girth = 0.2f, neckX = 0.6f, neckY = 0.98f, neckW = 0.2f, head = 0.22f, headDrop = 0.16f)
    fun pt(dx: Float, dy: Float) = x + dir * dx * k to y + dy * k
    // Dark stockings, a pale muzzle, and the short upright mane.
    listOf(-0.4f, 0.36f).forEach { dx -> line(p, dark, pt(dx, 0f).first, y + 0.22f * k, pt(dx, 0f).first, y + 0.03f * k, 0.075f * k) }
    circle(p, p.color(0xFFEFE2CC), pt(0.82f, 0f).first, y + 0.82f * k, 0.06f * k)
    curve(p, dark, 0.07f * k, pt(0.3f, 0.85f), pt(0.42f, 1.0f), pt(0.58f, 1.13f))
    curve(p, dark, 0.07f * k, pt(-0.45f, 0.68f), pt(-0.56f, 0.5f), pt(-0.53f, 0.2f))
    line(p, lerp(coat, dark, 0.5f), pt(-0.35f, 0f).first, y + 0.79f * k, pt(0.28f, 0f).first, y + 0.78f * k, 0.03f * k)
}

// Bayankhongor: the hot springs of Shargaljuut, steaming out of the rocks.
internal fun DrawScope.hotSprings(p: Pen, t: Float) {
    hump(p, p.hillside(0.2f), -2.7f to -0.04f, -1.6f to 0.9f, -0.4f to 1.35f, 0.9f to 1.1f, 1.8f to 0.7f, 2.7f to -0.04f)
    val rock = p.color(0xFF8B8378)
    val light = p.color(0xFFAAA195)
    listOf(Triple(-1.5f, 0.55f, 0.5f), Triple(-0.5f, 0.7f, 0.95f), Triple(0.55f, 0.6f, 0.7f), Triple(1.5f, 0.5f, 0.45f)).forEach { (x, w, h) ->
        hump(p, rock, x - w to 0f, x - w * 0.9f to h * 0.7f, x - w * 0.2f to h * 1.1f, x + w * 0.6f to h * 0.85f, x + w to 0f)
        hump(p, light, x - w * 0.8f to h * 0.3f, x - w * 0.7f to h * 0.75f, x - w * 0.15f to h, x - w * 0.1f to h * 0.55f)
    }
    val spring = p.color(0xFF4FB0B8)
    listOf(-1.0f to 0.5f, 0.1f to 0.62f, 1.05f to 0.45f).forEachIndexed { i, (x, w) ->
        oval(p, p.color(0xFFD9B071), x, 0.0f, w * 0.9f, 0.13f)
        oval(p, spring, x, 0.0f, w * 0.75f, 0.09f)
        for (k in 0..6) {
            val f = (t * 6 + k / 7f + i * 0.3f) % 1f
            val drift = 0.14f * sin(2 * PI.toFloat() * (f + i * 0.4f)) + f * 0.3f
            circle(p, Color.White.copy(alpha = (1 - f) * if (p.night) 0.22f else 0.5f), x + drift, 0.1f + f * 2.0f, 0.13f + f * 0.3f)
        }
    }
    // A bath house, and a cairn for the spirits of the place.
    box(p, 1.75f, 0f, 2.35f, 0.42f, p.color(0xFFB98A5A))
    shape(p, p.color(0xFF7A4A33), 1.67f to 0.42f, 2.43f to 0.42f, 2.05f to 0.72f)
    box(p, 1.97f, 0f, 2.13f, 0.28f, p.window)
}

// Erdenet: the open copper mine, one of the biggest in Asia, and its giant trucks.
internal fun DrawScope.erdenetMine(p: Pen) {
    val tones = listOf(0xFFA9744C, 0xFFC08A5C, 0xFF9C6A48, 0xFFB98E66, 0xFF8C7A5E).map { p.color(it) }
    // Terraces stepping up and back, each with its haul road.
    for (k in 0..5) {
        val y = k * 0.3f
        val half = 2.75f - k * 0.3f
        val off = k * 0.12f
        shape(p, tones[k % 5], -half + off to y, half + off to y, half + off - 0.16f to y + 0.3f, -half + off + 0.16f to y + 0.3f)
        box(p, -half + off + 0.16f, y + 0.25f, half + off - 0.16f, y + 0.31f, lerp(tones[k % 5], Color.White, 0.3f))
        for (j in 0..8) line(p, lerp(tones[k % 5], Color.Black, 0.2f), -half * 0.85f + j * half * 0.21f, y + 0.22f, -half * 0.85f + j * half * 0.21f - 0.03f, y + 0.05f, 0.02f)
    }
    // A streak of green copper ore.
    shape(p, p.color(0xFF4F9A82), -0.7f to 0.92f, 0.6f to 0.96f, 0.5f to 1.16f, -0.5f to 1.14f)
    truck(p, 1.0f, 0.62f, 0.4f)
    truck(p, -1.3f, 1.22f, 0.32f)
    truck(p, -0.35f, -0.1f, 1.1f)
}

private fun DrawScope.truck(p: Pen, x: Float, y: Float, k: Float) {
    val yellow = p.color(0xFFE8B030)
    val dark = p.color(0xFF2C2C2E)
    shape(p, p.color(0xFF9A6A48), x - 0.75f * k to y + 0.75f * k, x - 0.2f * k to y + 0.98f * k, x + 0.3f * k to y + 0.75f * k)
    shape(p, yellow, x - 0.95f * k to y + 0.78f * k, x + 0.72f * k to y + 0.78f * k, x + 0.72f * k to y + 0.7f * k, x + 0.35f * k to y + 0.68f * k, x + 0.2f * k to y + 0.35f * k, x - 0.7f * k to y + 0.35f * k)
    box(p, x + 0.28f * k, y + 0.26f * k, x + 0.8f * k, y + 0.64f * k, yellow)
    box(p, x + 0.42f * k, y + 0.44f * k, x + 0.68f * k, y + 0.6f * k, p.window)
    box(p, x - 0.7f * k, y + 0.24f * k, x + 0.8f * k, y + 0.34f * k, dark)
    listOf(-0.42f, 0.5f).forEach { dx ->
        circle(p, dark, x + dx * k, y + 0.22f * k, 0.22f * k)
        circle(p, p.color(0xFF8A8D92), x + dx * k, y + 0.22f * k, 0.09f * k)
    }
}

// ---- The Mongolian and Siberian lands around ----

// Ulan-Ude: the world's largest head of Lenin.
internal fun DrawScope.leninHead(p: Pen) {
    // The government house behind.
    block(p, -2.2f, 2.2f, 1.0f, p.color(0xFFCDBFA8), 4)
    box(p, -2.25f, 1.0f, 2.25f, 1.08f, p.color(0xFFAE9F88))
    val granite = p.color(0xFFA9A59E)
    val bronze = p.lit(0xFF5E544A, 0xFF8C7C68)
    val light = p.lit(0xFF7A6E60, 0xFFAE9B82)
    val dark = p.lit(0xFF3F3831, 0xFF5E5346)
    shape(p, granite, -0.95f to 0f, 0.95f to 0f, 0.72f to 0.95f, -0.72f to 0.95f)
    box(p, -1.05f, 0f, 1.05f, 0.12f, p.color(0xFF8C8880))
    shape(p, bronze, -0.42f to 0.92f, 0.42f to 0.92f, 0.36f to 1.4f, -0.36f to 1.4f)
    oval(p, bronze, 0f, 2.05f, 0.72f, 0.92f)
    oval(p, light, -0.12f, 2.35f, 0.5f, 0.55f)
    listOf(-0.72f, 0.72f).forEach { x -> oval(p, bronze, x, 1.98f, 0.1f, 0.2f) }
    // Brows, eyes, nose, moustache and the pointed beard.
    listOf(-0.27f, 0.27f).forEach { x ->
        line(p, dark, x - 0.16f, 2.14f, x + 0.16f, 2.14f, 0.07f)
        oval(p, dark, x, 2.02f, 0.1f, 0.05f)
    }
    shape(p, light, -0.07f to 2.1f, 0.07f to 2.1f, 0.14f to 1.76f, -0.14f to 1.76f)
    curve(p, dark, 0.09f, -0.28f to 1.6f, 0f to 1.72f, 0.28f to 1.6f)
    shape(p, dark, -0.22f to 1.46f, 0.22f to 1.46f, 0.12f to 1.1f, 0f to 1.0f, -0.12f to 1.1f)
}

// Hohhot: the Five Pagoda Temple, carved all over with Buddhas.
internal fun DrawScope.fivePagodas(p: Pen) {
    val stone = p.lit(0xFFD0B184, 0xFFC9A874)
    val dark = p.lit(0xFF9C7E56, 0xFF94754C)
    val glaze = p.color(0xFF4E8A5E)
    box(p, -1.45f, 0f, 1.45f, 0.18f, p.stone())
    box(p, -1.2f, 0.18f, 1.2f, 1.35f, stone)
    // Seven rows of carved niches under green-glazed ledges.
    for (r in 0..5) {
        val y = 0.3f + r * 0.175f
        box(p, -1.25f, y + 0.125f, 1.25f, y + 0.155f, glaze)
        for (k in 0..13) if (k !in 6..7 || r > 3) arch(p, dark, -1.1f + k * 0.169f, y, 0.045f, 0.11f)
    }
    arch(p, p.window, 0f, 0.18f, 0.2f, 0.66f)
    fun tower(x: Float, w: Float, h: Float, n: Int) {
        for (k in 0 until n) {
            val half = w * (1 - k * 0.09f)
            val y = 1.35f + k * h / n
            box(p, x - half, y, x + half, y + h / n - 0.03f, stone)
            arch(p, dark, x, y + 0.01f, half * 0.3f, h / n * 0.6f)
            box(p, x - half - 0.06f, y + h / n - 0.05f, x + half + 0.06f, y + h / n, glaze)
        }
        cone(p, glaze, x, 1.35f + h, w * 0.5f, 0.16f)
        circle(p, p.gold(), x, 1.35f + h + 0.18f, 0.05f)
    }
    listOf(-0.92f, 0.92f).forEach { tower(it, 0.25f, 0.95f, 5) }
    tower(0f, 0.34f, 1.4f, 7)
}

// Ordos: the Chinggis Khaan mausoleum, three ger-shaped halls with golden domes.
internal fun DrawScope.ordosMausoleum(p: Pen) {
    val white = p.whitewash()
    val blue = p.color(0xFF2F5FA8)
    val gold = p.gold()
    for (k in 0..3) box(p, -2.3f + k * 0.1f, k * 0.06f, 2.3f - k * 0.1f, (k + 1) * 0.06f, if (k % 2 == 0) p.stone() else p.plasterShade())
    listOf(-1.05f, 1.05f).forEach { x -> box(p, x - 0.45f, 0.24f, x + 0.45f, 0.72f, white); flaredRoof(p, blue, 0.55f, 0.7f, 0.42f, 0.86f, cx = x) }
    fun domed(x: Float, r: Float, h: Float) {
        box(p, x - r, 0.24f, x + r, h, white)
        posts(p, p.templeRed(), x - r * 0.9f, x + r * 0.9f, 6, 0.24f, h - 0.04f, 0.05f)
        pointedArch(p, p.templeRed(), x, 0.24f, r * 0.3f, h * 0.55f)
        flaredRoof(p, blue, r * 1.3f, h - 0.02f, r * 0.95f, h + 0.18f, cx = x)
        dome(p, gold, x, h + 0.17f, r * 0.98f, r * 0.85f)
        // The blue cloud pattern on the gold.
        listOf(-0.5f, 0f, 0.5f).forEach { d -> curve(p, blue, 0.035f, x + (d - 0.17f) * r to h + 0.3f, x + d * r to h + 0.3f + r * 0.3f, x + (d + 0.17f) * r to h + 0.3f) }
        line(p, gold, x, h + 0.15f + r * 0.85f, x, h + 0.4f + r * 0.85f, 0.05f)
    }
    domed(-1.8f, 0.42f, 0.85f)
    domed(1.8f, 0.42f, 0.85f)
    domed(0f, 0.7f, 1.2f)
}

// Erenhot: the two dinosaurs kissing over the road into town.
internal fun DrawScope.erenhotDinosaurs(p: Pen) {
    val skin = p.lit(0xFF7FA05E, 0xFF8EAF6C)
    val dark = p.lit(0xFF5C7A42, 0xFF66854A)
    val belly = p.lit(0xFFC2C896, 0xFFC6CC9C)
    listOf(-1f, 1f).forEach { d ->
        fun pt(x: Float, y: Float) = d * x to y
        // From the tail, over the back and up the long neck to the meeting point.
        hump(p, skin, pt(2.9f, 0.05f), pt(2.4f, 0.35f), pt(2.0f, 1.0f), pt(1.5f, 1.3f), pt(1.1f, 1.3f), pt(0.85f, 2.0f), pt(0.5f, 2.75f), pt(0.1f, 2.95f), pt(0.02f, 2.8f), pt(0.35f, 2.55f), pt(0.55f, 1.9f), pt(0.7f, 1.0f), pt(0.9f, 0.55f), pt(1.9f, 0.5f), pt(2.3f, 0.15f))
        hump(p, belly, pt(0.66f, 1.15f), pt(0.85f, 0.6f), pt(1.8f, 0.52f), pt(1.4f, 0.72f), pt(0.95f, 0.85f))
        listOf(0.95f to skin, 1.75f to skin, 1.2f to dark, 1.55f to dark).sortedBy { it.second != dark }.forEach { (x, c) ->
            line(p, c, d * x, 0.65f, d * (x + 0.02f), 0.08f, 0.22f)
        }
        circle(p, p.color(0xFF22301A), d * 0.22f, 2.82f, 0.035f)
        for (k in 0..4) oval(p, dark, d * (1.05f + k * 0.2f), 1.13f - (k % 2) * 0.1f, 0.07f, 0.04f)
    }
}

// Kyzyl: the Centre of Asia obelisk beside the Yenisei.
internal fun DrawScope.centreOfAsia(p: Pen) {
    val gold = p.gold()
    val bronze = p.lit(0xFF7A5C38, 0xFFA07C4E)
    for (k in 0..2) box(p, -1.2f + k * 0.2f, k * 0.1f, 1.2f - k * 0.2f, (k + 1) * 0.1f, if (k % 2 == 0) p.stone() else p.plasterShade())
    // Winged lions carrying the globe.
    listOf(-1f, 1f).forEach { d ->
        beast(p, d * 0.85f, 0.2f, 0.75f, d, bronze, lerp(bronze, Color.Black, 0.3f), leg = 0.34f, neckX = 0.5f, neckY = 0.85f, neckW = 0.26f, head = 0.12f)
        hump(p, bronze, d * 0.75f to 0.6f, d * 0.55f to 1.0f, d * 0.3f to 1.25f, d * 0.55f to 0.75f)
    }
    circle(p, p.color(0xFF3F7FB0), 0f, 0.95f, 0.52f)
    hump(p, p.color(0xFF6FA05E), -0.35f to 1.1f, -0.1f to 1.35f, 0.3f to 1.2f, 0.2f to 0.9f, -0.1f to 0.85f)
    if (p.night) glow(p, gold, 0f, 2.6f, 0.9f)
    shape(p, bronze, -0.17f to 1.42f, 0.17f to 1.42f, 0.06f to 3.0f, -0.06f to 3.0f)
    for (k in 0..4) box(p, -0.15f + k * 0.02f, 1.6f + k * 0.27f, 0.15f - k * 0.02f, 1.66f + k * 0.27f, gold)
    // The running deer on top.
    beast(p, 0f, 3.0f, 0.42f, 1f, gold, gold, neckX = 0.5f, neckY = 0.95f, neckW = 0.12f)
    curve(p, gold, 0.03f, 0.2f to 3.4f, 0.05f to 3.52f, 0.1f to 3.68f)
}

// Elista: the Golden Abode of Buddha Shakyamuni, Europe's largest Buddhist temple.
internal fun DrawScope.goldenAbode(p: Pen) {
    val white = p.whitewash()
    val red = p.templeRed()
    val gold = p.gold()
    for (k in 0..11) stupa(p, -2.3f + k * 0.418f, 0.45f, white, p.plasterShade(), gold)
    box(p, -2.5f, 0f, 2.5f, 0.16f, p.plasterShade())
    var y = 0.16f
    listOf(1.5f to 0.5f, 1.15f to 0.5f, 0.8f to 0.45f, 0.45f to 0.35f).forEach { (half, h) ->
        box(p, -half, y, half, y + h, white)
        posts(p, red, -half * 0.92f, half * 0.92f, (half * 7).toInt().coerceAtLeast(4), y + 0.04f, y + h * 0.75f, 0.06f)
        box(p, -half, y + h * 0.75f, half, y + h, red)
        flaredRoof(p, gold, half + 0.22f, y + h - 0.02f, half - 0.1f, y + h + 0.15f)
        y += h + 0.13f
    }
    line(p, gold, 0f, y, 0f, y + 0.35f, 0.06f)
    circle(p, gold, 0f, y + 0.18f, 0.09f)
    arch(p, p.window, 0f, 0.16f, 0.16f, 0.4f)
}

// Lake Baikal: Shaman Rock on Olkhon island, white ice in winter and blue water in summer.
internal fun DrawScope.baikal(p: Pen) {
    water(p, 0xFF2A6FA8)
    val rock = p.color(0xFFB59A80)
    val light = p.color(0xFFD0B89E)
    val dark = p.color(0xFF84705C)
    hump(p, rock, -1.5f to -0.12f, -1.4f to 0.8f, -0.95f to 1.5f, -0.6f to 1.95f, -0.25f to 1.4f, 0.0f to 0.7f, 0.1f to -0.12f)
    hump(p, rock, -0.3f to -0.12f, -0.05f to 0.9f, 0.35f to 1.35f, 0.75f to 1.0f, 1.2f to 0.5f, 1.45f to -0.12f)
    hump(p, light, -1.3f to 0.3f, -1.15f to 0.95f, -0.75f to 1.7f, -0.65f to 1.0f, -0.85f to 0.4f)
    hump(p, light, 0.0f to 0.2f, 0.1f to 0.85f, 0.35f to 1.22f, 0.45f to 0.6f, 0.3f to 0.15f)
    curve(p, dark, 0.04f, -0.6f to 1.8f, -0.45f to 1.0f, -0.55f to 0.05f)
    curve(p, dark, 0.04f, 0.7f to 1.0f, 0.75f to 0.5f, 0.7f to 0.0f)
    // Rust-red lichen on the seaward faces.
    oval(p, p.color(0xFFB5653A), -1.0f, 0.55f, 0.13f, 0.2f)
    oval(p, p.color(0xFFB5653A), 0.9f, 0.35f, 0.15f, 0.14f)
    // A nerpa, the lake's own seal, on a flat stone.
    oval(p, dark, 1.9f, -0.22f, 0.5f, 0.1f)
    hump(p, p.color(0xFF6A6F78), 1.5f to -0.15f, 1.65f to 0.05f, 1.95f to 0.15f, 2.15f to 0.32f, 2.32f to 0.15f, 2.25f to -0.15f)
    circle(p, p.color(0xFF1B1E22), 2.2f, 0.14f, 0.025f)
    // The thirteen serge, poles tied with ribbons.
    for (k in 0..4) {
        val x = -2.5f + k * 0.18f
        line(p, p.color(0xFF8A6A4A), x, -0.08f, x, 0.5f, 0.045f)
        listOf(0xFFC0392B, 0xFFE0B04A, 0xFF2F7FD0).forEachIndexed { i, c -> box(p, x - 0.035f, 0.12f + i * 0.11f, x + 0.035f, 0.19f + i * 0.11f, p.color(c)) }
    }
}
