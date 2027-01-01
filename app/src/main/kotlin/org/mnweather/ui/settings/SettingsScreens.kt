package org.mnweather.ui.settings

import org.mnweather.ui.text.sideways
import org.mnweather.data.ScriptLayout
import org.mnweather.data.PrecipUnit
import org.mnweather.data.DistanceUnit
import org.mnweather.data.PressureUnit
import org.mnweather.ui.label
import org.mnweather.data.WindUnit
import org.mnweather.data.TempUnit
import org.mnweather.data.Units
import org.mnweather.ui.LocalUnits
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.FilledIconButton
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import org.mnweather.data.AirSourceId
import org.mnweather.data.Condition
import org.mnweather.data.NowSourceId
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import org.mnweather.ui.LocationProblem
import org.mnweather.ui.DragHandleIcon
import org.mnweather.ui.MyLocationIcon
import org.mnweather.data.DesignStyle
import org.mnweather.ui.theme.ButtonText
import org.mnweather.ui.theme.DesignButton
import org.mnweather.ui.theme.DesignOutlinedButton
import org.mnweather.ui.theme.DesignTextButton
import org.mnweather.ui.theme.LocalDesign
import org.mnweather.ui.theme.TopBarSurface
import org.mnweather.ui.theme.designSurface
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import org.mnweather.data.TempBand
import org.mnweather.ui.scene.ConditionIcon
import org.mnweather.ui.scene.SceneSpec
import org.mnweather.ui.scene.WeatherScene
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.animation.core.animate
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.zIndex
import kotlin.math.abs
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import org.mnweather.data.AppLang
import org.mnweather.data.AppSettings
import org.mnweather.data.AppTheme
import org.mnweather.data.Place
import org.mnweather.data.Places
import org.mnweather.data.SourceId
import org.mnweather.data.caption
import org.mnweather.data.displayName
import org.mnweather.data.Current
import org.mnweather.data.isSameCity
import org.mnweather.data.stops
import org.mnweather.data.searchName
import org.mnweather.i18n.LocalStrings
import org.mnweather.i18n.Strings
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.text.VerticalText


/** Each language names itself; traditional Mongolian is always shown vertically. */
private val LANGUAGES = listOf(
    AppLang.CYRILLIC to "Монгол (кирилл)",
    AppLang.TRADITIONAL to "ᠮᠣᠩᠭᠣᠯ ᠪᠢᠴᠢᠭ",
    AppLang.ENGLISH to "English",
)

@Composable
private fun LanguageLabel(lang: AppLang, label: String) {
    if (lang == AppLang.TRADITIONAL && !LocalStrings.current.vertical) {
        // The script's Cyrillic name beside it, so the tall vertical label is clear to everyone.
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            VerticalText(label, style = MaterialTheme.typography.titleMedium)
            Text(
                "Монгол бичиг (босоо)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else if (lang == AppLang.TRADITIONAL) {
        VerticalText(label, style = MaterialTheme.typography.titleMedium)
    } else {
        ScriptText(label, style = MaterialTheme.typography.titleMedium)
    }
}

/** A tappable choice that highlights when selected. */
@Composable
internal fun Option(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showIndicator: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val design = LocalDesign.current
    if (LocalGrouped.current) {
        // Inside a group: a plain row, divided from its neighbours by the group, with a radio button.
        Row(
            modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.45f)
                .background(if (selected) colors.primaryContainer.copy(alpha = 0.45f) else colors.surfaceContainer)
                .clickable(enabled = enabled, onClick = onClick)
                .semantics { choiceSemantics(showIndicator, selected) }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.weight(1f)) { content() }
            if (showIndicator) RadioButton(selected = selected, onClick = null, enabled = enabled)
        }
        return
    }
    val base = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .designSurface(
                color = if (selected) colors.primaryContainer else colors.surfaceContainer,
                shape = design.option,
                borderColor = if (selected) colors.primary else design.border ?: colors.surfaceContainerHighest,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { choiceSemantics(showIndicator, selected) }
            .padding(16.dp)
    val check: @Composable () -> Unit = {
        if (showIndicator && selected) Icon(Icons.Filled.Check, contentDescription = null, tint = colors.primary)
    }
    if (sideways()) {
        Column(
            base,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content()
            check()
        }
    } else {
        Row(
            base,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.weight(1f, fill = false)) { content() }
            check()
        }
    }
}

/**
 * Choices (language, theme…) are announced as radio buttons with their state; plain
 * actions without an indicator, like a search result, as buttons.
 */
private fun androidx.compose.ui.semantics.SemanticsPropertyReceiver.choiceSemantics(isChoice: Boolean, selected: Boolean) {
    role = if (isChoice) Role.RadioButton else Role.Button
    if (isChoice) this.selected = selected
}

/** True inside [OptionGroup], where options draw as list rows rather than separate cards. */
private val LocalGrouped = staticCompositionLocalOf { false }

/**
 * One card holding several options as rows, with hairline dividers between them.
 * Vertical script keeps separate cards side by side, so there the group adds nothing.
 */
