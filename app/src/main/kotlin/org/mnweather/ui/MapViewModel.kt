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
 * The live map card's data: temperature dots from NAMEM's bulk station readings
 * (v0.28.1.1) and air-quality rings from agaar.mn (v0.28.2.1), drawn over the
 * card's own vector grid. The card is refreshed when the app becomes visible;
 * the freshness guard keeps that from asking NAMEM on every return.
 */
class MapViewModel : ViewModel() {
    private val http = NamemHttp()
    val overlay = MutableStateFlow(MapOverlay())
    private var lastFetchMillis = 0L

    /**
     * Called when the app becomes visible; both layers are asked at once and a
     * failed or slow fetch just leaves that layer empty, so the grid stays. A
     * fetch younger than [FRESH_MILLIS] with data in hand is skipped, unless
     * nothing was ever loaded.
     */
    fun refresh() = viewModelScope.launch {
        val age = System.currentTimeMillis() - lastFetchMillis
        val haveData = overlay.value.temperature.isNotEmpty() || overlay.value.air.isNotEmpty()
        if (haveData && age < FRESH_MILLIS) return@launch
        lastFetchMillis = System.currentTimeMillis()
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

        /** Station readings change slowly; the widgets redraw on their own about every 30 min too. */
        const val FRESH_MILLIS = 30 * 60_000L

        suspend fun <T> orNull(block: suspend () -> T): T? = try {
            block()
        } catch (_: FetchException) {
            null
        }
    }
}
