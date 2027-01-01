package org.mnweather.ui.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/* China, Russia, Kazakhstan, and the rest of Asia. */

private fun Pen.gold() = lit(0xFFE0B04A, 0xFFFFC94D)
private fun Pen.white() = lit(0xFFF2EFE8, 0xFFDCD6C8)
private fun Pen.whiteShade() = lit(0xFFD2CDC2, 0xFFB4AD9E)

// ---- China ----

// Beijing: the Great Wall climbing over the hills, with its watchtowers.
internal fun DrawScope.greatWall(p: Pen) {
    val hill = lerp(landColors(p.spec).second, Color.Black, 0.2f)
    hump(p, lerp(hill, Color.White, 0.14f), -3.2f to -0.05f, -2.3f to 1.3f, -1.2f to 2.0f, 0f to 1.3f, 1.2f to 1.9f, 2.4f to 1.6f, 3.4f to -0.05f)
    val stone = p.lit(0xFFC2B49A, 0xFFBCA882)
    val dark = p.lit(0xFF97896F, 0xFF8C7A58)
    // The wall, as a ribbon along the ridge: nearer parts are bigger.
    val ridge = listOf(Triple(-2.6f, 0.05f, 0.5f), Triple(-1.7f, 0.5f, 0.44f), Triple(-0.7f, 1.0f, 0.36f), Triple(0.1f, 1.0f, 0.3f), Triple(0.9f, 1.45f, 0.25f), Triple(1.7f, 1.65f, 0.2f), Triple(2.5f, 1.2f, 0.16f))
    hump(p, hill, -3.0f to -0.05f, -2.0f to 0.42f, -0.7f to 1.1f, 0.1f to 1.05f, 0.9f to 1.5f, 1.7f to 1.75f, 2.5f to 1.25f, 3.3f to -0.05f)
    ridge.zipWithNext().forEach { (a, b) ->
        shape(p, stone, a.first to a.second, b.first to b.second, b.first to b.second + b.third, a.first to a.second + a.third)
        shape(p, dark, a.first to a.second, b.first to b.second, b.first to b.second + b.third * 0.45f, a.first to a.second + a.third * 0.45f)
        val n = 7
        for (k in 0 until n) {
            val f = (k + 0.5f) / n
            val x = a.first + (b.first - a.first) * f
            val w = a.third + (b.third - a.third) * f
            val y = a.second + (b.second - a.second) * f + w
            box(p, x - w * 0.09f, y - 0.02f, x + w * 0.09f, y + w * 0.16f, stone)
        }
    }
    listOf(ridge[1], ridge[3], ridge[5]).forEach { (x, y, w) ->
        box(p, x - w * 0.7f, y - 0.05f, x + w * 0.7f, y + w * 2.1f, stone)
        box(p, x + w * 0.35f, y - 0.05f, x + w * 0.7f, y + w * 2.1f, dark)
        for (k in 0..3) box(p, x - w * 0.7f + k * w * 0.4f, y + w * 2.1f, x - w * 0.5f + k * w * 0.4f, y + w * 2.3f, stone)
        listOf(-0.35f, 0.05f).forEach { d -> arch(p, p.window, x + d * w, y + w * 1.25f, w * 0.12f, w * 0.45f) }
    }
}

// Lhasa: the Potala Palace on its red hill.
internal fun DrawScope.potala(p: Pen) {
    hump(p, p.color(0xFF9A8468), -2.9f to -0.04f, -2.0f to 0.7f, 0f to 1.0f, 2.0f to 0.7f, 2.9f to -0.04f)
    val white = p.white()
    val red = p.lit(0xFF8E2F26, 0xFF9E3A2C)
    fun wing(x0: Float, x1: Float, y: Float, top: Float, c: Color) {
        shape(p, c, x0 - 0.06f to y, x1 + 0.06f to y, x1 to top, x0 to top)
        box(p, x0 - 0.02f, top - 0.07f, x1 + 0.02f, top, p.color(0xFF5E241E))
        val cols = ((x1 - x0) / 0.19f).toInt()
        for (k in 0 until cols) {
            var w = y + 0.25f
            while (w < top - 0.18f) { box(p, x0 + 0.08f + k * 0.19f, w, x0 + 0.15f + k * 0.19f, w + 0.11f, p.window); w += 0.24f }
        }
    }
    wing(-2.1f, -1.2f, 0.55f, 1.5f, white)
    wing(1.2f, 2.1f, 0.55f, 1.45f, white)
    wing(-1.3f, 1.3f, 0.6f, 1.85f, white)
    wing(-0.65f, 0.7f, 0.95f, 2.3f, red)
    listOf(-0.4f, 0.05f, 0.48f).forEach { x ->
        flaredRoof(p, p.gold(), 0.24f, 2.3f, 0.09f, 2.5f, cx = x)
        circle(p, p.gold(), x, 2.55f, 0.035f)
    }
    // The zigzag stairway.
    listOf(listOf(-1.9f to 0.05f, -0.2f to 0.45f), listOf(-0.2f to 0.45f, -1.2f to 0.72f), listOf(1.9f to 0.05f, 0.4f to 0.45f), listOf(0.4f to 0.45f, 1.2f to 0.72f)).forEach { (a, b) ->
        line(p, white, a.first, a.second, b.first, b.second, 0.11f)
        line(p, p.whiteShade(), a.first, a.second - 0.04f, b.first, b.second - 0.04f, 0.03f)
    }
}

// Guangzhou: the Canton Tower, a twisted lattice with a waist.
internal fun DrawScope.cantonTower(p: Pen) {
    listOf(-1.7f to 1.0f, -1.2f to 1.5f, 1.25f to 1.7f, 1.75f to 1.1f).forEachIndexed { i, (x, h) -> block(p, x - 0.23f, x + 0.23f, h, p.color(if (i % 2 == 0) 0xFF8FA3B5 else 0xFF74899C), 11 + i) }
    fun half(y: Float): Float { val d = (y - 2.15f) / 2.15f; return 0.2f + 0.26f * d * d * if (d < 0) 1.15f else 0.75f }
    val n = 14
    val steel = if (p.night) null else p.color(0xFFB4C0CC)
    val rainbow = listOf(0xFFE0558F, 0xFFB65AD8, 0xFF5A7BE8, 0xFF3FB8D8, 0xFF4FC88A, 0xFFE8C04A)
    box(p, -0.08f, 0f, 0.08f, 3.7f, p.color(0xFF7D8A98))
    for (k in 0 until n) {
        val y0 = k * 3.75f / n
        val y1 = (k + 1) * 3.75f / n
        val c = steel ?: Color(rainbow[k * rainbow.size / n])
        for (j in 0..5) {
            val a0 = j * PI / 3 + k * 0.22
            val a1 = a0 + 0.22
            line(p, c, (cos(a0) * half(y0)).toFloat(), y0, (cos(a1) * half(y1)).toFloat(), y1, 0.03f)
            line(p, c.copy(alpha = 0.5f), (cos(-a0) * half(y0)).toFloat(), y0, (cos(-a1) * half(y1)).toFloat(), y1, 0.02f)
        }
        oval(p, c.copy(alpha = 0.55f), 0f, y1, half(y1), 0.025f)
    }
    line(p, steel ?: Color(0xFFE0558F), 0f, 3.7f, 0f, 4.7f, 0.045f)
    box(p, -0.7f, 0f, 0.7f, 0.12f, p.whiteShade())
}

