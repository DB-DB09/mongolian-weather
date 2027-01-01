package org.mnweather

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.agaarLevel
import org.mnweather.i18n.Cyrillic
import org.mnweather.i18n.English
import org.mnweather.i18n.Traditional
import org.mnweather.source.AgaarHttp
import org.mnweather.source.AgaarSource
import org.mnweather.source.FetchError
import org.mnweather.source.FetchException
import java.time.Instant

class AgaarTest {
    private fun station(name: String, value: String, district: String, time: String = "2027-01-01 19", lat: Double = 47.9, lon: Double = 106.9) =
        """{"DATA_TIME":"$time","STATION_CODE":"1","STATION_NAME":"$name","VALUE":"$value","GRADE":"1","DISTRICT_NUM":"$district","DM_X":$lon,"DM_Y":$lat,"WEB_MAP_ONE_LVL_XCRD":null}"""

    private fun reply(vararg stations: String) = """{"errorCode":"","list":[${stations.joinToString(",")}]}"""

    /** 19:30 in Ulaanbaatar. */
    private val now = Instant.parse("2027-01-01T11:30:00Z").toEpochMilli()

    @Test fun readsStationsAndLeavesOutSilentOnes() {
        val report = AgaarSource.parse(
            reply(
                station("Aлтай-01", "65", "48", lat = 46.37, lon = 96.26),
                station("Эрдэнэт уурхай", "-", "35"),
                station("Налайх", "17", "11", time = "2026-12-20 03"),
            ),
            now,
        )
        val altai = report.stations.single()
        assertEquals(65, altai.index)
        assertEquals(46.37, altai.lat, 0.0)
        assertFalse("a Latin A was in the name", altai.name.any { it in 'A'..'Z' })
        assertEquals(Instant.parse("2027-01-01T11:00:00Z").epochSecond, report.atSec)
    }

    @Test fun theCapitalIsItsStationsAverage() {
        val report = AgaarSource.parse(
            reply(station("Шархад", "40", "11"), station("Амгалан-3", "60", "11"), station("Ховд-01", "69", "43", lat = 48.1, lon = 91.4)),
            now,
        )
        assertEquals(2, report.inUlaanbaatar.size)
        assertEquals(listOf(50, 69), report.byDistrict().map { it.index })
    }

    @Test fun nothingUsableIsAnError() {
        for (body in listOf("<html>", """{"list":[]}""", reply(station("x", "-", "11")))) {
            try {
                AgaarSource.parse(body, now)
                throw AssertionError("expected failure: $body")
            } catch (e: FetchException) {
                assertEquals(FetchError.BAD_DATA, e.kind)
            }
        }
    }

    @Test fun levelsFollowAgaar() {
        // As its site graded these values.
        assertEquals(listOf(0, 0, 1, 1, 2, 2), listOf(19, 50, 53, 78, 101, 169).map(::agaarLevel))
        assertEquals(listOf(3, 4, 5), listOf(201, 400, 501).map(::agaarLevel))
        listOf(Cyrillic, Traditional, English).forEach { assertEquals(6, it.agaarLevels.size) }
        assertTrue(Traditional.agaarLevels.none { text -> text.any { it in 'А'..'я' } })
    }

    @Test fun asksForTheCombinedIndex() = runBlocking {
        val http = object : AgaarHttp() {
            override suspend fun postForm(url: String, fields: Map<String, String>): String {
                assertEquals("https://agaar.gov.mn/web/mRealAirInfoAjax", url)
                assertEquals(mapOf("itemCode" to "KHAI"), fields)
                throw FetchException(FetchError.NETWORK)
            }
        }
        try {
            AgaarSource(http).fetch()
            throw AssertionError("expected failure")
        } catch (e: FetchException) {
            assertEquals(FetchError.NETWORK, e.kind)
        }
    }
}
