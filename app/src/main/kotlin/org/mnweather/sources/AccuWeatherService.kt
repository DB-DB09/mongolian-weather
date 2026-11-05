package org.mnweather.sources

import org.mnweather.util.Json
import org.mnweather.util.Http
import org.mnweather.model.*

/**
 * AccuWeather — endpoints ported from Breezy-Weather sources/accu
 * (AccuDeveloperApi.kt): developer base https://dataservice.accuweather.com/
 *   GET locations/v1/translate?apikey&language&details&alias&q
 *   GET locations/v1/cities/geoposition/search?apikey&language&details&q=lat,lon
 *   GET currentconditions/v1/{city_key}?apikey&language&details
 *   GET forecasts/v1/daily/{1,5,15}day/{city_key}?apikey&language&details&metric
 *   GET forecasts/v1/hourly/{12,24,120,240}hour/{city_key}?...
 *   GET alerts/v1/{city_key}
 * Enterprise-only (base https://api.accuweather.com/): minutely, air-quality,
 * alerts-by-position — see Breezy AccuEnterpriseApi.kt.
 *
 * Key handling: Breezy persists per-source "apikey" in a config store
 * (settings/SourceConfigStore) and falls back to a build-time constant.
 * We require the user-entered key only — nothing hardcoded.
 */
class AccuWeatherService {
    companion object {
        const id = "accu"
        const DEVELOPER_BASE = "https://dataservice.accuweather.com/"
        const ENTERPRISE_BASE = "https://api.accuweather.com/"

        var getApiKey(): String = SettingsModel.accuApiKey
            ?: throw Error.message("AccuWeather API key not set — open Settings")
    }

    // Accu language codes: Cyrillic Mongolian is not offered upstream;
    // "en" is used for API copy, app UI stays Mongolian. TODO: verify list.
    const language = "en"

    override fun fetch(location: Location): WeatherData {
        if (location.cityId == null) {
            // Accu needs a CityKey; resolve one via geoposition first
            val geo = Json.parse(Http.get(
                DEVELOPER_BASE + "locations/v1/cities/geoposition/search" +
                "?apikey=${getApiKey()}&language=${language}&details=false" +
                "&q=${location.latitude},${location.longitude}"
            ))
            location.cityId = Json.str(geo, "Key")
        }
        val key = requireNotNull(location.cityId)

        val current = Json.array(Json.parse(Http.get(
            DEVELOPER_BASE + "currentconditions/v1/${key}" +
            "?apikey=${getApiKey()}&language=${language}&details=true"
        )))[0]

        val daily = Json.parse(Http.get(
            DEVELOPER_BASE + "forecasts/v1/daily/15day/${key}" +
            "?apikey=${getApiKey()}&language=${language}&details=true&metric=true"
        ))

        val d = WeatherData()
        current?.let {
            val temp = Json.obj(Json.val(it, "Temperature"))
            d.temperatureC = Json.num(Json.obj(Json.val(temp, "Metric")), "Value")
            val feels = Json.obj(Json.val(it, "ApparentTemperature"))
            d.feelsLikeC = Json.num(Json.obj(Json.val(feels, "Metric")), "Value")
            val wind = Json.obj(Json.val(it, "Wind"))
            d.windKph = Json.num(Json.obj(Json.val(wind, "Speed")), "Value")
            d.windDeg = Json.num(wind, "Degrees")
            d.humidityPct = Json.num(it, "RelativeHumidity")?.toDouble()
            d.uvIndexNow = Json.num(Json.obj(Json.val(it, "UVIndex")), "Value")
            d.weatherCode = accuCodeToWmo(Json.str(it, "WeatherText"))
        }

        Json.val(daily, "DailyForecasts").list.forEach { day ->
            val temp = Json.obj(Json.val(day, "Temperature"))
            d.days.add(DayForecast(
                dateUtc = Json.parseUtc(Json.str(day, "date")),
                tempMaxC = Json.num(Json.obj(Json.val(temp, "Maximum")), "Value"),
                tempMinC = Json.num(Json.obj(Json.val(temp, "Minimum")), "Value"),
                precipProbPct = Json.num(day, "PrecipitationProbability")?.toDouble()
            ))
        }

        // Air quality: enterprise only. If key lacks it, field stays null =>
        // AQ widget hides (same graceful degradation as Breezy).
        return d
    }

    override fun search(query: String): List<Location> {
        val j = Json.parse(Http.get(
            DEVELOPER_BASE + "locations/v1/translate" +
            "?apikey=${getApiKey()}&language=${language}&details=false&alias=Always" +
            "&q=${query.urlEncode()}"
        ))
        return j.list.map { r ->
            Location(
                latitude = Json.num(Json.obj(Json.val(r, "Position")), "Latitude") ?: 0.0,
                longitude = Json.num(Json.obj(Json.val(r, "Position")), "Longitude") ?: 0.0,
                cityId = Json.str(r, "Key"),
                name = Json.str(r, "EnglishName") ?: ""
            )
        }
    }
}
