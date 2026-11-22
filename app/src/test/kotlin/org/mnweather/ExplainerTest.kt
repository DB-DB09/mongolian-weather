package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.AppLang
import org.mnweather.data.Sun
import org.mnweather.i18n.Topic
import org.mnweather.i18n.explainer
import org.mnweather.source.OpenMeteoSource
import org.mnweather.ui.detail.Detail
import java.time.LocalDate
import java.time.ZoneId

class ExplainerTest {
    @Test
    fun everyDetailPageHasAnExplainerInBothLanguages() {
        Detail.entries.forEach { d ->
            val topic = Topic.valueOf(d.name)
            for (lang in listOf(AppLang.CYRILLIC, AppLang.ENGLISH)) {
                val e = explainer(topic, lang)
                assertTrue("$topic $lang", e.sections.isNotEmpty() && e.sources.isNotBlank())
            }
            // Same structure in both languages, so neither is missing a section.
            assertEquals(
                explainer(topic, AppLang.ENGLISH).sections.map { it.body.size },
                explainer(topic, AppLang.CYRILLIC).sections.map { it.body.size },
            )
        }
        // Traditional script shows the Cyrillic text (see Explainers.kt).
        assertEquals(
            explainer(Topic.AIR, AppLang.CYRILLIC).sections.first().heading,
            explainer(Topic.AIR, AppLang.TRADITIONAL).sections.first().heading,
        )
    }

    @Test
    fun onlyTheAirPageShowsMasks() {
        Topic.entries.forEach { t ->
            val masks = explainer(t, AppLang.ENGLISH).sections.any { it.showMasks }
            assertEquals(t.name, t == Topic.AIR, masks)
        }
        val english = explainer(Topic.AIR, AppLang.ENGLISH).sections.joinToString { it.body.joinToString() }
        assertTrue(english.contains("N95") && english.contains("KN95") && english.contains("FFP2"))
    }

    /** The sunrise explainer says Ulaanbaatar's daylight runs from about 8 h 25 min to about 16 h. */
    @Test
    fun ulaanbaatarDaylightAtTheSolstices() {
        val zone = ZoneId.of("Asia/Ulaanbaatar")
        fun daylightMinutes(date: LocalDate): Long {
            val (rise, set) = Sun.riseAndSet(date.atStartOfDay(zone).toEpochSecond(), 47.9184, 106.9177)!!
            return (set - rise) / 60
        }
        val winter = daylightMinutes(LocalDate.of(2026, 12, 21))
        val summer = daylightMinutes(LocalDate.of(2026, 6, 21))
        assertTrue("winter $winter min", winter in 500L..510L) // 8 h 20 – 8 h 30
        assertTrue("summer $summer min", summer in 955L..965L) // 15 h 55 – 16 h 05
    }

    @Test
    fun openMeteoDailyExtras() {
        val w = OpenMeteoSource.parseForecast(
            """{"timezone":"Asia/Ulaanbaatar","current":{"temperature_2m":-14.6,"is_day":0},
                "daily":{"time":[1795276800],"temperature_2m_max":[-9.0],"temperature_2m_min":[-17.0],
                 "apparent_temperature_max":[-14.3],"apparent_temperature_min":[-21.0],
                 "precipitation_sum":[0.2],"wind_speed_10m_max":[4.23],"wind_direction_10m_dominant":[320]}}""",
            0,
        )
        val d = w.daily.single()
        assertEquals(-21.0, d.feelsMinC!!, 0.0)
        assertEquals(-14.3, d.feelsMaxC!!, 0.0)
        assertEquals(0.2, d.precipMm!!, 0.0)
        assertEquals(4.23, d.windMaxMs!!, 0.0)
        assertEquals(320.0, d.windFromDeg!!, 0.0)
        assertFalse(w.current.isDay)
    }
}
