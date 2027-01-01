package org.mnweather.data

import org.mnweather.source.FetchError
import kotlin.math.roundToInt

/** What the map can show. */
enum class MapLayer { AIR, TEMPERATURE }

/** Everything the home screen's map shows besides the country itself. */
data class MapState(
    val layer: MapLayer = MapLayer.AIR,
    val air: AirReport? = null,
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

    companion object {
        const val ULAANBAATAR_DISTRICT = "11"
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
