package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.Places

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
}
