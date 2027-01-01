package org.mnweather.ui.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/* Europe, Africa, the Americas, Oceania and Antarctica. */

private fun Pen.gold() = lit(0xFFE0B04A, 0xFFFFC94D)
private fun Pen.white() = lit(0xFFF2EFE8, 0xFFDCD6C8)
private fun Pen.whiteShade() = lit(0xFFD2CDC2, 0xFFB4AD9E)
private fun Pen.sandstone() = lit(0xFFD9C49C, 0xFFE0BC80)
private fun Pen.sandShade() = lit(0xFFB39C74, 0xFFB08C54)
private fun Pen.greyStone() = lit(0xFFA9A59C, 0xFFC0A880)
private fun Pen.greyShade() = lit(0xFF7D7A73, 0xFF8C7856)
private fun Pen.hillside(darker: Float = 0.14f) = lerp(landColors(spec).second, Color.Black, darker)
private fun Pen.mist(alpha: Float) = Color.White.copy(alpha = if (night) alpha * 0.35f else alpha)

/** A house front with a pitched roof and rows of windows. */
private fun DrawScope.house(p: Pen, x0: Float, x1: Float, y: Float, h: Float, wall: Color, roof: Color, rows: Int = 2, cols: Int = 2, peak: Float = 0.25f) {
    box(p, x0, y, x1, y + h, wall)
    shape(p, roof, x0 - 0.04f to y + h, x1 + 0.04f to y + h, (x0 + x1) / 2 to y + h + peak)
    val w = (x1 - x0) / cols
    for (r in 0 until rows) for (c in 0 until cols) {
        val cx = x0 + w * (c + 0.5f)
        val cy = y + h * (r + 0.35f) / rows
        box(p, cx - w * 0.2f, cy, cx + w * 0.2f, cy + h * 0.4f / rows, p.window)
    }
}

// ---- Britain and Ireland ----

// London: Tower Bridge.
internal fun DrawScope.towerBridge(p: Pen) {
    water(p, 0xFF5E7F90, lights = listOf(-1.1f, 1.1f))
    val stone = p.lit(0xFFD3C7AE, 0xFFE8CC94)
    val shade = p.lit(0xFFA99C84, 0xFFB4985E)
    val blue = p.lit(0xFF4F93C0, 0xFF5AA4D4)
    val roof = p.color(0xFF59626E)
    // Suspension chains out to the shore towers.
    listOf(-1f, 1f).forEach { d ->
        curve(p, blue, 0.07f, d * 1.35f to 1.5f, d * 2.1f to 0.55f, d * 3.3f to 0.95f)
        for (k in 1..7) { val f = k / 8f; val x = 1.35f + 1.95f * f; val y = 1.5f * (1 - f) * (1 - f) + 1.1f * f * (1 - f) + 0.95f * f * f; line(p, blue, d * x, 0.42f, d * x, y, 0.022f) }
        box(p, minOf(d * 3.2f, d * 3.5f), 0f, maxOf(d * 3.2f, d * 3.5f), 1.05f, stone)
        cone(p, roof, d * 3.35f, 1.05f, 0.2f, 0.35f)
    }
    box(p, -30f, 0.34f, 30f, 0.46f, blue)
    box(p, -30f, 0.42f, 30f, 0.46f, p.white())
    // The high walkways.
    listOf(1.75f, 1.95f).forEach { y -> box(p, -1.1f, y, 1.1f, y + 0.1f, blue) }
    for (k in 0..9) line(p, p.white(), -0.85f + k * 0.19f, 1.78f, -0.76f + k * 0.19f, 1.95f, 0.02f)
    listOf(-1.1f, 1.1f).forEach { x ->
        box(p, x - 0.5f, -0.15f, x + 0.5f, 0.2f, shade)
        box(p, x - 0.36f, 0.2f, x + 0.36f, 2.25f, stone)
        box(p, x + 0.18f, 0.2f, x + 0.36f, 2.25f, shade)
        pointedArch(p, p.window, x, 0.46f, 0.18f, 0.5f)
        for (r in 0..2) listOf(-0.14f, 0.1f).forEach { d -> arch(p, p.window, x + d, 1.1f + r * 0.36f, 0.05f, 0.22f) }
        shape(p, roof, x - 0.34f to 2.25f, x + 0.34f to 2.25f, x + 0.08f to 2.85f, x - 0.08f to 2.85f)
        line(p, p.gold(), x, 2.85f, x, 3.05f, 0.035f)
        listOf(-0.36f, 0.36f).forEach { d -> steeple(p, x + d, 0.08f, 0.2f, 2.35f, 2.8f, stone, roof) }
    }
}

// Edinburgh: the castle on its volcanic rock.
internal fun DrawScope.edinburghCastle(p: Pen) {
    val rock = p.color(0xFF6B655C)
    val stone = p.lit(0xFFA8987E, 0xFFD0A868)
    val shade = p.lit(0xFF7F725E, 0xFF947444)
    val slate = p.color(0xFF4F565E)
    shape(p, rock, -2.5f to -0.03f, -2.1f to 0.7f, -1.7f to 1.15f, -1.2f to 1.3f, 1.3f to 1.3f, 1.7f to 1.0f, 2.0f to 0.45f, 2.6f to -0.03f)
    listOf(-1.7f to 0.9f, -1.0f to 1.1f, -0.2f to 1.15f, 0.6f to 1.1f, 1.3f to 0.9f).forEach { (x, h) ->
        shape(p, lerp(rock, Color.Black, 0.22f), x to h, x + 0.3f to h * 0.5f, x + 0.35f to 0f, x + 0.05f to 0f, x + 0.1f to h * 0.5f)
    }
    listOf(-2.1f, -1.3f, -0.3f, 0.9f, 1.8f).forEach { x -> oval(p, p.hillside(0.05f), x, 0.06f, 0.5f, 0.2f) }
    house(p, -1.25f, -0.45f, 1.55f, 0.55f, stone, slate, rows = 2, cols = 4)
    box(p, -0.45f, 1.55f, 0.15f, 2.45f, stone)
    windowGrid(p, -0.4f, 0.1f, 1.7f, 2.35f, 3, 4, 7)
    house(p, 0.15f, 0.85f, 1.5f, 0.75f, shade, slate, rows = 2, cols = 3)
    box(p, -0.2f, 2.45f, 0.05f, 2.75f, stone)
    for (k in 0..3) box(p, -0.45f + k * 0.17f, 2.45f, -0.36f + k * 0.17f, 2.53f, stone)
    // The Half Moon Battery and the walls.
    box(p, 0.7f, 1.2f, 1.45f, 1.85f, stone)
    box(p, 1.2f, 1.2f, 1.45f, 1.85f, shade)
    box(p, -1.6f, 1.2f, 1.45f, 1.55f, stone)
    for (k in 0..12) box(p, -1.6f + k * 0.24f, 1.55f, -1.48f + k * 0.24f, 1.63f, stone)
    line(p, p.color(0xFF50555C), 0.95f, 1.85f, 0.95f, 2.65f, 0.03f)
    box(p, 0.95f, 2.38f, 1.4f, 2.64f, p.color(0xFF2460A8))
    line(p, p.white(), 0.97f, 2.4f, 1.38f, 2.62f, 0.05f)
    line(p, p.white(), 0.97f, 2.62f, 1.38f, 2.4f, 0.05f)
}

// Salisbury Plain: Stonehenge.
internal fun DrawScope.stonehenge(p: Pen) {
    val stone = p.color(0xFFA5A096)
    val light = p.color(0xFFBDB8AD)
    val dark = p.color(0xFF79756D)
    // The far side of the circle, smaller and in shade.
    listOf(-1.1f, -0.75f, -0.35f, 0f, 0.4f, 0.75f, 1.15f).forEach { x -> box(p, x - 0.1f, 0.12f, x + 0.1f, 0.95f, dark) }
    box(p, -1.2f, 0.93f, -0.25f, 1.07f, dark)
    box(p, 0.3f, 0.93f, 0.85f, 1.07f, dark)
    fun upright(x: Float, w: Float, h: Float, y: Float) {
        shape(p, stone, x - w to y, x + w to y, x + w * 0.85f to y + h * 0.6f, x + w * 0.92f to y + h, x - w * 0.9f to y + h, x - w * 1.05f to y + h * 0.5f)
        shape(p, light, x - w to y, x - w * 0.35f to y, x - w * 0.45f to y + h, x - w * 0.9f to y + h, x - w * 1.05f to y + h * 0.5f)
    }
    fun trilithon(x: Float, gap: Float, w: Float, h: Float, y: Float) {
        upright(x - gap, w, h, y)
        upright(x + gap, w, h, y)
        shape(p, stone, x - gap - w * 1.2f to y + h, x + gap + w * 1.2f to y + h, x + gap + w * 1.1f to y + h + 0.24f, x - gap - w * 1.15f to y + h + 0.22f)
        line(p, light, x - gap - w, y + h + 0.2f, x + gap + w, y + h + 0.21f, 0.04f)
    }
    trilithon(0.1f, 0.34f, 0.19f, 1.5f, 0.05f)
    trilithon(-1.45f, 0.36f, 0.2f, 1.2f, -0.05f)
    trilithon(1.55f, 0.36f, 0.2f, 1.25f, -0.05f)
    upright(-0.62f, 0.15f, 0.8f, -0.08f)
    shape(p, stone, 0.5f to -0.16f, 1.1f to -0.14f, 1.05f to 0.08f, 0.55f to 0.06f)
    shape(p, dark, -0.45f to -0.2f, 0.05f to -0.2f, 0f to -0.02f, -0.4f to -0.04f)
}

// Ireland: the Cliffs of Moher, with O'Brien's Tower on top.
internal fun DrawScope.cliffsOfMoher(p: Pen) {
    water(p, 0xFF4A7C98)
    val grass = lerp(landColors(p.spec).second, p.color(0xFF5E9A4A), 0.5f)
    val rock = p.color(0xFF6E6A64)
    fun head(x0: Float, x1: Float, h: Float, fade: Float) {
        val face = lerp(rock, p.color(0xFFA9BBCB), fade)
        val cliff = pathOf(p, listOf(x0 to -0.05f, x0 to h, x1 - 0.35f to h * 0.94f, x1 - 0.1f to h * 0.5f, x1 to -0.05f))
        strata(p, cliff, listOf(-0.1f to face, h * 0.25f to lerp(face, Color.Black, 0.12f), h * 0.45f to face, h * 0.65f to lerp(face, Color.White, 0.1f), h * 0.85f to lerp(face, Color.Black, 0.1f)))
        shape(p, lerp(grass, p.color(0xFFA9BBCB), fade), x0 to h - 0.12f, x0 to h + 0.05f, x1 - 0.7f to h + 0.05f, x1 - 0.33f to h * 0.93f, x1 - 0.5f to h - 0.14f)
        for (k in 0..5) oval(p, p.mist(0.6f), x1 - 0.1f - k * 0.45f, -0.04f, 0.25f, 0.045f)
    }
    head(-30f, 2.6f, 1.35f, 0.5f)
    head(-30f, 1.4f, 1.8f, 0.25f)
    head(-30f, 0.35f, 2.3f, 0f)
    val wall = p.lit(0xFF9C968A, 0xFFC8AA74)
    box(p, -0.95f, 2.3f, -0.55f, 2.95f, wall)
    box(p, -1.2f, 2.3f, -0.95f, 2.65f, wall)
    for (k in 0..2) box(p, -0.97f + k * 0.16f, 2.95f, -0.87f + k * 0.16f, 3.05f, wall)
    arch(p, p.window, -0.75f, 2.55f, 0.05f, 0.2f)
    // The sea stack.
    shape(p, lerp(rock, Color.Black, 0.1f), 0.75f to -0.08f, 0.85f to 0.6f, 0.97f to 0.85f, 1.1f to 0.5f, 1.2f to -0.08f)
}

// ---- France, Spain, Portugal ----

// Paris: the Arc de Triomphe.
internal fun DrawScope.arcDeTriomphe(p: Pen) {
    val stone = p.lit(0xFFE0D5BE, 0xFFF0D8A0)
    val shade = p.lit(0xFFB5A98F, 0xFFBE9E64)
    val deep = p.lit(0xFF8A7F69, 0xFF8C7040)
    box(p, -1.35f, 0f, 1.35f, 2.35f, stone)
    arch(p, deep, 0f, 0f, 0.52f, 1.62f)
    // Through the arch: the avenue and the sky at its end.
    arch(p, if (p.night) Color(0xFF2A3557) else p.color(0xFFC6D6E4), 0f, 0f, 0.38f, 1.42f)
    shape(p, p.color(0xFF6E737A), -0.3f to 0f, 0.3f to 0f, 0.03f to 0.4f, -0.03f to 0.4f)
    listOf(-1.35f to -0.52f, 0.52f to 1.35f).forEach { (a, b) ->
        box(p, a - 0.05f, 0f, b + 0.05f, 0.2f, shade)
        val x = (a + b) / 2
        // The sculpture groups, and the reliefs above them.
        hump(p, shade, x - 0.22f to 0.24f, x - 0.22f to 0.8f, x to 1.05f, x + 0.22f to 0.8f, x + 0.22f to 0.24f)
        line(p, stone, x - 0.1f, 0.35f, x + 0.04f, 0.82f, 0.05f)
        line(p, stone, x + 0.1f, 0.35f, x - 0.02f, 0.8f, 0.04f)
        box(p, x - 0.26f, 1.2f, x + 0.26f, 1.48f, shade)
    }
    box(p, -1.42f, 1.66f, 1.42f, 1.74f, shade)
    for (k in 0..18) box(p, -1.28f + k * 0.14f, 1.78f, -1.2f + k * 0.14f, 1.9f, shade)
    box(p, -1.45f, 1.93f, 1.45f, 2.0f, shade)
    for (k in 0..8) circle(p, shade, -1.2f + k * 0.3f, 2.17f, 0.065f)
    box(p, -1.42f, 2.33f, 1.42f, 2.42f, stone)
    if (p.night) glow(p, Color(0xFFFFC56B), 0f, 0.5f, 1.3f)
}

// Normandy: Mont-Saint-Michel, an abbey on a tidal island.
internal fun DrawScope.montSaintMichel(p: Pen) {
    water(p, 0xFF7C97A4, lights = listOf(-0.8f, 0f, 0.8f))
    val stone = p.lit(0xFFBFAE90, 0xFFE8C080)
    val shade = p.lit(0xFF8F8168, 0xFFA88450)
    val roof = p.color(0xFF59606A)
    hump(p, p.color(0xFF7A7264), -2.1f to -0.06f, -1.6f to 0.55f, -0.9f to 1.15f, 0f to 1.5f, 0.9f to 1.15f, 1.6f to 0.55f, 2.1f to -0.06f)
    listOf(-1.5f to 0.35f, -1.1f to 0.7f, 1.2f to 0.6f, 1.55f to 0.3f, 0.95f to 0.95f).forEach { (x, y) -> oval(p, p.color(0xFF4E7046), x, y, 0.3f, 0.17f) }
    // The village, climbing in rings.
    for (k in 0..7) { val x = -1.55f + k * 0.4f; house(p, x, x + 0.28f, 0.12f + 0.1f * (k % 2), 0.24f, if (k % 2 == 0) stone else shade, roof, rows = 1, peak = 0.17f) }
    for (k in 0..4) { val x = -1.0f + k * 0.42f; house(p, x, x + 0.3f, 0.55f + 0.1f * (k % 2), 0.24f, if (k % 2 == 1) stone else shade, roof, rows = 1, peak = 0.17f) }
    box(p, -1.9f, -0.06f, 1.9f, 0.16f, shade)
    listOf(-1.85f, -0.6f, 0.75f, 1.8f).forEach { x -> box(p, x - 0.14f, -0.06f, x + 0.14f, 0.3f, stone); cone(p, roof, x, 0.3f, 0.16f, 0.2f) }
    // The abbey.
    box(p, -0.85f, 1.05f, 0.85f, 1.65f, stone)
    for (k in 0..6) { arch(p, p.window, -0.72f + k * 0.24f, 1.2f, 0.05f, 0.32f); box(p, -0.62f + k * 0.24f, 1.05f, -0.58f + k * 0.24f, 1.7f, shade) }
    house(p, -0.55f, 0.6f, 1.65f, 0.35f, stone, roof, rows = 1, cols = 6, peak = 0.24f)
    box(p, -0.16f, 1.9f, 0.16f, 2.5f, stone)
    listOf(-0.07f, 0.07f).forEach { x -> arch(p, p.window, x, 2.1f, 0.035f, 0.28f) }
    cone(p, roof, 0f, 2.5f, 0.17f, 1.0f)
    circle(p, p.gold(), 0f, 3.52f, 0.05f)
}

