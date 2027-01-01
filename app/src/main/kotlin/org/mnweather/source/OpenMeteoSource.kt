package org.mnweather.source

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.mnweather.data.AirHour
import org.mnweather.data.AirQuality
import org.mnweather.data.AppLang
import org.mnweather.data.Condition
import org.mnweather.data.Current
import org.mnweather.data.Day
import org.mnweather.data.Hour
import org.mnweather.data.Place
import org.mnweather.data.SourceId
import org.mnweather.data.TemperaturePoint
import org.mnweather.data.TemperatureReport
import org.mnweather.data.TemperatureSpots
import org.mnweather.data.WeatherData
import org.mnweather.data.WorldCities
import org.mnweather.data.hasCyrillic
import kotlin.math.roundToInt

/** Open-Meteo: free and needs no key. */
class OpenMeteoSource(private val http: Http = Http()) : WeatherSource {

    override suspend fun fetch(place: Place): WeatherData = parseForecast(
        http.get(
            "https://api.open-meteo.com/v1/forecast?timezone=auto&timeformat=unixtime&wind_speed_unit=ms" +
                "&latitude=${place.lat}&longitude=${place.lon}" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,pressure_msl," +
                "weather_code,wind_speed_10m,wind_direction_10m,uv_index,visibility,is_day" +
                "&hourly=temperature_2m,weather_code,precipitation_probability,is_day,apparent_temperature," +
                "relative_humidity_2m,pressure_msl,wind_speed_10m,wind_direction_10m,uv_index,visibility" +
                "&daily=temperature_2m_max,temperature_2m_min,weather_code,uv_index_max," +
                "precipitation_probability_max,sunrise,sunset,apparent_temperature_max,apparent_temperature_min," +
                "precipitation_sum,wind_speed_10m_max,wind_direction_10m_dominant&forecast_days=10",
        ),
        System.currentTimeMillis(),
    )

    /** Keyless, so it also supplies air quality when AccuWeather is the source. */
    suspend fun fetchAir(place: Place): AirQuality? = parseAir(
        http.get(
            "https://air-quality-api.open-meteo.com/v1/air-quality?timezone=auto&timeformat=unixtime" +
                "&latitude=${place.lat}&longitude=${place.lon}&current=us_aqi,pm2_5,pm10,ozone,nitrogen_dioxide,sulphur_dioxide,carbon_monoxide" +
                "&hourly=us_aqi,pm2_5,pm10&forecast_hours=24",
        ),
    )

    /** Every spot of the temperature map in one request. */
    suspend fun fetchTemperatures(): TemperatureReport = parseTemperatures(
        http.get(
            "https://api.open-meteo.com/v1/forecast?timeformat=unixtime&current=temperature_2m" +
                "&latitude=${TemperatureSpots.all.joinToString(",") { it.lat.toString() }}" +
                "&longitude=${TemperatureSpots.all.joinToString(",") { it.lon.toString() }}",
        ),
        System.currentTimeMillis(),
    )

    /**
     * The whole world's places, named in Mongolian where the geocoder can, otherwise in Latin
     * letters. Anything typed in Cyrillic is Mongolian, whatever language the app is in.
     */
    suspend fun search(query: String, lang: AppLang): List<Place> {
        val mongolian = lang == AppLang.CYRILLIC || query.hasCyrillic()
        return parseSearch(http.get(searchUrl(query, if (mongolian) "mn" else "en")))
    }

    private fun searchUrl(query: String, language: String): String =
        "$GEOCODER/search".toHttpUrl().newBuilder()
            .addQueryParameter("name", query)
            .addQueryParameter("count", "15")
            .addQueryParameter("language", language)
            .addQueryParameter("format", "json")
            .build().toString()

