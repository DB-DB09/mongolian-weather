package org.mnweather.data

import java.math.BigDecimal
import java.math.MathContext

/** What the converter on the Units page can convert. */
enum class Quantity { LENGTH, TEMPERATURE, SPEED, PRESSURE }

/**
 * One unit of a [Quantity], with how to get to and from the quantity's base unit (metre, °C,
 * m/s, hPa). [id] is an international symbol; the screen shows a local one where there is one.
 */
class ConvUnit(val id: String, val quantity: Quantity, val toBase: (Double) -> Double, val fromBase: (Double) -> Double) {
    companion object {
        private fun scale(id: String, q: Quantity, factor: Double) = ConvUnit(id, q, { it * factor }, { it / factor })

        val ALL: List<ConvUnit> = listOf(
            scale("mm", Quantity.LENGTH, 0.001),
            scale("cm", Quantity.LENGTH, 0.01),
            scale("m", Quantity.LENGTH, 1.0),
            scale("km", Quantity.LENGTH, 1000.0),
            scale("in", Quantity.LENGTH, 0.0254),
            scale("ft", Quantity.LENGTH, 0.3048),
            scale("yd", Quantity.LENGTH, 0.9144),
            scale("mi", Quantity.LENGTH, 1609.344),
            scale("°C", Quantity.TEMPERATURE, 1.0),
            ConvUnit("°F", Quantity.TEMPERATURE, { (it - 32) * 5 / 9 }, { it * 9 / 5 + 32 }),
            ConvUnit("K", Quantity.TEMPERATURE, { it - 273.15 }, { it + 273.15 }),
            scale("m/s", Quantity.SPEED, 1.0),
            scale("km/h", Quantity.SPEED, 1 / 3.6),
            scale("mph", Quantity.SPEED, 0.44704),
            scale("kn", Quantity.SPEED, 1852.0 / 3600),
            scale("hPa", Quantity.PRESSURE, 1.0),
            scale("kPa", Quantity.PRESSURE, 10.0),
            scale("mmHg", Quantity.PRESSURE, 1.333224),
            scale("inHg", Quantity.PRESSURE, 33.86389),
        )

        fun of(q: Quantity) = ALL.filter { it.quantity == q }
    }
}

object Converter {
    /** [value] in [from], as every unit of the same quantity (including [from] itself). */
    fun convert(value: Double, from: ConvUnit): List<Pair<ConvUnit, Double>> {
        val base = from.toBase(value)
        return ConvUnit.of(from.quantity).map { it to it.fromBase(base) }
    }

    /** Five significant figures, without trailing zeros: 39.37, 3.2808, 1609.3, 0.00062137. */
    fun format(v: Double): String {
        if (v == 0.0 || !v.isFinite()) return if (v.isFinite()) "0" else "—"
        return BigDecimal(v).round(MathContext(5)).stripTrailingZeros().toPlainString()
    }
}
