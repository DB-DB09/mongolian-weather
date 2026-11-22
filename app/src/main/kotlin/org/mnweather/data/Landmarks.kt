package org.mnweather.data

/** The building that stands in the weather picture, chosen by city, then by country. */
enum class Landmark {
    /** Mongolia, and Mongolian and Turkic steppe regions next to it. */
    GER,
    /** Beijing: the Hall of Prayer for Good Harvests at the Temple of Heaven. */
    TEMPLE_OF_HEAVEN,
    /** The rest of China. */
    PAGODA,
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
    /** Anywhere without its own picture: a few low houses. */
    TOWN,
}

object Landmarks {
    private class CityPicture(val lat: Double, val lon: Double, val landmark: Landmark)

    /** A place within this distance of a city's centre counts as that city. */
    const val CITY_KM = 40.0

    private val cities = listOf(
        CityPicture(39.9042, 116.4074, Landmark.TEMPLE_OF_HEAVEN), // Beijing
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
    )

    fun forPlace(place: Place): Landmark {
        cities.firstOrNull { distanceKm(place.lat, place.lon, it.lat, it.lon) <= CITY_KM }?.let { return it.landmark }
        Places.all.firstOrNull { it.nameEn in gerCities && distanceKm(place.lat, place.lon, it.lat, it.lon) <= CITY_KM }
            ?.let { return Landmark.GER }
        // Places saved by older versions, or named only by coordinates, may have no country:
        // borrow it from a built-in city nearby.
        val country = place.country ?: Places.nearest(place.lat, place.lon, NEARBY_COUNTRY_KM)?.country
        return countries[country] ?: Landmark.TOWN
    }

    private const val NEARBY_COUNTRY_KM = 250.0
}
