package org.mnweather.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.mnweather.ui.theme.LocalDesign

/** Width to height of the map; Mongolia itself is about twice as wide as it is tall. */
private const val MAP_SHAPE = 1.7f

/** Where the map will be drawn: for now, its empty frame. */
@Composable
internal fun WeatherMap(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().aspectRatio(MAP_SHAPE).background(MaterialTheme.colorScheme.surfaceContainerHighest, LocalDesign.current.option))
}
