package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mnweather.data.Condition
import org.mnweather.data.Current
import org.mnweather.data.Day
import org.mnweather.data.Hour
import org.mnweather.data.WeatherData
import org.mnweather.data.trimmedTo
import java.time.ZonedDateTime
import java.time.ZoneId

class StaleDataTest {
    private val zone = ZoneId.of("Asia/Ulaanbaatar")
    private fun at(day: Int, hour: Int) = ZonedDateTime.of(2026, 11, day, hour, 0, 0, 0, zone).toEpochSecond()

    private val saved = WeatherData(
        timeZone = "Asia/Ulaanbaatar",
        current = Current(tempC = -10.0, condition = Condition.CLEAR, isDay = true),
        hourly = (8..20).map { Hour(at(22, it), -10.0, Condition.CLEAR, true) },
        daily = (21..25).map { Day(at(it, 0), -20.0, -5.0, Condition.CLEAR) },
        fetchedAtMillis = at(22, 8) * 1000,
        sourceId = "openmeteo",
    )

    @Test
    fun hoursThatEndedAreDropped() {
        // 14:30: the 14:00 hour is still under way, so it stays and comes first.
        val trimmed = saved.trimmedTo((at(22, 14) + 1800) * 1000)
        assertEquals(at(22, 14), trimmed.hourly.first().epochSec)
        assertEquals(7, trimmed.hourly.size)
    }

    @Test
    fun daysBeforeTodayAreDropped() {
        val trimmed = saved.trimmedTo(at(23, 9) * 1000)
        assertEquals(at(23, 0), trimmed.daily.first().epochSec)
        assertEquals(3, trimmed.daily.size)
        assertEquals(0, trimmed.hourly.size)
    }

    @Test
    fun freshDataIsUnchanged() {
        val trimmed = saved.trimmedTo(at(22, 8) * 1000)
        assertEquals(saved.hourly, trimmed.hourly)
        assertEquals(saved.daily.drop(1), trimmed.daily)
    }
}