    companion object {
        private const val GEOCODER = "https://geocoding-api.open-meteo.com/v1"

        fun parseForecast(body: String, nowMillis: Long): WeatherData {
            val r = decode<ForecastDto>(body)
            val c = r.current
            val temp = c.temperature ?: throw FetchException(FetchError.BAD_DATA)
            return WeatherData(
                timeZone = r.timezone,
                current = Current(
                    tempC = temp,
                    feelsLikeC = c.apparent,
                    humidityPct = c.humidity,
                    pressureHpa = c.pressure,
                    windMs = c.windSpeed,
                    windFromDeg = c.windDirection,
                    uvIndex = c.uvIndex,
                    visibilityKm = c.visibility?.div(1000),
                    condition = wmoToCondition(c.weatherCode),
                    isDay = c.isDay != 0,
                ),
                hourly = r.hourly.time.indices.mapNotNull { i ->
                    val t = r.hourly.temperature.getOrNull(i) ?: return@mapNotNull null
                    Hour(
                        epochSec = r.hourly.time[i],
                        tempC = t,
                        condition = wmoToCondition(r.hourly.weatherCode.getOrNull(i)),
                        isDay = r.hourly.isDay.getOrNull(i) != 0,
                        precipPct = r.hourly.precipitation.getOrNull(i),
                        feelsLikeC = r.hourly.apparent.getOrNull(i),
                        humidityPct = r.hourly.humidity.getOrNull(i),
                        pressureHpa = r.hourly.pressure.getOrNull(i),
                        windMs = r.hourly.windSpeed.getOrNull(i),
                        windFromDeg = r.hourly.windDirection.getOrNull(i),
                        uvIndex = r.hourly.uvIndex.getOrNull(i),
                        visibilityKm = r.hourly.visibility.getOrNull(i)?.div(1000),
                    )
                },
                daily = r.daily.time.indices.mapNotNull { i ->
                    val min = r.daily.min.getOrNull(i) ?: return@mapNotNull null
                    val max = r.daily.max.getOrNull(i) ?: return@mapNotNull null
                    Day(
                        epochSec = r.daily.time[i],
                        minC = min,
                        maxC = max,
                        condition = wmoToCondition(r.daily.weatherCode.getOrNull(i)),
                        precipPct = r.daily.precipitation.getOrNull(i),
                        uvMax = r.daily.uvMax.getOrNull(i),
                        sunriseSec = r.daily.sunrise.getOrNull(i),
                        sunsetSec = r.daily.sunset.getOrNull(i),
                        feelsMinC = r.daily.apparentMin.getOrNull(i),
                        feelsMaxC = r.daily.apparentMax.getOrNull(i),
                        precipMm = r.daily.precipitationSum.getOrNull(i),
                        windMaxMs = r.daily.windMax.getOrNull(i),
                        windFromDeg = r.daily.windDirection.getOrNull(i),
                    )
                },
                fetchedAtMillis = nowMillis,
                sourceId = SourceId.OPEN_METEO.id,
            )
        }

        fun parseAir(body: String): AirQuality? {
            val r = decode<AirDto>(body)
            val c = r.current
            val aqi = c.usAqi ?: return null
            val hourly = r.hourly.time.indices.mapNotNull { i ->
                val value = r.hourly.usAqi.getOrNull(i) ?: return@mapNotNull null
                AirHour(r.hourly.time[i], value.roundToInt(), r.hourly.pm25.getOrNull(i), r.hourly.pm10.getOrNull(i))
            }
            return AirQuality(aqi.roundToInt(), c.pm25, c.pm10, hourly, o3 = c.ozone, no2 = c.no2, so2 = c.so2, co = c.co)
        }

        /** The reply has one entry for each of [TemperatureSpots], in the order asked. */
        fun parseTemperatures(body: String, nowMillis: Long): TemperatureReport {
            val replies = decode<List<SpotDto>>(body)
            if (replies.size != TemperatureSpots.all.size) throw FetchException(FetchError.BAD_DATA)
            val points = TemperatureSpots.all.zip(replies).mapNotNull { (spot, reply) ->
                reply.current.temperature?.let { TemperaturePoint(spot.lat, spot.lon, it, spot.city) }
            }
            if (points.isEmpty()) throw FetchException(FetchError.BAD_DATA)
            return TemperatureReport(replies.maxOf { it.current.time }, points, nowMillis)
        }

        fun parseSearch(body: String): List<Place> = decode<SearchDto>(body).results.map { it.toPlace() }

        /** The app's own Mongolian name wins: the geocoder's are patchy ("Анкара хот", "Tokyo"). */
        private fun SearchResultDto.toPlace(): Place {
            val known = id?.let { WorldCities.byGeoId(it) }
            return Place(
                nameEn = name.takeUnless { it.hasCyrillic() } ?: known?.nameEn ?: name,
                nameCyrl = known?.nameCyrl ?: name.takeIf { it.hasCyrillic() },
                lat = latitude,
                lon = longitude,
                region = admin1?.takeUnless { it.hasCyrillic() },
                country = countryCode,
                regionCyrl = known?.regionCyrl ?: admin1?.takeIf { it.hasCyrillic() },
            )
        }

        /** https://open-meteo.com/en/docs — "WMO Weather interpretation codes". */
        fun wmoToCondition(code: Int?): Condition = when (code) {
            0, 1 -> Condition.CLEAR
            2 -> Condition.PARTLY_CLOUDY
            3 -> Condition.CLOUDY
            45, 48 -> Condition.FOG
            51, 53, 55 -> Condition.DRIZZLE
            56, 57, 66, 67 -> Condition.SLEET
            61, 63, 80, 81 -> Condition.RAIN
            65, 82 -> Condition.HEAVY_RAIN
            71, 73, 77, 85 -> Condition.SNOW
            75, 86 -> Condition.HEAVY_SNOW
            95 -> Condition.THUNDERSTORM
            96, 99 -> Condition.HAIL
            else -> Condition.CLOUDY
        }

        private inline fun <reified T> decode(body: String): T = try {
            sourceJson.decodeFromString<T>(body)
        } catch (_: kotlinx.serialization.SerializationException) {
            throw FetchException(FetchError.BAD_DATA)
        }
    }
}

