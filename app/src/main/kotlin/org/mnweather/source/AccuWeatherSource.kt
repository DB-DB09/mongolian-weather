@file:Suppress("PropertyName")

package org.mnweather.source

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.Serializable
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.mnweather.data.Condition
import org.mnweather.data.Current
import org.mnweather.data.Day
import org.mnweather.data.Hour
import org.mnweather.data.Place
import org.mnweather.data.SourceId
import org.mnweather.data.WeatherData
import kotlin.math.roundToInt

/**
 * AccuWeather developer API, using the user's own key. Endpoints and field names
 * follow breezy-weather's sources/accu. Uses 5-day and 12-hour forecasts because
 * those are what AccuWeather's free tier allows. Mongolian isn't one of
 * AccuWeather's languages, but the app shows its own text, so that doesn't matter.
 */
class AccuWeatherSource(
    private val apiKey: () -> String,
    private val locationKeys: LocationKeyCache,
    private val http: Http = Http(),
) : WeatherSource {

    override suspend fun fetch(place: Place): WeatherData {
        val key = apiKey().trim().ifEmpty { throw FetchException(FetchError.NO_KEY) }
        val location = resolveLocation(place, key)
        // The three requests are independent, so they run at the same time:
        // one round trip of waiting instead of three.
        return coroutineScope {
            val current = async { http.get(url("currentconditions/v1/${location.Key}", key, "details" to "true")) }
            val daily = async {
                http.get(url("forecasts/v1/daily/5day/${location.Key}", key, "details" to "true", "metric" to "true"))
            }
            val hourly = async {
                http.get(url("forecasts/v1/hourly/12hour/${location.Key}", key, "details" to "true", "metric" to "true"))
            }
            parse(
                location = location,
                currentBody = current.await(),
                dailyBody = daily.await(),
                hourlyBody = hourly.await(),
                nowMillis = System.currentTimeMillis(),
            )
        }
    }

    /** Looking up a location spends quota, so its result is kept per place. */
    private suspend fun resolveLocation(place: Place, key: String): AccuLocation {
        locationKeys.get(place.id)?.let { cached ->
            val parts = cached.split('|', limit = 2)
            if (parts.size == 2) return AccuLocation(parts[0], AccuTimeZone(parts[1]))
        }
        val location = decode<AccuLocation>(
            http.get(url("locations/v1/cities/geoposition/search", key, "details" to "false", "q" to "${place.lat},${place.lon}")),
        )
        locationKeys.put(place.id, "${location.Key}|${location.TimeZone.Name}")
        return location
    }

    /** Every value is URL-encoded, so a pasted key with stray characters can't break the request. */
    private fun url(path: String, key: String, vararg params: Pair<String, String>): String =
        BASE.toHttpUrl().newBuilder()
            .addPathSegments(path)
            .addQueryParameter("apikey", key)
            .addQueryParameter("language", "en")
            .apply { params.forEach { (name, value) -> addQueryParameter(name, value) } }
            .build()
            .toString()

    companion object {
        private const val BASE = "https://dataservice.accuweather.com"

        fun parse(
            location: AccuLocation,
            currentBody: String,
            dailyBody: String,
            hourlyBody: String,
            nowMillis: Long,
        ): WeatherData {
            val c = decode<List<AccuCurrent>>(currentBody).firstOrNull()
                ?: throw FetchException(FetchError.BAD_DATA)
            val temp = c.Temperature?.Metric?.Value ?: throw FetchException(FetchError.BAD_DATA)
            return WeatherData(
                timeZone = location.TimeZone.Name,
                current = Current(
                    tempC = temp,
                    feelsLikeC = c.RealFeelTemperature?.Metric?.Value,
                    humidityPct = c.RelativeHumidity?.toDouble(),
                    pressureHpa = c.Pressure?.Metric?.Value,
                    windMs = c.Wind?.Speed?.Metric?.Value?.let(::kmhToMs),
                    windFromDeg = c.Wind?.Direction?.Degrees?.toDouble(),
                    uvIndex = c.UVIndex?.toDouble(),
                    visibilityKm = c.Visibility?.Metric?.Value,
                    condition = iconToCondition(c.WeatherIcon),
                    isDay = c.IsDayTime ?: true,
                ),
                hourly = decode<List<AccuHour>>(hourlyBody).mapNotNull { h ->
                    Hour(
                        epochSec = h.EpochDateTime,
                        tempC = h.Temperature?.Value ?: return@mapNotNull null,
                        condition = iconToCondition(h.WeatherIcon),
                        isDay = h.IsDaylight ?: true,
                        precipPct = h.PrecipitationProbability,
                        feelsLikeC = h.RealFeelTemperature?.Value,
                        humidityPct = h.RelativeHumidity?.toDouble(),
                        windMs = h.Wind?.Speed?.Value?.let(::kmhToMs),
                        windFromDeg = h.Wind?.Direction?.Degrees?.toDouble(),
                        uvIndex = h.UVIndex?.toDouble(),
                        visibilityKm = h.Visibility?.Value,
                    )
                },
                daily = decode<AccuDaily>(dailyBody).DailyForecasts.mapNotNull { d ->
                    Day(
                        epochSec = d.EpochDate,
                        minC = d.Temperature?.Minimum?.Value ?: return@mapNotNull null,
                        maxC = d.Temperature.Maximum?.Value ?: return@mapNotNull null,
                        condition = iconToCondition(d.Day?.Icon),
                        precipPct = maxOf(
                            d.Day?.PrecipitationProbability ?: 0,
                            d.Night?.PrecipitationProbability ?: 0,
                        ),
                        uvMax = d.AirAndPollen.firstOrNull { it.Name == "UVIndex" }?.Value?.toDouble(),
                        sunriseSec = d.Sun?.EpochRise,
                        sunsetSec = d.Sun?.EpochSet,
                        feelsMinC = d.RealFeelTemperature?.Minimum?.Value,
                        feelsMaxC = d.RealFeelTemperature?.Maximum?.Value,
                        precipMm = listOfNotNull(d.Day?.TotalLiquid?.Value, d.Night?.TotalLiquid?.Value)
                            .takeIf { it.isNotEmpty() }?.sum(),
                        // The windier half of the day, and where that wind comes from.
                        windMaxMs = listOfNotNull(d.Day?.Wind, d.Night?.Wind)
                            .maxByOrNull { it.Speed?.Value ?: 0.0 }?.Speed?.Value?.let(::kmhToMs),
                        windFromDeg = listOfNotNull(d.Day?.Wind, d.Night?.Wind)
                            .maxByOrNull { it.Speed?.Value ?: 0.0 }?.Direction?.Degrees?.toDouble(),
                    )
                },
                fetchedAtMillis = nowMillis,
                sourceId = SourceId.ACCUWEATHER.id,
            )
        }

        fun kmhToMs(kmh: Double): Double = (kmh / 3.6 * 10).roundToInt() / 10.0

        /** https://developer.accuweather.com/weather-icons */
        fun iconToCondition(icon: Int?): Condition = when (icon) {
            1, 2, 30, 31, 33, 34 -> Condition.CLEAR
            3, 4, 6, 35, 36, 38 -> Condition.PARTLY_CLOUDY
            5, 37 -> Condition.HAZE
            7, 8 -> Condition.CLOUDY
            11 -> Condition.FOG
            12, 13, 14, 39, 40 -> Condition.RAIN
            18 -> Condition.HEAVY_RAIN
            15, 16, 17, 41, 42 -> Condition.THUNDERSTORM
            19, 20, 21, 43 -> Condition.SNOW
            22, 23, 44 -> Condition.HEAVY_SNOW
            25 -> Condition.HAIL
            24, 26, 29 -> Condition.SLEET
            32 -> Condition.WIND
            else -> Condition.CLOUDY
        }

        private inline fun <reified T> decode(body: String): T = try {
            sourceJson.decodeFromString<T>(body)
        } catch (_: kotlinx.serialization.SerializationException) {
            throw FetchException(FetchError.BAD_DATA)
        }
    }
}

