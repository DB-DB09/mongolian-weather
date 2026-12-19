package org.mnweather.layers

import androidx.compose.ui.geometry.Offset

/**
 * The window onto the earth that the map screen draws. One viewport = a center
 * point plus a slippy-map zoom (like OSM/Google Maps: every zoom step doubles
 * the pixels per world unit), so future raster tiles line up with this math
 * exactly and the placeholder grid is drawn in the same projection.
 */
data class MapViewport(
    val centerLat: Double = 47.35,
    val centerLon: Double = 105.82,
    val zoom: Double = 7.0, // slippy-map zoom like OSM/Google
)

const val TILE_PX = 256.0
// Web Mercator cuts the poles off; OSM clamps the same way so tiles stay finite.
const val MAX_LAT = 85.0511

/** [zoom] as world pixels: the whole earth wide, at that zoom. */
fun worldPx(zoom: Double): Double = TILE_PX * java.lang.Math.pow(2.0, zoom)

/** Longitude as a fraction of the world width, [0, 1). Internal: the tile layer uses it. */
internal fun worldX(lon: Double): Double = (lon + 180.0) / 360.0

/** Latitude as a fraction of the world height, Web Mercator like slippy maps. */
internal fun worldY(lat: Double): Double {
    val rad = lat.coerceIn(-MAX_LAT, MAX_LAT) * java.lang.Math.PI / 180.0
    return (1.0 - java.lang.Math.log(java.lang.Math.tan(java.lang.Math.PI / 4.0 + rad / 2.0)) / java.lang.Math.PI) / 2.0
}

/** Pixels from the viewport center to a lat/lon; x takes the short way across the antimeridian. */
fun mapPointPx(lat: Double, lon: Double, viewport: MapViewport): Offset {
    val px = worldPx(viewport.zoom)
    val dx = wrapHalf(worldX(lon) - worldX(viewport.centerLon)) * px
    val dy = (worldY(lat) - worldY(viewport.centerLat)) * px
    return Offset(dx.toFloat(), dy.toFloat())
}

internal fun wrapHalf(f: Double): Double {
    val w = (f + 0.5) % 1.0
    return (w + 1.0) % 1.0 - 0.5
}

/** A graticule spacing that keeps gridlines at least about 48 px apart at [zoom]. */
fun gridStepDeg(zoom: Double): Double {
    val degPerPx = 360.0 / worldPx(zoom)
    return listOf(20.0, 10.0, 5.0, 2.0, 1.0, 0.5, 0.2).firstOrNull { it / degPerPx >= 48.0 } ?: 0.1
}
