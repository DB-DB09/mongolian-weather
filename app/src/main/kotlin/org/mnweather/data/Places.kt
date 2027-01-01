package org.mnweather.data

import org.mnweather.i18n.Strings

/**
 * Cities built into the app: Mongolia, China, Russia and Kazakhstan, with Mongolian names.
 * They anchor search with names the geocoder doesn't know; Open-Meteo's geocoder covers the
 * rest of the world (a Cyrillic query is asked in Russian — see OpenMeteoSource.search).
 */
object Places {
    val ULAANBAATAR = Place("Ulaanbaatar", "Улаанбаатар", "ᠤᠯᠠᠭᠠᠨᠪᠠᠭᠠᠲᠤᠷ", 47.9184, 106.9177, country = "MN")

    val mongolia = listOf(
        ULAANBAATAR,
        Place("Darkhan", "Дархан", "ᠳᠠᠷᠬᠠᠨ", 49.4867, 105.9228, country = "MN"),
        Place("Erdenet", "Эрдэнэт", "ᠡᠷᠳᠡᠨᠡᠲᠦ", 49.0333, 104.0833, country = "MN"),
        Place("Choibalsan", "Чойбалсан", "ᠴᠣᠶᠢᠪᠠᠯᠰᠠᠩ", 48.0750, 114.5350, country = "MN"),
        Place("Mörön", "Мөрөн", "ᠮᠥᠷᠡᠨ", 49.6342, 100.1625, country = "MN"),
        Place("Khovd", "Ховд", "ᠬᠣᠪᠳᠤ", 48.0056, 91.6419, country = "MN"),
        Place("Ölgii", "Өлгий", "ᠥᠯᠦᠭᠡᠢ", 48.9683, 89.9625, country = "MN"),
        Place("Ulaangom", "Улаангом", "ᠤᠯᠠᠭᠠᠩᠭᠣᠮ", 49.9811, 92.0667, country = "MN"),
        Place("Uliastai", "Улиастай", "ᠤᠯᠢᠶᠠᠰᠤᠲᠠᠢ", 47.7417, 96.8444, country = "MN"),
        Place("Altai", "Алтай", "ᠠᠯᠲᠠᠢ", 46.3722, 96.2583, country = "MN"),
        Place("Bayankhongor", "Баянхонгор", "ᠪᠠᠶᠠᠨᠬᠣᠩᠭᠣᠷ", 46.1944, 100.7181, country = "MN"),
        Place("Arvaikheer", "Арвайхээр", "ᠠᠷᠪᠠᠢᠬᠡᠷ", 46.2639, 102.7750, country = "MN"),
        Place("Tsetserleg", "Цэцэрлэг", "ᠴᠡᠴᠡᠷᠯᠢᠭ", 47.4769, 101.4503, country = "MN"),
        Place("Mandalgovi", "Мандалговь", "ᠮᠠᠨᠳᠠᠯᠭᠣᠪᠢ", 45.7625, 106.2708, country = "MN"),
        Place("Dalanzadgad", "Даланзадгад", "ᠳᠠᠯᠠᠨᠵᠠᠳᠤᠭᠠᠳ", 43.5708, 104.4250, country = "MN"),
        Place("Sainshand", "Сайншанд", "ᠰᠠᠢᠨᠱᠠᠨᠳᠠ", 44.8917, 110.1167, country = "MN"),
        Place("Sükhbaatar", "Сүхбаатар", "ᠰᠦᠬᠡᠪᠠᠭᠠᠲᠤᠷ", 50.2314, 106.2078, country = "MN"),
        Place("Bulgan", "Булган", "ᠪᠤᠯᠠᠭᠠᠨ", 48.8125, 103.5347, country = "MN"),
        Place("Zuunmod", "Зуунмод", "ᠵᠠᠭᠤᠨᠮᠣᠳᠤ", 47.7069, 106.9494, country = "MN"),
        Place("Choir", "Чойр", "ᠴᠣᠶᠢᠷ", 46.3611, 108.3611, country = "MN"),
        Place("Öndörkhaan", "Өндөрхаан", "ᠥᠨᠳᠦᠷᠬᠠᠨ", 47.3194, 110.6556, country = "MN"),
        Place("Baruun-Urt", "Баруун-Урт", "ᠪᠠᠷᠠᠭᠤᠨ ᠤᠷᠲᠤ", 46.6806, 113.2792, country = "MN"),
        // Not a province centre, but the old imperial capital and home of Erdene Zuu.
        Place("Kharkhorin", "Хархорин", "ᠬᠠᠷᠠᠬᠣᠷᠣᠮ", 47.1975, 102.8238, country = "MN"),
    )

