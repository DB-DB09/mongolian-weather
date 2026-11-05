package org.mnweather.data

/**
 * Mongolian cities built into the app. Open-Meteo's geocoder returns nothing
 * for Cyrillic queries, so this list is what makes Cyrillic search work.
 */
object Places {
    val ULAANBAATAR = Place("Ulaanbaatar", "Улаанбаатар", "ᠤᠯᠠᠭᠠᠨᠪᠠᠭᠠᠲᠤᠷ", 47.9184, 106.9177)

    val mongolia = listOf(
        ULAANBAATAR,
        Place("Darkhan", "Дархан", "ᠳᠠᠷᠬᠠᠨ", 49.4867, 105.9228),
        Place("Erdenet", "Эрдэнэт", "ᠡᠷᠳᠡᠨᠡᠲᠦ", 49.0333, 104.0833),
        Place("Choibalsan", "Чойбалсан", "ᠴᠣᠶᠢᠪᠠᠯᠰᠠᠩ", 48.0750, 114.5350),
        Place("Mörön", "Мөрөн", "ᠮᠥᠷᠡᠨ", 49.6342, 100.1625),
        Place("Khovd", "Ховд", "ᠬᠣᠪᠳᠤ", 48.0056, 91.6419),
        Place("Ölgii", "Өлгий", "ᠥᠯᠦᠭᠡᠢ", 48.9683, 89.9625),
        Place("Ulaangom", "Улаангом", "ᠤᠯᠠᠭᠠᠩᠭᠣᠮ", 49.9811, 92.0667),
        Place("Uliastai", "Улиастай", "ᠤᠯᠢᠶᠠᠰᠤᠲᠠᠢ", 47.7417, 96.8444),
        Place("Altai", "Алтай", "ᠠᠯᠲᠠᠢ", 46.3722, 96.2583),
        Place("Bayankhongor", "Баянхонгор", "ᠪᠠᠶᠠᠨᠬᠣᠩᠭᠣᠷ", 46.1944, 100.7181),
        Place("Arvaikheer", "Арвайхээр", "ᠠᠷᠪᠠᠢᠬᠡᠷ", 46.2639, 102.7750),
        Place("Tsetserleg", "Цэцэрлэг", "ᠴᠡᠴᠡᠷᠯᠢᠭ", 47.4769, 101.4503),
        Place("Mandalgovi", "Мандалговь", "ᠮᠠᠨᠳᠠᠯᠭᠣᠪᠢ", 45.7625, 106.2708),
        Place("Dalanzadgad", "Даланзадгад", "ᠳᠠᠯᠠᠨᠵᠠᠳᠤᠭᠠᠳ", 43.5708, 104.4250),
        Place("Sainshand", "Сайншанд", "ᠰᠠᠢᠨᠱᠠᠨᠳᠠ", 44.8917, 110.1167),
        Place("Sükhbaatar", "Сүхбаатар", "ᠰᠦᠬᠡᠪᠠᠭᠠᠲᠤᠷ", 50.2314, 106.2078),
        Place("Bulgan", "Булган", "ᠪᠤᠯᠠᠭᠠᠨ", 48.8125, 103.5347),
        Place("Zuunmod", "Зуунмод", "ᠵᠠᠭᠤᠨᠮᠣᠳᠤ", 47.7069, 106.9494),
        Place("Choir", "Чойр", "ᠴᠣᠶᠢᠷ", 46.3611, 108.3611),
        Place("Öndörkhaan", "Өндөрхаан", "ᠥᠨᠳᠦᠷᠬᠠᠨ", 47.3194, 110.6556),
        Place("Baruun-Urt", "Баруун-Урт", "ᠪᠠᠷᠠᠭᠤᠨ ᠤᠷᠲᠤ", 46.6806, 113.2792),
    )

    fun searchBuiltIn(query: String): List<Place> {
        val q = query.trim()
        if (q.isEmpty()) return mongolia
        return mongolia.filter {
            it.nameEn.contains(q, ignoreCase = true) ||
                it.nameCyrl?.contains(q, ignoreCase = true) == true ||
                it.nameMong?.contains(q) == true
        }
    }
}

fun Place.displayName(lang: AppLang): String = when (lang) {
    AppLang.CYRILLIC -> nameCyrl ?: nameEn
    AppLang.TRADITIONAL -> nameMong ?: nameCyrl ?: nameEn
    AppLang.ENGLISH -> nameEn
}
