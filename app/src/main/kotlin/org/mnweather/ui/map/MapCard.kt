package org.mnweather.ui.map

import android.graphics.Bitmap
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.mnweather.data.Place
import org.mnweather.data.TemperatureReport
import org.mnweather.ui.theme.LocalDesign

/** Width to height of the map; Mongolia itself is about twice as wide as it is tall. */
private const val MAP_SHAPE = 1.9f

/** The map's own colors, all from the design in use, so the data is the only thing that stands out. */
private class MapColors(scheme: ColorScheme) {
    val land = scheme.surfaceContainerHighest
    val border = lerp(land, scheme.onSurface, 0.16f)
    val coast = lerp(land, scheme.onSurface, 0.3f)
    val water = lerp(land, Color(0xFF4A90D9), 0.45f)
    val pin = scheme.primary
    val card = scheme.surfaceContainer
    val outline = scheme.onSurface
}

/**
 * A plain map, of Mongolia or close up of Ulaanbaatar ([closeUp]), with [markers] on it, the most
 * important first. Tapping near one chooses it. [place] gets a pin while no marker covers it.
 * With [temperature], the country is filled with its colors.
 */
@Composable
internal fun WeatherMap(
    place: Place,
    markers: List<Marker>,
    chosen: Marker?,
    onChoose: (Marker) -> Unit,
    closeUp: Boolean,
    temperature: TemperatureReport?,
    description: String,
    modifier: Modifier = Modifier,
) {
    val colors = MapColors(MaterialTheme.colorScheme)
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxWidth().aspectRatio(MAP_SHAPE).semantics { contentDescription = description }) {
        val size = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        val projection = remember(size, closeUp) { Projection(if (closeUp) GeoBox.ULAANBAATAR else GeoBox.MONGOLIA, size) }
        val placed = remember(markers, chosen, projection, style) {
            with(density) {
                // The chosen one always gets its label.
                placeMarkers(listOfNotNull(chosen) + (markers - setOfNotNull(chosen)), projection, size, Offset(5.dp.toPx(), 1.dp.toPx()), 4.dp.toPx()) {
                    measurer.measure(it, style)
                }
            }
        }
        val field by produceState<ImageBitmap?>(null, temperature, size) {
            value = temperature?.let { withContext(Dispatchers.Default) { drawField(it, projection, size) } }
        }
        val base = Modifier.matchParentSize()
        if (closeUp) {
            Spacer(base.clip(LocalDesign.current.option).drawWithCache {
                val shapes = MapShapes.ulaanbaatar.map { it.kind to projection.path(it, closed = false) }
                val river = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val road = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                onDrawBehind {
                    drawRect(colors.land)
                    shapes.forEach { (kind, path) ->
                        drawPath(path, if (kind == "river") colors.water else colors.border, style = if (kind == "river") river else road)
                    }
                }
            })
        } else {
            Spacer(base.drawWithCache {
                val shapes = MapShapes.mongolia.map { it.kind to projection.path(it, closed = it.kind != "border") }
                val thin = Stroke(0.75.dp.toPx(), join = StrokeJoin.Round)
                val coast = Stroke(1.25.dp.toPx(), join = StrokeJoin.Round)
                val pin = projection.at(place.lat, place.lon)
                val land = shapes.first { it.first == "country" }.second
                onDrawBehind {
                    val filled = field.takeIf { temperature != null }
                    shapes.forEach { (kind, path) ->
                        when (kind) {
                            "country" -> if (filled == null) {
                                drawPath(path, colors.land)
                            } else {
                                clipPath(land) {
                                    drawImage(filled, dstSize = IntSize(size.width.toInt() + 1, size.height.toInt() + 1), filterQuality = FilterQuality.Medium)
                                }
                            }
                            "border" -> drawPath(path, if (filled == null) colors.border else colors.card.copy(alpha = 0.35f), style = thin)
                            "lake" -> if (filled == null) drawPath(path, colors.water)
                        }
                    }
                    shapes.filter { it.first == "country" }.forEach { drawPath(it.second, colors.coast, style = coast) }
                    drawPin(pin, colors)
                }
            })
        }
        Spacer(
            base
                .pointerInput(placed) {
                    detectTapGestures { tap ->
                        placed.minByOrNull { (it.at - tap).getDistance() }
                            ?.takeIf { (it.at - tap).getDistance() < 32.dp.toPx() }
                            ?.let { onChoose(it.marker) }
                    }
                }
                .drawWithCache { onDrawBehind { drawMarkers(placed, chosen, colors.card, colors.outline, plain = temperature != null) } },
        )
    }
}

/** The colors behind the country, at a third of the screen's detail: they have no fine lines. */
private fun drawField(report: TemperatureReport, projection: Projection, size: Size): ImageBitmap {
    val width = (size.width / 3).toInt().coerceAtLeast(1)
    val height = (size.height / 3).toInt().coerceAtLeast(1)
    val pixels = IntArray(width * height) { i ->
        val (lon, lat) = projection.geo(Offset((i % width + 0.5f) * size.width / width, (i / width + 0.5f) * size.height / height))
        temperatureColor(temperatureAt(report.points, lat.toDouble(), lon.toDouble())).toArgb()
    }
    return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
}

private fun DrawScope.drawPin(at: Offset, colors: MapColors) {
    drawCircle(colors.card, 6.5.dp.toPx(), at)
    drawCircle(colors.pin, 4.5.dp.toPx(), at)
}
