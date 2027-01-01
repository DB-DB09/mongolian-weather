package org.mnweather.ui.scene

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import org.mnweather.data.Condition
import org.mnweather.data.Landmark
import org.mnweather.data.TempBand
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class SceneSpec(
    val condition: Condition,
    val band: TempBand,
    val isDay: Boolean,
    /** The building in front: a city's landmark, the country's, or the ger. */
    val landmark: Landmark = Landmark.GER,
    /** Where the building stands, as a fraction of the width; widgets move it clear of their text. */
    val buildingX: Float = 0.27f,
    /** False for a plain landscape, where text covers the whole picture. */
    val showBuilding: Boolean = true,
    /** Where the sun or moon stands, as a fraction of the width; widgets move it clear of their text. */
    val sunX: Float = 0.76f,
)

/**
 * The weather picture, drawn in code: a steppe whose ground follows the temperature
 * band, under a sky that follows the condition and time of day, with a ger or the
 * place's landmark standing on it.
 * Set [animated] to false for a still frame.
 */
@Composable
fun WeatherScene(spec: SceneSpec, modifier: Modifier = Modifier, animated: Boolean = true) {
    if (animated) {
        val transition = rememberInfiniteTransition(label = "scene")
        val t by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(LOOP_MILLIS, easing = LinearEasing), RepeatMode.Restart),
            label = "scene-time",
        )
        // Read only inside the draw lambda, so animating never recomposes.
        Canvas(modifier) { drawScene(spec, t) }
    } else {
        Canvas(modifier) { drawScene(spec, 0.2f) }
    }
}

private const val LOOP_MILLIS = 24_000

private val OpenSky = setOf(Condition.CLEAR, Condition.PARTLY_CLOUDY, Condition.WIND, Condition.HAZE)

/** Cloud or precipitation covers the sky: no sun, moon or stars, and the land greys a little. */
internal val Condition.isOvercast: Boolean
    get() = this !in OpenSky

private val Condition.isSnowy: Boolean
    get() = this == Condition.SNOW || this == Condition.HEAVY_SNOW

fun DrawScope.drawScene(spec: SceneSpec, t: Float) {
    drawSky(spec)
    if (!spec.isDay && !spec.condition.isOvercast) drawStars(t)
    if (!spec.condition.isOvercast) {
        if (spec.isDay) drawSun(spec, t) else drawMoon(spec)
    }
    drawCityGlow(spec)
    drawClouds(spec, t)
    if (spec.condition == Condition.THUNDERSTORM) drawLightning(t)
    drawMountains(spec)
    val (far, near, ground) = landColors(spec)
    drawHill(FarHill, far)
    drawFarLayer(spec, t)
    drawHill(NearHill, near)
    drawMidLayer(spec, t)
    drawHill(Ground, ground)
    drawGroundDetail(spec)
    if (spec.showBuilding) {
        if (spec.landmark == Landmark.GER) drawGer(spec, t) else drawLandmark(spec, t)
    }
    drawForeground(spec, t)
    drawBirds(spec, t)
    drawPrecipitation(spec, t)
    if (spec.band == TempBand.EXTREME_COLD && !spec.condition.isOvercast) drawDiamondDust(t)
    if (spec.condition == Condition.WIND) drawWindLines(t)
    if (spec.condition == Condition.FOG || spec.condition == Condition.HAZE) drawMist(spec)
}

