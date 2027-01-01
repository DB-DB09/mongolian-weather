package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.Landmark
import org.mnweather.data.Landmark.*
import org.mnweather.data.Landmarks
import org.mnweather.data.Place
import org.mnweather.data.Places

class LandmarksTest {
    private fun at(lat: Double, lon: Double, country: String? = null) = Place("x", lat = lat, lon = lon, country = country)

    private fun builtIn(name: String) = Places.all.first { it.nameEn == name }

    private fun check(place: Place, vararg expected: Landmark) =
        assertEquals("${place.nameEn} ${place.lat} ${place.lon}", expected.toList(), Landmarks.picturesOf(place))

    @Test
    fun everyProvinceCentreButChoirHasItsOwnSight() {
        Places.mongolia.filter { it.nameEn != "Choir" }
            .forEach { assertTrue(it.nameEn, GER !in Landmarks.picturesOf(it)) }
        check(builtIn("Choir"), GER)
        check(builtIn("Darkhan"), MORIN_KHUUR)
        check(builtIn("Erdenet"), ERDENET_MINE)
        check(builtIn("Kharkhorin"), ERDENE_ZUU)
        check(builtIn("Mörön"), DEER_STONES, KHUVSGUL_LAKE)
        check(builtIn("Ölgii"), EAGLE_HUNTER, ALTAI_PEAKS)
        check(builtIn("Dalanzadgad"), FLAMING_CLIFFS, KHONGOR_DUNES)
        // Only 24 km from the capital, but with a monastery of its own.
        check(builtIn("Zuunmod"), MANZUSHIR)
    }

    @Test
    fun mongolianSightsAwayFromTowns() {
        check(at(47.80, 107.53, "MN"), CHINGGIS_STATUE)
        check(at(47.2022, 102.8433, "MN"), ERDENE_ZUU) // the monastery itself
        check(at(49.655, 99.93, "MN"), DEER_STONES, KHUVSGUL_LAKE) // Uushigiin Uver
        check(at(47.9078, 107.4225, "MN"), TURTLE_ROCK)
        check(at(50.4420, 100.1600, "MN"), KHUVSGUL_LAKE) // Khatgal
        check(at(51.3550, 99.3600, "MN"), REINDEER_CAMP) // Tsagaannuur
        check(at(44.1386, 103.7277, "MN"), FLAMING_CLIFFS)
    }

    @Test
    fun neighbouringCities() {
        check(builtIn("Beijing"), TEMPLE_OF_HEAVEN, GREAT_WALL)
        check(builtIn("Shanghai"), LUJIAZUI)
        check(at(31.2397, 121.4998, "CN"), LUJIAZUI) // Pudong, as a searched place
        check(builtIn("Hohhot"), FIVE_PAGODAS)
        check(builtIn("Lhasa"), POTALA)
        check(builtIn("Hong Kong"), HONG_KONG)
        check(builtIn("Shenzhen"), PAGODA)
        check(builtIn("Moscow"), SAINT_BASILS)
        check(builtIn("Ulan-Ude"), LENIN_HEAD)
        check(builtIn("Irkutsk"), BAIKAL)
        check(builtIn("Yekaterinburg"), ONION_DOMES)
        check(builtIn("Astana"), BAYTEREK)
        check(builtIn("Almaty"), ASCENSION_CATHEDRAL)
        // Steppe cities without a sight here keep the ger.
        listOf("Baotou", "Hailar", "Xilinhot", "Kyakhta", "Semey").forEach { check(builtIn(it), GER) }
    }

    @Test
    fun worldCities() {
        // Coordinates as Open-Meteo's search returns them.
        check(at(40.71427, -74.00597, "US"), STATUE_OF_LIBERTY, BROOKLYN_BRIDGE)
        check(at(37.77493, -122.41942, "US"), GOLDEN_GATE)
        check(at(34.05223, -118.24368, "US"), PALMS, HOLLYWOOD)
        check(at(25.77427, -80.19366, "US"), PALMS) // Miami
        check(at(36.17497, -115.13722, "US"), LAS_VEGAS)
        check(at(51.50853, -0.12574, "GB"), BIG_BEN, TOWER_BRIDGE)
        check(at(48.85341, 2.3488, "FR"), EIFFEL_TOWER, ARC_DE_TRIOMPHE)
        check(at(41.89193, 12.51133, "IT"), COLOSSEUM)
        check(at(45.43713, 12.33265, "IT"), VENICE)
        check(at(52.52437, 13.41053, "DE"), BRANDENBURG_GATE)
        check(at(48.13743, 11.57549, "DE"), NEUSCHWANSTEIN) // Munich
        check(at(35.6895, 139.69171, "JP"), TOKYO_TOWER)
        // Osaka and Kyoto are close together: the nearer one wins.
        check(at(34.69374, 135.50218, "JP"), OSAKA_CASTLE)
        check(at(35.02107, 135.75385, "JP"), GOLDEN_PAVILION)
        check(at(37.566, 126.9784, "KR"), N_SEOUL_TOWER)
        check(at(52.37403, 4.88969, "NL"), CANAL_HOUSES)
        check(at(43.10012, -79.06627, "CA"), NIAGARA)
    }

    @Test
    fun otherPlacesFallBackToTheirCountry() {
        check(at(29.76328, -95.36327, "US"), SKYLINE) // Houston
        check(at(42.98339, -81.23304, "CA"), CN_TOWER) // London, Ontario
        check(at(35.10168, 129.03004, "KR"), KOREAN_PALACE_GATE) // Busan
        check(at(43.06417, 141.34694, "JP"), TORII) // Sapporo
        check(at(39.91987, 32.85427, "TR"), MOSQUE) // Ankara
        check(at(51.9225, 4.47917, "NL"), WINDMILL) // Rotterdam
        check(at(-1.28333, 36.81667, "KE"), KILIMANJARO) // Nairobi
        check(at(30.06263, 31.24967, "EG"), PYRAMIDS)
        check(at(-33.86785, 151.20732, "AU"), SYDNEY_OPERA)
        check(at(-22.90642, -43.18223, "BR"), CHRIST_REDEEMER)
        check(at(9.05785, 7.49508, "NG"), TOWN) // Abuja
    }

    @Test
    fun placesWithoutACountryBorrowANearbyOne() {
        // A spot on the steppe named only by coordinates, 60 km from Erdenet.
        check(at(49.5, 104.5), GER)
        check(at(0.0, -30.0), TOWN)
    }

    @Test
    fun citiesWithSeveralPicturesChangeEachDay() {
        val start = java.time.LocalDate.of(2026, 11, 27)
        val n = Landmarks.ulaanbaatar.size
        val days = (0L until n * 2L).map { Landmarks.forPlace(Places.ULAANBAATAR, start.plusDays(it)) }
        // Every picture appears, in order, and the cycle repeats.
        assertEquals(Landmarks.ulaanbaatar.toSet(), days.toSet())
        assertEquals(days.take(n), days.drop(n))
    }
}