// Hong Kong: Central's towers under Victoria Peak, and a red-sailed junk in the harbour.
internal fun DrawScope.hongKong(p: Pen) {
    val hill = p.color(0xFF4F7A5A)
    hump(p, hill, -3.2f to 0f, -2.0f to 1.3f, -0.9f to 2.1f, 0.4f to 2.3f, 1.6f to 1.7f, 2.9f to 1.0f, 3.6f to 0f)
    // The Bank of China tower: triangles of glass.
    val glass = p.color(0xFF7FA3C4)
    val frame = p.lit(0xFFE6ECF2, 0xFFF2E8C8)
    listOf(-2.2f to 1.2f, -1.75f to 1.7f, -1.25f to 1.35f, 0.3f to 1.5f, 1.35f to 1.6f, 1.85f to 1.15f, 2.3f to 1.45f).forEachIndexed { i, (x, h) ->
        block(p, x - 0.21f, x + 0.21f, h, p.color(listOf(0xFFB0BBC6, 0xFF7C90A6, 0xFFC9C0B0)[i % 3]), 31 + i)
    }
    shape(p, glass, -0.8f to 0f, -0.2f to 0f, -0.2f to 2.5f, -0.5f to 2.8f, -0.5f to 2.25f, -0.8f to 1.95f)
    shape(p, lerp(glass, Color.White, 0.2f), -0.5f to 2.8f, -0.2f to 2.5f, -0.2f to 1.9f, -0.5f to 2.2f)
    for (k in 0..3) {
        line(p, frame, -0.8f, k * 0.6f, -0.2f, k * 0.6f + 0.6f, 0.025f)
        line(p, frame, -0.2f, k * 0.6f, -0.8f, (k * 0.6f + 0.6f).coerceAtMost(1.95f), 0.025f)
    }
    listOf(-0.42f, -0.3f).forEach { x -> line(p, frame, x, 2.6f, x, 3.25f, 0.025f) }
    // The International Finance Centre, with its crown of fingers.
    box(p, 0.65f, 0f, 1.15f, 3.0f, p.color(0xFF93A9BD))
    windowGrid(p, 0.68f, 1.12f, 0.1f, 2.9f, 3, 16, seed = 5)
    for (k in 0..4) line(p, frame, 0.69f + k * 0.105f, 2.95f, 0.72f + k * 0.09f, 3.2f, 0.04f)
    water(p, 0xFF3F7C96, lights = listOf(-1.75f, -0.5f, 0.9f, 1.85f))
    val y = -0.42f
    val sail = p.color(0xFFB8352A)
    shape(p, p.color(0xFF5A3A24), -0.75f to y + 0.32f, -0.5f to y + 0.18f, 0.5f to y + 0.16f, 0.8f to y + 0.4f, 0.55f to y - 0.06f, -0.5f to y - 0.06f)
    listOf(Triple(-0.38f, 0.36f, 0.95f), Triple(0.08f, 0.44f, 1.25f), Triple(0.5f, 0.26f, 0.75f)).forEach { (x, w, h) ->
        line(p, p.color(0xFF5A3A24), x, y + 0.1f, x, y + 0.25f + h, 0.035f)
        hump(p, sail, x - w * 0.45f to y + 0.25f, x - w * 0.55f to y + 0.2f + h * 0.6f, x - w * 0.1f to y + 0.25f + h, x + w * 0.55f to y + 0.2f + h * 0.7f, x + w * 0.5f to y + 0.25f)
        for (k in 1..3) line(p, lerp(sail, Color.Black, 0.3f), x - w * 0.42f, y + 0.25f + h * k * 0.21f, x + w * 0.44f, y + 0.27f + h * k * 0.21f, 0.018f)
    }
}

// Xi'an: the Giant Wild Goose Pagoda, seven storeys of Tang brick.
internal fun DrawScope.wildGoosePagoda(p: Pen) {
    val brick = p.lit(0xFFC2A176, 0xFFD0A468)
    val dark = p.lit(0xFF94754F, 0xFF98703E)
    val roof = p.color(0xFF4A5058)
    listOf(-1.55f, 1.55f).forEach { x ->
        box(p, x - 0.45f, 0f, x + 0.45f, 0.5f, p.lit(0xFFA8392C, 0xFFA8392C))
        flaredRoof(p, roof, 0.66f, 0.48f, 0.3f, 0.8f, cx = x)
    }
    box(p, -1.1f, 0f, 1.1f, 0.2f, p.whiteShade())
    var y = 0.2f
    for (k in 0..6) {
        val half = 0.78f - k * 0.085f
        val h = 0.5f - k * 0.035f
        shape(p, brick, -half to y, half to y, half - 0.03f to y + h, -half + 0.03f to y + h)
        shape(p, dark, half * 0.55f to y, half to y, half - 0.03f to y + h, half * 0.55f to y + h)
        arch(p, p.window, 0f, y + 0.08f, 0.08f, h * 0.6f)
        listOf(-0.5f, 0.5f).forEach { d -> line(p, dark, d * half, y + 0.05f, d * half, y + h - 0.05f, 0.02f) }
        box(p, -half - 0.07f, y + h - 0.06f, half + 0.07f, y + h, dark)
        y += h
    }
    shape(p, roof, -0.3f to y, 0.3f to y, 0f to y + 0.32f)
    line(p, p.gold(), 0f, y + 0.28f, 0f, y + 0.5f, 0.05f)
}

// Harbin: Saint Sophia, a Russian cathedral with a great green onion dome, and ice towers in winter.
internal fun DrawScope.harbinSophia(p: Pen) {
    val brick = p.lit(0xFF9C4B36, 0xFFB45C42)
    val trim = p.lit(0xFFC47A5C, 0xFFDA9470)
    val green = p.lit(0xFF2F6B52, 0xFF3F8266)
    box(p, -1.35f, 0f, 1.35f, 0.85f, brick)
    listOf(-1.05f, 1.05f).forEach { x ->
        box(p, x - 0.3f, 0.85f, x + 0.3f, 1.2f, brick)
        cone(p, green, x, 1.2f, 0.34f, 0.65f)
        onion(p, green, x, 1.78f, 0.1f)
        cross(p, p.gold(), x, 1.98f, 0.2f)
    }
    shape(p, brick, -0.72f to 0.8f, 0.72f to 0.8f, 0.72f to 1.2f, 0f to 1.5f, -0.72f to 1.2f)
    box(p, -0.5f, 1.2f, 0.5f, 1.72f, brick)
    for (k in 0..4) arch(p, p.window, -0.4f + k * 0.2f, 1.32f, 0.05f, 0.3f)
    box(p, -0.55f, 1.68f, 0.55f, 1.76f, trim)
    onion(p, green, 0f, 1.75f, 0.68f)
    cross(p, p.gold(), 0f, 3.2f, 0.36f)
    listOf(-1.05f, -0.55f, 0.55f, 1.05f).forEach { x -> arch(p, trim, x, 0.18f, 0.14f, 0.55f); arch(p, p.window, x, 0.2f, 0.09f, 0.46f) }
    arch(p, trim, 0f, 0f, 0.25f, 0.72f)
    arch(p, p.window, 0f, 0f, 0.17f, 0.6f)
    box(p, -1.4f, 0.8f, 1.4f, 0.88f, trim)
    if (p.spec.band <= org.mnweather.data.TempBand.FREEZING) {
        // The Ice and Snow Festival.
        val ice = if (p.night) listOf(Color(0xFF55C6F0), Color(0xFFE070C8), Color(0xFF7FE0A0)) else listOf(p.color(0xFFBFE2F2), p.color(0xFFA9D4EA), p.color(0xFFCFEAF5))
        listOf(-2.1f to 1.0f, -1.75f to 1.4f, 1.8f to 1.3f, 2.15f to 0.9f).forEachIndexed { i, (x, h) ->
            box(p, x - 0.15f, 0f, x + 0.15f, h * 0.7f, ice[i % 3].copy(alpha = 0.85f))
            cone(p, ice[(i + 1) % 3].copy(alpha = 0.85f), x, h * 0.7f, 0.19f, h * 0.45f)
        }
    }
}

// Tianjin: the Eye, a big wheel standing on a bridge over the Hai River.
internal fun DrawScope.tianjinEye(p: Pen) {
    listOf(-2.0f to 1.4f, -1.55f to 1.0f, 1.6f to 1.2f, 2.05f to 1.6f).forEachIndexed { i, (x, h) -> block(p, x - 0.22f, x + 0.22f, h, p.color(if (i % 2 == 0) 0xFF9AA8B5 else 0xFFC0B8A8), 51 + i) }
    water(p, 0xFF55809A, lights = listOf(-1.0f, 0f, 1.0f))
    val rim = p.lit(0xFFE9EDF1, 0xFF7FC8F8)
    val leg = p.lit(0xFFD5DBE1, 0xFFB8C4D4)
    listOf(-1f, 1f).forEach { d -> line(p, leg, d * 0.95f, 0.25f, 0f, 1.95f, 0.11f) }
    if (p.night) glow(p, Color(0xFF4FA8F0), 0f, 1.95f, 2.0f)
    wheel(p, 0f, 1.95f, 1.35f, 16, rim, p.lit(0xFFD0453A, 0xFFFFD58A))
    box(p, -30f, 0.14f, 30f, 0.32f, leg)
    for (k in -35..37) arch(p, lerp(p.color(0xFF55809A), Color.Black, 0.25f), -2.4f + k * 0.8f, -0.12f, 0.3f, 0.28f)
}

