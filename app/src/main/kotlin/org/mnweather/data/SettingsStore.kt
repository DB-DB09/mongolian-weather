package org.mnweather.data

import android.content.Context
import android.util.AtomicFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.content.edit
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.mnweather.source.LocationKeyCache
import java.io.File

class SettingsStore(context: Context) : LocationKeyCache {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    /** Written through a temporary copy, so a crash mid-write never leaves half a file. */
    private val cacheFile = AtomicFile(File(context.filesDir, "last-weather.json"))
    private val json = Json { ignoreUnknownKeys = true }

    fun load() = loadRaw().let { it.withTheme(it.theme) }

    private fun loadRaw(): AppSettings {
        val onboarded = prefs.getBoolean(KEY_ONBOARDED, false)
        val oldPlace = prefs.getString(KEY_PLACE, null)
            ?.let { runCatching { json.decodeFromString<Place>(it) }.getOrNull() }
        // Saved cities are new in 0.31: the city an earlier version had becomes the first saved one.
        val saved = prefs.getString(KEY_PLACES, null)
            ?.let { runCatching { json.decodeFromString<List<Place>>(it) }.getOrNull() }
            ?: oldPlace?.let { listOf(it) }.takeIf { onboarded }
            ?: emptyList()
        return AppSettings(
            onboarded = onboarded,
            lang = enumOr(prefs.getString(KEY_LANG, null), AppLang.CYRILLIC),
            theme = enumOr(prefs.getString(KEY_THEME, null), AppTheme.OLED),
            design = enumOr(prefs.getString(KEY_DESIGN, null), DesignStyle.MATERIAL3),
            source = enumOr(prefs.getString(KEY_SOURCE, null), SourceId.OPEN_METEO),
            airSource = enumOr(prefs.getString(KEY_AIR_SOURCE, null), AirSourceId.OPEN_METEO),
            nowSource = enumOr(prefs.getString(KEY_NOW_SOURCE, null), NowSourceId.FORECAST),
            scriptLayout = enumOr(prefs.getString(KEY_SCRIPT_LAYOUT, null), ScriptLayout.SIDEWAYS),
            airChart = enumOr(prefs.getString(KEY_AIR_CHART, null), AirChartStyle.LINE),
            units = Units(
                temp = enumOr(prefs.getString(KEY_TEMP_UNIT, null), TempUnit.CELSIUS),
                wind = enumOr(prefs.getString(KEY_WIND_UNIT, null), WindUnit.MS),
                pressure = enumOr(prefs.getString(KEY_PRESSURE_UNIT, null), PressureUnit.HPA),
                distance = enumOr(prefs.getString(KEY_DISTANCE_UNIT, null), DistanceUnit.KM),
                precip = enumOr(prefs.getString(KEY_PRECIP_UNIT, null), PrecipUnit.MM),
            ),
            accuKey = prefs.getString(KEY_ACCU, "").orEmpty(),
            followLocation = prefs.getBoolean(KEY_FOLLOW, false),
            place = oldPlace ?: Places.ULAANBAATAR,
            savedPlaces = saved,
        )
    }

    fun save(s: AppSettings) = prefs.edit {
        putBoolean(KEY_ONBOARDED, s.onboarded)
        putString(KEY_LANG, s.lang.name)
        putString(KEY_THEME, s.theme.name)
        putString(KEY_DESIGN, s.design.name)
        putString(KEY_SOURCE, s.source.name)
        putString(KEY_AIR_SOURCE, s.airSource.name)
        putString(KEY_NOW_SOURCE, s.nowSource.name)
        putString(KEY_SCRIPT_LAYOUT, s.scriptLayout.name)
        putString(KEY_AIR_CHART, s.airChart.name)
        putString(KEY_TEMP_UNIT, s.units.temp.name)
        putString(KEY_WIND_UNIT, s.units.wind.name)
        putString(KEY_PRESSURE_UNIT, s.units.pressure.name)
        putString(KEY_DISTANCE_UNIT, s.units.distance.name)
        putString(KEY_PRECIP_UNIT, s.units.precip.name)
        putString(KEY_ACCU, s.accuKey)
        putBoolean(KEY_FOLLOW, s.followLocation)
        putString(KEY_PLACE, json.encodeToString(s.place))
        putString(KEY_PLACES, json.encodeToString(s.savedPlaces))
    }

    /** Small (a few kilobytes) and read in about 2 ms, so it's read directly to show at once. */
    fun loadWeather(placeId: String, source: SourceId): WeatherData? =
        runCatching {
            val cached = json.decodeFromString<CachedWeather>(cacheFile.readFully().decodeToString())
            cached.weather.takeIf { cached.placeId == placeId && it.sourceId == source.id }
        }.getOrNull()

    /** Encodes and writes off the main thread, so saving never holds up the screen. */
    suspend fun saveWeather(placeId: String, weather: WeatherData) = withContext(Dispatchers.IO) {
        val bytes = json.encodeToString(CachedWeather(placeId, weather)).encodeToByteArray()
        val stream = runCatching { cacheFile.startWrite() }.getOrNull() ?: return@withContext
        try {
            stream.write(bytes)
            cacheFile.finishWrite(stream)
        } catch (_: java.io.IOException) {
            cacheFile.failWrite(stream)
        }
    }

    override fun get(placeId: String): String? = prefs.getString("accu_location_$placeId", null)

    override fun put(placeId: String, key: String) = prefs.edit { putString("accu_location_$placeId", key) }

    /** The NAMEM station chosen for each place, so the station list is fetched once per place. */
    val namemStations = object : LocationKeyCache {
        override fun get(placeId: String): String? = prefs.getString("namem_station_$placeId", null)

        override fun put(placeId: String, key: String) = prefs.edit { putString("namem_station_$placeId", key) }
    }

    @kotlinx.serialization.Serializable
    private data class CachedWeather(val placeId: String, val weather: WeatherData)

    private inline fun <reified T : Enum<T>> enumOr(name: String?, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: fallback

    private companion object {
        const val KEY_ONBOARDED = "onboarded"
        const val KEY_LANG = "lang"
        const val KEY_THEME = "theme"
        const val KEY_DESIGN = "design"
        const val KEY_SOURCE = "source"
        const val KEY_AIR_SOURCE = "air_source"
        const val KEY_NOW_SOURCE = "now_source"
        const val KEY_SCRIPT_LAYOUT = "script_layout"
        const val KEY_AIR_CHART = "air_chart"
        const val KEY_TEMP_UNIT = "temp_unit"
        const val KEY_WIND_UNIT = "wind_unit"
        const val KEY_PRESSURE_UNIT = "pressure_unit"
        const val KEY_DISTANCE_UNIT = "distance_unit"
        const val KEY_PRECIP_UNIT = "precip_unit"
        const val KEY_ACCU = "accu_key"
        const val KEY_FOLLOW = "follow_location"
        const val KEY_PLACE = "place"
        const val KEY_PLACES = "places"
    }
}
