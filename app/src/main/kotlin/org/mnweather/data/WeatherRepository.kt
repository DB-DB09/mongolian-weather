package org.mnweather.data

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.mnweather.source.AccuWeatherSource
import org.mnweather.source.FetchException
import org.mnweather.source.NamemSource
import org.mnweather.source.OpenMeteoSource
import org.mnweather.source.WeatherSource

/**
 * Downloads weather from the chosen source, with air quality alongside. Shared by the
 * app and the home-screen widgets, which refresh on their own while the app is closed.
 */
class WeatherRepository(store: SettingsStore, accuKey: () -> String) {
    val openMeteo = OpenMeteoSource()
    private val accu = AccuWeatherSource(apiKey = accuKey, locationKeys = store)
    private val namem = NamemSource(stations = store.namemStations, fallback = openMeteo)

    suspend fun fetch(place: Place, source: SourceId): WeatherData = coroutineScope {
        val weather = async { sourceFor(source).fetch(place) }
        // Air quality is optional: if it fails, only its card is hidden.
        val air = async {
            try {
                openMeteo.fetchAir(place)
            } catch (_: FetchException) {
                null
            }
        }
        weather.await().copy(air = air.await())
    }

    private fun sourceFor(id: SourceId): WeatherSource = when (id) {
        SourceId.OPEN_METEO -> openMeteo
        SourceId.ACCUWEATHER -> accu
        SourceId.NAMEM -> namem
    }
}
