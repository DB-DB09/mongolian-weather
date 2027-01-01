package org.mnweather.data

import java.text.Normalizer

/**
 * Mongolian names for about 1,800 places: every sum and town in Mongolia, and the world's better
 * known cities. The geocoder knows Mongolian names for only some of them and can't find a
 * Mongolian town typed in Cyrillic, so these are looked up first, and work offline.
 *
 * `cities.tsv` was made from Mongolian Wikipedia's article titles, then Unicode CLDR and Wikidata
 * for cities without an article, matched to GeoNames for coordinates. Its columns: GeoNames ID,
 * name, Mongolian name, latitude, longitude, country, aimag, other spellings. Mongolia comes
 * first, then the largest cities.
 */
object WorldCities {
    private class City(val geoId: String, val place: Place, val keys: List<String>)

    private val cities: List<City> by lazy {
        rows("cities.tsv").map { c ->
            City(
                geoId = c[0],
                place = Place(c[1], c[2], null, c[3].toDouble(), c[4].toDouble(), country = c[5], regionCyrl = c[6].ifEmpty { null }),
                keys = (listOf(c[1], c[2]) + c[7].split('|')).map { it.searchKey() }.filter { it.isNotEmpty() },
            )
        }
    }
    private val byGeoId by lazy { cities.associateBy { it.geoId } }

    /** Names that are [query], then names that start with it, then names that contain it. */
    fun search(query: String, limit: Int = 20): List<Place> {
        val q = query.searchKey()
        if (q.length < 2) return emptyList()
        fun rank(city: City) = when {
            city.keys.any { it == q } -> 0
            city.keys.any { it.startsWith(q) } -> 1
            q.length > 2 && city.keys.any { q in it } -> 2
            else -> 3
        }
        return cities.map { rank(it) to it.place }.filter { it.first < 3 }.sortedBy { it.first }.take(limit).map { it.second }
    }

    /** The place the geocoder calls [geoId]: it uses GeoNames' own numbers. */
    fun byGeoId(geoId: Long): Place? = byGeoId[geoId.toString()]?.place

    /** The city whose own coordinates these are, give or take rounding. */
    fun at(lat: Double, lon: Double): Place? = nearest(lat, lon, 2.0) { true }

    /** The closest town or sum centre in Mongolia within [maxKm]. */
    fun nearestInMongolia(lat: Double, lon: Double, maxKm: Double): Place? = nearest(lat, lon, maxKm) { it.country == "MN" }

    private fun nearest(lat: Double, lon: Double, maxKm: Double, among: (Place) -> Boolean): Place? =
        cities.map { it.place }.filter(among)
            .minByOrNull { distanceKm(lat, lon, it.lat, it.lon) }
            ?.takeIf { distanceKm(lat, lon, it.lat, it.lon) <= maxKm }
}

/** Countries in Mongolian, by ISO code, as Unicode CLDR has them (the USA by its usual АНУ). */
object Countries {
    private val mongolian: Map<String, String> by lazy { rows("countries.tsv").associate { it[0] to it[1] } }

    fun mongolian(code: String): String? = mongolian[code]
}

private fun rows(file: String): List<List<String>> =
    checkNotNull(WorldCities::class.java.getResourceAsStream("/org/mnweather/$file")) { file }
        .bufferedReader().useLines { lines -> lines.filter { it.isNotEmpty() }.map { it.split('\t') }.toList() }

private val cyrillicLetters = Regex("\\p{IsCyrillic}")

fun String.hasCyrillic(): Boolean = cyrillicLetters.containsMatchIn(this)

/**
 * What two spellings of a name have in common: no capitals, accents, spaces or hyphens, and
 * ө and ү as о and у, for keyboards without them. "Замын Үүд" and "замын-ууд" are then the same.
 */
fun String.searchKey(): String =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
        .replace('ө', 'о').replace('ү', 'у')
        .filter { it.isLetterOrDigit() }

/**
 * Versions 0.30 to 0.32 asked the geocoder in Russian, so cities saved then are called what
 * Russians call them, in "США" instead of АНУ. Gives them their Mongolian names, and drops the
 * country from the region: it's now named in the app's language when shown.
 */
fun Place.withMongolianName(): Place {
    val russian = nameCyrl == null && nameEn.hasCyrillic()
    if (!russian && region == null) return this
    if (!russian && !region!!.hasCyrillic() && ", " !in region) return this
    val known = WorldCities.at(lat, lon)
    return copy(
        nameEn = if (russian) known?.nameEn ?: nameEn else nameEn,
        nameCyrl = nameCyrl ?: known?.nameCyrl ?: nameEn.takeIf { russian },
        region = region?.takeUnless { it.hasCyrillic() }?.substringBeforeLast(", "),
        regionCyrl = regionCyrl ?: known?.regionCyrl,
    )
}

fun AppSettings.withMongolianNames(): AppSettings = copy(
    place = place.withMongolianName(),
    savedPlaces = savedPlaces.map { it.withMongolianName() },
    herePlace = herePlace?.withMongolianName(),
)
