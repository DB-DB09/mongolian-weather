package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.layers.MapViewport
import org.mnweather.layers.TILE_PX
import org.mnweather.layers.tileOffsetPx
import org.mnweather.layers.tileZoom
import org.mnweather.layers.tilesPerWorld
import org.mnweather.layers.visibleTiles
import org.mnweather.layers.worldPx
import kotlin.math.abs

/** The map's tile math: which tiles cover the canvas, where each sits, and how they wrap. */
class TilesTest {
    // Ulaanbaatar at the full screen's zoom, which frames a province.
    private val city = MapViewport(centerLat = 47.9, centerLon = 106.9, zoom = 7.0)

    @Test
    fun worldPixelsDoublePerZoom() {
        assertEquals(TILE_PX, worldPx(0.0), 0.0)
        assertEquals(2.0 * TILE_PX, worldPx(1.0), 0.0)
        assertEquals(4.0 * TILE_PX, worldPx(2.0), 0.0)
    }

    @Test
    fun tileZoomIsTheViewportZoomRoundedDownAndClamped() {
        assertEquals(7, tileZoom(MapViewport(zoom = 7.9)))
        assertEquals(0, tileZoom(MapViewport(zoom = -2.0)))
        assertEquals(19, tileZoom(MapViewport(zoom = 25.0)))
    }

    @Test
    fun visibleTilesCoverTheCanvasWithoutDuplicates() {
        val tiles = visibleTiles(city, 1000, 1000)
        assertTrue(tiles.isNotEmpty())
        assertTrue(tiles.all { it.z == 7 })
        assertEquals(tiles.size, tiles.distinct().size)
        // A 1000 px canvas at zoom 7 spans under five tiles across, so 6 x 6 is the cap.
        assertTrue(tiles.size <= 36)
    }

    @Test
    fun tileColumnsWrapAroundTheWorld() {
        // Centered just west of the antimeridian at a low zoom, with a canvas
        // wider than half the world: columns must wrap past 180° east.
        val near = MapViewport(centerLat = 0.0, centerLon = 179.0, zoom = 2.0)
        val tiles = visibleTiles(near, 4000, 256)
        assertTrue(tiles.any { it.x == 0 })
        assertTrue(tiles.all { it.x in 0 until tilesPerWorld(2.0) })
    }

    @Test
    fun rowsClampAtThePoles() {
        // Centered near the top of the Mercator world: rows stay inside the grid.
        val north = MapViewport(centerLat = 84.0, centerLon = 0.0, zoom = 3.0)
        val tiles = visibleTiles(north, 2000, 2000)
        assertTrue(tiles.isNotEmpty())
        assertTrue(tiles.all { it.y in 0 until tilesPerWorld(3.0) })
    }

    @Test
    fun everyTileSitsWithinTheCanvasPlusOneTile() {
        val widthPx = 900
        val heightPx = 900
        visibleTiles(city, widthPx, heightPx).forEach { tile ->
            val at = tileOffsetPx(tile, city)
            assertTrue(abs(at.x) <= widthPx / 2.0 + TILE_PX)
            assertTrue(abs(at.y) <= heightPx / 2.0 + TILE_PX)
        }
    }
}