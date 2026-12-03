package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.Condition
import org.mnweather.i18n.Cyrillic
import org.mnweather.i18n.English
import org.mnweather.i18n.Traditional
import org.mnweather.i18n.aqiLevel
import org.mnweather.i18n.compassIndex
import org.mnweather.i18n.uvLevel

class StringsTest {
    private val all = listOf(Cyrillic, Traditional, English)

    @Test fun everyLanguageIsComplete() {
        all.forEach { s ->
            assertEquals(Condition.entries.toSet(), s.conditions.keys)
            assertEquals(7, s.weekdays.size)
            assertEquals(5, s.uvLevels.size)
            assertEquals(6, s.aqiLevels.size)
            assertEquals(8, s.compass.size)
            assertEquals(s.aqiLevels.size, s.aqiAdvice.size)
            assertEquals(s.uvLevels.size, s.uvAdvice.size)
            assertEquals(6, s.pollutantNames.size)
            assertEquals(4, s.pmDepthZones.size)
        }
    }

    @Test fun onlyTraditionalIsVertical() {
        assertTrue(Traditional.vertical)
        assertFalse(Cyrillic.vertical)
        assertFalse(English.vertical)
    }

    @Test fun traditionalDoesNotFallBackToCyrillic() {
        val cyrillic = Regex("\\p{IsCyrillic}")
        val text = with(Traditional) {
            listOf(appName, settings, search, today, hourly, daily, feelsLike, windUnit, pressureUnit) +
                conditions.values + weekdays + uvLevels + aqiLevels + compass + aqiAdvice + uvAdvice
        }
        text.forEach { assertFalse("Cyrillic in: $it", cyrillic.containsMatchIn(it)) }
    }

    /** Traditional is a copy() of Cyrillic, so a forgotten field would silently stay Cyrillic. */
    @Test fun everyTraditionalStringIsTranslated() {
        val cyrillic = Regex("\\p{IsCyrillic}")
        val fields = Traditional::class.java.declaredFields.filter { it.type == String::class.java }
        assertTrue(fields.size > 50)
        fields.forEach { f ->
            f.isAccessible = true
            val value = f.get(Traditional) as String
            assertFalse("${f.name} is still Cyrillic: $value", cyrillic.containsMatchIn(value))
        }
    }

    @Test fun levels() {
        assertEquals(0, uvLevel(2.9))
        assertEquals(4, uvLevel(11.0))
        assertEquals(1, aqiLevel(94))
        assertEquals(5, aqiLevel(301))
    }

    @Test fun compassWrapsAround() {
        assertEquals(0, compassIndex(0.0))
        assertEquals(0, compassIndex(359.0))
        assertEquals(1, compassIndex(45.0))
        assertEquals(7, compassIndex(315.0))
        assertEquals(0, compassIndex(-10.0))
    }
}
