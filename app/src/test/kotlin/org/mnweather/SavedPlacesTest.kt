package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.Place
import org.mnweather.data.Places
import org.mnweather.data.isNear
import org.mnweather.data.withPlaceAdded
import org.mnweather.data.withPlaceRemoved

/**
 * The saved-city list: choosing a city saves it, the same city twice stays one entry,
 * and removing takes only that city out.
 */
class SavedPlacesTest {
    private val ub = Places.ULAANBAATAR
    private val darkhan = Places.mongolia[1]

    /** The same city with slightly different coordinates, the way a built-in city and the geocoder differ. */
    private val ubFromGeocoder = ub.copy(lat = ub.lat + 0.05, lon = ub.lon + 0.05)

    @Test fun choosingACitySavesIt() {
        assertEquals(listOf(ub), emptyList<Place>().withPlaceAdded(ub))
    }

    @Test fun choosingTheSameCityAgainKeepsOneEntry() {
        assertEquals(1, listOf(ub).withPlaceAdded(ub).size)
        assertEquals(1, listOf(ub).withPlaceAdded(ubFromGeocoder).size)
    }

    @Test fun choosingASecondCityKeepsBoth() {
        assertEquals(listOf(darkhan, ub), listOf(darkhan).withPlaceAdded(ub))
    }

    @Test fun removingTakesOnlyTheChosenCity() {
        assertEquals(listOf(darkhan), listOf(ub, darkhan).withPlaceRemoved(ubFromGeocoder))
    }

    @Test fun nearMeansTheSameCityWithinTwentyKm() {
        assertTrue(ub.isNear(ubFromGeocoder))
        assertFalse(ub.isNear(darkhan))
    }
}