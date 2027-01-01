package org.mnweather.ui.home

import org.mnweather.data.FillPart
import org.mnweather.ui.text.downwardScript
import org.mnweather.ui.text.sideways
import org.mnweather.ui.distanceText
import org.mnweather.ui.label
import org.mnweather.ui.windText
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import org.mnweather.ui.LocalUnits
import androidx.compose.ui.text.style.TextAlign
import org.mnweather.data.NowSourceId
import org.mnweather.data.SourceId
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.mnweather.data.shownStop
import org.mnweather.data.stopAt
import org.mnweather.data.stops
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sign
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mnweather.data.Day
import org.mnweather.data.AirSourceId
import org.mnweather.data.HomeCard
import org.mnweather.data.Hour
import org.mnweather.data.Landmark
import org.mnweather.ui.detail.Detail
import org.mnweather.ui.detail.GuideLink
import org.mnweather.data.Landmarks
import org.mnweather.data.MapLayer
import org.mnweather.data.TempBand
import org.mnweather.data.WeatherData
import org.mnweather.data.displayName
import org.mnweather.data.isInMongolia
import org.mnweather.data.shownCards
import org.mnweather.data.trimmedTo
import org.mnweather.data.zone
import org.mnweather.data.nextHours
import org.mnweather.ui.text.SharedHeightLabel
import org.mnweather.ui.text.rememberSharedHeight
import org.mnweather.i18n.LocalStrings
import org.mnweather.i18n.Strings
import org.mnweather.i18n.compassIndex
import org.mnweather.i18n.uvLevel
import org.mnweather.source.FetchError
import org.mnweather.ui.MyLocationIcon
import org.mnweather.ui.index
import org.mnweather.ui.level
import org.mnweather.ui.scale
import org.mnweather.ui.UiState
import org.mnweather.ui.scene.ConditionIcon
import org.mnweather.ui.scene.SceneSpec
import org.mnweather.ui.scene.WeatherScene
import org.mnweather.ui.map.MapPanel
import org.mnweather.ui.map.label
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.theme.ButtonText
import org.mnweather.ui.theme.DesignButton
import org.mnweather.ui.theme.LocalDesign
import org.mnweather.ui.theme.TopBarSurface
import org.mnweather.ui.theme.designSurface
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin


/** Opens a tile's detail page; provided by [HomeScreen]. */
private val LocalOpenDetail = compositionLocalOf<(Detail) -> Unit> { {} }

/** Opens the week page at a day (its index in the daily list); provided by [HomeScreen]. */
private val LocalOpenDay = compositionLocalOf<(Int) -> Unit> { {} }

/** Opens the weather guide; provided by [HomeScreen]. */
private val LocalOpenGuide = compositionLocalOf<() -> Unit> { {} }

/** The time the home screen is drawn for. Ticks every minute; see [rememberMinuteClock]. */
private val LocalNowMillis = compositionLocalOf { System.currentTimeMillis() }

/**
 * The current time, updated on each new minute, so that while the app stays open the hours
 * shown, the "Now" label and the sun's position move on instead of freezing at first draw.
 */
@Composable
private fun rememberMinuteClock(): Long {
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(60_000 - System.currentTimeMillis() % 60_000)
            value = System.currentTimeMillis()
        }
    }
    return now
}

