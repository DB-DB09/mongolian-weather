package org.mnweather.data

/**
 * Mongolian cities built into the app. Open-Meteo's geocoder returns nothing
 * for Cyrillic queries, so this list is what makes Cyrillic search work.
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
    )

    /** The closest built-in city within [maxKm], or null. */
    fun nearest(lat: Double, lon: Double, maxKm: Double): Place? =
        all.minByOrNull { distanceKm(lat, lon, it.lat, it.lon) }
            ?.takeIf { distanceKm(lat, lon, it.lat, it.lon) <= maxKm }

    /** Every built-in city. */
    val all: List<Place> get() = mongolia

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

fun Place.displayName(lang: AppLang): String = when (lang) {
    AppLang.CYRILLIC -> nameCyrl ?: nameEn
    AppLang.TRADITIONAL -> nameMong ?: nameCyrl ?: nameEn
    AppLang.ENGLISH -> nameEn
}