@Composable
internal fun OptionGroup(content: @Composable () -> Unit) {
    if (sideways()) {
        content()
        return
    }
    // The 1dp gaps between rows show this colour, which makes the dividers.
    Column(
        Modifier
            .fillMaxWidth()
            .designSurface(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        CompositionLocalProvider(LocalGrouped provides true) { content() }
    }
}

/** A column of sections normally, or a left-to-right row of columns for vertical script. */
@Composable
internal fun SectionFlow(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (sideways()) {
        Row(
            modifier.fillMaxHeight().horizontalScroll(rememberScrollState()).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) { content() }
    } else {
        Column(
            modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) { content() }
    }
}

/** A titled group of choices, laid out to follow the script. */
@Composable
internal fun Section(title: String, content: @Composable () -> Unit) {
    val titleColor = MaterialTheme.colorScheme.primary
    if (sideways()) {
        Row(Modifier.fillMaxHeight(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ScriptText(title, style = MaterialTheme.typography.titleSmall, color = titleColor)
            content()
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ScriptText(title, style = MaterialTheme.typography.titleSmall, color = titleColor)
            content()
        }
    }
}

@Composable
internal fun OptionModifier(): Modifier =
    if (sideways()) Modifier.heightIn(max = 280.dp) else Modifier.fillMaxWidth()

/** A heading with smaller text after it, following the script direction. */
@Composable
internal fun Titled(title: String, body: String?, titleStyle: TextStyle = MaterialTheme.typography.titleMedium) {
    val bodyColor = MaterialTheme.colorScheme.onSurfaceVariant
    if (LocalStrings.current.vertical) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ScriptText(title, style = titleStyle)
            body?.let { ScriptText(it, style = MaterialTheme.typography.bodySmall, color = bodyColor) }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = titleStyle)
            body?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = bodyColor) }
        }
    }
}

@Composable
private fun LanguageChoices(lang: AppLang, onLang: (AppLang) -> Unit) = OptionGroup {
    LANGUAGES.forEach { (value, label) ->
        Option(lang == value, { onLang(value) }, OptionModifier()) { LanguageLabel(value, label) }
    }
}

@Composable
private fun ThemeChoices(theme: AppTheme, onTheme: (AppTheme) -> Unit) = OptionGroup {
    val s = LocalStrings.current
    listOf(
        AppTheme.OLED to s.themeOledDesc,
        AppTheme.DARK to s.themeDarkDesc,
        AppTheme.LIGHT to s.themeLightDesc,
    ).forEach { (value, description) ->
        Option(theme == value, { onTheme(value) }, OptionModifier()) { Titled(value.label(s), description) }
    }
}

/**
 * A small sample of the app. Theme and design apply as soon as they're tapped,
 * so this shows the real result: colors, corners, borders, shadows, fonts and buttons.
 */
