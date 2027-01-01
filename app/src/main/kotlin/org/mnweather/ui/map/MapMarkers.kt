package org.mnweather.ui.map

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp

/** A value at a place on the map. [text] is drawn on it; [name] and [note] are told when it's chosen. */
internal class Marker(val name: String, val lat: Double, val lon: Double, val text: String, val color: Color, val note: String?)

/** A marker where it will be drawn: as a label, or as a dot ([label] is null) where there's no room. */
internal class PlacedMarker(val marker: Marker, val at: Offset, val label: TextLayoutResult?, val box: Rect)

/**
 * Lays markers out in order of importance: each gets its label unless an earlier one is in the
 * way, and then shrinks to a dot. Ones outside the map are left out.
 */
internal fun placeMarkers(
    markers: List<Marker>,
    projection: Projection,
    size: Size,
    padding: Offset,
    dot: Float,
    measure: (String) -> TextLayoutResult,
): List<PlacedMarker> {
    val taken = mutableListOf<Rect>()
    return markers.mapNotNull { marker ->
        val at = projection.at(marker.lat, marker.lon)
        if (at.x !in 0f..size.width || at.y !in 0f..size.height) return@mapNotNull null
        val label = measure(marker.text)
        val height = label.size.height + padding.y * 2
        val width = maxOf(label.size.width + padding.x * 2, height)
        // Labels at the edge move in, so none is cut off.
        val center = Offset(
            at.x.coerceIn(width / 2, size.width - width / 2),
            at.y.coerceIn(height / 2, size.height - height / 2),
        )
        val box = Rect(center - Offset(width / 2, height / 2), Size(width, height))
        if (taken.none { it.overlaps(box) }) {
            taken += box
            PlacedMarker(marker, center, label, box)
        } else {
            PlacedMarker(marker, at, null, Rect(at, dot))
        }
    }
}

/**
 * Dots first, then labels over them, the chosen one outlined. [plain] ones are the card's color,
 * for a map that is itself colored.
 */
internal fun DrawScope.drawMarkers(placed: List<PlacedMarker>, chosen: Marker?, edge: Color, outline: Color, plain: Boolean) {
    placed.sortedBy { it.label != null }.forEach { m ->
        val label = m.label
        if (label == null) {
            if (plain) {
                drawCircle(edge, m.box.width / 2 * 0.7f, m.at)
            } else {
                drawCircle(edge, m.box.width / 2 + 1.dp.toPx(), m.at)
                drawCircle(m.marker.color, m.box.width / 2, m.at)
            }
        } else {
            val round = CornerRadius(m.box.height / 2)
            val rim = (if (m.marker == chosen) 2.dp else 1.dp).toPx()
            drawRoundRect(if (m.marker == chosen) outline else edge, m.box.topLeft - Offset(rim, rim), Size(m.box.width + rim * 2, m.box.height + rim * 2), CornerRadius(m.box.height / 2 + rim))
            drawRoundRect(if (plain) edge else m.marker.color, m.box.topLeft, m.box.size, round)
            val text = if (plain) outline else if (m.marker.color.luminance() > 0.24f) Color(0xFF1B1B1F) else Color.White
            drawText(label, color = text, topLeft = m.at - Offset(label.size.width / 2f, label.size.height / 2f))
        }
    }
}
