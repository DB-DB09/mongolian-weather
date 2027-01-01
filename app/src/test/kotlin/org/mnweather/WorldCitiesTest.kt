package org.mnweather

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.AppLang
import org.mnweather.data.Countries
import org.mnweather.data.Place
import org.mnweather.data.Places
import org.mnweather.data.WorldCities
import org.mnweather.data.caption
import org.mnweather.data.searchKey
import org.mnweather.data.searchName
import org.mnweather.data.withMongolianName
import org.mnweather.i18n.Cyrillic
import org.mnweather.i18n.English
import org.mnweather.source.Http
import org.mnweather.source.OpenMeteoSource

class WorldCitiesTest {
    private fun first(query: String) = Places.search(query).first().let { it.searchName(Cyrillic) to it.caption(Cyrillic) }

    @Test fun citiesAreFoundAndNamedInMongolian() {
        assertEquals("Нью-Йорк" to "АНУ", first("Нью Йорк"))
        assertEquals("Нью-Йорк" to "АНУ", first("new york"))
        assertEquals("Токио" to "Япон", first("Токио"))
        assertEquals("Сөүл" to "Өмнөд Солонгос", first("Сөүл"))
        assertEquals("Сөүл" to "Өмнөд Солонгос", first("seoul"))
        assertEquals("Лондон" to "Их Британи", first("лондон"))
        assertEquals("Парис" to "Франц", first("Парис"))
        assertEquals("Берлин" to "Герман", first("Berlin"))
        assertEquals("Ром" to "Итали", first("Ром"))
        assertEquals("another spelling", "Стамбул" to "Турк", first("Истанбул"))
        assertEquals("the built-in city comes first", "Бээжин" to "Хятад", first("beijing"))
    }

    @Test fun mongolianSumsAreFoundHoweverTheyAreTyped() {
        for (query in listOf("Замын-Үүд", "замын үүд", "замын-ууд", "Zamyn Uud", "Замын")) {
            assertEquals(query, "Замын-Үүд" to "Дорноговь, Монгол", first(query))
        }
        assertEquals("Налайх" to "Улаанбаатар, Монгол", first("Налайх"))
        assertEquals("Зүүнхараа" to "Сэлэнгэ, Монгол", first("зүүнхараа"))
        val altai = Places.search("Алтай").map { it.caption(Cyrillic) }
        assertTrue("sums with one name are told apart: $altai", altai.containsAll(listOf("Монгол", "Баян-Өлгий, Монгол", "Ховд, Монгол")))
    }

    @Test fun everyNameIsMongolianAndNearItsCountry() {
        val all = ('а'..'я').flatMap { a -> ('а'..'я').flatMap { b -> WorldCities.search("$a$b", limit = 5000) } }.distinct()
        assertTrue("${all.size}", all.size > 1700)
        all.forEach { place ->
            assertFalse(place.toString(), place.nameCyrl!!.any { it in 'a'..'z' || it in 'A'..'Z' })
            assertTrue(place.toString(), Countries.mongolian(place.country!!) != null)
            if (place.country == "MN") assertTrue(place.toString(), place.lat in 41.5..52.2 && place.lon in 87.7..120.0)
        }
    }

    @Test fun spellingKeys() {
        assertEquals("Хөх хот".searchKey(), "хох-хот".searchKey())
        assertEquals("Ömnögovi".searchKey(), "omnogovi".searchKey())
        assertTrue(Places.search("--").isEmpty())
    }

    @Test fun captionsAreNeverRussian() {
        assertEquals("АНУ", Countries.mongolian("US"))
        val springfield = Place("Springfield", lat = 39.8, lon = -89.64, country = "US", regionCyrl = "Иллиной")
        assertEquals("Иллиной, АНУ", springfield.caption(Cyrillic))
        assertEquals("United States", springfield.caption(English))
        assertEquals("a region in Latin letters is left off a Mongolian name", "Япон",
            Place("Kyoto", "Киото", lat = 35.0, lon = 135.75, region = "Kyoto Prefecture", country = "JP").caption(Cyrillic))
    }

    @Test fun citiesSavedInRussianAreRenamed() {
        val saved = Place("Нью-Йорк", lat = 40.71427, lon = -74.00597, region = "Нью-Йорк, США", country = "US").withMongolianName()
        assertEquals("New York City", saved.nameEn)
        assertEquals("Нью-Йорк" to "АНУ", saved.searchName(Cyrillic) to saved.caption(Cyrillic))
        val seoul = Place("Сеул", lat = 37.566, lon = 126.9784, region = "Сеул, Республика Корея", country = "KR").withMongolianName()
        assertEquals("Сөүл" to "Өмнөд Солонгос", seoul.searchName(Cyrillic) to seoul.caption(Cyrillic))
        assertEquals("the saved weather is filed under it", "37.566,126.978", seoul.id)
        val english = Place("Springfield", lat = 39.8, lon = -89.64, region = "Illinois, United States", country = "US").withMongolianName()
        assertEquals("Illinois, United States", english.caption(English))
        assertEquals("nothing left to do", english, english.withMongolianName())
        assertEquals(Places.ULAANBAATAR, Places.ULAANBAATAR.withMongolianName())
    }

    private class Geocoder(private val answers: Map<String, String>) : Http() {
        val asked = mutableListOf<String>()
        override suspend fun get(url: String): String {
            asked += url.substringAfter("/v1/")
            return answers.entries.firstOrNull { it.key in url }?.value ?: "{}"
        }
    }

    @Test fun russianOnlyFindsTheCity() = runBlocking {
        val geocoder = Geocoder(
            mapOf(
                "language=ru" to """{"results":[{"id":7,"name":"Сан-Марко","latitude":1.0,"longitude":2.0,"country":"США","country_code":"US","admin1":"Техас"}]}""",
                "get?id=7&language=mn" to """{"id":7,"name":"San Marcos","latitude":1.0,"longitude":2.0,"country":"АНУ","country_code":"US","admin1":"Техас"}""",
            ),
        )
        val place = OpenMeteoSource(geocoder).search("Сан-Марко", AppLang.CYRILLIC).single()
        assertEquals("San Marcos" to "Техас, АНУ", place.searchName(Cyrillic) to place.caption(Cyrillic))
        assertNull(place.nameCyrl)
    }

    @Test fun latinQueriesNeverAskInRussian() = runBlocking {
        val geocoder = Geocoder(mapOf("search" to """{"results":[{"id":1850147,"name":"Tokyo","latitude":35.69,"longitude":139.69,"country_code":"JP","admin1":"Токио"}]}"""))
        val tokyo = OpenMeteoSource(geocoder).search("tokyo", AppLang.CYRILLIC).single()
        assertEquals("the app's own name fills the geocoder's gap", "Токио", tokyo.nameCyrl)
        assertEquals("Tokyo", tokyo.nameEn)
        assertEquals("Япон", tokyo.caption(Cyrillic))
        OpenMeteoSource(geocoder).search("tokyo", AppLang.ENGLISH)
        assertTrue(geocoder.asked.toString(), geocoder.asked.none { "language=ru" in it })
    }
}
