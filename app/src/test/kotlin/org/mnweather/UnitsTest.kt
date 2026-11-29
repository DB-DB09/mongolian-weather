package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mnweather.data.TempUnit
import org.mnweather.data.DistanceUnit
import org.mnweather.data.PrecipUnit
import org.mnweather.data.PressureUnit
import org.mnweather.data.Units
import org.mnweather.data.WindUnit
import org.mnweather.ui.windText

class UnitsTest {
    private val metric = Units()
    private val imperial = Units(temp = TempUnit.FAHRENHEIT)

    @Test
    fun temperature() {
        assertEquals("-12°", metric.tempText(-12.0))
        assertEquals("32°", imperial.tempText(0.0))
        assertEquals("-40°", imperial.tempText(-40.0)) // where the scales meet
        assertEquals("212°", imperial.tempText(100.0))
        assertEquals("10°", imperial.tempText(-12.2)) // -12.2 °C is 10.04 °F
    }

    @Test
    fun windSpeed() {
        assertEquals(36.0, Units(wind = WindUnit.KMH).wind(10.0), 1e-9)
        assertEquals(22.37, Units(wind = WindUnit.MPH).wind(10.0), 0.01)
        assertEquals(19.44, Units(wind = WindUnit.KNOTS).wind(10.0), 0.01)
        assertEquals(10.0, metric.wind(10.0), 0.0)
        val s = org.mnweather.i18n.stringsFor(org.mnweather.data.AppLang.CYRILLIC)
        assertEquals("36 км/ц", Units(wind = WindUnit.KMH).windText(10.0, s))
    }

    @Test
    fun pressure() {
        assertEquals("1021", metric.pressureNumber(1021.4))
        assertEquals("766", Units(pressure = PressureUnit.MMHG).pressureNumber(1021.4)) // 766.1
        assertEquals("30.16", Units(pressure = PressureUnit.INHG).pressureNumber(1021.4)) // 30.162
        // Standard atmosphere: 1013.25 hPa is 760 mmHg and 29.92 inHg.
        assertEquals(760.0, Units(pressure = PressureUnit.MMHG).pressure(1013.25), 0.01)
        assertEquals(29.92, Units(pressure = PressureUnit.INHG).pressure(1013.25), 0.005)
    }

    @Test
    fun distanceAndPrecipitation() {
        assertEquals("22", metric.distanceNumber(22.4))
        assertEquals("0.3", metric.distanceNumber(0.31)) // fog isn't shown as "0"
        val imperial = Units(distance = DistanceUnit.MI, precip = PrecipUnit.IN)
        assertEquals("6.2", imperial.distanceNumber(10.0))
        assertEquals("14", imperial.distanceNumber(22.4))
        assertEquals("0.8", metric.precipNumber(0.8))
        assertEquals("1.00", imperial.precipNumber(25.4))
        assertEquals("0.03", imperial.precipNumber(0.8))
    }

    @Test
    fun presets() {
        assertEquals(Units(), Units.METRIC)
        val i = Units.IMPERIAL
        assertEquals(listOf("32°", "22", "30.16", "6.2", "1.00"), listOf(i.tempText(0.0), i.wind(10.0).toInt().toString(), i.pressureNumber(1021.4), i.distanceNumber(10.0), i.precipNumber(25.4)))
        // Changing one unit after a preset makes a custom mix that matches neither.
        val mixed = Units.IMPERIAL.copy(pressure = PressureUnit.HPA)
        assert(mixed != Units.METRIC && mixed != Units.IMPERIAL)
    }

    @Test
    fun everyMeasureIsExplainedInBothLanguages() {
        org.mnweather.i18n.UnitTopic.entries.forEach { topic ->
            val en = org.mnweather.i18n.unitExplanation(topic, org.mnweather.data.AppLang.ENGLISH)
            val cy = org.mnweather.i18n.unitExplanation(topic, org.mnweather.data.AppLang.CYRILLIC)
            assert(en.length > 40 && cy.length > 40 && en != cy) { topic.name }
            // Traditional script shows the Cyrillic text.
            assertEquals(cy, org.mnweather.i18n.unitExplanation(topic, org.mnweather.data.AppLang.TRADITIONAL))
        }
    }
}
