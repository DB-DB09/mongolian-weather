package org.mnweather.data

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import org.mnweather.source.AccuWeatherSource
import org.mnweather.source.FetchException
import org.mnweather.source.NamemSource
import org.mnweather.source.OpenMeteoSource
import org.mnweather.source.WeatherSource

/**
 * Downloads weather from the chosen source, and air quality from its own chosen source.
 * Shared by the app and the home-screen widgets, which refresh on their own while the app
 * is closed.
 */
class WeatherRepository(store: SettingsStore, accuKey: () -> String) {
    val openMeteo = OpenMeteoSource()
    private val accu = AccuWeatherSource(apiKey = accuKey, locationKeys = store)
    private val namem = NamemSource(stations = store.namemStations, fallback = openMeteo)

    /** Weather and air quality together, for the widgets. */
    suspend fun fetch(place: Place, source: SourceId, airSource: AirSourceId): WeatherData = coroutineScope {
        val air = async { fetchAir(place, airSource) }
        fetchWeather(place, source).copy(air = air.await())
    }

    suspend fun fetchWeather(place: Place, source: SourceId): WeatherData = sourceFor(source).fetch(place)

    /**
     * Air quality is optional: if every source fails, only its card is hidden. When NAMEM is
     * chosen, Open-Meteo is asked at the same time, and stands in (marked as such) if NAMEM
     * doesn't answer within [NAMEM_AIR_WAIT_MILLIS] or has no air station near the place.
     */
    suspend fun fetchAir(place: Place, airSource: AirSourceId): AirQuality? =
        pickAir(airSource, model = { openMeteo.fetchAir(place) }, measured = { namem.fetchAir(place) })

    private fun sourceFor(id: SourceId): WeatherSource = when (id) {
        SourceId.OPEN_METEO -> openMeteo
        SourceId.ACCUWEATHER -> accu
        SourceId.NAMEM -> namem
    }

    companion object {
        /** NAMEM's other services answer in about a second; its air service hangs when it is down. */
        const val NAMEM_AIR_WAIT_MILLIS = 8_000L

        /**
         * Open-Meteo's [model], or NAMEM's [measured] reading when that is chosen. The model is
         * asked at the same time and stands in, marked as such, when NAMEM fails, has no station
         * near, or hasn't answered within [waitMillis].
         */
        suspend fun pickAir(
            airSource: AirSourceId,
            model: suspend () -> AirQuality?,
            measured: suspend () -> AirQuality?,
            waitMillis: Long = NAMEM_AIR_WAIT_MILLIS,
        ): AirQuality? = coroutineScope {
            val modelled = async { orNull(model) }
            if (airSource == AirSourceId.OPEN_METEO) return@coroutineScope modelled.await()
            val reading = withTimeoutOrNull(waitMillis) { orNull(measured) }
            reading?.also { modelled.cancel() } ?: modelled.await()?.copy(standInFor = AirSourceId.NAMEM.id)
        }

        private suspend fun <T> orNull(block: suspend () -> T): T? = try {
            block()
        } catch (_: FetchException) {
            null
        }
    }
}