@Serializable
private data class ForecastDto(
    val timezone: String,
    val current: CurrentDto,
    val hourly: HourlyDto = HourlyDto(),
    val daily: DailyDto = DailyDto(),
)

@Serializable
private data class CurrentDto(
    @SerialName("temperature_2m") val temperature: Double? = null,
    @SerialName("apparent_temperature") val apparent: Double? = null,
    @SerialName("relative_humidity_2m") val humidity: Double? = null,
    @SerialName("pressure_msl") val pressure: Double? = null,
    @SerialName("weather_code") val weatherCode: Int? = null,
    @SerialName("wind_speed_10m") val windSpeed: Double? = null,
    @SerialName("wind_direction_10m") val windDirection: Double? = null,
    @SerialName("uv_index") val uvIndex: Double? = null,
    val visibility: Double? = null,
    @SerialName("is_day") val isDay: Int? = null,
)

@Serializable
private data class SpotDto(val current: SpotCurrentDto)

@Serializable
private data class SpotCurrentDto(val time: Long, @SerialName("temperature_2m") val temperature: Double? = null)

@Serializable
private data class HourlyDto(
    val time: List<Long> = emptyList(),
    @SerialName("temperature_2m") val temperature: List<Double?> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int?> = emptyList(),
    @SerialName("precipitation_probability") val precipitation: List<Int?> = emptyList(),
    @SerialName("is_day") val isDay: List<Int?> = emptyList(),
    @SerialName("apparent_temperature") val apparent: List<Double?> = emptyList(),
    @SerialName("relative_humidity_2m") val humidity: List<Double?> = emptyList(),
    @SerialName("pressure_msl") val pressure: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m") val windSpeed: List<Double?> = emptyList(),
    @SerialName("wind_direction_10m") val windDirection: List<Double?> = emptyList(),
    @SerialName("uv_index") val uvIndex: List<Double?> = emptyList(),
    val visibility: List<Double?> = emptyList(),
)

@Serializable
private data class DailyDto(
    val time: List<Long> = emptyList(),
    @SerialName("temperature_2m_max") val max: List<Double?> = emptyList(),
    @SerialName("temperature_2m_min") val min: List<Double?> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int?> = emptyList(),
    @SerialName("uv_index_max") val uvMax: List<Double?> = emptyList(),
    @SerialName("precipitation_probability_max") val precipitation: List<Int?> = emptyList(),
    val sunrise: List<Long?> = emptyList(),
    val sunset: List<Long?> = emptyList(),
    @SerialName("apparent_temperature_max") val apparentMax: List<Double?> = emptyList(),
    @SerialName("apparent_temperature_min") val apparentMin: List<Double?> = emptyList(),
    @SerialName("precipitation_sum") val precipitationSum: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m_max") val windMax: List<Double?> = emptyList(),
    @SerialName("wind_direction_10m_dominant") val windDirection: List<Double?> = emptyList(),
)

@Serializable
private data class AirDto(val current: AirCurrentDto, val hourly: AirHourlyDto = AirHourlyDto())

@Serializable
private data class AirHourlyDto(
    val time: List<Long> = emptyList(),
    @SerialName("us_aqi") val usAqi: List<Double?> = emptyList(),
    @SerialName("pm2_5") val pm25: List<Double?> = emptyList(),
    val pm10: List<Double?> = emptyList(),
)

@Serializable
private data class AirCurrentDto(
    @SerialName("us_aqi") val usAqi: Double? = null,
    @SerialName("pm2_5") val pm25: Double? = null,
    val pm10: Double? = null,
    val ozone: Double? = null,
    @SerialName("nitrogen_dioxide") val no2: Double? = null,
    @SerialName("sulphur_dioxide") val so2: Double? = null,
    @SerialName("carbon_monoxide") val co: Double? = null,
)

@Serializable
private data class SearchDto(val results: List<SearchResultDto> = emptyList())

@Serializable
private data class SearchResultDto(
    val id: Long? = null,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("country_code") val countryCode: String? = null,
    val admin1: String? = null,
)
