package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.AppLang
import org.mnweather.data.Condition
import org.mnweather.data.Places
import org.mnweather.data.TempBand
import org.mnweather.source.AccuLocation
import org.mnweather.source.AccuTimeZone
import org.mnweather.source.AccuWeatherSource
import org.mnweather.source.FetchError
import org.mnweather.source.FetchException
import org.mnweather.source.OpenMeteoSource

class SourcesTest {
    // Trimmed from a real api.open-meteo.com response for Ulaanbaatar.
    private val openMeteo = """
        {"timezone":"Asia/Ulaanbaatar",
         "current":{"temperature_2m":-11.1,"relative_humidity_2m":69,"apparent_temperature":-15.2,
          "pressure_msl":1033.1,"weather_code":0,"wind_speed_10m":3.1,"wind_direction_10m":100,
          "uv_index":0.0,"visibility":71360.0,"is_day":0,"new_field":1},
         "hourly":{"time":[1793887200,1793890800],"temperature_2m":[-10.7,null],
          "weather_code":[0,3],"precipitation_probability":[0,5],"is_day":[0,1]},
         "daily":{"time":[1793808000],"temperature_2m_max":[-3.0],"temperature_2m_min":[-12.0],
          "weather_code":[2],"uv_index_max":[1.25],"precipitation_probability_max":[0],
          "sunrise":[1793835766],"sunset":[1793870937]}}
    """

    @Test fun openMeteoForecast() {
        val w = OpenMeteoSource.parseForecast(openMeteo, 1000L)
        assertEquals("Asia/Ulaanbaatar", w.timeZone)
        assertEquals(-11.1, w.current.tempC, 0.0)
        assertEquals(71.36, w.current.visibilityKm!!, 0.001)
        assertFalse(w.current.isDay)
        assertEquals(Condition.CLEAR, w.current.condition)
        assertEquals("an hour with no temperature is dropped", 1, w.hourly.size)
        assertEquals(Condition.PARTLY_CLOUDY, w.daily[0].condition)
        assertEquals(1793835766L, w.daily[0].sunriseSec)
    }

    @Test fun openMeteoAir() {
        val a = OpenMeteoSource.parseAir("""{"current":{"us_aqi":94,"pm2_5":92.2,"pm10":93.6}}""")!!
        assertEquals(94, a.usAqi)
        assertEquals(92.2, a.pm25!!, 0.0)
        assertNull(OpenMeteoSource.parseAir("""{"current":{"us_aqi":null}}"""))
    }

    @Test fun openMeteoSearchEmptyResponse() {
        assertTrue(OpenMeteoSource.parseSearch("""{"generationtime_ms":0.2}""").isEmpty())
    }

    @Test fun searchLanguageFollowsTheScript() {
        // The geocoder knows English and Russian; a Cyrillic query is asked in Russian.
        assertEquals("ru", OpenMeteoSource.searchLanguage(AppLang.CYRILLIC))
        assertEquals("en", OpenMeteoSource.searchLanguage(AppLang.TRADITIONAL))
        assertEquals("en", OpenMeteoSource.searchLanguage(AppLang.ENGLISH))
    }

    @Test(expected = FetchException::class)
    fun malformedJsonIsAFetchError() {
        OpenMeteoSource.parseForecast("<html>", 0L)
    }

    @Test fun missingCurrentTemperatureIsBadData() {
        try {
            OpenMeteoSource.parseForecast("""{"timezone":"UTC","current":{}}""", 0L)
            throw AssertionError("expected failure")
        } catch (e: FetchException) {
            assertEquals(FetchError.BAD_DATA, e.kind)
        }
    }

    @Test fun accuParse() {
        val w = AccuWeatherSource.parse(
            location = AccuLocation("28143", AccuTimeZone("Asia/Ulaanbaatar")),
            currentBody = """[{"WeatherIcon":22,"IsDayTime":true,
                "Temperature":{"Metric":{"Value":-20.0,"Unit":"C"}},
                "RealFeelTemperature":{"Metric":{"Value":-28.0}},"RelativeHumidity":70,
                "Wind":{"Direction":{"Degrees":315},"Speed":{"Metric":{"Value":36.0}}},
                "UVIndex":1,"Visibility":{"Metric":{"Value":12.0}},"Pressure":{"Metric":{"Value":1030.0}}}]""",
            dailyBody = """{"DailyForecasts":[{"EpochDate":100,
                "Sun":{"EpochRise":110,"EpochSet":120},
                "Temperature":{"Minimum":{"Value":-25.0},"Maximum":{"Value":-15.0}},
                "AirAndPollen":[{"Name":"Grass","Value":0},{"Name":"UVIndex","Value":2}],
                "Day":{"Icon":19,"PrecipitationProbability":40},
                "Night":{"Icon":38,"PrecipitationProbability":60}}]}""",
            hourlyBody = """[{"EpochDateTime":200,"WeatherIcon":1,"IsDaylight":false,
                "Temperature":{"Value":-21.0},"PrecipitationProbability":10}]""",
            nowMillis = 1L,
        )
        assertEquals(Condition.HEAVY_SNOW, w.current.condition)
        assertEquals("km/h is converted to m/s", 10.0, w.current.windMs!!, 0.0)
        assertEquals(315.0, w.current.windFromDeg!!, 0.0)
        assertEquals(1.0, w.current.uvIndex!!, 0.0)
        assertEquals("the wetter half of the day wins", 60, w.daily[0].precipPct)
        assertEquals(2.0, w.daily[0].uvMax!!, 0.0)
        assertEquals(110L, w.daily[0].sunriseSec)
        assertEquals(Condition.CLEAR, w.hourly[0].condition)
    }

    @Test fun tempBandEdges() {
        assertEquals(TempBand.EXTREME_COLD, TempBand.of(-25.1))
        assertEquals(TempBand.FREEZING, TempBand.of(-25.0))
        assertEquals(TempBand.COLD, TempBand.of(-0.5))
        assertEquals(TempBand.COOL, TempBand.of(0.0))
        assertEquals(TempBand.HOT, TempBand.of(30.0))
    }

    @Test fun cyrillicCitySearch() {
        assertEquals("Darkhan", Places.searchBuiltIn("дарх").single().nameEn)
        assertEquals("an empty query lists every built-in city", Places.all.size, Places.searchBuiltIn("  ").size)
    }
}