// Lisbon: the Belém Tower at the edge of the Tagus.
internal fun DrawScope.belemTower(p: Pen) {
    water(p, 0xFF4F86A4, lights = listOf(-0.5f, 0.8f))
    val stone = p.lit(0xFFEDE2CA, 0xFFF4DCA4)
    val shade = p.lit(0xFFC4B594, 0xFFC4A468)
    fun turret(x: Float, y: Float, w: Float) {
        box(p, x - w, y, x + w, y + w * 2.2f, stone)
        dome(p, shade, x, y + w * 2.2f, w * 1.1f, w * 1.3f)
        circle(p, stone, x, y + w * 3.7f, w * 0.25f)
    }
    fun merlons(x0: Float, x1: Float, y: Float) {
        val n = ((x1 - x0) / 0.2f).toInt()
        for (k in 0..n) { val x = x0 + 0.06f + k * (x1 - x0 - 0.12f) / n; shape(p, stone, x - 0.07f to y, x + 0.07f to y, x + 0.07f to y + 0.1f, x to y + 0.17f, x - 0.07f to y + 0.1f) }
    }
    // The bastion, low over the water, then the tower behind.
    box(p, -0.95f, 0f, 0.25f, 2.3f, stone)
    box(p, 0f, 0f, 0.25f, 2.3f, shade)
    merlons(-0.95f, 0.25f, 2.3f)
    box(p, -0.75f, 2.3f, 0.05f, 2.75f, stone)
    merlons(-0.75f, 0.05f, 2.75f)
    listOf(-0.95f, 0.25f).forEach { x -> turret(x, 2.05f, 0.12f) }
    box(p, -0.8f, 1.35f, 0.1f, 1.43f, shade)
    for (k in 0..4) arch(p, p.window, -0.7f + k * 0.175f, 1.48f, 0.06f, 0.3f)
    listOf(-0.55f, -0.15f).forEach { x -> arch(p, p.window, x, 0.98f, 0.07f, 0.28f); arch(p, p.window, x, 1.95f, 0.06f, 0.24f) }
    box(p, -1.25f, -0.06f, 1.75f, 0.72f, stone)
    box(p, -1.28f, 0.6f, 1.78f, 0.66f, shade)
    for (k in 0..6) arch(p, p.window, -0.95f + k * 0.4f, 0.16f, 0.09f, 0.26f)
    merlons(-1.25f, 1.75f, 0.72f)
    listOf(-1.25f, 0.7f, 1.75f).forEach { x -> turret(x, 0.55f, 0.13f) }
}

// ---- Italy, Greece ----

// Pisa: the Leaning Tower, with the cathedral behind.
internal fun DrawScope.leaningTower(p: Pen) {
    val marble = p.lit(0xFFF3EEE2, 0xFFF2E2BC)
    val shade = p.lit(0xFFC6BDAA, 0xFFC0A878)
    val lead = p.color(0xFF8C9AA2)
    box(p, 0.95f, 0f, 2.6f, 0.95f, marble)
    shape(p, lead, 0.9f to 0.95f, 2.65f to 0.95f, 2.45f to 1.25f, 1.1f to 1.25f)
    box(p, 1.5f, 1.15f, 2.1f, 1.45f, marble)
    dome(p, lead, 1.8f, 1.45f, 0.32f, 0.45f)
    for (k in 0..6) arch(p, shade, 1.08f + k * 0.23f, 0.1f, 0.075f, 0.6f)
    box(p, -1.1f, -0.02f, 0.8f, 0.08f, lerp(landColors(p.spec).third, p.color(0xFF5E9A4A), 0.5f))
    rotate(5f, p.at(-0.2f, 0f)) {
        var y = 0f
        for (k in 0..7) {
            val half = if (k == 7) 0.38f else 0.5f
            val h = if (k == 0) 0.5f else 0.37f
            box(p, -0.2f - half, y, -0.2f + half, y + h, marble)
            box(p, -0.2f + half * 0.4f, y, -0.2f + half, y + h, shade)
            for (j in 0..6) arch(p, if (k == 7) p.window else p.lit(0xFF9A9180, 0xFF94794A), -0.2f - half * 0.86f + j * half * 0.287f, y + 0.03f, half * 0.1f, h * 0.72f)
            box(p, -0.2f - half - 0.04f, y + h - 0.05f, -0.2f + half + 0.04f, y + h, marble)
            y += h
        }
    }
}

// Venice: Saint Mark's from the water, with a gondola.
internal fun DrawScope.venice(p: Pen) {
    val brick = p.lit(0xFFB9654A, 0xFFD07A54)
    val white = p.white()
    val pink = p.lit(0xFFE8C4AE, 0xFFF0CCA0)
    val green = p.color(0xFF5E9484)
    // The campanile.
    box(p, -1.0f, 0f, -0.55f, 2.35f, brick)
    for (k in 0..2) line(p, lerp(brick, Color.Black, 0.2f), -0.9f + k * 0.125f, 0.1f, -0.9f + k * 0.125f, 2.25f, 0.025f)
    box(p, -1.04f, 2.35f, -0.51f, 2.7f, white)
    for (k in 0..3) arch(p, p.window, -0.95f + k * 0.117f, 2.4f, 0.035f, 0.24f)
    box(p, -1.0f, 2.7f, -0.55f, 2.9f, brick)
    shape(p, green, -1.02f to 2.9f, -0.53f to 2.9f, -0.775f to 3.6f)
    circle(p, p.gold(), -0.775f, 3.64f, 0.05f)
    // The basilica's domes behind the Doge's Palace.
    listOf(0.0f to 0.27f, 0.5f to 0.33f, 1.0f to 0.27f).forEach { (x, r) ->
        dome(p, p.color(0xFF9BA6AC), x, 1.32f, r, r * 1.3f)
        line(p, p.gold(), x, 1.32f + r * 1.3f, x, 1.32f + r * 1.3f + 0.2f, 0.035f)
    }
    box(p, -0.3f, 0f, 2.3f, 1.35f, pink)
    for (r in 0..3) for (k in 0..11) shape(p, lerp(pink, brick, 0.3f), -0.2f + k * 0.21f + (r % 2) * 0.1f to 0.86f + r * 0.11f, -0.15f + k * 0.21f + (r % 2) * 0.1f to 0.91f + r * 0.11f, -0.1f + k * 0.21f + (r % 2) * 0.1f to 0.86f + r * 0.11f, -0.15f + k * 0.21f + (r % 2) * 0.1f to 0.81f + r * 0.11f)
    for (k in 0..3) pointedArch(p, p.window, 0.1f + k * 0.6f, 0.86f, 0.09f, 0.34f)
    box(p, -0.3f, 0.4f, 2.3f, 0.76f, white)
    for (k in 0..15) pointedArch(p, p.color(0xFF6B5A4E), -0.2f + k * 0.16f, 0.43f, 0.05f, 0.27f)
    for (k in 0..8) pointedArch(p, p.color(0xFF5E4E44), -0.14f + k * 0.285f, 0f, 0.11f, 0.37f)
    for (k in 0..12) shape(p, white, -0.28f + k * 0.2f to 1.35f, -0.16f + k * 0.2f to 1.35f, -0.22f + k * 0.2f to 1.5f)
    water(p, 0xFF4F8F94, lights = listOf(-0.8f, 0.3f, 1.4f))
    listOf(-1.7f, -1.5f, 2.1f).forEach { x -> line(p, p.color(0xFF6B4630), x, -0.4f, x + 0.03f, 0.35f, 0.06f) }
    val hull = p.color(0xFF1E1E22)
    val y = -0.5f
    shape(p, hull, -1.5f to y + 0.5f, -1.38f to y + 0.16f, -0.9f to y, 0.6f to y, 1.15f to y + 0.16f, 1.35f to y + 0.42f, 1.0f to y + 0.2f, 0.5f to y + 0.15f, -0.8f to y + 0.15f, -1.2f to y + 0.22f)
    box(p, -0.35f, y + 0.12f, 0.15f, y + 0.24f, p.color(0xFFA8322A))
    box(p, 0.68f, y + 0.15f, 0.8f, y + 0.5f, p.color(0xFF26262A))
    box(p, 0.64f, y + 0.48f, 0.84f, y + 0.82f, p.white())
    for (k in 0..2) box(p, 0.64f, y + 0.53f + k * 0.1f, 0.84f, y + 0.57f + k * 0.1f, p.color(0xFF2B3F78))
    circle(p, p.color(0xFFD0A080), 0.74f, y + 0.92f, 0.08f)
    oval(p, p.color(0xFFE2C77A), 0.74f, y + 0.98f, 0.15f, 0.035f)
    line(p, p.color(0xFF7A5232), 0.98f, y + 0.85f, 0.3f, y - 0.12f, 0.03f)
}

// Milan: the cathedral, a forest of marble spires.
internal fun DrawScope.milanDuomo(p: Pen) {
    val marble = p.lit(0xFFF0E6DC, 0xFFF4E0BC)
    val shade = p.lit(0xFFC9BBAC, 0xFFC4A87C)
    fun spire(x: Float, y: Float, h: Float, w: Float = 0.05f) {
        shape(p, marble, x - w to y, x + w to y, x + w * 0.7f to y + h * 0.5f, x to y + h, x - w * 0.7f to y + h * 0.5f)
        line(p, shade, x + w * 0.4f, y, x, y + h * 0.9f, 0.015f)
    }
    for (k in 0..8) spire(-1.2f + k * 0.3f, 1.3f, 1.1f - abs(k - 4) * 0.08f, 0.04f)
    // The great spire with its golden Madonnina.
    shape(p, marble, -0.24f to 1.5f, 0.24f to 1.5f, 0.1f to 2.3f, 0.03f to 3.35f, -0.03f to 3.35f, -0.1f to 2.3f)
    listOf(-0.2f, 0.2f).forEach { x -> spire(x, 1.9f, 0.65f, 0.035f) }
    circle(p, p.gold(), 0f, 3.42f, 0.055f)
    shape(p, marble, -1.55f to 0f, 1.55f to 0f, 1.55f to 1.05f, 0.95f to 1.25f, 0.9f to 1.5f, 0f to 1.95f, -0.9f to 1.5f, -0.95f to 1.25f, -1.55f to 1.05f)
    for (k in 0..5) { val x = -1.5f + k * 0.6f; val top = 1.15f + (1.5f - abs(x)) * 0.5f; box(p, x - 0.075f, 0f, x + 0.075f, top, lerp(marble, shade, 0.5f)); spire(x, top, 0.6f, 0.06f) }
    for (k in 0..4) {
        val x = -1.2f + k * 0.6f
        val h = if (k == 2) 0.62f else 0.45f
        pointedArch(p, shade, x, 0f, 0.17f, h + 0.1f)
        pointedArch(p, p.color(0xFF5E4A3C), x, 0f, 0.11f, h)
        pointedArch(p, p.window, x, h + 0.2f, 0.09f, 0.42f)
    }
    pointedArch(p, p.window, 0f, 1.28f, 0.13f, 0.42f)
    for (k in 0..10) { val x = -0.85f + k * 0.17f; spire(x, 1.92f - abs(x) * 0.48f - 0.02f, 0.2f, 0.025f) }
}

// Athens: the Parthenon on the Acropolis.
internal fun DrawScope.acropolis(p: Pen) {
    val rock = p.color(0xFFAE9F88)
    shape(p, rock, -2.6f to -0.03f, -2.3f to 0.5f, -2.1f to 0.95f, -1.5f to 1.12f, 1.6f to 1.12f, 2.1f to 0.9f, 2.3f to 0.45f, 2.7f to -0.03f)
    for (k in 0..8) { val x = -2.1f + k * 0.5f; shape(p, lerp(rock, Color.Black, 0.18f), x to 0.95f, x + 0.16f to 0.55f, x + 0.3f to 0f, x + 0.06f to 0f, x + 0.04f to 0.5f) }
    box(p, -2.05f, 0.85f, 2.0f, 1.14f, p.sandShade())
    listOf(-2.2f, -1.6f, -0.9f, 0.4f, 1.2f, 2.1f).forEachIndexed { i, x -> oval(p, p.color(0xFF5E7448), x, 0.07f, 0.32f, 0.16f + (i % 2) * 0.06f) }
    val marble = p.lit(0xFFEBDDBE, 0xFFFFDE98)
    val shade = p.lit(0xFFC2B08A, 0xFFCC9E54)
    val inside = p.lit(0xFF9A8B6C, 0xFFA87C3C)
    for (k in 0..2) box(p, -1.5f + k * 0.05f, 1.14f + k * 0.06f, 1.5f - k * 0.05f, 1.2f + k * 0.06f, if (k % 2 == 0) shade else marble)
    box(p, -1.15f, 1.32f, 1.15f, 2.05f, inside)
    for (k in 0..7) { val x = -1.26f + k * 0.36f; shape(p, marble, x - 0.1f to 1.32f, x + 0.1f to 1.32f, x + 0.08f to 2.1f, x - 0.08f to 2.1f); line(p, shade, x + 0.045f, 1.35f, x + 0.04f, 2.08f, 0.025f); box(p, x - 0.13f, 2.08f, x + 0.13f, 2.14f, marble) }
    box(p, -1.42f, 2.14f, 1.42f, 2.24f, marble)
    box(p, -1.42f, 2.24f, 1.42f, 2.4f, shade)
    for (k in 0..14) box(p, -1.36f + k * 0.19f, 2.25f, -1.3f + k * 0.19f, 2.39f, marble)
    // The pediment, its middle long gone.
    shape(p, marble, -1.48f to 2.4f, 1.48f to 2.4f, 0.75f to 2.64f, 0.55f to 2.56f, 0.15f to 2.5f, -0.35f to 2.52f, -0.5f to 2.72f)
}

// Santorini: white houses and blue domes over the caldera.
internal fun DrawScope.santorini(p: Pen) {
    water(p, 0xFF2F74A8)
    hump(p, p.color(0xFF8096AC), 1.6f to 0f, 2.4f to 0.4f, 3.6f to 0.5f, 4.6f to 0f)
    val rock = p.color(0xFF8C5E4A)
    val cliff = pathOf(p, listOf(-30f to -0.1f, -30f to 2.2f, -3.2f to 1.7f, -1.5f to 1.5f, 0.2f to 1.1f, 1.2f to 0.6f, 1.8f to -0.1f))
    strata(p, cliff, listOf(-0.2f to rock, 0.3f to lerp(rock, Color.Black, 0.2f), 0.55f to p.color(0xFFA9745A), 0.9f to rock))
    val white = p.white()
    val shade = p.whiteShade()
    val blue = p.lit(0xFF2F6FC4, 0xFF3A7AD0)
    fun cube(x: Float, y: Float, w: Float, h: Float) {
        box(p, x, y, x + w, y + h, white)
        box(p, x + w * 0.72f, y, x + w, y + h, shade)
        arch(p, p.window, x + w * 0.25f, y + h * 0.2f, w * 0.1f, h * 0.45f)
        box(p, x + w * 0.45f, y, x + w * 0.62f, y + h * 0.55f, blue)
    }
    listOf(listOf(-2.9f, 1.6f, 0.55f, 0.5f), listOf(-2.3f, 1.55f, 0.5f, 0.42f), listOf(-1.1f, 1.35f, 0.5f, 0.45f), listOf(-2.7f, 1.2f, 0.6f, 0.45f), listOf(-2.0f, 1.1f, 0.55f, 0.45f), listOf(-0.55f, 1.1f, 0.5f, 0.45f), listOf(-1.4f, 0.9f, 0.5f, 0.42f), listOf(-0.85f, 0.72f, 0.5f, 0.4f), listOf(0.0f, 0.8f, 0.55f, 0.42f), listOf(-0.25f, 0.45f, 0.5f, 0.38f), listOf(0.65f, 0.5f, 0.45f, 0.36f))
        .forEach { (x, y, w, h) -> cube(x, y, w, h) }
    // The domed church with its bell gable.
    box(p, -1.75f, 1.45f, -1.1f, 1.95f, white)
    box(p, -1.62f, 1.95f, -1.22f, 2.1f, white)
    dome(p, blue, -1.42f, 2.1f, 0.3f, 0.34f)
    cross(p, white, -1.42f, 2.42f, 0.2f)
    dome(p, blue, 0.28f, 1.2f, 0.22f, 0.25f)
    cross(p, white, 0.28f, 1.43f, 0.15f)
    box(p, -1.02f, 1.75f, -0.66f, 2.4f, white)
    arch(p, if (p.night) p.window else p.color(0xFF8FB4D4), -0.84f, 1.95f, 0.09f, 0.3f)
    cone(p, white, -0.84f, 2.38f, 0.2f, 0.16f)
    boat(p, 2.4f, -0.3f, 0.6f, white, p.white())
}

// ---- Central Europe ----

