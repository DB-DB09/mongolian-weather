package org.mnweather.layers

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

/**
 * What the map card lays over its basemap — one list per "unit" added per
 * version: v0.28.0.1 graticule grid, v0.28.1.x temperature points,
 * v0.28.2.x air-quality points. Draw order is simply call order in MapCard,
 * so no registry is needed; toggles (when they come) filter these lists.
 */
data class MapOverlay(
    val temperature: List<MapPoint> = emptyList(),
    val air: List<MapPoint> = emptyList(),
)

private val tempColor = Color(0xFFFF7A4D) // warm dots for degrees
private val airColor = Color(0xFF5BB276) // green rings for AQI

/**
 * The map itself, in the app's own vector style: a graticule grid in the theme's
 * soft line color, no downloads and nothing photographic. The temperature dots
 * and air rings draw over it.
 */
fun DrawScope.drawMapPlaceholder(viewport: MapViewport, line: Color) {
    val worldPx = worldPx(viewport.zoom)
    val cx = size.width / 2f
    val cy = size.height / 2f
    val step = gridStepDeg(viewport.zoom)
    // Meridians (vertical lines): spacing is constant in Mercator.
    val lonSpan = 360.0 * size.width / 2.0 / worldPx
    var lon = java.lang.Math.floor((viewport.centerLon - lonSpan) / step) * step
    while (lon <= viewport.centerLon + lonSpan) {
        val x = cx + mapPointPx(viewport.centerLat, lon, viewport).x
        drawLine(line, Offset(x, 0f), Offset(x, size.height), 1f)
        lon += step
    }
    // Parallels (horizontal lines): Mercator spaces them wider away from the equator.
    val latSpan = 180.0 * size.height / 2.0 / worldPx
    var lat = java.lang.Math.floor((viewport.centerLat - latSpan).coerceIn(-MAX_LAT, MAX_LAT) / step) * step
    while (lat <= viewport.centerLat + latSpan && lat <= MAX_LAT) {
        val y = cy + mapPointPx(lat, viewport.centerLon, viewport).y
        drawLine(line, Offset(0f, y), Offset(size.width, y), 1f)
        lat += step
    }
    // Frame so the grid reads as one piece of a bigger world.
    drawLine(line, Offset(0f, 0f), Offset(size.width, 0f), 1f)
    drawLine(line, Offset(0f, size.height), Offset(size.width, size.height), 1f)
    drawLine(line, Offset(0f, 0f), Offset(0f, size.height), 1f)
    drawLine(line, Offset(size.width, 0f), Offset(size.width, size.height), 1f)
}

/** Filled from NAMEM station observations; warm dots, one per fresh reading. */
fun DrawScope.temperatureLayer(points: List<MapPoint>, viewport: MapViewport) {
    val c = Offset(size.width / 2f, size.height / 2f)
    points.forEach { p ->
        drawCircle(tempColor, 4.dp.toPx(), c + mapPointPx(p.latitude, p.longitude, viewport))
        // TODO(v0.28.1.x): drawText(p.label and value) once real points arrive
    }
}

/** One soft ring per reporting air station (agaar.mn), filled to its US AQI. */
fun DrawScope.airLayer(points: List<MapPoint>, viewport: MapViewport) {
    val c = Offset(size.width / 2f, size.height / 2f)
    points.forEach { p ->
        val at = c + mapPointPx(p.latitude, p.longitude, viewport)
        drawCircle(airColor.copy(alpha = 0.35f), 8.dp.toPx(), at)
        drawCircle(airColor, 3.dp.toPx(), at)
    }
}