// Chengdu: a giant panda having breakfast.
internal fun DrawScope.panda(p: Pen) {
    val stem = p.color(0xFF6E9E48)
    val leaf = p.color(0xFF4E8A3E)
    listOf(-1.9f, -1.6f, -1.25f, 1.3f, 1.65f, 1.95f).forEachIndexed { i, x ->
        val h = 2.2f + (i * 7 % 5) * 0.2f
        line(p, stem, x, 0f, x + 0.06f, h, 0.08f)
        for (k in 1..6) {
            val y = h * k / 6.5f
            line(p, lerp(stem, Color.Black, 0.25f), x - 0.05f, y, x + 0.07f, y, 0.02f)
            val d = if (k % 2 == 0) 1 else -1
            listOf(0.18f, 0.02f).forEach { dy -> shape(p, leaf, x + d * 0.04f to y, x + d * 0.24f to y + dy + 0.07f, x + d * 0.46f to y + dy - 0.06f, x + d * 0.24f to y + dy - 0.02f) }
        }
    }
    val white = p.color(0xFFF7F4EE)
    val black = p.color(0xFF26262A)
    oval(p, white, 0f, 0.82f, 0.82f, 0.85f)
    listOf(-0.5f, 0.5f).forEach { x -> oval(p, black, x * 1.25f, 0.25f, 0.33f, 0.28f); oval(p, p.color(0xFF4A4A50), x * 1.3f, 0.25f, 0.17f, 0.16f) }
    hump(p, black, -0.85f to 0.9f, -0.85f to 1.35f, 0f to 1.55f, 0.85f to 1.35f, 0.85f to 0.9f, 0f to 1.15f)
    listOf(-0.5f, 0.5f).forEach { x -> circle(p, black, x, 2.35f, 0.2f) }
    oval(p, white, 0f, 1.9f, 0.68f, 0.58f)
    listOf(-1f, 1f).forEach { d ->
        oval(p, black, d * 0.27f, 1.93f, 0.15f, 0.18f)
        circle(p, white, d * 0.25f, 1.96f, 0.05f)
        circle(p, black, d * 0.25f, 1.955f, 0.03f)
    }
    oval(p, black, 0f, 1.72f, 0.09f, 0.06f)
    curve(p, black, 0.03f, -0.14f to 1.56f, 0f to 1.5f, 0.14f to 1.56f)
    // Arms round a stick of bamboo.
    line(p, stem, -0.55f, 0.9f, 0.5f, 1.6f, 0.08f)
    shape(p, leaf, 0.5f to 1.6f, 0.75f to 1.85f, 0.95f to 1.75f, 0.7f to 1.68f)
    shape(p, leaf, 0.5f to 1.6f, 0.8f to 1.6f, 0.95f to 1.45f, 0.72f to 1.5f)
    line(p, black, -0.72f, 1.2f, -0.28f, 1.02f, 0.28f)
    line(p, black, 0.72f, 1.15f, 0.22f, 1.35f, 0.28f)
}

// ---- Russia and Kazakhstan ----

// Saint Petersburg: the Peter and Paul Fortress across the Neva, with its golden needle.
internal fun DrawScope.peterAndPaul(p: Pen) {
    val yellow = p.lit(0xFFE8C77A, 0xFFEBC06A)
    val white = p.white()
    val gold = p.gold()
    val granite = p.lit(0xFFB58A78, 0xFFB58A70)
    box(p, 0.2f, 0.4f, 1.7f, 1.15f, yellow)
    shape(p, p.color(0xFF5E7A6A), 0.15f to 1.15f, 1.75f to 1.15f, 1.6f to 1.35f, 0.3f to 1.35f)
    for (k in 0..4) arch(p, p.window, 0.4f + k * 0.28f, 0.6f, 0.06f, 0.36f)
    box(p, 1.25f, 1.35f, 1.6f, 1.65f, yellow)
    onion(p, p.color(0xFF4E5A58), 1.42f, 1.65f, 0.2f)
    // The bell tower in three stages and its spire.
    box(p, -0.3f, 0.4f, 0.4f, 1.45f, yellow)
    box(p, -0.34f, 1.4f, 0.44f, 1.5f, white)
    box(p, -0.2f, 1.5f, 0.3f, 2.0f, yellow)
    box(p, -0.24f, 1.96f, 0.34f, 2.04f, white)
    box(p, -0.1f, 2.04f, 0.2f, 2.35f, yellow)
    dome(p, gold, 0.05f, 2.35f, 0.17f, 0.18f)
    shape(p, gold, -0.04f to 2.5f, 0.14f to 2.5f, 0.05f to 4.15f)
    circle(p, gold, 0.05f, 4.18f, 0.045f)
    arch(p, p.window, 0.05f, 0.75f, 0.11f, 0.48f)
    circle(p, white, 0.05f, 1.75f, 0.13f)
    // The fortress walls and bastions on the water.
    shape(p, granite, -2.9f to 0f, -2.8f to 0.5f, -1.7f to 0.55f, -1.5f to 0.42f, 1.6f to 0.42f, 1.8f to 0.55f, 2.9f to 0.5f, 3.0f to 0f)
    box(p, -2.9f, 0.46f, 2.9f, 0.52f, lerp(granite, Color.White, 0.25f))
    box(p, -1.1f, 0f, -0.6f, 0.62f, white)
    shape(p, white, -1.16f to 0.62f, -0.54f to 0.62f, -0.85f to 0.82f)
    arch(p, p.window, -0.85f, 0f, 0.13f, 0.44f)
    water(p, 0xFF4F7690, lights = listOf(-0.85f, 0.05f, 1.3f))
}

// Kazan: the Kul Sharif mosque in the Kremlin, white with turquoise.
internal fun DrawScope.kulSharif(p: Pen) {
    val white = p.white()
    val shade = p.whiteShade()
    val blue = p.lit(0xFF2F9FC4, 0xFF3FB4DC)
    listOf(-1.55f, 1.55f, -0.95f, 0.95f).forEach { x ->
        val h = if (abs(x) > 1.2f) 2.45f else 2.7f
        box(p, x - 0.09f, 0f, x + 0.09f, h, white)
        listOf(0.45f, 0.72f, 0.95f).forEach { q -> box(p, x - 0.13f, h * q, x + 0.13f, h * q + 0.05f, shade) }
        cone(p, blue, x, h, 0.11f, 0.75f)
        circle(p, p.gold(), x, h + 0.78f, 0.035f)
    }
    box(p, -1.35f, 0f, 1.35f, 0.75f, white)
    shape(p, white, -0.85f to 0.7f, 0.85f to 0.7f, 0.62f to 1.4f, -0.62f to 1.4f)
    pointedArch(p, blue, 0f, 0.1f, 0.48f, 1.25f)
    pointedArch(p, p.window, 0f, 0.1f, 0.36f, 1.0f)
    listOf(-1.1f, -0.75f, 0.75f, 1.1f).forEach { x -> pointedArch(p, p.window, x, 0.15f, 0.1f, 0.45f) }
    box(p, -0.62f, 1.36f, 0.62f, 1.46f, shade)
    hump(p, blue, -0.6f to 1.46f, -0.66f to 1.95f, -0.3f to 2.35f, 0f to 2.75f, 0.3f to 2.35f, 0.66f to 1.95f, 0.6f to 1.46f)
    for (k in -2..2) curve(p, white.copy(alpha = 0.6f), 0.025f, k * 0.24f to 1.48f, k * 0.25f to 2.0f, 0f to 2.6f)
    line(p, p.gold(), 0f, 2.6f, 0f, 2.95f, 0.04f)
    box(p, -2.3f, 0f, 2.3f, 0.1f, shade)
}

// Vladivostok: the Russky Bridge, the longest cable-stayed span of its time.
internal fun DrawScope.russkyBridge(p: Pen) {
    val hill = lerp(landColors(p.spec).second, Color.Black, 0.18f)
    hump(p, hill, 1.6f to 0f, 2.6f to 0.9f, 3.8f to 1.2f, 5.5f to 0.9f, 7f to 0f)
    water(p, 0xFF4A7896, lights = listOf(-1.2f, 1.8f))
    val white = p.lit(0xFFEFF2F5, 0xFFF0E4C8)
    val deck = 0.62f
    val cables = listOf(0xFFFFFFFF, 0xFF3F74C4, 0xFFC8423A).map { p.lit(it, it) }
    listOf(-1.2f, 1.8f).forEach { x ->
        for (k in 1..9) {
            val c = cables[(k - 1) / 3].copy(alpha = 0.85f)
            listOf(-1f, 1f).forEach { d -> line(p, c, x, 3.1f - k * 0.16f, x + d * (1.5f - k * 0.13f), deck, 0.016f) }
        }
        listOf(-1f, 1f).forEach { d -> line(p, white, x + d * 0.2f, -0.15f, x + d * 0.17f, deck, 0.1f); line(p, white, x + d * 0.17f, deck, x, 2.4f, 0.09f) }
        line(p, white, x, 2.3f, x, 3.25f, 0.11f)
        box(p, x - 0.4f, -0.22f, x + 0.4f, -0.08f, p.whiteShade())
    }
    box(p, -30f, deck - 0.05f, 30f, deck + 0.04f, white)
    if (p.night) for (k in -60..80) circle(p, Color(0xFFFFD58A), -4f + k * 0.4f, deck + 0.09f, 0.028f)
}

