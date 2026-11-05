package org.mnweather.ui.text

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import org.mnweather.R
import org.mnweather.i18n.LocalStrings

val MongolianFont = FontFamily(Font(R.font.noto_sans_mongolian_regular))

/**
 * Traditional Mongolian: letters run top to bottom and columns run left to right.
 *
 * The whole string is laid out horizontally first so letters join and take their
 * correct positional forms. Rotating that clockwise gets the letters right, but
 * would put the first line on the right, so each line is drawn separately with
 * its column position mirrored back to left-to-right order.
 */
@Composable
fun VerticalText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = LocalContentColor.current,
) {
    val measurer = rememberTextMeasurer(cacheSize = 16)
    val resolved = style.copy(fontFamily = MongolianFont, color = color)
    // Filled during measure and read during draw. Not state: a new text or color
    // recomposes this function, and the new draw lambda already causes a redraw.
    val holder = remember { arrayOfNulls<TextLayoutResult>(1) }

    Layout(
        content = {},
        modifier = modifier
            .semantics { this.text = AnnotatedString(text) }
            .drawBehind {
                val layout = holder[0] ?: return@drawBehind
                for (line in 0 until layout.lineCount) {
                    val top = layout.getLineTop(line)
                    val bottom = layout.getLineBottom(line)
                    translate(left = top + bottom) {
                        rotate(90f, pivot = Offset.Zero) {
                            clipRect(
                                left = 0f,
                                top = top,
                                right = layout.size.width.toFloat(),
                                bottom = bottom,
                            ) {
                                drawText(layout)
                            }
                        }
                    }
                }
            },
    ) { _, constraints ->
        val available = if (constraints.hasBoundedHeight) constraints.maxHeight else Constraints.Infinity
        val layout = measurer.measure(
            text = text,
            style = resolved,
            constraints = Constraints(maxWidth = available),
        )
        holder[0] = layout
        layout(
            constraints.constrainWidth(layout.size.height),
            constraints.constrainHeight(layout.size.width),
        ) {}
    }
}

/** Follows the chosen script: vertical for traditional Mongolian, otherwise normal text. */
@Composable
fun ScriptText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = LocalContentColor.current,
    maxLines: Int = Int.MAX_VALUE,
) {
    if (LocalStrings.current.vertical) {
        VerticalText(text, modifier, style, color)
    } else {
        Text(
            text = text,
            modifier = modifier,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
