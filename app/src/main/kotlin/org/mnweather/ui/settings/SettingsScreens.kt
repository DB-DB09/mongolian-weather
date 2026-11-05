package org.mnweather.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import org.mnweather.data.SourceId
import org.mnweather.data.displayName
import org.mnweather.i18n.LocalStrings
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.text.VerticalText

private val OptionShape = RoundedCornerShape(20.dp)

/** Each language names itself; traditional Mongolian is always shown vertically. */
private val LANGUAGES = listOf(
    AppLang.CYRILLIC to "Монгол (кирилл)",
    AppLang.TRADITIONAL to "ᠮᠣᠩᠭᠣᠯ ᠪᠢᠴᠢᠭ",
    AppLang.ENGLISH to "English",
)

@Composable
private fun LanguageLabel(lang: AppLang, label: String) {
    if (lang == AppLang.TRADITIONAL) {
        VerticalText(label, style = MaterialTheme.typography.titleMedium)
    } else {
        ScriptText(label, style = MaterialTheme.typography.titleMedium)
    }
}

/** A tappable choice that highlights when selected. */
@Composable
private fun Option(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val base = modifier
            .clip(OptionShape)
            .background(if (selected) colors.primaryContainer else colors.surfaceContainer)
            .border(
                width = 1.dp,
                color = if (selected) colors.primary else colors.surfaceContainerHighest,
                shape = OptionShape,
            )
            .clickable(onClick = onClick)
            .semantics {
                role = Role.RadioButton
                this.selected = selected
            }
            .padding(16.dp)
    val check: @Composable () -> Unit = {
        if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = colors.primary)
    }
    if (LocalStrings.current.vertical) {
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

/** A column of sections normally, or a left-to-right row of columns for vertical script. */
@Composable
private fun SectionFlow(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (LocalStrings.current.vertical) {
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
private fun Section(title: String, content: @Composable () -> Unit) {
    val titleColor = MaterialTheme.colorScheme.primary
    if (LocalStrings.current.vertical) {
        Row(Modifier.fillMaxHeight(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ScriptText(title, style = MaterialTheme.typography.titleSmall, color = titleColor)
            content()
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = titleColor)
            content()
        }
    }
}

@Composable
private fun OptionModifier(): Modifier =
    if (LocalStrings.current.vertical) Modifier.heightIn(max = 280.dp) else Modifier.fillMaxWidth()

@Composable
fun OnboardingScreen(initial: AppLang, onDone: (AppLang) -> Unit) {
    var lang by remember { mutableStateOf(initial) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text("Хэлээ сонгоно уу · Choose your language", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        LANGUAGES.forEach { (value, label) ->
            Option(selected = lang == value, onClick = { lang = value }, Modifier.fillMaxWidth()) {
                if (value == AppLang.TRADITIONAL) {
                    VerticalText(label, style = MaterialTheme.typography.titleMedium)
                } else {
                    Text(label, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Button(onClick = { onDone(lang) }, Modifier.fillMaxWidth().height(52.dp)) {
            Text("Эхлэх · Start")
        }
    }
}

@Composable
private fun BackHeader(title: String, onBack: () -> Unit) {
    val s = LocalStrings.current
    Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, s.back) }
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun ScreenFrame(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    val s = LocalStrings.current
    if (s.vertical) {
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
            BackHeader(title, onBack)
            content()
        }
    }
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onLang: (AppLang) -> Unit,
    onTheme: (AppTheme) -> Unit,
    onSource: (SourceId) -> Unit,
    onAccuKey: (String) -> Unit,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    ScreenFrame(s.settings, onBack) {
        SectionFlow {
            Section(s.language) {
                LANGUAGES.forEach { (value, label) ->
                    Option(settings.lang == value, { onLang(value) }, OptionModifier()) { LanguageLabel(value, label) }
                }
            }
            Section(s.theme) {
                listOf(
                    AppTheme.OLED to s.themeOled,
                    AppTheme.DARK to s.themeDark,
                    AppTheme.LIGHT to s.themeLight,
                ).forEach { (value, label) ->
                    Option(settings.theme == value, { onTheme(value) }, OptionModifier()) {
                        ScriptText(label, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            Section(s.source) {
                listOf(
                    SourceId.OPEN_METEO to s.sourceOpenMeteo,
                    SourceId.ACCUWEATHER to s.sourceAccu,
                ).forEach { (value, label) ->
                    Option(settings.source == value, { onSource(value) }, OptionModifier()) {
                        ScriptText(label, style = MaterialTheme.typography.titleMedium)
                    }
                }
                if (settings.source == SourceId.ACCUWEATHER) {
                    Column(
                        if (s.vertical) Modifier.width(280.dp) else Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedTextField(
                            value = settings.accuKey,
                            onValueChange = onAccuKey,
                            label = { Text(s.accuKey) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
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
            }
            Section(s.about) {
                // Legal attributions stay horizontal so they remain readable as written.
                Text(
                    s.credits,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = if (s.vertical) Modifier.width(240.dp) else Modifier,
                )
            }
        }
    }
}

@Composable
fun SearchScreen(
    lang: AppLang,
    query: String,
    results: List<Place>,
    onQuery: (String) -> Unit,
    onSelect: (Place) -> Unit,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, s.back) }
            OutlinedTextField(
                value = query,
                onValueChange = onQuery,
                // A text field's label can't be vertical, so vertical mode shows it in the list below.
                placeholder = if (s.vertical) null else ({ Text(s.search) }),
                singleLine = true,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
            )
        }
        if (s.vertical) {
            Row(
                Modifier
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ScriptText(
                    if (results.isEmpty()) s.noResults else if (query.isBlank()) s.mongoliaCities else s.search,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                results.forEach { place ->
                    Option(false, { onSelect(place) }, Modifier.heightIn(max = 320.dp)) {
                        ScriptText(place.displayName(lang), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (results.isEmpty()) {
                    Text(s.noResults, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else if (query.isBlank()) {
                    Text(s.mongoliaCities, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                }
                results.forEach { place ->
                    Option(false, { onSelect(place) }, Modifier.fillMaxWidth()) {
                        Column {
                            Text(place.displayName(lang), style = MaterialTheme.typography.titleMedium)
                            place.region?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.size(16.dp))
            }
        }
    }
}