// Cologne: the cathedral's twin spires by the Rhine.
internal fun DrawScope.cologneCathedral(p: Pen) {
    val stone = p.lit(0xFF8C877E, 0xFFB8A47C)
    val light = p.lit(0xFFA9A398, 0xFFD4BE90)
    val dark = p.lit(0xFF646058, 0xFF80704E)
    shape(p, dark, 0.3f to 0f, 2.0f to 0f, 2.0f to 1.1f, 1.8f to 1.55f, 0.3f to 1.55f)
    for (k in 0..4) { pointedArch(p, p.window, 1.0f + k * 0.22f, 0.25f, 0.06f, 0.75f); cone(p, stone, 0.92f + k * 0.24f, 1.1f, 0.04f, 0.5f) }
    cone(p, dark, 1.45f, 1.55f, 0.08f, 0.9f)
    box(p, -0.35f, 0f, 0.35f, 1.5f, stone)
    shape(p, stone, -0.35f to 1.5f, 0.35f to 1.5f, 0f to 2.0f)
    pointedArch(p, p.window, 0f, 0.75f, 0.17f, 0.75f)
    pointedArch(p, dark, 0f, 0f, 0.2f, 0.62f)
    listOf(-0.68f, 0.68f).forEach { x ->
        box(p, x - 0.37f, 0f, x + 0.37f, 1.95f, stone)
        listOf(-0.37f, 0f, 0.37f).forEach { d -> box(p, x + d - 0.05f, 0f, x + d + 0.05f, 2.0f, light); cone(p, light, x + d, 2.0f, 0.06f, 0.4f) }
        for (r in 0..2) listOf(-0.18f, 0.18f).forEach { d -> pointedArch(p, if (r == 0) dark else p.window, x + d, 0.08f + r * 0.64f, 0.085f, 0.5f) }
        box(p, x - 0.27f, 1.95f, x + 0.27f, 2.45f, stone)
        listOf(-0.12f, 0.12f).forEach { d -> pointedArch(p, p.window, x + d, 2.02f, 0.055f, 0.36f) }
        cone(p, light, x, 2.42f, 0.29f, 1.45f)
        for (k in 0..5) { val w = 0.25f * (1 - k / 6.5f); line(p, dark, x - w, 2.5f + k * 0.21f, x + w, 2.5f + k * 0.21f, 0.022f) }
        line(p, dark, x, 2.45f, x, 3.8f, 0.022f)
    }
}

// Bavaria: Neuschwanstein, the fairy-tale castle under the Alps.
internal fun DrawScope.neuschwanstein(p: Pen) {
    hump(p, p.color(0xFF77746C), -2.2f to -0.04f, -1.6f to 0.7f, -0.9f to 1.05f, 0.8f to 1.05f, 1.5f to 0.6f, 2.2f to -0.04f)
    val white = p.lit(0xFFEFECE4, 0xFFF2E4C4)
    val shade = p.lit(0xFFC8C4BA, 0xFFC4B084)
    val roof = p.color(0xFF52687E)
    // The gatehouse in red brick, then the palace with its towers.
    house(p, 0.95f, 1.45f, 0.75f, 0.45f, p.lit(0xFFB5664C, 0xFFC87A58), roof, rows = 1)
    box(p, 0.4f, 0.95f, 1.0f, 1.4f, shade)
    house(p, -0.95f, 0.1f, 0.95f, 1.05f, white, roof, rows = 4, cols = 6, peak = 0.5f)
    steeple(p, 0.25f, 0.17f, 0.95f, 2.75f, 3.55f, white, roof)
    box(p, 0.04f, 2.6f, 0.46f, 2.72f, shade)
    steeple(p, -1.0f, 0.12f, 0.9f, 2.15f, 2.75f, white, roof)
    steeple(p, 0.55f, 0.1f, 0.95f, 1.8f, 2.25f, white, roof)
    steeple(p, 0.95f, 0.11f, 0.8f, 1.6f, 2.0f, shade, roof)
    listOf(2.3f, 2.0f, 1.6f).forEach { y -> box(p, 0.21f, y, 0.28f, y + 0.14f, p.window) }
    listOf(-2.1f to 0f, -1.8f to 0.2f, -1.45f to 0.45f, -1.15f to 0.3f, -0.8f to 0.45f, -0.4f to 0.3f, 0f to 0.42f, 0.4f to 0.25f, 0.8f to 0.35f, 1.2f to 0.2f, 1.6f to 0.1f, 2.0f to -0.05f)
        .forEachIndexed { i, (x, y) -> spruce(p, x, y, 0.58f + (i % 3) * 0.08f) }
}

// Prague: Charles Bridge below the castle.
internal fun DrawScope.prague(p: Pen) {
    hump(p, p.hillside(0.1f), -3.2f to 0f, -2.2f to 1.0f, 0f to 1.3f, 2.2f to 1.0f, 3.4f to 0f)
    val wall = p.lit(0xFFE8D6B4, 0xFFF4D89C)
    val dark = p.lit(0xFF6B665E, 0xFF94805A)
    val red = p.color(0xFFC0633E)
    box(p, -2.1f, 1.1f, 2.0f, 1.5f, wall)
    shape(p, red, -2.15f to 1.5f, 2.05f to 1.5f, 1.95f to 1.65f, -2.05f to 1.65f)
    for (k in 0..19) box(p, -2.0f + k * 0.205f, 1.2f, -1.92f + k * 0.205f, 1.36f, p.window)
    // Saint Vitus Cathedral.
    box(p, -0.45f, 1.5f, 0.7f, 2.05f, dark)
    shape(p, p.color(0xFF4E6A66), -0.45f to 2.05f, 0.7f to 2.05f, 0.6f to 2.3f, -0.35f to 2.3f)
    listOf(-0.5f, -0.25f).forEach { x -> steeple(p, x, 0.09f, 1.5f, 2.5f, 3.05f, dark, dark) }
    box(p, 0.16f, 1.5f, 0.44f, 2.7f, dark)
    onion(p, p.color(0xFF5E9484), 0.3f, 2.7f, 0.17f)
    for (k in 0..8) { val x = -2.2f + k * 0.48f; house(p, x, x + 0.4f, 0.35f + (k * 5 % 3) * 0.1f, 0.38f, p.color(listOf(0xFFEED9A8, 0xFFE8B9A0, 0xFFDDE0C0)[k % 3]), red, rows = 1, cols = 3) }
    water(p, 0xFF52788A, lights = listOf(-1.9f, -0.4f, 1.1f))
    val stone = p.lit(0xFFAC9B7C, 0xFFDCB470)
    box(p, -30f, 0.16f, 30f, 0.46f, stone)
    for (k in -25..35) { val x = -5.2f + k * 1.0f; box(p, x - 0.14f, -0.16f, x + 0.14f, 0.3f, stone); arch(p, lerp(p.color(0xFF52788A), Color.Black, 0.3f), x + 0.5f, -0.06f, 0.36f, 0.42f) }
    for (k in -25..35) { val x = -5.2f + k * 1.0f; box(p, x - 0.05f, 0.46f, x + 0.05f, 0.6f, stone); hump(p, dark, x - 0.06f to 0.6f, x - 0.05f to 0.8f, x to 0.92f, x + 0.05f to 0.8f, x + 0.06f to 0.6f) }
    // The Old Town bridge tower.
    box(p, 2.2f, 0f, 2.75f, 1.75f, dark)
    pointedArch(p, p.window, 2.475f, 0.46f, 0.15f, 0.5f)
    shape(p, p.color(0xFF3E444C), 2.15f to 1.75f, 2.8f to 1.75f, 2.6f to 2.45f, 2.35f to 2.45f)
    listOf(2.2f, 2.75f).forEach { x -> cone(p, p.color(0xFF3E444C), x, 1.75f, 0.08f, 0.45f) }
}

// Budapest: the Parliament on the Danube.
internal fun DrawScope.budapestParliament(p: Pen) {
    val stone = p.lit(0xFFEDE4D2, 0xFFFFDE94)
    val shade = p.lit(0xFFC4B8A2, 0xFFD0A454)
    val roof = p.lit(0xFF8A4A3E, 0xFFA85E44)
    box(p, -2.6f, 0f, 2.6f, 0.95f, stone)
    shape(p, roof, -2.6f to 0.95f, 2.6f to 0.95f, 2.45f to 1.25f, -2.45f to 1.25f)
    for (k in 0..25) { val x = -2.5f + k * 0.2f; pointedArch(p, p.window, x, 0.12f, 0.045f, 0.3f); pointedArch(p, p.window, x, 0.55f, 0.045f, 0.28f); if (k % 2 == 0) cone(p, stone, x + 0.1f, 0.92f, 0.035f, 0.42f) }
    box(p, -2.6f, 0.46f, 2.6f, 0.5f, shade)
    listOf(-1.55f, 1.55f).forEach { x ->
        box(p, x - 0.3f, 0f, x + 0.3f, 1.35f, stone)
        shape(p, roof, x - 0.34f to 1.35f, x + 0.34f to 1.35f, x to 1.95f)
        listOf(-0.3f, 0.3f).forEach { d -> steeple(p, x + d, 0.07f, 0f, 1.55f, 2.1f, stone, shade) }
    }
    listOf(-0.68f, 0.68f).forEach { x -> steeple(p, x, 0.13f, 0f, 1.75f, 2.85f, stone, shade) }
    // The dome, ribbed and ringed with pinnacles.
    box(p, -0.52f, 0f, 0.52f, 1.6f, stone)
    for (k in 0..4) pointedArch(p, p.window, -0.36f + k * 0.18f, 1.1f, 0.05f, 0.38f)
    hump(p, roof, -0.5f to 1.6f, -0.54f to 2.0f, -0.3f to 2.35f, 0f to 2.55f, 0.3f to 2.35f, 0.54f to 2.0f, 0.5f to 1.6f)
    for (k in -2..2) curve(p, stone, 0.03f, k * 0.2f to 1.6f, k * 0.21f to 2.05f, 0f to 2.45f)
    for (k in 0..6) cone(p, stone, -0.51f + k * 0.17f, 1.55f, 0.04f, 0.4f)
    steeple(p, 0f, 0.08f, 2.38f, 2.65f, 3.35f, stone, shade)
    water(p, 0xFF4F7488, lights = listOf(-2.2f, -1.55f, -0.7f, 0f, 0.7f, 1.55f, 2.2f))
}

// Vienna: the Prater's giant wheel, and Saint Stephen's patterned roof.
internal fun DrawScope.vienna(p: Pen) {
    val stone = p.lit(0xFFB5AA98, 0xFFD8BE8C)
    val dark = p.lit(0xFF80776A, 0xFF947C50)
    box(p, -1.9f, 0f, -0.4f, 0.95f, stone)
    val roof = pathOf(p, listOf(-1.95f to 0.95f, -0.35f to 0.95f, -0.5f to 1.75f, -1.8f to 1.75f))
    drawPath(roof, p.color(0xFF4A5A52))
    clipPath(roof) {
        for (k in 0..9) {
            curve(p, p.color(0xFFE3C25A), 0.05f, -2.1f + k * 0.22f to 0.95f, -1.99f + k * 0.22f to 1.35f, -2.1f + k * 0.22f to 1.75f)
            line(p, p.white(), -2.05f + k * 0.22f, 0.95f, -1.83f + k * 0.22f, 1.75f, 0.03f)
        }
    }
    for (k in 0..5) pointedArch(p, p.window, -1.75f + k * 0.25f, 0.2f, 0.07f, 0.55f)
    box(p, -0.85f, 0f, -0.35f, 1.7f, stone)
    for (r in 0..2) pointedArch(p, p.window, -0.6f, 0.2f + r * 0.5f, 0.09f, 0.38f)
    listOf(-0.85f, -0.35f).forEach { x -> cone(p, dark, x, 1.65f, 0.07f, 0.55f) }
    cone(p, dark, -0.6f, 1.65f, 0.25f, 1.9f)
    // The Riesenrad.
    val iron = p.lit(0xFF8C5A48, 0xFFD89A70)
    listOf(-1f, 1f).forEach { d -> line(p, iron, 1.25f + d * 0.7f, 0f, 1.25f, 1.55f, 0.09f) }
    if (p.night) glow(p, Color(0xFFFFA860), 1.25f, 1.55f, 1.6f)
    wheel(p, 1.25f, 1.55f, 1.2f, 14, iron, p.lit(0xFFB8322A, 0xFFE04A3A))
    box(p, 0.5f, 0f, 2.0f, 0.18f, dark)
}

// Brussels: the Atomium.
internal fun DrawScope.atomium(p: Pen) {
    val steel = p.lit(0xFFB9C4CE, 0xFF8FA4BC)
    val dark = p.lit(0xFF7D8A97, 0xFF5A6C84)
    val top = 0f to 3.05f
    val bottom = 0f to 0.42f
    val ring = listOf(-1.15f to 2.2f, 0.05f to 2.02f, 1.15f to 2.2f, -1.15f to 1.25f, -0.05f to 1.45f, 1.15f to 1.25f)
    val centre = 0f to 1.73f
    fun tube(a: Pair<Float, Float>, b: Pair<Float, Float>) = line(p, dark, a.first, a.second, b.first, b.second, 0.09f)
    listOf(-0.95f, 0.95f).forEach { x -> line(p, dark, x * 1.1f, 1.2f, x * 0.6f, 0f, 0.07f) }
    listOf(0, 2).forEach { tube(top, ring[it]); tube(bottom, ring[it + 3]) }
    tube(ring[0], ring[3]); tube(ring[2], ring[5]); tube(top, bottom)
    listOf(0, 2, 3, 5).forEach { tube(centre, ring[it]) }
    fun ball(x: Float, y: Float, r: Float) {
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = if (p.night) 0.5f else 1f), steel, dark), p.at(x - r * 0.35f, y + r * 0.35f), r * 1.5f * p.s), r * p.s, p.at(x, y))
        if (p.night) for (k in 0..7) { val a = k * PI / 4; circle(p, Color(0xFFFFF0C8), x + (cos(a) * r * 0.75f).toFloat(), y + (sin(a) * r * 0.75f).toFloat(), 0.022f) }
        else oval(p, dark, x, y - r * 0.05f, r * 0.6f, r * 0.08f)
    }
    (ring.filterIndexed { i, _ -> i != 1 && i != 4 } + listOf(top, bottom)).forEach { ball(it.first, it.second, 0.35f) }
    ball(centre.first, centre.second, 0.4f)
    box(p, -0.75f, 0f, 0.75f, 0.14f, p.whiteShade())
}

// Switzerland: the Matterhorn, and a chalet in the meadow.
internal fun DrawScope.matterhorn(p: Pen) {
    val lit = p.color(0xFF98A2AE)
    val dark = p.color(0xFF5E6A78)
    shape(p, lit, -1.9f to 0f, -1.2f to 0.8f, -0.75f to 1.35f, -0.5f to 2.1f, -0.15f to 3.0f, 0.05f to 3.25f, 0.22f to 3.15f, 0.2f to 2.0f, 0.3f to 1.0f, 0.2f to 0f)
    shape(p, dark, 0.05f to 3.25f, 0.3f to 3.12f, 0.5f to 2.5f, 0.85f to 1.7f, 1.2f to 1.05f, 1.9f to 0f, 0.1f to 0f, 0.2f to 1.0f, 0.05f to 2.0f)
    val snow = p.lit(0xFFF7FAFD, 0xFF9AAAC2)
    shape(p, snow, -0.48f to 2.12f, -0.15f to 3.0f, 0.05f to 3.25f, 0.06f to 2.6f, -0.08f to 2.1f, -0.2f to 2.3f)
    shape(p, snow, -1.2f to 0.8f, -0.75f to 1.35f, -0.55f to 1.85f, -0.35f to 1.5f, -0.2f to 1.7f, 0.05f to 1.2f, -0.15f to 0.8f, -0.45f to 1.0f, -0.7f to 0.6f)
    shape(p, lerp(snow, dark, 0.35f), 0.5f to 2.5f, 0.85f to 1.7f, 1.2f to 1.05f, 0.85f to 1.2f, 0.6f to 0.9f, 0.5f to 1.5f, 0.35f to 1.8f)
    hump(p, p.hillside(0.04f), -3.0f to -0.05f, -1.7f to 0.4f, 0f to 0.3f, 1.6f to 0.42f, 3.0f to -0.05f)
    listOf(-2.2f, -1.9f, -1.6f, 1.75f, 2.05f, 2.35f).forEachIndexed { i, x -> spruce(p, x, 0.1f, 0.65f + (i % 2) * 0.15f) }
    val wood = p.color(0xFF7E5030)
    box(p, 0.35f, 0.12f, 1.25f, 0.32f, p.white())
    box(p, 0.35f, 0.32f, 1.25f, 0.7f, wood)
    shape(p, p.color(0xFF57392A), 0.2f to 0.64f, 1.4f to 0.64f, 0.8f to 1.08f)
    for (k in 0..2) { box(p, 0.46f + k * 0.28f, 0.42f, 0.6f + k * 0.28f, 0.58f, p.window); oval(p, p.color(0xFFC8402F), 0.53f + k * 0.28f, 0.38f, 0.1f, 0.035f) }
}

// Warsaw: the Palace of Culture and Science.
internal fun DrawScope.palaceOfCulture(p: Pen) {
    block(p, -2.1f, -1.65f, 1.9f, p.color(0xFF7C93AA), 21)
    block(p, 1.6f, 2.15f, 2.2f, p.color(0xFF8AA0B4), 24)
    val stone = p.lit(0xFFD6C6A4, 0xFFE8C88C)
    val shade = p.lit(0xFFAA9A7A, 0xFFAE8C54)
    fun tier(half: Float, y0: Float, y1: Float) {
        box(p, -half, y0, half, y1, stone)
        box(p, half * 0.5f, y0, half, y1, shade)
        windowGrid(p, -half + 0.05f, half - 0.05f, y0 + 0.06f, y1 - 0.06f, (half * 11).toInt().coerceAtLeast(2), ((y1 - y0) * 6).toInt().coerceAtLeast(1), (y0 * 10).toInt())
        for (k in 0..4) box(p, -half + k * half * 0.475f, y1, -half + k * half * 0.475f + half * 0.1f, y1 + 0.08f, stone)
    }
    tier(1.4f, 0f, 0.65f)
    listOf(-1f, 1f).forEach { d -> box(p, d * 1.1f - 0.2f, 0.65f, d * 1.1f + 0.2f, 1.0f, stone); cone(p, stone, d * 1.1f, 1.0f, 0.1f, 0.3f) }
    tier(0.75f, 0.65f, 1.15f)
    tier(0.5f, 1.15f, 2.65f)
    listOf(-0.5f, 0.5f).forEach { x -> cone(p, stone, x, 2.65f, 0.07f, 0.35f) }
    tier(0.34f, 2.65f, 3.0f)
    circle(p, p.lit(0xFFF6F2E4, 0xFFFFF2C0), 0f, 2.84f, 0.13f)
    line(p, p.color(0xFF3A3A3A), 0f, 2.84f, 0.06f, 2.9f, 0.02f)
    tier(0.2f, 3.0f, 3.25f)
    cone(p, shade, 0f, 3.25f, 0.13f, 1.1f)
    posts(p, stone, -0.45f, 0.45f, 6, 0f, 0.5f, 0.06f)
}

