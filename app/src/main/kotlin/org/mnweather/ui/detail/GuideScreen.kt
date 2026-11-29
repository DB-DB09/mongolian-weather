package org.mnweather.ui.detail

import org.mnweather.ui.text.sideways
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mnweather.data.Condition
import org.mnweather.i18n.LocalStrings
import org.mnweather.i18n.Strings
import org.mnweather.i18n.Topic
import org.mnweather.ui.scene.ConditionIcon
import org.mnweather.ui.settings.ScreenFrame
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.theme.designSurface

fun Topic.title(s: Strings): String = when (this) {
    Topic.AIR -> s.airQuality
    Topic.UV -> s.uv
    Topic.WIND -> s.wind
    Topic.HUMIDITY -> s.humidity
    Topic.SUN -> s.sunrise
    Topic.PRESSURE -> s.pressure
    Topic.VISIBILITY -> s.visibility
    Topic.COLD_HEAT -> s.coldAndHeat
    Topic.PRECIPITATION -> s.precipitation
    Topic.HAZARDS -> s.hazards
    Topic.FORECAST -> s.forecasts
}

/** A weather icon that stands for each topic in the guide's list. */
private val Topic.icon: Condition
    get() = when (this) {
        Topic.AIR, Topic.VISIBILITY -> Condition.FOG
        Topic.UV -> Condition.CLEAR
        Topic.WIND -> Condition.WIND
        Topic.HUMIDITY -> Condition.DRIZZLE
        Topic.SUN, Topic.FORECAST -> Condition.PARTLY_CLOUDY
        Topic.PRESSURE -> Condition.CLOUDY
        Topic.COLD_HEAT -> Condition.HEAVY_SNOW
        Topic.PRECIPITATION -> Condition.RAIN
        Topic.HAZARDS -> Condition.THUNDERSTORM
    }

/** Every explainer in one list: the measures on the detail pages, and the topics only found here. */
@Composable
fun GuideScreen(onBack: () -> Unit) {
    val s = LocalStrings.current
    var open by rememberSaveable { mutableStateOf<Topic?>(null) }
    BackHandler(open != null) { open = null }
    val topic = open
    if (topic != null) {
        ScreenFrame(topic.title(s), onBack = { open = null }) { AboutPage(topic) }
        return
    }
    ScreenFrame(s.guide, onBack) {
        DetailLayout {
            Topic.entries.forEach { t -> TopicRow(t) { open = t } }
        }
    }
}

@Composable
private fun TopicRow(topic: Topic, onClick: () -> Unit) {
    val s = LocalStrings.current
    val content: @Composable () -> Unit = {
        ConditionIcon(topic.icon, isDay = true, modifier = Modifier.size(32.dp))
        ScriptText(topic.title(s), style = MaterialTheme.typography.titleMedium)
    }
    val modifier = Modifier.designSurface().clickable(onClick = onClick).padding(16.dp)
    if (s.vertical) {
        Column(modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
    } else {
        Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) { content() }
    }
}

/** The card at the end of the home screen that opens the guide. */
@Composable
fun GuideLink(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val icons: @Composable () -> Unit = {
        listOf(Condition.FOG, Condition.HEAVY_SNOW, Condition.THUNDERSTORM, Condition.CLEAR).forEach {
            ConditionIcon(it, isDay = true, modifier = Modifier.size(26.dp))
        }
    }
    val base = modifier.designSurface().clickable(onClick = onClick).padding(16.dp)
    if (sideways()) {
        Column(base, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            icons()
            ScriptText(s.guide, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
    } else {
        Row(base, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ScriptText(s.guide, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            icons()
        }
    }
}
