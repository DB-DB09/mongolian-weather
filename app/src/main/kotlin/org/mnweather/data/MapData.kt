package org.mnweather.data

/** What the map can show. */
enum class MapLayer { AIR, TEMPERATURE }

/** Everything the home screen's map shows besides the country itself. */
data class MapState(
    val layer: MapLayer = MapLayer.AIR,
)
