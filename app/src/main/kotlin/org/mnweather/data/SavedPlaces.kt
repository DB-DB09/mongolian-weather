package org.mnweather.data

/*
 * The cities the user switches between, as in Breezy Weather: the device's own location, once
 * it has been used, then the saved cities in the user's order.
 */

/** Close enough to be the same entry: the geocoder and the built-in list differ by a few kilometres. */
private const val SAME_CITY_KM = 10.0

fun Place.isSameCity(other: Place): Boolean = distanceKm(lat, lon, other.lat, other.lon) < SAME_CITY_KM

/** The list with [place] at the end, unless that city is already in it. */
fun List<Place>.withPlaceAdded(place: Place): List<Place> =
    if (any { it.isSameCity(place) }) this else this + place

fun List<Place>.withPlaceRemoved(place: Place): List<Place> = filterNot { it.isSameCity(place) }

/** Every stop when swiping through cities. A saved city the device is in isn't listed twice. */
fun AppSettings.stops(): List<Place> =
    listOfNotNull(herePlace) + savedPlaces.filterNot { herePlace?.isSameCity(it) == true }

/** Which of [stops] is on screen; the first if, somehow, none is. */
fun AppSettings.shownStop(): Int = stops().indexOfFirst { it.isSameCity(place) }.coerceAtLeast(0)

/** The stop [offset] away from the one shown, going round at the ends. Null with nowhere else to go. */
fun AppSettings.stopAt(offset: Int): Place? {
    val stops = stops()
    if (stops.size < 2) return null
    return stops[(shownStop() + offset).mod(stops.size)]
}

/** Shows a chosen city, saving it if it's new. */
fun AppSettings.showing(city: Place): AppSettings =
    copy(place = city, followLocation = false, savedPlaces = savedPlaces.withPlaceAdded(city))

/** Shows the device's location and follows it. */
fun AppSettings.following(here: Place): AppSettings =
    copy(place = here, followLocation = true, herePlace = here)

/** Moves by swiping: the device's location is followed again, any other stop is shown. */
fun AppSettings.swipedBy(offset: Int): AppSettings {
    val target = stopAt(offset) ?: return this
    return if (target == herePlace) following(target) else showing(target)
}

/** Removes a saved city. If it was on screen the first stop left replaces it; the last stop can't go. */
fun AppSettings.without(city: Place): AppSettings {
    val left = copy(savedPlaces = savedPlaces.withPlaceRemoved(city))
    val stops = left.stops()
    return when {
        stops.isEmpty() -> this
        followLocation || !place.isSameCity(city) -> left
        stops.first() == herePlace -> left.following(stops.first())
        else -> left.showing(stops.first())
    }
}

/** Stops using the device's location. The place it last found stays, as an ordinary city, if it's on screen. */
fun AppSettings.withoutHere(): AppSettings {
    val left = copy(herePlace = null, followLocation = false)
    return if (followLocation || left.savedPlaces.isEmpty()) left.showing(place) else left
}

/** Moves a saved city to another position in the list. */
fun AppSettings.withPlaceMoved(from: Int, to: Int): AppSettings {
    if (from !in savedPlaces.indices || to !in savedPlaces.indices) return this
    return copy(savedPlaces = savedPlaces.toMutableList().apply { add(to, removeAt(from)) })
}

/**
 * Whether this can be shown on switching without downloading again: recent, complete (a switch
 * can interrupt a download before its air quality arrives), and from the sources now chosen.
 */
fun WeatherData.isCurrentFor(s: AppSettings, nowMillis: Long, maxAgeMillis: Long): Boolean {
    val air = air ?: return false
    return nowMillis - fetchedAtMillis < maxAgeMillis &&
        sourceId == s.source.id &&
        (air.standInFor ?: air.sourceId) == s.airSource.at(s.place).id &&
        (nowStandInFor ?: nowSourceId ?: NowSourceId.FORECAST.id) == s.nowSource.id
}
