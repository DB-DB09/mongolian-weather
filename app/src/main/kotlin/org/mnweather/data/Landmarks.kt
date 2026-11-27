package org.mnweather.data

import java.time.LocalDate

/** The building that stands in the weather picture, chosen by city, then by country. */
enum class Landmark {
    /** Mongolia, and Mongolian and Turkic steppe regions next to it. */
    GER,
    /** Beijing: the Hall of Prayer for Good Harvests at the Temple of Heaven. */
    TEMPLE_OF_HEAVEN,
    /** The rest of China. */
    PAGODA,
    /** Shanghai: the Lujiazui skyline across the Huangpu, with the Oriental Pearl Tower. */
    LUJIAZUI,
    /** Moscow: Saint Basil's Cathedral. */
    SAINT_BASILS,
    /** The rest of Russia: a white church with golden onion domes. */
    ONION_DOMES,
    /** Astana: the Bayterek tower. */
    BAYTEREK,
    /** Rome and Italy. */
    COLOSSEUM,
    /** London and the United Kingdom. */
    BIG_BEN,
    /** Paris and France. */
    EIFFEL_TOWER,
    /** New York: the Statue of Liberty. */
    STATUE_OF_LIBERTY,
    /** San Francisco: the Golden Gate Bridge. */
    GOLDEN_GATE,
    /** Washington, D.C.: the Capitol. */
    CAPITOL,
    /** Seattle: the Space Needle. */
    SPACE_NEEDLE,
    /** St. Louis: the Gateway Arch. */
    GATEWAY_ARCH,
    /** Chicago: Willis Tower and its neighbours. */
    WILLIS_TOWER,
    /** Los Angeles, Miami and Honolulu: palm trees and low pastel buildings. */
    PALMS,
    /** The rest of the United States: downtown skyscrapers. */
    SKYLINE,
    /** Tokyo: Tokyo Tower. */
    TOKYO_TOWER,
    /** The rest of Japan: a torii gate with Mount Fuji behind. */
    TORII,
    /** Seoul: N Seoul Tower on Namsan. */
    N_SEOUL_TOWER,
    /** The rest of South Korea: a palace gate like Gwanghwamun. */
    KOREAN_PALACE_GATE,
    /** Istanbul and Turkey: a domed mosque with minarets. */
    MOSQUE,
    /** Dubai and the United Arab Emirates: Burj Khalifa. */
    BURJ_KHALIFA,
    /** Berlin and Germany: the Brandenburg Gate. */
    BRANDENBURG_GATE,
    /** Barcelona and Spain: the Sagrada Família. */
    SAGRADA_FAMILIA,
    /** Amsterdam: tall gabled canal houses. */
    CANAL_HOUSES,
    /** The rest of the Netherlands: a windmill. */
    WINDMILL,
    /** Ulaanbaatar: the Zaisan memorial on its hill. */
    ZAISAN,
    /** Ulaanbaatar: Migjid Janraisig Süm, the tall white temple of Gandan Monastery. */
    GANDAN,
    /** Ulaanbaatar: the Government Palace on Sükhbaatar Square, with its Chinggis Khaan colonnade. */
    GOVERNMENT_PALACE,
    /** Ulaanbaatar: the Blue Sky Tower, a sail of blue glass by Sükhbaatar Square. */
    BLUE_SKY_TOWER,
    /** Darkhan: the Morin Khuur statue, a giant horse-head fiddle. */
    MORIN_KHUUR,
    /** Kharkhorin: Erdene Zuu Monastery's long white wall of stupas, with its temple roofs behind. */
    ERDENE_ZUU,
    /** Mörön: the Bronze Age deer stones of Uushigiin Uver. */
    DEER_STONES,
    /** Around Tsonjin Boldog: the Chinggis Khaan equestrian statue. */
    CHINGGIS_STATUE,
    /** Anywhere without its own picture: a few low houses. */
    TOWN,
}

object Landmarks {
    /** A city and its pictures. With more than one, the picture changes each day. */
    private class CityPicture(val lat: Double, val lon: Double, val landmarks: List<Landmark>, val km: Double = CITY_KM) {
        constructor(lat: Double, lon: Double, landmark: Landmark, km: Double = CITY_KM) : this(lat, lon, listOf(landmark), km)

        fun on(date: LocalDate) = landmarks[Math.floorMod(date.toEpochDay(), landmarks.size.toLong()).toInt()]
    }

    /** Ulaanbaatar's sights, one a day in this order. */
    val ulaanbaatar = listOf(Landmark.ZAISAN, Landmark.GANDAN, Landmark.GOVERNMENT_PALACE, Landmark.BLUE_SKY_TOWER)

    /** A place within this distance of a city's centre counts as that city. */
    const val CITY_KM = 40.0

