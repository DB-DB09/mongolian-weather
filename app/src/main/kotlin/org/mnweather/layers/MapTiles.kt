package org.mnweather.layers

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import kotlin.math.floor

/**
 * The map's real basemap: OpenStreetMap raster tiles, drawn in the same Web
 * Mercator as [MapViewport] and the temperature and air layers above them.
 * The placeholder grid stays underneath as the fallback, so an offline or
 * failed tile load still leaves a readable map with its dots and rings.
 *
 * OpenStreetMap's tile usage policy asks every request to say who is sending
 * it, so each tile carries a identifying User-Agent; a tile that fails is
 * simply left out.
 */

/** One 256 px tile, addressed by its zoom and its column and row in the tile grid. */
data class TileCoord(val z: Int, val x: Int, val y: Int)

/** OSM asks every tile request to say who is sending it. */
private const val USER_AGENT = "MongolianWeather/0.28.2.5 (Android weather app for Mongolia)"

private val tileClient by lazy {
    OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()
}

/** Tiles across the world at [zoom]: 2^zoom, clamped to the slippy map's useful range. */
fun tilesPerWorld(zoom: Double): Int = java.lang.Math.pow(2.0, zoom.coerceIn(0.0, 19.0)).toInt()

/** The zoom tiles are drawn at: the viewport's zoom, rounded down to a whole tile zoom. */
fun tileZoom(viewport: MapViewport): Int = viewport.zoom.coerceIn(0.0, 19.0).toInt()

/**
 * The tiles that intersect the canvas: every column and row its window covers.
 * Columns wrap around the world (so the antimeridian is crossed the short way),
 * rows clamp at the poles the Mercator projection cuts off.
 */
fun visibleTiles(viewport: MapViewport, widthPx: Int, heightPx: Int): List<TileCoord> {
    val z = tileZoom(viewport)
    val n = tilesPerWorld(viewport.zoom)
    val world = TILE_PX * n
    val cx = worldX(viewport.centerLon) * world
    val cy = worldY(viewport.centerLat) * world
    val x0 = floor((cx - widthPx / 2.0) / TILE_PX).toInt()
    val x1 = floor((cx + widthPx / 2.0) / TILE_PX).toInt()
    val y0 = floor((cy - heightPx / 2.0) / TILE_PX).toInt().coerceIn(0, n - 1)
    val y1 = floor((cy + heightPx / 2.0) / TILE_PX).toInt().coerceIn(0, n - 1)
    return buildList {
        for (y in y0..y1) {
            for (x in x0..x1) add(TileCoord(z, ((x % n) + n) % n, y))
        }
    }
}

/** Where tile [tile]'s top-left corner sits relative to the canvas centre, in px. */
fun tileOffsetPx(tile: TileCoord, viewport: MapViewport): Offset {
    val n = tilesPerWorld(tile.z.toDouble())
    val world = TILE_PX * n
    val dx = wrapHalf(tile.x / n.toDouble() - worldX(viewport.centerLon)) * world
    val dy = tile.y * TILE_PX - worldY(viewport.centerLat) * world
    return Offset(dx.toFloat(), dy.toFloat())
}

/** Draws the loaded tiles; the placeholder grid underneath shows through any gap. */
fun DrawScope.drawTiles(tiles: Map<TileCoord, ImageBitmap>, viewport: MapViewport) {
    val c = Offset(size.width / 2f, size.height / 2f)
    tiles.forEach { (tile, bitmap) -> drawImage(bitmap, topLeft = c + tileOffsetPx(tile, viewport)) }
}

/**
 * The tiles for the current viewport, downloaded and decoded off the main thread.
 * A drag or a pinch must not download on every frame: the fetch only re-runs when
 * the tile zoom or the tile holding the center changes, and the tiles already
 * loaded stay in a cache the drawing keeps using while the viewport moves.
 */
@Composable
fun rememberMapTiles(viewport: MapViewport, width: Dp, height: Dp): Map<TileCoord, ImageBitmap> {
    val density = LocalDensity.current
    val widthPx = with(density) { width.roundToPx() }
    val heightPx = with(density) { height.roundToPx() }
    val z = tileZoom(viewport)
    val n = tilesPerWorld(z.toDouble())
    val keyTileX = ((floor(worldX(viewport.centerLon) * n)).toInt() % n + n) % n
    val keyTileY = floor(worldY(viewport.centerLat) * n).toInt().coerceIn(0, n - 1)
    val cache = remember { mutableMapOf<TileCoord, ImageBitmap>() }
    val tiles by produceState(cache.toMap(), z, keyTileX, keyTileY, widthPx, heightPx) {
        val coords = visibleTiles(viewport, widthPx, heightPx)
        val fetched = withContext(Dispatchers.Default) {
            coroutineScope {
                coords.map { coord -> async { coord to runCatching { fetchTile(coord) }.getOrNull() } }
                    .map { it.await() }
                    .mapNotNull { (coord, tile) -> tile?.let { coord to it } }
            }
        }
        cache.putAll(fetched)
        value = cache.toMap()
    }
    return tiles
}

/** Downloads one tile and decodes it, off the main thread; null on any failure. */
private suspend fun fetchTile(coord: TileCoord): ImageBitmap? = withContext(Dispatchers.IO) {
    val request = Request.Builder()
        .url("https://tile.openstreetmap.org/${coord.z}/${coord.x}/${coord.y}.png")
        .header("User-Agent", USER_AGENT)
        .build()
    tileClient.newCall(request).execute().use { response ->
        val bytes = response.body?.bytes() ?: return@use null
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }
}