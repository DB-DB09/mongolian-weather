package org.mnweather.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mnweather.data.AppTheme
import org.mnweather.data.DesignStyle
import org.mnweather.ui.text.ScriptText

/**
 * Everything that differs between the four designs, beyond colors and fonts.
 * Screens read these through [LocalDesign] instead of hard-coding shapes.
 */
@Immutable
data class DesignTokens(
    val style: DesignStyle,
    val card: Shape,
    val hero: Shape,
    val option: Shape,
    val button: Shape,
    val badge: Shape,
    val field: Shape,
    /** A border drawn on every card, or null for none. */
    val border: Color?,
    val borderWidth: Dp,
    /** Soft drop shadow, as in Material 2. */
    val elevation: Dp,
    /** Hard offset shadow, like a stack of cardboard. */
    val hardShadow: Color?,
    /** Faint paper fibers on surfaces. */
    val texture: Boolean,
    /** A slight top highlight on surfaces, as on modern web apps. */
    val sheen: Boolean,
    val uppercaseButtons: Boolean,
    val coloredTopBar: Boolean,
)

private val Material3Tokens = DesignTokens(
    style = DesignStyle.MATERIAL3,
    card = RoundedCornerShape(28.dp),
    hero = RoundedCornerShape(36.dp),
    option = RoundedCornerShape(20.dp),
    button = CircleShape,
    badge = RoundedCornerShape(10.dp),
    field = RoundedCornerShape(4.dp),
    border = null,
    borderWidth = 1.dp,
    elevation = 0.dp,
    hardShadow = null,
    texture = false,
    sheen = false,
    uppercaseButtons = false,
    coloredTopBar = false,
)

private val LinearTokens = Material3Tokens.copy(
    style = DesignStyle.LINEAR,
    card = RoundedCornerShape(10.dp),
    hero = RoundedCornerShape(12.dp),
    option = RoundedCornerShape(8.dp),
    button = RoundedCornerShape(6.dp),
    badge = RoundedCornerShape(4.dp),
    field = RoundedCornerShape(6.dp),
    border = Color(0xFF26262C),
    sheen = true,
)

private val CardboardTokens = Material3Tokens.copy(
    style = DesignStyle.CARDBOARD,
    card = RoundedCornerShape(6.dp),
    hero = RoundedCornerShape(8.dp),
    option = RoundedCornerShape(6.dp),
    button = RoundedCornerShape(4.dp),
    badge = RoundedCornerShape(2.dp),
    field = RoundedCornerShape(2.dp),
    border = Color(0xFF9C7A4E),
    borderWidth = 1.5.dp,
    hardShadow = Color(0xFFB89B6C),
    texture = true,
)

private val RetroTokens = Material3Tokens.copy(
    style = DesignStyle.RETRO,
    card = RoundedCornerShape(4.dp),
    hero = RoundedCornerShape(4.dp),
    option = RoundedCornerShape(4.dp),
    button = RoundedCornerShape(4.dp),
    badge = RoundedCornerShape(2.dp),
    field = RoundedCornerShape(4.dp),
    elevation = 3.dp,
    uppercaseButtons = true,
    coloredTopBar = true,
)

fun tokensFor(style: DesignStyle): DesignTokens = when (style) {
    DesignStyle.MATERIAL3 -> Material3Tokens
    DesignStyle.LINEAR -> LinearTokens
    DesignStyle.CARDBOARD -> CardboardTokens
    DesignStyle.RETRO -> RetroTokens
}

val LocalDesign = staticCompositionLocalOf { Material3Tokens }

// ---- Colors ----

/**
 * Monochrome surfaces and hairline borders on true black (OLED only). The accent isn't fixed:
 * it comes from [accent], the Material You palette taken from the wallpaper on Android 12 and
 * later, so Linear follows the system's colors like Material 3 does.
 */
internal fun linearColors(accent: ColorScheme): ColorScheme = LinearSurfaces.copy(
    primary = accent.primary,
    onPrimary = accent.onPrimary,
    primaryContainer = accent.primaryContainer,
    onPrimaryContainer = accent.onPrimaryContainer,
    tertiaryContainer = accent.secondaryContainer,
    onTertiaryContainer = accent.onSecondaryContainer,
)

