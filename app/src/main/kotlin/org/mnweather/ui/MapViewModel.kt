package org.mnweather.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.mnweather.layers.MapOverlay

/**
 * Live map screen (Google-Maps-like). v0.28.0.1 = PLACEHOLDER only: the vector
 * tile-grid viewport + crosshair centered on the selected place, no basemap
 * tiles yet — swap [drawMapPlaceholder] for OSM raster tiles when online
 * basemaps are added (layers stay above the basemap).
 */
class MapViewModel : ViewModel() {
    val overlay = MutableStateFlow(MapOverlay())

    // TODO(v0.28.1.x): fun refresh(temperature points) — NAMEM `api/get/obs/aws` stations.
    // TODO(v0.28.2.x): air points from agaar.mn `api/get/agaar/multi`; NamemSource.parseAir
    //                  currently keeps only the nearest station within 50 km for the
    //                  single-place view — the map wants every station in range instead.
}
