package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mnweather.data.AirQuality
import org.mnweather.data.Pollutant
import org.mnweather.source.OpenMeteoSource

/** The air quality page's pollutant list: what Open-Meteo sends, and how each amount compares with the WHO guideline. */
class PollutantTest {
    @Test
    fun gasesAreReadFromOpenMeteo() {
        val a = OpenMeteoSource.parseAir(
            """{"current":{"us_aqi":154,"pm2_5":12.0,"pm10":14.0,"ozone":80.0,"nitrogen_dioxide":7.0,"sulphur_dioxide":9.0,"carbon_monoxide":901.0}}""",
        )!!
        assertEquals(80.0, a.o3!!, 0.0)
        assertEquals(7.0, a.no2!!, 0.0)
        assertEquals(9.0, a.so2!!, 0.0)
        assertEquals(901.0, a.co!!, 0.0)
        assertEquals(listOf(12.0, 14.0, 80.0, 7.0, 9.0, 901.0), Pollutant.entries.map { it.amountIn(a) })
    }

    @Test
    fun aSourceWithParticlesOnlyListsParticlesOnly() {
        // NAMEM's stations: particles, no gases.
        val namem = AirQuality(usAqi = 180, pm25 = 110.0, pm10 = 150.0)
        assertEquals(listOf(Pollutant.PM25, Pollutant.PM10), Pollutant.entries.filter { it.amountIn(namem) != null })
        assertNull(Pollutant.CO.amountIn(namem))
    }

    @Test
    fun ratioToTheWhoGuidelineAndItsColour() {
        // WHO 2021: PM2.5 15 µg/m³ a day. Ulaanbaatar's winter can be ten times that.
        assertEquals(1.0, Pollutant.PM25.ratio(15.0), 1e-9)
        assertEquals(10.0, Pollutant.PM25.ratio(150.0), 1e-9)
        assertEquals(0.2, Pollutant.CO.ratio(800.0), 1e-9)
        assertEquals(0, Pollutant.band(1.0))
        assertEquals(1, Pollutant.band(1.5))
        assertEquals(2, Pollutant.band(4.0))
        assertEquals(3, Pollutant.band(8.0))
        assertEquals(4, Pollutant.band(10.0))
    }
}
