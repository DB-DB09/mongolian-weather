package org.mnweather.data

import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.ZoneId

/** Weather every source maps into. A null value hides that part of the UI. */
@Serializable
data class WeatherData(
    val timeZone: String,
    val current: Current,
    val hourly: List<Hour>,
    val daily: List<Day>,
    val air: AirQuality? = null,
    val fetchedAtMillis: Long,
    val sourceId: String,
    /** Set when the present conditions were measured by another source ([NowSourceId.id]). */
    val nowSourceId: String? = null,
    /** The chosen source for the present, when it had nothing and the forecast's own stood in. */
    val nowStandInFor: String? = null,
    /** The source that filled values the chosen one lacked ([GapFill]), and which kinds ([FillPart] names). */
    val filledFrom: String? = null,
    val filledParts: List<String> = emptyList(),
)

@Serializable
data class Current(
    val tempC: Double,
    val feelsLikeC: Double? = null,
    val humidityPct: Double? = null,
    val pressureHpa: Double? = null,
    val windMs: Double? = null,
    val windFromDeg: Double? = null,
    val uvIndex: Double? = null,
    val visibilityKm: Double? = null,
    val condition: Condition,
    val isDay: Boolean,
)

/** One forecast step: an hour, or three hours for NAMEM. Values a source doesn't give are null. */
@Serializable
data class Hour(
    val epochSec: Long,
    val tempC: Double,
    val condition: Condition,
    val isDay: Boolean,
    val precipPct: Int? = null,
    val feelsLikeC: Double? = null,
    val humidityPct: Double? = null,
    val pressureHpa: Double? = null,
    val windMs: Double? = null,
    val windFromDeg: Double? = null,
    val uvIndex: Double? = null,
    val visibilityKm: Double? = null,
)

@Serializable
data class Day(
    val epochSec: Long,
    val minC: Double,
    val maxC: Double,
    val condition: Condition,
    val precipPct: Int? = null,
    val uvMax: Double? = null,
    val sunriseSec: Long? = null,
    val sunsetSec: Long? = null,
    val feelsMinC: Double? = null,
    val feelsMaxC: Double? = null,
    /** Rain and melted snow over the day. */
    val precipMm: Double? = null,
    val windMaxMs: Double? = null,
    val windFromDeg: Double? = null,
)

/**
 * The coming day's hours, as the home screen and the detail pages show them: from the first hour
 * through the same time tomorrow (25 hourly steps, or nine of NAMEM's three-hour steps). [hourly]
 * itself runs as far as the source forecasts, for the day pages.
 */
fun WeatherData.nextHours(): List<Hour> {
    val start = hourly.firstOrNull()?.epochSec ?: return emptyList()
    return hourly.takeWhile { it.epochSec <= start + 24 * 3600 }
}

/** The hours that start on [date] in the place's own time zone. */
fun WeatherData.hoursOn(date: java.time.LocalDate): List<Hour> {
    val zone = zone()
    return hourly.filter { Instant.ofEpochSecond(it.epochSec).atZone(zone).toLocalDate() == date }
}

/** The place's own time zone, or the phone's if the name is unknown. */
fun WeatherData.zone(): ZoneId = runCatching { ZoneId.of(timeZone) }.getOrDefault(ZoneId.systemDefault())

/**
 * Drops hours that have already ended and days before today, so saved data that's
 * hours old never labels the past as "now" or shows yesterday's high and low.
 */
fun WeatherData.trimmedTo(nowMillis: Long): WeatherData {
    val nowSec = nowMillis / 1000
    val zone = zone()
    val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
    return copy(
        hourly = hourly.filterIndexed { i, hour ->
            // An hour (or NAMEM's three-hour block) lasts until the next one starts.
            val end = hourly.getOrNull(i + 1)?.epochSec ?: (hour.epochSec + 3600)
            end > nowSec
        },
        air = air?.copy(hourly = air.hourly.filter { it.epochSec + 3600 > nowSec }),
        daily = daily.filter { !Instant.ofEpochSecond(it.epochSec).atZone(zone).toLocalDate().isBefore(today) },
    )
}

@Serializable
data class AirQuality(
    val usAqi: Int,
    val pm25: Double? = null,
    val pm10: Double? = null,
    /** The coming hours, for the air quality page. */
    val hourly: List<AirHour> = emptyList(),
    /** Where these numbers came from ([AirSourceId.id]). */
    val sourceId: String = AirSourceId.OPEN_METEO.id,
    /** The chosen source, when it didn't answer and [sourceId] stood in for it. */
    val standInFor: String? = null,
    /** Ozone, nitrogen dioxide, sulphur dioxide and carbon monoxide now, µg/m³ ([Pollutant]). */
    val o3: Double? = null,
    val no2: Double? = null,
    val so2: Double? = null,
    val co: Double? = null,
    /** agaar.mn's own index, shown instead of [usAqi] when the numbers are agaar.mn's. */
    val agaarIndex: Int? = null,
)

@Serializable
data class AirHour(val epochSec: Long, val usAqi: Int, val pm25: Double? = null, val pm10: Double? = null)

