package org.mnweather.source

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.mnweather.data.AirQuality
import org.mnweather.data.AirSourceId
import org.mnweather.data.Aqi
import org.mnweather.data.Condition
import org.mnweather.data.Current
import org.mnweather.data.Day
import org.mnweather.data.Hour
import org.mnweather.data.Place
import org.mnweather.data.SourceId
import org.mnweather.data.Sun
import org.mnweather.data.WeatherData
import org.mnweather.data.distanceKm
import org.mnweather.layers.MapPoint
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * NAMEM (Цаг уур, орчны шинжилгээний газар), Mongolia's national weather service, through
 * the API behind weather.gov.mn. Endpoints follow breezy-weather's sources/namem.
 *
 * Forecasts are per station, so each place is matched to the nearest of NAMEM's 321
 * stations. Places with no station within [MAX_STATION_KM] are outside Mongolia; for them
 * [fallback] (Open-Meteo) supplies the weather. Air quality is separate ([fetchAir]) and
 * chosen apart from the weather; NAMEM's air-quality endpoint often doesn't answer.
 */
class NamemSource(
    private val stations: LocationKeyCache,
    private val fallback: WeatherSource,
    private val http: NamemHttp = NamemHttp(),
) : WeatherSource {

    override suspend fun fetch(place: Place): WeatherData {
        val station = stationFor(place) ?: return fallback.fetch(place).copy(sourceId = SourceId.NAMEM.id)
        val body = """{"sid":${station.sid}}"""
        return coroutineScope {
            // Some stations still get forecasts but stopped reporting readings (one in
            // Ulaanbaatar last reported in 2025), so readings are asked of several nearby
            // stations at once and the nearest fresh one is used.
            val readings = station.readingSids.map { sid ->
                async {
                    try {
                        http.post("$BASE/api/get/obs/aws", """{"sid":$sid}""")
                    } catch (_: FetchException) {
                        null
                    }
                }
            }
            val hourly = async { http.post("$BASE/api/get/forecast/fore3hours", body) }
            val daily = async { http.post("$BASE/api/get/forecast/5day", body) }
            parse(station, readings.mapNotNull { it.await() }, hourly.await(), daily.await(), System.currentTimeMillis())
        }
    }

    /**
     * What the station nearest [place] measured in the last few hours, for showing as the
     * present over another source's forecast; null outside Mongolia or when nothing is fresh.
     */
    suspend fun fetchReading(place: Place): Reading? {
        val station = stationFor(place) ?: return null
        val bodies = coroutineScope {
            station.readingSids.map { sid ->
                async {
                    try {
                        http.post("$BASE/api/get/obs/aws", """{"sid":$sid}""")
                    } catch (_: FetchException) {
                        null
                    }
                }
            }.mapNotNull { it.await() }
        }
        return parseReading(bodies, System.currentTimeMillis())
    }

    /** A station's measurements; [condition] is null when the weather it observed isn't happening now. */
    class Reading internal constructor(
        val tempC: Double,
        val feelsLikeC: Double?,
        val humidityPct: Double?,
        val pressureHpa: Double?,
        val windMs: Double?,
        val windFromDeg: Double?,
        val condition: Condition?,
        internal val dto: NamemObservationDto,
    )

    /**
     * Air quality measured at NAMEM's nearest air station within [AIR_STATION_KM], or null when
     * there is none. NAMEM gives Mongolia's own index per pollutant; it is turned back into
     * concentrations and then into the US AQI the app shows. There is no forecast.
     */
    suspend fun fetchAir(place: Place): AirQuality? =
        parseAir(http.post("$BASE/api/get/agaar/multi", "{}"), place)

    /**
     * The nearest station for the forecast, and the nearby stations to take readings from,
     * remembered per place; the 70 KB station list is only fetched for new places.
     */
    private suspend fun stationFor(place: Place): Station? {
        when (val cached = stations.get(place.id)) {
            null -> Unit
            Station.NONE -> return null
            // Anything unreadable (an older format, say) is looked up again.
            else -> Station.decode(cached)?.let { return it }
        }
        val list = decode<NamemStationsDto>(http.get("$BASE/api/get/obs/aimags")).stations
        val station = pickStation(place, list)
        stations.put(place.id, station?.encode() ?: Station.NONE)
        return station
    }

    /**
     * @property sid the station whose forecast is shown
     * @property readingSids stations to take current readings from, nearest first
     */
    data class Station(val sid: Int, val lat: Double, val lon: Double, val zone: String, val readingSids: List<Int> = listOf(sid)) {
        fun encode() = "$sid|$lat|$lon|$zone|${readingSids.joinToString(",")}"

        companion object {
            /** Remembered for places with no station nearby, so the list isn't fetched again. */
            const val NONE = "none"

            fun decode(text: String): Station? {
                val parts = text.split('|')
                if (parts.size != 5) return null
                val sid = parts[0].toIntOrNull() ?: return null
                val readings = parts[4].split(',').mapNotNull { it.toIntOrNull() }.ifEmpty { listOf(sid) }
                return Station(sid, parts[1].toDoubleOrNull() ?: return null, parts[2].toDoubleOrNull() ?: return null, parts[3], readings)
            }
        }
    }

    companion object {
        private const val BASE = "https://weather.gov.mn"
        const val ORIGIN = "https://www.weather.gov.mn"

        /** Air stations are mostly in cities; farther than this, a station's air isn't the place's air. */
        const val AIR_STATION_KM = 50.0

        /**
         * The nearest station's reading that is under [FRESH_OBS_SEC] old, or null. [bodies] are
         * the stations' replies, nearest first. The wind has its own time and is dropped when stale.
         */
        fun parseReading(bodies: List<String>, nowMillis: Long): Reading? {
            val nowSec = nowMillis / 1000
            fun fresh(o: NamemObservationDto) = o.time?.let(::epochOrNull)?.let { nowSec - it < FRESH_OBS_SEC } == true
            val obs = bodies.firstNotNullOfOrNull { body -> decode<NamemCurrentDto>(body).items.firstOrNull()?.takeIf(::fresh) }
                ?: return null
            val temp = obs.temp.double() ?: return null
            val windTime = obs.windTime?.let(::epochOrNull)
            val windFresh = windTime != null && nowSec - windTime < FRESH_OBS_SEC
            return Reading(
                tempC = temp,
                feelsLikeC = obs.feelsLike.double(),
                humidityPct = obs.humidity.double(),
                pressureHpa = obs.seaLevelPressure.double(),
                windMs = if (windFresh) obs.windSpeed.double() else null,
                windFromDeg = if (windFresh) obs.windDirection.double() else null,
                condition = presentWeather(obs.presentWeather.double()?.toInt()),
                dto = obs,
            )
        }

        /** Reads the agaar/multi reply: stations, each with a list of per-pollutant index values. */
        fun parseAir(body: String, place: Place): AirQuality? {
            val stations = decode<NamemAirDto>(body).data.filter { it.lat != null && it.lon != null }
            val nearest = stations
                .map { it to distanceKm(place.lat, place.lon, it.lat!!, it.lon!!) }
                .filter { it.second <= AIR_STATION_KM }
                // A station that reports no particles is no help, so the next one is tried.
                .sortedBy { it.second }
                .map { it.first }
                .firstOrNull { st -> st.elements.any { it.isIndex && it.id in setOf("pm25", "pm10") && it.current != null } }
                ?: return null
            fun index(id: String) = nearest.elements.firstOrNull { it.isIndex && it.id == id }?.current
            val pm25 = index("pm25")?.let(Aqi::pm25FromMongolian)
            val pm10 = index("pm10")?.let(Aqi::pm10FromMongolian)
            val us = Aqi.usFrom(pm25, pm10) ?: return null
            return AirQuality(usAqi = us, pm25 = pm25, pm10 = pm10, sourceId = AirSourceId.NAMEM.id)
        }

        /**
         * The map's temperature layer: one bulk `obs/aws` reply carries every station's
         * current reading, so all of Mongolia is drawn from a single request. Stations that
         * report for years after they stop measuring are dropped by the freshness rule.
         */
        fun parseTemps(body: String, nowMillis: Long): List<MapPoint> {
            val nowSec = nowMillis / 1000
            return decode<NamemCurrentDto>(body).items.mapNotNull { o ->
                val lat = o.lat ?: return@mapNotNull null
                val lon = o.lon ?: return@mapNotNull null
                val temp = o.temp.double() ?: return@mapNotNull null
                val time = o.time?.let(::epochOrNull) ?: return@mapNotNull null
                if (nowSec - time >= FRESH_OBS_SEC) return@mapNotNull null
                MapPoint(latitude = lat, longitude = lon, value = temp, label = o.name.orEmpty())
            }
        }

        /** Asks [parseTemps] for the bulk readings, now. */
        suspend fun fetchTemps(http: NamemHttp): List<MapPoint> =
            parseTemps(http.post("$BASE/api/get/obs/aws", "{}"), System.currentTimeMillis())

        /**
         * The map's air-quality layer: every agaar station with a usable index, turned into
         * the US AQI the app shows. Unlike [parseAir] there is no distance filter — the map
         * draws the whole country, not one place's air — and a station that reports no
         * particles is simply left out.
         */
        fun parseAirPoints(body: String): List<MapPoint> =
            decode<NamemAirDto>(body).data.mapNotNull { st ->
                val lat = st.lat ?: return@mapNotNull null
                val lon = st.lon ?: return@mapNotNull null
                fun index(id: String) = st.elements.firstOrNull { it.isIndex && it.id == id }?.current
                val us = Aqi.usFrom(index("pm25")?.let(Aqi::pm25FromMongolian), index("pm10")?.let(Aqi::pm10FromMongolian))
                    ?: return@mapNotNull null
                MapPoint(latitude = lat, longitude = lon, value = us.toDouble())
            }

        /** Asks [parseAirPoints] for the bulk air readings, now. */
        suspend fun fetchAirPoints(http: NamemHttp): List<MapPoint> =
            parseAirPoints(http.post("$BASE/api/get/agaar/multi", "{}"))

        /** Mongolia's farthest corners are within this distance of some station. */
        const val MAX_STATION_KM = 60.0

        /** An observation older than this is ignored in favour of the forecast. */
        private const val FRESH_OBS_SEC = 3 * 3600L

        /** Readings are taken from up to this many stations within [READING_KM]. */
        private const val READING_STATIONS = 3
        private const val READING_KM = 30.0

        private fun pickStation(place: Place, list: List<NamemStationDto>): Station? {
            val byDistance = list
                .filter { it.lat != null && it.lon != null }
                .map { it to distanceKm(place.lat, place.lon, it.lat!!, it.lon!!) }
                .sortedBy { it.second }
            val (nearest, km) = byDistance.firstOrNull() ?: return null
            if (km > MAX_STATION_KM) return null
            val readings = byDistance.filter { it.second <= READING_KM }.take(READING_STATIONS).map { it.first.sid }
            return Station(nearest.sid, nearest.lat!!, nearest.lon!!, zoneFor(nearest.aimag), readings.ifEmpty { listOf(nearest.sid) })
        }

        /** The three western provinces keep their clocks an hour behind the rest of Mongolia. */
        fun zoneFor(aimag: String?): String =
            if (aimag in setOf("Баян-Өлгий", "Увс", "Ховд")) "Asia/Hovd" else "Asia/Ulaanbaatar"

        /** [readingBodies] are the stations' current readings, nearest station first. */
        fun parse(station: Station, readingBodies: List<String>, hourlyBody: String, dailyBody: String, nowMillis: Long): WeatherData {
            val zone = ZoneId.of(station.zone)
            val nowSec = nowMillis / 1000
            val today = Instant.ofEpochSecond(nowSec).atZone(zone).toLocalDate()
            fun isDay(sec: Long) = Sun.isDay(sec, station.lat, station.lon)

            val hourly = decode<NamemHourlyDto>(hourlyBody).items.mapNotNull { h ->
                val start = h.time?.let(::epochOrNull) ?: return@mapNotNull null
                Hour(
                    epochSec = start,
                    tempC = h.temp.double() ?: return@mapNotNull null,
                    condition = forecastCondition(h.code.double()?.toInt()),
                    // A three-hour block is day or night by its middle.
                    isDay = isDay(start + 5400),
                    precipPct = h.precipChance.double()?.toInt(),
                    feelsLikeC = h.feelsLike.double(),
                    windMs = h.wind.double(),
                )
            }.sortedBy { it.epochSec }

            // The present three-hour block, or failing that the next one.
            val block = hourly.lastOrNull { it.epochSec <= nowSec } ?: hourly.firstOrNull()
            val reading = parseReading(readingBodies, nowMillis)
            val obsFresh = reading != null
            val obs = reading?.dto
            val temp = reading?.tempC ?: block?.tempC ?: throw FetchException(FetchError.BAD_DATA)
            val current = Current(
                tempC = temp,
                feelsLikeC = reading?.feelsLikeC,
                humidityPct = reading?.humidityPct,
                pressureHpa = reading?.pressureHpa,
                windMs = reading?.windMs,
                windFromDeg = reading?.windFromDeg,
                condition = reading?.condition ?: block?.condition ?: Condition.CLOUDY,
                isDay = isDay(nowSec),
            )

            fun sunFor(date: LocalDate) = Sun.riseAndSet(date.atStartOfDay(zone).toEpochSecond(), station.lat, station.lon)

            val daily = decode<NamemDailyDto>(dailyBody).items.mapNotNull { d ->
                // Dates are midnight in Ulaanbaatar's time, written in UTC.
                val date = d.date?.let(::epochOrNull)
                    ?.let { Instant.ofEpochSecond(it).atOffset(ZoneOffset.ofHours(8)).toLocalDate() }
                    ?: return@mapNotNull null
                // The night value is that morning's low; the day value, the afternoon high.
                val low = d.nightTemp.double() ?: return@mapNotNull null
                val high = d.dayTemp.double() ?: return@mapNotNull null
                val sun = sunFor(date)
                Day(
                    epochSec = date.atStartOfDay(zone).toEpochSecond(),
                    minC = minOf(low, high),
                    maxC = maxOf(low, high),
                    condition = forecastCondition(d.dayCode.double()?.toInt()),
                    precipPct = listOfNotNull(d.nightChance.double(), d.dayChance.double()).maxOrNull()?.toInt(),
                    sunriseSec = sun?.first,
                    sunsetSec = sun?.second,
                    feelsMinC = listOfNotNull(d.nightFeels.double(), d.dayFeels.double()).minOrNull(),
                    feelsMaxC = listOfNotNull(d.nightFeels.double(), d.dayFeels.double()).maxOrNull(),
                    windMaxMs = listOfNotNull(d.nightWind.double(), d.dayWind.double()).maxOrNull(),
                )
            }.sortedBy { it.epochSec }

            // NAMEM's daily list starts tomorrow, so today comes from what's been observed
            // today and the three-hour forecast for the rest of it.
            val todayRow = if (daily.none { Instant.ofEpochSecond(it.epochSec).atZone(zone).toLocalDate() == today }) {
                val todayHours = hourly.filter { Instant.ofEpochSecond(it.epochSec).atZone(zone).toLocalDate() == today }
                val temps = todayHours.map { it.tempC } + listOfNotNull(
                    current.tempC,
                    if (obsFresh) obs?.todayMin.double() else null,
                    if (obsFresh) obs?.todayMax.double() else null,
                )
                val sun = sunFor(today)
                Day(
                    epochSec = today.atStartOfDay(zone).toEpochSecond(),
                    minC = temps.min(),
                    maxC = temps.max(),
                    condition = current.condition,
                    precipPct = todayHours.mapNotNull { it.precipPct }.maxOrNull(),
                    sunriseSec = sun?.first,
                    sunsetSec = sun?.second,
                )
            } else {
                null
            }

            return WeatherData(
                timeZone = station.zone,
                current = current,
                hourly = hourly,
                daily = listOfNotNull(todayRow) + daily,
                fetchedAtMillis = nowMillis,
                sourceId = SourceId.NAMEM.id,
            )
        }

        /** NAMEM's forecast codes, as listed with their Mongolian names in breezy-weather. */
        fun forecastCondition(code: Int?): Condition = when (code) {
            2 -> Condition.CLEAR // Цэлмэг
            5, 7, 20 -> Condition.PARTLY_CLOUDY // Багавтар үүлтэй, Үүл багасна
            3, 9, 10 -> Condition.CLOUDY // Үүлэрхэг, Үүлшинэ
            23, 24, 71 -> Condition.SNOW // Ялимгүй цас, Цас
            73, 75 -> Condition.HEAVY_SNOW // Их цас, Аадар их цас
            27, 28, 65, 66, 67 -> Condition.SLEET // Хур тунадас
            60, 61, 80, 81, 82, 83 -> Condition.RAIN // Бороо, Аадар бороо
            63, 68, 84, 85 -> Condition.HEAVY_RAIN // Их бороо, Усархаг аадар бороо
            90, 91, 92, 93, 94, 95 -> Condition.THUNDERSTORM // Дуу цахилгаантай
            else -> Condition.CLOUDY
        }

        /**
         * The station's present-weather report (WMO code table 4677). Only codes that
         * describe weather happening now are used; for the rest (clouds forming or
         * clearing, or rain in the past hour) the forecast's condition is used instead.
         */
        fun presentWeather(ww: Int?): Condition? = when (ww) {
            in 4..9, in 30..35 -> Condition.HAZE // smoke, haze, dust
            in 10..12, in 40..49 -> Condition.FOG
            17, in 95..99 -> if (ww == 96 || ww == 99) Condition.HAIL else Condition.THUNDERSTORM
            in 36..39 -> Condition.SNOW // blowing snow
            in 50..55 -> Condition.DRIZZLE
            56, 57, 66, 67, 68, 69, 79, 83, 84 -> Condition.SLEET
            58, 59, in 60..63, 80, 81 -> Condition.RAIN
            64, 65, 82 -> Condition.HEAVY_RAIN
            in 70..73, 76, 77, 78, 85 -> Condition.SNOW
            74, 75, 86 -> Condition.HEAVY_SNOW
            in 87..90 -> Condition.HAIL
            in 91..94 -> Condition.THUNDERSTORM
            else -> null
        }

        private fun epochOrNull(iso: String): Long? = runCatching { Instant.parse(iso).epochSecond }.getOrNull()

        /** NAMEM sends some numbers as numbers and some as text; both are read. */
        private fun JsonElement?.double(): Double? = (this as? JsonPrimitive)?.content?.toDoubleOrNull()

        private inline fun <reified T> decode(body: String): T = try {
            sourceJson.decodeFromString<T>(body)
        } catch (_: kotlinx.serialization.SerializationException) {
            throw FetchException(FetchError.BAD_DATA)
        } catch (_: IllegalArgumentException) {
            throw FetchException(FetchError.BAD_DATA)
        }
    }
}