@Composable
fun HomeScreen(
    state: UiState,
    onRefresh: () -> Unit,
    onOpenPlaces: () -> Unit,
    onSwipeCity: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDetail: (Detail) -> Unit,
    onOpenDay: (Int) -> Unit,
    onOpenGuide: () -> Unit,
    onMapLayer: (MapLayer) -> Unit,
    onMapShown: (MapLayer) -> Unit,
) {
    val s = LocalStrings.current
    val now = rememberMinuteClock()
    val weather = state.weather?.trimmedTo(now)
    val stops = state.settings.stops()
    // While a swipe is far enough to switch, the title and dots already show where it leads.
    var ahead by remember { mutableIntStateOf(0) }
    val placeName = (state.settings.stopAt(ahead) ?: state.settings.place).displayName(state.settings.lang)
    val dots: @Composable () -> Unit = {
        if (stops.size > 1) CityDots(stops.size, (state.settings.shownStop() + ahead).mod(stops.size))
    }
    // Ulaanbaatar's picture changes with the day, so the date is part of the key.
    val today = java.time.LocalDate.now()
    val landmark = remember(state.settings.place, today) { Landmarks.forPlace(state.settings.place, today) }

    // The map is of Mongolia, so it's only on Mongolian cities' pages.
    val inMongolia = remember(state.settings.place) { state.settings.place.isInMongolia() }
    val map: (@Composable (MapLayer?) -> Unit)? = if (!inMongolia) null else { only ->
        val layer = only ?: state.settings.mapLayer
        LaunchedEffect(layer) { onMapShown(layer) }
        MapPanel(state.map, state.settings.place, layer, onMapLayer.takeIf { only == null })
    }

    CompositionLocalProvider(
        LocalNowMillis provides now,
        LocalOpenDetail provides onOpenDetail,
        LocalOpenDay provides onOpenDay,
        LocalOpenGuide provides onOpenGuide,
    ) {
    if (sideways()) {
        Row(Modifier.fillMaxSize().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VerticalRail(placeName, state.settings.followLocation, state.loading, dots, onRefresh, onOpenPlaces, onOpenSettings)
            // These pages scroll sideways, so cities switch up and down.
            CitySwipe(stops.size > 1, Orientation.Vertical, { ahead = it }, onSwipeCity, Modifier.fillMaxHeight().weight(1f)) {
                key(state.settings.place.id) {
                    when {
                        weather != null -> VerticalContent(weather, landmark, state.settings.shownCards(), map, state.error)
                        state.error != null -> ErrorBlock(state.error, onRefresh)
                        else -> LoadingBlock()
                    }
                }
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            TopBarSurface { TopRow(placeName, state.settings.followLocation, dots, onOpenPlaces, onOpenSettings) }
            PullToRefreshBox(
                isRefreshing = state.loading,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CitySwipe(stops.size > 1, Orientation.Horizontal, { ahead = it }, onSwipeCity, Modifier.fillMaxSize()) {
                    key(state.settings.place.id) {
                        when {
                            weather != null -> HorizontalContent(weather, landmark, state.settings.shownCards(), map, state.error)
                            state.error != null -> ErrorBlock(state.error, onRefresh)
                            else -> LoadingBlock()
                        }
                    }
                }
            }
        }
    }
    }
}

// ---- Shared pieces ----

/**
 * Switches cities by swiping the page, as Breezy Weather does: the page fades and drags behind
 * the finger, past a fifth of the screen it switches on release, and short of that it springs
 * back. Rows that scroll the same way, such as the hours, keep their own swipes.
 * [onAhead] gets 1 or -1 while releasing would switch, and 0 otherwise.
 */
@Composable
private fun CitySwipe(
    enabled: Boolean,
    orientation: Orientation,
    onAhead: (Int) -> Unit,
    onSwitch: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var length by remember { mutableIntStateOf(1) }
    var dragged by remember { mutableFloatStateOf(0f) }
    var settling by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val trigger = length / 5f
    // Dragging left or up brings the next city.
    fun direction() = if (abs(dragged) < trigger) 0 else if (dragged < 0) 1 else -1
    Box(
        modifier
            .onSizeChanged { length = (if (orientation == Orientation.Horizontal) it.width else it.height).coerceAtLeast(1) }
            .draggable(
                state = rememberDraggableState {
                    dragged += it
                    onAhead(direction())
                },
                orientation = orientation,
                enabled = enabled,
                onDragStarted = { settling?.cancel() },
                onDragStopped = {
                    val to = direction()
                    onAhead(0)
                    if (to != 0) {
                        onSwitch(to)
                        // The new city comes in from the side it was waiting on.
                        dragged = to * trigger
                    }
                    settling = scope.launch {
                        animate(dragged, 0f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) { value, _ -> dragged = value }
                    }
                },
            )
            .graphicsLayer {
                val part = abs(dragged) / trigger
                // Moves less and less the further it's pulled.
                val shift = sign(dragged) * trigger * 0.4f * log10(1 + 9 * part)
                if (orientation == Orientation.Horizontal) translationX = shift else translationY = shift
                alpha = 1f - part.coerceAtMost(1f) * 0.8f
            },
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** One dot for each city, the shown one wider, along the direction they switch in. */
@Composable
private fun CityDots(count: Int, shown: Int) {
    val color = LocalContentColor.current
    val dot: @Composable (Int) -> Unit = { i ->
        val long = if (i == shown) 12.dp else 5.dp
        Box(
            Modifier
                .size(width = if (sideways()) 5.dp else long, height = if (sideways()) long else 5.dp)
                .background(color.copy(alpha = if (i == shown) 0.9f else 0.35f), CircleShape),
        )
    }
    if (sideways()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { repeat(count) { dot(it) } }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { repeat(count) { dot(it) } }
    }
}

@Composable
private fun TopRow(
    placeName: String,
    following: Boolean,
    dots: @Composable () -> Unit,
    onOpenPlaces: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val s = LocalStrings.current
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .clip(LocalDesign.current.option)
                .clickable(onClick = onOpenPlaces)
                .padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(if (following) MyLocationIcon else Icons.Filled.LocationOn, contentDescription = null, Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ScriptText(placeName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                dots()
            }
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = s.search, Modifier.size(20.dp))
        }
        Spacer(Modifier.width(8.dp))
        IconButton(onOpenSettings) { Icon(Icons.Filled.Settings, s.settings) }
    }
}

@Composable
private fun VerticalRail(
    placeName: String,
    following: Boolean,
    loading: Boolean,
    dots: @Composable () -> Unit,
    onRefresh: () -> Unit,
    onOpenPlaces: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val s = LocalStrings.current
    Column(Modifier.fillMaxHeight().width(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onOpenSettings) { Icon(Icons.Filled.Settings, s.settings) }
        if (loading) {
            CircularProgressIndicator(Modifier.padding(12.dp).size(24.dp), strokeWidth = 2.dp)
        } else {
            IconButton(onRefresh) { Icon(Icons.Filled.Refresh, s.refresh) }
        }
        Column(
            Modifier
                .weight(1f)
                .clip(LocalDesign.current.option)
                .clickable(onClick = onOpenPlaces)
                .padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(if (following) MyLocationIcon else Icons.Filled.LocationOn, contentDescription = null, Modifier.size(20.dp))
            Spacer(Modifier.height(6.dp))
            dots()
            Spacer(Modifier.height(6.dp))
            ScriptText(placeName, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun LoadingBlock() {
    val s = LocalStrings.current
    if (sideways()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator()
            ScriptText(s.loading)
        }
    } else {
        LoadingPlaceholders()
    }
}

internal fun errorText(s: Strings, error: FetchError) = when (error) {
    FetchError.NETWORK -> s.errNetwork
    FetchError.NO_KEY -> s.errNoKey
    FetchError.BAD_KEY -> s.errBadKey
    FetchError.QUOTA -> s.errQuota
    FetchError.SERVER, FetchError.BAD_DATA -> s.errServer
}

@Composable
private fun ErrorBlock(error: FetchError, onRetry: () -> Unit) {
    val s = LocalStrings.current
    val message = errorText(s, error)
    val body: @Composable () -> Unit = {
        ScriptText(message, style = MaterialTheme.typography.bodyLarge)
        DesignButton(onRetry) { ButtonText(s.retry) }
    }
    if (sideways()) {
        Row(
            Modifier.fillMaxHeight().padding(vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) { body() }
    } else {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) { body() }
    }
}

/** Shown above older data, so a failed refresh doesn't hide what's still useful. */
@Composable
private fun StaleBanner(error: FetchError, modifier: Modifier = Modifier) {
    Box(
        modifier
            .designSurface(MaterialTheme.colorScheme.errorContainer, LocalDesign.current.option, borderColor = null)
            .padding(12.dp),
    ) {
        ScriptText(
            errorText(LocalStrings.current, error),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** A temperature (stored in °C) in the chosen unit. */
@Composable
@ReadOnlyComposable
private fun temp(c: Double): String = LocalUnits.current.tempText(c)

private val onSceneShadow = Shadow(Color(0x66000000), Offset(0f, 2f), 8f)

private fun sceneFor(w: WeatherData, landmark: Landmark) =
    SceneSpec(w.current.condition, TempBand.of(w.current.tempC), w.current.isDay, landmark)

/** "Now" only for the hour that's under way; AccuWeather's list starts at the next hour. */
private fun Hour.label(zone: ZoneId, s: Strings, nowSec: Long): String =
    if (epochSec <= nowSec) s.now else DateTimeFormatter.ofPattern("HH:mm").format(Instant.ofEpochSecond(epochSec).atZone(zone))

private fun Day.label(zone: ZoneId, s: Strings): String {
    val date = Instant.ofEpochSecond(epochSec).atZone(zone).toLocalDate()
    return if (date == LocalDate.now(zone)) s.today else s.weekdays[date.dayOfWeek.value - 1]
}

private fun clock(sec: Long, zone: ZoneId) =
    DateTimeFormatter.ofPattern("HH:mm").format(Instant.ofEpochSecond(sec).atZone(zone))

/** Just the time when the data is from today; with the date too when it's older. */
private fun updatedText(w: WeatherData, zone: ZoneId): String {
    val at = Instant.ofEpochMilli(w.fetchedAtMillis).atZone(zone)
    val pattern = if (at.toLocalDate() == LocalDate.now(zone)) "HH:mm" else "MM-dd HH:mm"
    return DateTimeFormatter.ofPattern(pattern).format(at)
}

// ---- Horizontal layout (Cyrillic and English) ----

@Composable
private fun HorizontalContent(
    w: WeatherData,
    landmark: Landmark,
    cards: List<HomeCard>,
    /** Null where there is no map. Given a layer, it shows only that one, without buttons. */
    map: (@Composable (MapLayer?) -> Unit)?,
    error: FetchError?,
) {
    val s = LocalStrings.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 12.dp, end = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        error?.let { StaleBanner(it, Modifier.fillMaxWidth()) }
        Hero(w, landmark)
        val tiles = metricTiles(w)
        HomeCard.blocks(cards.filter { it.hasContent(w, tiles, map != null) }).forEach { block ->
            when (block.first()) {
                HomeCard.HOURLY, HomeCard.DAILY -> block.forEach { if (it == HomeCard.HOURLY) HourlyCard(w) else DailyCard(w) }
                HomeCard.MAP -> Card {
                    ScriptText(s.map, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(12.dp))
                    map?.invoke(null)
                }
                else -> block.chunked(2).forEach { pair ->
                    // Paired tiles share a height; an unpaired last one keeps to its half.
                    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { MetricTile(tiles.getValue(it), Modifier.weight(1f).fillMaxHeight()) }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        GuideLink(LocalOpenGuide.current, Modifier.fillMaxWidth())
        if (downwardScript()) {
            // Vertical labels side by side, each line its own column, as in the sideways layout.
            Row(Modifier.align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScriptText(s.updated, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(updatedText(w, w.zone()), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ScriptText(s.dataFrom, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                dataFromLines(w, s).forEach { (part, from) ->
                    ScriptText("$part: $from", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            Text(
                "${s.updated} ${updatedText(w, w.zone())}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Text(
                s.dataFrom + "\n" + dataFromLines(w, s).joinToString("\n") { (part, from) -> "$part: $from" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun HourlyCard(w: WeatherData) = Card {
    ScriptText(LocalStrings.current.hourly, style = MaterialTheme.typography.titleSmall)
    Spacer(Modifier.height(12.dp))
    Row(Modifier.horizontalScroll(rememberScrollState())) { HourCells(w.nextHours(), w.zone()) }
}

@Composable
private fun DailyCard(w: WeatherData) = Card {
    ScriptText(LocalStrings.current.daily, style = MaterialTheme.typography.titleSmall)
    Spacer(Modifier.height(8.dp))
    val zone = w.zone()
    val lo = w.daily.minOf { it.minC }
    val hi = w.daily.maxOf { it.maxC }
    val anyRain = w.daily.any { (it.precipPct ?: 0) > 0 }
    val open = LocalOpenDay.current
    w.daily.forEachIndexed { i, day ->
        DayRow(day, zone, lo, hi, anyRain, Modifier.clickable { open(i) })
    }
}

/** Whether there's anything to put in the card: a source may not give it, and the map is only of Mongolia. */
private fun HomeCard.hasContent(w: WeatherData, tiles: Map<HomeCard, Metric>, hasMap: Boolean): Boolean = when (this) {
    HomeCard.HOURLY -> w.hourly.isNotEmpty()
    HomeCard.DAILY -> w.daily.isNotEmpty()
    HomeCard.MAP -> hasMap
    else -> this in tiles
}

/**
 * Which source gave each part of the screen, so a mix of sources, or a source standing in for
 * one that didn't answer, is never hidden. "Now" is listed only when it isn't the forecast's own.
 */
internal fun dataFromLines(w: WeatherData, s: Strings): List<Pair<String, String>> {
    fun name(id: String?) = when (id) {
        SourceId.OPEN_METEO.id -> "Open-Meteo"
        SourceId.ACCUWEATHER.id -> "AccuWeather"
        SourceId.NAMEM.id -> s.namemShort
        AirSourceId.AGAAR.id -> "agaar.mn"
        else -> id.orEmpty()
    }
    val lines = mutableListOf(s.forecastLabel to name(w.sourceId))
    when {
        w.nowSourceId == NowSourceId.NAMEM.id -> lines += s.now to s.namemStation
        w.nowStandInFor != null -> lines += s.now to s.inPlaceOf.format(name(w.sourceId), name(w.nowStandInFor))
    }
    if (w.filledParts.isNotEmpty()) {
        val parts = w.filledParts.mapNotNull { runCatching { FillPart.valueOf(it) }.getOrNull() }.map { it.label(s) }
        lines += parts.joinToString(", ") to name(w.filledFrom)
    }
    w.air?.let { a ->
        lines += s.airQuality to (a.standInFor?.let { s.inPlaceOf.format(name(a.sourceId), name(it)) } ?: name(a.sourceId))
    }
    return lines
}

/** What a filled-in kind of value is called on screen. */
private fun FillPart.label(s: Strings): String = when (this) {
    FillPart.FEELS_LIKE -> s.feelsLike
    FillPart.HUMIDITY -> s.humidity
    FillPart.PRESSURE -> s.pressure
    FillPart.WIND -> s.wind
    FillPart.UV -> s.uv
    FillPart.VISIBILITY -> s.visibility
    FillPart.PRECIPITATION -> s.precipitation
    FillPart.SUN -> s.sunrise
    FillPart.HOURS -> s.laterHours
}

@Composable
private fun Hero(w: WeatherData, landmark: Landmark) {
    val s = LocalStrings.current
    val today = w.daily.firstOrNull()
    Box(Modifier.fillMaxWidth().height(420.dp).designSurface(Color.Transparent, LocalDesign.current.hero)) {
        WeatherScene(sceneFor(w, landmark), Modifier.fillMaxSize())
        if (downwardScript()) {
            Column(Modifier.padding(24.dp)) {
                Text(
                    temp(w.current.tempC),
                    color = Color.White,
                    style = TextStyle(fontSize = 92.sp, fontWeight = FontWeight.Light, shadow = onSceneShadow),
                )
                // Vertical text can't stack under itself, so the words stand side by side.
                Row(Modifier.heightIn(max = 200.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val big = MaterialTheme.typography.titleLarge.copy(shadow = onSceneShadow)
                    val small = MaterialTheme.typography.bodyLarge.copy(shadow = onSceneShadow)
                    ScriptText(s.conditions.getValue(w.current.condition), color = Color.White, style = big)
                    w.current.feelsLikeC?.let { ScriptText("${s.feelsLike} ${temp(it)}", color = Color.White, style = small) }
                    today?.let {
                        ScriptText("${s.high} ${temp(it.maxC)}", color = Color.White, style = small)
                        ScriptText("${s.low} ${temp(it.minC)}", color = Color.White, style = small)
                    }
                }
            }
            return@Box
        }
        Column(Modifier.padding(24.dp)) {
            Text(
                temp(w.current.tempC),
                color = Color.White,
                style = TextStyle(fontSize = 92.sp, fontWeight = FontWeight.Light, shadow = onSceneShadow),
            )
            Text(
                s.conditions.getValue(w.current.condition),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge.copy(shadow = onSceneShadow),
            )
            w.current.feelsLikeC?.let {
                Text(
                    "${s.feelsLike} ${temp(it)}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge.copy(shadow = onSceneShadow),
                )
            }
            today?.let {
                Text(
                    "${s.high} ${temp(it.maxC)} · ${s.low} ${temp(it.minC)}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge.copy(shadow = onSceneShadow),
                )
            }
        }
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .designSurface()
            .padding(16.dp),
        content = content,
    )
}

/** One column per hour, joined by a temperature line drawn across the cells. Also used by the day page. */
@Composable
internal fun HourCells(hours: List<Hour>, zone: ZoneId) {
    val s = LocalStrings.current
    val lo = hours.minOfOrNull { it.tempC } ?: return
    val hi = hours.maxOf { it.tempC }
    val lineColor = MaterialTheme.colorScheme.primary
    fun norm(t: Double) = if (hi == lo) 0.5f else ((t - lo) / (hi - lo)).toFloat()

    val anyRain = hours.any { (it.precipPct ?: 0) > 0 }
    val nowSec = LocalNowMillis.current / 1000
    val labelHeight = rememberSharedHeight()
    hours.forEachIndexed { i, h ->
        Column(Modifier.width(62.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            SharedHeightLabel(labelHeight) {
                ScriptText(
                    h.label(zone, s, nowSec),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(8.dp))
            ConditionIcon(h.condition, h.isDay, Modifier.size(32.dp).semantics {
                contentDescription = s.conditions.getValue(h.condition)
            })
            Spacer(Modifier.height(8.dp))
            Text(temp(h.tempC), style = MaterialTheme.typography.titleSmall)
            Canvas(Modifier.fillMaxWidth().height(24.dp).padding(vertical = 4.dp)) {
                fun y(n: Float) = size.height * (1 - n)
                val here = norm(h.tempC)
                val mid = Offset(size.width / 2, y(here))
                hours.getOrNull(i - 1)?.let {
                    drawLine(lineColor, Offset(0f, y((here + norm(it.tempC)) / 2)), mid, 1.25.dp.toPx(), StrokeCap.Round)
                }
                hours.getOrNull(i + 1)?.let {
                    drawLine(lineColor, mid, Offset(size.width, y((here + norm(it.tempC)) / 2)), 1.25.dp.toPx(), StrokeCap.Round)
                }
                drawCircle(lineColor, 1.75.dp.toPx(), mid)
            }
            if (anyRain) {
                Text(
                    h.precipPct?.takeIf { it > 0 }?.let { "$it%" } ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF6FB3F2),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DayRow(d: Day, zone: ZoneId, lo: Double, hi: Double, rainColumn: Boolean, modifier: Modifier) {
    val s = LocalStrings.current
    // A vertical day name is taller than 44 dp, so in that case the row grows to fit it.
    val rowHeight = if (downwardScript()) Modifier.heightIn(min = 44.dp).padding(vertical = 4.dp) else Modifier.height(44.dp)
    Row(modifier.fillMaxWidth().then(rowHeight), verticalAlignment = Alignment.CenterVertically) {
        ScriptText(
            d.label(zone, s),
            Modifier.width(78.dp),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
        )
        ConditionIcon(d.condition, true, Modifier.size(28.dp).semantics {
            contentDescription = s.conditions.getValue(d.condition)
        })
        if (rainColumn) {
            Text(
                d.precipPct?.takeIf { it > 0 }?.let { "$it%" } ?: "",
                Modifier.width(42.dp).padding(start = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF6FB3F2),
                maxLines = 1,
            )
        } else {
            Spacer(Modifier.width(12.dp))
        }
        Text(
            temp(d.minC),
            Modifier.width(40.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RangeBar(d, lo, hi, Modifier.weight(1f).height(6.dp), horizontal = true)
        Text(temp(d.maxC), Modifier.width(44.dp).padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium)
    }
}

/** A day's range, positioned within the coldest and warmest of the whole forecast. */
@Composable
private fun RangeBar(d: Day, lo: Double, hi: Double, modifier: Modifier, horizontal: Boolean) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val fill = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        val span = (hi - lo).takeIf { it > 0 } ?: 1.0
        val a = ((d.minC - lo) / span).toFloat()
        val b = ((d.maxC - lo) / span).toFloat()
        if (horizontal) {
            val y = size.height / 2
            drawLine(track, Offset(0f, y), Offset(size.width, y), size.height, StrokeCap.Round)
            drawLine(fill, Offset(size.width * a, y), Offset(size.width * b, y), size.height, StrokeCap.Round)
        } else {
            val x = size.width / 2
            drawLine(track, Offset(x, 0f), Offset(x, size.height), size.width, StrokeCap.Round)
            drawLine(fill, Offset(x, size.height * (1 - a)), Offset(x, size.height * (1 - b)), size.width, StrokeCap.Round)
        }
    }
}

// ---- Metric tiles ----

private data class Metric(
    /** The page the tile opens. */
    val page: Detail,
    val title: String,
    val value: String,
    val detail: String?,
    val graphic: @Composable (Modifier) -> Unit,
)

internal val UvStops = listOf(Color(0xFF6DBE6A), Color(0xFFE6C84F), Color(0xFFEE8F3A), Color(0xFFD9453A), Color(0xFF9B4BC4))
internal val AqiStops = listOf(
    Color(0xFF6DBE6A), Color(0xFFE6C84F), Color(0xFFEE8F3A), Color(0xFFD9453A), Color(0xFF9B4BC4), Color(0xFF7A2233),
)

@Composable
private fun metricTiles(w: WeatherData): Map<HomeCard, Metric> {
    val s = LocalStrings.current
    val zone = w.zone()
    val c = w.current
    val tiles = mutableMapOf<HomeCard, Metric>()
    w.air?.let { a ->
        tiles[HomeCard.AIR] = Metric(
            Detail.AIR,
            s.airQuality,
            a.index.toString(),
            // An asterisk when the chosen source didn't answer; the air page says why.
            a.scale.names(s)[a.level] + (a.pm25?.let { " · PM2.5 ${it.roundToInt()}" } ?: "") + (if (a.standInFor != null) " *" else ""),
        ) { ScaleBar(a.scale.fraction(a.index), AqiStops, it) }
    }
    c.uvIndex?.let { uv ->
        tiles[HomeCard.UV] = Metric(Detail.UV, s.uv, uv.roundToInt().toString(), s.uvLevels[uvLevel(uv)]) {
            ScaleBar((uv / 12).toFloat(), UvStops, it)
        }
    }
    c.windMs?.let { wind ->
        val direction = c.windFromDeg
        tiles[HomeCard.WIND] = Metric(
            Detail.WIND,
            s.wind,
            LocalUnits.current.windText(wind, s),
            direction?.let { s.compass[compassIndex(it)] },
        ) { m -> direction?.let { WindCompass(it, m) } }
    }
    c.humidityPct?.let {
        tiles[HomeCard.HUMIDITY] = Metric(Detail.HUMIDITY, s.humidity, "${it.roundToInt()}%", null) { m -> ScaleBar((it / 100).toFloat(), listOf(MaterialTheme.colorScheme.primary), m) }
    }
    val today = w.daily.firstOrNull()
    val rise = today?.sunriseSec
    val set = today?.sunsetSec
    if (rise != null && set != null) {
        tiles[HomeCard.SUN] = Metric(Detail.SUN, s.sunrise, clock(rise, zone), "${s.sunset} ${clock(set, zone)}") {
            SunArc(rise, set, LocalNowMillis.current / 1000, it)
        }
    }
    val units = LocalUnits.current
    c.pressureHpa?.let { tiles[HomeCard.PRESSURE] = Metric(Detail.PRESSURE, s.pressure, units.pressureNumber(it), units.pressure.label(s)) {} }
    c.visibilityKm?.let { tiles[HomeCard.VISIBILITY] = Metric(Detail.VISIBILITY, s.visibility, units.distanceText(it, s), null) {} }
    return tiles
}

/** A tile; tapping it opens the measure's own page. */
@Composable
private fun MetricTile(m: Metric, modifier: Modifier) {
    val s = LocalStrings.current
    val open = LocalOpenDetail.current
    Box(
        modifier
            .designSurface()
            .clickable { open(m.page) }
            .padding(16.dp),
    ) {
        if (sideways()) {
            Row(Modifier.fillMaxHeight(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ScriptText(
                    m.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(Modifier.fillMaxHeight().width(104.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(m.value, style = MaterialTheme.typography.headlineSmall, maxLines = 1)
                    m.graphic(Modifier.fillMaxWidth().height(44.dp))
                    m.detail?.let { ScriptText(it, style = MaterialTheme.typography.bodySmall) }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScriptText(
                    m.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(m.value, style = MaterialTheme.typography.headlineMedium)
                m.detail?.let { ScriptText(it, style = MaterialTheme.typography.bodySmall) }
                m.graphic(Modifier.fillMaxWidth().height(32.dp))
            }
        }
    }
}

/** A colored scale with a marker. */
@Composable
private fun ScaleBar(fraction: Float, stops: List<Color>, modifier: Modifier) {
    val marker = MaterialTheme.colorScheme.onSurface
    val outline = MaterialTheme.colorScheme.surfaceContainer
    Canvas(modifier) {
        val f = fraction.coerceIn(0f, 1f)
        val thickness = 8.dp.toPx()
        val start = Offset(thickness, size.height / 2)
        val end = Offset(size.width - thickness, size.height / 2)
        val brush = if (stops.size > 1) {
            androidx.compose.ui.graphics.Brush.linearGradient(stops, start, end)
        } else {
            androidx.compose.ui.graphics.SolidColor(stops[0])
        }
        drawLine(brush, start, end, thickness, StrokeCap.Round)
        val p = Offset(start.x + (end.x - start.x) * f, start.y + (end.y - start.y) * f)
        drawCircle(outline, thickness * 0.95f, p)
        drawCircle(marker, thickness * 0.65f, p)
    }
}

/** The arrow points where the wind is blowing to, opposite to the direction it comes from. */
@Composable
internal fun WindCompass(fromDeg: Double, modifier: Modifier) {
    val ring = MaterialTheme.colorScheme.surfaceContainerHighest
    val arrow = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        val r = size.minDimension / 2 - 2.dp.toPx()
        val c = Offset(size.width / 2, size.height / 2)
        drawCircle(ring, r, c, style = Stroke(2.dp.toPx()))
        val a = Math.toRadians(fromDeg + 90).toFloat()
        val d = Offset(cos(a), sin(a))
        val tip = c + Offset(d.x * r * 0.75f, d.y * r * 0.75f)
        val tail = c - Offset(d.x * r * 0.75f, d.y * r * 0.75f)
        drawLine(arrow, tail, tip, 3.dp.toPx(), StrokeCap.Round)
        val side = Offset(-d.y, d.x)
        val head = r * 0.3f
        drawLine(arrow, tip, tip - Offset(d.x * head, d.y * head) + Offset(side.x * head * 0.7f, side.y * head * 0.7f), 3.dp.toPx(), StrokeCap.Round)
        drawLine(arrow, tip, tip - Offset(d.x * head, d.y * head) - Offset(side.x * head * 0.7f, side.y * head * 0.7f), 3.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
internal fun SunArc(rise: Long, set: Long, now: Long, modifier: Modifier) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    Canvas(modifier) {
        val inset = 8.dp.toPx()
        val w = size.width - inset * 2
        val h = size.height - inset * 2
        val f = ((now - rise).toFloat() / (set - rise).coerceAtLeast(1)).coerceIn(0f, 1f)
        val steps = 32
        var last: Offset? = null
        for (i in 0..steps) {
            val u = i / steps.toFloat()
            val p = Offset(inset + w * u, inset + h * (1 - sin(PI.toFloat() * u)))
            last?.let { drawLine(track, it, p, 3.dp.toPx(), StrokeCap.Round) }
            last = p
        }
        if (now in rise..set) {
            drawCircle(Color(0xFFFFC94D), 7.dp.toPx(), Offset(inset + w * f, inset + h * (1 - sin(PI.toFloat() * f))))
        }
    }
}

// ---- Vertical layout (traditional Mongolian): columns advance left to right ----

@Composable
private fun VerticalContent(
    w: WeatherData,
    landmark: Landmark,
    cards: List<HomeCard>,
    /** Null where there is no map. Given a layer, it shows only that one, without buttons. */
    map: (@Composable (MapLayer?) -> Unit)?,
    error: FetchError?,
) {
    val s = LocalStrings.current
    val zone = w.zone()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val heroWidth = (maxWidth * 0.86f).coerceAtMost(360.dp)
        val forecastWidth = maxWidth * 0.94f
        Row(
            Modifier.fillMaxHeight().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            error?.let { StaleBanner(it, Modifier.fillMaxHeight()) }
            VerticalHero(w, landmark, Modifier.width(heroWidth).fillMaxHeight())
            val tiles = metricTiles(w)
            HomeCard.blocks(cards.filter { it.hasContent(w, tiles, map != null) }).forEach { block ->
                when (block.first()) {
                    // Forecasts stack to fill the tall screen; each scrolls sideways on its own.
                    HomeCard.HOURLY, HomeCard.DAILY -> Column(Modifier.width(forecastWidth).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        block.forEach { card ->
                            if (card == HomeCard.HOURLY) {
                                VerticalSection(s.hourly, Modifier.fillMaxWidth()) {
                                    Row(Modifier.horizontalScroll(rememberScrollState())) { HourCells(w.nextHours(), zone) }
                                }
                            } else {
                                VerticalSection(s.daily, Modifier.fillMaxWidth().weight(1f)) {
                                    Row(Modifier.fillMaxHeight().horizontalScroll(rememberScrollState())) {
                                        val lo = w.daily.minOf { it.minC }
                                        val hi = w.daily.maxOf { it.maxC }
                                        val open = LocalOpenDay.current
                                        w.daily.forEachIndexed { i, day -> DayColumn(day, zone, lo, hi, Modifier.clickable { open(i) }) }
                                    }
                                }
                            }
                        }
                    }
                    // A tall screen has room for every layer at once, one under the other.
                    HomeCard.MAP -> Column(Modifier.width(forecastWidth).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MapLayer.entries.forEach { layer ->
                            VerticalSection(layer.label(s), Modifier.fillMaxWidth().weight(1f)) { map?.invoke(layer) }
                        }
                    }
                    else -> block.chunked(3).forEach { group ->
                        Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            group.forEach { MetricTile(tiles.getValue(it), Modifier.weight(1f).widthIn(min = 150.dp)) }
                            repeat(3 - group.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            GuideLink(LocalOpenGuide.current, Modifier.fillMaxHeight())
            Box(Modifier.fillMaxHeight().padding(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ScriptText(
                        s.updated,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        updatedText(w, zone),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    // Columns, left to right: the heading, then one per part.
                    ScriptText(s.dataFrom, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    dataFromLines(w, s).forEach { (part, from) ->
                        ScriptText("$part: $from", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalHero(w: WeatherData, landmark: Landmark, modifier: Modifier) {
    val s = LocalStrings.current
    val today = w.daily.firstOrNull()
    Box(modifier.designSurface(Color.Transparent, LocalDesign.current.hero)) {
        WeatherScene(sceneFor(w, landmark), Modifier.fillMaxSize())
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                temp(w.current.tempC),
                color = Color.White,
                style = TextStyle(fontSize = 76.sp, fontWeight = FontWeight.Light, shadow = onSceneShadow),
            )
            Row(
                Modifier.heightIn(max = 300.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ScriptText(
                    s.conditions.getValue(w.current.condition),
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge.copy(shadow = onSceneShadow),
                )
                w.current.feelsLikeC?.let {
                    HeroPair(s.feelsLike, temp(it))
                }
                today?.let {
                    HeroPair(s.high, temp(it.maxC))
                    HeroPair(s.low, temp(it.minC))
                }
            }
        }
    }
}

@Composable
private fun HeroPair(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(value, color = Color.White, style = MaterialTheme.typography.bodyMedium.copy(shadow = onSceneShadow))
        ScriptText(label, color = Color.White, style = MaterialTheme.typography.bodyLarge.copy(shadow = onSceneShadow))
    }
}

@Composable
private fun VerticalSection(title: String, modifier: Modifier, content: @Composable () -> Unit) {
    Row(
        modifier
            .designSurface()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ScriptText(title, style = MaterialTheme.typography.titleSmall)
        content()
    }
}

@Composable
private fun DayColumn(d: Day, zone: ZoneId, lo: Double, hi: Double, modifier: Modifier) {
    val s = LocalStrings.current
    Column(
        modifier.fillMaxHeight().width(58.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ConditionIcon(d.condition, true, Modifier.size(30.dp).semantics {
            contentDescription = s.conditions.getValue(d.condition)
        })
        Text(temp(d.maxC), style = MaterialTheme.typography.bodyMedium)
        RangeBar(d, lo, hi, Modifier.width(6.dp).weight(1f), horizontal = false)
        Text(
            temp(d.minC),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // A fixed height keeps every day's bar the same length, whatever the name's length.
        Box(Modifier.height(104.dp)) {
            ScriptText(d.label(zone, s), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Gently pulsing shapes where the hero, hourly, daily and tile cards will appear. */
@Composable
private fun LoadingPlaceholders() {
    val pulse by rememberInfiniteTransition(label = "loading").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "loading-alpha",
    )
    val s = LocalStrings.current
    val color = MaterialTheme.colorScheme.surfaceContainerHigh
    val design = LocalDesign.current
    Column(
        Modifier
            .fillMaxSize()
            .padding(start = 12.dp, end = 12.dp)
            .graphicsLayer { alpha = pulse }
            .semantics { contentDescription = s.loading },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(360.dp).designSurface(color, design.hero))
        Box(Modifier.fillMaxWidth().height(150.dp).designSurface(color))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f).height(120.dp).designSurface(color))
            Box(Modifier.weight(1f).height(120.dp).designSurface(color))
        }
    }
}