// Novosibirsk: the opera and ballet theatre, with the biggest dome in Russia.
internal fun DrawScope.novosibirskOpera(p: Pen) {
    val white = p.white()
    val shade = p.whiteShade()
    val scale = p.lit(0xFF9AA6AE, 0xFFA8B0B4)
    box(p, -1.7f, 0f, 1.7f, 0.9f, shade)
    dome(p, scale, 0f, 0.9f, 1.55f, 1.2f)
    // Rows of scales over the dome.
    for (r in 1..5) {
        val y = 0.9f + 1.2f * sin(r * 0.26f)
        val half = 1.55f * cos(r * 0.26f)
        for (k in 0..(14 - r)) {
            val x = -half + 2 * half * k / (14 - r)
            drawArc(lerp(scale, Color.Black, 0.25f), 0f, 180f, false, p.at(x - 0.09f, y + 0.06f), Size(0.18f * p.s, 0.14f * p.s), style = Stroke(0.018f * p.s))
        }
    }
    box(p, -0.25f, 2.05f, 0.25f, 2.2f, white)
    box(p, -1.8f, 0.85f, 1.8f, 0.98f, white)
    listOf(-1.4f, 1.4f).forEach { x -> for (k in -1..1) box(p, x + k * 0.17f - 0.05f, 0.3f, x + k * 0.17f + 0.05f, 0.65f, p.window) }
    box(p, -0.95f, 0.15f, 0.95f, 1.0f, p.color(0xFF8D8678))
    posts(p, white, -0.88f, 0.88f, 8, 0.15f, 0.98f, 0.11f)
    box(p, -1.02f, 0.96f, 1.02f, 1.2f, white)
    shape(p, white, -1.02f to 1.2f, 1.02f to 1.2f, 0f to 1.5f)
    for (k in 0..2) box(p, -1.15f - k * 0.08f, 0.1f - k * 0.05f, 1.15f + k * 0.08f, 0.15f - k * 0.05f, if (k % 2 == 0) white else shade)
}

// Almaty: the Ascension Cathedral, built of wood without nails, below the Trans-Ili Alatau.
internal fun DrawScope.ascensionCathedral(p: Pen) {
    val cream = p.lit(0xFFF3DFA0, 0xFFF0D48A)
    val white = p.white()
    val roof = p.lit(0xFF4E9A70, 0xFF58A67C)
    val roof2 = p.lit(0xFFC4583E, 0xFFCE6446)
    fun tower(x: Float, half: Float, y0: Float, y1: Float, r: Float) {
        box(p, x - half, y0, x + half, y1, cream)
        box(p, x - half - 0.03f, y1 - 0.06f, x + half + 0.03f, y1, white)
        arch(p, p.window, x, y0 + (y1 - y0) * 0.25f, half * 0.4f, (y1 - y0) * 0.55f)
        cone(p, roof, x, y1, half * 1.2f, half * 2.0f)
        for (k in 0..2) line(p, roof2, x - half * 0.8f + k * half * 0.25f, y1 + 0.1f + k * half * 0.5f, x + half * 0.8f - k * half * 0.25f, y1 + 0.1f + k * half * 0.5f, 0.035f)
        onion(p, p.gold(), x, y1 + half * 1.75f, r)
        cross(p, p.gold(), x, y1 + half * 1.75f + r * 2.1f, 0.22f)
    }
    box(p, -1.3f, 0f, 1.3f, 0.9f, cream)
    box(p, -1.35f, 0.85f, 1.35f, 0.93f, white)
    tower(-1.05f, 0.2f, 0.9f, 1.35f, 0.1f)
    tower(1.05f, 0.2f, 0.9f, 1.35f, 0.1f)
    tower(0.45f, 0.36f, 0.9f, 1.65f, 0.16f)
    tower(-0.45f, 0.25f, 0.9f, 2.2f, 0.14f)
    for (k in 0..5) if (k != 2) { arch(p, white, -1.05f + k * 0.42f, 0.2f, 0.12f, 0.5f); arch(p, p.window, -1.05f + k * 0.42f, 0.22f, 0.08f, 0.42f) }
    arch(p, p.color(0xFF7A4A2E), -0.21f, 0f, 0.15f, 0.55f)
}

// Turkistan: the mausoleum of Khoja Ahmed Yasawi, with its great unfinished portal.
internal fun DrawScope.yasawi(p: Pen) {
    val brick = p.lit(0xFFD6B280, 0xFFD8AC6C)
    val dark = p.lit(0xFFAD8A5C, 0xFFAA8048)
    val blue = p.lit(0xFF2FA0B4, 0xFF3CB4C8)
    dome(p, blue, -0.95f, 1.55f, 0.62f, 0.78f)
    for (k in -3..3) curve(p, lerp(blue, Color.Black, 0.25f), 0.03f, -0.95f + k * 0.17f to 1.57f, -0.95f + k * 0.16f to 2.0f, -0.95f to 2.33f)
    box(p, -1.6f, 1.3f, -0.3f, 1.58f, blue)
    box(p, -1.85f, 0f, 1.0f, 1.32f, brick)
    for (r in 0..3) for (k in 0..8) {
        val x = -1.7f + k * 0.19f + (r % 2) * 0.09f
        if (x < 0f) shape(p, blue, x - 0.06f to 0.25f + r * 0.28f, x to 0.34f + r * 0.28f, x + 0.06f to 0.25f + r * 0.28f, x to 0.16f + r * 0.28f)
    }
    // The portal: two towers and a deep arch, scaffold beams still sticking out.
    box(p, 0.05f, 0f, 1.9f, 2.35f, brick)
    pointedArch(p, dark, 0.98f, 0f, 0.55f, 2.0f)
    pointedArch(p, p.window, 0.98f, 0f, 0.2f, 0.7f)
    listOf(0.08f, 1.87f).forEach { x -> box(p, x - 0.17f, 0f, x + 0.17f, 2.5f, lerp(brick, dark, 0.35f)) }
    for (r in 0..4) listOf(0.3f, 1.62f).forEach { x -> line(p, p.color(0xFF6B4E30), x, 0.5f + r * 0.38f, x + 0.1f, 0.5f + r * 0.38f, 0.025f) }
}

// ---- East and South-East Asia ----

// Osaka: the castle, white and gold on its great stone base, among cherry trees.
internal fun DrawScope.osakaCastle(p: Pen) {
    val stone = p.color(0xFF9A958A)
    val white = p.white()
    val green = p.lit(0xFF4F8A78, 0xFF5A9A86)
    val gold = p.gold()
    shape(p, stone, -1.6f to 0f, 1.6f to 0f, 1.15f to 0.85f, -1.15f to 0.85f)
    for (r in 0..3) for (k in 0..8) line(p, p.color(0xFF77726A), -1.4f + r * 0.1f + k * 0.32f + (r % 2) * 0.14f, 0.15f + r * 0.2f, -1.2f + r * 0.1f + k * 0.3f + (r % 2) * 0.14f, 0.15f + r * 0.2f, 0.018f)
    var y = 0.85f
    listOf(Triple(1.05f, 0.42f, true), Triple(0.85f, 0.38f, false), Triple(0.66f, 0.34f, true), Triple(0.48f, 0.34f, false)).forEachIndexed { i, (half, h, gable) ->
        box(p, -half, y, half, y + h, if (i == 3) p.color(0xFF2C2A2C) else white)
        for (k in 0..4) box(p, -half * 0.8f + k * half * 0.4f - 0.04f, y + h * 0.3f, -half * 0.8f + k * half * 0.4f + 0.04f, y + h * 0.7f, p.window)
        if (i == 3) listOf(-0.25f, 0.25f).forEach { x -> oval(p, gold, x, y + h * 0.3f, 0.13f, 0.06f) }
        flaredRoof(p, green, half + 0.28f, y + h - 0.03f, half * 0.72f, y + h + 0.2f)
        if (gable) { shape(p, green, -0.38f to y + h - 0.02f, 0.38f to y + h - 0.02f, 0f to y + h + 0.3f); shape(p, white, -0.24f to y + h, 0.24f to y + h, 0f to y + h + 0.2f); circle(p, gold, 0f, y + h + 0.06f, 0.035f) }
        y += h + 0.17f
    }
    listOf(-1f, 1f).forEach { d -> curve(p, gold, 0.055f, d * 0.36f to y + 0.02f, d * 0.46f to y + 0.1f, d * 0.4f to y + 0.24f) }
    if (p.spec.band in org.mnweather.data.TempBand.COOL..org.mnweather.data.TempBand.MILD) {
        val blossom = p.color(0xFFF3B9CC)
        listOf(-1.9f, 1.95f).forEach { x ->
            line(p, p.color(0xFF5A4034), x, 0f, x, 0.5f, 0.09f)
            listOf(0f to 0.75f, -0.24f to 0.6f, 0.25f to 0.6f, -0.1f to 0.95f, 0.15f to 0.92f).forEach { (dx, dy) -> circle(p, blossom, x + dx, dy, 0.24f) }
        }
    }
}

