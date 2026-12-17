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
import androidx.compose.ui.unit.dp
import org.mnweather.data.Place
import org.mnweather.i18n.LocalStrings
import org.mnweather.layers.MapOverlay
import org.mnweather.layers.MapViewport
import org.mnweather.layers.airLayer
import org.mnweather.layers.drawCrosshair
import org.mnweather.layers.drawMapPlaceholder
import org.mnweather.layers.temperatureLayer
import org.mnweather.ui.settings.ScreenFrame

/**
 * The live map screen. v0.28.0.1 shows the placeholder basemap (graticule grid
 * + crosshair) centered on the selected place; the temperature and air layers
 * draw here too already, painting nothing until their versions feed them points.
 */
@Composable
fun MapScreen(place: Place, overlay: MapOverlay, onBack: () -> Unit) {
    val s = LocalStrings.current
    // Colors are read here, not inside the Canvas: that lambda is a DrawScope,
    // not a @Composable context, so theme access has to happen before it.
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val crossColor = MaterialTheme.colorScheme.primary
    ScreenFrame(s.map, onBack) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                Canvas(Modifier.size(maxWidth)) {
                    // Centered on the user's city; zoom default frames a province.
                    val viewport = MapViewport(centerLat = place.lat, centerLon = place.lon)
                    drawMapPlaceholder(viewport, gridColor)
                    // Layers above the placeholder basemap; both lists are empty in v0.28.0.1.
                    temperatureLayer(overlay.temperature, viewport)
                    airLayer(overlay.air, viewport)
                    drawCrosshair(crossColor)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "v0.28.2.1",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