private fun DrawScope.drawSky(spec: SceneSpec) {
    val day = when (spec.condition) {
        Condition.THUNDERSTORM -> listOf(0xFF262C38, 0xFF3C4552, 0xFF636C7B)
        Condition.RAIN, Condition.HEAVY_RAIN, Condition.DRIZZLE, Condition.HAIL, Condition.SLEET ->
            listOf(0xFF3A4859, 0xFF566679, 0xFF8291A3)
        Condition.SNOW, Condition.HEAVY_SNOW -> listOf(0xFF5A6C85, 0xFF8497AE, 0xFFC6D2DF)
        Condition.CLOUDY -> listOf(0xFF4C5B6E, 0xFF71808F, 0xFFA2ADB9)
        Condition.FOG -> listOf(0xFF6C7782, 0xFF96A0A9, 0xFFC8CDD1)
        Condition.HAZE -> listOf(0xFF76705F, 0xFFA49B83, 0xFFD4C7A6)
        else -> when (spec.band) {
            TempBand.EXTREME_COLD -> listOf(0xFF3C6EA8, 0xFF85AAD2, 0xFFDDE9F3)
            TempBand.FREEZING, TempBand.COLD -> listOf(0xFF2F6AB2, 0xFF72A5DA, 0xFFC6DEF1)
            TempBand.HOT -> listOf(0xFF2A69BA, 0xFF72AEDF, 0xFFF4D9A3)
            else -> listOf(0xFF1F62C2, 0xFF559CE8, 0xFFB5DCF6)
        }
    }
    val night = if (spec.condition.isOvercast) {
        listOf(0xFF10141B, 0xFF222833, 0xFF363E4C)
    } else {
        listOf(0xFF070B1E, 0xFF14213F, 0xFF2B3C63)
    }
    val colors = (if (spec.isDay) day else night).map { Color(it) }
    drawRect(Brush.verticalGradient(colors, endY = size.height * 0.8f))
}

private fun DrawScope.drawStars(t: Float) {
    for (i in 0 until 48) {
        val x = fract(i * 0.6180339f) * size.width
        val y = fract(i * 0.7548776f) * size.height * 0.62f
        val twinkle = 0.45f + 0.55f * (0.5f + 0.5f * sin(2 * PI.toFloat() * (t * 6 + i * 0.37f)))
        drawCircle(Color.White.copy(alpha = twinkle), radius = 0.8f + (i % 3) * 0.5f, center = Offset(x, y))
    }
}

private fun DrawScope.sunCenter(spec: SceneSpec) = Offset(size.width * spec.sunX, size.height * 0.24f)

private fun DrawScope.sceneUnit() = min(size.width, size.height)

private fun DrawScope.drawSun(spec: SceneSpec, t: Float) {
    val band = spec.band
    val c = sunCenter(spec)
    val hot = band == TempBand.HOT || band == TempBand.WARM
    val r = sceneUnit() * if (band == TempBand.HOT) 0.13f else 0.1f
    val core = when (band) {
        TempBand.EXTREME_COLD, TempBand.FREEZING -> Color(0xFFFFF6DC)
        TempBand.HOT -> Color(0xFFFFC23F)
        else -> Color(0xFFFFDE70)
    }
    drawCircle(
        Brush.radialGradient(listOf(core.copy(alpha = 0.55f), Color.Transparent), c, r * 3.2f),
        radius = r * 3.2f,
        center = c,
    )
    if (hot) {
        for (i in 0 until 12) {
            val a = 2 * PI.toFloat() * (i / 12f + t)
            val dir = Offset(cos(a), sin(a))
            drawLine(core.copy(alpha = 0.7f), c + dir * (r * 1.25f), c + dir * (r * 1.65f), r * 0.12f, StrokeCap.Round)
        }
    }
    drawCircle(core, r, c)
    if (band == TempBand.EXTREME_COLD) {
        // A 22° halo with sun dogs, the optics of ice crystals in very cold air.
        val halo = r * 2.5f
        drawCircle(Color.White.copy(alpha = 0.5f), halo, c, style = Stroke(r * 0.1f))
        listOf(-1f, 1f).forEach { side ->
            val dog = c + Offset(side * halo, 0f)
            drawCircle(Color.White.copy(alpha = 0.8f), r * 0.2f, dog)
        }
    }
}

