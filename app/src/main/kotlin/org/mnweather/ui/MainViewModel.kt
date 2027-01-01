package org.mnweather.ui

import org.mnweather.data.ScriptLayout
import org.mnweather.data.Units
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
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import org.mnweather.data.AirSourceId
import org.mnweather.data.AppLang
import org.mnweather.data.NowSourceId
import org.mnweather.data.HomeCard
import org.mnweather.data.MapLayer
import org.mnweather.data.MapState
import org.mnweather.data.AppSettings
import org.mnweather.data.AppTheme
import org.mnweather.data.DesignStyle
import org.mnweather.data.withCardMoved
import org.mnweather.data.withCardShown
import org.mnweather.data.withDesign
import org.mnweather.data.withTheme
import org.mnweather.data.LocationFinder
import org.mnweather.data.Place
import org.mnweather.data.distanceKm
import org.mnweather.data.isNear
import org.mnweather.data.Places
import org.mnweather.data.SettingsStore
import org.mnweather.data.SourceId
import org.mnweather.data.WeatherData
import org.mnweather.data.WeatherRepository
import org.mnweather.data.Current
import org.mnweather.data.following
import org.mnweather.data.isCurrentFor
import org.mnweather.data.showing
import org.mnweather.data.stops
import org.mnweather.data.swipedBy
import org.mnweather.data.withPlaceMoved
import org.mnweather.data.without
import org.mnweather.data.withoutHere
import org.mnweather.source.AgaarSource
import org.mnweather.source.FetchError
import org.mnweather.source.FetchException
import org.mnweather.source.OpenMeteoSource
import org.mnweather.widget.Widgets

data class UiState(
    val settings: AppSettings,
    val weather: WeatherData? = null,
    val loading: Boolean = false,
    val error: FetchError? = null,
    val query: String = "",
    val results: List<Place> = Places.all,
    val locating: Boolean = false,
    val locationProblem: LocationProblem? = null,
    /** Saved present conditions by place id, for the city list. Only recent ones are here. */
    val cityWeather: Map<String, Current> = emptyMap(),
    val map: MapState = MapState(),
)

