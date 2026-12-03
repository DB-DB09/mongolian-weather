package org.mnweather.data

/**
 * The pollutants the air quality page lists, with the World Health Organization's 2021 air quality guideline
 * for each (µg/m³; a 24-hour average, except ozone's 8-hour one). The page compares the amount now with it.
 */
enum class Pollutant(val symbol: String, val whoUgm3: Double) {
    PM25("PM2.5", 15.0),
    PM10("PM10", 45.0),
    O3("O₃", 100.0),
    NO2("NO₂", 25.0),
    SO2("SO₂", 40.0),
    CO("CO", 4000.0);

    fun amountIn(air: AirQuality): Double? = when (this) {
        PM25 -> air.pm25
        PM10 -> air.pm10
        O3 -> air.o3
        NO2 -> air.no2
        SO2 -> air.so2
        CO -> air.co
    }

    /** How many times the guideline the amount is: 1.0 is exactly at it. */
    fun ratio(ugm3: Double): Double = ugm3 / whoUgm3

    companion object {
        /** A colour band for a ratio to the guideline, on the same five colours as the AQI: within it, up to 2×, 4×, 8×, beyond. */
        fun band(ratio: Double): Int = when {
            ratio <= 1.0 -> 0
            ratio <= 2.0 -> 1
            ratio <= 4.0 -> 2
            ratio <= 8.0 -> 3
            else -> 4
        }
    }
}