    /** The closest built-in city within [maxKm], or null. */
    fun nearest(lat: Double, lon: Double, maxKm: Double): Place? =
        all.minByOrNull { distanceKm(lat, lon, it.lat, it.lon) }
            ?.takeIf { distanceKm(lat, lon, it.lat, it.lon) <= maxKm }

    /** Mongolian names (Бээжин, Хөх хот…). Traditional script only where a Mongolian name is well established. */
    val china = listOf(
        Place("Beijing", "Бээжин", "ᠪᠡᠭᠡᠵᠢᠩ", 39.9042, 116.4074, country = "CN"),
        Place("Hohhot", "Хөх хот", "ᠬᠥᠬᠡᠬᠣᠲᠠ", 40.8424, 111.7490, country = "CN"),
        Place("Baotou", "Бугат", "ᠪᠤᠭᠤᠲᠤ", 40.6574, 109.8403, country = "CN"),
        Place("Ordos", "Ордос", "ᠣᠷᠳᠣᠰ", 39.8170, 109.9800, country = "CN"),
        Place("Hailar", "Хайлаар", "ᠬᠠᠢᠯᠠᠷ", 49.2122, 119.7366, country = "CN"),
        Place("Erenhot", "Эрээн", "ᠡᠷᠢᠶᠡᠨ", 43.6532, 111.9770, country = "CN"),
        Place("Chifeng", "Улаанхад", "ᠤᠯᠠᠭᠠᠨᠬᠠᠳᠠ", 42.2578, 118.8869, country = "CN"),
        Place("Xilinhot", "Шилийн хот", "ᠰᠢᠯᠢ\u202Fᠶᠢᠨ ᠬᠣᠲᠠ", 43.9333, 116.0667, country = "CN"),
        Place("Tongliao", "Түнляо", null, 43.6526, 122.2433, country = "CN"),
        Place("Shanghai", "Шанхай", "ᠱᠠᠩᠬᠠᠢ", 31.2304, 121.4737, country = "CN"),
        Place("Tianjin", "Тяньжин", null, 39.3434, 117.3616, country = "CN"),
        Place("Harbin", "Харбин", null, 45.8038, 126.5350, country = "CN"),
        Place("Guangzhou", "Гуанжоу", null, 23.1291, 113.2644, country = "CN"),
        Place("Shenzhen", "Шэньжэнь", null, 22.5431, 114.0579, country = "CN"),
        Place("Hong Kong", "Хонконг", null, 22.3193, 114.1694, country = "CN"),
        Place("Chongqing", "Чунцин", null, 29.5630, 106.5516, country = "CN"),
        Place("Chengdu", "Чэнду", null, 30.5728, 104.0668, country = "CN"),
        Place("Xi'an", "Сиань", null, 34.3416, 108.9398, country = "CN"),
        Place("Ürümqi", "Үрүмчи", null, 43.8256, 87.6168, country = "CN"),
        Place("Lhasa", "Лхас", "ᠯᠾᠠᠰᠠ", 29.6520, 91.1721, country = "CN"),
    )

    val russia = listOf(
        Place("Ulan-Ude", "Улаан-Үд", "ᠤᠯᠠᠭᠠᠨ ᠦᠳᠡ", 51.8335, 107.5841, country = "RU"),
        Place("Kyakhta", "Хиагт", "ᠬᠢᠶᠠᠭᠲᠤ", 50.3500, 106.4500, country = "RU"),
        Place("Irkutsk", "Эрхүү", null, 52.2870, 104.3050, country = "RU"),
        Place("Chita", "Чита", null, 52.0340, 113.4994, country = "RU"),
        Place("Kyzyl", "Кызыл", null, 51.7191, 94.4378, country = "RU"),
        Place("Gorno-Altaysk", "Горно-Алтайск", null, 51.9581, 85.9603, country = "RU"),
        Place("Elista", "Элст", "ᠡᠯᠢᠰᠲᠠ", 46.3078, 44.2558, country = "RU"),
        Place("Moscow", "Москва", null, 55.7558, 37.6173, country = "RU"),
        Place("Saint Petersburg", "Санкт-Петербург", null, 59.9311, 30.3609, country = "RU"),
        Place("Novosibirsk", "Новосибирск", null, 55.0084, 82.9357, country = "RU"),
        Place("Krasnoyarsk", "Красноярск", null, 56.0153, 92.8932, country = "RU"),
        Place("Yekaterinburg", "Екатеринбург", null, 56.8389, 60.6057, country = "RU"),
        Place("Kazan", "Казань", null, 55.7963, 49.1088, country = "RU"),
        Place("Vladivostok", "Владивосток", null, 43.1155, 131.8855, country = "RU"),
    )