@Composable
private fun ThemePreview(modifier: Modifier) {
    val s = LocalStrings.current
    val design = LocalDesign.current
    val sample = listOf(
        Condition.CLEAR to -12, Condition.PARTLY_CLOUDY to -9, Condition.SNOW to -14, Condition.CLOUDY to -11,
    )
    Column(
        modifier
            .designSurface(MaterialTheme.colorScheme.background, design.hero, design.border ?: MaterialTheme.colorScheme.surfaceContainerHighest)
            // Only a picture of the home screen: its buttons show the design's style but must not
            // look like they work. Touches are taken before the buttons see them, so they neither
            // press nor ripple, and screen readers skip the fake controls.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                }
            }
            .clearAndSetSemantics { contentDescription = s.preview }
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TopBarSurface(Modifier.fillMaxWidth().clip(design.badge)) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                ScriptText(s.appName, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, maxLines = 1)
                ScriptText(
                    s.preview,
                    Modifier.clip(design.badge).background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 6.dp, vertical = 2.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
        Box(Modifier.fillMaxWidth().weight(1f).designSurface(Color.Transparent, design.hero)) {
            WeatherScene(SceneSpec(Condition.CLEAR, TempBand.FREEZING, isDay = true), Modifier.fillMaxSize())
            Text(
                LocalUnits.current.tempText(-12.0),
                Modifier.padding(14.dp),
                color = Color.White,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Light),
            )
        }
        Row(
            Modifier.fillMaxWidth().designSurface().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            sample.forEach { (condition, temp) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ConditionIcon(condition, isDay = true, Modifier.size(24.dp))
                    Text(LocalUnits.current.tempText(temp.toDouble()), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DesignButton({}) { ButtonText(s.refresh) }
            DesignOutlinedButton({}) { ButtonText(s.settings) }
        }
    }
}

@Composable
private fun DesignChoices(settings: AppSettings, onDesign: (DesignStyle) -> Unit) = OptionGroup {
    val s = LocalStrings.current
    listOf(
        DesignStyle.MATERIAL3 to s.designMaterial3Desc,
        DesignStyle.LINEAR to s.designLinearDesc,
        DesignStyle.CARDBOARD to s.designCardboardDesc,
        DesignStyle.RETRO to s.designRetroDesc,
    ).forEach { (value, description) ->
        val available = value.availableWith(settings.theme)
        val need = when (value) {
            DesignStyle.LINEAR -> s.onlyOled
            DesignStyle.CARDBOARD -> s.onlyLight
            else -> null
        }
        Option(settings.design == value, { onDesign(value) }, OptionModifier(), enabled = available) {
            Titled(value.label(s), listOfNotNull(description, need).joinToString(if (s.vertical) " · " else "\n"))
        }
    }
}

@Composable
private fun Fact(label: String, value: String) {
    if (LocalStrings.current.vertical) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            ScriptText(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            ScriptText(value, style = MaterialTheme.typography.bodySmall)
        }
    } else {
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Badge(text: String) {
    Box(
        Modifier
            .clip(LocalDesign.current.badge)
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        ScriptText(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }
}

/** One weather source, with how stable and accurate it is and how far ahead it forecasts. */
@Composable
private fun SourceCard(
    selected: Boolean,
    onClick: () -> Unit,
    name: String,
    recommended: Boolean,
    stability: String,
    accuracy: String,
    range: String,
) {
    val s = LocalStrings.current
    val title: @Composable () -> Unit = {
        // Product names stay horizontal, like other embedded Latin text.
        Text(name, style = MaterialTheme.typography.titleMedium)
        if (recommended) Badge(s.recommended)
    }
    Option(selected, onClick, if (sideways()) Modifier.width(IntrinsicSize.Max) else Modifier.fillMaxWidth()) {
        if (sideways()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { title() }
                Row(Modifier.heightIn(max = 420.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Fact(s.stability, stability)
                    Fact(s.accuracy, accuracy)
                    Fact(s.forecastLength, range)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { title() }
                Fact(s.stability, stability)
                Fact(s.accuracy, accuracy)
                Fact(s.forecastLength, range)
            }
        }
    }
}

@Composable
private fun AccuKeyField(key: String, onKey: (String) -> Unit) {
    val s = LocalStrings.current
    Column(
        if (sideways()) Modifier.width(280.dp) else Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        OutlinedTextField(
            value = key,
            onValueChange = onKey,
            label = { Text(s.accuKey) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = LocalDesign.current.field,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        ScriptText(
            s.accuKeyHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The source cards, the honest verdict, and the key field when AccuWeather is chosen. */
@Composable
private fun SourceChoices(settings: AppSettings, onSource: (SourceId) -> Unit, onAccuKey: (String) -> Unit) {
    val s = LocalStrings.current
    OptionGroup {
    SourceCard(
        selected = settings.source == SourceId.OPEN_METEO,
        onClick = { onSource(SourceId.OPEN_METEO) },
        name = "Open-Meteo",
        recommended = true,
        stability = s.openMeteoStability,
        accuracy = s.openMeteoAccuracy,
        range = s.openMeteoRange,
    )
    SourceCard(
        selected = settings.source == SourceId.ACCUWEATHER,
        onClick = { onSource(SourceId.ACCUWEATHER) },
        name = "AccuWeather",
        recommended = false,
        stability = s.accuStability,
        accuracy = s.accuAccuracy,
        range = s.accuRange,
    )
    SourceCard(
        selected = settings.source == SourceId.NAMEM,
        onClick = { onSource(SourceId.NAMEM) },
        name = s.namemName,
        recommended = false,
        stability = s.namemStability,
        accuracy = s.namemAccuracy,
        range = s.namemRange,
    )
    }
    ScriptText(s.sourceVerdict, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (settings.source == SourceId.ACCUWEATHER) AccuKeyField(settings.accuKey, onAccuKey)
}


/** Where the present conditions come from, apart from the forecast. */
@Composable
private fun NowSourceChoices(nowSource: NowSourceId, onNowSource: (NowSourceId) -> Unit) = OptionGroup {
    val s = LocalStrings.current
    listOf(
        Triple(NowSourceId.FORECAST, s.source, s.nowForecastDesc),
        Triple(NowSourceId.NAMEM, s.namemName, s.nowNamemDesc),
    ).forEach { (value, name, description) ->
        Option(nowSource == value, { onNowSource(value) }, OptionModifier()) { Titled(name, description) }
    }
}

/** Air quality's own source, apart from the weather's. */
@Composable
private fun AirSourceChoices(airSource: AirSourceId, onAirSource: (AirSourceId) -> Unit) = OptionGroup {
    val s = LocalStrings.current
    listOf(
        Triple(AirSourceId.OPEN_METEO, "Open-Meteo", s.airOpenMeteoDesc),
        Triple(AirSourceId.NAMEM, s.namemName, s.airNamemDesc),
    ).forEach { (value, name, description) ->
        Option(airSource == value, { onAirSource(value) }, OptionModifier()) { Titled(name, description) }
    }
}

private const val SETUP_STEPS = 4
private const val SOURCE_STEP = 2
private const val LOCATION_STEP = 3

@Composable
private fun StepDots(step: Int, vertical: Boolean) {
    val colors = MaterialTheme.colorScheme
    val dots: @Composable () -> Unit = {
        repeat(SETUP_STEPS) { i ->
            Box(
                Modifier
                    .size(if (i == step) 10.dp else 8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (i == step) colors.primary else colors.surfaceContainerHighest),
            )
        }
    }
    if (vertical) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) { dots() }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { dots() }
    }
}

/**
 * First-launch setup: language, then theme, then weather source, then location.
 * Each choice is saved and applied immediately, so step two already uses the chosen
 * language and script, and the theme preview shows the real theme. Choosing a
 * location finishes setup, so the last step has no Start button.
 */
@Composable
fun OnboardingScreen(
    settings: AppSettings,
    onLang: (AppLang) -> Unit,
    onTheme: (AppTheme) -> Unit,
    onDesign: (DesignStyle) -> Unit,
    onSource: (SourceId) -> Unit,
    onAccuKey: (String) -> Unit,
    query: String,
    results: List<Place>,
    locating: Boolean,
    locationProblem: LocationProblem?,
    onUseLocation: () -> Unit,
    onLocationDenied: () -> Unit,
    onQuery: (String) -> Unit,
    onSelectPlace: (Place) -> Unit,
) {
    val s = LocalStrings.current
    var step by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(step > 0) { step-- }
    val last = step == LOCATION_STEP
    val canContinue = step != SOURCE_STEP || settings.source != SourceId.ACCUWEATHER || settings.accuKey.isNotBlank()
    val advance: () -> Unit = { if (!last) step++ }
    val title = when (step) {
        0 -> s.chooseLanguage
        1 -> s.chooseTheme
        SOURCE_STEP -> s.chooseSource
        else -> s.chooseLocation
    }
    val body: @Composable () -> Unit = {
        when (step) {
            0 -> LanguageChoices(settings.lang, onLang)
            1 -> {
                ThemeChoices(settings.theme, onTheme)
                Titled(s.design, null, MaterialTheme.typography.titleSmall)
                DesignChoices(settings, onDesign)
            }
            LOCATION_STEP -> LocationStep(
                settings.lang, query, results, locating, locationProblem,
                onUseLocation, onLocationDenied, onQuery, onSelectPlace,
            )
            else -> {
                SourceChoices(settings, onSource, onAccuKey)
                if (!canContinue) {
                    ScriptText(s.needKey, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
                ScriptText(s.changeLater, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (sideways()) {
        // Columns read left to right, so the controls sit at the right, where reading ends.
        Row(Modifier.fillMaxSize()) {
            // The title and theme preview stay put while the choices scroll, so every tap shows its effect.
            ScriptText(title, Modifier.padding(16.dp), style = MaterialTheme.typography.headlineSmall)
            if (step == 1) ThemePreview(Modifier.padding(vertical = 16.dp).width(150.dp).fillMaxHeight())
            Row(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .horizontalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                body()
            }
            Column(
                Modifier.fillMaxHeight().padding(8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (step > 0) {
                    IconButton({ step-- }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, s.back) }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
                StepDots(step, vertical = true)
                if (last) {
                    Spacer(Modifier.size(56.dp))
                } else {
                    FilledIconButton(
                        onClick = advance,
                        enabled = canContinue,
                        modifier = Modifier.size(56.dp),
                        shape = LocalDesign.current.button,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = s.next)
                    }
                }
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            // The title and theme preview stay put while the choices scroll, so every tap shows its effect.
            ScriptText(
                title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
            )
            if (step == 1) ThemePreview(Modifier.padding(horizontal = 24.dp).fillMaxWidth().height(290.dp))
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                body()
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    if (step > 0) DesignTextButton({ step-- }) { ButtonText(s.back) }
                }
                StepDots(step, vertical = false)
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    if (!last) DesignButton(onClick = advance, enabled = canContinue) { ButtonText(s.next) }
                }
            }
        }
    }
}

@Composable
private fun BackHeader(title: String, onBack: () -> Unit) {
    val s = LocalStrings.current
    Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, s.back) }
        ScriptText(title, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
internal fun ScreenFrame(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    val s = LocalStrings.current
    if (sideways()) {
        Row(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxHeight().padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, s.back) }
                ScriptText(title, style = MaterialTheme.typography.titleLarge)
            }
            Box(Modifier.weight(1f).fillMaxHeight()) { content() }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            TopBarSurface { BackHeader(title, onBack) }
            content()
        }
    }
}

/**
 * Settings: a list of pages in three groups (the weather, how the app looks, and about it), each
 * row saying what's chosen now, so most questions are answered without opening anything.
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onOpenTheme: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenUnits: () -> Unit,
    onOpenPlaces: () -> Unit,
    onOpenSources: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    ScreenFrame(s.settings, onBack) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SettingsGroup {
                SettingsRow(s.chooseLocation, settings.place.displayName(settings.lang), onOpenPlaces)
                SettingsRow(s.source, settings.sourcesSummary(s), onOpenSources)
            }
            SettingsGroup {
                SettingsRow(s.theme, "${settings.theme.label(s)} · ${settings.design.label(s)}", onOpenTheme)
                SettingsRow(s.language, settings.lang.label(), onOpenLanguage)
                SettingsRow(s.units, settings.units.summary(s), onOpenUnits)
            }
            SettingsGroup { SettingsRow(s.about, appVersion(), onOpenAbout) }
        }
    }
}

private fun AppTheme.label(s: Strings): String = when (this) {
    AppTheme.OLED -> s.themeOled
    AppTheme.DARK -> s.themeDark
    AppTheme.LIGHT -> s.themeLight
}

private fun DesignStyle.label(s: Strings): String = when (this) {
    DesignStyle.MATERIAL3 -> "Material 3"
    DesignStyle.LINEAR -> "Linear"
    DesignStyle.CARDBOARD -> s.designCardboard
    DesignStyle.RETRO -> s.designRetro
}

private fun AppLang.label(): String = LANGUAGES.first { it.first == this }.second

/** The sources in use, each named once, such as "AccuWeather · Open-Meteo". */
internal fun AppSettings.sourcesSummary(s: Strings): String {
    val weather = when (source) {
        SourceId.OPEN_METEO -> "Open-Meteo"
        SourceId.ACCUWEATHER -> "AccuWeather"
        SourceId.NAMEM -> s.namemShort
    }
    val now = s.namemShort.takeIf { nowSource == NowSourceId.NAMEM }
    val air = when (airSource) {
        AirSourceId.OPEN_METEO -> "Open-Meteo"
        AirSourceId.NAMEM -> s.namemShort
    }
    return listOfNotNull(weather, now, air).distinct().joinToString(" · ")
}

@Composable
private fun appVersion(): String? {
    val context = LocalContext.current
    return remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() }
}

/** Rows that belong together, in one card with hairlines between them. */
@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    // The 1dp gaps between rows show this color, which makes the dividers.
    Column(
        Modifier.fillMaxWidth().designSurface(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) { content() }
}

/** One settings page: its name, what's set there, and the arrow to it. */
@Composable
private fun SettingsRow(title: String, summary: String?, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.weight(1f)) { Titled(title, summary, MaterialTheme.typography.titleMedium) }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.onSurfaceVariant)
    }
}

/** Theme, design and chart style: how the app looks. */
@Composable
fun ThemeScreen(
    settings: AppSettings,
    onTheme: (AppTheme) -> Unit,
    onDesign: (DesignStyle) -> Unit,
    onAirChart: (org.mnweather.data.AirChartStyle) -> Unit,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    ScreenFrame(s.theme, onBack) {
        SectionFlow {
            Section(s.theme) { ThemeChoices(settings.theme, onTheme) }
            Section(s.design) { DesignChoices(settings, onDesign) }
            Section(s.charts) {
                OptionGroup {
                    listOf(
                        Triple(org.mnweather.data.AirChartStyle.LINE, s.airChartLine, s.airChartLineDesc),
                        Triple(org.mnweather.data.AirChartStyle.BARS, s.airChartBars, s.airChartBarsDesc),
                    ).forEach { (value, name, desc) ->
                        Option(settings.airChart == value, { onAirChart(value) }, OptionModifier()) { Titled(name, desc) }
                    }
                }
            }
        }
    }
}

/** Language and, for traditional script, how its columns run. */
@Composable
fun LanguageScreen(
    settings: AppSettings,
    onLang: (AppLang) -> Unit,
    onScriptLayout: (ScriptLayout) -> Unit,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    ScreenFrame(s.language, onBack) {
        SectionFlow {
            Section(s.language) { LanguageChoices(settings.lang, onLang) }
            if (settings.lang == AppLang.TRADITIONAL) {
                Section(s.scrollTitle) {
                    OptionGroup {
                        listOf(
                            Triple(ScriptLayout.SIDEWAYS, s.scrollSideways, s.scrollSidewaysDesc),
                            Triple(ScriptLayout.DOWN, s.scrollDown, s.scrollDownDesc),
                        ).forEach { (value, name, desc) ->
                            Option(settings.scriptLayout == value, { onScriptLayout(value) }, OptionModifier()) { Titled(name, desc) }
                        }
                    }
                }
            }
        }
    }
}

/** Where the forecast, the current conditions and the air quality come from. */
@Composable
fun SourcesScreen(
    settings: AppSettings,
    onSource: (SourceId) -> Unit,
    onNowSource: (NowSourceId) -> Unit,
    onAirSource: (AirSourceId) -> Unit,
    onAccuKey: (String) -> Unit,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    ScreenFrame(s.source, onBack) {
        SectionFlow {
            Section(s.source) { SourceChoices(settings, onSource, onAccuKey) }
            Section(s.nowSource) { NowSourceChoices(settings.nowSource, onNowSource) }
            Section(s.airSource) { AirSourceChoices(settings.airSource, onAirSource) }
        }
    }
}

/** Credits and the way back through the setup. */
@Composable
fun AboutScreen(onRestartSetup: () -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    ScreenFrame(s.about, onBack) {
        SectionFlow {
            Section(s.about) {
                // Legal attributions stay horizontal so they remain readable as written.
                Text(
                    s.credits,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = if (sideways()) Modifier.width(240.dp) else Modifier,
                )
                DesignOutlinedButton(onRestartSetup) { ButtonText(s.runSetupAgain) }
            }
        }
    }
}

/**
 * The cities, as in Breezy Weather: tap one to switch to it, drag its handle to reorder, swipe
 * it aside or press its button to remove it. The search bar adds another from anywhere in the
 * world; below the saved cities, the built-in ones can be browsed by country.
 */
@Composable
fun PlacesScreen(
    settings: AppSettings,
    cityWeather: Map<String, Current>,
    query: String,
    results: List<Place>,
    locating: Boolean,
    locationProblem: LocationProblem?,
    onUseLocation: () -> Unit,
    onLocationDenied: () -> Unit,
    onQuery: (String) -> Unit,
    onSelect: (Place) -> Unit,
    onRemove: (Place) -> Unit,
    onRemoveHere: () -> Unit,
    onMove: (Int, Int) -> Unit,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    val saved = settings.savedPlaces
    val sections: List<Pair<String, List<Place>>> = when {
        query.isBlank() -> Places.byCountry.map { (code, places) ->
            when (code) {
                "CN" -> s.citiesInChina
                "RU" -> s.citiesInRussia
                "KZ" -> s.citiesInKazakhstan
                else -> s.mongoliaCities
            } to places.filterNot { p -> saved.any { it.isSameCity(p) } }
        }
        results.isEmpty() -> listOf(s.noResults to emptyList())
        else -> listOf(s.search to results)
    }
    // While searching, only the results show.
    val cities: @Composable () -> Unit = {
        if (query.isBlank()) {
            MyLocationChoice(
                settings.followLocation, locating, locationProblem, onUseLocation, onLocationDenied,
                place = settings.herePlace,
                weather = settings.herePlace?.let { cityWeather[it.id] },
                onRemove = onRemoveHere.takeIf { settings.herePlace != null },
            )
            saved.forEachIndexed { index, place ->
                key(place.id) {
                    SavedCity(
                        place = place,
                        weather = cityWeather[place.id],
                        index = index,
                        count = saved.size,
                        selected = !settings.followLocation && settings.place.isSameCity(place),
                        onSwitch = { onSelect(place) },
                        // The last city stays: there has to be one to show.
                        onRemove = { onRemove(place) }.takeIf { settings.stops().size > 1 || settings.herePlace != null },
                        onMove = onMove,
                    )
                }
            }
        }
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, s.back) }
            CitySearchField(query, onQuery, Modifier.weight(1f).padding(end = 12.dp))
        }
        if (sideways()) {
            Row(
                Modifier
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(CITY_GAP),
            ) {
                cities()
                sections.forEach { (heading, places) ->
                    ScriptText(heading, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    PlaceResults(places, onSelect)
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(CITY_GAP),
            ) {
                cities()
                sections.forEach { (heading, places) ->
                    ScriptText(
                        heading,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    PlaceResults(places, onSelect)
                }
                Spacer(Modifier.size(16.dp))
            }
        }
    }
}

/** The space between cities in the list, which dragging one past another has to cross. */
private val CITY_GAP = 8.dp

/**
 * One saved city: a row, or a column in the sideways layout, where the list runs left to right
 * and so does dragging. A row can also be swiped aside to remove the city.
 */
@Composable
private fun SavedCity(
    place: Place,
    weather: Current?,
    index: Int,
    count: Int,
    selected: Boolean,
    onSwitch: () -> Unit,
    onRemove: (() -> Unit)?,
    onMove: (Int, Int) -> Unit,
) {
    val s = LocalStrings.current
    val colors = MaterialTheme.colorScheme
    val design = LocalDesign.current
    val along = if (sideways()) Orientation.Horizontal else Orientation.Vertical
    val gap = with(LocalDensity.current) { CITY_GAP.toPx() }
    val scope = rememberCoroutineScope()
    val at by rememberUpdatedState(index)
    val last by rememberUpdatedState(count - 1)
    val remove by rememberUpdatedState(onRemove)
    var size by remember { mutableStateOf(IntSize(1, 1)) }
    var lifted by remember { mutableStateOf(false) }
    var moved by remember { mutableFloatStateOf(0f) }
    var aside by remember { mutableFloatStateOf(0f) }

    // The city follows the finger; past half of its neighbour the two change places.
    val handle = Modifier.draggable(
        state = rememberDraggableState { delta ->
            moved += delta
            val step = gap + if (along == Orientation.Horizontal) size.width else size.height
            if (moved > step / 2 && at < last) {
                moved -= step
                onMove(at, at + 1)
            } else if (moved < -step / 2 && at > 0) {
                moved += step
                onMove(at, at - 1)
            }
        },
        orientation = along,
        startDragImmediately = true,
        onDragStarted = { lifted = true },
        onDragStopped = {
            scope.launch {
                animate(moved, 0f) { value, _ -> moved = value }
                lifted = false
            }
        },
    )
    val card = Modifier
        .zIndex(if (lifted) 1f else 0f)
        .onSizeChanged { size = it }
        .graphicsLayer {
            if (along == Orientation.Horizontal) translationX = moved else translationY = moved
            translationX += aside
            alpha = 1f - (abs(aside) / size.width).coerceAtMost(1f) * 0.7f
        }
        .designSurface(
            color = if (selected) colors.primaryContainer else colors.surfaceContainer,
            shape = design.option,
            borderColor = if (selected) colors.primary else design.border,
        )
        .clickable(onClick = onSwitch)
        .semantics { this.selected = selected }
    val grip: @Composable () -> Unit = {
        Box(handle.size(48.dp), contentAlignment = Alignment.Center) {
            Icon(DragHandleIcon, null, tint = colors.onSurfaceVariant)
        }
    }
    val bin: @Composable () -> Unit = { onRemove?.let { RemoveButton(it) } }

    if (along == Orientation.Horizontal) {
        Column(
            card.height(320.dp).padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            grip()
            NowAt(weather)
            ScriptText(
                place.searchName(s),
                Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleMedium,
            )
            bin()
        }
        return
    }
    Row(
        card
            .draggable(
                state = rememberDraggableState { aside += it },
                orientation = Orientation.Horizontal,
                enabled = onRemove != null,
                onDragStopped = {
                    if (abs(aside) > size.width * 0.35f) {
                        remove?.invoke()
                    } else {
                        scope.launch { animate(aside, 0f) { value, _ -> aside = value } }
                    }
                },
            )
            .fillMaxWidth()
            .padding(start = 4.dp, end = if (onRemove == null) 16.dp else 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        grip()
        Column(Modifier.weight(1f).padding(horizontal = 4.dp, vertical = 6.dp)) {
            ScriptText(place.searchName(s), style = MaterialTheme.typography.titleMedium)
            place.caption(s)?.takeIf { !s.vertical }?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
        NowAt(weather)
        bin()
    }
}

/** A city's temperature and weather in the list, when there's a recent one saved. */
@Composable
private fun NowAt(weather: Current?) {
    weather ?: return
    val temp: @Composable () -> Unit = {
        Text(LocalUnits.current.tempText(weather.tempC), style = MaterialTheme.typography.titleMedium)
    }
    if (sideways()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ConditionIcon(weather.condition, weather.isDay, Modifier.size(28.dp))
            temp()
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ConditionIcon(weather.condition, weather.isDay, Modifier.size(28.dp))
            temp()
        }
    }
}

@Composable
private fun RemoveButton(onRemove: () -> Unit) {
    // Android's own word for "delete", in the phone's language, for screen readers.
    val label = remember {
        val system = android.content.res.Resources.getSystem()
        system.getIdentifier("delete", "string", "android").takeIf { it != 0 }?.let(system::getString)
    }
    IconButton(onRemove) { Icon(Icons.Filled.Delete, label, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
}

/**
 * "Use my location": asks for approximate location the first time, then finds and
 * follows the device. Problems are explained, with a way into Android's settings
 * when permission was refused.
 */
/** Returns an action that asks for approximate location if needed, then calls [onUseLocation]. */
@Composable
private fun rememberLocationRequest(onUseLocation: () -> Unit, onDenied: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onUseLocation() else onDenied()
    }
    return {
        if (context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            onUseLocation()
        } else {
            ask.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }
}

/**
 * Why the location couldn't be found, with a button into the Android setting that fixes it:
 * the app's permissions, or the device's location switch. Coming back from that setting tries
 * again by itself, so the user doesn't have to tap "Use my location" a second time.
 */
@Composable
private fun LocationProblemNote(problem: LocationProblem?, onRetry: () -> Unit) {
    val s = LocalStrings.current
    val context = LocalContext.current
    var sentToSettings by rememberSaveable { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (sentToSettings) {
            sentToSettings = false
            onRetry()
        }
    }
    problem ?: return
    ScriptText(
        when (problem) {
            LocationProblem.DENIED -> s.locationDenied
            LocationProblem.LOCATION_OFF -> s.locationOff
            LocationProblem.UNAVAILABLE -> s.locationUnavailable
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
    )
    val target = when (problem) {
        LocationProblem.DENIED ->
            Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        LocationProblem.LOCATION_OFF -> Intent(AndroidSettings.ACTION_LOCATION_SOURCE_SETTINGS)
        LocationProblem.UNAVAILABLE -> null
    } ?: return
    DesignOutlinedButton({
        // Some phone makers remove or rename settings pages; fall back to the main settings.
        val opened = runCatching { context.startActivity(target) }.isSuccess ||
            runCatching { context.startActivity(Intent(AndroidSettings.ACTION_SETTINGS)) }.isSuccess
        sentToSettings = opened
    }) { ButtonText(if (problem == LocationProblem.LOCATION_OFF) s.turnOnLocation else s.openAppSettings) }
}

/** The rounded city search bar. A text field can't run vertically, so it stays horizontal in every script. */
@Composable
private fun CitySearchField(query: String, onQuery: (String) -> Unit, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val barColor = MaterialTheme.colorScheme.surfaceContainerHigh
    TextField(
        value = query,
        onValueChange = onQuery,
        placeholder = if (s.vertical) null else ({ Text(s.search) }),
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        singleLine = true,
        shape = LocalDesign.current.button,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = barColor,
            unfocusedContainerColor = barColor,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = modifier,
    )
}

/**
 * "Use my location": asks for approximate location the first time, then finds and
 * follows the device. Problems are explained, with a way into Android's settings
 * when permission was refused.
 */
@Composable
private fun MyLocationChoice(
    following: Boolean,
    locating: Boolean,
    problem: LocationProblem?,
    onUseLocation: () -> Unit,
    onDenied: () -> Unit,
    /** Where the device was last found, its weather, and how to forget it: for the city list. */
    place: Place? = null,
    weather: Current? = null,
    onRemove: (() -> Unit)? = null,
) {
    val s = LocalStrings.current
    val start = rememberLocationRequest(onUseLocation, onDenied)
    val label = if (locating) s.locating else s.useMyLocation
    val content: @Composable () -> Unit = {
        if (locating) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
            Icon(MyLocationIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        ScriptText(label, style = MaterialTheme.typography.titleMedium)
    }
    if (sideways()) {
        Option(following, { if (!locating) start() }, Modifier.heightIn(max = 320.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content()
                NowAt(weather)
                onRemove?.let { RemoveButton(it) }
            }
        }
        LocationProblemNote(problem, start)
    } else {
        OptionGroup {
            Option(following, { if (!locating) start() }, Modifier.fillMaxWidth(), showIndicator = false) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (place == null || s.vertical) {
                        content()
                        Spacer(Modifier.weight(1f))
                    } else {
                        Row(
                            Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            content()
                        }
                        Text(
                            place.searchName(s),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    NowAt(weather)
                    onRemove?.let { RemoveButton(it) }
                }
            }
        }
        LocationProblemNote(problem, start)
    }
}

/**
 * Search results as tappable rows (or columns, for vertical script), each with its region and
 * country under the name.
 */
@Composable
private fun PlaceResults(places: List<Place>, onSelect: (Place) -> Unit) {
    val s = LocalStrings.current
    if (sideways()) {
        places.forEach { place ->
            Option(false, { onSelect(place) }, Modifier.heightIn(max = 320.dp), showIndicator = false) {
                ScriptText(place.searchName(s), style = MaterialTheme.typography.titleMedium)
            }
        }
        return
    }
    OptionGroup {
        places.forEach { place ->
            Option(false, { onSelect(place) }, Modifier.fillMaxWidth(), showIndicator = false) {
                Column {
                    ScriptText(place.searchName(s), style = MaterialTheme.typography.titleMedium)
                    place.caption(s)?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/**
 * The last setup step, as in Breezy Weather: one button finds the device's location
 * (asking for permission first), or a search bar finds a city. Either choice finishes setup.
 */
@Composable
private fun LocationStep(
    lang: AppLang,
    query: String,
    results: List<Place>,
    locating: Boolean,
    problem: LocationProblem?,
    onUseLocation: () -> Unit,
    onDenied: () -> Unit,
    onQuery: (String) -> Unit,
    onSelect: (Place) -> Unit,
) {
    val s = LocalStrings.current
    val request = rememberLocationRequest(onUseLocation, onDenied)
    val noResults: @Composable () -> Unit = {
        ScriptText(s.noResults, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (sideways()) {
        // The search bar runs across the top; below it, columns read left to right: the intro
        // and location button, then any results, so results appear in view as you type.
        Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CitySearchField(query, onQuery, Modifier.width(220.dp))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (query.isBlank()) {
                    ScriptText(s.locationIntro, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                MyLocationChoice(false, locating, problem, onUseLocation, onDenied)
                when {
                    query.isBlank() -> Unit
                    results.isEmpty() -> noResults()
                    else -> PlaceResults(results, onSelect)
                }
            }
        }
        return
    }
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (s.vertical) {
            ScriptText(s.locationIntro, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Text(
                s.locationIntro,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
        DesignButton(
            onClick = { if (!locating) request() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            if (locating) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = androidx.compose.material3.LocalContentColor.current)
            } else {
                Icon(MyLocationIcon, contentDescription = null, Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            ButtonText(if (locating) s.locating else s.useMyLocation)
        }
        LocationProblemNote(problem, request)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            androidx.compose.material3.HorizontalDivider(Modifier.weight(1f))
            ScriptText(s.or, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            androidx.compose.material3.HorizontalDivider(Modifier.weight(1f))
        }
        CitySearchField(query, onQuery, Modifier.fillMaxWidth())
        when {
            query.isBlank() -> Unit
            results.isEmpty() -> noResults()
            else -> PlaceResults(results, onSelect)
        }
    }
}