// Kyoto: the Golden Pavilion on its mirror pond.
internal fun DrawScope.goldenPavilion(p: Pen) {
    val gold = p.lit(0xFFE3AE3A, 0xFFF2BE4C)
    val goldShade = p.lit(0xFFB98A28, 0xFFC4912E)
    val roof = p.color(0xFF6E5A48)
    val wood = p.color(0xFF6B4A33)
    val pine = p.color(0xFF35573F)
    listOf(-2.1f to 1.1f, -1.6f to 1.5f, 1.6f to 1.4f, 2.1f to 1.0f).forEach { (x, h) ->
        line(p, p.color(0xFF5A4232), x, 0f, x + 0.08f, h * 0.8f, 0.08f)
        listOf(0f to 1f, -0.28f to 0.72f, 0.3f to 0.68f).forEach { (dx, q) -> oval(p, pine, x + dx, h * q, 0.36f, 0.16f) }
    }
    water(p, 0xFF5A8A84)
    // Its reflection.
    drawRect(Brush.verticalGradient(listOf(gold.copy(alpha = 0.45f), Color.Transparent), p.gy, p.gy + p.s * 1.0f), p.at(-0.95f, 0f), Size(1.9f * p.s, 1.0f * p.s))
    box(p, -1.25f, -0.08f, 1.25f, 0.06f, p.color(0xFF8A8578))
    box(p, -0.98f, 0.06f, 0.98f, 0.52f, p.white())
    posts(p, wood, -0.98f, 0.98f, 8, 0.06f, 0.55f, 0.055f)
    box(p, -1.1f, 0.52f, 1.1f, 0.58f, wood)
    box(p, -0.95f, 0.66f, 0.95f, 1.08f, gold)
    posts(p, goldShade, -0.95f, 0.95f, 8, 0.66f, 1.08f, 0.045f)
    box(p, -1.12f, 0.58f, 1.12f, 0.66f, goldShade)
    box(p, -1.12f, 0.74f, 1.12f, 0.77f, goldShade)
    flaredRoof(p, roof, 1.38f, 1.05f, 0.62f, 1.36f)
    box(p, -0.56f, 1.34f, 0.56f, 1.74f, gold)
    listOf(-0.34f, 0f, 0.34f).forEach { x -> arch(p, p.window, x, 1.4f, 0.09f, 0.28f) }
    flaredRoof(p, roof, 0.95f, 1.7f, 0.04f, 2.15f)
    // The phoenix.
    curve(p, gold, 0.05f, 0f to 2.12f, 0.02f to 2.3f, 0.12f to 2.42f)
    shape(p, gold, 0f to 2.28f, -0.24f to 2.45f, -0.12f to 2.22f)
}

// Taipei: Taipei 101, eight flared sections stacked like bamboo.
internal fun DrawScope.taipei101(p: Pen) {
    listOf(-1.5f to 0.9f, -1.05f to 1.2f, 1.1f to 1.05f, 1.55f to 1.35f).forEachIndexed { i, (x, h) -> block(p, x - 0.22f, x + 0.22f, h, p.color(if (i % 2 == 0) 0xFFA9B0A8 else 0xFF8D9AA4), 61 + i) }
    val glass = p.color(0xFF5FA396)
    val light = p.color(0xFF8CC4B6)
    val dark = p.color(0xFF417A70)
    shape(p, glass, -0.62f to 0f, 0.62f to 0f, 0.4f to 0.95f, -0.4f to 0.95f)
    circle(p, p.gold(), 0f, 0.85f, 0.09f)
    var y = 0.95f
    for (k in 0..7) {
        shape(p, glass, -0.34f to y, 0.34f to y, 0.45f to y + 0.34f, -0.45f to y + 0.34f)
        shape(p, light, -0.34f to y, -0.12f to y, -0.15f to y + 0.34f, -0.45f to y + 0.34f)
        box(p, -0.47f, y + 0.3f, 0.47f, y + 0.345f, dark)
        for (j in 0..2) line(p, if (p.night) Color(0xFFFFD58A).copy(alpha = 0.75f) else dark.copy(alpha = 0.5f), -0.33f, y + 0.07f + j * 0.08f, 0.33f, y + 0.07f + j * 0.08f, 0.018f)
        y += 0.345f
    }
    box(p, -0.25f, y, 0.25f, y + 0.18f, glass)
    box(p, -0.16f, y + 0.18f, 0.16f, y + 0.34f, dark)
    shape(p, p.color(0xFFB8C6C4), -0.07f to y + 0.34f, 0.07f to y + 0.34f, 0f to y + 0.95f)
}

// Cambodia: Angkor Wat, five lotus-bud towers over its moat.
internal fun DrawScope.angkorWat(p: Pen) {
    val stone = p.lit(0xFFA3937C, 0xFFC09C6A)
    val dark = p.lit(0xFF7A6C5A, 0xFF8E7048)
    fun bud(x: Float, y: Float, r: Float, h: Float) {
        hump(p, stone, x - r to y, x - r * 1.05f to y + h * 0.4f, x - r * 0.55f to y + h * 0.8f, x to y + h * 1.08f, x + r * 0.55f to y + h * 0.8f, x + r * 1.05f to y + h * 0.4f, x + r to y)
        for (k in 1..6) { val q = k / 7f; val w = r * (1.02f - q * q * 0.85f); line(p, dark, x - w * 0.9f, y + h * q, x + w * 0.9f, y + h * q, 0.03f) }
    }
    bud(-0.95f, 1.0f, 0.24f, 0.85f)
    bud(0.95f, 1.0f, 0.24f, 0.85f)
    bud(-0.55f, 1.05f, 0.22f, 0.8f)
    bud(0.55f, 1.05f, 0.22f, 0.8f)
    shape(p, dark, -0.8f to 0.6f, 0.8f to 0.6f, 0.5f to 1.35f, -0.5f to 1.35f)
    bud(0f, 1.3f, 0.32f, 1.25f)
    box(p, -1.25f, 0.65f, 1.25f, 1.02f, stone)
    for (k in 0..10) box(p, -1.14f + k * 0.22f, 0.7f, -1.05f + k * 0.22f, 0.9f, p.window)
    box(p, -2.3f, 0.12f, 2.3f, 0.5f, stone)
    shape(p, dark, -2.35f to 0.5f, 2.35f to 0.5f, 2.2f to 0.64f, -2.2f to 0.64f)
    posts(p, dark, -2.2f, 2.2f, 23, 0.14f, 0.46f, 0.07f)
    shape(p, stone, -0.34f to 0f, 0.34f to 0f, 0.16f to 1.3f, -0.16f to 1.3f)
    for (k in 0..8) line(p, dark, -0.28f + k * 0.014f, 0.1f + k * 0.13f, 0.28f - k * 0.014f, 0.1f + k * 0.13f, 0.02f)
    water(p, 0xFF5F8A78, lights = listOf(-0.95f, 0f, 0.95f))
}

// Bangkok: Wat Arun, the Temple of Dawn, by the Chao Phraya.
internal fun DrawScope.watArun(p: Pen) {
    val pale = p.lit(0xFFE6DFCF, 0xFFF0D9A0)
    val shade = p.lit(0xFFC0B7A2, 0xFFC9A868)
    val colors = listOf(0xFFB5573F, 0xFF4F8A6E, 0xFF3F6FA8, 0xFFD0A040)
    fun prang(x: Float, w: Float, h: Float) {
        var y = 0.1f
        val steps = 7
        for (k in 0 until steps) {
            val half = w * (1 - k * 0.115f)
            box(p, x - half, y, x + half, y + h * 0.075f, if (k % 2 == 0) pale else shade)
            for (j in 0..5) box(p, x - half * 0.85f + j * half * 0.34f - half * 0.06f, y + h * 0.015f, x - half * 0.85f + j * half * 0.34f + half * 0.06f, y + h * 0.055f, p.color(colors[(j + k) % 4]))
            y += h * 0.075f
        }
        val r = w * 0.27f
        hump(p, pale, x - r to y, x - r * 1.0f to y + h * 0.22f, x - r * 0.55f to y + h * 0.4f, x to y + h * 0.5f, x + r * 0.55f to y + h * 0.4f, x + r * 1.0f to y + h * 0.22f, x + r to y)
        for (k in 1..6) line(p, shade, x - r * 0.8f, y + h * 0.055f * k, x + r * 0.8f, y + h * 0.055f * k, 0.022f)
        line(p, p.gold(), x, y + h * 0.42f, x, y + h * 0.56f, 0.045f)
    }
    if (p.night) glow(p, Color(0xFFFFC56B), 0f, 1.5f, 2.0f)
    prang(0f, 1.15f, 3.0f)
    prang(-1.5f, 0.5f, 1.45f)
    prang(1.5f, 0.5f, 1.45f)
    box(p, -2.3f, 0f, 2.3f, 0.12f, p.whiteShade())
    water(p, 0xFF6F8C80, lights = listOf(-1.5f, 0f, 1.5f))
    // A long-tail boat.
    shape(p, p.color(0xFF7A4A2A), -1.5f to -0.32f, 0.2f to -0.34f, 0.65f to -0.1f, 0.2f to -0.46f, -1.35f to -0.46f)
    shape(p, p.color(0xFF3F8A6E), -1.15f to -0.1f, -0.1f to -0.1f, -0.05f to -0.15f, -1.2f to -0.15f)
}