@Serializable data class AccuLocation(val Key: String, val TimeZone: AccuTimeZone)

@Serializable data class AccuTimeZone(val Name: String)

@Serializable data class AccuValue(val Value: Double? = null)

@Serializable data class AccuMetric(val Metric: AccuValue? = null)

@Serializable data class AccuDirection(val Degrees: Int? = null)

@Serializable data class AccuWind(val Speed: AccuMetric? = null, val Direction: AccuDirection? = null)

@Serializable
data class AccuCurrent(
    val WeatherIcon: Int? = null,
    val IsDayTime: Boolean? = null,
    val Temperature: AccuMetric? = null,
    val RealFeelTemperature: AccuMetric? = null,
    val RelativeHumidity: Int? = null,
    val Wind: AccuWind? = null,
    val UVIndex: Int? = null,
    val Visibility: AccuMetric? = null,
    val Pressure: AccuMetric? = null,
)

@Serializable
data class AccuHour(
    val EpochDateTime: Long,
    val WeatherIcon: Int? = null,
    val IsDaylight: Boolean? = null,
    val Temperature: AccuValue? = null,
    val PrecipitationProbability: Int? = null,
    val RealFeelTemperature: AccuValue? = null,
    val RelativeHumidity: Int? = null,
    val Wind: AccuHourWind? = null,
    val UVIndex: Int? = null,
    val Visibility: AccuValue? = null,
)

/** The hourly forecast gives values directly, without the current conditions' Metric wrapper. */
@Serializable data class AccuHourWind(val Speed: AccuValue? = null, val Direction: AccuDirection? = null)

@Serializable data class AccuDaily(val DailyForecasts: List<AccuDay> = emptyList())

@Serializable
data class AccuDay(
    val EpochDate: Long,
    val Sun: AccuSun? = null,
    val Temperature: AccuTemperatureRange? = null,
    val RealFeelTemperature: AccuTemperatureRange? = null,
    val Day: AccuHalfDay? = null,
    val Night: AccuHalfDay? = null,
    val AirAndPollen: List<AccuAirAndPollen> = emptyList(),
)

@Serializable data class AccuSun(val EpochRise: Long? = null, val EpochSet: Long? = null)

@Serializable data class AccuTemperatureRange(val Minimum: AccuValue? = null, val Maximum: AccuValue? = null)

@Serializable
data class AccuHalfDay(
    val Icon: Int? = null,
    val PrecipitationProbability: Int? = null,
    val Wind: AccuHourWind? = null,
    val TotalLiquid: AccuValue? = null,
)

@Serializable data class AccuAirAndPollen(val Name: String? = null, val Value: Int? = null)
