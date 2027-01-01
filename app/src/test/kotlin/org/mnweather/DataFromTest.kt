package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mnweather.data.AirQuality
import org.mnweather.data.AirSourceId
import org.mnweather.data.AppLang
import org.mnweather.data.AppSettings
import org.mnweather.data.Condition
import org.mnweather.data.Current
import org.mnweather.data.NowSourceId
import org.mnweather.data.SourceId
import org.mnweather.data.WeatherData
import org.mnweather.i18n.stringsFor
import org.mnweather.ui.home.dataFromLines
import org.mnweather.ui.settings.sourcesSummary

class DataFromTest {
    private val s = stringsFor(AppLang.ENGLISH)
    private val base = WeatherData(
        timeZone = "Asia/Ulaanbaatar",
        current = Current(tempC = -10.0, condition = Condition.CLOUDY, isDay = true),
        hourly = emptyList(), daily = emptyList(), fetchedAtMillis = 0, sourceId = "openmeteo",
    )

    @Test
    fun oneSourceForEverything() {
        val w = base.copy(air = AirQuality(usAqi = 40))
        assertEquals(listOf("Forecast" to "Open-Meteo", "Air quality" to "Open-Meteo"), dataFromLines(w, s))
    }

    @Test
    fun mixedSourcesAndStandIns() {
        val w = base.copy(
            nowSourceId = NowSourceId.NAMEM.id,
            air = AirQuality(usAqi = 180, standInFor = AirSourceId.NAMEM.id),
        )
        assertEquals(
            listOf("Forecast" to "Open-Meteo", "Now" to "NAMEM station", "Air quality" to "Open-Meteo, in place of NAMEM"),
            dataFromLines(w, s),
        )
        val noReading = base.copy(nowStandInFor = NowSourceId.NAMEM.id)
        assertEquals("Now" to "Open-Meteo, in place of NAMEM", dataFromLines(noReading, s)[1])
    }

    @Test
    fun cyrillic() {
        val w = base.copy(air = AirQuality(usAqi = 180, standInFor = AirSourceId.NAMEM.id))
        assertEquals("Open-Meteo, ЦУОШГ-ын оронд", dataFromLines(w, stringsFor(AppLang.CYRILLIC)).last().second)
    }

    @Test
    fun settingsNameEachSourceOnce() {
        val settings = AppSettings()
        assertEquals("Open-Meteo", settings.sourcesSummary(s))
        assertEquals("AccuWeather · Open-Meteo", settings.copy(source = SourceId.ACCUWEATHER).sourcesSummary(s))
        assertEquals("Open-Meteo · NAMEM", settings.copy(nowSource = NowSourceId.NAMEM, airSource = AirSourceId.NAMEM).sourcesSummary(s))
    }
}
