package org.mnweather.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import org.mnweather.data.AppLang
import org.mnweather.data.Condition

/**
 * All UI text. Being one class means the compiler rejects a language with a
 * missing string, except the lists and map, which StringsTest checks.
 *
 * In TRADITIONAL, ᠎ is the Mongolian vowel separator and   the narrow
 * space before case suffixes. Both affect letter shapes, so keep them.
 * The traditional spellings are drafts that a fluent reader should review.
 */
data class Strings(
    val vertical: Boolean,
    val appName: String,
    val settings: String,
    val back: String,
    val refresh: String,
    val search: String,
    val mongoliaCities: String,
    val noResults: String,
    val now: String,
    val today: String,
    val hourly: String,
    val daily: String,
    val feelsLike: String,
    val high: String,
    val low: String,
    val humidity: String,
    val wind: String,
    val pressure: String,
    val uv: String,
    val airQuality: String,
    val sunrise: String,
    val sunset: String,
    val visibility: String,
    val updated: String,
    val language: String,
    val theme: String,
    val themeOled: String,
    val themeDark: String,
    val themeLight: String,
    val source: String,
    val sourceOpenMeteo: String,
    val sourceAccu: String,
    val accuKey: String,
    val accuKeyHint: String,
    val about: String,
    val credits: String,
    val chooseLanguage: String,
    val start: String,
    val loading: String,
    val retry: String,
    val errNetwork: String,
    val errNoKey: String,
    val errBadKey: String,
    val errQuota: String,
    val errServer: String,
    val windUnit: String,
    val pressureUnit: String,
    val kmUnit: String,
    val conditions: Map<Condition, String>,
    /** Monday first, matching java.time.DayOfWeek. */
    val weekdays: List<String>,
    /** Low, moderate, high, very high, extreme. */
    val uvLevels: List<String>,
    /** The six US AQI categories, best first. */
    val aqiLevels: List<String>,
    /** N, NE, E, SE, S, SW, W, NW. */
    val compass: List<String>,
)

/** Credits are legal attributions, so they stay readable in every language. */
private const val CREDITS =
    "Weather data: Open-Meteo.com (CC BY 4.0), AccuWeather. " +
        "Source design informed by Breezy Weather (LGPL-3.0). " +
        "Font: Noto Sans Mongolian (SIL OFL 1.1)."

val Cyrillic = Strings(
    vertical = false,
    appName = "Цаг агаар",
    settings = "Тохиргоо",
    back = "Буцах",
    refresh = "Шинэчлэх",
    search = "Хот хайх",
    mongoliaCities = "Монголын хотууд",
    noResults = "Илэрц олдсонгүй",
    now = "Одоо",
    today = "Өнөөдөр",
    hourly = "Цагаар",
    daily = "Өдрөөр",
    feelsLike = "Мэдрэгдэх",
    high = "Их",
    low = "Бага",
    humidity = "Чийгшил",
    wind = "Салхи",
    pressure = "Даралт",
    uv = "Хэт ягаан туяа",
    airQuality = "Агаарын чанар",
    sunrise = "Нар мандах",
    sunset = "Нар жаргах",
    visibility = "Үзэгдэх орчин",
    updated = "Шинэчилсэн",
    language = "Хэл",
    theme = "Загвар",
    themeOled = "OLED хар",
    themeDark = "Бараан",
    themeLight = "Цайвар",
    source = "Мэдээллийн эх сурвалж",
    sourceOpenMeteo = "Open-Meteo (түлхүүргүй)",
    sourceAccu = "AccuWeather (өөрийн түлхүүр)",
    accuKey = "AccuWeather API түлхүүр",
    accuKeyHint = "Түлхүүр зөвхөн энэ төхөөрөмжид хадгалагдана.",
    about = "Тухай",
    credits = CREDITS,
    chooseLanguage = "Хэлээ сонгоно уу",
    start = "Эхлэх",
    loading = "Ачаалж байна…",
    retry = "Дахин оролдох",
    errNetwork = "Интернэтэд холбогдож чадсангүй.",
    errNoKey = "AccuWeather API түлхүүрээ тохиргоонд оруулна уу.",
    errBadKey = "AccuWeather API түлхүүр буруу байна.",
    errQuota = "Өнөөдрийн хүсэлтийн хязгаар дууссан. Дараа дахин оролдоно уу.",
    errServer = "Цаг агаарын мэдээ авахад алдаа гарлаа.",
    windUnit = "м/с",
    pressureUnit = "гПа",
    kmUnit = "км",
    conditions = mapOf(
        Condition.CLEAR to "Цэлмэг",
        Condition.PARTLY_CLOUDY to "Багавтар үүлтэй",
        Condition.CLOUDY to "Үүлэрхэг",
        Condition.FOG to "Манантай",
        Condition.HAZE to "Утаатай",
        Condition.WIND to "Салхитай",
        Condition.DRIZZLE to "Шиврээ бороо",
        Condition.RAIN to "Бороотой",
        Condition.HEAVY_RAIN to "Аадар бороо",
        Condition.SLEET to "Нойтон цас",
        Condition.SNOW to "Цастай",
        Condition.HEAVY_SNOW to "Их цас",
        Condition.HAIL to "Мөндөр",
        Condition.THUNDERSTORM to "Аянга цахилгаан",
    ),
    weekdays = listOf("Даваа", "Мягмар", "Лхагва", "Пүрэв", "Баасан", "Бямба", "Ням"),
    uvLevels = listOf("Бага", "Дунд", "Өндөр", "Маш өндөр", "Хэт өндөр"),
    aqiLevels = listOf("Сайн", "Дунд", "Эмзэг бүлэгт хортой", "Хортой", "Маш хортой", "Аюултай"),
    compass = listOf(
        "Хойд", "Зүүн хойд", "Зүүн", "Зүүн өмнөд", "Өмнөд", "Баруун өмнөд", "Баруун", "Баруун хойд",
    ),
)