/** NAMEM's API wants JSON POSTs that name weather.gov.mn as their origin. */
open class NamemHttp(private val client: OkHttpClient = Http.sharedClient) : Http(client) {
    open suspend fun post(url: String, json: String): String =
        call(
            Request.Builder()
                .url(url)
                .header("Origin", NamemSource.ORIGIN)
                .post(json.toRequestBody("application/json".toMediaType()))
                .build(),
        )
}

@Serializable
private data class NamemStationsDto(@SerialName("aimag_sum") val stations: List<NamemStationDto> = emptyList())

@Serializable
private data class NamemAirDto(val data: List<NamemAirStationDto> = emptyList())

@Serializable
private data class NamemAirStationDto(
    val lat: Double? = null,
    val lon: Double? = null,
    @SerialName("elementList") val elements: List<NamemAirElementDto> = emptyList(),
)

@Serializable
private data class NamemAirElementDto(val id: String? = null, val unit: String? = null, val current: Double? = null) {
    /** "АЧИ" (агаарын чанарын индекс): the value is Mongolia's index, not a concentration. */
    val isIndex get() = unit == "АЧИ"
}

@Serializable
private data class NamemStationDto(
    val sid: Int,
    val lat: Double? = null,
    val lon: Double? = null,
    @SerialName("aimag_name") val aimag: String? = null,
)

