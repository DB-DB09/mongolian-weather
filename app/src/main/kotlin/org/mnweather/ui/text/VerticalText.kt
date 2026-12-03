package org.mnweather.ui.text

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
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
import androidx.compose.ui.unit.dp
import org.mnweather.R
import org.mnweather.i18n.LocalStrings

val MongolianFont = FontFamily(Font(R.font.noto_sans_mongolian_regular))

/**
 * Whether pages scroll sideways, with columns of text running left to right across the
 * screen (the traditional layout), or down like Cyrillic and English. Only matters for
 * traditional script; provided at the top of the app.
 */
val LocalSideways = staticCompositionLocalOf { true }

/**
 * Traditional Mongolian: letters run top to bottom and columns run left to right.
 *
 * The whole string is laid out horizontally first so letters join and take their
 * correct positional forms. Rotating that clockwise gets the letters right, but
 * would put the first line on the right, so each line is drawn separately with
 * its column position mirrored back to left-to-right order.
 *
 * With a height limit (pages that scroll sideways) each line is one column as tall as the
 * space allows. Without one (pages that scroll down) lines are [BAND_HEIGHT] long, and
 * when the columns fill the available width the text carries on in a new band below,
 * as a page of vertical text does.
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
    val holder = remember { arrayOfNulls<Placement>(1) }

    Layout(
        content = {},
        modifier = modifier
            .semantics { this.text = AnnotatedString(text) }
            .drawBehind {
                val placed = holder[0] ?: return@drawBehind
                val layout = placed.layout
                for (line in 0 until layout.lineCount) {
                    val top = layout.getLineTop(line)
                    val bottom = layout.getLineBottom(line)
                    // The line's column: its x within its band, and the band's y.
                    val x = top - layout.getLineTop(placed.bandStart[line])
                    translate(left = x + bottom, top = placed.bandTop[line]) {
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
        val bounded = constraints.hasBoundedHeight
        val lineLength = if (bounded) constraints.maxHeight else BAND_HEIGHT.roundToPx()
        val layout = measurer.measure(
            text = text,
            style = resolved,
            constraints = Constraints(maxWidth = lineLength),
        )
        // Split the columns into bands that fit the width; with a height limit there is one band.
        val bandStart = IntArray(layout.lineCount)
        val bandTop = FloatArray(layout.lineCount)
        var start = 0
        var y = 0f
        var bandLength = 0f
        var widest = 0f
        for (line in 0 until layout.lineCount) {
            val across = layout.getLineBottom(line) - layout.getLineTop(start)
            if (!bounded && constraints.hasBoundedWidth && line > start && across > constraints.maxWidth) {
                y += bandLength
                start = line
                bandLength = 0f
            }
            bandStart[line] = start
            bandTop[line] = y
            bandLength = maxOf(bandLength, layout.getLineRight(line))
            widest = maxOf(widest, layout.getLineBottom(line) - layout.getLineTop(start))
        }
        holder[0] = Placement(layout, bandStart, bandTop)
        val height = if (bounded) layout.size.width.toFloat() else y + bandLength
        layout(
            constraints.constrainWidth(kotlin.math.ceil(widest).toInt()),
            constraints.constrainHeight(kotlin.math.ceil(height).toInt()),
        ) {}
    }
}

/** Where each line of a [VerticalText] goes: the first line of its band, and the band's top. */
private class Placement(val layout: TextLayoutResult, val bandStart: IntArray, val bandTop: FloatArray)

/** How long a column of text is on pages that scroll down. */
private val BAND_HEIGHT = 220.dp

/** Mongolian script letters (U+1800–U+18AF). */
private fun hasMongolian(text: String) = text.any { it in '\u1800'..'\u18AF' }

/**
 * Follows the chosen script: vertical for traditional Mongolian, otherwise normal text. On pages
 * that scroll down, text with no Mongolian letters in it (numbers, times, units, source names)
 * lies flat, as it would in a printed vertical page's horizontal inserts.
 */
@Composable
fun ScriptText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = LocalContentColor.current,
    maxLines: Int = Int.MAX_VALUE,
) {
    if (LocalStrings.current.vertical && (LocalSideways.current || hasMongolian(text))) {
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

/** True when traditional script is shown on pages that scroll down (the experimental layout). */
@Composable
@ReadOnlyComposable
fun downwardScript(): Boolean = LocalStrings.current.vertical && !LocalSideways.current

/** True when the page is laid out sideways: traditional script in its classic layout. */
@Composable
@ReadOnlyComposable
fun sideways(): Boolean = LocalStrings.current.vertical && LocalSideways.current

/**
 * The tallest of a row of labels. In vertical script a label's height depends on its length ("now" against
 * "20:00", or one day name against another), which would shift whatever sits under each label and break a
 * line drawn across the columns. Each label reports its height here and is given the tallest one.
 */
class SharedHeight {
    var px by mutableIntStateOf(0)
}

@Composable
fun rememberSharedHeight(): SharedHeight = remember { SharedHeight() }

/** A label that takes the tallest height of its row ([SharedHeight]), sitting at the bottom of that space. */
@Composable
fun SharedHeightLabel(height: SharedHeight, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    Box(Modifier.heightIn(min = with(density) { height.px.toDp() }), contentAlignment = Alignment.BottomCenter) {
        Box(Modifier.onSizeChanged { if (it.height > height.px) height.px = it.height }) { content() }
    }
}
