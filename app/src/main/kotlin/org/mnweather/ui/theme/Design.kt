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
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mnweather.data.DesignStyle
import org.mnweather.ui.text.ScriptText

/**
 * Everything that differs between the designs, beyond colors and fonts.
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
    /** A slight top highlight on surfaces, as on modern web apps. */
    val sheen: Boolean,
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
    sheen = false,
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

fun tokensFor(style: DesignStyle): DesignTokens = when (style) {
    DesignStyle.MATERIAL3 -> Material3Tokens
    DesignStyle.LINEAR -> LinearTokens
}

val LocalDesign = staticCompositionLocalOf { Material3Tokens }

// ---- Colors ----

/** Monochrome with one cool accent and hairline borders. OLED only, so the background is true black. */
internal val LinearColors = darkColorScheme(
    primary = Color(0xFF7B83F0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1B1C33),
    onPrimaryContainer = Color(0xFFD9DBFF),
    secondary = Color(0xFF8A8F98),
    tertiaryContainer = Color(0xFF1B1C33),
    onTertiaryContainer = Color(0xFFC3C7FF),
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
}

// ---- Surfaces ----

/**
 * The background, shape, border and shadow of a card in the current design.
 */
@Composable
fun Modifier.designSurface(
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    shape: Shape = LocalDesign.current.card,
    borderColor: Color? = LocalDesign.current.border,
): Modifier {
    val d = LocalDesign.current
    var m = this
    m = m.clip(shape)
    m = if (d.sheen && color.alpha > 0f) {
        m.background(Brush.verticalGradient(listOf(lerp(color, Color.White, 0.035f), color)))
    } else {
        m.background(color)
    }
    borderColor?.let { m = m.border(d.borderWidth, it, shape) }
    return m
}

/** The strip behind a screen's title. Plain for now; a design can give it its own look. */
@Composable
fun TopBarSurface(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier, content = content)
}

// ---- Buttons ----

@Composable
fun ButtonText(text: String) {
    ScriptText(text, style = LocalTextStyle.current)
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
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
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
