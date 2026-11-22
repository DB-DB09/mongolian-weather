package org.mnweather

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.Condition
import org.mnweather.data.Current
import org.mnweather.data.Place
import org.mnweather.data.Places
import org.mnweather.data.Sun
import org.mnweather.data.WeatherData
import org.mnweather.source.LocationKeyCache
import org.mnweather.source.NamemHttp
import org.mnweather.source.NamemSource
import org.mnweather.source.WeatherSource
import java.time.Instant
import java.time.ZoneId

class NamemTest {
    // Trimmed from real weather.gov.mn responses for station 292 (Ulaanbaatar), 2026-11-22.
    private val obs = """{"aws":[{"aimag_name":"Нийслэл","sum_name":"Улаанбаатар","sid":292,
        "ptu_date":"2026-11-22T13:10:00.000Z","ttt":-13.3,"tmin":-14.4,"tmax":-7.7,"ff":59,"pslp":1035.2,
        "wind_date":"2025-06-05T01:09:00.000Z","wind_dir":345,"wind_speed":1.8,"ww":1,
        "ttt_feels":-17.56797211527578,"Nh":3}]}"""
    private val hourly = """{"fore_3hours":[
        {"fdate":"2026-11-22T15:00:00.000Z","sid":292,"pre_code":3,"tem":"-15.0","pre_prob":"30"},
        {"fdate":"2026-11-22T18:00:00.000Z","sid":292,"pre_code":3,"tem":"-16.0","pre_prob":"0"},
        {"fdate":"2026-11-22T21:00:00.000Z","sid":292,"pre_code":20,"tem":"-19.0","pre_prob":"0"},
        {"fdate":"2026-11-23T00:00:00.000Z","sid":292,"pre_code":5,"tem":"-20.0","pre_prob":"0"},
        {"fdate":"2026-11-23T03:00:00.000Z","sid":292,"pre_code":5,"tem":"-13.0","pre_prob":"0"},
        {"fdate":"2026-11-23T06:00:00.000Z","sid":292,"pre_code":5,"tem":"-11.0","pre_prob":"0"}]}"""
    private val daily = """{"fore_5day":[
        {"fore_date":"2026-11-22T16:00:00.000Z","sid":292,"ww_n":20,"ww_d":5,"ww_n_per":0,"ww_d_per":0,"tem_n":-20,"tem_d":-11},
        {"fore_date":"2026-11-23T16:00:00.000Z","sid":292,"ww_n":7,"ww_d":10,"ww_n_per":0,"ww_d_per":0,"tem_n":-18,"tem_d":-7},
        {"fore_date":"2026-11-24T16:00:00.000Z","sid":292,"ww_n":9,"ww_d":3,"ww_n_per":0,"ww_d_per":30,"tem_n":-12,"tem_d":-2},
        {"fore_date":"2026-11-25T16:00:00.000Z","sid":292,"ww_n":71,"ww_d":71,"ww_n_per":60,"ww_d_per":60,"tem_n":-7,"tem_d":-5},
        {"fore_date":"2026-11-26T16:00:00.000Z","sid":292,"ww_n":23,"ww_d":20,"ww_n_per":40,"ww_d_per":20,"tem_n":-15,"tem_d":-8}]}"""
    private val ub = NamemSource.Station(292, 47.91845, 106.8483, "Asia/Ulaanbaatar")
    private val zone = ZoneId.of("Asia/Ulaanbaatar")
    private val evening = Instant.parse("2026-11-22T13:20:00Z").toEpochMilli() // 21:20 in Ulaanbaatar

    private fun localDate(sec: Long) = Instant.ofEpochSecond(sec).atZone(zone).toLocalDate().toString()

