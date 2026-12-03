package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mnweather.data.Condition
import org.mnweather.data.Current
import org.mnweather.data.Hour
import org.mnweather.data.WeatherData
import org.mnweather.data.hoursOn
import org.mnweather.data.nextHours
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** Hours for every forecast day: the home screen still shows one day ahead, each day page its own. */
class DayHoursTest {
    private val zone = ZoneId.of("Asia/Ulaanbaatar")
    private fun at(day: Int, hour: Int) = ZonedDateTime.of(2026, 12, day, hour, 0, 0, 0, zone).toEpochSecond()

    private fun weather(hours: List<Long>) = WeatherData(
        timeZone = "Asia/Ulaanbaatar",
        current = Current(tempC = -10.0, condition = Condition.CLEAR, isDay = true),
        hourly = hours.map { Hour(it, -10.0, Condition.CLEAR, true) },
        daily = emptyList(),
        fetchedAtMillis = at(3, 14) * 1000,
        sourceId = "openmeteo",
    )

    /** Hourly from 3 December 14:00 for three days, as Open-Meteo now sends them. */
    private val threeDays = weather((0 until 72).map { at(3, 14) + it * 3600L })

    @Test
    fun homeShowsTheNext24HoursOnly() {
        val next = threeDays.nextHours()
        assertEquals(25, next.size)
        assertEquals(at(3, 14), next.first().epochSec)
        assertEquals(at(4, 14), next.last().epochSec)
    }

    @Test
    fun threeHourStepsGiveNineBlocks() {
        val namem = weather((0 until 24).map { at(3, 15) + it * 3 * 3600L })
        assertEquals(9, namem.nextHours().size)
    }

    @Test
    fun aDayPageGetsItsOwnHoursInThePlacesTimeZone() {
        // 4 December is a whole day: 00:00 to 23:00 Ulaanbaatar time, not UTC.
        val day = threeDays.hoursOn(LocalDate.of(2026, 12, 4))
        assertEquals(24, day.size)
        assertEquals(at(4, 0), day.first().epochSec)
        assertEquals(at(4, 23), day.last().epochSec)
        // Today only has what is left of it.
        assertEquals(10, threeDays.hoursOn(LocalDate.of(2026, 12, 3)).size)
    }

    @Test
    fun aDayBeyondTheHoursIsEmpty() {
        assertEquals(0, threeDays.hoursOn(LocalDate.of(2026, 12, 9)).size)
    }
}