/** Why "Use my location" failed: no permission, location switched off on the device, or no answer. */
enum class LocationProblem { DENIED, LOCATION_OFF, UNAVAILABLE }

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SettingsStore(app)
    private val weatherSource = WeatherRepository(store, accuKey = { state.value.settings.accuKey })
    private val locator = LocationFinder(app)

    private val _state = MutableStateFlow(
        store.load().let { UiState(settings = it, weather = store.loadWeather(it.place.id, it.source)) },
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val agaar = AgaarSource()
    private val mapTemperatures = OpenMeteoSource()
    private val mapLayersShown = mutableSetOf<MapLayer>()
    private val mapJobs = mutableMapOf<MapLayer, Job>()

    private var refreshJob: Job? = null
    private var searchJob: Job? = null
    private var locateJob: Job? = null

    init {
        forgetRemovedCities()
        // Reads the city names now, so the first letters typed in a search don't wait for them.
        viewModelScope.launch(Dispatchers.Default) { Places.search("Токио") }
    }

    /**
     * Called whenever the app comes to the foreground, including at launch, so data
     * left from hours ago is updated without a pull. Data under 30 minutes old is kept.
     */
    fun onAppVisible() {
        if (state.value.settings.onboarded) refresh(force = false)
    }

    /** Without [force], recent data is kept, which saves AccuWeather's small daily quota. */
    fun refresh(force: Boolean = true) {
        if (HomeCard.MAP !in state.value.settings.hiddenCards) mapLayersShown.forEach { loadMapLayer(it, force) }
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
                load(settings.place, settings)
                val place = moved?.await() ?: return@launch
                // Moved: switch to the new place, with its saved data if any, then fetch it.
                edit { it.following(place) }
                val s = state.value.settings
                _state.update { it.copy(weather = store.loadWeather(s.place.id, s.source), loading = true) }
                load(place, s)
            } catch (e: CancellationException) {
                throw e
            } catch (e: FetchException) {
                moved?.cancel()
                _state.update { it.copy(loading = false, error = e.kind) }
            }
        }
    }

    /** Shows new weather at once, then saves it in the background and redraws the widgets from it. */
    private suspend fun show(place: Place, weather: WeatherData, updateWidgets: Boolean = true) {
        _state.update { it.copy(weather = weather, loading = false) }
        store.saveWeather(place.id, weather)
        if (updateWidgets) Widgets.update(getApplication())
    }

    /**
     * The place to switch to if the device has moved more than a couple of kilometres
     * from the followed place, or null to stay.
     */
    private suspend fun movedPlace(): Place? {
        // Permission turned off in Android settings: stop claiming to follow, keep the last place.
        if (!locator.hasPermission()) {
            edit { it.withoutHere() }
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
                val problem = when {
                    !locator.hasPermission() -> LocationProblem.DENIED
                    !locator.isLocationOn() -> LocationProblem.LOCATION_OFF
                    else -> LocationProblem.UNAVAILABLE
                }
                _state.update { it.copy(locating = false, locationProblem = problem) }
                return@launch
            }
            val place = locator.placeFor(location.latitude, location.longitude)
            _state.update { it.copy(locating = false) }
            switchCity { it.following(place) }
            onFound()
        }
    }

    fun locationDenied() = _state.update { it.copy(locationProblem = LocationProblem.DENIED) }

    fun clearLocationProblem() = _state.update { it.copy(locationProblem = null) }

    /**
     * Weather and air quality come from separate sources and are fetched side by side. The
     * weather is shown as soon as it arrives, keeping the air reading already on screen, so a
     * slow air source (NAMEM's can take 8 s to give up) never holds up the forecast.
     */
    private suspend fun load(place: Place, s: AppSettings) = coroutineScope {
        val air = async { weatherSource.fetchAir(place, s.airSource) }
        val weather = weatherSource.fetchWeather(place, s.source, s.nowSource)
        show(place, weather.copy(air = state.value.weather?.air), updateWidgets = false)
        show(place, weather.copy(air = air.await()))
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

    fun setLang(lang: AppLang) {
        edit { it.copy(lang = lang) }
        Widgets.update(getApplication())
    }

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

    /** Air quality has its own source; changing it fetches again, but not during setup. */
    fun setAirSource(airSource: AirSourceId) {
        if (airSource == state.value.settings.airSource) return
        edit { it.copy(airSource = airSource) }
        if (state.value.settings.onboarded) refresh()
    }

    /** Traditional script's page layout; only the screens change. */
    fun setScriptLayout(layout: ScriptLayout) = edit { it.copy(scriptLayout = layout) }
    fun setAirChart(style: org.mnweather.data.AirChartStyle) = edit { it.copy(airChart = style) }

    /** Display units only: nothing is fetched again. The widgets are redrawn in the new units. */
    fun setUnits(units: Units) {
        edit { it.copy(units = units) }
        Widgets.update(getApplication())
    }

    /** Where "now" comes from; changing it fetches again, but not during setup. */
    fun setNowSource(nowSource: NowSourceId) {
        if (nowSource == state.value.settings.nowSource) return
        edit { it.copy(nowSource = nowSource) }
        if (state.value.settings.onboarded) refresh()
    }

    /** Shows a city from the list or a search, saving it if it's new. */
    fun selectPlace(place: Place) {
        // A city picked while "use my location" is still searching wins over the search.
        locateJob?.cancel()
        clearSearch()
        switchCity { it.showing(place) }
    }

    /** Home was swiped: shows the next (1) or previous (-1) city. */
    fun swipeCity(offset: Int) {
        locateJob?.cancel()
        _state.update { it.copy(locating = false) }
        switchCity { it.swipedBy(offset) }
    }

    /** Removes a saved city; if it's the one shown, another takes its place. */
    fun removePlace(place: Place) = removeStop { it.without(place) }

    /** Takes the device's location out of the cities. */
    fun removeHere() {
        locateJob?.cancel()
        _state.update { it.copy(locating = false) }
        removeStop { it.withoutHere() }
    }

    fun movePlace(from: Int, to: Int) = edit { it.withPlaceMoved(from, to) }

    /** The city list opens with an empty search box and each city's saved weather. */
    fun openPlaces() {
        clearSearch()
        clearLocationProblem()
        val s = state.value.settings
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val recent = withContext(Dispatchers.IO) {
                s.stops().mapNotNull { place ->
                    store.loadWeather(place.id, s.source)
                        ?.takeIf { now - it.fetchedAtMillis < LIST_WEATHER_MILLIS }
                        ?.let { place.id to it.current }
                }.toMap()
            }
            _state.update { it.copy(cityWeather = recent) }
        }
    }

    private fun clearSearch() {
        searchJob?.cancel()
        _state.update { it.copy(locating = false, query = "", results = Places.all) }
    }

    private fun removeStop(change: (AppSettings) -> AppSettings) {
        val before = state.value.settings.place
        if (change(state.value.settings).place == before) edit(change) else switchCity(change)
        forgetRemovedCities()
    }

    private fun forgetRemovedCities() {
        val s = state.value.settings
        val ids = (s.savedPlaces + listOfNotNull(s.herePlace) + s.place).map { it.id }.toSet()
        viewModelScope.launch { store.keepWeatherOnlyFor(ids) }
    }

    /**
     * Shows another city: its saved weather at once, then new weather unless what's saved is
     * still current. The download for the city being left is stopped first, so it can't
     * land on the new city's screen.
     */
    private fun switchCity(change: (AppSettings) -> AppSettings) {
        refreshJob?.cancel()
        edit(change)
        val s = state.value.settings
        val saved = store.loadWeather(s.place.id, s.source)
        _state.update { it.copy(weather = saved, loading = false, error = null) }
        if (saved?.isCurrentFor(s, System.currentTimeMillis(), FRESH_MILLIS) == true) {
            Widgets.update(getApplication())
        } else {
            refresh()
        }
    }

    fun showMapLayer(layer: MapLayer) = edit { it.copy(mapLayer = layer) }

    fun moveCard(from: Int, to: Int) = edit { it.withCardMoved(from, to) }

    fun showCard(card: HomeCard, shown: Boolean) = edit { it.withCardShown(card, shown) }

    /** The map asks for a layer when it shows it. After that, [refresh] keeps it current. */
    fun loadMapLayer(layer: MapLayer, force: Boolean = false) {
        mapLayersShown += layer
        val age = when (layer) {
            MapLayer.AIR -> state.value.map.air?.fetchedAtMillis
            MapLayer.TEMPERATURE -> state.value.map.temperature?.fetchedAtMillis
        }?.let { System.currentTimeMillis() - it }
        if (!force && age != null && age < MAP_FRESH_MILLIS) return
        if (mapJobs[layer]?.isActive == true) return
        mapJobs[layer] = viewModelScope.launch {
            _state.update { it.copy(map = it.map.copy(errors = it.map.errors - layer)) }
            try {
                when (layer) {
                    MapLayer.AIR -> agaar.fetch().let { air -> _state.update { it.copy(map = it.map.copy(air = air)) } }
                    MapLayer.TEMPERATURE -> mapTemperatures.fetchTemperatures().let { t -> _state.update { it.copy(map = it.map.copy(temperature = t)) } }
                }
            } catch (e: FetchException) {
                _state.update { it.copy(map = it.map.copy(errors = it.map.errors + (layer to e.kind))) }
            }
        }
    }

    fun search(query: String) {
        val known = Places.search(query)
        _state.update { it.copy(query = query, results = known) }
        searchJob?.cancel()
        if (query.trim().length < 2) return
        val lang = state.value.settings.lang
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS)
            val remote = try {
                weatherSource.openMeteo.search(query.trim(), lang)
            } catch (_: FetchException) {
                // The names built into the app still answer when offline.
                return@launch
            }
            val merged = known + remote.filter { r -> known.none { it.isNear(r) } }
            _state.update { it.copy(results = merged) }
        }
    }

    private fun edit(change: (AppSettings) -> AppSettings) {
        _state.update { it.copy(settings = change(it.settings)) }
        store.save(state.value.settings)
    }

    private companion object {
        const val FRESH_MILLIS = 30 * 60 * 1000L
        const val MAP_FRESH_MILLIS = 15 * 60 * 1000L
        const val LIST_WEATHER_MILLIS = 3 * 60 * 60 * 1000L
        const val SEARCH_DEBOUNCE_MILLIS = 350L
        const val FOLLOW_MOVE_KM = 2.0
    }
}