// Kyiv: Saint Michael's Golden-Domed Monastery, blue, white and gold.
internal fun DrawScope.goldenDomes(p: Pen) {
    val blue = p.lit(0xFF7FB2DC, 0xFF86B4E0)
    val white = p.white()
    val gold = p.gold()
    fun drum(x: Float, half: Float, y0: Float, y1: Float, r: Float) {
        box(p, x - half, y0, x + half, y1, blue)
        listOf(-0.5f, 0.5f).forEach { d -> arch(p, p.window, x + d * half, y0 + (y1 - y0) * 0.2f, half * 0.2f, (y1 - y0) * 0.6f) }
        box(p, x - half - 0.03f, y1 - 0.05f, x + half + 0.03f, y1, white)
        onion(p, gold, x, y1, r)
        cross(p, gold, x, y1 + r * 2.1f, 0.24f)
    }
    drum(-1.25f, 0.19f, 1.1f, 1.45f, 0.24f)
    drum(1.25f, 0.19f, 1.1f, 1.45f, 0.24f)
    box(p, -1.55f, 0f, 1.55f, 1.1f, blue)
    drum(-0.68f, 0.2f, 1.1f, 1.65f, 0.26f)
    drum(0.68f, 0.2f, 1.1f, 1.65f, 0.26f)
    listOf(-1.05f, 1.05f).forEach { x -> hump(p, blue, x - 0.45f to 1.08f, x - 0.35f to 1.3f, x to 1.5f, x + 0.35f to 1.3f, x + 0.45f to 1.08f) }
    drum(0f, 0.32f, 1.2f, 2.0f, 0.42f)
    hump(p, blue, -0.55f to 1.08f, -0.45f to 1.4f, 0f to 1.72f, 0.45f to 1.4f, 0.55f to 1.08f)
    circle(p, gold, 0f, 1.3f, 0.12f)
    box(p, -1.58f, 1.04f, 1.58f, 1.12f, white)
    for (k in 0..7) box(p, -1.55f + k * 0.43f, 0f, -1.47f + k * 0.43f, 1.06f, white)
    for (k in 0..6) if (k != 3) { arch(p, white, -1.3f + k * 0.433f, 0.28f, 0.12f, 0.58f); arch(p, p.window, -1.3f + k * 0.433f, 0.32f, 0.08f, 0.48f) }
    arch(p, gold, 0f, 0f, 0.17f, 0.7f)
    arch(p, p.color(0xFF6B4A2E), 0f, 0f, 0.12f, 0.6f)
}

// ---- The North ----

// Copenhagen: the painted houses and old ships of Nyhavn.
internal fun DrawScope.nyhavn(p: Pen) {
    val walls = listOf(0xFFE2A13A, 0xFFC8503C, 0xFF4F86B0, 0xFFF0E2C4, 0xFFD87848, 0xFF6FA08A, 0xFFE8C860, 0xFFA8443C)
    var x = -2.6f
    for (k in 0..8) {
        val w = 0.5f + (k * 3 % 3) * 0.06f
        house(p, x, x + w, 0f, 1.3f + (k * 5 % 4) * 0.16f, p.lit(walls[k % 8], walls[k % 8]).let { if (p.night) lerp(it, Color(0xFF0B1226), 0.45f) else it }, p.color(if (k % 2 == 0) 0xFFB0543C else 0xFF50565E), rows = 4, cols = 3, peak = 0.38f)
        x += w + 0.02f
    }
    water(p, 0xFF47708A, lights = listOf(-2.2f, -1.2f, -0.2f, 0.9f, 1.8f))
    fun ship(x: Float, k: Float, hull: Long) {
        val y = -0.4f
        listOf(-0.35f, 0.3f).forEach { d ->
            line(p, p.color(0xFF8A6236), x + d * k, y + 0.2f, x + d * k, y + 2.3f * k, 0.05f)
            listOf(1.2f, 1.7f).forEach { h -> line(p, p.color(0xFF8A6236), x + (d - 0.25f) * k, y + h * k, x + (d + 0.25f) * k, y + h * k, 0.035f) }
            line(p, p.color(0xFF3C3C3C), x + d * k, y + 2.25f * k, x - 0.9f * k, y + 0.35f, 0.012f)
            line(p, p.color(0xFF3C3C3C), x + d * k, y + 2.25f * k, x + 1.1f * k, y + 0.4f, 0.012f)
        }
        shape(p, p.color(hull), x - 1.0f * k to y + 0.36f, x + 0.9f * k to y + 0.3f, x + 1.3f * k to y + 0.48f, x + 0.8f * k to y - 0.06f, x - 0.8f * k to y - 0.06f)
        line(p, p.white(), x - 0.95f * k, y + 0.26f, x + 1.0f * k, y + 0.26f, 0.035f)
    }
    ship(-0.9f, 0.95f, 0xFF2F4F48)
    ship(1.5f, 0.8f, 0xFF7A3A2C)
}

// Stockholm: the City Hall with its three crowns.
internal fun DrawScope.stockholmCityHall(p: Pen) {
    val brick = p.lit(0xFFA4543E, 0xFFC4704E)
    val dark = p.lit(0xFF7C3E2E, 0xFF8C4C34)
    val copper = p.lit(0xFF6FA894, 0xFF7CB8A2)
    val gold = p.gold()
    box(p, -1.0f, 0f, 1.95f, 0.95f, brick)
    shape(p, copper, -1.0f to 0.95f, 2.0f to 0.95f, 1.85f to 1.15f, -0.9f to 1.15f)
    for (k in 0..10) arch(p, p.window, -0.55f + k * 0.235f, 0.5f, 0.05f, 0.3f)
    for (k in 0..7) arch(p, dark, -0.5f + k * 0.32f, 0f, 0.11f, 0.36f)
    listOf(0.6f, 1.75f).forEach { x -> box(p, x - 0.14f, 0.95f, x + 0.14f, 1.35f, brick); onion(p, copper, x, 1.35f, 0.14f) }
    // The tower, slightly narrowing.
    shape(p, brick, -1.3f to 0f, -0.55f to 0f, -0.62f to 2.5f, -1.23f to 2.5f)
    shape(p, dark, -0.78f to 0f, -0.55f to 0f, -0.62f to 2.5f, -0.8f to 2.5f)
    listOf(0.7f, 1.3f, 1.9f).forEach { y -> box(p, -1.0f, y, -0.92f, y + 0.2f, p.window) }
    box(p, -1.3f, 2.48f, -0.55f, 2.56f, copper)
    posts(p, brick, -1.13f, -0.72f, 4, 2.56f, 2.9f, 0.06f)
    shape(p, copper, -1.22f to 2.9f, -0.63f to 2.9f, -0.82f to 3.1f, -1.03f to 3.1f)
    posts(p, copper, -1.0f, -0.85f, 3, 3.1f, 3.3f, 0.03f)
    dome(p, copper, -0.925f, 3.3f, 0.13f, 0.14f)
    line(p, gold, -0.925f, 3.42f, -0.925f, 3.75f, 0.03f)
    listOf(-1.03f to 3.66f, -0.82f to 3.66f, -0.925f to 3.82f).forEach { (x, y) -> shape(p, gold, x - 0.07f to y, x + 0.07f to y, x + 0.09f to y + 0.11f, x + 0.035f to y + 0.05f, x to y + 0.12f, x - 0.035f to y + 0.05f, x - 0.09f to y + 0.11f) }
    water(p, 0xFF44708C, lights = listOf(-0.9f, 0.4f, 1.5f))
}

// Helsinki: the white cathedral above Senate Square.
internal fun DrawScope.helsinkiCathedral(p: Pen) {
    val white = p.lit(0xFFF6F5F1, 0xFFEDE6D4)
    val shade = p.lit(0xFFD0CFCA, 0xFFB8AE98)
    val green = p.lit(0xFF4E8C78, 0xFF5A9C86)
    for (k in 0..6) box(p, -2.0f + k * 0.05f, k * 0.09f, 2.0f - k * 0.05f, (k + 1) * 0.09f, if (k % 2 == 0) shade else lerp(white, shade, 0.4f))
    fun small(x: Float) {
        box(p, x - 0.21f, 1.55f, x + 0.21f, 1.9f, white)
        arch(p, p.window, x, 1.62f, 0.06f, 0.22f)
        dome(p, green, x, 1.9f, 0.23f, 0.3f)
        circle(p, p.gold(), x, 2.24f, 0.045f)
    }
    box(p, -1.35f, 0.63f, 1.35f, 1.55f, white)
    small(-1.05f); small(1.05f)
    box(p, -0.52f, 1.55f, 0.52f, 2.25f, white)
    posts(p, shade, -0.46f, 0.46f, 8, 1.6f, 2.15f, 0.05f)
    for (k in 0..3) arch(p, p.window, -0.3f + k * 0.2f, 1.72f, 0.045f, 0.34f)
    box(p, -0.57f, 2.17f, 0.57f, 2.27f, white)
    dome(p, green, 0f, 2.27f, 0.54f, 0.66f)
    for (k in -2..2) curve(p, lerp(green, Color.Black, 0.2f), 0.022f, k * 0.2f to 2.28f, k * 0.19f to 2.7f, 0f to 2.92f)
    box(p, -0.09f, 2.88f, 0.09f, 3.1f, white)
    dome(p, green, 0f, 3.1f, 0.11f, 0.12f)
    cross(p, p.gold(), 0f, 3.2f, 0.28f)
    box(p, -0.75f, 0.63f, 0.75f, 1.42f, shade)
    posts(p, white, -0.68f, 0.68f, 6, 0.63f, 1.4f, 0.12f)
    box(p, -0.85f, 1.38f, 0.85f, 1.52f, white)
    shape(p, white, -0.88f to 1.52f, 0.88f to 1.52f, 0f to 1.88f)
    shape(p, shade, -0.6f to 1.56f, 0.6f to 1.56f, 0f to 1.78f)
    listOf(-1.08f, 1.08f).forEach { x -> box(p, x - 0.08f, 0.85f, x + 0.08f, 1.2f, p.window) }
}

// Norway: a fjord between steep walls, with red boathouses.
internal fun DrawScope.fjord(p: Pen) {
    summit(p, -0.1f, 1.3f, 1.3f, 1.4f, 0.55f, rock = 0xFF8FA0B0)
    val rock = p.color(0xFF65707A)
    val green = lerp(landColors(p.spec).second, p.color(0xFF4E7A4E), 0.5f)
    listOf(-1f, 1f).forEach { d ->
        shape(p, rock, d * 7.0f to -0.05f, d * 5.2f to 1.2f, d * 4.2f to 1.9f, d * 3.6f to 2.3f, d * 2.4f to 2.5f, d * 1.7f to 2.2f, d * 1.35f to 1.4f, d * 1.0f to 0.7f, d * 0.5f to -0.05f)
        shape(p, lerp(rock, Color.Black, 0.2f), d * 1.7f to 2.2f, d * 1.35f to 1.4f, d * 1.0f to 0.7f, d * 0.5f to -0.05f, d * 1.4f to -0.05f, d * 1.55f to 1.0f)
        shape(p, green, d * 7.6f to -0.05f, d * 5.4f to 0.7f, d * 3.6f to 0.9f, d * 2.3f to 0.75f, d * 1.3f to 0.4f, d * 0.6f to -0.05f)
        shape(p, p.lit(0xFFF4F7FA, 0xFF94A4BC), d * 4.2f to 1.9f, d * 3.6f to 2.3f, d * 2.4f to 2.5f, d * 1.7f to 2.2f, d * 2.0f to 2.05f, d * 2.3f to 2.2f, d * 2.7f to 2.0f, d * 3.1f to 2.15f, d * 3.6f to 1.9f, d * 3.9f to 1.95f)
    }
    line(p, p.mist(0.85f), -1.85f, 1.9f, -1.75f, 0.45f, 0.06f)
    line(p, p.mist(0.7f), 2.3f, 2.0f, 2.25f, 0.6f, 0.045f)
    water(p, 0xFF2F6478)
    listOf(-1.9f to 0xFFB03A2C, -1.4f to 0xFFD8A23C, -0.95f to 0xFFB03A2C, 1.25f to 0xFFF0EBDD, 1.7f to 0xFFB03A2C).forEach { (x, c) ->
        posts(p, p.color(0xFF4E3A2C), x - 0.14f, x + 0.14f, 3, -0.16f, 0.05f, 0.035f)
        house(p, x - 0.19f, x + 0.19f, 0.03f, 0.3f, p.color(c), p.color(0xFF454B52), rows = 1, peak = 0.22f)
    }
    boat(p, 0.35f, -0.3f, 0.5f, p.color(0xFFF0EBDD), p.color(0xFFF0EBDD))
}

// Reykjavík: Hallgrímskirkja, like columns of basalt, under the northern lights.
internal fun DrawScope.hallgrimskirkja(p: Pen, t: Float) {
    if (p.night && !p.spec.condition.isOvercast) {
        for (b in 0..2) {
            val path = smooth(p, (-20..24).map { k -> -3.5f + k * 1.3f to 4.4f + b * 0.7f + 0.3f * sin(k * 1.3f + b + 2 * PI.toFloat() * t) })
            drawPath(path, Color(if (b == 2) 0x50A070E0 else 0x6050E8A0), style = Stroke((0.7f - b * 0.12f) * p.s))
        }
    }
    val pale = p.lit(0xFFDAD6CC, 0xFFEADFC2)
    val shade = p.lit(0xFFAAA69C, 0xFFAE9E78)
    listOf(-2.3f, -1.95f, 1.75f, 2.1f).forEachIndexed { i, x -> house(p, x - 0.17f, x + 0.17f, 0f, 0.35f, p.color(listOf(0xFFE8E4D8, 0xFFB84A3C, 0xFF4F86B0, 0xFFE2B84A)[i]), p.color(listOf(0xFFB84A3C, 0xFF50565E, 0xFF7A3A2C, 0xFF3F7A66)[i]), rows = 1) }
    // Columns stepping up to the tower on both sides.
    for (k in 9 downTo 0) {
        val x = 0.28f + k * 0.125f
        val h = 2.35f * (1 - k / 10.5f) * (1 - k / 22f) + 0.3f
        listOf(-1f, 1f).forEach { d ->
            box(p, d * x - 0.0625f, 0f, d * x + 0.0625f, h, if (k % 2 == 0) pale else shade)
            shape(p, if (k % 2 == 0) pale else shade, d * x - 0.0625f to h, d * x + 0.0625f to h, d * x to h + 0.1f)
        }
    }
    box(p, -0.25f, 0f, 0.25f, 3.0f, pale)
    listOf(-0.2f, 0.2f).forEach { x -> box(p, x - 0.045f, 0f, x + 0.045f, 3.0f, shade) }
    shape(p, pale, -0.25f to 3.0f, 0.25f to 3.0f, 0.1f to 3.4f, 0f to 3.65f, -0.1f to 3.4f)
    for (k in 0..3) box(p, -0.05f, 0.95f + k * 0.5f, 0.05f, 1.28f + k * 0.5f, p.window)
    circle(p, p.lit(0xFF3C4248, 0xFFFFE8A8), 0f, 2.98f, 0.11f)
    pointedArch(p, p.color(0xFF5A4A3C), 0f, 0f, 0.13f, 0.62f)
    cross(p, shade, 0f, 3.62f, 0.25f)
}

// ---- Africa ----