private fun DrawScope.drawMoon(spec: SceneSpec) {
    val c = sunCenter(spec)
    val r = sceneUnit() * 0.085f
    drawCircle(
        Brush.radialGradient(listOf(Color(0x40DDE6FF), Color.Transparent), c, r * 3f),
        radius = r * 3f,
        center = c,
    )
    val disc = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, r)) }
    val shadowCenter = c + Offset(-r * 0.45f, -r * 0.15f)
    val shadow = Path().apply { addOval(androidx.compose.ui.geometry.Rect(shadowCenter, r * 0.92f)) }
    drawPath(Path.combine(PathOperation.Difference, disc, shadow), Color(0xFFF0F2FF))
}

private fun DrawScope.drawClouds(spec: SceneSpec, t: Float) {
    val count = when (spec.condition) {
        Condition.CLEAR, Condition.HAZE, Condition.WIND -> 0
        Condition.PARTLY_CLOUDY -> 3
        Condition.FOG -> 2
        else -> 6
    }
    val base = when {
        !spec.isDay -> Color(0xFF4A5468)
        spec.condition == Condition.THUNDERSTORM -> Color(0xFF4D5664)
        spec.condition.isOvercast && spec.condition != Condition.CLOUDY -> Color(0xFFA4AFBC)
        spec.condition == Condition.CLOUDY -> Color(0xFFC9D0D8)
        else -> Color(0xFFFAFBFD)
    }
    val unit = sceneUnit()
    for (i in 0 until count) {
        val drift = fract(i * 0.381f + t * (1 + i % 2))
        val x = (drift * 1.5f - 0.25f) * size.width
        val y = size.height * (0.1f + 0.075f * ((i * 3) % 6))
        val scale = unit * (0.08f + 0.02f * (i % 3))
        drawCloud(Offset(x, y), scale, base)
    }
}

private fun DrawScope.drawCloud(c: Offset, s: Float, color: Color) {
    drawCircle(color, s, c)
    drawCircle(color, s * 0.72f, c + Offset(-s * 1.05f, s * 0.22f))
    drawCircle(color, s * 0.82f, c + Offset(s * 1.05f, s * 0.14f))
    drawRoundRect(
        color,
        topLeft = c + Offset(-s * 1.7f, s * 0.1f),
        size = Size(s * 3.5f, s * 0.82f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.4f),
    )
}

private fun DrawScope.drawLightning(t: Float) {
    val phase = fract(t * 8)
    if (phase > 0.06f) return
    drawRect(Color.White.copy(alpha = 0.18f))
    val x = size.width * 0.42f
    val y = size.height * 0.22f
    val s = sceneUnit() * 0.09f
    val bolt = Path().apply {
        moveTo(x, y)
        lineTo(x - s * 0.8f, y + s * 1.6f)
        lineTo(x - s * 0.1f, y + s * 1.5f)
        lineTo(x - s * 0.7f, y + s * 3.1f)
        lineTo(x + s * 0.8f, y + s * 1.1f)
        lineTo(x + s * 0.05f, y + s * 1.2f)
        close()
    }
    drawPath(bolt, Color(0xFFFFEE9C))
}

