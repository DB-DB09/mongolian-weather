package org.mnweather.sources

import org.mnweather.util.Json
import org.mnweather.util.Http
import org.mnweather.model.*

/**
 * Open-Meteo — free, keyless. Endpoints/params follow Breezy-Weather's
 * sources/openmeteo (OpenMeteoWeatherApi/AirQualityApi/GeocodingApi):
 *   https://api.open-meteo.com/v1/forecast?timezone=auto&timeformat=unixtime
 *   https://air-quality-api.open-meteo.com/v1/air-quality
 *   https://geocoding-api.open-meteo.com/v1/search
 */
class OpenMeteoService {
    companion object {
        const id = "openmeteo"
        const WEATHER_BASE = "https://api.open-meteo.com/"
        const AIR_BASE = "https://air-quality-api.open-meteo.com/"
    }

    override fun fetch(location: Location): WeatherData {
        val weatherUrl = WEATHER_BASE + "v1/forecast?timezone=auto&timeformat=unixtime" +
            "&latitude=${location.latitude}&longitude=${location.longitude}" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature," +
            "pressure_msl,precipitation,weather_code,wind_speed_10m,wind_direction_10m" +
            "&hourly=temperature_2m,uv_index,precipitation_probability&forecast_hours=24" +
            "&daily=temperature_2m_max,temperature_2m_min,weather_code,uv_index_max," +
            "precipitation_probability_max,sunrise,sunset&forecast_days=7"

        val airUrl = AIR_BASE + "v1/air-quality?timezone=auto&timeformat=unixtime" +
            "&latitude=${location.latitude}&longitude=${location.longitude}" +
            "&current=usvca,index_pm10,index_pm25"

        val w = Json.parse(Http.get(weatherUrl))
        val a = Json.parse(Http.get(airUrl))

        val d = WeatherData()
        val cur = Json.obj(Json.val(w, "current"))
        d.temperatureC = Json.num(cur, "temperature_2m")
        d.feelsLikeC = Json.num(cur, "apparent_temperature")
        d.humidityPct = Json.num(cur, "relative_humidity_2m")
        d.pressureHpa = Json.num(cur, "pressure_msl")
        d.precipitationMm = Json.num(cur, "precipitation")
        d.weatherCode = Json.num(cur, "weather_code")?.toInt()
        d.windKph = Json.num(cur, "wind_speed_10m")
        d.windDeg = Json.num(cur, "wind_direction_10m")

        Json.num(Json.obj(Json.val(w, "current")), "uv_index")?.let { d.uvIndexNow = it }

        // hourly/daily arrays
        d.hourlyUv.addAll(Json.nums(Json.val(Json.obj(Json.val(w, "hourly")), "uv_index")))
        d.hourlyTemps.addAll(Json.nums(Json.val(Json.obj(Json.val(w, "hourly")), "temperature_2m")))
        d.hourlyPrecipProb.addAll(Json.nums(Json.val(Json.obj(Json.val(w, "hourly")), "precipitation_probability")))

        Json.obj(Json.val(w, "daily"))?.let { daily ->
            val times = Json.nums(Json.val(daily, "time"))
            val maxs = Json.nums(Json.val(daily, "temperature_2m_max"))
            val mins = Json.nums(Json.val(daily, "temperature_2m_min"))
            times.forEachIndexed { i, t ->
                d.days.add(DayForecast(
                    dateUtc = t,
                    tempMaxC = maxs.getOrNull(i),
                    tempMinC = mins.getOrNull(i)
                ))
            }
        }

        // air quality: usvca is 0..5 like Breezy AirQuality scale
        val aqCur = Json.obj(Json.val(a, "current"))
        d.airQualityIndex = Json.num(aqCur, "usvca")
        d.pm10 = Json.num(aqCur, "index_pm10")
        d.pm25 = Json.num(aqCur, "index_pm25")

        return d
    }

    override fun search(query: String): List<Location> {
        val j = Json.parse(Http.get("https://geocoding-api.open-meteo.com/v1/search" +
            "?name=${query.urlEncode()}&count=10&language=mn&format=json"))
        return Json.val(j, "results").list.map { r ->
            Location(
                latitude = Json.num(r, "latitude") ?: 0.0,
                longitude = Json.num(r, "longitude") ?: 0.0,
                name = Json.str(r, "name") ?: ""
            )
        }
    }
}
