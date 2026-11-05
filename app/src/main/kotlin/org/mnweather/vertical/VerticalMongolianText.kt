package org.mnweather.vertical

import androidx.compose.*

/**
 * Traditional Mongolian vertical form (ᠵᠠᠮᠧ᠎ᠠ ᠵᠠᠭᠠᠭᠠ).
 *
 * Authentic vertical writing = the horizontal word rotated 90° clockwise,
 * so positional shaping (initial/medial/final forms) stays correct.
 * Do NOT stack codepoints one by one — that destroys contextual shaping.
 * Multi-line columns flow RIGHT -> LEFT.
 */
fun verticalMongolianText(
    text: String,
    height: Float = 240f,
    fontPx: Int = 24,
    color: Color = Color(0xFFE3E2E6.toInt())
): Any =
    androidx.compose.RotatedText {
        this.text = text
        this.angle = 90f // clockwise => vertical column
        this.textAlign = androidx.compose.Text.Align.Center
        this.style = CharacterStyle(
            Color(color),
            Font(FontFamily.AssetFontFamily("fonts/NotoSansMongolian-Regular.ttf"), fontPx)
        )
        this.maxHeight = height
    }