// Cairo: the pyramids of Giza and the Sphinx.
internal fun DrawScope.pyramids(p: Pen) {
    val sand = p.lit(0xFFE2BE82, 0xFFE8B868)
    val dark = p.lit(0xFFB48E58, 0xFF9C7238)
    fun pyramid(x: Float, half: Float, h: Float, cap: Boolean = false) {
        shape(p, sand, x - half to -0.03f, x + half to -0.03f, x to h)
        shape(p, dark, x + half * 0.28f to -0.03f, x + half to -0.03f, x to h)
        for (k in 1..11) { val y = h * k / 12; val w = half * (1 - k / 12f); line(p, lerp(sand, dark, 0.45f), x - w, y, x + w * 0.28f, y, 0.014f) }
        if (cap) shape(p, p.lit(0xFFF4E6C6, 0xFFFFE4A8), x - half * 0.24f to h * 0.76f, x - half * 0.1f to h * 0.72f, x + half * 0.03f to h * 0.78f, x + half * 0.16f to h * 0.73f, x + half * 0.24f to h * 0.76f, x to h)
    }
    pyramid(1.9f, 0.85f, 1.1f)
    pyramid(-1.55f, 1.55f, 2.0f)
    pyramid(0.5f, 1.6f, 2.2f, cap = true)
    // The Sphinx, lying in front.
    val stone = p.lit(0xFFBE8C50, 0xFFC08A40)
    val shade = p.lit(0xFF80582C, 0xFF704A20)
    hump(p, stone, -0.75f to -0.16f, -0.8f to 0.3f, -0.4f to 0.48f, 0.5f to 0.42f, 0.95f to 0.4f, 1.05f to -0.16f)
    box(p, 0.6f, -0.16f, 1.75f, 0.02f, stone)
    line(p, shade, 0.9f, -0.04f, 1.72f, -0.04f, 0.02f)
    shape(p, shade, 0.5f to 0.35f, 0.66f to 0.95f, 1.0f to 0.98f, 1.15f to 0.35f)
    oval(p, stone, 0.87f, 0.72f, 0.19f, 0.25f)
    listOf(0.79f, 0.95f).forEach { x -> oval(p, shade, x, 0.78f, 0.035f, 0.022f) }
    line(p, shade, 0.81f, 0.6f, 0.93f, 0.6f, 0.02f)
    for (k in 0..3) line(p, stone, 0.58f + k * 0.01f, 0.45f + k * 0.12f, 0.68f, 0.45f + k * 0.12f, 0.025f)
}

// Marrakesh: the Koutoubia minaret, palms and the Atlas.
internal fun DrawScope.koutoubia(p: Pen) {
    val stone = p.lit(0xFFD09468, 0xFFE8A668)
    val dark = p.lit(0xFF9E6A48, 0xFF9C683C)
    box(p, -2.2f, 0f, 2.2f, 0.55f, stone)
    for (k in 0..14) box(p, -2.2f + k * 0.3f, 0.55f, -2.04f + k * 0.3f, 0.66f, stone)
    for (k in 0..8) pointedArch(p, dark, -1.9f + k * 0.47f, 0f, 0.12f, 0.38f)
    box(p, -0.42f, 0f, 0.42f, 2.6f, stone)
    box(p, 0.16f, 0f, 0.42f, 2.6f, dark)
    for (r in 0..2) listOf(-0.16f, 0.16f).forEach { x -> pointedArch(p, if (r == 1) p.window else lerp(stone, dark, 0.7f), x, 0.75f + r * 0.55f, 0.09f, 0.38f) }
    box(p, -0.42f, 2.34f, 0.42f, 2.48f, p.color(0xFF3F9A9A))
    for (k in 0..4) box(p, -0.42f + k * 0.18f, 2.6f, -0.31f + k * 0.18f, 2.74f, stone)
    box(p, -0.21f, 2.6f, 0.21f, 3.1f, stone)
    pointedArch(p, p.window, 0f, 2.7f, 0.07f, 0.28f)
    dome(p, stone, 0f, 3.1f, 0.19f, 0.22f)
    line(p, p.gold(), 0f, 3.3f, 0f, 3.75f, 0.025f)
    listOf(3.4f to 0.065f, 3.53f to 0.05f, 3.64f to 0.035f).forEach { (y, r) -> circle(p, p.gold(), 0f, y, r) }
    palm(p, -1.3f, 1.5f, -0.15f)
    palm(p, 1.2f, 1.75f, 0.15f)
    palm(p, 1.75f, 1.25f, 0.2f)
}

// Kenya and Tanzania: Kilimanjaro over the savanna, with an elephant and giraffes.
internal fun DrawScope.kilimanjaro(p: Pen) {
    val blue = p.color(0xFF74879C)
    hump(p, blue, -3.6f to 0f, -2.0f to 0.9f, -1.0f to 1.85f, -0.45f to 2.15f, 0.6f to 2.12f, 1.2f to 1.75f, 2.2f to 0.8f, 3.8f to 0f)
    hump(p, p.lit(0xFFF4F7FA, 0xFF9AAAC2), -1.0f to 1.72f, -0.5f to 2.12f, 0.05f to 2.18f, 0.6f to 2.12f, 1.1f to 1.7f, 0.75f to 1.85f, 0.45f to 1.65f, 0.15f to 1.9f, -0.15f to 1.68f, -0.45f to 1.9f, -0.7f to 1.68f)
    hump(p, p.mist(0.55f), -2.4f to 0.75f, -1.2f to 1.0f, 0.3f to 0.95f, 1.8f to 0.98f, 2.6f to 0.75f, 0.2f to 0.68f)
    fun acacia(x: Float, y: Float, k: Float) {
        line(p, p.color(0xFF5A4432), x, y, x - 0.03f * k, y + 0.6f * k, 0.07f * k)
        listOf(-0.35f, 0f, 0.38f).forEach { d -> line(p, p.color(0xFF5A4432), x - 0.02f * k, y + 0.5f * k, x + d * k, y + 0.95f * k, 0.045f * k) }
        listOf(-0.35f to 0.95f, 0.1f to 1.06f, 0.42f to 0.94f).forEach { (d, h) -> oval(p, p.color(0xFF5F7A3C), x + d * k, y + h * k, 0.45f * k, 0.12f * k) }
    }
    acacia(-2.0f, 0.02f, 1.3f)
    acacia(2.2f, 0.05f, 1.0f)
    giraffe(p, 1.1f, 0f, 1.0f, -1f)
    giraffe(p, 1.75f, 0.06f, 0.75f, 1f)
    elephant(p, -0.55f, -0.12f, 1.25f, 1f)
    elephant(p, -1.5f, -0.1f, 0.6f, 1f)
}

private fun DrawScope.giraffe(p: Pen, x: Float, y: Float, k: Float, dir: Float) {
    val coat = p.color(0xFFE0B066)
    val spot = p.color(0xFF96602C)
    beast(p, x, y, k * 0.85f, dir, coat, lerp(coat, spot, 0.4f), leg = 0.85f, girth = 0.18f, neckX = 0.72f, neckY = 2.0f, neckW = 0.13f, head = 0.2f, headDrop = 0.08f)
    fun q(v: Float) = v * k * 0.85f
    listOf(-0.3f to 1.0f, -0.12f to 1.06f, 0.06f to 0.98f, 0.24f to 1.05f, -0.2f to 0.9f, 0.15f to 0.9f, 0.42f to 1.2f, 0.5f to 1.38f, 0.57f to 1.56f, 0.63f to 1.74f, 0.69f to 1.9f)
        .forEach { (dx, dy) -> oval(p, spot, x + dir * q(dx), y + q(dy), q(0.06f), q(0.055f)) }
}

private fun DrawScope.elephant(p: Pen, x: Float, y: Float, k: Float, dir: Float) {
    val grey = p.color(0xFF8C8782)
    val dark = p.color(0xFF6B6662)
    fun pt(dx: Float, dy: Float) = x + dir * dx * k to y + dy * k
    fun leg(dx: Float, c: Color) = line(p, c, pt(dx, 0f).first, y + 0.5f * k, pt(dx, 0f).first, y + 0.08f * k, 0.19f * k)
    leg(-0.2f, dark); leg(0.36f, dark)
    hump(p, grey, pt(-0.6f, 0.3f), pt(-0.68f, 0.85f), pt(-0.2f, 1.12f), pt(0.3f, 1.05f), pt(0.62f, 0.85f), pt(0.5f, 0.35f))
    leg(-0.42f, grey); leg(0.2f, grey)
    oval(p, grey, pt(0.68f, 0f).first, y + 0.88f * k, 0.25f * k, 0.28f * k)
    curve(p, grey, 0.13f * k, pt(0.85f, 0.85f), pt(1.02f, 0.5f), pt(0.92f, 0.2f), pt(1.08f, 0.14f))
    oval(p, dark, pt(0.5f, 0f).first, y + 0.86f * k, 0.18f * k, 0.28f * k)
    curve(p, p.color(0xFFF2EBD8), 0.055f * k, pt(0.82f, 0.68f), pt(0.95f, 0.5f), pt(1.12f, 0.6f))
    circle(p, p.color(0xFF1E1C1A), pt(0.78f, 0f).first, y + 0.95f * k, 0.025f * k)
    line(p, dark, pt(-0.64f, 0f).first, y + 0.75f * k, pt(-0.74f, 0f).first, y + 0.4f * k, 0.035f * k)
}

// Cape Town: Table Mountain with its tablecloth of cloud.
internal fun DrawScope.tableMountain(p: Pen) {
    val rock = p.color(0xFF7C7A78)
    val green = lerp(landColors(p.spec).second, p.color(0xFF5A7A4A), 0.5f)
    shape(p, rock, 2.0f to 0f, 2.3f to 0.9f, 2.6f to 1.45f, 2.85f to 1.2f, 3.3f to 0.5f, 3.8f to 0f)
    shape(p, rock, -3.4f to 0f, -3.0f to 0.7f, -2.65f to 1.35f, -2.4f to 1.15f, -2.1f to 0.9f, -1.9f to 1.85f, 1.75f to 1.9f, 1.95f to 1.1f, 2.5f to 0f)
    for (k in 0..11) { val x = -1.75f + k * 0.3f; shape(p, lerp(rock, Color.Black, 0.2f), x to 1.84f, x + 0.12f to 1.3f, x + 0.16f to 0.75f, x + 0.02f to 1.0f) }
    line(p, lerp(rock, Color.White, 0.2f), -1.85f, 1.45f, 1.8f, 1.48f, 0.035f)
    hump(p, green, -3.4f to -0.02f, -2.4f to 0.75f, -1.0f to 0.9f, 0.5f to 0.8f, 1.8f to 0.85f, 3.0f to 0.3f, 3.6f to -0.02f)
    // The cloud pouring over its edge.
    for (k in 0..11) oval(p, p.mist(0.85f), -1.75f + k * 0.31f, 1.92f + (k % 3) * 0.05f, 0.33f, 0.13f)
    for (k in 0..11) { val x = -2.3f + k * 0.38f; val h = 0.25f + (k * 7 % 5) * 0.11f; block(p, x, x + 0.3f, h, p.color(listOf(0xFFE4DCCC, 0xFFC4CCD2, 0xFFD8B49A)[k % 3]), 40 + k) }
    water(p, 0xFF3F80A4, lights = listOf(-1.5f, -0.3f, 1.0f))
    boat(p, 0.9f, -0.4f, 0.65f, p.white(), p.white())
}

// Madagascar: the avenue of baobabs.
internal fun DrawScope.baobabs(p: Pen) {
    hump(p, lerp(landColors(p.spec).third, p.color(0xFFB87A4C), 0.5f), -1.6f to -1.6f, -0.2f to -0.9f, -0.35f to -0.35f, 0.16f to 0.02f, 0.5f to 0.02f, 0.2f to -0.35f, 1.0f to -0.9f, 1.4f to -1.6f)
    fun baobab(x: Float, y: Float, k: Float) {
        val bark = p.color(0xFFAE8468)
        val dark = p.color(0xFF84604A)
        shape(p, bark, x - 0.27f * k to y, x + 0.27f * k to y, x + 0.22f * k to y + 0.6f * k, x + 0.2f * k to y + 2.1f * k, x - 0.2f * k to y + 2.1f * k, x - 0.23f * k to y + 0.6f * k)
        shape(p, dark, x + 0.08f * k to y, x + 0.27f * k to y, x + 0.22f * k to y + 0.6f * k, x + 0.2f * k to y + 2.1f * k, x + 0.08f * k to y + 2.1f * k)
        listOf(-0.75f to 2.5f, -0.45f to 2.72f, -0.1f to 2.8f, 0.3f to 2.78f, 0.7f to 2.52f).forEach { (dx, h) ->
            curve(p, bark, 0.08f * k, x + dx * 0.15f * k to y + 2.05f * k, x + dx * 0.5f * k to y + 2.3f * k, x + dx * k to y + h * k)
            oval(p, p.color(0xFF5E8A48), x + dx * k, y + h * k, 0.24f * k, 0.1f * k)
            oval(p, p.color(0xFF74A058), x + dx * 0.9f * k, y + (h + 0.05f) * k, 0.14f * k, 0.06f * k)
        }
    }
    baobab(0.6f, 0.06f, 0.62f)
    baobab(-0.45f, 0.04f, 0.72f)
    baobab(1.35f, 0.02f, 0.9f)
    baobab(-1.35f, -0.05f, 1.15f)
    baobab(2.5f, -0.08f, 1.2f)
}

// ---- North America ----

// New York: Brooklyn Bridge and Lower Manhattan.
internal fun DrawScope.brooklynBridge(p: Pen) {
    val glass = listOf(0xFF8094A8, 0xFFA4ACB4, 0xFF6E849C, 0xFFB8AC9C)
    for (k in 0..9) { val x = -2.4f + k * 0.62f; block(p, x, x + 0.42f, 1.0f + (k * 7 % 5) * 0.28f, p.color(glass[k % 4]), 100 + k) }
    shape(p, p.color(0xFF86A4C0), 1.0f to 0f, 1.5f to 0f, 1.38f to 3.1f, 1.12f to 3.1f)
    windowGrid(p, 1.1f, 1.4f, 0.1f, 3.0f, 3, 16, 6)
    line(p, p.color(0xFFC0CCD6), 1.25f, 3.1f, 1.25f, 3.75f, 0.035f)
    water(p, 0xFF4A6E88, lights = listOf(-1.5f, 0f, 1.25f, 2.3f))
    val stone = p.lit(0xFFB59A78, 0xFFD4AC74)
    val dark = p.lit(0xFF86705A, 0xFF8C6E48)
    val cable = p.lit(0xFF6B6B6B, 0xFFD8C8A0)
    val deck = 0.5f
    val towers = listOf(-1.3f, 2.9f)
    fun cableY(x: Float) = deck + 0.12f + ((x - 0.8f) / 2.1f).let { it * it } * 1.5f
    var x = -1.3f
    while (x < 2.9f) { line(p, cable, x, cableY(x), x + 0.15f, cableY(x + 0.15f), 0.04f); line(p, cable, x, deck, x, cableY(x), 0.014f); x += 0.15f }
    listOf(-1f, 1f).forEach { d ->
        val t0 = if (d < 0) -1.3f else 2.9f
        for (k in 0..14) { val a = t0 + d * k * 0.18f; val y = (2.12f - k * 0.115f); line(p, cable, a, deck, a, y, 0.014f) }
        line(p, cable, t0, 2.12f, t0 + d * 2.6f, deck, 0.04f)
    }
    for (k in 1..7) towers.forEach { tx -> listOf(-1f, 1f).forEach { d -> line(p, cable.copy(alpha = 0.6f), tx, 2.05f, tx + d * k * 0.17f, deck, 0.012f) } }
    box(p, -30f, deck - 0.08f, 30f, deck + 0.05f, dark)
    towers.forEach { tx ->
        box(p, tx - 0.42f, -0.18f, tx + 0.42f, 2.15f, stone)
        box(p, tx + 0.28f, -0.18f, tx + 0.42f, 2.15f, dark)
        listOf(-0.18f, 0.18f).forEach { d -> pointedArch(p, if (p.night) Color(0xFF26304E) else p.color(0xFFAFC4D6), tx + d, deck + 0.05f, 0.11f, 1.15f) }
        box(p, tx - 0.48f, 2.08f, tx + 0.48f, 2.25f, stone)
    }
}

// Los Angeles: the Hollywood sign in its hills.
internal fun DrawScope.hollywood(p: Pen) {
    val hill = lerp(landColors(p.spec).second, p.color(0xFF9A8A5A), 0.55f)
    hump(p, lerp(hill, Color.White, 0.12f), -3.8f to -0.04f, -2.6f to 1.5f, -1.3f to 1.9f, 0.4f to 2.5f, 1.9f to 2.1f, 3.2f to 1.2f, 4.4f to -0.04f)
    hump(p, hill, -3.0f to -0.04f, -1.9f to 1.1f, -0.3f to 1.75f, 1.4f to 1.7f, 2.6f to 0.9f, 3.6f to -0.04f)
    for (k in 0..15) oval(p, p.color(0xFF5F6E3E), -2.3f + k * 0.33f, 0.3f + (k * 5 % 4) * 0.2f, 0.16f, 0.07f)
    // H O L L Y W O O D, in strokes on a grid 0.2 wide and 0.34 tall.
    val white = p.lit(0xFFFAF9F5, 0xFFEFE9DA)
    val letters = "HOLLYWOOD"
    letters.forEachIndexed { i, ch ->
        val x0 = -1.35f + i * 0.31f
        val y0 = 1.08f + 0.16f * sin(i * 0.42f)
        fun s(a: Float, b: Float, c: Float, d: Float) = line(p, white, x0 + a * 0.2f, y0 + b * 0.34f, x0 + c * 0.2f, y0 + d * 0.34f, 0.055f)
        when (ch) {
            'H' -> { s(0f, 0f, 0f, 1f); s(1f, 0f, 1f, 1f); s(0f, 0.5f, 1f, 0.5f) }
            'O' -> { s(0f, 0f, 0f, 1f); s(1f, 0f, 1f, 1f); s(0f, 0f, 1f, 0f); s(0f, 1f, 1f, 1f) }
            'L' -> { s(0f, 0f, 0f, 1f); s(0f, 0f, 1f, 0f) }
            'Y' -> { s(0f, 1f, 0.5f, 0.5f); s(1f, 1f, 0.5f, 0.5f); s(0.5f, 0.5f, 0.5f, 0f) }
            'W' -> { s(0f, 1f, 0.25f, 0f); s(0.25f, 0f, 0.5f, 0.7f); s(0.5f, 0.7f, 0.75f, 0f); s(0.75f, 0f, 1f, 1f) }
            'D' -> { s(0f, 0f, 0f, 1f); s(0f, 1f, 0.7f, 0.9f); s(0.7f, 0.9f, 1f, 0.5f); s(1f, 0.5f, 0.7f, 0.1f); s(0.7f, 0.1f, 0f, 0f) }
        }
    }
    palm(p, -2.35f, 1.5f, -0.15f)
    palm(p, 2.3f, 1.35f, 0.2f)
    palm(p, 2.8f, 1.7f, 0.15f)
}

