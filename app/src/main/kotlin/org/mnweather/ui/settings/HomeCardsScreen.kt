package org.mnweather.ui.settings

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.mnweather.data.AppSettings
import org.mnweather.data.HomeCard
import org.mnweather.i18n.LocalStrings
import org.mnweather.i18n.Strings
import org.mnweather.ui.text.ScriptText
import org.mnweather.ui.text.sideways
import org.mnweather.ui.theme.LocalDesign
import org.mnweather.ui.theme.designSurface

private val GAP = 8.dp

/** What home shows and in what order: a switch and a drag handle for each card. */
@Composable
fun HomeCardsScreen(settings: AppSettings, onMove: (Int, Int) -> Unit, onShow: (HomeCard, Boolean) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    ScreenFrame(s.homePage, onBack) {
        val items: @Composable () -> Unit = {
            settings.homeOrder.forEachIndexed { index, card ->
                key(card) {
                    CardItem(card.title(s), card !in settings.hiddenCards, { onShow(card, it) }, rememberReorder(index, settings.homeOrder.size, GAP, onMove))
                }
            }
        }
        if (sideways()) {
            Row(
                Modifier.fillMaxSize().horizontalScroll(rememberScrollState()).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(GAP),
            ) { items() }
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(GAP),
            ) { items() }
        }
    }
}

@Composable
private fun CardItem(title: String, shown: Boolean, onShow: (Boolean) -> Unit, reorder: Reorder) {
    val colors = MaterialTheme.colorScheme
    val item = reorder.item
        .designSurface(shape = LocalDesign.current.option)
        .toggleable(shown, role = Role.Switch, onValueChange = onShow)
    val color = if (shown) colors.onSurface else colors.onSurfaceVariant
    if (sideways()) {
        Column(item.height(320.dp).padding(vertical = 8.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Grip(reorder)
            ScriptText(title, Modifier.weight(1f).padding(8.dp), style = MaterialTheme.typography.titleMedium, color = color)
            Switch(shown, onCheckedChange = null)
        }
    } else {
        Row(item.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Grip(reorder)
            ScriptText(title, Modifier.weight(1f).padding(horizontal = 4.dp, vertical = 8.dp), style = MaterialTheme.typography.titleMedium, color = color)
            Switch(shown, onCheckedChange = null)
        }
    }
}

/** The same name the card has on home. */
private fun HomeCard.title(s: Strings): String = when (this) {
    HomeCard.HOURLY -> s.hourly
    HomeCard.DAILY -> s.daily
    HomeCard.MAP -> s.map
    HomeCard.AIR -> s.airQuality
    HomeCard.UV -> s.uv
    HomeCard.WIND -> s.wind
    HomeCard.HUMIDITY -> s.humidity
    HomeCard.SUN -> s.sunrise
    HomeCard.PRESSURE -> s.pressure
    HomeCard.VISIBILITY -> s.visibility
}
