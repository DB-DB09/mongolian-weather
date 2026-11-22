package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mnweather.data.Condition
import org.mnweather.data.Current
import org.mnweather.data.Hour
import org.mnweather.data.WeatherData
import org.mnweather.data.trimmedTo
import org.mnweather.source.OpenMeteoSource
import org.mnweather.ui.detail.dewPointC

class DetailTest {
    @Test
    fun dewPoint() {
        // Reference values from the Magnus formula tables.
        assertEquals(9.3, dewPointC(20.0, 50.0), 0.1)
        assertEquals(20.0, dewPointC(20.0, 100.0), 0.01)
        assertEquals(-18.0, dewPointC(-14.6, 75.0), 0.5)
    }

    @Test
    fun hourlyAirQuality() {
        val air = OpenMeteoSource.parseAir(
            """{"current":{"us_aqi":94,"pm2_5":33.1,"pm10":40.0},
                "hourly":{"time":[100,3700,7300],"us_aqi":[94,89,null],"pm2_5":[33.1,30.0,null],"pm10":[40,38,null]}}""",
        )!!
        assertEquals(94, air.usAqi)
        assertEquals(listOf(94, 89), air.hourly.map { it.usAqi })
    }

    @Test
    fun threeHourBlocksLastUntilTheNextOne() {
        val blocks = listOf(0L, 10_800L, 21_600L).map { Hour(it, -10.0, Condition.CLEAR, true) }
        val w = WeatherData(
            timeZone = "UTC",
            current = Current(tempC = -10.0, condition = Condition.CLEAR, isDay = true),
            hourly = blocks, daily = emptyList(), fetchedAtMillis = 0, sourceId = "namem",
        )
        // Two hours in, the first block (0–3 h) is still under way.
        assertEquals(3, w.trimmedTo(7_200_000).hourly.size)
        // Four hours in, it has ended.
        assertEquals(listOf(10_800L, 21_600L), w.trimmedTo(14_400_000).hourly.map { it.epochSec })
    }
}
