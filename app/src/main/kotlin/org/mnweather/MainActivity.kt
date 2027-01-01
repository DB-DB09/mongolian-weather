package org.mnweather

import org.mnweather.ui.settings.UnitsScreen
import org.mnweather.data.ScriptLayout
import org.mnweather.ui.text.LocalSideways
import org.mnweather.ui.LocalUnits
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.mnweather.data.AppTheme
import org.mnweather.i18n.LocalStrings
import org.mnweather.i18n.stringsFor
import org.mnweather.ui.MainViewModel
import org.mnweather.ui.detail.Detail
import org.mnweather.ui.detail.DetailScreen
import org.mnweather.ui.detail.GuideScreen
import org.mnweather.ui.detail.WeekScreen
import org.mnweather.ui.home.HomeScreen
import org.mnweather.ui.settings.AboutScreen
import org.mnweather.ui.settings.HomeCardsScreen
import org.mnweather.ui.settings.LanguageScreen
import org.mnweather.ui.settings.OnboardingScreen
import org.mnweather.ui.settings.PlacesScreen
import org.mnweather.ui.settings.SettingsScreen
import org.mnweather.ui.settings.SourcesScreen
import org.mnweather.ui.settings.ThemeScreen
import org.mnweather.ui.theme.MnWeatherTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App(viewModel) }
    }

    @Composable
    private fun App(vm: MainViewModel) {
        val state by vm.state.collectAsStateWithLifecycle()
        val theme = state.settings.theme
        LifecycleEventEffect(Lifecycle.Event.ON_START) { vm.onAppVisible() }

        LaunchedEffect(theme) {
            val transparent = Color.Transparent.toArgb()
            val bars = if (theme == AppTheme.LIGHT) {
                SystemBarStyle.light(transparent, transparent)
            } else {
                SystemBarStyle.dark(transparent)
            }
            enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        }

        MnWeatherTheme(theme, state.settings.design) {
            CompositionLocalProvider(
                LocalStrings provides stringsFor(state.settings.lang),
                LocalUnits provides state.settings.units,
                LocalSideways provides (state.settings.scriptLayout == ScriptLayout.SIDEWAYS),
                org.mnweather.ui.detail.LocalAirChart provides state.settings.airChart,
                LocalContentColor provides MaterialTheme.colorScheme.onBackground,
            ) {
                var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
                var detail by rememberSaveable { mutableStateOf(Detail.AIR) }
                var day by rememberSaveable { mutableIntStateOf(0) }
                // The city list opens from home and from Settings; back returns to whichever it was.
                var placesFrom by rememberSaveable { mutableStateOf(Screen.HOME) }
                val openPlaces = {
                    placesFrom = screen
                    vm.openPlaces()
                    screen = Screen.PLACES
                }
                val closeSettings = {
                    screen = Screen.HOME
                    vm.leaveSettings()
                }
                BackHandler(screen == Screen.PLACES) { screen = placesFrom }
                BackHandler(screen == Screen.DETAIL || screen == Screen.WEEK || screen == Screen.GUIDE) {
                    screen = Screen.HOME
                }
                BackHandler(screen == Screen.SETTINGS, closeSettings)
                BackHandler(
                    screen == Screen.UNITS || screen == Screen.THEME || screen == Screen.LANGUAGE ||
                        screen == Screen.SOURCES || screen == Screen.HOME_CARDS || screen == Screen.ABOUT,
                ) { screen = Screen.SETTINGS }

                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .safeDrawingPadding(),
                ) {
                    // Opening a screen slides in from the right; going back slides the other way.
                    val target = if (!state.settings.onboarded) Screen.SETUP else screen
                    // Keeps each screen's saved state (such as how far home is scrolled) while
                    // another screen is shown, so coming back from a detail page returns to the same spot.
                    val saved = rememberSaveableStateHolder()
                    AnimatedContent(
                        targetState = target,
                        transitionSpec = {
                            // Back to home, or from a settings page back to Settings, slides the other way.
                            val back = targetState == Screen.HOME || (targetState == Screen.SETTINGS && initialState != Screen.HOME)
                            val direction = if (back) -1 else 1
                            (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { direction * it / 8 }) togetherWith
                                (fadeOut(tween(140)) + slideOutHorizontally(tween(260)) { -direction * it / 8 })
                        },
                        label = "screens",
                    ) { shown ->
                    saved.SaveableStateProvider(shown.name) {
                    when {
                        shown == Screen.SETUP -> OnboardingScreen(
                            settings = state.settings,
                            onLang = vm::setLang,
                            onTheme = vm::setTheme,
                            onDesign = vm::setDesign,
                            onSource = vm::setSource,
                            onAccuKey = vm::setAccuKey,
                            query = state.query,
                            results = state.results,
                            locating = state.locating,
                            locationProblem = state.locationProblem,
                            onUseLocation = vm::setupWithMyLocation,
                            onLocationDenied = vm::locationDenied,
                            onQuery = vm::search,
                            onSelectPlace = vm::setupWithPlace,
                        )
                        shown == Screen.SETTINGS -> SettingsScreen(
                            settings = state.settings,
                            onOpenHomeCards = { screen = Screen.HOME_CARDS },
                            onOpenTheme = { screen = Screen.THEME },
                            onOpenLanguage = { screen = Screen.LANGUAGE },
                            onOpenUnits = { screen = Screen.UNITS },
                            onOpenPlaces = openPlaces,
                            onOpenSources = { screen = Screen.SOURCES },
                            onOpenAbout = { screen = Screen.ABOUT },
                            onBack = closeSettings,
                        )
                        shown == Screen.HOME_CARDS -> HomeCardsScreen(
                            settings = state.settings,
                            onMove = vm::moveCard,
                            onShow = vm::showCard,
                            onBack = { screen = Screen.SETTINGS },
                        )
                        shown == Screen.THEME -> ThemeScreen(
                            settings = state.settings,
                            onTheme = vm::setTheme,
                            onDesign = vm::setDesign,
                            onAirChart = vm::setAirChart,
                            onBack = { screen = Screen.SETTINGS },
                        )
                        shown == Screen.LANGUAGE -> LanguageScreen(
                            settings = state.settings,
                            onLang = vm::setLang,
                            onScriptLayout = vm::setScriptLayout,
                            onBack = { screen = Screen.SETTINGS },
                        )
                        shown == Screen.SOURCES -> SourcesScreen(
                            settings = state.settings,
                            onSource = vm::setSource,
                            onNowSource = vm::setNowSource,
                            onAirSource = vm::setAirSource,
                            onAccuKey = vm::setAccuKey,
                            onBack = { screen = Screen.SETTINGS },
                        )
                        shown == Screen.ABOUT -> AboutScreen(
                            onRestartSetup = {
                                screen = Screen.HOME
                                vm.restartSetup()
                            },
                            onBack = { screen = Screen.SETTINGS },
                        )
                        shown == Screen.DETAIL -> DetailScreen(
                            weather = state.weather,
                            detail = detail,
                            onBack = { screen = Screen.HOME },
                        )
                        shown == Screen.WEEK -> WeekScreen(
                            weather = state.weather,
                            selected = day,
                            onSelect = { day = it },
                            onBack = { screen = Screen.HOME },
                        )
                        shown == Screen.GUIDE -> GuideScreen(onBack = { screen = Screen.HOME })
                        shown == Screen.UNITS -> UnitsScreen(
                            units = state.settings.units,
                            onUnits = vm::setUnits,
                            onBack = { screen = Screen.SETTINGS },
                        )
                        shown == Screen.PLACES -> PlacesScreen(
                            settings = state.settings,
                            cityWeather = state.cityWeather,
                            query = state.query,
                            results = state.results,
                            locating = state.locating,
                            locationProblem = state.locationProblem,
                            onUseLocation = { vm.useMyLocation { screen = Screen.HOME } },
                            onLocationDenied = vm::locationDenied,
                            onQuery = vm::search,
                            onSelect = {
                                vm.selectPlace(it)
                                screen = Screen.HOME
                            },
                            onRemove = vm::removePlace,
                            onRemoveHere = vm::removeHere,
                            onMove = vm::movePlace,
                            onBack = { screen = placesFrom },
                        )
                        else -> HomeScreen(
                            state = state,
                            onRefresh = { vm.refresh() },
                            onOpenPlaces = openPlaces,
                            onSwipeCity = vm::swipeCity,
                            onOpenSettings = { screen = Screen.SETTINGS },
                            onOpenDetail = {
                                detail = it
                                screen = Screen.DETAIL
                            },
                            onOpenDay = {
                                day = it
                                screen = Screen.WEEK
                            },
                            onOpenGuide = { screen = Screen.GUIDE },
                            onMapLayer = vm::showMapLayer,
                            onMapShown = { vm.loadMapLayer(it) },
                        )
                    }
                    }
                    }
                }
            }
        }
    }

    private enum class Screen { SETUP, HOME, SETTINGS, PLACES, DETAIL, WEEK, GUIDE, UNITS, THEME, LANGUAGE, SOURCES, HOME_CARDS, ABOUT }
}
