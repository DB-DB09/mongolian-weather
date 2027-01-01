package org.mnweather.ui.map

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import org.mnweather.data.Place

/** Width to height of the map; Mongolia itself is about twice as wide as it is tall. */
private const val MAP_SHAPE = 1.9f

/** The map's own colors, all from the design in use, so the data is the only thing that stands out. */
internal class MapColors(scheme: ColorScheme) {
    val land = scheme.surfaceContainerHighest
    val border = lerp(land, scheme.onSurface, 0.16f)
    val coast = lerp(land, scheme.onSurface, 0.3f)
    val water = lerp(land, Color(0xFF4A90D9), 0.45f)
    val pin = scheme.primary
    val pinEdge = scheme.surfaceContainer
}

/** Mongolia, plainly: its outline, aimag borders and big lakes, and a pin on [place]. */
@Composable
internal fun WeatherMap(place: Place, modifier: Modifier = Modifier) {
    val colors = MapColors(MaterialTheme.colorScheme)
    Spacer(
        modifier.fillMaxWidth().aspectRatio(MAP_SHAPE).drawWithCache {
            val projection = Projection(GeoBox.MONGOLIA, Size(size.width, size.height))
            val shapes = MapShapes.mongolia.map { it.kind to projection.path(it, closed = it.kind != "border") }
            val pin = projection.at(place.lat, place.lon)
            val thin = Stroke(0.75.dp.toPx(), join = StrokeJoin.Round)
            val coast = Stroke(1.25.dp.toPx(), join = StrokeJoin.Round)
            onDrawBehind {
                shapes.forEach { (kind, path) ->
                    when (kind) {
                        "country" -> drawPath(path, colors.land)
                        "border" -> drawPath(path, colors.border, style = thin)
                        "lake" -> drawPath(path, colors.water)
                    }
                }
                shapes.filter { it.first == "country" }.forEach { drawPath(it.second, colors.coast, style = coast) }
                drawCircle(colors.pinEdge, 6.5.dp.toPx(), pin)
                drawCircle(colors.pin, 4.5.dp.toPx(), pin)
            }
        },
    )
}