    @Test
    fun currentComesFromTheStation() {
        val w = NamemSource.parse(ub, listOf(obs), hourly, daily, evening)
        assertEquals(-13.3, w.current.tempC, 0.0)
        assertEquals(-17.57, w.current.feelsLikeC!!, 0.01)
        assertEquals(59.0, w.current.humidityPct!!, 0.0)
        assertEquals(1035.2, w.current.pressureHpa!!, 0.0)
        // The station's wind reading is from 2025, so it isn't shown as today's wind.
        assertNull(w.current.windMs)
        // ww 1 (clouds clearing) isn't weather happening now, so the forecast's condition is used.
        assertEquals(Condition.CLOUDY, w.current.condition)
        assertFalse(w.current.isDay)
        assertEquals("Asia/Ulaanbaatar", w.timeZone)
    }

    @Test
    fun todayIsAddedAndEachDayPairsItsMorningLowWithItsHigh() {
        val w = NamemSource.parse(ub, listOf(obs), hourly, daily, evening)
        assertEquals(6, w.daily.size)
        val today = w.daily[0]
        assertEquals("2026-11-22", localDate(today.epochSec))
        // Lowest and highest of today's observations, the current reading and tonight's forecast.
        assertEquals(-15.0, today.minC, 0.0)
        assertEquals(-7.7, today.maxC, 0.0)
        val tomorrow = w.daily[1]
        assertEquals("2026-11-23", localDate(tomorrow.epochSec))
        assertEquals(-20.0, tomorrow.minC, 0.0)
        assertEquals(-11.0, tomorrow.maxC, 0.0)
        assertEquals(Condition.PARTLY_CLOUDY, tomorrow.condition)
        assertEquals(Condition.SNOW, w.daily[4].condition)
        assertEquals(60, w.daily[4].precipPct)
    }

    @Test
    fun sunriseIsComputedForEachDay() {
        val w = NamemSource.parse(ub, listOf(obs), hourly, daily, evening)
        val rise = Instant.ofEpochSecond(w.daily[1].sunriseSec!!).atZone(zone).toLocalTime()
        val set = Instant.ofEpochSecond(w.daily[1].sunsetSec!!).atZone(zone).toLocalTime()
        assertTrue("sunrise $rise", rise.hour == 7 || rise.hour == 8)
        assertTrue("sunset $set", set.hour == 16 || set.hour == 17)
        // Three-hour blocks are day or night by their middle: 00:00–03:00 UTC is 08:00–11:00 local.
        assertTrue(w.hourly.first { it.epochSec == Instant.parse("2026-11-23T03:00:00Z").epochSecond }.isDay)
        assertFalse(w.hourly.first().isDay)
    }

    @Test
    fun aStaleObservationGivesWayToTheForecast() {
        val muchLater = Instant.parse("2026-11-22T19:30:00Z").toEpochMilli()
        val w = NamemSource.parse(ub, listOf(obs), hourly, daily, muchLater)
        assertEquals("the 18:00 UTC block", -16.0, w.current.tempC, 0.0)
        assertNull(w.current.humidityPct)
    }

    @Test
    fun theNearestFreshReadingIsUsed() {
        // The nearest station stopped reporting in 2025; the next one is current.
        val silent = obs.replace("2026-11-22T13:10:00.000Z", "2025-06-05T01:10:00.000Z").replace("-13.3", "-10.9")
        val w = NamemSource.parse(ub, listOf(silent, obs), hourly, daily, evening)
        assertEquals(-13.3, w.current.tempC, 0.0)
    }

    @Test
    fun westernProvincesUseTheirOwnClock() {
        assertEquals("Asia/Hovd", NamemSource.zoneFor("Ховд"))
        assertEquals("Asia/Hovd", NamemSource.zoneFor("Баян-Өлгий"))
        assertEquals("Asia/Ulaanbaatar", NamemSource.zoneFor("Дархан-Уул"))
    }

