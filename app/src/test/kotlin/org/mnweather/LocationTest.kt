package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.Places
import org.mnweather.data.coordinateLabel
import org.mnweather.data.distanceKm

class LocationTest {
    @Test fun distance() {
        // Ulaanbaatar to Darkhan is about 180 km in a straight line.
        val km = distanceKm(47.9184, 106.9177, 49.4867, 105.9228)
        assertTrue("got $km", km in 170.0..200.0)
        assertEquals(0.0, distanceKm(47.0, 106.0, 47.0, 106.0), 1e-9)
    }

    @Test fun nearestBuiltInCity() {
        assertEquals("Ulaanbaatar", Places.nearest(47.95, 106.90, 25.0)?.nameEn)
        assertNull("the middle of the Pacific has no city nearby", Places.nearest(0.0, -160.0, 25.0))
    }

    @Test fun coordinateLabels() {
        assertEquals("47.92°N 106.92°E", coordinateLabel(47.9184, 106.9177))
        assertEquals("33.87°S 151.21°W", coordinateLabel(-33.8688, -151.2093))
    }
}
