package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mnweather.data.Landmark
import org.mnweather.data.Landmarks
import org.mnweather.data.Place
import org.mnweather.data.Places

class LandmarksTest {
    private fun at(lat: Double, lon: Double, country: String? = null) = Place("x", lat = lat, lon = lon, country = country)

    @Test
    fun famousCitiesGetTheirLandmark() {
        assertEquals(Landmark.TEMPLE_OF_HEAVEN, Landmarks.forPlace(Places.china.first { it.nameEn == "Beijing" }))
        assertEquals(Landmark.SAINT_BASILS, Landmarks.forPlace(Places.russia.first { it.nameEn == "Moscow" }))
        assertEquals(Landmark.BAYTEREK, Landmarks.forPlace(Places.kazakhstan.first { it.nameEn == "Astana" }))
        // Searched places, as Open-Meteo returns them.
        assertEquals(Landmark.COLOSSEUM, Landmarks.forPlace(at(41.89193, 12.51133, "IT")))
        assertEquals(Landmark.BIG_BEN, Landmarks.forPlace(at(51.50853, -0.12574, "GB")))
        assertEquals(Landmark.EIFFEL_TOWER, Landmarks.forPlace(at(48.85341, 2.3488, "FR")))
    }

    @Test
    fun americanCities() {
        // Coordinates as Open-Meteo's search returns them.
        assertEquals(Landmark.STATUE_OF_LIBERTY, Landmarks.forPlace(at(40.71427, -74.00597, "US")))
        assertEquals(Landmark.GOLDEN_GATE, Landmarks.forPlace(at(37.77493, -122.41942, "US")))
        assertEquals(Landmark.CAPITOL, Landmarks.forPlace(at(38.89511, -77.03637, "US")))
        assertEquals(Landmark.SPACE_NEEDLE, Landmarks.forPlace(at(47.60621, -122.33207, "US")))
        assertEquals(Landmark.GATEWAY_ARCH, Landmarks.forPlace(at(38.62727, -90.19789, "US")))
        assertEquals(Landmark.WILLIS_TOWER, Landmarks.forPlace(at(41.85003, -87.65005, "US")))
        assertEquals(Landmark.PALMS, Landmarks.forPlace(at(34.05223, -118.24368, "US")))
        assertEquals(Landmark.PALMS, Landmarks.forPlace(at(25.77427, -80.19366, "US")))
        // Other American cities get the skyline; London, Ontario is in Canada and gets the houses.
        assertEquals(Landmark.SKYLINE, Landmarks.forPlace(at(29.76328, -95.36327, "US"))) // Houston
        assertEquals(Landmark.TOWN, Landmarks.forPlace(at(42.98339, -81.23304, "CA")))
    }

    @Test
    fun otherPlacesFallBackToTheirCountry() {
        assertEquals(Landmark.PAGODA, Landmarks.forPlace(Places.china.first { it.nameEn == "Shanghai" }))
        assertEquals(Landmark.ONION_DOMES, Landmarks.forPlace(Places.russia.first { it.nameEn == "Novosibirsk" }))
        assertEquals(Landmark.COLOSSEUM, Landmarks.forPlace(at(45.4642, 9.19, "IT"))) // Milan
        assertEquals(Landmark.TOWN, Landmarks.forPlace(at(35.6762, 139.6503, "JP")))
    }

    @Test
    fun steppeRegionsKeepTheGer() {
        Places.mongolia.forEach { assertEquals(it.nameEn, Landmark.GER, Landmarks.forPlace(it)) }
        listOf("Hohhot", "Hailar", "Xilinhot").forEach { name ->
            assertEquals(name, Landmark.GER, Landmarks.forPlace(Places.china.first { it.nameEn == name }))
        }
        listOf("Ulan-Ude", "Kyzyl", "Elista").forEach { name ->
            assertEquals(name, Landmark.GER, Landmarks.forPlace(Places.russia.first { it.nameEn == name }))
        }
        assertEquals(Landmark.GER, Landmarks.forPlace(Places.kazakhstan.first { it.nameEn == "Almaty" }))
    }

    @Test
    fun placesWithoutACountryBorrowANearbyOne() {
        // A spot on the steppe named only by coordinates, 60 km from Erdenet.
        assertEquals(Landmark.GER, Landmarks.forPlace(at(49.5, 104.5)))
        assertEquals(Landmark.TOWN, Landmarks.forPlace(at(0.0, -30.0)))
    }
}