    @Test
    fun presentWeatherCodes() {
        assertNull(NamemSource.presentWeather(1))
        assertEquals(Condition.SNOW, NamemSource.presentWeather(71))
        assertEquals(Condition.FOG, NamemSource.presentWeather(45))
        assertEquals(Condition.HAZE, NamemSource.presentWeather(5))
        assertEquals(Condition.THUNDERSTORM, NamemSource.presentWeather(95))
    }

    private class FakeNamem(private val responses: Map<String, String>) : NamemHttp() {
        val calls = mutableListOf<String>()
        override suspend fun get(url: String): String = respond(url)
        override suspend fun post(url: String, json: String): String = respond(url)
        private fun respond(url: String): String {
            calls += url.substringAfter("/api/get/")
            return responses.entries.first { url.endsWith(it.key) }.value
        }
    }

    private class MemoryCache : LocationKeyCache {
        val map = mutableMapOf<String, String>()
        override fun get(placeId: String) = map[placeId]
        override fun put(placeId: String, key: String) { map[placeId] = key }
    }

    private val stationList = """{"aimag_sum":[
        {"aimag_name":"Нийслэл","sum_name":"Улаанбаатар","sid":292,"lat":47.91845,"lon":106.8483,"sta_type":1},
        {"aimag_name":"Ховд","sum_name":"Жаргалант","sid":209,"lat":48.0,"lon":91.63,"sta_type":1}]}"""

    @Test
    fun placesUseTheNearestStationAndRememberIt() = runBlocking {
        val http = FakeNamem(
            mapOf("obs/aimags" to stationList, "obs/aws" to obs, "fore3hours" to hourly, "5day" to daily),
        )
        val cache = MemoryCache()
        val source = NamemSource(cache, fallback = NoFallback, http = http)
        source.fetch(Places.ULAANBAATAR)
        source.fetch(Places.ULAANBAATAR)
        assertEquals("station list fetched once", 1, http.calls.count { it == "obs/aimags" })
        val station = NamemSource.Station.decode(cache.map[Places.ULAANBAATAR.id]!!)!!
        assertEquals(292, station.sid)
        assertEquals(listOf(292), station.readingSids)
        val khovd = Places.mongolia.first { it.nameEn == "Khovd" }
        source.fetch(khovd)
        assertEquals("Asia/Hovd", NamemSource.Station.decode(cache.map[khovd.id]!!)!!.zone)
    }

    private object NoFallback : WeatherSource {
        override suspend fun fetch(place: Place): WeatherData = error("fallback not expected")
    }

    @Test
    fun placesOutsideMongoliaUseTheFallback() = runBlocking {
        val http = FakeNamem(mapOf("obs/aimags" to stationList))
        val fallback = object : WeatherSource {
            override suspend fun fetch(place: Place) = WeatherData(
                timeZone = "Europe/Rome",
                current = Current(tempC = 18.0, condition = Condition.CLOUDY, isDay = true),
                hourly = emptyList(), daily = emptyList(), fetchedAtMillis = 1, sourceId = "openmeteo",
            )
        }
        val cache = MemoryCache()
        val rome = Place("Rome", lat = 41.89, lon = 12.49, country = "IT")
        val w = NamemSource(cache, fallback, http).fetch(rome)
        assertEquals(18.0, w.current.tempC, 0.0)
        assertEquals("kept under the chosen source, so it's found again in the cache", "namem", w.sourceId)
        assertEquals(NamemSource.Station.NONE, cache.map[rome.id])
    }

    @Test
    fun sunMatchesOpenMeteo() {
        // Open-Meteo's sunrise and sunset for Ulaanbaatar on the day starting 1793808000 (from SourcesTest).
        val (rise, set) = Sun.riseAndSet(1793808000, 47.9184, 106.9177)!!
        assertTrue("sunrise off by ${rise - 1793835766} s", kotlin.math.abs(rise - 1793835766) < 120)
        assertTrue("sunset off by ${set - 1793870937} s", kotlin.math.abs(set - 1793870937) < 120)
    }
}
