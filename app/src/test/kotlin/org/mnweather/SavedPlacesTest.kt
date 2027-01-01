package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.AirQuality
import org.mnweather.data.AirSourceId
import org.mnweather.data.AppSettings
import org.mnweather.data.Condition
import org.mnweather.data.Current
import org.mnweather.data.NowSourceId
import org.mnweather.data.Places
import org.mnweather.data.SourceId
import org.mnweather.data.WeatherData
import org.mnweather.data.following
import org.mnweather.data.isCurrentFor
import org.mnweather.data.showing
import org.mnweather.data.stopAt
import org.mnweather.data.stops
import org.mnweather.data.swipedBy
import org.mnweather.data.withPlaceMoved
import org.mnweather.data.without
import org.mnweather.data.withoutHere

/** Saving, switching, reordering and removing cities. */
class SavedPlacesTest {
    private val ub = Places.ULAANBAATAR
    private val darkhan = Places.mongolia[1]
    private val erdenet = Places.mongolia[2]
    private val three = AppSettings().showing(ub).showing(darkhan).showing(erdenet)

    @Test fun choosingACitySavesItOnce() {
        assertEquals(listOf(ub, darkhan, erdenet), three.savedPlaces)
        assertEquals(erdenet, three.place)
        // The geocoder puts a city a few kilometres from where the built-in list does.
        val again = three.showing(ub.copy(lat = ub.lat + 0.05, lon = ub.lon + 0.05))
        assertEquals(3, again.savedPlaces.size)
    }

    @Test fun swipingGoesRoundInBothDirections() {
        assertEquals(ub, three.swipedBy(1).place)
        assertEquals(darkhan, three.swipedBy(-1).place)
        assertEquals(erdenet, three.swipedBy(1).swipedBy(-1).place)
    }

    @Test fun oneCityHasNowhereToSwipe() {
        val one = AppSettings().showing(ub)
        assertNull(one.stopAt(1))
        assertEquals(one, one.swipedBy(1))
    }

    @Test fun theDevicesLocationIsAStopThatIsFollowedAgain() {
        val here = Places.mongolia[5]
        val s = three.following(here)
        assertEquals(listOf(here, ub, darkhan, erdenet), s.stops())
        val away = s.swipedBy(1)
        assertEquals(ub, away.place)
        assertFalse(away.followLocation)
        val back = away.swipedBy(-1)
        assertEquals(here, back.place)
        assertTrue(back.followLocation)
        // It isn't added to the cities the user saved.
        assertEquals(three.savedPlaces, back.savedPlaces)
    }

    @Test fun aSavedCityTheDeviceIsInIsOneStop() {
        assertEquals(listOf(darkhan, ub, erdenet), three.following(darkhan).stops())
    }

    @Test fun removingTheShownCityShowsTheFirstLeft() {
        val s = three.without(erdenet)
        assertEquals(ub, s.place)
        assertEquals(listOf(ub, darkhan), s.savedPlaces)
        assertEquals(erdenet, three.without(ub).place)
    }

    @Test fun theLastCityCannotBeRemoved() {
        val one = AppSettings().showing(ub)
        assertEquals(one, one.without(ub))
    }

    @Test fun givingUpTheDevicesLocationKeepsWhatIsOnScreen() {
        val s = three.following(Places.mongolia[5]).withoutHere()
        assertEquals(Places.mongolia[5], s.place)
        assertEquals(4, s.stops().size)
        assertNull(s.herePlace)
        assertFalse(s.followLocation)
    }

    @Test fun movingChangesOnlyTheOrder() {
        assertEquals(listOf(erdenet, ub, darkhan), three.withPlaceMoved(2, 0).savedPlaces)
        assertEquals(three, three.withPlaceMoved(0, 3))
    }

    @Test fun savedWeatherIsReusedOnlyWhenCompleteRecentAndFromTheChosenSources() {
        val now = 10_000_000L
        val limit = 1_000L
        val w = WeatherData(
            timeZone = "UTC",
            current = Current(tempC = 0.0, condition = Condition.CLEAR, isDay = true),
            hourly = emptyList(),
            daily = emptyList(),
            air = AirQuality(usAqi = 10),
            fetchedAtMillis = now - 10,
            sourceId = SourceId.OPEN_METEO.id,
        )
        val s = AppSettings()
        assertTrue(w.isCurrentFor(s, now, limit))
        assertFalse(w.copy(fetchedAtMillis = now - limit).isCurrentFor(s, now, limit))
        assertFalse(w.copy(air = null).isCurrentFor(s, now, limit))
        assertFalse(w.isCurrentFor(s.copy(source = SourceId.NAMEM), now, limit))
        assertFalse(w.isCurrentFor(s.copy(airSource = AirSourceId.NAMEM), now, limit))
        assertFalse(w.isCurrentFor(s.copy(nowSource = NowSourceId.NAMEM), now, limit))
        // A source that was tried and stood in for still counts as the chosen one.
        val stoodIn = w.copy(air = AirQuality(usAqi = 10, standInFor = AirSourceId.NAMEM.id))
        assertTrue(stoodIn.isCurrentFor(s.copy(airSource = AirSourceId.NAMEM), now, limit))
    }
}