/** Far hill, near hill, then ground, with colors following the season's temperature. */
internal fun landColors(spec: SceneSpec): Triple<Color, Color, Color> {
    // Falling snow means settled snow, even when the air is just above freezing.
    val band = if (spec.condition.isSnowy && spec.band > TempBand.FREEZING) TempBand.FREEZING else spec.band
    val ground = when (band) {
        TempBand.EXTREME_COLD -> Triple(0xFFB9CCE0, 0xFFD5E2EF, 0xFFEFF5FA)
        TempBand.FREEZING -> Triple(0xFFA6B8CC, 0xFFCEDAE6, 0xFFEAEFF5)
        TempBand.COLD -> Triple(0xFF9BA3A4, 0xFFC0C5BF, 0xFFD9DAD0)
        TempBand.COOL -> Triple(0xFF8C8461, 0xFFB09F66, 0xFFC4B276)
        TempBand.MILD -> Triple(0xFF6B8C62, 0xFF7FA35A, 0xFF97B866)
        TempBand.WARM -> Triple(0xFF4E7F52, 0xFF62983F, 0xFF7DB04B)
        TempBand.HOT -> Triple(0xFFA9935C, 0xFFC7A958, 0xFFDBBD68)
    }
    val day = when {
        spec.landmark == Landmark.PENGUINS -> Triple(0xFFA6BCD4, 0xFFC4D6E8, 0xFFE6F0F8)
        spec.landmark in onSand && band > TempBand.FREEZING -> Triple(0xFFB59468, 0xFFCBA878, 0xFFDDBD8C)
        else -> ground
    }
    fun shade(c: Long): Color {
        var color = Color(c)
        if (spec.condition.isOvercast) color = lerp(color, Color(0xFF6B7380), 0.25f)
        if (!spec.isDay) color = lerp(color, Color(0xFF0B1226), 0.68f)
        return color
    }
    return Triple(shade(day.first), shade(day.second), shade(day.third))
}