// Kuala Lumpur: the Petronas Towers and the bridge between them.
internal fun DrawScope.petronas(p: Pen) {
    block(p, -1.85f, -1.35f, 1.3f, p.color(0xFF8D9AA8), 71)
    block(p, 1.35f, 1.9f, 1.55f, p.color(0xFFA5AEB6), 74)
    val steel = p.lit(0xFFC2CCD6, 0xFFE2E4E0)
    val shade = p.lit(0xFF8D9BAA, 0xFFAEB2B2)
    listOf(-0.62f, 0.62f).forEach { x ->
        var y = 0f
        listOf(0.38f to 2.2f, 0.33f to 0.45f, 0.27f to 0.32f, 0.2f to 0.25f, 0.12f to 0.18f).forEach { (half, h) ->
            box(p, x - half, y, x + half, y + h, steel)
            box(p, x + half * 0.45f, y, x + half, y + h, shade)
            var r = y + 0.06f
            while (r < y + h - 0.03f) { line(p, if (p.night) Color(0xFFFFE3A8).copy(alpha = 0.8f) else p.color(0xFF6A7886).copy(alpha = 0.6f), x - half * 0.9f, r, x + half * 0.9f, r, 0.025f); r += 0.1f }
            y += h
        }
        cone(p, steel, x, y, 0.07f, 0.55f)
        circle(p, steel, x, y + 0.2f, 0.06f)
    }
    box(p, -0.28f, 1.3f, 0.28f, 1.42f, steel)
    line(p, shade, 0f, 1.3f, -0.26f, 0.85f, 0.035f)
    line(p, shade, 0f, 1.3f, 0.26f, 0.85f, 0.035f)
    box(p, -1.15f, 0f, 1.15f, 0.22f, shade)
}

// Singapore: Marina Bay Sands with its ship in the sky, and the Merlion.
internal fun DrawScope.marinaBay(p: Pen) {
    val glass = p.color(0xFF8AA9C0)
    val pale = p.lit(0xFFE6EAEC, 0xFFF0E6CC)
    listOf(-1.5f, -0.35f, 0.8f).forEachIndexed { i, x ->
        shape(p, glass, x - 0.34f to 0f, x + 0.34f to 0f, x + 0.24f to 2.3f, x - 0.18f to 2.3f)
        shape(p, pale, x + 0.12f to 0f, x + 0.34f to 0f, x + 0.24f to 2.3f, x + 0.14f to 2.3f)
        windowGrid(p, x - 0.24f, x + 0.12f, 0.1f, 2.2f, 3, 13, seed = 80 + i)
    }
    shape(p, pale, -2.05f to 2.42f, -1.85f to 2.28f, 1.2f to 2.28f, 1.75f to 2.45f, 1.75f to 2.5f, -2.05f to 2.5f)
    for (k in 0..8) oval(p, p.color(0xFF4F8A52), -1.6f + k * 0.33f, 2.55f, 0.12f, 0.08f)
    water(p, 0xFF4A86A0, lights = listOf(-1.5f, -0.35f, 0.8f))
    // The Merlion on its wave, spouting into the bay.
    val white = p.lit(0xFFF4F2EC, 0xFFF4EBD2)
    val line = p.color(0xFFA9A79E)
    hump(p, p.color(0xFF6FA8BC), 1.5f to -0.2f, 1.7f to 0.1f, 2.3f to 0.15f, 2.7f to -0.2f)
    hump(p, white, 1.85f to 0.05f, 1.75f to 0.5f, 1.9f to 0.95f, 2.15f to 1.35f, 2.45f to 1.1f, 2.5f to 0.5f, 2.7f to 0.25f, 2.6f to 0.05f)
    for (k in 0..2) curve(p, line, 0.02f, 1.85f + k * 0.15f to 0.55f, 1.95f + k * 0.15f to 0.45f, 2.05f + k * 0.15f to 0.55f)
    circle(p, white, 1.98f, 1.15f, 0.22f)
    circle(p, line, 1.9f, 1.2f, 0.03f)
    curve(p, p.color(0xFFD8F0FA), 0.08f, 1.8f to 1.05f, 1.35f to 1.0f, 1.15f to 0.3f, 1.1f to -0.3f)
}

// Java: Borobudur, terraces of carved stone under rings of bell-shaped stupas.
internal fun DrawScope.borobudur(p: Pen) {
    // Mount Merapi, smoking, on the horizon.
    shape(p, p.color(0xFF7D93A4), 0.3f to 0f, 1.5f to 2.0f, 1.72f to 2.0f, 3.1f to 0f)
    listOf(1.62f to 2.15f, 1.8f to 2.35f, 2.05f to 2.5f).forEachIndexed { i, (x, y) -> circle(p, Color.White.copy(alpha = if (p.night) 0.12f else 0.5f), x, y, 0.13f + i * 0.07f) }
    val stone = p.lit(0xFF9A958C, 0xFFB09A74)
    val dark = p.lit(0xFF6F6B64, 0xFF7C6A4C)
    var y = 0f
    listOf(2.05f, 1.8f, 1.56f, 1.33f, 1.1f).forEachIndexed { i, half ->
        box(p, -half, y, half, y + 0.24f, if (i % 2 == 0) stone else lerp(stone, dark, 0.25f))
        val n = (half * 9).toInt()
        for (k in 0 until n) arch(p, dark, -half + 0.12f + k * (2 * half - 0.24f) / (n - 1), y + 0.03f, 0.035f, 0.14f)
        for (k in 0 until n) box(p, -half + 0.08f + k * (2 * half - 0.2f) / (n - 1), y + 0.24f, -half + 0.14f + k * (2 * half - 0.2f) / (n - 1), y + 0.3f, stone)
        y += 0.24f
    }
    fun bell(x: Float, b: Float, r: Float) {
        hump(p, stone, x - r to b, x - r * 0.95f to b + r * 0.9f, x - r * 0.3f to b + r * 1.5f, x + r * 0.3f to b + r * 1.5f, x + r * 0.95f to b + r * 0.9f, x + r to b)
        for (j in -1..1) for (k in 0..1) circle(p, dark, x + j * r * 0.45f, b + r * (0.35f + k * 0.45f), r * 0.11f)
        line(p, stone, x, b + r * 1.3f, x, b + r * 2.1f, r * 0.25f)
    }
    for (k in 0..6) bell(-0.9f + k * 0.3f, 1.2f, 0.12f)
    for (k in 0..3) bell(-0.52f + k * 0.35f, 1.42f, 0.12f)
    hump(p, stone, -0.38f to 1.55f, -0.38f to 2.0f, -0.12f to 2.3f, 0.12f to 2.3f, 0.38f to 2.0f, 0.38f to 1.55f)
    shape(p, dark, -0.12f to 2.2f, 0.12f to 2.2f, 0f to 2.85f)
    shape(p, dark, -0.16f to 0f, 0.16f to 0f, 0.09f to 1.2f, -0.09f to 1.2f)
}

// Hanoi: the Turtle Tower on its island in Hoan Kiem Lake.
internal fun DrawScope.turtleTower(p: Pen) {
    water(p, 0xFF5B8C74, lights = listOf(0f))
    hump(p, lerp(landColors(p.spec).second, Color.Black, 0.12f), -1.6f to -0.1f, -1.2f to 0.18f, 0f to 0.25f, 1.2f to 0.18f, 1.6f to -0.1f)
    val wall = p.lit(0xFFC9BE9E, 0xFFF0CE82)
    val dark = p.lit(0xFF8F8568, 0xFFB08C4C)
    var y = 0.18f
    listOf(Triple(0.72f, 0.62f, 3), Triple(0.55f, 0.52f, 3), Triple(0.38f, 0.42f, 1)).forEach { (half, h, n) ->
        box(p, -half, y, half, y + h, wall)
        for (k in 0 until n) pointedArch(p, p.window, if (n == 1) 0f else -half * 0.6f + k * half * 0.6f, y + 0.06f, half * 0.2f, h * 0.7f)
        box(p, -half - 0.05f, y + h - 0.06f, half + 0.05f, y + h, dark)
        y += h
    }
    flaredRoof(p, dark, 0.52f, y, 0.16f, y + 0.26f)
    circle(p, dark, 0f, y + 0.32f, 0.06f)
    // Willows, and the red Huc bridge.
    listOf(-1.3f, 1.25f).forEach { x ->
        line(p, p.color(0xFF5A4634), x, 0.12f, x, 0.9f, 0.07f)
        for (k in -3..3) curve(p, p.color(0xFF5E9A50), 0.06f, x to 1.0f, x + k * 0.13f to 1.1f, x + k * 0.16f to 0.35f)
    }
    val red = p.lit(0xFFC4382A, 0xFFE0503C)
    curve(p, red, 0.07f, 1.9f to 0.05f, 2.9f to 0.55f, 4.0f to 0.05f)
    curve(p, red, 0.035f, 1.9f to 0.25f, 2.9f to 0.75f, 4.0f to 0.25f)
    for (k in 0..8) { val x = 1.95f + k * 0.25f; val b = 0.3f - (x - 2.95f) * (x - 2.95f) * 0.25f; line(p, red, x, -0.15f, x, b + 0.2f, 0.03f) }
}

