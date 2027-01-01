package org.mnweather.source

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.mnweather.data.AirQuality
import org.mnweather.data.AirReport
import org.mnweather.data.AirSourceId
import org.mnweather.data.AirStation
import org.mnweather.data.Aqi
import org.mnweather.data.Place
import org.mnweather.data.hasCyrillic
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * agaar.mn, Mongolia's national air quality service: about 45 stations, in every aimag centre and
 * across Ulaanbaatar, updated hourly. This is the request its own map makes. The site's
 * certificate is for its other address, agaar.gov.mn, so that one is used.
 */
class AgaarSource(private val http: AgaarHttp = AgaarHttp()) {

    /** Every station's combined index, for the map. */
    suspend fun fetch(): AirReport = fetch(COMBINED_INDEX)

    private suspend fun fetch(item: String): AirReport =
        parse(http.postForm("https://agaar.gov.mn/web/mRealAirInfoAjax", mapOf("itemCode" to item)), System.currentTimeMillis())

    /**
     * The air at [place], or null when no station is near. Particles come in lists of their own,
     * as indexes, and are worked back to amounts; without them the combined index still stands.
     */
    suspend fun fetchAir(place: Place): AirQuality? = coroutineScope {
        val pm25 = async { orNull { fetch(PM25) } }
        val pm10 = async { orNull { fetch(PM10) } }
        val index = fetch().indexAt(place)
        if (index == null) {
            pm25.cancel()
            pm10.cancel()
            return@coroutineScope null
        }
        airFrom(index, pm25.await()?.indexAt(place), pm10.await()?.indexAt(place))
    }

    private suspend fun <T> orNull(block: suspend () -> T): T? = try {
        block()
    } catch (_: FetchException) {
        null
    }

    companion object {
        /** All pollutants together: the worst one's index. */
        private const val COMBINED_INDEX = "KHAI"
        private const val PM25 = "10008"
        private const val PM10 = "10007"

        /** From agaar.mn's indexes: all pollutants together, and the two particles where measured. */
        fun airFrom(index: Int, pm25Index: Int?, pm10Index: Int?): AirQuality {
            val pm25 = pm25Index?.let { Aqi.pm25FromMongolian(it.toDouble()) }
            val pm10 = pm10Index?.let { Aqi.pm10FromMongolian(it.toDouble()) }
            val us = Aqi.usFrom(pm25, pm10) ?: Aqi.usFromPm25(Aqi.pm25FromMongolian(index.toDouble()) ?: 0.0)
            return AirQuality(usAqi = us, pm25 = pm25, pm10 = pm10, sourceId = AirSourceId.AGAAR.id, agaarIndex = index)
        }

        private val ZONE = ZoneId.of("Asia/Ulaanbaatar")
        private val HOUR = DateTimeFormatter.ofPattern("yyyy-MM-dd HH")

        /** A station silent for longer than this is left out. */
        private const val FRESH_SEC = 4 * 3600L

        fun parse(body: String, nowMillis: Long): AirReport {
            val reply = try {
                sourceJson.decodeFromString<AgaarReplyDto>(body)
            } catch (_: IllegalArgumentException) {
                // Also covers SerializationException, its subclass.
                throw FetchException(FetchError.BAD_DATA)
            }
            val readings = reply.list.mapNotNull { dto ->
                // A station with nothing to report sends "-".
                val index = dto.value?.toDoubleOrNull()?.toInt()?.takeIf { it >= 0 } ?: return@mapNotNull null
                val at = dto.time?.let { runCatching { LocalDateTime.parse(it, HOUR).atZone(ZONE).toEpochSecond() }.getOrNull() }
                    ?: return@mapNotNull null
                if (nowMillis / 1000 - at > FRESH_SEC) return@mapNotNull null
                at to AirStation(
                    name = dto.name.orEmpty().inOneAlphabet(),
                    lat = dto.lat ?: return@mapNotNull null,
                    lon = dto.lon ?: return@mapNotNull null,
                    index = index,
                    district = dto.district ?: return@mapNotNull null,
                )
            }
            if (readings.isEmpty()) throw FetchException(FetchError.BAD_DATA)
            return AirReport(readings.maxOf { it.first }, readings.map { it.second }, nowMillis)
        }

        /** Some names mix in Latin letters that look Cyrillic ("Aлтай" with a Latin A). */
        private fun String.inOneAlphabet(): String =
            if (!hasCyrillic()) this else map { c -> LOOKALIKES.indexOf(c).let { if (it < 0) c else CYRILLIC[it] } }.joinToString("")

        private const val LOOKALIKES = "ABCEHKMOPTXaceopxy"
        private const val CYRILLIC = "АВСЕНКМОРТХасеорху"
    }
}

/** Sends a web form, as agaar.mn's pages do. */
open class AgaarHttp(client: OkHttpClient = sharedClient) : Http(client) {
    open suspend fun postForm(url: String, fields: Map<String, String>): String =
        call(Request.Builder().url(url).post(FormBody.Builder().apply { fields.forEach { (k, v) -> add(k, v) } }.build()).build())
}

@Serializable
private data class AgaarReplyDto(val list: List<AgaarStationDto> = emptyList())

@Serializable
private data class AgaarStationDto(
    @SerialName("DATA_TIME") val time: String? = null,
    @SerialName("STATION_NAME") val name: String? = null,
    @SerialName("VALUE") val value: String? = null,
    @SerialName("DISTRICT_NUM") val district: String? = null,
    @SerialName("DM_X") val lon: Double? = null,
    @SerialName("DM_Y") val lat: Double? = null,
)
