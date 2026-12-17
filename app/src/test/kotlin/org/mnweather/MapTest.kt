package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.layers.MapViewport
import org.mnweather.layers.mapPointPx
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
}
