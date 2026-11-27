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
        assertEquals(Landmark.LUJIAZUI, Landmarks.forPlace(Places.china.first { it.nameEn == "Shanghai" }))
        // Pudong, as a searched place.
        assertEquals(Landmark.LUJIAZUI, Landmarks.forPlace(at(31.2397, 121.4998, "CN")))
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
    fun asiaEuropeAndUlaanbaatar() {
        assertEquals(Landmark.CHINGGIS_STATUE, Landmarks.forPlace(at(47.80, 107.53, "MN")))
        assertEquals(Landmark.TOKYO_TOWER, Landmarks.forPlace(at(35.6895, 139.69171, "JP")))
        assertEquals(Landmark.TORII, Landmarks.forPlace(at(34.69374, 135.50218, "JP"))) // Osaka
        assertEquals(Landmark.N_SEOUL_TOWER, Landmarks.forPlace(at(37.566, 126.9784, "KR")))
        assertEquals(Landmark.KOREAN_PALACE_GATE, Landmarks.forPlace(at(35.10168, 129.03004, "KR"))) // Busan
        assertEquals(Landmark.MOSQUE, Landmarks.forPlace(at(41.01384, 28.94966, "TR")))
        assertEquals(Landmark.MOSQUE, Landmarks.forPlace(at(39.91987, 32.85427, "TR"))) // Ankara
        assertEquals(Landmark.BURJ_KHALIFA, Landmarks.forPlace(at(25.07725, 55.30927, "AE")))
        assertEquals(Landmark.BRANDENBURG_GATE, Landmarks.forPlace(at(52.52437, 13.41053, "DE")))
        assertEquals(Landmark.BRANDENBURG_GATE, Landmarks.forPlace(at(48.13743, 11.57549, "DE"))) // Munich
        assertEquals(Landmark.SAGRADA_FAMILIA, Landmarks.forPlace(at(41.38879, 2.15899, "ES")))
        assertEquals(Landmark.CANAL_HOUSES, Landmarks.forPlace(at(52.37403, 4.88969, "NL")))
        assertEquals(Landmark.WINDMILL, Landmarks.forPlace(at(51.9225, 4.47917, "NL"))) // Rotterdam
    }

    @Test
    fun otherPlacesFallBackToTheirCountry() {
        assertEquals(Landmark.PAGODA, Landmarks.forPlace(Places.china.first { it.nameEn == "Guangzhou" }))
        assertEquals(Landmark.ONION_DOMES, Landmarks.forPlace(Places.russia.first { it.nameEn == "Novosibirsk" }))
        assertEquals(Landmark.COLOSSEUM, Landmarks.forPlace(at(45.4642, 9.19, "IT"))) // Milan
        assertEquals(Landmark.TOWN, Landmarks.forPlace(at(-1.28333, 36.81667, "KE"))) // Nairobi
    }

    @Test
    fun steppeRegionsKeepTheGer() {
        // Every Mongolian city without its own sight, including Zuunmod 24 km from the capital.
        val ownSights = setOf("Ulaanbaatar", "Darkhan", "Kharkhorin", "Mörön")
        Places.mongolia.filter { it.nameEn !in ownSights }
            .forEach { assertEquals(it.nameEn, Landmark.GER, Landmarks.forPlace(it)) }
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

    @Test
    fun ulaanbaatarChangesPictureEachDay() {
        val start = java.time.LocalDate.of(2026, 11, 27)
        val days = (0L until Landmarks.ulaanbaatar.size * 2L).map { Landmarks.forPlace(Places.ULAANBAATAR, start.plusDays(it)) }
        // Every picture appears, in order, and the cycle repeats.
        assertEquals(Landmarks.ulaanbaatar.toSet(), days.toSet())
        assertEquals(days.take(Landmarks.ulaanbaatar.size), days.drop(Landmarks.ulaanbaatar.size))
        // The same day always gives the same picture.
        assertEquals(Landmarks.forPlace(Places.ULAANBAATAR, start), Landmarks.forPlace(Places.ULAANBAATAR, start))
    }

    @Test
    fun mongolianCitiesWithTheirOwnSight() {
        assertEquals(Landmark.MORIN_KHUUR, Landmarks.forPlace(Places.mongolia.first { it.nameEn == "Darkhan" }))
        assertEquals(Landmark.ERDENE_ZUU, Landmarks.forPlace(Places.mongolia.first { it.nameEn == "Kharkhorin" }))
        // Erdene Zuu itself, just outside the town, as a searched place.
        assertEquals(Landmark.ERDENE_ZUU, Landmarks.forPlace(at(47.2022, 102.8433, "MN")))
        assertEquals(Landmark.DEER_STONES, Landmarks.forPlace(Places.mongolia.first { it.nameEn == "Mörön" }))
        // Uushigiin Uver itself, west of the town.
        assertEquals(Landmark.DEER_STONES, Landmarks.forPlace(at(49.655, 99.93, "MN")))
    }
}
