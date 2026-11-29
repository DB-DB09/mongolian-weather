package org.mnweather.ui.settings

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
            UnitCard(s.temperature, "°F = °C × 9/5 + 32", TempUnit.entries, units.temp, { if (it == TempUnit.CELSIUS) s.celsius else s.fahrenheit }) {
                onUnits(units.copy(temp = it))
            }
            UnitCard(
                s.windSpeedTitle,
                "1 ${s.windUnit} = 3.6 ${s.windKmh} = 2.24 ${s.windMph} = 1.94 ${s.windKnots}",
                WindUnit.entries, units.wind, { it.label(s) },
            ) { onUnits(units.copy(wind = it)) }
            UnitCard(
                s.pressureTitle,
                "1013 ${s.pressureUnit} = 760 ${s.pressureMmHg} = 29.92 ${s.pressureInHg}",
                PressureUnit.entries, units.pressure, { it.label(s) },
                note = s.pressureSeaLevelNote.ifEmpty { null },
            ) { onUnits(units.copy(pressure = it)) }
            UnitCard(
                s.visibility,
                "1 ${s.kmUnit} = 0.62 ${s.miUnit} · 1 ${s.miUnit} = 1.61 ${s.kmUnit}",
                DistanceUnit.entries, units.distance, { it.label(s) },
            ) { onUnits(units.copy(distance = it)) }
            UnitCard(
                s.precipitation,
                "1 ${s.inUnit} = 25.4 ${s.mmUnit}",
                PrecipUnit.entries, units.precip, { it.label(s) },
            ) { onUnits(units.copy(precip = it)) }
        }
    }
}

/** One measure: a header with how its units compare, then its choices, all in one rounded group. */
@Composable
private fun <T> UnitCard(
    title: String,
    comparison: String,
    values: List<T>,
    selected: T,
    name: (T) -> String,
    note: String? = null,
    onSelect: (T) -> Unit,
) {
    OptionGroup {
        val header = if (sideways()) Modifier.padding(8.dp) else Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(16.dp)
        Box(header) { Titled(title, comparison, MaterialTheme.typography.titleSmall) }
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
