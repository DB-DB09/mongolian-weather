package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.mnweather.data.AppLang
import org.mnweather.data.Condition
import org.mnweather.data.Current
import org.mnweather.data.Day
import org.mnweather.data.FillPart
import org.mnweather.data.GapFill
import org.mnweather.data.Hour
import org.mnweather.data.WeatherData
import org.mnweather.i18n.stringsFor
import org.mnweather.ui.home.dataFromLines

class GapFillTest {
    private val t0 = 1_795_870_800L // 2026-11-28 21:00 in Ulaanbaatar, on the hour

    // Like NAMEM: temperature, conditions and wind, but no humidity, pressure, UV or visibility.
    private val namem = WeatherData(
        timeZone = "Asia/Ulaanbaatar",
        current = Current(tempC = -12.0, humidityPct = 70.0, condition = Condition.SNOW, isDay = true),
        hourly = listOf(
            Hour(t0, -12.0, Condition.SNOW, true, precipPct = 40, windMs = 3.0),
            Hour(t0 + 3 * 3600, -10.0, Condition.CLOUDY, true, precipPct = 10, windMs = 4.0),
        ),
        daily = listOf(Day(t0 - 8 * 3600, -20.0, -8.0, Condition.SNOW, precipPct = 60)),
        fetchedAtMillis = 0, sourceId = "namem",
    )

    private val openMeteo = WeatherData(
        timeZone = "Asia/Ulaanbaatar",
        current = Current(
            tempC = -11.0, feelsLikeC = -16.0, humidityPct = 80.0, pressureHpa = 1030.0,
            windMs = 2.0, windFromDeg = 270.0, uvIndex = 1.0, visibilityKm = 15.0, condition = Condition.CLOUDY, isDay = true,
        ),
        hourly = (0 until 6).map { i ->
            Hour(t0 + i * 3600, -11.0, Condition.CLOUDY, true, precipPct = 99, humidityPct = 75.0, pressureHpa = 1029.0 + i, uvIndex = 1.0, visibilityKm = 20.0)
        },
        daily = listOf(Day(t0 - 8 * 3600, -19.0, -9.0, Condition.CLOUDY, precipPct = 99, uvMax = 2.0, sunriseSec = t0 + 600, sunsetSec = t0 + 30000)),
        fetchedAtMillis = 0, sourceId = "openmeteo",
    )

    @Test
    fun onlyMissingValuesAreFilled() {
        val w = GapFill.fill(namem, openMeteo)
        // NAMEM's own values stay.
        assertEquals(-12.0, w.current.tempC, 0.0)
        assertEquals(70.0, w.current.humidityPct!!, 0.0)
        assertEquals(Condition.SNOW, w.current.condition)
        assertEquals(40, w.hourly[0].precipPct)
        assertEquals(3.0, w.hourly[0].windMs!!, 0.0)
        val block2 = w.hourly.single { it.epochSec == t0 + 3 * 3600 }
        assertEquals(-8.0, w.daily[0].maxC, 0.0)
        assertEquals(60, w.daily[0].precipPct)
        // What NAMEM lacked comes from Open-Meteo, for the same hour.
        assertEquals(1030.0, w.current.pressureHpa!!, 0.0)
        assertEquals(15.0, w.current.visibilityKm!!, 0.0)
        assertEquals(1029.0, w.hourly[0].pressureHpa!!, 0.0)
        assertEquals(1032.0, block2.pressureHpa!!, 0.0) // 3 hours later
        assertEquals(75.0, block2.humidityPct!!, 0.0)
        assertEquals(Condition.CLOUDY, block2.condition)
        assertEquals(10, block2.precipPct)
        assertEquals(2.0, w.daily[0].uvMax!!, 0.0)
        assertEquals(t0 + 600, w.daily[0].sunriseSec)
        assertEquals("openmeteo", w.filledFrom)
        assertEquals(
            listOf(FillPart.FEELS_LIKE, FillPart.HUMIDITY, FillPart.PRESSURE, FillPart.WIND, FillPart.UV, FillPart.VISIBILITY, FillPart.SUN, FillPart.HOURS).map { it.name },
            w.filledParts,
        )
        // The forecast is still NAMEM's.
        assertEquals("namem", w.sourceId)
    }

    @Test
    fun nothingMissingNothingFilled() {
        val complete = openMeteo.copy(sourceId = "accu")
        assertSame(complete, GapFill.fill(complete, openMeteo))
        assertNull(GapFill.fill(complete, openMeteo).filledFrom)
    }

    @Test
    fun dataFromNamesTheFilledParts() {
        val w = GapFill.fill(namem, openMeteo)
        val line = dataFromLines(w, stringsFor(AppLang.ENGLISH))[1]
        assertEquals("Open-Meteo", line.second)
        assert(line.first.startsWith("Feels like, Humidity, Pressure")) { line.first }
    }

    /** Open-Meteo's hours for two days, as it now sends them. */
    private val openMeteoTwoDays = openMeteo.copy(hourly = (0 until 48).map { i -> Hour(t0 + i * 3600, -15.0, Condition.CLEAR, false) })

    @Test
    fun everyHourIsThereWithTheSourcesOwnHoursKept() {
        val w = GapFill.fill(namem, openMeteoTwoDays)
        // One entry per hour for both days, in order.
        assertEquals((0 until 48).map { t0 + it * 3600 }, w.hourly.map { it.epochSec })
        // NAMEM's two 3-hour blocks keep their own forecast; the hours between and after are Open-Meteo's.
        assertEquals(Condition.SNOW, w.hourly[0].condition)
        assertEquals(-12.0, w.hourly[0].tempC, 0.0)
        assertEquals(Condition.CLOUDY, w.hourly[3].condition)
        assertEquals(-10.0, w.hourly[3].tempC, 0.0)
        assertEquals(Condition.CLEAR, w.hourly[1].condition) // between the blocks
        assertEquals(Condition.CLEAR, w.hourly[47].condition) // after NAMEM's last block
        assert(FillPart.HOURS.name in w.filledParts)
        val line = dataFromLines(w, stringsFor(AppLang.ENGLISH))[1]
        assert(line.first.endsWith("Other hours")) { line.first }
    }

    @Test
    fun hoursBeforeTheSourcesForecastStartsAreFilled() {
        // NAMEM's forecast can start a few hours from now; the hours until then come from Open-Meteo.
        val earlier = openMeteoTwoDays.copy(hourly = listOf(Hour(t0 - 3600, -9.0, Condition.CLEAR, false)) + openMeteoTwoDays.hourly)
        val w = GapFill.fill(namem, earlier)
        assertEquals(t0 - 3600, w.hourly.first().epochSec)
        assertEquals(Condition.SNOW, w.hourly[1].condition) // then NAMEM's own block
    }
}
