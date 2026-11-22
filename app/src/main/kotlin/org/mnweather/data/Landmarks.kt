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