// Las Vegas: the hotels of the Strip, all lights after dark.
internal fun DrawScope.lasVegas(p: Pen) {
    fun neon(day: Long, night: Long) = if (p.night) Color(night) else p.color(day)
    // A black glass pyramid with its beam, a half-size Eiffel Tower, and a great wheel.
    if (p.night) shape(p, Color(0x38DCE8FF), -1.72f to 1.4f, -1.68f to 1.4f, -1.45f to 8f, -1.95f to 8f)
    shape(p, neon(0xFF3A4450, 0xFF232A3C), -2.6f to 0f, -0.8f to 0f, -1.7f to 1.45f)
    shape(p, neon(0xFF55626F, 0xFF343E58), -2.6f to 0f, -1.9f to 0f, -1.7f to 1.45f)
    listOf(-2.6f, -0.8f).forEach { x -> line(p, neon(0xFF6E7C8A, 0xFFBCD4FF), x, 0f, -1.7f, 1.45f, 0.025f) }
    block(p, 0.35f, 0.95f, 1.85f, neon(0xFFC8A25A, 0xFFB08A3A), 120)
    block(p, 1.0f, 1.5f, 1.5f, neon(0xFFB8C4CE, 0xFF4A5A80), 124)
    val iron = neon(0xFF7A6A5A, 0xFFFFC85A)
    listOf(-1f, 1f).forEach { d -> curve(p, iron, 0.06f, -0.15f + d * 0.42f to 0f, -0.15f + d * 0.16f to 0.7f, -0.15f to 2.5f) }
    listOf(0.45f to 0.24f, 0.95f to 0.14f, 1.5f to 0.08f).forEach { (y, w) -> box(p, -0.15f - w, y, -0.15f + w, y + 0.06f, iron) }
    for (k in 0..7) line(p, iron, -0.15f - 0.3f * (1 - k / 8f) * (1 - k / 8f), k * 0.28f, -0.15f + 0.24f * (1 - k / 8f) * (1 - k / 8f), (k + 1) * 0.28f, 0.018f)
    listOf(-1f, 1f).forEach { d -> line(p, neon(0xFFE0E4E8, 0xFFE8A0FF), 2.05f + d * 0.45f, 0f, 2.05f, 1.15f, 0.06f) }
    wheel(p, 2.05f, 1.15f, 0.85f, 14, neon(0xFFE0E4E8, 0xFFE070FF), neon(0xFF8CA8C0, 0xFF70D0FF))
    if (p.night) { glow(p, Color(0xFFE070FF), 2.05f, 1.15f, 1.2f); glow(p, Color(0xFFFF9A4A), 0f, 0.3f, 2.4f) }
    // The Welcome sign, without trying to be legible at this size.
    val post = neon(0xFF8A8F96, 0xFF9AA0B0)
    listOf(-0.95f, -0.45f).forEach { x -> line(p, post, x, -0.3f, x, 0.75f, 0.045f) }
    shape(p, neon(0xFFF4F0E4, 0xFFFFF6D8), -1.25f to 0.62f, -0.7f to 0.2f, -0.15f to 0.62f, -0.7f to 0.95f)
    listOf(0.7f, 0.58f, 0.46f).forEachIndexed { i, y -> line(p, neon(0xFFC43A30, listOf(0xFFFF4A40, 0xFF4A80FF, 0xFFFF4A40)[i]), -0.7f - 0.28f + i * 0.05f, y, -0.7f + 0.28f - i * 0.05f, y, 0.05f) }
    starAt(p, neon(0xFFE0A030, 0xFFFFC040), -0.7f, 1.1f, 0.15f)
    palm(p, 1.35f, 1.0f, 0.1f)
}

// South Dakota: Mount Rushmore's four presidents.
internal fun DrawScope.mountRushmore(p: Pen) {
    val rock = p.lit(0xFFC2B8A8, 0xFFC8B48C)
    val light = p.lit(0xFFDED6C8, 0xFFE8D4AA)
    val dark = p.lit(0xFF8E8476, 0xFF80704E)
    shape(p, rock, -2.5f to 0f, -2.3f to 1.2f, -1.9f to 2.2f, -1.2f to 2.65f, -0.3f to 2.45f, 0.5f to 2.6f, 1.3f to 2.4f, 1.9f to 1.9f, 2.3f to 1.1f, 2.6f to 0f)
    for (k in 0..9) { val x = -2.1f + k * 0.45f; line(p, dark, x, 1.0f - (k % 3) * 0.1f, x + 0.12f, 0.2f, 0.03f) }
    data class Face(val x: Float, val y: Float, val k: Float, val beard: Boolean, val glasses: Boolean)
    listOf(Face(-1.3f, 1.75f, 1.05f, false, false), Face(-0.45f, 1.7f, 0.92f, false, false), Face(0.35f, 1.6f, 0.88f, false, true), Face(1.2f, 1.6f, 1.0f, true, false)).forEach { f ->
        fun q(v: Float) = v * f.k
        oval(p, dark, f.x + q(0.05f), f.y + q(0.08f), q(0.42f), q(0.58f))
        oval(p, rock, f.x, f.y + q(0.2f), q(0.4f), q(0.42f))
        oval(p, light, f.x - q(0.03f), f.y, q(0.33f), q(0.48f))
        listOf(-0.15f, 0.12f).forEach { d ->
            oval(p, dark, f.x + q(d), f.y + q(0.1f), q(0.085f), q(0.05f))
            line(p, rock, f.x + q(d - 0.1f), f.y + q(0.2f), f.x + q(d + 0.1f), f.y + q(0.2f), q(0.05f))
            if (f.glasses) drawCircle(dark, q(0.11f) * p.s, p.at(f.x + q(d), f.y + q(0.1f)), style = Stroke(0.02f * p.s))
        }
        shape(p, rock, f.x - q(0.05f) to f.y + q(0.14f), f.x + q(0.03f) to f.y + q(0.14f), f.x + q(0.07f) to f.y - q(0.1f), f.x - q(0.08f) to f.y - q(0.1f))
        if (f.glasses) line(p, dark, f.x - q(0.16f), f.y - q(0.17f), f.x + q(0.14f), f.y - q(0.17f), q(0.08f))
        line(p, dark, f.x - q(0.12f), f.y - q(0.24f), f.x + q(0.1f), f.y - q(0.24f), q(0.03f))
        if (f.beard) hump(p, dark, f.x - q(0.32f) to f.y - q(0.05f), f.x - q(0.25f) to f.y - q(0.5f), f.x to f.y - q(0.68f), f.x + q(0.24f) to f.y - q(0.5f), f.x + q(0.3f) to f.y - q(0.05f), f.x to f.y - q(0.3f))
    }
    shape(p, lerp(rock, dark, 0.3f), -2.2f to 0f, -1.4f to 0.75f, 0f to 0.6f, 1.2f to 0.72f, 2.2f to 0f)
    foothills(p, -3.3f, 3.3f)
    for (k in 0..13) spruce(p, -2.4f + k * 0.37f, 0.02f, 0.55f + (k * 5 % 3) * 0.12f)
}

// Arizona and Utah: the buttes of Monument Valley.
internal fun DrawScope.monumentValley(p: Pen) {
    val red = p.color(0xFFBE5A36)
    val light = p.color(0xFFD87A4C)
    val dark = p.color(0xFF8E4028)
    fun butte(x: Float, half: Float, h: Float, thumb: Float?) {
        val skirt = h * 0.42f
        shape(p, lerp(red, light, 0.4f), x - half * 2.1f to -0.03f, x - half to skirt, x + half to skirt, x + half * 2.1f to -0.03f)
        for (k in 0..4) line(p, dark.copy(alpha = 0.4f), x - half * (1.1f - k * 0.5f), skirt * 0.9f, x - half * (1.6f - k * 0.75f), 0.05f, 0.025f)
        strata(p, pathOf(p, listOf(x - half to skirt - 0.02f, x - half * 0.95f to h * 0.92f, x - half * 0.7f to h, x + half * 0.75f to h * 0.98f, x + half * 0.95f to h * 0.85f, x + half to skirt - 0.02f)), listOf(0f to red, skirt + 0.25f to light, skirt + 0.4f to red, h * 0.88f to light))
        shape(p, dark.copy(alpha = 0.5f), x + half * 0.4f to skirt, x + half to skirt, x + half * 0.95f to h * 0.85f, x + half * 0.75f to h * 0.98f, x + half * 0.5f to h)
        for (k in 0..3) line(p, dark, x - half * 0.75f + k * half * 0.45f, skirt + 0.05f, x - half * 0.72f + k * half * 0.45f, h * 0.9f, 0.022f)
        thumb?.let { tx -> shape(p, red, tx - 0.1f to skirt * 0.8f, tx - 0.09f to h * 0.82f, tx - 0.02f to h * 0.88f, tx + 0.07f to h * 0.8f, tx + 0.11f to skirt * 0.8f) }
    }
    butte(0.35f, 0.3f, 1.15f, null)
    butte(-1.45f, 0.58f, 2.05f, -0.68f)
    butte(1.75f, 0.6f, 1.95f, 0.98f)
    // The long straight road.
    shape(p, p.color(0xFF5E5A5A), -0.95f to -1.7f, 1.35f to -1.7f, 0.22f to 0.02f, 0.16f to 0.02f)
    for (k in 0..5) { val y = -0.12f - k * k * 0.055f; line(p, p.color(0xFFE8C848), 0.195f, y, 0.2f, y - 0.03f - k * 0.014f, 0.012f + k * 0.01f) }
    listOf(-1.0f, 1.3f, 2.2f, -2.1f).forEach { x -> oval(p, p.color(0xFF7E8A58), x, -0.05f, 0.15f, 0.07f) }
}

// Alaska: Denali, with a moose by the water.
internal fun DrawScope.denali(p: Pen) {
    summit(p, -1.9f, 1.5f, 1.4f, 1.5f, 0.6f)
    summit(p, 1.9f, 1.5f, 1.5f, 1.6f, 0.6f)
    summit(p, 0.7f, 1.3f, 1.4f, 2.3f, 0.75f)
    summit(p, -0.35f, 1.8f, 1.7f, 2.9f, 0.8f)
    foothills(p, -3.5f, 3.5f)
    oval(p, p.color(0xFF3F7896), 0.9f, -0.08f, 1.9f, 0.16f)
    listOf(-2.4f, -2.1f, -1.8f, -1.5f, 2.1f, 2.4f, 2.7f).forEachIndexed { i, x -> spruce(p, x, 0f, 0.8f + (i * 5 % 3) * 0.16f) }
    val coat = p.color(0xFF5A4030)
    val k = 1.05f
    beast(p, -0.5f, -0.16f, k, 1f, coat, p.color(0xFF3E2C20), leg = 0.6f, girth = 0.22f, neckX = 0.62f, neckY = 1.05f, neckW = 0.24f, head = 0.26f, headDrop = 0.14f)
    oval(p, coat, -0.28f, 0.72f, 0.24f, 0.2f)
    line(p, coat, 0.28f, 0.72f, 0.28f, 0.58f, 0.06f)
    val horn = p.color(0xFFD8BE94)
    listOf(-1f, 1f).forEach { d ->
        line(p, horn, 0.14f, 1.03f, 0.14f + d * 0.16f, 1.14f, 0.05f)
        hump(p, horn, 0.14f + d * 0.14f to 1.08f, 0.14f + d * 0.4f to 1.1f, 0.14f + d * 0.58f to 1.38f, 0.14f + d * 0.4f to 1.42f, 0.14f + d * 0.2f to 1.25f)
        for (j in 0..2) line(p, horn, 0.14f + d * (0.3f + j * 0.1f), 1.28f, 0.14f + d * (0.32f + j * 0.12f), 1.5f - j * 0.02f, 0.035f)
    }
}

// Toronto: the CN Tower by Lake Ontario.
internal fun DrawScope.cnTower(p: Pen) {
    listOf(-1.9f to 1.3f, -1.4f to 1.75f, -0.95f to 1.2f, 1.3f to 1.5f, 1.8f to 1.9f, 2.25f to 1.2f).forEachIndexed { i, (x, h) -> block(p, x - 0.21f, x + 0.21f, h, p.color(listOf(0xFF8AA0B4, 0xFF6F879E, 0xFFB4B0A4)[i % 3]), 130 + i) }
    val concrete = p.lit(0xFFC9C6BE, 0xFFB0A8C8)
    val shade = p.lit(0xFF98958E, 0xFF7C74A0)
    shape(p, concrete, -0.3f to 0f, 0.3f to 0f, 0.11f to 1.2f, 0.08f to 2.75f, -0.08f to 2.75f, -0.11f to 1.2f)
    shape(p, shade, 0.05f to 0f, 0.3f to 0f, 0.11f to 1.2f, 0.08f to 2.75f, 0.03f to 2.75f)
    shape(p, concrete, -0.14f to 2.66f, 0.14f to 2.66f, 0.36f to 2.8f, 0.38f to 2.92f, -0.38f to 2.92f, -0.36f to 2.8f)
    box(p, -0.35f, 2.84f, 0.35f, 2.9f, p.window)
    shape(p, shade, -0.3f to 2.92f, 0.3f to 2.92f, 0.22f to 3.06f, -0.22f to 3.06f)
    box(p, -0.06f, 3.06f, 0.06f, 3.5f, concrete)
    box(p, -0.11f, 3.5f, 0.11f, 3.6f, p.window)
    shape(p, concrete, -0.045f to 3.6f, 0.045f to 3.6f, 0.01f to 4.55f, -0.01f to 4.55f)
    if (p.night) { glow(p, Color(0xFFE04060), 0f, 2.87f, 0.9f); line(p, Color(0xFFE85070), 0f, 0.3f, 0f, 2.6f, 0.035f) }
    // The stadium's white roof.
    box(p, 0.35f, 0f, 1.75f, 0.35f, p.whiteShade())
    dome(p, p.white(), 1.05f, 0.35f, 0.7f, 0.5f)
    for (k in 1..3) curve(p, p.whiteShade(), 0.022f, 0.35f + k * 0.35f to 0.36f, 0.42f + k * 0.31f to 0.7f, 1.05f to 0.85f)
    water(p, 0xFF3F7290, lights = listOf(-1.4f, 0f, 1.05f, 1.8f))
    boat(p, -0.9f, -0.35f, 0.55f, p.white(), p.white())
}

// Niagara Falls.
internal fun DrawScope.niagara(p: Pen, t: Float) {
    val rock = p.color(0xFF6E665C)
    val fall = p.lit(0xFFDCEEF4, 0xFF8FB4D8)
    val green = p.color(0xFF6FB4B4)
    listOf(-2.9f, -2.5f, 2.6f, 3.0f, 3.4f).forEach { x -> block(p, x - 0.15f, x + 0.15f, 1.75f + abs(x * 7 % 0.5f), p.color(0xFF9AA8B4), (x * 10).toInt()) }
    box(p, -30f, 0f, 30f, 1.5f, rock)
    box(p, -30f, 1.42f, 30f, 1.62f, lerp(landColors(p.spec).second, p.color(0xFF5E8A4A), 0.5f))
    for (k in 0..8) spruce(p, -3.4f + k * 0.22f, 1.55f, 0.35f)
    for (k in 0..30) line(p, lerp(rock, Color.Black, 0.2f), 2.95f + k * 0.45f, 1.35f - (k * 3 % 4) * 0.12f, 2.9f + k * 0.45f, 0.1f + (k * 5 % 3) * 0.15f, 0.03f)
    for (k in 0..11) spruce(p, 4.0f + k * 0.5f + (k % 3) * 0.14f, 1.55f, 0.36f + (k % 2) * 0.1f)
    // The horseshoe, curving away in the middle.
    val lip = listOf(-1.6f to 1.5f, -1.1f to 1.62f, -0.3f to 1.72f, 0.5f to 1.72f, 1.2f to 1.62f, 1.7f to 1.5f)
    shape(p, green, *lip.toTypedArray(), 1.5f to 1.8f, -1.4f to 1.8f)
    shape(p, fall, *lip.toTypedArray(), 1.85f to -0.05f, -1.75f to -0.05f)
    for (k in 0..18) {
        val x = -1.5f + k * 0.17f
        val f = ((t * 20 + k * 0.37f) % 1f)
        line(p, p.color(0xFFA0CAD8), x, 1.5f, x * 1.08f, 0.1f, 0.02f)
        line(p, p.mist(0.9f), x + 0.05f, 1.45f - f * 1.1f, x + 0.05f, 1.2f - f * 1.1f, 0.03f)
    }
    shape(p, fall, 2.15f to 1.5f, 2.65f to 1.5f, 2.75f to 0.05f, 2.1f to 0.05f)
    water(p, 0xFF4E9298)
    for (k in 0..9) {
        val d = 0.08f * sin(2 * PI.toFloat() * (t * 4 + k * 0.3f))
        circle(p, p.mist(0.32f), -1.6f + k * 0.37f + d, 0.12f + (k * 3 % 4) * 0.12f, 0.36f)
    }
    if (!p.night && p.spec.condition == org.mnweather.data.Condition.CLEAR) listOf(0xFFE05A4A, 0xFFF0C040, 0xFF58B868, 0xFF4A88D8).forEachIndexed { i, c ->
        drawArc(Color(c).copy(alpha = 0.3f), 190f, 120f, false, p.at(-1.1f + i * 0.06f, 1.7f - i * 0.06f), Size((3.2f - i * 0.12f) * p.s, (2.9f - i * 0.12f) * p.s), style = Stroke(0.06f * p.s))
    }
    // The tour boat.
    val y = -0.42f
    shape(p, p.white(), -0.4f to y + 0.22f, 0.75f to y + 0.24f, 0.55f to y - 0.02f, -0.3f to y - 0.02f)
    box(p, -0.2f, y + 0.22f, 0.45f, y + 0.4f, p.white())
    for (k in 0..6) circle(p, p.color(0xFF3F78C8), -0.15f + k * 0.09f, y + 0.45f, 0.045f)
}