// ---- South, Central and West Asia ----

// Agra: the Taj Mahal.
internal fun DrawScope.tajMahal(p: Pen) {
    val marble = p.lit(0xFFF6F1E8, 0xFFE2DACB)
    val shade = p.lit(0xFFDAD2C4, 0xFFBCB2A0)
    val deep = p.lit(0xFFB0A898, 0xFF8E8472)
    listOf(-1.95f, 1.95f).forEach { x ->
        shape(p, marble, x - 0.1f to 0.2f, x + 0.1f to 0.2f, x + 0.07f to 2.1f, x - 0.07f to 2.1f)
        listOf(0.8f, 1.4f, 2.05f).forEach { y -> box(p, x - 0.13f, y, x + 0.13f, y + 0.05f, shade) }
        onion(p, marble, x, 2.12f, 0.12f)
    }
    box(p, -2.2f, 0f, 2.2f, 0.22f, shade)
    box(p, -2.25f, 0.19f, 2.25f, 0.24f, marble)
    // The great dome on its drum, and four smaller ones.
    listOf(-0.68f, 0.68f).forEach { x ->
        posts(p, marble, x - 0.17f, x + 0.17f, 4, 1.28f, 1.5f, 0.04f)
        box(p, x - 0.22f, 1.48f, x + 0.22f, 1.54f, shade)
        onion(p, marble, x, 1.54f, 0.19f)
    }
    box(p, -0.42f, 1.28f, 0.42f, 1.62f, marble)
    hump(p, marble, -0.42f to 1.6f, -0.62f to 2.0f, -0.48f to 2.45f, 0f to 2.95f, 0.48f to 2.45f, 0.62f to 2.0f, 0.42f to 1.6f)
    hump(p, shade, 0.2f to 1.6f, 0.42f to 2.0f, 0.32f to 2.4f, 0.0f to 2.85f, 0.48f to 2.45f, 0.62f to 2.0f, 0.42f to 1.6f)
    line(p, p.gold(), 0f, 2.75f, 0f, 3.12f, 0.045f)
    box(p, -1.12f, 0.22f, 1.12f, 1.28f, marble)
    box(p, -0.45f, 0.22f, 0.45f, 1.42f, marble)
    box(p, -0.45f, 1.36f, 0.45f, 1.42f, shade)
    pointedArch(p, deep, 0f, 0.24f, 0.33f, 1.0f)
    pointedArch(p, p.window, 0f, 0.24f, 0.14f, 0.5f)
    listOf(-0.82f, 0.82f).forEach { x -> listOf(0.28f, 0.8f).forEach { y -> pointedArch(p, deep, x, y, 0.15f, 0.42f) } }
    listOf(-1.12f, -0.47f, 0.47f, 1.12f).forEach { x -> line(p, shade, x, 0.25f, x, 1.45f, 0.035f) }
}

// Kathmandu: Boudhanath, the great stupa with the Buddha's eyes and its prayer flags.
internal fun DrawScope.boudhanath(p: Pen) {
    val white = p.white()
    val shade = p.whiteShade()
    val gold = p.gold()
    listOf(2.2f, 1.9f, 1.6f).forEachIndexed { i, half -> box(p, -half, i * 0.16f, half, (i + 1) * 0.16f, if (i % 2 == 0) shade else white) }
    for (k in 0..14) arch(p, p.color(0xFF8C6A4A), -2.05f + k * 0.293f, 0.02f, 0.05f, 0.12f)
    dome(p, white, 0f, 0.48f, 1.35f, 1.05f)
    // Saffron petals thrown over the dome.
    for (k in -2..2) drawArc(p.color(0xFFE0A03A).copy(alpha = 0.7f), 200f, 140f, false, p.at(k * 0.46f - 0.25f, 1.05f), Size(0.5f * p.s, 0.45f * p.s), style = Stroke(0.06f * p.s))
    box(p, -0.33f, 1.45f, 0.33f, 1.95f, gold)
    listOf(-0.15f, 0.15f).forEach { x ->
        oval(p, white, x, 1.74f, 0.11f, 0.06f)
        circle(p, p.color(0xFF2A3F70), x, 1.74f, 0.045f)
        curve(p, p.color(0xFF2A3550), 0.035f, x - 0.13f to 1.82f, x to 1.89f, x + 0.13f to 1.82f)
    }
    curve(p, p.color(0xFF2A3550), 0.03f, 0f to 1.68f, 0.05f to 1.6f, 0f to 1.54f)
    box(p, -0.4f, 1.93f, 0.4f, 2.0f, p.color(0xFFA8382C))
    for (k in 0..8) { val half = 0.31f - k * 0.028f; box(p, -half, 2.0f + k * 0.085f, half, 2.07f + k * 0.085f, gold) }
    box(p, -0.17f, 2.77f, 0.17f, 2.83f, p.color(0xFFA8382C))
    cone(p, gold, 0f, 2.83f, 0.09f, 0.3f)
    val flags = listOf(0xFF2F6FC0, 0xFFF4F4F0, 0xFFC8382C, 0xFF3F9A58, 0xFFE8C03A)
    listOf(-2.2f, -1.2f, 1.2f, 2.2f).forEach { end ->
        for (k in 1..13) {
            val f = k / 14f
            val x = end * f
            val y = 2.75f + (0.25f - 2.75f) * f - 0.5f * f * (1 - f) * 1.4f
            box(p, x - 0.045f, y - 0.1f, x + 0.045f, y, p.color(flags[k % 5]))
        }
        curve(p, p.color(0xFF6B6B6B), 0.012f, 0f to 2.75f, end / 2 to 1.15f, end to 0.25f)
    }
}

// Samarkand: the Registan's three madrasas, faced with tiles.
internal fun DrawScope.registan(p: Pen) {
    val sand = p.lit(0xFFDDBE8C, 0xFFE0B878)
    val dark = p.lit(0xFFB6935F, 0xFFB08C50)
    val blue = p.lit(0xFF2F7FB0, 0xFF3C94C8)
    val turquoise = p.lit(0xFF35A8B4, 0xFF42BCC8)
    fun portal(x: Float, half: Float, h: Float) {
        box(p, x - half, 0f, x + half, h, blue)
        box(p, x - half * 0.9f, 0f, x + half * 0.9f, h * 0.95f, sand)
        for (k in 0..6) for (r in 0..1) { val cx = x - half * 0.75f + k * half * 0.25f; val cy = h * (0.82f + r * 0.07f); shape(p, if ((k + r) % 2 == 0) blue else turquoise, cx - 0.04f to cy, cx to cy + 0.04f, cx + 0.04f to cy, cx to cy - 0.04f) }
        pointedArch(p, blue, x, 0f, half * 0.66f, h * 0.78f)
        pointedArch(p, dark, x, 0f, half * 0.56f, h * 0.7f)
        pointedArch(p, p.window, x, 0f, half * 0.2f, h * 0.3f)
    }
    fun ribbed(x: Float, y: Float, r: Float) {
        box(p, x - r * 0.8f, y - 0.25f, x + r * 0.8f, y + 0.02f, blue)
        dome(p, turquoise, x, y, r, r * 1.3f)
        for (k in -2..2) curve(p, lerp(turquoise, Color.Black, 0.2f), 0.025f, x + k * r * 0.35f to y, x + k * r * 0.36f to y + r * 0.8f, x to y + r * 1.27f)
    }
    // In the middle, set back: Tilya-Kori with its dome.
    ribbed(-0.5f, 1.2f, 0.34f)
    box(p, -0.95f, 0f, 0.95f, 0.85f, sand)
    for (k in 0..1) listOf(-0.72f, 0.72f).forEach { x -> pointedArch(p, dark, x, 0.08f + k * 0.38f, 0.1f, 0.3f) }
    portal(0.05f, 0.42f, 1.3f)
    // Ulugh Beg on the left and Sher-Dor on the right, facing each other.
    listOf(-1f, 1f).forEach { d ->
        ribbed(d * 1.15f, 1.3f, 0.22f)
        box(p, d * 1.6f - 0.72f, 0f, d * 1.6f + 0.72f, 1.05f, sand)
        portal(d * 1.6f, 0.5f, 1.75f)
        listOf(d * 2.35f, d * 0.95f).forEach { x ->
            shape(p, sand, x - 0.12f to 0f, x + 0.12f to 0f, x + 0.09f to 2.0f, x - 0.09f to 2.0f)
            for (k in 0..6) line(p, blue, x - 0.1f, 0.2f + k * 0.27f, x + 0.1f, 0.36f + k * 0.27f, 0.03f)
            box(p, x - 0.14f, 1.95f, x + 0.14f, 2.06f, turquoise)
        }
    }
}

