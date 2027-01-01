package org.mnweather.data

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import org.mnweather.source.AccuWeatherSource
import org.mnweather.source.AgaarSource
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
    private val agaar = AgaarSource()
    private val namem = NamemSource(stations = store.namemStations, fallback = openMeteo)

    /** Weather and air quality together, for the widgets. */
    suspend fun fetch(place: Place, s: AppSettings): WeatherData = coroutineScope {
        val air = async { fetchAir(place, s.airSource) }
        fetchWeather(place, s.source, s.nowSource).copy(air = air.await())
    }

    /**
     * The chosen source's weather. With [NowSourceId.NAMEM], the present comes from NAMEM's
     * nearest station instead, asked at the same time (NAMEM's own forecast already uses it).
     * Anything still missing is filled from Open-Meteo ([GapFill]), as Breezy Weather does.
     */
    suspend fun fetchWeather(place: Place, source: SourceId, nowSource: NowSourceId = NowSourceId.FORECAST): WeatherData =
        coroutineScope {
            val reading = if (nowSource == NowSourceId.NAMEM && source != SourceId.NAMEM) {
                async { withTimeoutOrNull(NAMEM_AIR_WAIT_MILLIS) { orNull { namem.fetchReading(place) } } }
            } else {
                null
            }
            // Open-Meteo is asked alongside any other source, to fill what that source lacks.
            val filler = if (source != SourceId.OPEN_METEO) async { orNull { openMeteo.fetch(place) } } else null
            val weather = sourceFor(source).fetch(place)
            val measured = if (reading == null) weather else withReading(weather, reading.await())
            filler?.await()?.let { GapFill.fill(measured, it) } ?: measured
        }

    /**
     * Air quality is optional: if every source fails, only its card is hidden. When stations are
     * chosen (agaar.mn or NAMEM), Open-Meteo is asked at the same time, and stands in (marked as
     * such) if they don't answer within [NAMEM_AIR_WAIT_MILLIS] or none is near the place.
     */
    suspend fun fetchAir(place: Place, airSource: AirSourceId): AirQuality? =
        pickAir(
            airSource.at(place),
            model = { openMeteo.fetchAir(place) },
            measured = { if (airSource == AirSourceId.AGAAR) agaar.fetchAir(place) else namem.fetchAir(place) },
        )

    private fun sourceFor(id: SourceId): WeatherSource = when (id) {
        SourceId.OPEN_METEO -> openMeteo
        SourceId.ACCUWEATHER -> accu
        SourceId.NAMEM -> namem
    }

    companion object {
        /** NAMEM's other services answer in about a second; its air service hangs when it is down. */
        const val NAMEM_AIR_WAIT_MILLIS = 8_000L

        /**
         * Open-Meteo's [model], or the stations' [measured] reading when that is chosen. The model is
         * asked at the same time and stands in, marked as such, when they fail, none is
         * near, or they haven't answered within [waitMillis].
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
            reading?.also { modelled.cancel() } ?: modelled.await()?.copy(standInFor = airSource.id)
        }

        /**
         * Lays a station's [reading] over the forecast's present. Only what the station measured
         * is replaced; UV, visibility and day or night stay the forecast's. The feels-like goes with
         * the temperature, so the forecast's isn't kept beside a measured temperature.
         */
        fun withReading(weather: WeatherData, reading: NamemSource.Reading?): WeatherData {
            if (reading == null) return weather.copy(nowStandInFor = NowSourceId.NAMEM.id)
            val c = weather.current
            val windMeasured = reading.windMs != null
            return weather.copy(
                current = c.copy(
                    tempC = reading.tempC,
                    feelsLikeC = reading.feelsLikeC,
                    humidityPct = reading.humidityPct ?: c.humidityPct,
                    pressureHpa = reading.pressureHpa ?: c.pressureHpa,
                    windMs = if (windMeasured) reading.windMs else c.windMs,
                    windFromDeg = if (windMeasured) reading.windFromDeg else c.windFromDeg,
                    condition = reading.condition ?: c.condition,
                ),
                nowSourceId = NowSourceId.NAMEM.id,
            )
        }

        private suspend fun <T> orNull(block: suspend () -> T): T? = try {
            block()
        } catch (_: FetchException) {
            null
        }
    }
}