    /** East first, near Bayan-Ölgii, then the capitals and other large cities. */
    val kazakhstan = listOf(
        Place("Oskemen", "Өскемен", null, 49.9483, 82.6275, country = "KZ"),
        Place("Semey", "Семей", null, 50.4111, 80.2275, country = "KZ"),
        Place("Pavlodar", "Павлодар", null, 52.2873, 76.9674, country = "KZ"),
        Place("Astana", "Астана", null, 51.1694, 71.4491, country = "KZ"),
        Place("Almaty", "Алматы", null, 43.2220, 76.8512, country = "KZ"),
        Place("Shymkent", "Шымкент", null, 42.3417, 69.5901, country = "KZ"),
        Place("Karaganda", "Караганда", null, 49.8047, 73.1094, country = "KZ"),
        Place("Taraz", "Тараз", null, 42.9000, 71.3667, country = "KZ"),
        Place("Turkistan", "Туркестан", null, 43.2973, 68.2517, country = "KZ"),
        Place("Kyzylorda", "Кызылорда", null, 44.8488, 65.4823, country = "KZ"),
        Place("Aktobe", "Актөбе", null, 50.2839, 57.1670, country = "KZ"),
        Place("Kostanay", "Костанай", null, 53.2198, 63.6354, country = "KZ"),
        Place("Petropavl", "Петропавл", null, 54.8667, 69.1500, country = "KZ"),
        Place("Oral", "Орал", null, 51.2333, 51.3667, country = "KZ"),
        Place("Atyrau", "Атырау", null, 47.0945, 51.9238, country = "KZ"),
        Place("Aktau", "Актау", null, 43.6410, 51.1980, country = "KZ"),
    )

    /** Built-in cities by country, in the order the search screen lists them. */
    val byCountry: List<Pair<String, List<Place>>> =
        listOf("MN" to mongolia, "CN" to china, "RU" to russia, "KZ" to kazakhstan)

    /** Every built-in city. */
    val all: List<Place> = byCountry.flatMap { it.second }

    fun searchBuiltIn(query: String): List<Place> {
        val q = query.trim()
        if (q.isEmpty()) return all
        return all.filter {
            it.nameEn.contains(q, ignoreCase = true) ||
                it.nameCyrl?.contains(q, ignoreCase = true) == true ||
                it.nameMong?.contains(q) == true
        }
    }
}

/**
 * Two places within about 20 km of each other count as the same city: the built-in list and
 * the geocoder can name one city with slightly different coordinates, and the saved list
 * shouldn't end up holding it twice.
 */
fun Place.isNear(other: Place): Boolean =
    kotlin.math.abs(lat - other.lat) < 0.2 && kotlin.math.abs(lon - other.lon) < 0.2

/** The saved list with [place] added, unless a near-enough city is already saved. */
fun List<Place>.withPlaceAdded(place: Place): List<Place> =
    if (any { it.isNear(place) }) this else this + place

/** The saved list without [place]. */
fun List<Place>.withPlaceRemoved(place: Place): List<Place> = filterNot { it.isNear(place) }

/** Great-circle distance in kilometres. */
fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = kotlin.math.sin(dLat / 2).let { it * it } +
        kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
        kotlin.math.sin(dLon / 2).let { it * it }
    return 6371.0 * 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
}

/** "47.92°N 106.92°E", for places the geocoder can't name. */
fun coordinateLabel(lat: Double, lon: Double): String =
    "%.2f°%s %.2f°%s".format(
        java.util.Locale.ROOT,
        kotlin.math.abs(lat), if (lat >= 0) "N" else "S",
        kotlin.math.abs(lon), if (lon >= 0) "E" else "W",
    )

/** The name a place shows under the chosen script: built-in cities keep their own names. */
fun Place.displayName(lang: AppLang): String = when (lang) {
    AppLang.CYRILLIC -> nameCyrl ?: nameEn
    AppLang.TRADITIONAL -> nameMong ?: nameCyrl ?: nameEn
    AppLang.ENGLISH -> nameEn
}

/**
 * The name a search result shows: the name the geocoder returned in its own words, otherwise
 * the English name every place has. Built-in cities are unaffected — those keep their own names.
 */
fun Place.searchName(s: Strings): String = when (s.lang) {
    AppLang.CYRILLIC -> nameCyrl ?: nameEn
    AppLang.TRADITIONAL -> nameMong ?: nameEn
    AppLang.ENGLISH -> nameEn
}

/**
 * The country under a search result: the app's own word for its four built-in countries,
 * the geocoder's name for everywhere else.
 */
fun Place.countryName(s: Strings): String? = when (country) {
    "MN" -> s.mongoliaCountry
    "CN" -> s.chinaCountry
    "RU" -> s.russiaCountry
    "KZ" -> s.kazakhstanCountry
    else -> null
}