private fun DrawScope.drawHill(hill: Hill, color: Color) {
    val path = Path().apply {
        moveTo(0f, size.height)
        val steps = 40
        for (i in 0..steps) {
            val x = i / steps.toFloat() * size.width
            // Height follows the narrower side, so tall screens don't get steep spikes.
            lineTo(x, hillY(hill, x))
        }
        lineTo(size.width, size.height)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawGer(spec: SceneSpec, t: Float) {
    val s = sceneUnit() * 0.105f
    val cx = size.width * spec.buildingX
    val groundY = size.height * 0.86f
    val dim = !spec.isDay
    val felt = if (dim) Color(0xFF8A90A0) else Color(0xFFF5F1E6)
    val roof = if (dim) Color(0xFF9CA2B2) else Color(0xFFFFFCF4)
    val band = if (dim) Color(0xFF3F4656) else Color(0xFF9A7B5B)
    val door = if (dim) Color(0xFFFFC56B) else Color(0xFFD9472B)

    if (spec.band <= TempBand.COOL) {
        // Stove smoke: gers are heated whenever it's cold outside.
        for (i in 0 until 9) {
            val rise = fract(t * 6 + i / 9f)
            val p = Offset(cx + s * 0.18f + sin(rise * 5f) * s * 0.12f + rise * s * 0.5f, groundY - s * (1.35f + rise * 1.7f))
            drawCircle(Color.White.copy(alpha = 0.26f * (1 - rise)), s * (0.08f + rise * 0.22f), p)
        }
        drawRect(Color(0xFF55555C), Offset(cx + s * 0.13f, groundY - s * 1.4f), Size(s * 0.1f, s * 0.42f))
    }

    // Round walls that bulge outward, under a low dome with a crown ring on top.
    val walls = Path().apply {
        moveTo(cx - s, groundY - s * 0.56f)
        quadraticTo(cx - s * 1.14f, groundY - s * 0.26f, cx - s, groundY)
        quadraticTo(cx, groundY + s * 0.1f, cx + s, groundY)
        quadraticTo(cx + s * 1.14f, groundY - s * 0.26f, cx + s, groundY - s * 0.56f)
        close()
    }
    drawPath(walls, felt)
    val dome = Path().apply {
        moveTo(cx - s * 1.06f, groundY - s * 0.54f)
        quadraticTo(cx - s * 0.62f, groundY - s * 0.98f, cx - s * 0.2f, groundY - s * 1.08f)
        lineTo(cx + s * 0.2f, groundY - s * 1.08f)
        quadraticTo(cx + s * 0.62f, groundY - s * 0.98f, cx + s * 1.06f, groundY - s * 0.54f)
        quadraticTo(cx, groundY - s * 0.42f, cx - s * 1.06f, groundY - s * 0.54f)
        close()
    }
    drawPath(dome, roof)
    drawOval(band, Offset(cx - s * 0.2f, groundY - s * 1.14f), Size(s * 0.4f, s * 0.12f))
    // Rope bands that curve with the round wall.
    listOf(0.38f, 0.14f).forEach { h ->
        val rope = Path().apply {
            moveTo(cx - s * 1.06f, groundY - s * h)
            quadraticTo(cx, groundY - s * (h - 0.11f), cx + s * 1.06f, groundY - s * h)
        }
        drawPath(rope, band, style = Stroke(s * 0.035f))
    }
    drawRoundRect(
        door,
        Offset(cx - s * 0.16f, groundY - s * 0.44f),
        Size(s * 0.32f, s * 0.48f),
        androidx.compose.ui.geometry.CornerRadius(s * 0.03f),
    )
    // A solar panel leaning on its stand and a satellite dish, as by most herders' gers today.
    val frame = if (dim) Color(0xFF3A404C) else Color(0xFF6B6F76)
    val panel = Path().apply {
        moveTo(cx + s * 1.25f, groundY)
        lineTo(cx + s * 1.42f, groundY - s * 0.5f)
        lineTo(cx + s * 1.88f, groundY - s * 0.5f)
        lineTo(cx + s * 1.72f, groundY)
        close()
    }
    drawLine(frame, Offset(cx + s * 1.8f, groundY - s * 0.26f), Offset(cx + s * 1.9f, groundY), s * 0.04f)
    drawPath(panel, if (dim) Color(0xFF1C2440) else Color(0xFF2B4A7A))
    drawPath(panel, frame, style = Stroke(s * 0.03f))
    drawLine(frame, Offset(cx + s * 1.34f, groundY - s * 0.25f), Offset(cx + s * 1.8f, groundY - s * 0.25f), s * 0.015f)
    val dish = Offset(cx - s * 1.22f, groundY - s * 0.62f)
    drawLine(frame, Offset(dish.x + s * 0.05f, groundY), Offset(dish.x + s * 0.05f, dish.y), s * 0.035f)
    drawArc(
        if (dim) Color(0xFF8A90A0) else Color(0xFFE8E8E4),
        startAngle = 100f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(dish.x - s * 0.16f, dish.y - s * 0.16f),
        size = Size(s * 0.32f, s * 0.32f),
    )
}

private fun DrawScope.drawPrecipitation(spec: SceneSpec, t: Float) {
    when (spec.condition) {
        Condition.DRIZZLE -> rain(t, 36, 0.5f, 0.45f)
        Condition.RAIN -> rain(t, 70, 1f, 0.6f)
        Condition.HEAVY_RAIN, Condition.THUNDERSTORM -> rain(t, 130, 1.2f, 0.7f)
        Condition.SLEET -> {
            rain(t, 40, 0.8f, 0.55f)
            flakes(t, 40, 0.8f)
        }
        Condition.SNOW -> flakes(t, 70, 1f)
        Condition.HEAVY_SNOW -> flakes(t, 150, 1.25f)
        Condition.HAIL -> hail(t)
        else -> Unit
    }
    if (spec.condition.isSnowy) drawRect(Color.White.copy(alpha = 0.05f))
}

private fun DrawScope.rain(t: Float, count: Int, length: Float, alpha: Float) {
    val len = sceneUnit() * 0.05f * length
    for (i in 0 until count) {
        val y = fract(i * 0.7548776f + t * (20 + i % 4)) * size.height * 1.1f
        val x = fract(i * 0.5698403f) * size.width * 1.1f - y * 0.08f
        drawLine(
            Color(0xFFCFE3F7).copy(alpha = alpha),
            Offset(x, y),
            Offset(x - len * 0.2f, y + len),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.flakes(t: Float, count: Int, scale: Float) {
    for (i in 0 until count) {
        val y = fract(i * 0.7548776f + t * (5 + i % 3)) * size.height
        val sway = sin(2 * PI.toFloat() * (t * 8 + i * 0.13f)) * sceneUnit() * 0.012f
        val x = fract(i * 0.5698403f) * size.width + sway
        drawCircle(Color.White.copy(alpha = 0.92f), (1.6f + (i % 3) * 1.1f) * scale, Offset(x, y))
    }
}

private fun DrawScope.hail(t: Float) {
    for (i in 0 until 55) {
        val y = fract(i * 0.7548776f + t * (24 + i % 3)) * size.height
        val x = fract(i * 0.5698403f) * size.width
        drawCircle(Color(0xFFF2F7FC), 3.2f + (i % 3), Offset(x, y))
    }
}

private fun DrawScope.drawDiamondDust(t: Float) {
    for (i in 0 until 30) {
        val y = fract(i * 0.7548776f + t * 2) * size.height * 0.85f
        val x = fract(i * 0.5698403f) * size.width
        val glint = (0.5f + 0.5f * sin(2 * PI.toFloat() * (t * 10 + i * 0.29f))).let { it * it }
        val r = 3.5f + (i % 3) * 1.4f
        val color = Color.White.copy(alpha = 0.85f * glint)
        drawLine(color, Offset(x - r, y), Offset(x + r, y), 1.4f)
        drawLine(color, Offset(x, y - r), Offset(x, y + r), 1.4f)
    }
}

private fun DrawScope.drawWindLines(t: Float) {
    for (i in 0 until 7) {
        val x = (fract(i * 0.381f + t * 10) * 1.4f - 0.2f) * size.width
        val y = size.height * (0.38f + i * 0.055f)
        drawLine(
            Color.White.copy(alpha = 0.55f),
            Offset(x, y),
            Offset(x + sceneUnit() * 0.22f, y),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawMist(spec: SceneSpec) {
    val mist = when {
        !spec.isDay -> Color(0xFF596273)
        spec.condition == Condition.HAZE -> Color(0xFFD9CAA5)
        else -> Color(0xFFDDE1E4)
    }
    drawRect(
        Brush.verticalGradient(
            listOf(Color.Transparent, mist.copy(alpha = 0.8f), mist.copy(alpha = 0.35f)),
            startY = size.height * 0.3f,
            endY = size.height,
        ),
    )
}

private fun fract(v: Float): Float = v - kotlin.math.floor(v)

private operator fun Offset.times(s: Float) = Offset(x * s, y * s)

// ---- Small condition icons for the hourly and daily lists ----

@Composable
fun ConditionIcon(condition: Condition, isDay: Boolean, modifier: Modifier = Modifier) {
    val onLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    Canvas(modifier) { drawConditionIcon(condition, isDay, onLight) }
}

/** A condition icon filling this draw area; also used to draw widget icons into bitmaps. */
fun DrawScope.drawConditionIcon(condition: Condition, isDay: Boolean, onLight: Boolean) {
    // Pale moon and cloud colors would disappear on a light background.
    val moon = if (onLight) Color(0xFF5F6FA8) else Color(0xFFC9D3F5)
    val cloud = if (onLight) Color(0xFF8A97A6) else Color(0xFFB9C4D0)
    val darkCloud = if (onLight) Color(0xFF5E6B7B) else Color(0xFF8592A2)
    val snow = if (onLight) Color(0xFF6AA9DC) else Color(0xFFBFE3FF)
    val hail = if (onLight) Color(0xFF7D8FA3) else Color.White
    drawConditionIcon(condition, isDay, moon, cloud, darkCloud, snow, hail)
}

private val IconSun = Color(0xFFFFC94D)
private val IconRain = Color(0xFF6FB3F2)
private val IconBolt = Color(0xFFFFD94A)

private fun DrawScope.drawConditionIcon(
    condition: Condition,
    isDay: Boolean,
    moon: Color,
    cloud: Color,
    darkCloud: Color,
    snow: Color,
    hail: Color,
) {
    val u = size.minDimension
    fun orb(c: Offset, r: Float) {
        if (isDay) {
            for (i in 0 until 8) {
                val a = 2 * PI.toFloat() * i / 8
                val d = Offset(cos(a), sin(a))
                drawLine(IconSun, c + d * (r * 1.3f), c + d * (r * 1.7f), u * 0.05f, StrokeCap.Round)
            }
            drawCircle(IconSun, r, c)
        } else {
            val disc = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, r * 1.2f)) }
            val cut = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(c + Offset(-r * 0.6f, -r * 0.2f), r * 1.05f))
            }
            drawPath(Path.combine(PathOperation.Difference, disc, cut), moon)
        }
    }
    val cloudAt = Offset(u * 0.5f, u * 0.42f)
    fun iconCloud(color: Color = cloud) = drawCloud(cloudAt, u * 0.17f, color)
    fun drops(color: Color, n: Int) {
        for (i in 0 until n) {
            val x = u * (0.5f + (i - (n - 1) / 2f) * 0.2f)
            drawLine(color, Offset(x + u * 0.03f, u * 0.74f), Offset(x - u * 0.03f, u * 0.9f), u * 0.055f, StrokeCap.Round)
        }
    }
    fun dots(color: Color, n: Int, r: Float = 0.05f) {
        for (i in 0 until n) {
            val x = u * (0.5f + (i - (n - 1) / 2f) * 0.2f)
            drawCircle(color, u * r, Offset(x, u * (if (i % 2 == 0) 0.78f else 0.9f)))
        }
    }
    when (condition) {
        Condition.CLEAR -> orb(Offset(u / 2, u / 2), u * 0.22f)
        Condition.PARTLY_CLOUDY -> {
            orb(Offset(u * 0.66f, u * 0.32f), u * 0.15f)
            drawCloud(Offset(u * 0.44f, u * 0.56f), u * 0.16f, cloud)
        }
        Condition.CLOUDY -> drawCloud(Offset(u * 0.5f, u * 0.48f), u * 0.18f, cloud)
        Condition.FOG, Condition.HAZE -> for (i in 0 until 4) {
            val y = u * (0.28f + i * 0.15f)
            val inset = if (i % 2 == 0) 0.14f else 0.22f
            drawLine(cloud, Offset(u * inset, y), Offset(u * (1 - inset), y), u * 0.065f, StrokeCap.Round)
        }
        Condition.WIND -> for (i in 0 until 3) {
            val y = u * (0.32f + i * 0.18f)
            drawLine(cloud, Offset(u * 0.14f, y), Offset(u * (0.86f - i * 0.12f), y), u * 0.065f, StrokeCap.Round)
        }
        Condition.DRIZZLE -> { iconCloud(); drops(IconRain, 2) }
        Condition.RAIN -> { iconCloud(); drops(IconRain, 3) }
        Condition.HEAVY_RAIN -> { iconCloud(darkCloud); drops(IconRain, 4) }
        Condition.SLEET -> {
            iconCloud()
            drops(IconRain, 1)
            drawCircle(snow, u * 0.05f, Offset(u * 0.3f, u * 0.82f))
            drawCircle(snow, u * 0.05f, Offset(u * 0.7f, u * 0.82f))
        }
        Condition.SNOW -> { iconCloud(); dots(snow, 3) }
        Condition.HEAVY_SNOW -> { iconCloud(darkCloud); dots(snow, 4) }
        Condition.HAIL -> { iconCloud(darkCloud); dots(hail, 3, 0.065f) }
        Condition.THUNDERSTORM -> {
            iconCloud(darkCloud)
            val bolt = Path().apply {
                moveTo(u * 0.54f, u * 0.56f)
                lineTo(u * 0.4f, u * 0.76f)
                lineTo(u * 0.5f, u * 0.76f)
                lineTo(u * 0.44f, u * 0.94f)
                lineTo(u * 0.62f, u * 0.7f)
                lineTo(u * 0.52f, u * 0.7f)
                close()
            }
            drawPath(bolt, IconBolt)
        }
    }
}