@Serializable
enum class Condition {
    CLEAR, PARTLY_CLOUDY, CLOUDY, FOG, HAZE, WIND, DRIZZLE, RAIN, HEAVY_RAIN,
    SLEET, SNOW, HEAVY_SNOW, HAIL, THUNDERSTORM,
}

/** Temperature bands that choose the landscape, tuned for Mongolia's range. */
enum class TempBand {
    EXTREME_COLD, FREEZING, COLD, COOL, MILD, WARM, HOT;

    companion object {
        fun of(tempC: Double): TempBand = when {
            tempC < -25 -> EXTREME_COLD
            tempC < -10 -> FREEZING
            tempC < 0 -> COLD
            tempC < 10 -> COOL
            tempC < 20 -> MILD
            tempC < 30 -> WARM
            else -> HOT
        }
    }
}

@Serializable
data class Place(
    val nameEn: String,
    val nameCyrl: String? = null,
    val nameMong: String? = null,
    val lat: Double,
    val lon: Double,
    /** The state or province, in Latin letters. */
    val region: String? = null,
    /** ISO country code, such as MN. */
    val country: String? = null,
    /** The state, province or aimag in Mongolian. */
    val regionCyrl: String? = null,
) {
    /** Stable key for the cache and for AccuWeather's location key lookup. */
    val id: String get() = "%.3f,%.3f".format(java.util.Locale.ROOT, lat, lon)
}

enum class AppLang { CYRILLIC, TRADITIONAL, ENGLISH }

enum class AppTheme { OLED, DARK, LIGHT }

/**
 * How traditional script pages are laid out: sideways, with columns running left to right
 * (the classic layout), or down, with cards stacked top to bottom and the vertical text
 * wrapped in bands (an experiment, suggested by a tester).
 */
enum class ScriptLayout { SIDEWAYS, DOWN }

/** How the air quality page draws the coming hours: a line like the temperature's, or bars. */
enum class AirChartStyle { LINE, BARS }

/** The look of the app. Some designs only make sense with one theme. */
enum class DesignStyle {
    MATERIAL3, LINEAR, CARDBOARD, RETRO;

    fun availableWith(theme: AppTheme): Boolean = when (this) {
        LINEAR -> theme == AppTheme.OLED
        CARDBOARD -> theme == AppTheme.LIGHT
        MATERIAL3, RETRO -> true
    }
}

enum class SourceId(val id: String) { OPEN_METEO("openmeteo"), ACCUWEATHER("accu"), NAMEM("namem") }

/**
 * Where air quality comes from, chosen apart from the weather: Open-Meteo's model (CAMS), or
 * stations in Mongolia, from agaar.mn or NAMEM.
 */
enum class AirSourceId(val id: String) {
    OPEN_METEO("openmeteo"), AGAAR("agaar"), NAMEM("namem");

    /** The source to ask for [place]: outside Mongolia there are no stations, only the model. */
    fun at(place: Place): AirSourceId = if (place.isInMongolia()) this else OPEN_METEO
}

/**
 * Where "now" comes from: the weather source's own present conditions, or what NAMEM's nearest
 * station measured, laid over whichever forecast is chosen.
 */
enum class NowSourceId(val id: String) { FORECAST("forecast"), NAMEM("namem") }

data class AppSettings(
    val onboarded: Boolean = false,
    val lang: AppLang = AppLang.CYRILLIC,
    val theme: AppTheme = AppTheme.OLED,
    val design: DesignStyle = DesignStyle.MATERIAL3,
    val source: SourceId = SourceId.OPEN_METEO,
    val airSource: AirSourceId = AirSourceId.OPEN_METEO,
    val nowSource: NowSourceId = NowSourceId.FORECAST,
    val units: Units = Units(),
    val scriptLayout: ScriptLayout = ScriptLayout.SIDEWAYS,
    val airChart: AirChartStyle = AirChartStyle.LINE,
    /** Every home card in the chosen order, including [hiddenCards]. */
    val homeOrder: List<HomeCard> = HomeCard.entries,
    val hiddenCards: Set<HomeCard> = emptySet(),
    /** The map layer last looked at. */
    val mapLayer: MapLayer = MapLayer.AIR,
    val accuKey: String = "",
    val place: Place = Places.ULAANBAATAR,
    /** Cities the user has saved, in their own order. [place] is the one shown; see SavedPlaces.kt. */
    val savedPlaces: List<Place> = emptyList(),
    /** Where the device was last found, once "Use my location" has been used. */
    val herePlace: Place? = null,
    /** The place follows the device's location instead of a chosen city. */
    val followLocation: Boolean = false,
)

/** Changing the theme drops a design that doesn't support it, falling back to Material 3. */
fun AppSettings.withTheme(theme: AppTheme): AppSettings =
    copy(theme = theme, design = if (design.availableWith(theme)) design else DesignStyle.MATERIAL3)

/** A design the current theme doesn't support is ignored. */
fun AppSettings.withDesign(design: DesignStyle): AppSettings =
    if (design.availableWith(theme)) copy(design = design) else this
