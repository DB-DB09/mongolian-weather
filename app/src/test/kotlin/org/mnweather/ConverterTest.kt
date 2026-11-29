package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mnweather.data.ConvUnit
import org.mnweather.data.Converter
import org.mnweather.data.Quantity

class ConverterTest {
    private fun unit(id: String) = ConvUnit.ALL.first { it.id == id }
    private fun convert(v: Double, from: String) = Converter.convert(v, unit(from)).associate { it.first.id to Converter.format(it.second) }

    @Test
    fun oneMetre() {
        val r = convert(1.0, "m")
        assertEquals("39.37", r["in"])
        assertEquals("3.2808", r["ft"])
        assertEquals("1.0936", r["yd"])
        assertEquals("100", r["cm"])
        assertEquals("0.00062137", r["mi"])
        assertEquals("1", r["m"])
    }

    @Test
    fun otherQuantities() {
        assertEquals("1.6093", convert(1.0, "mi")["km"])
        assertEquals("32", convert(0.0, "°C")["°F"])
        assertEquals("-40", convert(-40.0, "°F")["°C"])
        assertEquals("273.15", convert(0.0, "°C")["K"])
        assertEquals("36", convert(10.0, "m/s")["km/h"])
        assertEquals("1.9438", convert(1.0, "m/s")["kn"])
        assertEquals("760", convert(1013.25, "hPa")["mmHg"])
        assertEquals("29.921", convert(1013.25, "hPa")["inHg"])
        // Every unit of a quantity is listed, in the same order.
        assertEquals(ConvUnit.of(Quantity.PRESSURE).map { it.id }, Converter.convert(1.0, unit("kPa")).map { it.first.id })
    }

    @Test
    fun formatting() {
        assertEquals("0", Converter.format(0.0))
        assertEquals("1609.3", Converter.format(1609.344))
        assertEquals("123460", Converter.format(123456.0))
    }
}
