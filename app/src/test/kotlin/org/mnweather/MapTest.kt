package org.mnweather

import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.Place
import org.mnweather.data.Places
import org.mnweather.data.TemperaturePoint
import org.mnweather.data.TemperatureSpots
import org.mnweather.data.isInMongolia
import org.mnweather.source.FetchError
import org.mnweather.source.FetchException
import org.mnweather.source.OpenMeteoSource
import org.mnweather.ui.map.GeoBox
import org.mnweather.ui.map.MapShapes
import org.mnweather.ui.map.Projection
import org.mnweather.ui.map.TemperatureBands
import org.mnweather.ui.map.temperatureAt
import org.mnweather.ui.map.temperatureColor

class MapTest {
    @Test fun theWholeCountryFitsTheMap() {
        val projection = Projection(GeoBox.MONGOLIA, Size(1000f, 526f))
        val country = MapShapes.mongolia.single { it.kind == "country" }
        country.points.forEach { p ->
            val o = projection.at(p.x, p.y)
            assertTrue("${p.x},${p.y} -> $o", o.x in 0f..1000f && o.y in 0f..526f)
        }
        assertEquals(7, MapShapes.mongolia.count { it.kind == "lake" })
        assertTrue(MapShapes.mongolia.count { it.kind == "border" } > 20)
    }

    @Test fun northIsUpAndEastIsRight() {
        val projection = Projection(GeoBox.MONGOLIA, Size(1000f, 526f))
        val ub = projection.at(47.92, 106.92)
        val khovd = projection.at(48.0, 91.64)
        val gobi = projection.at(43.57, 104.42)
        assertTrue(khovd.x < ub.x)
        assertTrue(gobi.y > ub.y)
    }

    @Test fun onlyMongolianCitiesHaveTheMap() {
        assertTrue(Places.mongolia.all { it.isInMongolia() })
        assertTrue(Places.china.none { it.isInMongolia() })
        assertTrue("coordinates alone", Place("47.9", lat = 47.9, lon = 106.9).isInMongolia())
        assertFalse(Place("0", lat = 0.0, lon = 0.0).isInMongolia())
    }

    private fun reply(temp: (Int) -> String) =
        TemperatureSpots.all.indices.joinToString(",", "[", "]") { """{"latitude":1,"current":{"time":1798803900,"interval":900,"temperature_2m":${temp(it)}}}""" }

    @Test fun readsEverySpotsTemperatureInOrder() {
        val report = OpenMeteoSource.parseTemperatures(reply { if (it == 1) "null" else "-$it" }, 5L)
        assertEquals(1798803900L, report.atSec)
        assertEquals(TemperatureSpots.all.size - 1, report.points.size)
        assertEquals("Ulaanbaatar", report.points.first().city?.nameEn)
        assertEquals("Erdenet", report.points[1].city?.nameEn)
        assertEquals(-2.0, report.points[1].tempC, 0.0)
        for (bad in listOf("[]", "{}", reply { "null" })) {
            try {
                OpenMeteoSource.parseTemperatures(bad, 0L)
                throw AssertionError("expected failure: $bad")
            } catch (e: FetchException) {
                assertEquals(FetchError.BAD_DATA, e.kind)
            }
        }
    }

    @Test fun theFieldFollowsItsPoints() {
        val points = listOf(TemperaturePoint(50.0, 90.0, -30.0, null), TemperaturePoint(44.0, 115.0, 10.0, null))
        assertEquals(-30.0, temperatureAt(points, 50.0, 90.0), 0.5)
        assertEquals(10.0, temperatureAt(points, 44.0, 115.0), 0.5)
        assertTrue(temperatureAt(points, 47.0, 102.0) in -25.0..5.0)
    }

    @Test fun everyTemperatureHasAColor() {
        assertEquals(TemperatureBands.first(), temperatureColor(-55.0))
        assertEquals(TemperatureBands.last(), temperatureColor(45.0))
        assertEquals(temperatureColor(-11.0), temperatureColor(-9.0))
        assertEquals(TemperatureBands.size, TemperatureBands.distinct().size)
    }

    @Test fun thePointUnderATapIsWhereItWasDrawn() {
        val projection = Projection(GeoBox.MONGOLIA, Size(1000f, 526f))
        val back = projection.geo(projection.at(47.92, 106.92))
        assertEquals(106.92f, back.x, 0.001f)
        assertEquals(47.92f, back.y, 0.001f)
    }
}
