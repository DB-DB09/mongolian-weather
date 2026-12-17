package org.mnweather.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.mnweather.layers.MapOverlay
import org.mnweather.source.FetchException
import org.mnweather.source.NamemHttp
import org.mnweather.source.NamemSource

/**
 * Live map screen (Google-Maps-like). v0.28.0.1 = PLACEHOLDER only: the vector
 * tile-grid viewport + crosshair centered on the selected place, no basemap
 * tiles yet — swap [drawMapPlaceholder] for OSM raster tiles when online
 * basemaps are added (layers stay above the basemap). v0.28.1.1 draws
 * temperature dots and v0.28.2.1 air rings from NAMEM's bulk readings.
 */
class MapViewModel : ViewModel() {
    private val http = NamemHttp()
    val overlay = MutableStateFlow(MapOverlay())

    /**
     * Called when the map opens; both layers are asked at once and a failed or
     * slow fetch just leaves that layer empty, so the grid and crosshair stay.
     */
    fun refresh() = viewModelScope.launch {
        coroutineScope {
            val temps = async { withTimeoutOrNull(TEMP_WAIT_MILLIS) { orNull { NamemSource.fetchTemps(http) } } }
            val air = async { withTimeoutOrNull(AIR_WAIT_MILLIS) { orNull { NamemSource.fetchAirPoints(http) } } }
            overlay.value = MapOverlay(temperature = temps.await().orEmpty(), air = air.await().orEmpty())
        }
    }

    private companion object {
        /** The bulk temperature reply covers all of Mongolia, so it gets more than the air service's 8 s. */
        const val TEMP_WAIT_MILLIS = 20_000L

        /** NAMEM's air service hangs when it is down; the rest of the app waits 8 s for it. */
        const val AIR_WAIT_MILLIS = 8_000L

        suspend fun <T> orNull(block: suspend () -> T): T? = try {
            block()
        } catch (_: FetchException) {
            null
        }
    }
}