    private val cities = listOf(
        // Small radii, so towns near Ulaanbaatar such as Zuunmod keep the ger.
        CityPicture(47.9184, 106.9177, ulaanbaatar, km = 20.0), // Ulaanbaatar
        CityPicture(47.8081, 107.5364, Landmark.CHINGGIS_STATUE, km = 15.0), // Tsonjin Boldog
        // Other Mongolian cities with a sight of their own; the rest keep the ger.
        CityPicture(49.4867, 105.9228, Landmark.MORIN_KHUUR, km = 15.0), // Darkhan
        CityPicture(47.1975, 102.8238, Landmark.ERDENE_ZUU, km = 15.0), // Kharkhorin
        // Wide enough to take in Uushigiin Uver, about 20 km west of the town.
        CityPicture(49.6342, 100.1625, Landmark.DEER_STONES, km = 25.0), // Mörön
        CityPicture(39.9042, 116.4074, Landmark.TEMPLE_OF_HEAVEN), // Beijing
        CityPicture(31.2304, 121.4737, Landmark.LUJIAZUI), // Shanghai
        CityPicture(55.7558, 37.6173, Landmark.SAINT_BASILS), // Moscow
        CityPicture(51.1694, 71.4491, Landmark.BAYTEREK), // Astana
        CityPicture(41.9028, 12.4964, Landmark.COLOSSEUM), // Rome
        CityPicture(51.5074, -0.1278, Landmark.BIG_BEN), // London
        CityPicture(48.8566, 2.3522, Landmark.EIFFEL_TOWER), // Paris
        CityPicture(40.7128, -74.0060, Landmark.STATUE_OF_LIBERTY), // New York
        CityPicture(37.7749, -122.4194, Landmark.GOLDEN_GATE), // San Francisco
        CityPicture(38.9072, -77.0369, Landmark.CAPITOL), // Washington, D.C.
        CityPicture(47.6062, -122.3321, Landmark.SPACE_NEEDLE), // Seattle
        CityPicture(38.6270, -90.1994, Landmark.GATEWAY_ARCH), // St. Louis
        CityPicture(41.8781, -87.6298, Landmark.WILLIS_TOWER), // Chicago
        CityPicture(34.0522, -118.2437, Landmark.PALMS), // Los Angeles
        CityPicture(25.7617, -80.1918, Landmark.PALMS), // Miami
        CityPicture(21.3069, -157.8583, Landmark.PALMS), // Honolulu
        CityPicture(35.6762, 139.6503, Landmark.TOKYO_TOWER), // Tokyo
        CityPicture(37.5665, 126.9780, Landmark.N_SEOUL_TOWER), // Seoul
        CityPicture(41.0082, 28.9784, Landmark.MOSQUE), // Istanbul
        CityPicture(25.2048, 55.2708, Landmark.BURJ_KHALIFA), // Dubai
        CityPicture(52.5200, 13.4050, Landmark.BRANDENBURG_GATE), // Berlin
        CityPicture(41.3874, 2.1686, Landmark.SAGRADA_FAMILIA), // Barcelona
        CityPicture(52.3676, 4.9041, Landmark.CANAL_HOUSES), // Amsterdam
    )

    /** Built-in cities outside Mongolia where the ger belongs: Inner Mongolia, Buryatia, Tuva, Kalmykia. */
    private val gerCities = setOf(
        "Hohhot", "Baotou", "Ordos", "Hailar", "Erenhot", "Chifeng", "Xilinhot", "Tongliao",
        "Ulan-Ude", "Kyakhta", "Kyzyl", "Elista",
    )

    private val countries = mapOf(
        "MN" to Landmark.GER,
        // Kazakh yurts are the same kind of round felt tent.
        "KZ" to Landmark.GER,
        "CN" to Landmark.PAGODA,
        "RU" to Landmark.ONION_DOMES,
        "IT" to Landmark.COLOSSEUM,
        "GB" to Landmark.BIG_BEN,
        "FR" to Landmark.EIFFEL_TOWER,
        "US" to Landmark.SKYLINE,
        "JP" to Landmark.TORII,
        "KR" to Landmark.KOREAN_PALACE_GATE,
        "TR" to Landmark.MOSQUE,
        "AE" to Landmark.BURJ_KHALIFA,
        "DE" to Landmark.BRANDENBURG_GATE,
        "ES" to Landmark.SAGRADA_FAMILIA,
        "NL" to Landmark.WINDMILL,
    )

    /** The picture for [place] on [date]: the same all day, so home and widgets agree. */
    fun forPlace(place: Place, date: LocalDate = LocalDate.now()): Landmark {
        cities.firstOrNull { distanceKm(place.lat, place.lon, it.lat, it.lon) <= it.km }?.let { return it.on(date) }
        Places.all.firstOrNull { it.nameEn in gerCities && distanceKm(place.lat, place.lon, it.lat, it.lon) <= CITY_KM }
            ?.let { return Landmark.GER }
        // Places saved by older versions, or named only by coordinates, may have no country:
        // borrow it from a built-in city nearby.
        val country = place.country ?: Places.nearest(place.lat, place.lon, NEARBY_COUNTRY_KM)?.country
        return countries[country] ?: Landmark.TOWN
    }

    private const val NEARBY_COUNTRY_KM = 250.0
}
