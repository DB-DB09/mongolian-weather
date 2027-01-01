package org.mnweather.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.mnweather.data.MapLayer
import org.mnweather.data.MapState
import org.mnweather.data.Place
import org.mnweather.i18n.LocalStrings
import org.mnweather.i18n.Strings
import org.mnweather.ui.LocalUnits
import org.mnweather.ui.home.AqiStops
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.theme.LocalDesign
import kotlin.math.roundToInt

/**
 * The map with one layer over it and that layer's color scale below. With [onLayer], buttons
 * above it switch layers; without, it shows only [layer].
 */
@Composable
internal fun MapPanel(state: MapState, place: Place, layer: MapLayer, onLayer: ((MapLayer) -> Unit)?, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        onLayer?.let { LayerButtons(layer, it) }
        WeatherMap(place)
        when (layer) {
            MapLayer.AIR -> AirScale()
            MapLayer.TEMPERATURE -> TemperatureScale()
        }
    }
}

internal fun MapLayer.label(s: Strings): String = when (this) {
    MapLayer.AIR -> s.airQuality
    MapLayer.TEMPERATURE -> s.temperature
}

@Composable
private fun LayerButtons(shown: MapLayer, onLayer: (MapLayer) -> Unit) {
    val s = LocalStrings.current
    val colors = MaterialTheme.colorScheme
    Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MapLayer.entries.forEach { layer ->
            val chosen = layer == shown
            Box(
                Modifier
                    .clip(LocalDesign.current.button)
                    .background(if (chosen) colors.primary else colors.surfaceContainerHighest)
                    .selectable(chosen, role = Role.Tab) { onLayer(layer) }
                    .heightIn(min = 36.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                ScriptText(
                    layer.label(s),
                    color = if (chosen) colors.onPrimary else colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

/** agaar.mn's six levels, in the colors the app uses for air quality everywhere. */
@Composable
private fun AirScale() {
    Scale(listOf("0", "50", "100", "200", "300", "400", "500")) { size ->
        val gap = 2.dp.toPx()
        val width = (size.width - gap * (AqiStops.size - 1)) / AqiStops.size
        AqiStops.forEachIndexed { i, color -> drawRect(color, Offset(i * (width + gap), 0f), Size(width, size.height)) }
    }
}

@Composable
private fun TemperatureScale() {
    val units = LocalUnits.current
    val ends = TemperatureColors.first().first to TemperatureColors.last().first
    val ticks = listOf(-40, -20, 0, 20, 40)
    Scale(ticks.map { "${units.temp(it.toDouble()).roundToInt()}°" }) { size ->
        val stops = TemperatureColors.map { (c, color) -> ((c - ends.first) / (ends.second - ends.first)).toFloat() to color }
        drawRect(Brush.horizontalGradient(*stops.toTypedArray()), size = size)
    }
}

/** A thin colored bar with evenly spaced numbers under it, the first and last at its ends. */
@Composable
private fun Scale(numbers: List<String>, bar: androidx.compose.ui.graphics.drawscope.DrawScope.(Size) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(Modifier.fillMaxWidth().height(6.dp).clip(LocalDesign.current.badge)) { bar(size) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            numbers.forEach { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

/** Temperatures in °C and their colors: violet and blue for frost, green near 10°, red for heat. */
internal val TemperatureColors: List<Pair<Double, Color>> = listOf(
    -40.0 to Color(0xFF7A57B5),
    -30.0 to Color(0xFF5566C4),
    -20.0 to Color(0xFF4A8AD4),
    -10.0 to Color(0xFF5BB2DC),
    0.0 to Color(0xFF7CC9B4),
    10.0 to Color(0xFF8BC46E),
    20.0 to Color(0xFFE6C84F),
    30.0 to Color(0xFFEE8F3A),
    40.0 to Color(0xFFD9453A),
)
