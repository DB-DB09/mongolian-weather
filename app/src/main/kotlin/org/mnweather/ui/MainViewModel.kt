package org.mnweather.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mnweather.data.AppLang
import org.mnweather.data.AppSettings
import org.mnweather.data.AppTheme
import org.mnweather.data.DesignStyle
import org.mnweather.data.withDesign
import org.mnweather.data.withTheme
import org.mnweather.data.Place
import org.mnweather.data.Places
import org.mnweather.data.SettingsStore
import org.mnweather.data.SourceId
import org.mnweather.data.WeatherData
import org.mnweather.source.AccuWeatherSource
import org.mnweather.source.FetchError
import org.mnweather.source.FetchException
import org.mnweather.source.OpenMeteoSource
import org.mnweather.source.WeatherSource

data class UiState(
    val settings: AppSettings,
    val weather: WeatherData? = null,
    val loading: Boolean = false,
    val error: FetchError? = null,
    val query: String = "",
    val results: List<Place> = Places.mongolia,
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SettingsStore(app)
    private val openMeteo = OpenMeteoSource()
    private val accu = AccuWeatherSource(apiKey = { state.value.settings.accuKey }, locationKeys = store)

    private val _state = MutableStateFlow(
        store.load().let { UiState(settings = it, weather = store.loadWeather(it.place.id, it.source)) },
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var refreshJob: Job? = null
    private var searchJob: Job? = null

    init {
        if (state.value.settings.onboarded) refresh(force = false)
    }

    /** Without [force], recent data is kept, which saves AccuWeather's small daily quota. */
    fun refresh(force: Boolean = true) {
        val s = state.value
        val age = s.weather?.let { System.currentTimeMillis() - it.fetchedAtMillis }
        if (!force && age != null && age < FRESH_MILLIS) return

        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val settings = state.value.settings
                val weather = fetch(settings.place, sourceFor(settings.source))
                store.saveWeather(settings.place.id, weather)
                _state.update { it.copy(weather = weather, loading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: FetchException) {
                _state.update { it.copy(loading = false, error = e.kind) }
            }
        }
    }

    private suspend fun fetch(place: Place, source: WeatherSource): WeatherData = coroutineScope {
        val weather = async { source.fetch(place) }
        // Air quality is optional: if it fails, only its card is hidden.
        val air = async {
            try {
                openMeteo.fetchAir(place)
            } catch (_: FetchException) {
                null
            }
        }
        weather.await().copy(air = air.await())
    }

    private fun sourceFor(id: SourceId): WeatherSource = when (id) {
        SourceId.OPEN_METEO -> openMeteo
        SourceId.ACCUWEATHER -> accu
    }

    fun finishOnboarding() {
        edit { it.copy(onboarded = true) }
        refresh()
    }

    fun restartSetup() = edit { it.copy(onboarded = false) }

    fun setLang(lang: AppLang) = edit { it.copy(lang = lang) }

    fun setTheme(theme: AppTheme) = edit { it.withTheme(theme) }

    fun setDesign(design: DesignStyle) = edit { it.withDesign(design) }

    fun setAccuKey(key: String) {
        edit { it.copy(accuKey = key) }
    }

    /** A key typed in Settings is tried on leaving, not on every keystroke. */
    fun leaveSettings() {
        val s = state.value
        if (s.error != null || (s.weather == null && !s.loading)) refresh()
    }

    fun setSource(source: SourceId) {
        if (source == state.value.settings.source) return
        edit { it.copy(source = source) }
        val s = state.value.settings
        _state.update { it.copy(weather = store.loadWeather(s.place.id, s.source)) }
        // During setup, fetching waits until the user finishes.
        if (s.onboarded) refresh()
    }

    fun selectPlace(place: Place) {
        edit { it.copy(place = place) }
        val s = state.value.settings
        _state.update { it.copy(weather = store.loadWeather(s.place.id, s.source)) }
        refresh()
    }

    fun search(query: String) {
        val builtIn = Places.searchBuiltIn(query)
        _state.update { it.copy(query = query, results = builtIn) }
        searchJob?.cancel()
        if (query.trim().length < 2) return
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS)
            val remote = try {
                openMeteo.search(query.trim())
            } catch (_: FetchException) {
                // The built-in list still answers when offline.
                return@launch
            }
            val merged = builtIn + remote.filter { r -> builtIn.none { it.isNear(r) } }
            _state.update { it.copy(results = merged) }
        }
    }

    private fun Place.isNear(other: Place) =
        kotlin.math.abs(lat - other.lat) < 0.2 && kotlin.math.abs(lon - other.lon) < 0.2

    private fun edit(change: (AppSettings) -> AppSettings) {
        _state.update { it.copy(settings = change(it.settings)) }
        store.save(state.value.settings)
    }

    private companion object {
        const val FRESH_MILLIS = 30 * 60 * 1000L
        const val SEARCH_DEBOUNCE_MILLIS = 350L
    }
}
