package org.mnweather.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.mnweather.data.AirReport
import org.mnweather.data.MapLayer
import org.mnweather.data.MapState
import org.mnweather.data.Place
import org.mnweather.data.Places
import org.mnweather.data.TemperatureReport
import org.mnweather.data.Units
import org.mnweather.data.agaarLevel
import org.mnweather.data.displayName
import org.mnweather.data.distanceKm
import org.mnweather.i18n.LocalStrings
import org.mnweather.i18n.Strings
import org.mnweather.ui.LocalUnits
import org.mnweather.ui.home.AqiStops
import org.mnweather.ui.home.errorText
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.theme.LocalDesign
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * The map with one layer over it, that layer's color scale, and a line about the chosen marker:
 * to begin with, the one nearest [place]. With [onLayer], buttons above it switch layers;
 * without, it shows only [layer].
 */
@Composable
internal fun MapPanel(state: MapState, place: Place, layer: MapLayer, onLayer: ((MapLayer) -> Unit)?, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val units = LocalUnits.current
    var inCity by remember { mutableStateOf(false) }
    val closeUp = inCity && layer == MapLayer.AIR
    val markers = when (layer) {
        MapLayer.AIR -> remember(state.air, closeUp, s) { airMarkers(state.air, closeUp, s) }
        MapLayer.TEMPERATURE -> remember(state.temperature, units, s) { temperatureMarkers(state.temperature, units, s) }
    }
    var tapped by remember(layer, closeUp, place) { mutableStateOf<String?>(null) }
    val chosen = markers.firstOrNull { it.name == tapped }
        ?: markers.minByOrNull { distanceKm(place.lat, place.lon, it.lat, it.lon) }
    val cityButton: @Composable () -> Unit = {
        if (layer == MapLayer.AIR && state.air?.inUlaanbaatar?.isNotEmpty() == true) {
            MapButton(if (closeUp) s.mongoliaCountry else Places.ULAANBAATAR.displayName(s.lang)) { inCity = !inCity }
        }
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        onLayer?.let { LayerButtons(layer, it) }
        Box {
            val told = markers.joinToString { listOfNotNull(it.name, it.text, it.note).joinToString(" ") }
            WeatherMap(place, markers, chosen, { tapped = it.name }, closeUp, state.temperature.takeIf { layer == MapLayer.TEMPERATURE }, "${s.map}, ${layer.label(s)}: $told")
            // In the corner without stations: under the western aimags, or south-east of the city.
            // Vertical words don't fit there.
            val corner = if (closeUp) Modifier.align(Alignment.BottomEnd).padding(8.dp) else Modifier.align(Alignment.BottomStart)
            if (!s.vertical) Box(corner) { cityButton() }
        }
        when (layer) {
            MapLayer.AIR -> AirScale()
            MapLayer.TEMPERATURE -> TemperatureScale()
        }
        val error = state.errors[layer]
        when {
            chosen != null -> ChosenMarker(chosen, source(state, layer), cityButton)
            error != null -> ScriptText(errorText(s, error), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> ScriptText(s.loading, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Every aimag and Ulaanbaatar, or in the close-up each of the city's stations. The capital comes
 * first and then the other two big cities, so they keep their labels where it's crowded.
 */
private fun airMarkers(report: AirReport?, closeUp: Boolean, s: Strings): List<Marker> {
    report ?: return emptyList()
    val stations = if (closeUp) report.inUlaanbaatar else report.byDistrict()
    return stations.map { station ->
        val level = agaarLevel(station.index)
        val city = if (closeUp) null else Places.nearest(station.lat, station.lon, 40.0)
        Marker(
            name = city?.displayName(s.lang) ?: station.name,
            lat = station.lat,
            lon = station.lon,
            text = station.index.toString(),
            color = AqiStops[level],
            note = s.agaarLevels[level],
        ) to listOf("Ulaanbaatar", "Darkhan", "Erdenet").indexOf(city?.nameEn).let { if (it < 0) 9 else it }
    }.sortedBy { it.second }.map { it.first }
}

/** The cities, in the order of the city list: the biggest first. */
private fun temperatureMarkers(report: TemperatureReport?, units: Units, s: Strings): List<Marker> =
    report?.points.orEmpty().mapNotNull { p ->
        p.city?.let { Marker(it.displayName(s.lang), p.lat, p.lon, "${units.temp(p.tempC).roundToInt()}°", temperatureColor(p.tempC), note = null) }
    }

/** Where the layer's numbers come from, and from when. */
private fun source(state: MapState, layer: MapLayer): String = when (layer) {
    MapLayer.AIR -> "agaar.mn " + clock(state.air?.atSec)
    MapLayer.TEMPERATURE -> "Open-Meteo " + clock(state.temperature?.atSec)
}

/** The map is of Mongolia, so its times are Ulaanbaatar's. */
private fun clock(sec: Long?): String =
    sec?.let { DateTimeFormatter.ofPattern("HH:mm").format(Instant.ofEpochSecond(it).atZone(ZoneId.of("Asia/Ulaanbaatar"))) }.orEmpty()

@Composable
private fun ChosenMarker(marker: Marker, source: String, cityButton: @Composable () -> Unit) {
    val s = LocalStrings.current
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    val small = MaterialTheme.typography.labelSmall
    if (s.vertical) {
        Row(Modifier.fillMaxWidth().heightIn(max = 150.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ScriptText(marker.name, style = MaterialTheme.typography.titleSmall)
            Text(marker.text, style = MaterialTheme.typography.titleSmall)
            marker.note?.let { ScriptText(it, style = MaterialTheme.typography.bodyMedium) }
            Text(source, Modifier.weight(1f), style = small, color = quiet)
            cityButton()
        }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).background(marker.color, CircleShape))
            Text(
                listOfNotNull("${marker.name} ${marker.text}", marker.note).joinToString(" · "),
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(source, style = small, color = quiet)
        }
        if (marker.note != null) Text(s.agaarIndexNote, style = small, color = quiet)
    }
}

/** A small button on the map. */
@Composable
private fun MapButton(text: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier
            .clip(LocalDesign.current.button)
            .background(colors.surfaceContainer)
            .border(1.dp, colors.outline.copy(alpha = 0.5f), LocalDesign.current.button)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) { ScriptText(text, style = MaterialTheme.typography.labelMedium, color = colors.primary) }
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

/** The temperature bands, in the chosen unit. */
@Composable
private fun TemperatureScale() {
    val units = LocalUnits.current
    Scale((COLDEST..WARMEST step 20).map { "${units.temp(it.toDouble()).roundToInt()}°" }) { size ->
        val width = size.width / TemperatureBands.size
        // A hair wider than its share, so no gaps show between them.
        TemperatureBands.forEachIndexed { i, color -> drawRect(color, Offset(i * width, 0f), Size(width + 1f, size.height)) }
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
