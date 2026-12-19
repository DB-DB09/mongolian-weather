package org.mnweather.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import org.mnweather.data.Place
import org.mnweather.layers.MapOverlay
import org.mnweather.layers.MapViewport
import org.mnweather.layers.airLayer
import org.mnweather.layers.drawCrosshair
import org.mnweather.layers.drawMapPlaceholder
import org.mnweather.layers.drawTiles
import org.mnweather.layers.rememberMapTiles
import org.mnweather.layers.temperatureLayer
import org.mnweather.layers.zoomedBy
import org.mnweather.layers.panBy
import org.mnweather.ui.settings.ScreenFrame

/**
 * The live map screen. OpenStreetMap raster tiles form the basemap, centered on
 * the selected place; dragging pans the map and pinching zooms it. NAMEM's fresh
 * station temperatures are warm dots and agaar.mn's reporting air stations are
 * green rings, with a crosshair on the place itself. The grid is drawn under the
 * tiles as the fallback, so a failed tile load still leaves a readable map.
 */
@Composable
fun MapScreen(place: Place, overlay: MapOverlay, onBack: () -> Unit) {
    // Colors are read here, not inside the Canvas: that lambda is a DrawScope,
    // not a @Composable context, so theme access has to happen before it.
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val crossColor = MaterialTheme.colorScheme.primary
    // The map opens centered on the place; gestures move the viewport from there.
    var viewport by remember(place) { mutableStateOf(MapViewport(centerLat = place.lat, centerLon = place.lon)) }
    ScreenFrame("", onBack) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                // The map is a square as wide as the screen.
                val tiles = rememberMapTiles(viewport, maxWidth, maxWidth)
                Canvas(
                    Modifier
                        .size(maxWidth)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                viewport = viewport.zoomedBy(zoom.toDouble()).panBy(pan.x, pan.y)
                            }
                        },
                ) {
                    drawMapPlaceholder(viewport, gridColor)
                    drawTiles(tiles, viewport)
                    temperatureLayer(overlay.temperature, viewport)
                    airLayer(overlay.air, viewport)
                    drawCrosshair(crossColor)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "v0.28.2.5 · map data © OpenStreetMap contributors",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}