private val LinearSurfaces = darkColorScheme(
    secondary = Color(0xFF8A8F98),
    background = Color.Black,
    onBackground = Color(0xFFEDEDEF),
    surface = Color.Black,
    onSurface = Color(0xFFEDEDEF),
    onSurfaceVariant = Color(0xFF8A8F98),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF08080A),
    surfaceContainer = Color(0xFF0D0D10),
    surfaceContainerHigh = Color(0xFF141418),
    surfaceContainerHighest = Color(0xFF1C1C21),
    outline = Color(0xFF26262C),
    error = Color(0xFFF2555A),
    errorContainer = Color(0xFF2A0F12),
    onErrorContainer = Color(0xFFFFB4B6),
)

/** Kraft paper, brown ink and a red stamp accent. Light only. */
internal val CardboardColors = lightColorScheme(
    primary = Color(0xFF8A4B22),
    onPrimary = Color(0xFFFFF6E8),
    primaryContainer = Color(0xFFE6C9A0),
    onPrimaryContainer = Color(0xFF3B2414),
    secondary = Color(0xFF5E4A33),
    tertiary = Color(0xFFB5452B),
    tertiaryContainer = Color(0xFFB5452B),
    onTertiaryContainer = Color(0xFFFFF3E6),
    background = Color(0xFFE6D5B8),
    onBackground = Color(0xFF3A2A18),
    surface = Color(0xFFE6D5B8),
    onSurface = Color(0xFF3A2A18),
    onSurfaceVariant = Color(0xFF6B553A),
    surfaceContainerLowest = Color(0xFFF6EBD7),
    surfaceContainerLow = Color(0xFFF3E6CF),
    surfaceContainer = Color(0xFFF2E4CB),
    surfaceContainerHigh = Color(0xFFEBDABC),
    surfaceContainerHighest = Color(0xFFD9C29C),
    outline = Color(0xFF9C7A4E),
    error = Color(0xFFA1301E),
    errorContainer = Color(0xFFF3C9B9),
    onErrorContainer = Color(0xFF4A120A),
)

/** Android 11–era Material 2: fixed blue and teal, white cards on grey, no wallpaper colors. */
internal val RetroLight = lightColorScheme(
    primary = Color(0xFF1A73E8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD2E3FC),
    onPrimaryContainer = Color(0xFF174EA6),
    secondary = Color(0xFF00897B),
    tertiaryContainer = Color(0xFF00897B),
    onTertiaryContainer = Color.White,
    background = Color(0xFFEEEEEE),
    onBackground = Color(0xFF202124),
    surface = Color(0xFFEEEEEE),
    onSurface = Color(0xFF202124),
    onSurfaceVariant = Color(0xFF5F6368),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF5F5F5),
    surfaceContainerHighest = Color(0xFFE0E0E0),
    outline = Color(0xFFBDBDBD),
)

/** Material 2 dark: #121212 with lighter surfaces standing in for elevation. */
internal val RetroDark = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF202124),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFD2E3FC),
    secondary = Color(0xFF4DB6AC),
    tertiaryContainer = Color(0xFF00695C),
    onTertiaryContainer = Color.White,
    background = Color(0xFF121212),
    onBackground = Color(0xFFE8EAED),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFE8EAED),
    onSurfaceVariant = Color(0xFF9AA0A6),
    surfaceContainerLowest = Color(0xFF121212),
    surfaceContainerLow = Color(0xFF1A1A1A),
    surfaceContainer = Color(0xFF1E1E1E),
    surfaceContainerHigh = Color(0xFF232323),
    surfaceContainerHighest = Color(0xFF2C2C2C),
    outline = Color(0xFF3C4043),
)

fun retroColors(theme: AppTheme): ColorScheme = when (theme) {
    AppTheme.LIGHT -> RetroLight
    AppTheme.DARK -> RetroDark
    AppTheme.OLED -> RetroDark.copy(background = Color.Black, surface = Color.Black, surfaceContainerLowest = Color.Black)
}

// ---- Typography ----

private fun Typography.map(transform: (TextStyle, isHeading: Boolean) -> TextStyle) = Typography(
    displayLarge = transform(displayLarge, true),
    displayMedium = transform(displayMedium, true),
    displaySmall = transform(displaySmall, true),
    headlineLarge = transform(headlineLarge, true),
    headlineMedium = transform(headlineMedium, true),
    headlineSmall = transform(headlineSmall, true),
    titleLarge = transform(titleLarge, true),
    titleMedium = transform(titleMedium, true),
    titleSmall = transform(titleSmall, true),
    bodyLarge = transform(bodyLarge, false),
    bodyMedium = transform(bodyMedium, false),
    bodySmall = transform(bodySmall, false),
    labelLarge = transform(labelLarge, false),
    labelMedium = transform(labelMedium, false),
    labelSmall = transform(labelSmall, false),
)

