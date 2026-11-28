package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mnweather.data.TempUnit
import org.mnweather.data.Units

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
}