@Serializable
private data class NamemCurrentDto(@SerialName("aws") val items: List<NamemObservationDto> = emptyList())

@Serializable
internal data class NamemObservationDto(
    @SerialName("ptu_date") val time: String? = null,
    @SerialName("ttt") val temp: JsonElement? = null,
    @SerialName("ttt_feels") val feelsLike: JsonElement? = null,
    @SerialName("tmin") val todayMin: JsonElement? = null,
    @SerialName("tmax") val todayMax: JsonElement? = null,
    @SerialName("ff") val humidity: JsonElement? = null,
    @SerialName("pslp") val seaLevelPressure: JsonElement? = null,
    @SerialName("wind_date") val windTime: String? = null,
    @SerialName("wind_dir") val windDirection: JsonElement? = null,
    @SerialName("wind_speed") val windSpeed: JsonElement? = null,
    @SerialName("ww") val presentWeather: JsonElement? = null,
    // Present in the bulk `obs/aws` reply the map uses; per-station replies lack them.
    val lat: Double? = null,
    val lon: Double? = null,
    @SerialName("sum_name") val name: String? = null,
)

@Serializable
private data class NamemHourlyDto(@SerialName("fore_3hours") val items: List<NamemBlockDto> = emptyList())

@Serializable
private data class NamemBlockDto(
    @SerialName("fdate") val time: String? = null,
    @SerialName("tem") val temp: JsonElement? = null,
    @SerialName("pre_code") val code: JsonElement? = null,
    @SerialName("pre_prob") val precipChance: JsonElement? = null,
    @SerialName("tem_feels") val feelsLike: JsonElement? = null,
    @SerialName("wnd") val wind: JsonElement? = null,
)

@Serializable
private data class NamemDailyDto(@SerialName("fore_5day") val items: List<NamemDayDto> = emptyList())

@Serializable
private data class NamemDayDto(
    @SerialName("fore_date") val date: String? = null,
    @SerialName("tem_n") val nightTemp: JsonElement? = null,
    @SerialName("tem_d") val dayTemp: JsonElement? = null,
    @SerialName("ww_d") val dayCode: JsonElement? = null,
    @SerialName("ww_n_per") val nightChance: JsonElement? = null,
    @SerialName("ww_d_per") val dayChance: JsonElement? = null,
    @SerialName("tem_n_feel") val nightFeels: JsonElement? = null,
    @SerialName("tem_d_feel") val dayFeels: JsonElement? = null,
    @SerialName("wnd_n") val nightWind: JsonElement? = null,
    @SerialName("wnd_d") val dayWind: JsonElement? = null,
)