// The Canadian Rockies: a turquoise lake under ten peaks.
internal fun DrawScope.moraineLake(p: Pen) {
    listOf(Triple(-2.3f, 1.2f, 1.9f), Triple(2.2f, 1.3f, 1.8f), Triple(-1.3f, 1.1f, 2.4f), Triple(1.2f, 1.1f, 2.5f), Triple(-0.1f, 1.2f, 2.2f)).forEach { (x, w, h) -> summit(p, x, w, w, h, 0.4f, rock = 0xFF7E8690) }
    hump(p, p.color(0xFF35543F), -3.4f to -0.02f, -2.2f to 0.7f, -1.0f to 0.3f, 0f to 0.15f, 1.0f to 0.3f, 2.3f to 0.75f, 3.5f to -0.02f)
    for (k in 0..17) { val x = -2.7f + k * 0.32f; spruce(p, x, abs(x) * 0.13f - 0.04f, 0.45f + (k * 7 % 4) * 0.07f) }
    water(p, 0xFF2FA4B8)
    // A red canoe.
    val y = -0.38f
    hump(p, p.color(0xFFC43A2C), -0.5f to y + 0.24f, -0.35f to y - 0.04f, 0.2f to y - 0.06f, 0.75f to y - 0.04f, 0.9f to y + 0.24f, 0.2f to y + 0.08f)
    listOf(0f, 0.42f).forEach { x -> box(p, x - 0.06f, y + 0.08f, x + 0.06f, y + 0.3f, p.color(0xFFE8B030)); circle(p, p.color(0xFFC89470), x, y + 0.37f, 0.06f) }
    line(p, p.color(0xFF8A6236), 0.48f, y + 0.34f, 0.7f, y - 0.06f, 0.025f)
}

// ---- Latin America ----

// Mexico City: the Angel of Independence.
internal fun DrawScope.angelOfIndependence(p: Pen) {
    listOf(-1.9f to 1.9f, -1.4f to 2.3f, 1.4f to 2.5f, 1.95f to 1.8f).forEachIndexed { i, (x, h) -> block(p, x - 0.24f, x + 0.24f, h, p.color(if (i % 2 == 0) 0xFF8CA2B6 else 0xFF728AA2), 140 + i) }
    val stone = p.sandstone()
    val shade = p.sandShade()
    val gold = p.gold()
    for (k in 0..3) box(p, -1.1f + k * 0.14f, k * 0.09f, 1.1f - k * 0.14f, (k + 1) * 0.09f, if (k % 2 == 0) shade else stone)
    box(p, -0.45f, 0.36f, 0.45f, 0.95f, stone)
    box(p, -0.5f, 0.92f, 0.5f, 1.0f, shade)
    listOf(-0.62f, 0.62f).forEach { x -> box(p, x - 0.12f, 0.36f, x + 0.12f, 0.6f, stone); hump(p, p.lit(0xFF5E6A5E, 0xFF9A9478), x - 0.1f to 0.6f, x - 0.08f to 0.85f, x to 1.0f, x + 0.08f to 0.85f, x + 0.1f to 0.6f) }
    box(p, -0.13f, 1.0f, 0.13f, 2.85f, stone)
    box(p, 0.04f, 1.0f, 0.13f, 2.85f, shade)
    listOf(1.3f, 1.8f, 2.3f).forEach { y -> box(p, -0.15f, y, 0.15f, y + 0.05f, gold) }
    box(p, -0.24f, 2.85f, 0.24f, 3.0f, stone)
    if (p.night) glow(p, gold, 0f, 3.5f, 0.9f)
    // Wings spread, a laurel crown held out.
    shape(p, gold, -0.1f to 3.0f, 0.1f to 3.0f, 0.06f to 3.55f, -0.06f to 3.55f)
    circle(p, gold, 0f, 3.63f, 0.07f)
    listOf(-1f, 1f).forEach { d -> hump(p, gold, d * 0.03f to 3.42f, d * 0.25f to 3.7f, d * 0.5f to 3.95f, d * 0.42f to 3.55f, d * 0.2f to 3.25f) }
    line(p, gold, 0.03f, 3.48f, 0.26f, 3.85f, 0.045f)
    drawCircle(gold, 0.07f * p.s, p.at(0.3f, 3.94f), style = Stroke(0.03f * p.s))
}

// Yucatán: El Castillo at Chichén Itzá.
internal fun DrawScope.chichenItza(p: Pen) {
    val jungle = p.color(0xFF4A7448)
    for (k in 0..14) oval(p, lerp(jungle, Color.Black, (k % 3) * 0.08f), -2.9f + k * 0.42f, 0.2f, 0.36f, 0.32f + (k * 5 % 3) * 0.08f)
    val stone = p.lit(0xFFC4BBA4, 0xFFE0C080)
    val shade = p.lit(0xFF948B76, 0xFF94783E)
    for (k in 0..8) {
        val half = 1.85f - k * 0.16f
        val y = k * 0.215f
        shape(p, stone, -half to y, half to y, half - 0.07f to y + 0.215f, -half + 0.07f to y + 0.215f)
        line(p, shade, -half + 0.07f, y + 0.205f, half - 0.07f, y + 0.205f, 0.03f)
        for (j in 0..3) listOf(-1f, 1f).forEach { d -> box(p, d * (0.55f + j * (half - 0.65f) / 4) - 0.05f, y + 0.05f, d * (0.55f + j * (half - 0.65f) / 4) + 0.05f, y + 0.15f, lerp(stone, shade, 0.5f)) }
    }
    shape(p, lerp(stone, Color.White, 0.25f), -0.42f to 0f, 0.42f to 0f, 0.3f to 1.94f, -0.3f to 1.94f)
    for (k in 0..18) line(p, shade, -0.33f + k * 0.005f, 0.06f + k * 0.1f, 0.33f - k * 0.005f, 0.06f + k * 0.1f, 0.018f)
    listOf(-0.44f, 0.44f).forEach { x -> line(p, stone, x, 0f, x * 0.72f, 1.94f, 0.08f); oval(p, shade, x, 0.06f, 0.1f, 0.07f) }
    box(p, -0.48f, 1.93f, 0.48f, 2.4f, stone)
    box(p, -0.52f, 2.2f, 0.52f, 2.27f, shade)
    box(p, -0.14f, 1.93f, 0.14f, 2.18f, p.window)
    box(p, -0.5f, 2.38f, 0.5f, 2.46f, shade)
}

// Havana: the Capitolio, and a 1950s convertible.
internal fun DrawScope.havana(p: Pen) {
    val stone = p.lit(0xFFEDE4D0, 0xFFF0DCAC)
    val shade = p.lit(0xFFC2B69E, 0xFFBCA06C)
    box(p, -2.3f, 0f, 2.3f, 0.95f, stone)
    posts(p, shade, -2.2f, 2.2f, 23, 0.15f, 0.8f, 0.05f)
    for (k in 0..10) if (k !in 4..6) box(p, -2.05f + k * 0.41f, 0.25f, -1.93f + k * 0.41f, 0.65f, p.window)
    box(p, -2.35f, 0.88f, 2.35f, 0.98f, stone)
    box(p, -0.75f, 0f, 0.75f, 1.2f, stone)
    posts(p, shade, -0.6f, 0.6f, 6, 0.2f, 1.0f, 0.09f)
    box(p, -0.5f, 1.2f, 0.5f, 1.4f, shade)
    box(p, -0.42f, 1.4f, 0.42f, 1.95f, stone)
    posts(p, shade, -0.38f, 0.38f, 9, 1.42f, 1.9f, 0.04f)
    box(p, -0.46f, 1.92f, 0.46f, 2.0f, stone)
    dome(p, p.gold(), 0f, 2.0f, 0.43f, 0.55f)
    for (k in -2..2) curve(p, p.sandShade(), 0.022f, k * 0.16f to 2.0f, k * 0.15f to 2.35f, 0f to 2.53f)
    box(p, -0.09f, 2.5f, 0.09f, 2.75f, stone)
    cone(p, p.gold(), 0f, 2.75f, 0.1f, 0.2f)
    palm(p, -1.75f, 1.9f, -0.1f)
    palm(p, 1.7f, 2.1f, 0.12f)
    // The car.
    val red = p.color(0xFFD8402F)
    val y = -0.34f
    hump(p, red, -1.15f to y + 0.1f, -1.15f to y + 0.38f, -0.55f to y + 0.4f, 0.3f to y + 0.38f, 1.0f to y + 0.36f, 1.15f to y + 0.1f)
    shape(p, red, -1.15f to y + 0.34f, -1.1f to y + 0.56f, -0.75f to y + 0.38f)
    shape(p, p.color(0xFFBFD8E4).copy(alpha = 0.8f), 0.25f to y + 0.38f, 0.1f to y + 0.64f, 0.16f to y + 0.64f, 0.36f to y + 0.38f)
    box(p, -0.5f, y + 0.34f, 0.15f, y + 0.46f, p.white())
    line(p, p.white(), -1.05f, y + 0.24f, 1.05f, y + 0.24f, 0.03f)
    listOf(-0.68f, 0.68f).forEach { x -> circle(p, p.color(0xFF1E1E20), x, y + 0.08f, 0.17f); circle(p, p.white(), x, y + 0.08f, 0.1f); circle(p, p.color(0xFF9AA0A6), x, y + 0.08f, 0.05f) }
    circle(p, if (p.night) Color(0xFFFFF0B8) else p.white(), 1.07f, y + 0.3f, 0.055f)
}

// Rio de Janeiro: Christ the Redeemer above Sugarloaf and the bay.
internal fun DrawScope.christRedeemer(p: Pen) {
    water(p, 0xFF3F86A8)
    val green = p.color(0xFF47704A)
    val rock = p.color(0xFF7C7A74)
    // Sugarloaf and its cable car.
    hump(p, rock, 1.35f to -0.04f, 1.4f to 0.8f, 1.75f to 1.5f, 2.15f to 1.4f, 2.4f to 0.7f, 2.6f to -0.04f)
    hump(p, lerp(rock, Color.White, 0.15f), 1.5f to 0.2f, 1.5f to 0.9f, 1.8f to 1.4f, 1.85f to 0.8f, 1.75f to 0.2f)
    hump(p, green, 2.3f to -0.04f, 2.7f to 0.55f, 3.3f to 0.5f, 3.9f to -0.04f)
    line(p, p.color(0xFF404448), 2.0f, 1.42f, 3.0f, 0.55f, 0.018f)
    box(p, 2.42f, 0.9f, 2.58f, 1.02f, p.color(0xFFE0B040))
    hump(p, green, 0.9f to -0.06f, 1.6f to 0.25f, 2.6f to 0.22f, 3.2f to -0.06f)
    // Corcovado.
    hump(p, green, -3.0f to -0.06f, -2.0f to 0.7f, -1.0f to 1.35f, -0.35f to 1.95f, 0.3f to 1.95f, 0.65f to 1.2f, 1.1f to 0.5f, 1.6f to -0.06f)
    shape(p, rock, 0.05f to 1.92f, 0.3f to 1.85f, 0.6f to 1.15f, 0.85f to 0.6f, 0.5f to 0.5f, 0.3f to 1.2f)
    for (k in 0..13) oval(p, lerp(green, Color.Black, 0.14f), -2.2f + k * 0.24f, 0.25f + (k * 5 % 4) * 0.22f, 0.17f, 0.1f)
    val stone = p.lit(0xFFE9E6DE, 0xFFF8F2DE)
    val shade = p.lit(0xFFB8B4AA, 0xFFC0B694)
    if (p.night) glow(p, Color(0xFFFFF0C8), -0.05f, 2.9f, 1.4f)
    box(p, -0.19f, 1.85f, 0.09f, 2.12f, shade)
    shape(p, stone, -0.2f to 2.1f, 0.1f to 2.1f, 0.07f to 3.0f, 0.02f to 3.12f, -0.12f to 3.12f, -0.17f to 3.0f)
    shape(p, stone, -0.95f to 2.94f, -0.95f to 3.02f, -0.1f to 3.1f, 0.0f to 3.1f, 0.85f to 3.02f, 0.85f to 2.94f, 0.45f to 2.86f, 0.06f to 2.72f, -0.16f to 2.72f, -0.55f to 2.86f)
    line(p, shade, -0.02f, 2.14f, 0f, 2.75f, 0.03f)
    line(p, shade, -0.11f, 2.14f, -0.09f, 2.7f, 0.02f)
    oval(p, stone, -0.05f, 3.24f, 0.085f, 0.12f)
}

// Cusco: Machu Picchu under Huayna Picchu.
internal fun DrawScope.machuPicchu(p: Pen) {
    val far = p.color(0xFF7A95A0)
    hump(p, far, -3.4f to 0f, -2.4f to 1.6f, -1.5f to 1.2f, 0f to 1.6f, 1.4f to 1.3f, 2.5f to 1.8f, 3.6f to 0f)
    val green = p.color(0xFF4E7A4C)
    val dark = p.color(0xFF375A3A)
    hump(p, green, -0.35f to 0.5f, -0.1f to 1.7f, 0.35f to 2.65f, 0.7f to 3.1f, 1.05f to 2.6f, 1.4f to 1.6f, 1.8f to 0.5f)
    hump(p, dark, 0.7f to 3.0f, 1.05f to 2.6f, 1.4f to 1.6f, 1.8f to 0.5f, 0.9f to 0.5f, 1.0f to 1.6f)
    hump(p, green, -1.0f to 0.5f, -0.75f to 1.3f, -0.4f to 1.75f, -0.05f to 1.3f, 0.2f to 0.5f)
    listOf(0.35f to 1.9f, 0.5f to 1.3f, 0.6f to 2.3f).forEach { (x, y) -> line(p, p.color(0xFF8A8C80), x, y + 0.25f, x + 0.05f, y, 0.06f) }
    hump(p, p.mist(0.5f), -2.6f to 0.75f, -1.7f to 1.0f, -0.9f to 0.8f, -1.6f to 0.68f)
    hump(p, p.mist(0.45f), 1.4f to 0.95f, 2.1f to 1.2f, 2.9f to 0.95f, 2.1f to 0.85f)
    // Terraces and roofless stone houses.
    hump(p, lerp(green, Color.White, 0.08f), -3.0f to -0.05f, -2.3f to 0.55f, -1.2f to 0.85f, 0.4f to 0.85f, 1.7f to 0.6f, 2.8f to -0.05f)
    val stone = p.lit(0xFFC4BEB0, 0xFFB4A684)
    val shade = p.lit(0xFF8E897C, 0xFF7C7258)
    for (k in 0..4) curve(p, stone, 0.05f, -2.5f + k * 0.12f to 0.05f + k * 0.13f, -1.7f to 0.14f + k * 0.13f, -0.8f - k * 0.05f to 0.05f + k * 0.13f)
    for (k in 0..8) {
        val x = -0.85f + k * 0.31f
        val y = 0.12f + (k * 5 % 3) * 0.2f
        shape(p, if (k % 2 == 0) stone else lerp(stone, shade, 0.35f), x to y, x + 0.27f to y, x + 0.27f to y + 0.2f, x + 0.135f to y + 0.36f, x to y + 0.2f)
        box(p, x + 0.1f, y, x + 0.17f, y + 0.14f, shade)
    }
    box(p, -0.95f, 0.06f, 2.0f, 0.12f, shade)
    // A llama looks on.
    beast(p, -1.5f, -0.2f, 0.72f, 1f, p.color(0xFFF0E8DA), p.color(0xFFCCC0AC), leg = 0.5f, girth = 0.2f, neckX = 0.52f, neckY = 1.28f, neckW = 0.15f, head = 0.14f, headDrop = 0.02f)
}

