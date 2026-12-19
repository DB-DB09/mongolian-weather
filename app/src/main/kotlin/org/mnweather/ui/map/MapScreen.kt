package org.mnweather.ui.map

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import org.mnweather.data.Place
import org.mnweather.i18n.LocalStrings
import org.mnweather.layers.MapOverlay
import org.mnweather.layers.MapViewport
import org.mnweather.layers.airLayer
import org.mnweather.layers.drawCrosshair
import org.mnweather.layers.drawMapPlaceholder
import org.mnweather.layers.drawTiles
import org.mnweather.layers.rememberMapTiles
import org.mnweather.layers.temperatureLayer
import org.mnweather.ui.settings.ScreenFrame

/**
 * The live map screen. OpenStreetMap raster tiles form the basemap, centered on
 * the selected place at a zoom that frames a province; the grid is drawn under
 * the tiles as the fallback. NAMEM's fresh station temperatures are warm dots
 * and agaar.mn's reporting air stations are green rings, with a crosshair on
 * the place itself. A failed tile load leaves the grid showing through.
 */
@Composable
fun MapScreen(place: Place, overlay: MapOverlay, onBack: () -> Unit) {
    val s = LocalStrings.current
    // Colors are read here, not inside the Canvas: that lambda is a DrawScope,
    // not a @Composable context, so theme access has to happen before it.
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val crossColor = MaterialTheme.colorScheme.primary
    val viewport = MapViewport(centerLat = place.lat, centerLon = place.lon)
    ScreenFrame(s.map, onBack) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                // The map is a square as wide as the screen.
                val tiles = rememberMapTiles(viewport, maxWidth, maxWidth)
                Canvas(Modifier.size(maxWidth)) {
                    drawMapPlaceholder(viewport, gridColor)
                    drawTiles(tiles, viewport)
                    temperatureLayer(overlay.temperature, viewport)
                    airLayer(overlay.air, viewport)
                    drawCrosshair(crossColor)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "v0.28.2.4 · map data © OpenStreetMap contributors",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}