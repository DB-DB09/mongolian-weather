package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mnweather.data.Condition
import org.mnweather.data.Current
import org.mnweather.data.NowSourceId
import org.mnweather.data.WeatherData
import org.mnweather.data.WeatherRepository
import org.mnweather.source.NamemSource
import java.time.Instant

class NowSourceTest {
    // A real weather.gov.mn reading (station 292, Ulaanbaatar, 2026-11-22); its wind is from 2025.
    private val obs = """{"aws":[{"sid":292,"ptu_date":"2026-11-22T13:10:00.000Z","ttt":-13.3,"tmin":-14.4,"tmax":-7.7,
        "ff":59,"pslp":1035.2,"wind_date":"2025-06-05T01:09:00.000Z","wind_dir":345,"wind_speed":1.8,"ww":1,
        "ttt_feels":-17.56797211527578}]}"""
    private val evening = Instant.parse("2026-11-22T13:20:00Z").toEpochMilli()

    private val forecast = WeatherData(
        timeZone = "Asia/Ulaanbaatar",
        current = Current(
            tempC = -10.0, feelsLikeC = -14.0, humidityPct = 70.0, pressureHpa = 1030.0,
            windMs = 3.0, windFromDeg = 300.0, uvIndex = 0.0, visibilityKm = 20.0,
            condition = Condition.SNOW, isDay = false,
        ),
        hourly = emptyList(), daily = emptyList(), fetchedAtMillis = evening, sourceId = "openmeteo",
    )

    @Test
    fun stationReadingReplacesWhatItMeasured() {
        val reading = NamemSource.parseReading(listOf(obs), evening)
        val w = WeatherRepository.withReading(forecast, reading)
        assertEquals(-13.3, w.current.tempC, 0.0)
        assertEquals(-17.57, w.current.feelsLikeC!!, 0.01)
        assertEquals(59.0, w.current.humidityPct!!, 0.0)
        assertEquals(1035.2, w.current.pressureHpa!!, 0.0)
        // The station's wind is stale, so the forecast's wind stays.
        assertEquals(3.0, w.current.windMs!!, 0.0)
        assertEquals(300.0, w.current.windFromDeg!!, 0.0)
        // ww 1 isn't weather happening now, so the forecast's snow stays; UV and visibility are the forecast's.
        assertEquals(Condition.SNOW, w.current.condition)
        assertEquals(20.0, w.current.visibilityKm!!, 0.0)
        assertEquals(NowSourceId.NAMEM.id, w.nowSourceId)
        assertNull(w.nowStandInFor)
        // The forecast itself is untouched.
        assertEquals("openmeteo", w.sourceId)
    }

    @Test
    fun oldReadingIsIgnored() {
        val nextDay = Instant.parse("2026-11-23T13:20:00Z").toEpochMilli()
        assertNull(NamemSource.parseReading(listOf(obs), nextDay))
        val w = WeatherRepository.withReading(forecast, null)
        assertEquals(forecast.current, w.current)
        assertEquals(NowSourceId.NAMEM.id, w.nowStandInFor)
        assertNull(w.nowSourceId)
    }
}
