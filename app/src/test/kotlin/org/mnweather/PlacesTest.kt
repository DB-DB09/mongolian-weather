package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.Place
import org.mnweather.data.Places
import org.mnweather.data.countryName
import org.mnweather.data.searchName
import org.mnweather.i18n.Cyrillic
import org.mnweather.i18n.English
import org.mnweather.i18n.Traditional

class PlacesTest {
    /** Rough country boxes: a city outside its box means a typo in the coordinates. */
    private val boxes = mapOf(
        "MN" to (41.0..52.5 to 87.0..120.5),
        "CN" to (18.0..54.0 to 73.0..135.5),
        "RU" to (41.0..82.0 to 19.0..180.0),
        "KZ" to (40.5..55.5 to 46.5..87.5),
    )

    @Test fun everyCityIsInsideItsCountry() {
        Places.byCountry.forEach { (code, places) ->
            val (lat, lon) = boxes.getValue(code)
            places.forEach {
                assertEquals(code, it.country)
                assertTrue("${it.nameEn} ${it.lat},${it.lon}", it.lat in lat && it.lon in lon)
            }
        }
    }

    @Test fun noDuplicates() {
        val ids = Places.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test fun cyrillicSearchFindsNeighbours() {
        assertEquals("Beijing", Places.searchBuiltIn("Бээж").single().nameEn)
        assertEquals("Hohhot", Places.searchBuiltIn("Хөх хот").single().nameEn)
        assertEquals("Moscow", Places.searchBuiltIn("москва").single().nameEn)
        assertEquals("Ulan-Ude", Places.searchBuiltIn("Улаан-Үд").single().nameEn)
        assertEquals("Almaty", Places.searchBuiltIn("Алматы").single().nameEn)
        assertEquals("Oskemen", Places.searchBuiltIn("Өскемен").single().nameEn)
    }

    @Test fun searchNamesFollowTheScript() {
        // Built-in cities keep their Mongolian names; a geocoded place carries only the name
        // the geocoder returned, and traditional script never falls back to Cyrillic.
        assertEquals("Улаанбаатар", Places.ULAANBAATAR.searchName(Cyrillic))
        assertEquals("ᠤᠯᠠᠭᠠᠨᠪᠠᠭᠠᠲᠤᠷ", Places.ULAANBAATAR.searchName(Traditional))
        assertEquals("Ulaanbaatar", Places.ULAANBAATAR.searchName(English))
        val tokyo = Place("Токио", null, null, 35.68, 139.69, country = "JP")
        assertEquals("Токио", tokyo.searchName(Cyrillic))
        assertNull(tokyo.countryName(Cyrillic))
        val tongliao = Places.china.single { it.nameEn == "Tongliao" }
        assertEquals("Tongliao", tongliao.searchName(Traditional))
    }

    @Test fun countryNamesUseTheAppsOwnWords() {
        assertEquals("Монгол", Places.ULAANBAATAR.countryName(Cyrillic))
        assertEquals("Хятад", Places.china[0].countryName(Cyrillic))
        assertEquals("Орос", Places.russia[0].countryName(Cyrillic))
        assertEquals("Казахстан", Places.kazakhstan[0].countryName(Cyrillic))
        assertEquals("Mongolia", Places.ULAANBAATAR.countryName(English))
    }
}
