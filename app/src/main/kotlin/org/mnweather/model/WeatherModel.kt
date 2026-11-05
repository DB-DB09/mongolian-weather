package org.mnweather.model

/**
 * Unified weather model every provider maps into. Modeled on Breezy-Weather's
 * `common/basic/models/weather/*` set (Weather, UV, AirQuality, Wind...),
 * simplified for v0. All values nullable => widgets hide when missing.
 */
class WeatherData {
    // essentials
    var temperatureC: Double? = null
    var feelsLikeC: Double? = null
    var humidityPct: Double? = null
    var pressureHpa: Double? = null
    var precipitationMm: Double? = null
    var weatherCode: Int? = null // WMO code

    // wind (modeled on Breezy Wind.kt: speed + direction in degrees)
    var windKph: Double? = null
    var windDeg: Double? = null // direction wind comes FROM

    // UV index (Breezy UV.kt: index + strength buckets)
    var uvIndexNow: Double? = null
    var uvIndexMaxToday: Double? = null

    // air quality (Breezy AirQuality.kt: 0-5 index + pollutants)
    var airQualityIndex: Double? = null // 0..5 (Breezy scale)
    var pm25: Double? = null
    var pm10: Double? = null

    // astronomy
    var sunriseUtc: Long? = null // unixtime (Open-Meteo timeformat=unixtime)
    var sunsetUtc: Long? = null

    // hourly strips for trend widgets
    val hourlyTemps = mutableListOf<Double>()
    val hourlyUv = mutableListOf<Double>()
    val hourlyPrecipProb = mutableListOf<Double>()

    // daily forecast
    val days = mutableListOf<DayForecast>()
}

class DayForecast {
    var dateUtc: Long? = null
    var tempMinC: Double? = null
    var tempMaxC: Double? = null
    var weatherCode: Int? = null
    var uvMax: Double? = null
    var precipProbPct: Double? = null
}

class Location(
    var latitude: Double = 47.35,
    var longitude: Double = 105.82,
    var cityId: String? = null, // AccuWeather CityKey (Breezy stores it too)
    var name: String = ""
) {
    companion object {
        const DEFAULT = Location() // Ulaanbaatar, Asia/Ulaanbaatar
    }
}
