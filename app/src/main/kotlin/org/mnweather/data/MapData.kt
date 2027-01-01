package org.mnweather.data

import org.mnweather.source.FetchError
import kotlin.math.roundToInt

/** What the map can show. */
enum class MapLayer { AIR, TEMPERATURE }

/** Everything the home screen's map shows besides the country itself. */
data class MapState(
    val air: AirReport? = null,
    val temperature: TemperatureReport? = null,
    /** Layers whose last download failed, and why. What was downloaded before stays on the map. */
    val errors: Map<MapLayer, FetchError> = emptyMap(),
)

/** One of agaar.mn's stations and its latest [index], on agaar.mn's own scale ([agaarLevel]). */
data class AirStation(
    val name: String,
    val lat: Double,
    val lon: Double,
    val index: Int,
    /** agaar.mn's number for the aimag or city it's in. */
    val district: String,
)

/** The temperature at one point; [city] is null between cities. */
data class TemperaturePoint(val lat: Double, val lon: Double, val tempC: Double, val city: Place?)

/** Temperatures across Mongolia at [atSec], for the map's colors and its cities' numbers. */
data class TemperatureReport(val atSec: Long, val points: List<TemperaturePoint>, val fetchedAtMillis: Long)

/** What agaar.mn's stations measured in the hour starting at [atSec]. */
data class AirReport(val atSec: Long, val stations: List<AirStation>, val fetchedAtMillis: Long) {
    val inUlaanbaatar: List<AirStation> get() = stations.filter { it.district == ULAANBAATAR_DISTRICT }

    /**
     * One reading for each aimag and for Ulaanbaatar, the average of its stations, since a
     * country-wide map has no room for a city's twenty.
     */
    fun byDistrict(): List<AirStation> = stations.groupBy { it.district }.map { (district, all) ->
        val index = all.map { it.index }.average().roundToInt()
        if (district == ULAANBAATAR_DISTRICT) {
            AirStation(Places.ULAANBAATAR.nameEn, Places.ULAANBAATAR.lat, Places.ULAANBAATAR.lon, index, district)
        } else {
            all.first().copy(index = index)
        }
    }

    /**
     * The index at [place], or null when no station is near. Ulaanbaatar itself gets the average
     * of its stations, the same number as on the map.
     */
    fun indexAt(place: Place): Int? {
        if (place.isNear(Places.ULAANBAATAR)) {
            byDistrict().firstOrNull { it.district == ULAANBAATAR_DISTRICT }?.let { return it.index }
        }
        return stations.map { it to distanceKm(place.lat, place.lon, it.lat, it.lon) }
            .minByOrNull { it.second }?.takeIf { it.second <= STATION_KM }?.first?.index
    }

    companion object {
        const val ULAANBAATAR_DISTRICT = "11"

        /** Farther than this, a station's air isn't the place's air. */
        private const val STATION_KM = 50.0
    }
}

/**
 * agaar.mn's level for an index, 0 to 5. Its index isn't the US AQI the rest of the app shows:
 * it has other limits (100 is 50 µg/m³ of PM2.5; see [Aqi]) and levels of 100 from there on.
 */
fun agaarLevel(index: Int): Int = when {
    index <= 50 -> 0
    index <= 100 -> 1
    index <= 200 -> 2
    index <= 300 -> 3
    index <= 400 -> 4
    else -> 5
}

/** Where the temperature map is measured: the cities, and a loose grid to fill in between them. */
object TemperatureSpots {
    class Spot(val lat: Double, val lon: Double, val city: Place?)

    /** Latitudes, and the longitudes on each that are inside Mongolia and away from any city. */
    private val grid = listOf(
        42.2 to listOf(104.0, 106.0),
        43.4 to listOf(97.0, 99.0, 101.0, 103.0, 107.0, 109.0, 111.0),
        44.6 to listOf(96.0, 98.0, 100.0, 102.0, 104.0, 106.0, 108.0),
        45.8 to listOf(91.0, 93.0, 95.0, 99.0, 105.0, 111.0, 113.0, 115.0),
        47.0 to listOf(92.0, 94.0, 98.0, 100.0, 106.0, 112.0, 116.0, 118.0),
        48.2 to listOf(89.0, 93.0, 95.0, 99.0, 105.0, 109.0, 111.0, 113.0),
        49.4 to listOf(94.0, 96.0, 98.0, 102.0, 108.0, 112.0, 114.0, 116.0),
        50.6 to listOf(93.0, 99.0, 101.0),
    )

    val all: List<Spot> = Places.mongolia.map { Spot(it.lat, it.lon, it) } +
        grid.flatMap { (lat, lons) -> lons.map { Spot(lat, it, null) } }
}
