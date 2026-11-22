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
import org.mnweather.data.LocationFinder
import org.mnweather.data.Place
import org.mnweather.data.distanceKm
import org.mnweather.data.Places
import org.mnweather.data.SettingsStore
import org.mnweather.data.SourceId
import org.mnweather.data.WeatherData
import org.mnweather.source.AccuWeatherSource
import org.mnweather.source.FetchError
import org.mnweather.source.FetchException
import org.mnweather.source.NamemSource
import org.mnweather.source.OpenMeteoSource
import org.mnweather.source.WeatherSource

data class UiState(
    val settings: AppSettings,
    val weather: WeatherData? = null,
    val loading: Boolean = false,
    val error: FetchError? = null,
    val query: String = "",
    val results: List<Place> = Places.all,
    val locating: Boolean = false,
    val locationProblem: LocationProblem? = null,
)

enum class LocationProblem { DENIED, UNAVAILABLE }

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SettingsStore(app)
    private val openMeteo = OpenMeteoSource()
    private val accu = AccuWeatherSource(apiKey = { state.value.settings.accuKey }, locationKeys = store)
    private val namem = NamemSource(stations = store.namemStations, fallback = openMeteo)
    private val locator = LocationFinder(app)

    private val _state = MutableStateFlow(
        store.load().let { UiState(settings = it, weather = store.loadWeather(it.place.id, it.source)) },
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var refreshJob: Job? = null
    private var searchJob: Job? = null
    private var locateJob: Job? = null

    /**
     * Called whenever the app comes to the foreground, including at launch, so data
     * left from hours ago is updated without a pull. Data under 30 minutes old is kept.
     */
    fun onAppVisible() {
        if (state.value.settings.onboarded) refresh(force = false)
    }

    /** Without [force], recent data is kept, which saves AccuWeather's small daily quota. */
    fun refresh(force: Boolean = true) {
        val s = state.value
        val age = s.weather?.let { System.currentTimeMillis() - it.fetchedAtMillis }
        if (!force && age != null && age < FRESH_MILLIS) return
        // Returning to the app shouldn't restart a refresh that's already under way.
        if (!force && refreshJob?.isActive == true) return

        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            // When following the device, finding it runs alongside the download for the place
            // already shown, so a slow location fix (up to 12 s) never holds up the weather.
            // Only if the device has moved does a second download follow.
            val moved = if (state.value.settings.followLocation) async { movedPlace() } else null
            try {
                val settings = state.value.settings
                show(settings.place, fetch(settings.place, sourceFor(settings.source)))
                val place = moved?.await() ?: return@launch
                // Moved: switch to the new place, with its saved data if any, then fetch it.
                edit { it.copy(place = place) }
                val s = state.value.settings
                _state.update { it.copy(weather = store.loadWeather(s.place.id, s.source), loading = true) }
                show(place, fetch(place, sourceFor(s.source)))
            } catch (e: CancellationException) {
                throw e
            } catch (e: FetchException) {
                moved?.cancel()
                _state.update { it.copy(loading = false, error = e.kind) }
            }
        }
    }

    /** Shows new weather at once, then saves it in the background. */
    private suspend fun show(place: Place, weather: WeatherData) {
        _state.update { it.copy(weather = weather, loading = false) }
        store.saveWeather(place.id, weather)
    }

    /**
     * The place to switch to if the device has moved more than a couple of kilometres
     * from the followed place, or null to stay.
     */
    private suspend fun movedPlace(): Place? {
        // Permission turned off in Android settings: stop claiming to follow, keep the last place.
        if (!locator.hasPermission()) {
            edit { it.copy(followLocation = false) }
            return null
        }
        val location = locator.locate() ?: return null
        val current = state.value.settings.place
        if (distanceKm(current.lat, current.lon, location.latitude, location.longitude) < FOLLOW_MOVE_KM) return null
        return locator.placeFor(location.latitude, location.longitude)
    }

    /** Finds the device, switches to following it, and calls [onFound] so the screen can close. */
    fun useMyLocation(onFound: () -> Unit) {
        locateJob?.cancel()
        locateJob = viewModelScope.launch {
            _state.update { it.copy(locating = true, locationProblem = null) }
            val location = locator.locate()
            if (location == null) {
                val problem = if (locator.hasPermission()) LocationProblem.UNAVAILABLE else LocationProblem.DENIED
                _state.update { it.copy(locating = false, locationProblem = problem) }
                return@launch
            }
            val place = locator.placeFor(location.latitude, location.longitude)
            edit { it.copy(place = place, followLocation = true) }
            val s = state.value.settings
            _state.update { it.copy(locating = false, weather = store.loadWeather(s.place.id, s.source)) }
            onFound()
            refresh()
        }
    }

    fun locationDenied() = _state.update { it.copy(locationProblem = LocationProblem.DENIED) }

    fun clearLocationProblem() = _state.update { it.copy(locationProblem = null) }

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
        SourceId.NAMEM -> namem
    }

    /** Setup ends when a location is chosen; that choice has already started the refresh. */
    fun finishOnboarding() {
        edit { it.copy(onboarded = true) }
        _state.update { it.copy(query = "", results = Places.all, locationProblem = null) }
    }

    /** Setup's location step: find the device, then finish setup. */
    fun setupWithMyLocation() = useMyLocation(onFound = ::finishOnboarding)

    /** Setup's location step: a searched city, then finish setup. */
    fun setupWithPlace(place: Place) {
        selectPlace(place)
        finishOnboarding()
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
        // A city picked while "use my location" is still searching wins over the search.
        locateJob?.cancel()
        searchJob?.cancel()
        // The search screen opens empty next time, not with the last city's name.
        _state.update { it.copy(locating = false, query = "", results = Places.all) }
        edit { it.copy(place = place, followLocation = false) }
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
        const val FOLLOW_MOVE_KM = 2.0
    }
}