val Traditional = Cyrillic.copy(
    vertical = true,
    appName = "ᠴᠠᠭ ᠠᠭᠠᠷ",
    settings = "ᠲᠣᠬᠢᠷᠭᠠᠭ᠎ᠠ",
    back = "ᠪᠤᠴᠠᠬᠤ",
    refresh = "ᠰᠢᠨᠡᠴᠢᠯᠡᠬᠦ",
    search = "ᠬᠣᠲᠠ ᠬᠠᠢᠬᠤ",
    mongoliaCities = "ᠮᠣᠩᠭᠣᠯ ᠤᠨ ᠬᠣᠲᠠ ᠨᠤᠭᠤᠳ".replace(" ᠤᠨ", " ᠤᠨ"),
    noResults = "ᠣᠯᠳᠠᠭᠰᠠᠨ ᠦᠭᠡᠢ",
    now = "ᠣᠳᠣ",
    today = "ᠥᠨᠦᠳᠦᠷ",
    hourly = "ᠴᠠᠭ ᠢᠶᠠᠷ",
    daily = "ᠡᠳᠦᠷ ᠢᠶᠡᠷ",
    feelsLike = "ᠮᠡᠳᠡᠷᠡᠭᠳᠡᠬᠦ",
    high = "ᠶᠡᠬᠡ",
    low = "ᠪᠠᠭ᠎ᠠ",
    humidity = "ᠴᠢᠭᠢᠭᠰᠢᠯ",
    wind = "ᠰᠠᠯᠬᠢ",
    pressure = "ᠳᠠᠷᠤᠯᠲᠠ",
    uv = "ᠬᠡᠲᠦ ᠶᠠᠭᠠᠨ ᠳᠤᠶᠠᠭ᠎ᠠ",
    airQuality = "ᠠᠭᠠᠷ ᠤᠨ ᠴᠢᠨᠠᠷ",
    sunrise = "ᠨᠠᠷᠠ ᠮᠠᠨᠳᠤᠬᠤ",
    sunset = "ᠨᠠᠷᠠ ᠵᠠᠷᠭᠠᠬᠤ",
    visibility = "ᠦᠵᠡᠭᠳᠡᠬᠦ ᠣᠷᠴᠢᠨ",
    updated = "ᠰᠢᠨᠡᠴᠢᠯᠡᠭᠰᠡᠨ",
    language = "ᠬᠡᠯᠡ",
    theme = "ᠵᠠᠭᠪᠤᠷ",
    themeOled = "OLED ᠬᠠᠷ᠎ᠠ",
    themeDark = "ᠪᠠᠷᠠᠭᠠᠨ",
    themeLight = "ᠴᠠᠢᠪᠠᠷ",
    source = "ᠮᠡᠳᠡᠭᠡ ᠶᠢᠨ ᠡᠬᠢ ᠰᠤᠷᠪᠠᠯᠵᠢ",
    sourceOpenMeteo = "Open-Meteo",
    sourceAccu = "AccuWeather",
    accuKey = "AccuWeather API key",
    accuKeyHint = "ᠲᠦᠯᠬᠢᠭᠦᠷ ᠵᠥᠪᠬᠡᠨ ᠡᠨᠡ ᠲᠥᠬᠥᠭᠡᠷᠡᠮᠵᠢ ᠳᠦ ᠬᠠᠳᠠᠭᠠᠯᠠᠭᠳᠠᠨ᠎ᠠ".replace(" ᠳᠦ", " ᠳᠦ"),
    about = "ᠲᠤᠬᠠᠢ",
    chooseLanguage = "ᠬᠡᠯᠡ ᠰᠣᠩᠭᠣᠬᠤ",
    start = "ᠡᠬᠢᠯᠡᠬᠦ",
    loading = "ᠠᠴᠢᠶᠠᠯᠠᠵᠤ ᠪᠠᠢᠨ᠎ᠠ",
    retry = "ᠳᠠᠬᠢᠨ ᠣᠷᠤᠯᠳᠠᠬᠤ",
    errNetwork = "ᠢᠨᠲᠧᠷᠨᠧᠲ ᠲᠦ ᠬᠣᠯᠪᠣᠭᠳᠠᠭᠰᠠᠨ ᠦᠭᠡᠢ",
    errNoKey = "AccuWeather API key ᠣᠷᠤᠭᠤᠯᠤᠭᠠᠷᠠᠢ",
    errBadKey = "AccuWeather API key ᠪᠤᠷᠤᠭᠤ",
    errQuota = "ᠥᠨᠦᠳᠦᠷ ᠦᠨ ᠬᠢᠵᠠᠭᠠᠷ ᠳᠠᠭᠤᠰᠪᠠ",
    errServer = "ᠠᠯᠳᠠᠭ᠎ᠠ ᠭᠠᠷᠪᠠ",
    windUnit = "m/s",
    pressureUnit = "hPa",
    kmUnit = "km",
    conditions = mapOf(
        Condition.CLEAR to "ᠴᠡᠯᠮᠡᠭ",
        Condition.PARTLY_CLOUDY to "ᠪᠠᠭ᠎ᠠ ᠡᠭᠦᠯᠡᠲᠡᠢ",
        Condition.CLOUDY to "ᠡᠭᠦᠯᠡᠷᠬᠡᠭ",
        Condition.FOG to "ᠮᠠᠨᠠᠨᠲᠠᠢ",
        Condition.HAZE to "ᠤᠲᠤᠭ᠎ᠠᠲᠠᠢ",
        Condition.WIND to "ᠰᠠᠯᠬᠢᠲᠠᠢ",
        Condition.DRIZZLE to "ᠰᠢᠪᠢᠷᠡᠭᠡ ᠪᠣᠷᠤᠭ᠎ᠠ",
        Condition.RAIN to "ᠪᠣᠷᠤᠭ᠎ᠠᠲᠠᠢ",
        Condition.HEAVY_RAIN to "ᠠᠭᠠᠳᠠᠷ ᠪᠣᠷᠤᠭ᠎ᠠ",
        Condition.SLEET to "ᠨᠣᠷᠲᠣᠨ ᠴᠠᠰᠤ",
        Condition.SNOW to "ᠴᠠᠰᠤᠲᠠᠢ",
        Condition.HEAVY_SNOW to "ᠶᠡᠬᠡ ᠴᠠᠰᠤ",
        Condition.HAIL to "ᠮᠥᠨᠳᠥᠷ",
        Condition.THUNDERSTORM to "ᠠᠶᠠᠩᠭ᠎ᠠ ᠴᠠᠬᠢᠯᠭᠠᠨ",
    ),
    weekdays = listOf("ᠳᠠᠸᠠ", "ᠮᠢᠭᠮᠠᠷ", "ᠯᠬᠠᠭᠪᠠ", "ᠫᠦᠷᠪᠦ", "ᠪᠠᠰᠠᠩ", "ᠪᠢᠮᠪᠠ", "ᠨᠢᠮ᠎ᠠ"),
    uvLevels = listOf(
        "ᠪᠠᠭ᠎ᠠ", "ᠳᠤᠮᠳᠠ", "ᠥᠨᠳᠦᠷ", "ᠮᠠᠰᠢ ᠥᠨᠳᠦᠷ", "ᠬᠡᠲᠦ ᠥᠨᠳᠦᠷ",
    ),
    aqiLevels = listOf(
        "ᠰᠠᠢᠨ", "ᠳᠤᠮᠳᠠ", "ᠡᠮᠵᠡᠭ ᠪᠦᠯᠦᠭ ᠲᠦ ᠬᠣᠣᠷᠲᠠᠢ", "ᠬᠣᠣᠷᠲᠠᠢ", "ᠮᠠᠰᠢ ᠬᠣᠣᠷᠲᠠᠢ", "ᠠᠶᠤᠯᠲᠠᠢ",
    ),
    compass = listOf(
        "ᠬᠣᠢᠢᠲᠤ", "ᠵᠡᠭᠦᠨ ᠬᠣᠢᠢᠲᠤ", "ᠵᠡᠭᠦᠨ", "ᠵᠡᠭᠦᠨ ᠡᠮᠦᠨ᠎ᠡ",
        "ᠡᠮᠦᠨ᠎ᠡ", "ᠪᠠᠷᠠᠭᠤᠨ ᠡᠮᠦᠨ᠎ᠡ", "ᠪᠠᠷᠠᠭᠤᠨ", "ᠪᠠᠷᠠᠭᠤᠨ ᠬᠣᠢᠢᠲᠤ",
    ),
)