fun typographyFor(style: DesignStyle): Typography = when (style) {
    DesignStyle.MATERIAL3 -> Typography()
    // Tight, medium-weight headings, as on product websites.
    DesignStyle.LINEAR -> Typography().map { t, heading ->
        if (heading) t.copy(fontWeight = FontWeight.Medium, letterSpacing = (-0.3).sp) else t.copy(letterSpacing = 0.sp)
    }
    // Printed-on-the-box headings and stamped labels.
    DesignStyle.CARDBOARD -> Typography().map { t, heading ->
        if (heading) t.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) else t
    }.let { it.copy(labelMedium = it.labelMedium.copy(fontFamily = FontFamily.Monospace)) }
    // Material 2: medium titles and wide-tracked button labels.
    DesignStyle.RETRO -> Typography().map { t, heading ->
        if (heading) t.copy(fontWeight = FontWeight.Medium) else t
    }.let { it.copy(labelLarge = it.labelLarge.copy(fontWeight = FontWeight.Medium, letterSpacing = 1.25.sp)) }
}

// ---- Surfaces ----

/**
 * The background, shape, border and shadow of a card in the current design.
 * Order matters: the hard shadow is drawn before clipping so it can sit outside the card.
 */
@Composable
fun Modifier.designSurface(
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    shape: Shape = LocalDesign.current.card,
    borderColor: Color? = LocalDesign.current.border,
): Modifier {
    val d = LocalDesign.current
    var m = this
    d.hardShadow?.let { shadowColor ->
        m = m.drawBehind {
            val offset = 3.dp.toPx()
            translate(offset, offset) { drawOutline(shape.createOutline(size, layoutDirection, this), shadowColor) }
        }
    }
    if (d.elevation > 0.dp) m = m.shadow(d.elevation, shape, clip = false)
    m = m.clip(shape)
    m = if (d.sheen && color.alpha > 0f) {
        m.background(Brush.verticalGradient(listOf(lerp(color, Color.White, 0.035f), color)))
    } else {
        m.background(color)
    }
    if (d.texture && color.alpha > 0f) m = m.paperFibers()
    borderColor?.let { m = m.border(d.borderWidth, it, shape) }
    return m
}

/** Faint, fixed specks, like the fibers in kraft paper. */
private fun Modifier.paperFibers() = drawBehind {
    val count = (size.width * size.height / 2600f).toInt().coerceAtMost(500)
    for (i in 0 until count) {
        val x = fract(i * 0.6180339f) * size.width
        val y = fract(i * 0.7548776f + i * 0.0031f) * size.height
        drawCircle(Color(0xFF6B4A22).copy(alpha = 0.07f), 0.6f + (i % 3) * 0.45f, Offset(x, y))
    }
}

private fun fract(v: Float) = v - kotlin.math.floor(v)

/** A top bar that's colored in Retro, as Material 2 app bars were, and plain otherwise. */
@Composable
fun TopBarSurface(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val d = LocalDesign.current
    if (!d.coloredTopBar) {
        Box(modifier, content = content)
        return
    }
    val colors = MaterialTheme.colorScheme
    val light = colors.background.luminance() > 0.5f
    val bar = if (light) colors.primary else colors.surfaceContainerHigh
    val onBar = if (light) colors.onPrimary else colors.onSurface
    Box(modifier.shadow(4.dp).background(bar)) {
        CompositionLocalProvider(LocalContentColor provides onBar) { content() }
    }
}

// ---- Buttons ----

@Composable
fun ButtonText(text: String) {
    val d = LocalDesign.current
    ScriptText(
        if (d.uppercaseButtons) text.uppercase() else text,
        style = if (d.style == DesignStyle.RETRO) MaterialTheme.typography.labelLarge else LocalTextStyle.current,
    )
}

@Composable
fun DesignButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val d = LocalDesign.current
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = d.button,
        elevation = if (d.style == DesignStyle.RETRO) {
            ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 6.dp)
        } else {
            ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        },
        border = if (d.style == DesignStyle.CARDBOARD) BorderStroke(1.5.dp, Color(0xFF5A3315)) else null,
        content = content,
    )
}

@Composable
fun DesignOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val d = LocalDesign.current
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = d.button,
        border = BorderStroke(d.borderWidth, d.border ?: MaterialTheme.colorScheme.outline),
        content = content,
    )
}

@Composable
fun DesignTextButton(onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    TextButton(onClick = onClick, shape = LocalDesign.current.button, content = content)
}
