package org.mnweather.ui.settings

import org.mnweather.ui.theme.designSurface
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import org.mnweather.data.Quantity
import org.mnweather.data.Converter
import org.mnweather.data.ConvUnit
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import org.mnweather.data.AppLang
import org.mnweather.i18n.unitExplanation
import org.mnweather.i18n.UnitTopic
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mnweather.data.DistanceUnit
import org.mnweather.data.PrecipUnit
import org.mnweather.data.PressureUnit
import org.mnweather.data.TempUnit
import org.mnweather.data.Units
import org.mnweather.data.WindUnit
import org.mnweather.i18n.LocalStrings
import org.mnweather.i18n.Strings
import org.mnweather.ui.label
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.text.sideways

/** The units in use, short, such as "°C · m/s · hPa · km · mm". */
internal fun Units.summary(s: Strings): String = listOf(
    if (temp == TempUnit.CELSIUS) "°C" else "°F",
    wind.label(s),
    pressure.label(s),
    distance.label(s),
    precip.label(s),
).joinToString(" · ")

/** Settings' one line for units: the set in use, opening [UnitsScreen]. */
@Composable
internal fun UnitsRow(units: Units, onOpen: () -> Unit) {
    val s = LocalStrings.current
    val name = when (units) {
        Units.METRIC -> s.metric
        Units.IMPERIAL -> s.imperial
        else -> s.unitsCustom
    }
    OptionGroup {
        Option(false, onOpen, OptionModifier(), showIndicator = false) {
            // The arrow at the row's far end, as on list rows that open another page.
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { Titled(name, units.summary(s)) }
                if (!sideways()) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }
    }
}

/**
 * Units on a page of their own: the two presets, then one card per measure with its choices
 * and how the units compare. Each card is a single rounded group, header included, so there
 * are no loose headings between boxes.
 */
@Composable
fun UnitsScreen(units: Units, onUnits: (Units) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    ScreenFrame(s.units, onBack) {
        SectionFlow {
            // Presets first: one tap sets every unit. A mix of the two leaves neither selected.
            OptionGroup {
                listOf(Triple(Units.METRIC, s.metric, s.metricDesc), Triple(Units.IMPERIAL, s.imperial, s.imperialDesc)).forEach { (value, name, desc) ->
                    Option(units == value, { onUnits(value) }, OptionModifier()) { Titled(name, desc) }
                }
            }
            UnitCard(s.temperature, UnitTopic.TEMPERATURE, "°F = °C × 9/5 + 32", TempUnit.entries, units.temp, { if (it == TempUnit.CELSIUS) s.celsius else s.fahrenheit }) {
                onUnits(units.copy(temp = it))
            }
            UnitCard(
                s.windSpeedTitle, UnitTopic.WIND,
                "1 ${s.windUnit} = 3.6 ${s.windKmh} = 2.24 ${s.windMph} = 1.94 ${s.windKnots}",
                WindUnit.entries, units.wind, { it.label(s) },
            ) { onUnits(units.copy(wind = it)) }
            UnitCard(
                s.pressureTitle, UnitTopic.PRESSURE,
                "1013 ${s.pressureUnit} = 760 ${s.pressureMmHg} = 29.92 ${s.pressureInHg}",
                PressureUnit.entries, units.pressure, { it.label(s) },
                note = s.pressureSeaLevelNote.ifEmpty { null },
            ) { onUnits(units.copy(pressure = it)) }
            UnitCard(
                s.visibility, UnitTopic.VISIBILITY,
                "1 ${s.kmUnit} = 0.62 ${s.miUnit} · 1 ${s.miUnit} = 1.61 ${s.kmUnit}",
                DistanceUnit.entries, units.distance, { it.label(s) },
            ) { onUnits(units.copy(distance = it)) }
            UnitCard(
                s.precipitation, UnitTopic.PRECIPITATION,
                "1 ${s.inUnit} = 25.4 ${s.mmUnit}",
                PrecipUnit.entries, units.precip, { it.label(s) },
            ) { onUnits(units.copy(precip = it)) }
            ConverterCard()
        }
    }
}