// Easter Island: moai on their stone platform.
internal fun DrawScope.moai(p: Pen) {
    val stone = p.color(0xFF8C857A)
    val light = p.color(0xFFA9A296)
    val dark = p.color(0xFF5E584F)
    val k2 = listOf(-1.9f to 0.8f, -1.15f to 1.0f, -0.3f to 1.15f, 0.55f to 1.0f, 1.3f to 1.08f, 2.05f to 0.85f)
    k2.forEachIndexed { i, (x, k) ->
        val y = 0.25f
        fun q(v: Float) = v * k
        shape(p, stone, x - q(0.3f) to y, x + q(0.3f) to y, x + q(0.33f) to y + q(0.75f), x + q(0.2f) to y + q(0.95f), x - q(0.2f) to y + q(0.95f), x - q(0.33f) to y + q(0.75f))
        shape(p, stone, x - q(0.22f) to y + q(0.85f), x + q(0.22f) to y + q(0.85f), x + q(0.25f) to y + q(1.2f), x + q(0.22f) to y + q(1.85f), x - q(0.22f) to y + q(1.85f), x - q(0.25f) to y + q(1.2f))
        shape(p, light, x - q(0.22f) to y + q(0.92f), x - q(0.1f) to y + q(0.9f), x - q(0.1f) to y + q(1.85f), x - q(0.22f) to y + q(1.85f), x - q(0.25f) to y + q(1.2f))
        box(p, x - q(0.23f), y + q(1.55f), x + q(0.23f), y + q(1.64f), light)
        listOf(-0.12f, 0.12f).forEach { d -> oval(p, dark, x + q(d), y + q(1.48f), q(0.075f), q(0.055f)) }
        shape(p, light, x - q(0.045f) to y + q(1.56f), x + q(0.045f) to y + q(1.56f), x + q(0.085f) to y + q(1.18f), x - q(0.085f) to y + q(1.18f))
        line(p, dark, x - q(0.1f), y + q(1.07f), x + q(0.1f), y + q(1.07f), q(0.035f))
        listOf(-0.27f, 0.27f).forEach { d -> line(p, stone, x + q(d), y + q(1.15f), x + q(d), y + q(1.6f), q(0.055f)) }
        // Some wear a topknot of red stone.
        if (i % 2 == 0) { box(p, x - q(0.24f), y + q(1.85f), x + q(0.24f), y + q(2.1f), p.color(0xFF9C4E38)); box(p, x - q(0.13f), y + q(2.1f), x + q(0.13f), y + q(2.18f), p.color(0xFF9C4E38)) }
    }
    box(p, -2.5f, -0.04f, 2.6f, 0.27f, dark)
    for (k in 0..14) box(p, -2.46f + k * 0.337f, 0.0f, -2.17f + k * 0.337f, 0.22f, if (k % 2 == 0) stone else lerp(stone, dark, 0.4f))
}

// Buenos Aires: the Obelisk, and a couple dancing tango.
internal fun DrawScope.obelisk(p: Pen) {
    listOf(-2.0f to 1.3f, -1.5f to 1.6f, -1.0f to 1.2f, 1.1f to 1.5f, 1.6f to 1.25f, 2.1f to 1.65f).forEachIndexed { i, (x, h) ->
        block(p, x - 0.23f, x + 0.23f, h, p.color(listOf(0xFFD0C4AE, 0xFFB8AEA0, 0xFFC6B094)[i % 3]), 150 + i)
        box(p, x - 0.26f, h - 0.03f, x + 0.26f, h + 0.05f, p.sandShade())
    }
    val white = p.lit(0xFFF4F2EC, 0xFFF6EED4)
    val shade = p.lit(0xFFC6C3BA, 0xFFBEB28E)
    if (p.night) glow(p, Color(0xFFFFE8B0), 0f, 1.6f, 1.8f)
    box(p, -0.6f, 0f, 0.6f, 0.1f, shade)
    shape(p, white, -0.27f to 0.1f, 0.27f to 0.1f, 0.19f to 3.1f, 0f to 3.5f, -0.19f to 3.1f)
    shape(p, shade, 0.06f to 0.1f, 0.27f to 0.1f, 0.19f to 3.1f, 0f to 3.5f, 0.05f to 3.1f)
    box(p, -0.06f, 2.85f, -0.01f, 2.97f, p.window)
    val suit = p.color(0xFF23242A)
    val dress = p.color(0xFFC8302C)
    val skin = p.color(0xFFD0A080)
    line(p, suit, 0.78f, 0.45f, 0.66f, -0.18f, 0.09f)
    line(p, suit, 0.82f, 0.45f, 0.98f, -0.18f, 0.09f)
    line(p, suit, 0.8f, 0.42f, 0.84f, 0.8f, 0.18f)
    circle(p, skin, 0.88f, 0.98f, 0.08f)
    oval(p, suit, 0.88f, 1.05f, 0.13f, 0.03f)
    hump(p, dress, 1.02f to 0.5f, 0.98f to 0.2f, 1.0f to -0.02f, 1.5f to -0.06f, 1.3f to 0.25f, 1.2f to 0.5f)
    line(p, dress, 1.12f, 0.45f, 1.08f, 0.72f, 0.13f)
    line(p, skin, 1.3f, 0.0f, 1.55f, -0.14f, 0.045f)
    circle(p, skin, 1.06f, 0.9f, 0.075f)
    circle(p, p.color(0xFF2A1C16), 1.12f, 0.93f, 0.06f)
    line(p, suit, 0.84f, 0.72f, 0.56f, 0.82f, 0.05f)
}

// ---- Oceania and Antarctica ----

// Sydney: the Opera House and the Harbour Bridge.
internal fun DrawScope.sydneyOpera(p: Pen) {
    val steel = p.lit(0xFF6E7882, 0xFFA8A48E)
    // The bridge, behind and to the left.
    fun archY(x: Float, top: Float) = top * (1 - ((x + 1.7f) / 1.75f).let { it * it })
    var x = -3.4f
    while (x < 0f) {
        line(p, steel, x, 0.5f + archY(x, 1.5f), x + 0.17f, 0.5f + archY(x + 0.17f, 1.5f), 0.06f)
        line(p, steel, x, 0.45f + archY(x, 1.15f), x + 0.17f, 0.45f + archY(x + 0.17f, 1.15f), 0.05f)
        line(p, steel, x, 0.5f, x, 0.5f + archY(x, 1.5f).coerceAtLeast(0f), 0.018f)
        line(p, steel, x, 0.45f + archY(x, 1.15f), x + 0.17f, 0.5f + archY(x + 0.17f, 1.5f), 0.02f)
        x += 0.17f
    }
    box(p, -30f, 0.45f, 0.6f, 0.55f, steel)
    listOf(-3.5f, 0.05f).forEach { px -> listOf(-0.16f, 0.16f).forEach { d -> box(p, px + d - 0.1f, 0f, px + d + 0.1f, 1.0f, p.sandstone()) } }
    water(p, 0xFF34789E, lights = listOf(-1.7f, 0.5f, 1.3f, 2.0f))
    box(p, 0.05f, -0.08f, 2.7f, 0.26f, p.lit(0xFFC8AE92, 0xFFD8B484))
    box(p, 0.15f, 0.26f, 2.6f, 0.36f, p.lit(0xFF8E7862, 0xFFFFC56B))
    val shell = p.lit(0xFFF8F5EC, 0xFFF2E8D0)
    val fold = p.lit(0xFFCBC6B8, 0xFFB8AC8E)
    // Each shell is a slice of a sphere leaning over its glass mouth.
    fun sail(x: Float, k: Float, d: Float) {
        hump(p, shell, x - d * 0.62f * k to 0.36f, x - d * 0.55f * k to 0.36f + 0.62f * k, x - d * 0.05f * k to 0.36f + 1.22f * k, x + d * 0.42f * k to 0.36f + 1.5f * k, x + d * 0.44f * k to 0.36f + 1.4f * k, x + d * 0.14f * k to 0.36f + 0.7f * k, x + d * 0.2f * k to 0.36f)
        hump(p, p.window.copy(alpha = if (p.night) 0.85f else 0.55f), x + d * 0.12f * k to 0.36f, x + d * 0.16f * k to 0.36f + 0.55f * k, x + d * 0.34f * k to 0.36f + 1.0f * k, x + d * 0.3f * k to 0.36f + 0.5f * k, x + d * 0.42f * k to 0.36f)
        for (j in 1..3) curve(p, fold, 0.016f, x - d * (0.6f - j * 0.18f) * k to 0.37f, x - d * (0.42f - j * 0.16f) * k to 0.36f + (0.55f + j * 0.06f) * k, x + d * 0.36f * k to 0.36f + 1.44f * k)
    }
    sail(2.2f, 0.42f, -1f)
    sail(1.05f, 0.72f, 1f)
    sail(1.55f, 0.95f, 1f)
    sail(0.72f, 0.5f, 1f)
    sail(2.02f, 0.72f, 1f)
}

// The red centre: Uluru.
internal fun DrawScope.uluru(p: Pen) {
    val red = p.lit(0xFFC2552F, 0xFF6E3A34)
    val dark = lerp(red, Color.Black, 0.28f)
    val rock = smooth(p, listOf(-2.7f to -0.03f, -2.65f to 0.6f, -2.3f to 1.15f, -1.4f to 1.42f, -0.2f to 1.5f, 1.0f to 1.45f, 1.9f to 1.2f, 2.5f to 0.7f, 2.7f to -0.03f)).apply { close() }
    drawPath(rock, Brush.verticalGradient(listOf(lerp(red, Color(0xFFF09050), 0.35f), red, dark), p.at(0f, 1.5f).y, p.at(0f, 0f).y))
    clipPath(rock) {
        for (k in 0..22) { val x = -2.5f + k * 0.23f; curve(p, dark.copy(alpha = 0.55f), 0.02f + (k % 3) * 0.018f, x - 0.1f to 1.5f, x to 0.9f, x + 0.05f to 0f) }
        listOf(-1.7f to 0.5f, -0.6f to 0.35f, 0.5f to 0.55f, 1.6f to 0.4f).forEach { (x, y) -> oval(p, dark, x, y, 0.14f, 0.09f) }
    }
    for (k in 0..12) { val x = -2.6f + k * 0.44f; oval(p, p.color(0xFF7E8A4C), x, 0.02f - (k * 3 % 3) * 0.07f, 0.17f, 0.09f) }
    // A kangaroo.
    val coat = p.color(0xFFD8A878)
    val y = -0.28f
    curve(p, coat, 0.075f, 0.2f to y + 0.3f, -0.1f to y + 0.06f, -0.45f to y + 0.02f)
    hump(p, coat, 0.1f to y + 0.1f, 0.08f to y + 0.45f, 0.35f to y + 0.75f, 0.52f to y + 0.95f, 0.62f to y + 0.75f, 0.52f to y + 0.3f, 0.45f to y + 0.1f)
    line(p, coat, 0.3f, y + 0.18f, 0.5f, y + 0.02f, 0.08f)
    line(p, coat, 0.55f, y + 0.65f, 0.7f, y + 0.5f, 0.045f)
    oval(p, coat, 0.62f, y + 1.02f, 0.13f, 0.08f)
    listOf(0.52f, 0.58f).forEach { ex -> line(p, coat, ex, y + 1.05f, ex - 0.04f, y + 1.24f, 0.045f) }
}

// Auckland: the Sky Tower over the City of Sails.
internal fun DrawScope.aucklandSkyTower(p: Pen) {
    hump(p, p.hillside(0.08f), 1.4f to 0f, 2.3f to 0.75f, 2.75f to 0.72f, 3.9f to 0f)
    listOf(-1.7f to 1.0f, -1.25f to 1.45f, -0.75f to 1.15f, 0.65f to 1.35f, 1.1f to 0.95f, 1.55f to 1.2f).forEachIndexed { i, (x, h) -> block(p, x - 0.21f, x + 0.21f, h, p.color(listOf(0xFF8AA4B4, 0xFFB8B4AA, 0xFF6F8CA0)[i % 3]), 160 + i) }
    val c = p.lit(0xFFD8D9D6, 0xFF9ACBD8)
    val shade = p.lit(0xFFA2A5A4, 0xFF5E8EA4)
    shape(p, c, -0.22f to 0f, 0.22f to 0f, 0.1f to 0.35f, 0.085f to 2.3f, -0.085f to 2.3f, -0.1f to 0.35f)
    box(p, 0.02f, 0.35f, 0.085f, 2.3f, shade)
    shape(p, c, -0.1f to 2.28f, 0.1f to 2.28f, 0.27f to 2.45f, 0.27f to 2.72f, 0.2f to 2.8f, -0.2f to 2.8f, -0.27f to 2.72f, -0.27f to 2.45f)
    box(p, -0.27f, 2.5f, 0.27f, 2.57f, p.window)
    box(p, -0.27f, 2.63f, 0.27f, 2.69f, p.window)
    box(p, -0.08f, 2.8f, 0.08f, 3.05f, c)
    box(p, -0.13f, 3.05f, 0.13f, 3.12f, shade)
    shape(p, c, -0.05f to 3.12f, 0.05f to 3.12f, 0.012f to 4.1f, -0.012f to 4.1f)
    if (p.night) glow(p, Color(0xFF50C8F0), 0f, 2.6f, 0.9f)
    water(p, 0xFF2F86A0, lights = listOf(-1.25f, 0f, 1.1f))
    boat(p, -1.3f, -0.3f, 0.7f, p.white(), p.white())
    boat(p, 0.2f, -0.5f, 0.95f, p.color(0xFF2F4F7A), p.white())
    boat(p, 1.7f, -0.28f, 0.6f, p.white(), p.color(0xFFE05A3C))
}

// Antarctica: penguins among the icebergs.
internal fun DrawScope.penguins(p: Pen) {
    water(p, 0xFF2F6F94)
    val ice = p.lit(0xFFE8F3FA, 0xFF8CA6C4)
    val blue = p.lit(0xFFA8D0E6, 0xFF6486AC)
    shape(p, ice, -2.8f to -0.05f, -2.5f to 1.1f, -1.9f to 1.7f, -1.4f to 1.35f, -1.1f to 0.9f, -0.5f to 0.7f, -0.3f to -0.05f)
    shape(p, blue, -1.9f to 1.7f, -1.4f to 1.35f, -1.1f to 0.9f, -0.5f to 0.7f, -0.3f to -0.05f, -1.4f to -0.05f, -1.6f to 0.8f)
    shape(p, ice, 0.8f to -0.05f, 0.9f to 0.9f, 2.5f to 1.0f, 2.7f to -0.05f)
    shape(p, blue, 1.9f to 0.97f, 2.5f to 1.0f, 2.7f to -0.05f, 1.8f to -0.05f)
    arch(p, p.color(0xFF2F6F94), 1.4f, -0.05f, 0.22f, 0.5f)
    hump(p, ice, -3.4f to -1.4f, -3.0f to -0.25f, -1.0f to -0.12f, 1.2f to -0.14f, 2.6f to -0.3f, 3.2f to -1.4f)
    fun penguin(x: Float, y: Float, k: Float, d: Float) {
        val black = p.color(0xFF22262E)
        oval(p, p.color(0xFFE0A030), x - 0.09f * k, y + 0.02f * k, 0.09f * k, 0.035f * k)
        oval(p, p.color(0xFFE0A030), x + 0.09f * k, y + 0.02f * k, 0.09f * k, 0.035f * k)
        oval(p, black, x, y + 0.52f * k, 0.27f * k, 0.5f * k)
        oval(p, p.color(0xFFF7F8F8), x + d * 0.05f * k, y + 0.47f * k, 0.19f * k, 0.43f * k)
        line(p, black, x - d * 0.2f * k, y + 0.78f * k, x - d * 0.28f * k, y + 0.38f * k, 0.09f * k)
        line(p, black, x + d * 0.2f * k, y + 0.78f * k, x + d * 0.3f * k, y + 0.42f * k, 0.07f * k)
        circle(p, black, x + d * 0.01f * k, y + 1.08f * k, 0.17f * k)
        oval(p, p.color(0xFFF0B83C), x - d * 0.06f * k, y + 1.0f * k, 0.06f * k, 0.1f * k)
        line(p, black, x + d * 0.14f * k, y + 1.1f * k, x + d * 0.31f * k, y + 1.06f * k, 0.045f * k)
        line(p, p.color(0xFFE0803C), x + d * 0.18f * k, y + 1.07f * k, x + d * 0.28f * k, y + 1.05f * k, 0.02f * k)
    }
    penguin(-1.35f, -0.2f, 0.7f, 1f)
    penguin(0.95f, -0.22f, 0.8f, -1f)
    penguin(-0.65f, -0.3f, 1.15f, 1f)
    penguin(0.3f, -0.34f, 1.25f, -1f)
    // A grey chick between them.
    oval(p, p.color(0xFFA4A8AE), -0.17f, -0.05f, 0.17f, 0.26f)
    circle(p, p.color(0xFF3A3E46), -0.17f, 0.27f, 0.11f)
    oval(p, p.color(0xFFEDEFF0), -0.15f, 0.26f, 0.065f, 0.07f)
}
