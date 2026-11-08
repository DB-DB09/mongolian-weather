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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
)

fun tokensFor(style: DesignStyle): DesignTokens = when (style) {
    DesignStyle.MATERIAL3 -> Material3Tokens
}

val LocalDesign = staticCompositionLocalOf { Material3Tokens }

// ---- Colors ----

// ---- Typography ----

fun typographyFor(style: DesignStyle): Typography = when (style) {
    DesignStyle.MATERIAL3 -> Typography()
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
    m = m.background(color)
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