/** One measure: a header with how its units compare, then its choices, all in one rounded group. */
@Composable
private fun <T> UnitCard(
    title: String,
    topic: UnitTopic,
    comparison: String,
    values: List<T>,
    selected: T,
    name: (T) -> String,
    note: String? = null,
    onSelect: (T) -> Unit,
) {
    OptionGroup {
        val header = if (sideways()) Modifier.padding(8.dp) else Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(16.dp)
        // Title, comparison and explanation in one block, so no divider runs between them.
        if (sideways()) {
            Box(header) { Titled(title, comparison, MaterialTheme.typography.titleSmall) }
            UnitExplanation(topic, Modifier.width(240.dp).padding(8.dp))
        } else {
            Column(header, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Titled(title, comparison, MaterialTheme.typography.titleSmall)
                UnitExplanation(topic, Modifier)
            }
        }
        values.forEach { value ->
            Option(selected == value, { onSelect(value) }, OptionModifier()) { Titled(name(value), null) }
        }
        note?.let {
            Box(if (sideways()) Modifier.padding(8.dp) else Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(16.dp)) {
                ScriptText(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/**
 * What the units are. The text is Cyrillic for traditional script (see [unitExplanation]), so it is
 * always set horizontally, in a narrow column when the page runs sideways.
 */
@Composable
private fun UnitExplanation(topic: UnitTopic, modifier: Modifier) {
    val s = LocalStrings.current
    val textLang = if (s.lang == AppLang.TRADITIONAL) AppLang.CYRILLIC else s.lang
    Text(
        unitExplanation(topic, textLang),
        modifier,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}



/** Cyrillic symbols for the converter's units; the international ones elsewhere. */
private val cyrillicSymbols = mapOf(
    "mm" to "мм", "cm" to "см", "m" to "м", "km" to "км", "in" to "инч", "ft" to "фут", "yd" to "ярд", "mi" to "миль",
    "m/s" to "м/с", "km/h" to "км/ц", "mph" to "миль/ц", "kn" to "зангилаа", "hPa" to "гПа", "kPa" to "кПа", "mmHg" to "мм м.у.б",
)

private fun ConvUnit.symbol(s: Strings) = if (s.lang == AppLang.CYRILLIC) cyrillicSymbols[id] ?: id else id

private fun Quantity.title(s: Strings) = when (this) {
    Quantity.LENGTH -> s.lengthTitle
    Quantity.TEMPERATURE -> s.temperature
    Quantity.SPEED -> s.speedTitle
    Quantity.PRESSURE -> s.pressureTitle
}

/** Each quantity starts from its everyday unit. */
private fun Quantity.startUnit() = when (this) {
    Quantity.LENGTH -> "m"
    Quantity.TEMPERATURE -> "°C"
    Quantity.SPEED -> "m/s"
    Quantity.PRESSURE -> "hPa"
}

/**
 * Converts any amount between units: type a number, pick its unit, and every other unit of the
 * same kind is listed, such as 1 m = 39.37 in = 3.2808 ft.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ConverterCard() {
    val s = LocalStrings.current
    var quantity by rememberSaveable { mutableStateOf(Quantity.LENGTH) }
    var fromId by rememberSaveable { mutableStateOf(Quantity.LENGTH.startUnit()) }
    var text by rememberSaveable { mutableStateOf("1") }
    val from = ConvUnit.ALL.first { it.id == fromId }
    val value = text.trim().replace(',', '.').toDoubleOrNull()
    Column(
        (if (sideways()) Modifier.width(300.dp).fillMaxHeight() else Modifier.fillMaxWidth())
            .designSurface()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScriptText(s.converter, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Quantity.entries.forEach { q ->
                FilterChip(
                    selected = q == quantity,
                    onClick = {
                        quantity = q
                        fromId = q.startUnit()
                    },
                    label = { ScriptText(q.title(s)) },
                )
            }
        }
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            suffix = { Text(from.symbol(s)) },
            modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ConvUnit.of(quantity).forEach { u ->
                FilterChip(selected = u.id == fromId, onClick = { fromId = u.id }, label = { Text(u.symbol(s)) })
            }
        }
        if (value != null) {
            Converter.convert(value, from).filter { it.first.id != fromId }.forEach { (u, v) ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(Converter.format(v), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(u.symbol(s), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

