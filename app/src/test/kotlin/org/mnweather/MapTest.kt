package org.mnweather

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.layers.MAX_LAT
import org.mnweather.layers.MN_LAT_MAX
import org.mnweather.layers.MN_LAT_MIN
import org.mnweather.layers.MN_LON_MAX
import org.mnweather.layers.MN_LON_MIN
import org.mnweather.layers.MapViewport
import org.mnweather.layers.mapPointPx
import org.mnweather.layers.panBy
import org.mnweather.layers.worldPx
import org.mnweather.layers.worldX
import org.mnweather.layers.worldY
import org.mnweather.layers.worldYToLat
import org.mnweather.layers.zoomAround
import org.mnweather.layers.zoomToFit
import org.mnweather.source.NamemSource
import java.time.Instant
import kotlin.math.abs

class MapTest {
    // Trimmed from the real bulk weather.gov.mn reply (obs/aws with an empty body), 2026-12-17:
    // one fresh reading as a number, one as text, one from a station that stopped measuring.
    private val bulk = """{"aws":[
        {"aimag_name":"Нийслэл","sum_name":"Улаанбаатар","sid":292,"lat":47.91845,"lon":106.8483,
         "ptu_date":"2026-12-17T12:50:02.000Z","ttt":-23},
        {"aimag_name":"Ховд","sum_name":"Чевенгур","sid":233,"lat":48.0,"lon":92.0,
         "ptu_date":"2020-01-01T00:00:00.000Z","ttt":-40},
        {"aimag_name":"Сэлэнгэ","sum_name":"Алтай","sid":217,"lat":48.3,"lon":89.5,
         "ptu_date":"2026-12-17T12:00:00.000Z","ttt":"-31.5"}]}"""
    private val now = Instant.parse("2026-12-17T13:00:00.000Z").toEpochMilli()

    // Shaped like the real agaar/multi reply: one station with the country's index,
    // one reporting only a concentration (not an index), one reporting nothing.
    private val air = """{"data":[
        {"lat":47.9,"lon":106.9,"elementList":[{"id":"pm25","unit":"АЧИ","current":3},{"id":"pm10","unit":"АЧИ","current":4}]},
        {"lat":48.0,"lon":92.0,"elementList":[{"id":"pm25","unit":"мкг/м3","current":50}]},
        {"lat":48.1,"lon":93.0,"elementList":[]}]}"""

    @Test
    fun airPointsKeepOnlyStationsWithAnIndex() {
        val points = NamemSource.parseAirPoints(air)
        assertEquals(1, points.size)
        val ub = points.first()
        assertEquals(47.9, ub.latitude, 1e-9)
        assertTrue(ub.value!! > 0) // a US AQI, not a concentration
    }

    @Test
    fun freshTempsAreKeptStaleOnesDropped() {
        val points = NamemSource.parseTemps(bulk, now)
        assertEquals(2, points.size) // the 2020 reading is years stale
        val ub = points.first { it.label == "Улаанбаатар" }
        assertEquals(47.91845, ub.latitude, 1e-9)
        assertEquals(-23.0, ub.value!!, 1e-9)
    }

    @Test
    fun textTempsAreReadAsWell() {
        val altai = NamemSource.parseTemps(bulk, now).first { it.label == "Алтай" }
        assertEquals(-31.5, altai.value!!, 1e-9)
    }

    @Test
    fun theCenterProjectsToZero() {
        val viewport = MapViewport(centerLat = 47.9, centerLon = 106.8)
        val at = mapPointPx(47.9, 106.8, viewport)
        assertEquals(0f, at.x, 0f)
        assertEquals(0f, at.y, 0f)
    }

    @Test
    fun eastIsRightAndNorthIsUp() {
        val viewport = MapViewport(centerLat = 47.9, centerLon = 106.8, zoom = 7.0)
        assertTrue(mapPointPx(47.9, 107.9, viewport).x > 0)
        assertTrue(mapPointPx(48.9, 106.8, viewport).y < 0) // screen y grows downward
    }

    @Test
    fun theAntimeridianTakesTheShortWay() {
        // 179°E looking at 177°W: four degrees east, not the long way around the world.
        val viewport = MapViewport(centerLat = 0.0, centerLon = 179.0, zoom = 3.0)
        assertTrue(abs(mapPointPx(0.0, -177.0, viewport).x) < 100f)
    }

    @Test
    fun worldYToLatUndoesWorldY() {
        for (lat in listOf(-80.0, -47.9, 0.0, 47.9, 80.0)) {
            assertEquals(lat, worldYToLat(worldY(lat)), 1e-6)
        }
    }

    @Test
    fun panByMovesTheCenterWithTheFinger() {
        val base = MapViewport(centerLat = 47.0, centerLon = 105.0, zoom = 2.0) // world = 1024 px
        assertEquals(base, base.panBy(0f, 0f))
        // Half a world wide in pixels is half the world in longitude, wrapping past 180°.
        assertEquals(-75.0, base.panBy(512f, 0f).centerLon, 1e-6)
        // Dragging down moves the view north: the center's latitude grows.
        assertTrue(base.panBy(0f, 256f).centerLat > base.centerLat)
        assertTrue(base.panBy(0f, -256f).centerLat < base.centerLat)
    }

    @Test
    fun zoomAroundKeepsThePointUnderTheFingers() {
        // The pinch point's spot on the map must stay under the pinch.
        val viewport = MapViewport(centerLat = 47.0, centerLon = 105.0, zoom = 4.0)
        val point = 48.5 to 107.0
        val at = mapPointPx(point.first, point.second, viewport)
        val canvasCenter = Offset(200f, 200f)
        val zoomed = viewport.zoomAround(1.6, canvasCenter + at, canvasCenter)
        val after = mapPointPx(point.first, point.second, zoomed)
        assertEquals(at.x, after.x, 1f)
        assertEquals(at.y, after.y, 1f)
        assertEquals(4.0 * 1.6, zoomed.zoom, 1e-9)
    }

    @Test
    fun zoomAroundStaysInsideTheSaneRange() {
        val c = Offset(200f, 200f)
        assertEquals(13.0, MapViewport(zoom = 12.0).zoomAround(2.0, c, c).zoom, 0.0)
        assertEquals(1.0, MapViewport(zoom = 2.0).zoomAround(0.1, c, c).zoom, 0.0)
    }

    @Test
    fun zoomToFitFramesTheWholeCountry() {
        // A card-sized canvas: roughly the home map card's proportions.
        val widthPx = 588
        val heightPx = 472
        val zoom = zoomToFit(MN_LAT_MIN, MN_LAT_MAX, MN_LON_MIN, MN_LON_MAX, widthPx, heightPx)
        assertTrue(zoom in 3.0..7.0)
        val vp = MapViewport(centerLat = 46.86, centerLon = 103.85, zoom = zoom)
        val px = worldPx(zoom)
        // Both sides of the country fit inside the canvas at the fitted zoom.
        assertTrue(px * abs(worldX(MN_LON_MAX) - worldX(MN_LON_MIN)) <= widthPx + 1e-6)
        assertTrue(px * abs(worldY(MN_LAT_MAX) - worldY(MN_LAT_MIN)) <= heightPx + 1e-6)
        // The country stays inside the Mercator band the projection allows.
        assertTrue(MN_LAT_MAX < MAX_LAT && MN_LAT_MIN > -MAX_LAT)
    }
}
