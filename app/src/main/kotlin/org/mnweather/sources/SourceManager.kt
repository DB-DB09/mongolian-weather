package org.mnweather.sources

import org.mnweather.model.*

/**
 * Provider selection, modeled on Breezy-Weather's SourceManager
 * (sources/SourceManager.kt): a set of available sources with the
 * primary weather source picked in settings.
 */
interface WeatherProvider {
    const id: String
    fun fetch(location: Location): WeatherData
    fun search(query: String): List<Location>
}

val PROVIDERS = listOf(OpenMeteoService, AccuWeatherService)

var currentProvider = PROVIDERS[0] // Open-Meteo default: no API key needed
