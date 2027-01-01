package org.mnweather

import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.Place
import org.mnweather.data.Places
import org.mnweather.data.isInMongolia
import org.mnweather.ui.map.GeoBox
import org.mnweather.ui.map.MapShapes
import org.mnweather.ui.map.Projection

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
}