val English = Strings(
    vertical = false,
    appName = "Weather",
    settings = "Settings",
    back = "Back",
    refresh = "Refresh",
    search = "Search for a city",
    mongoliaCities = "Cities in Mongolia",
    noResults = "No results",
    now = "Now",
    today = "Today",
    hourly = "Hourly",
    daily = "Daily",
    feelsLike = "Feels like",
    high = "High",
    low = "Low",
    humidity = "Humidity",
    wind = "Wind",
    pressure = "Pressure",
    uv = "UV index",
    airQuality = "Air quality",
    sunrise = "Sunrise",
    sunset = "Sunset",
    visibility = "Visibility",
    updated = "Updated",
    language = "Language",
    theme = "Theme",
    themeOled = "OLED black",
    themeDark = "Dark",
    themeLight = "Light",
    source = "Weather source",
    sourceOpenMeteo = "Open-Meteo (no key needed)",
    sourceAccu = "AccuWeather (your own key)",
    accuKey = "AccuWeather API key",
    accuKeyHint = "Your key is only stored on this device.",
    about = "About",
    credits = CREDITS,
    chooseLanguage = "Choose your language",
    start = "Start",
    loading = "Loading…",
    retry = "Try again",
    errNetwork = "Couldn't connect to the internet.",
    errNoKey = "Add your AccuWeather API key in Settings.",
    errBadKey = "AccuWeather rejected this API key.",
    errQuota = "Today's request limit is used up. Try again later.",
    errServer = "Couldn't get the weather.",
    windUnit = "m/s",
    pressureUnit = "hPa",
    kmUnit = "km",
    conditions = mapOf(
        Condition.CLEAR to "Clear",
        Condition.PARTLY_CLOUDY to "Partly cloudy",
        Condition.CLOUDY to "Cloudy",
        Condition.FOG to "Fog",
        Condition.HAZE to "Haze",
        Condition.WIND to "Windy",
        Condition.DRIZZLE to "Drizzle",
        Condition.RAIN to "Rain",
        Condition.HEAVY_RAIN to "Heavy rain",
        Condition.SLEET to "Sleet",
        Condition.SNOW to "Snow",
        Condition.HEAVY_SNOW to "Heavy snow",
        Condition.HAIL to "Hail",
        Condition.THUNDERSTORM to "Thunderstorm",
    ),
    weekdays = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"),
    uvLevels = listOf("Low", "Moderate", "High", "Very high", "Extreme"),
    aqiLevels = listOf(
        "Good", "Moderate", "Unhealthy for sensitive groups", "Unhealthy", "Very unhealthy", "Hazardous",
    ),
    compass = listOf("North", "Northeast", "East", "Southeast", "South", "Southwest", "West", "Northwest"),
)

fun stringsFor(lang: AppLang): Strings = when (lang) {
    AppLang.CYRILLIC -> Cyrillic
    AppLang.TRADITIONAL -> Traditional
    AppLang.ENGLISH -> English
}

val LocalStrings = staticCompositionLocalOf { Cyrillic }

/** Index into [Strings.uvLevels]. */
fun uvLevel(uv: Double): Int = when {
    uv < 3 -> 0
    uv < 6 -> 1
    uv < 8 -> 2
    uv < 11 -> 3
    else -> 4
}

/** Index into [Strings.aqiLevels], using the US AQI breakpoints. */
fun aqiLevel(aqi: Int): Int = when {
    aqi <= 50 -> 0
    aqi <= 100 -> 1
    aqi <= 150 -> 2
    aqi <= 200 -> 3
    aqi <= 300 -> 4
    else -> 5
}

/** Index into [Strings.compass]. */
fun compassIndex(degrees: Double): Int = (((degrees % 360 + 360) % 360 + 22.5) / 45).toInt() % 8