// Tehran: the Azadi Tower in front of snowy Alborz.
internal fun DrawScope.azadiTower(p: Pen) {
    val marble = p.lit(0xFFF0ECE2, 0xFFE6DCC6)
    val shade = p.lit(0xFFC9C3B6, 0xFFB5AA92)
    val blue = p.lit(0xFF3A8FB0, 0xFF46A4C8)
    hump(p, marble, -1.35f to 0f, -0.75f to 0.45f, -0.5f to 1.2f, -0.46f to 2.3f, -0.46f to 2.5f, 0.46f to 2.5f, 0.46f to 2.3f, 0.5f to 1.2f, 0.75f to 0.45f, 1.35f to 0f)
    box(p, -0.47f, 2.2f, 0.47f, 2.55f, marble)
    hump(p, shade, 0.2f to 0f, 0.3f to 1.0f, 0.26f to 2.5f, 0.46f to 2.5f, 0.5f to 1.2f, 0.75f to 0.45f, 1.35f to 0f)
    pointedArch(p, shade, 0f, 0f, 0.55f, 1.35f)
    pointedArch(p, p.color(0xFF6E675A), 0f, 0f, 0.44f, 1.15f)
    for (k in 0..3) for (j in 0..k) { val x = (j - k / 2f) * 0.18f; val y = 2.02f - k * 0.17f; shape(p, blue, x - 0.07f to y, x to y + 0.08f, x + 0.07f to y, x to y - 0.08f) }
    for (k in 0..2) box(p, -0.36f + k * 0.28f, 2.28f, -0.2f + k * 0.28f, 2.44f, p.window)
    for (k in 0..3) box(p, -0.45f + k * 0.26f, 2.55f, -0.33f + k * 0.26f, 2.66f, marble)
}

// Baku: the Flame Towers, which burn on their glass at night.
internal fun DrawScope.flameTowers(p: Pen) {
    hump(p, lerp(landColors(p.spec).second, Color.Black, 0.1f), -2.7f to -0.04f, -1.5f to 0.6f, 0f to 0.75f, 1.5f to 0.6f, 2.7f to -0.04f)
    for (k in 0..7) { val x = -2.1f + k * 0.55f; box(p, x, 0f, x + 0.42f, 0.35f + (k % 3) * 0.1f, p.color(0xFFD9C49A)); for (j in 0..2) box(p, x + 0.06f + j * 0.12f, 0.14f, x + 0.12f + j * 0.12f, 0.26f, p.window) }
    val glass = p.color(0xFF6C9CC4)
    fun flame(x: Float, w: Float, h: Float, d: Float) {
        val path = smooth(p, listOf(x - w to 0.45f, x - w * 1.15f to 0.45f + h * 0.4f, x - w * 0.4f to 0.45f + h * 0.8f, x + d * w * 0.5f to 0.45f + h * 1.12f, x + w * 0.75f to 0.45f + h * 0.65f, x + w * 1.05f to 0.45f + h * 0.3f, x + w * 0.9f to 0.45f)).apply { close() }
        if (p.night) drawPath(path, Brush.verticalGradient(listOf(Color(0xFFFFD65A), Color(0xFFFF8A2A), Color(0xFFD8341E)), p.at(0f, 0.45f + h).y, p.at(0f, 0.45f).y))
        else drawPath(path, Brush.horizontalGradient(listOf(lerp(glass, Color.White, 0.35f), glass, lerp(glass, Color.Black, 0.2f)), p.at(x - w, 0f).x, p.at(x + w, 0f).x))
        clipPath(path) { for (k in 0..16) line(p, Color.White.copy(alpha = 0.2f), x - 1f, 0.5f + k * 0.16f, x + 1f, 0.5f + k * 0.16f, 0.015f) }
    }
    if (p.night) glow(p, Color(0xFFFF8A2A), 0f, 1.8f, 2.2f)
    flame(0.05f, 0.42f, 2.6f, -1f)
    flame(-1.0f, 0.4f, 2.15f, 1f)
    flame(1.05f, 0.4f, 2.3f, -1f)
}

// Riyadh: the Kingdom Centre, with the opening and bridge at its top.
internal fun DrawScope.kingdomCentre(p: Pen) {
    listOf(-1.75f to 0.9f, -1.25f to 1.3f, 1.25f to 1.1f, 1.75f to 0.8f).forEachIndexed { i, (x, h) -> block(p, x - 0.24f, x + 0.24f, h, p.color(if (i % 2 == 0) 0xFFD8C6A2 else 0xFFBFAE8E), 91 + i) }
    val glass = p.color(0xFF6F96B4)
    val body = smooth(p, listOf(-0.62f to 0f, -0.66f to 1.6f, -0.52f to 3.0f, -0.42f to 3.75f, -0.3f to 3.4f, 0f to 1.75f, 0.3f to 3.4f, 0.42f to 3.75f, 0.52f to 3.0f, 0.66f to 1.6f, 0.62f to 0f)).apply { close() }
    drawPath(body, Brush.horizontalGradient(listOf(lerp(glass, Color.White, 0.3f), glass, lerp(glass, Color.Black, 0.25f)), p.at(-0.65f, 0f).x, p.at(0.65f, 0f).x))
    clipPath(body) { for (k in 0..20) line(p, if (p.night && k % 3 != 0) Color(0xFFFFD58A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.18f), -0.8f, 0.15f + k * 0.17f, 0.8f, 0.15f + k * 0.17f, 0.03f) }
    box(p, -0.42f, 3.3f, 0.42f, 3.42f, p.lit(0xFFDDE5EA, 0xFF9FD0F8))
    if (p.night) glow(p, Color(0xFF7F8CF8), 0f, 3.0f, 0.7f)
    box(p, -1.0f, 0f, 1.0f, 0.24f, p.lit(0xFFE0D3BA, 0xFFE0CDA2))
}

// Petra: the Treasury, carved into a rose-red cliff.
internal fun DrawScope.petra(p: Pen) {
    val rock = p.color(0xFFC47A58)
    val cliff = pathOf(p, listOf(-3.9f to 0f, -3.3f to 1.2f, -2.8f to 1.9f, -2.2f to 2.9f, -1.4f to 3.2f, -0.4f to 3.0f, 0.5f to 3.3f, 1.5f to 3.1f, 2.4f to 2.6f, 2.9f to 1.5f, 3.6f to 0.8f, 4.4f to 0f))
    strata(p, cliff, listOf(0f to rock, 0.9f to p.color(0xFFD08C68), 1.6f to rock, 2.3f to p.color(0xFFB86A4C), 2.8f to p.color(0xFFD9A07E)))
    val dark = p.color(0xFF7E4632)
    val face = p.lit(0xFFE5A684, 0xFFF0AE78)
    val shade = p.lit(0xFFB97656, 0xFFB87448)
    box(p, -1.2f, 0f, 1.2f, 2.75f, dark)
    // Lower storey: six columns and a pediment.
    box(p, -1.05f, 0f, 1.05f, 1.35f, shade)
    box(p, -0.2f, 0.1f, 0.2f, 0.9f, p.lit(0xFF4A2A20, 0xFFFFC56B))
    posts(p, face, -0.95f, 0.95f, 6, 0.08f, 1.15f, 0.13f)
    box(p, -1.1f, 1.13f, 1.1f, 1.27f, face)
    shape(p, face, -0.6f to 1.27f, 0.6f to 1.27f, 0f to 1.5f)
    box(p, -1.1f, 0f, 1.1f, 0.08f, face)
    // Upper storey: a round tholos between two half-pediments, and the urn.
    box(p, -1.05f, 1.45f, 1.05f, 2.3f, shade)
    listOf(-0.9f, -0.5f, 0.5f, 0.9f).forEach { x -> box(p, x - 0.065f, 1.48f, x + 0.065f, 2.12f, face) }
    listOf(-1f, 1f).forEach { d -> box(p, minOf(d * 0.42f, d * 1.02f), 2.1f, maxOf(d * 0.42f, d * 1.02f), 2.2f, face); shape(p, face, d * 1.02f to 2.2f, d * 0.42f to 2.2f, d * 0.42f to 2.45f) }
    box(p, -0.27f, 1.48f, 0.27f, 2.15f, lerp(face, shade, 0.5f))
    listOf(-0.24f, 0f, 0.24f).forEach { x -> box(p, x - 0.05f, 1.48f, x + 0.05f, 2.12f, face) }
    box(p, -0.33f, 2.1f, 0.33f, 2.2f, face)
    cone(p, face, 0f, 2.2f, 0.32f, 0.35f)
    oval(p, face, 0f, 2.62f, 0.09f, 0.12f)
}
