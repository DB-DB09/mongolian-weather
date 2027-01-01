package org.mnweather

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.AirQuality
import org.mnweather.data.AirSourceId
import org.mnweather.data.Place
import org.mnweather.data.Places
import org.mnweather.data.agaarLevel
import org.mnweather.i18n.Cyrillic
import org.mnweather.i18n.English
import org.mnweather.i18n.Traditional
import org.mnweather.source.AgaarHttp
import org.mnweather.source.AgaarSource
import org.mnweather.source.FetchError
import org.mnweather.source.FetchException
import org.mnweather.ui.AirScale
import org.mnweather.ui.index
import org.mnweather.ui.level
import org.mnweather.ui.scale
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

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

    private fun sourceAnswering(answers: Map<String, String>) = AgaarSource(object : AgaarHttp() {
        override suspend fun postForm(url: String, fields: Map<String, String>): String =
            answers[fields.getValue("itemCode")] ?: throw FetchException(FetchError.SERVER)
    })

    private val hourNow = LocalDateTime.now(ZoneId.of("Asia/Ulaanbaatar")).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH"))

    private fun city(name: String) = Places.mongolia.first { it.nameEn == name }

    @Test fun aCityGetsItsStationWithParticles() = runBlocking {
        fun list(khovd: String, far: String) = reply(station("Ховд-01", khovd, "43", hourNow, 48.0, 91.64), station("Сайншанд", far, "44", hourNow, 44.89, 110.1))
        val air = sourceAnswering(mapOf("KHAI" to list("93", "20"), "10008" to list("50", "10"), "10007" to list("93", "20"))).fetchAir(city("Khovd"))!!
        assertEquals(93, air.agaarIndex)
        assertEquals(35.0, air.pm25!!, 0.01)
        assertEquals(93.0, air.pm10!!, 0.01)
        assertEquals(99.0, air.usAqi.toDouble(), 1.0)
        assertEquals(AirSourceId.AGAAR.id, air.sourceId)
        // Particles that didn't arrive, and then no station within reach.
        val bare = sourceAnswering(mapOf("KHAI" to list("93", "20")))
        assertEquals(93, bare.fetchAir(city("Khovd"))!!.agaarIndex)
        assertNull(bare.fetchAir(city("Khovd"))!!.pm25)
        assertNull(bare.fetchAir(city("Choibalsan")))
    }

    @Test fun theCapitalsTileMatchesTheMap() {
        val report = AgaarSource.parse(reply(station("Шархад", "40", "11"), station("Амгалан-3", "60", "11", lat = 47.85, lon = 107.2)), now)
        assertEquals(50, report.indexAt(Places.ULAANBAATAR))
        assertEquals("elsewhere in the city, the nearest one", 60, report.indexAt(Place("here", lat = 47.85, lon = 107.21)))
    }

    @Test fun abroadOnlyTheModelIsAsked() {
        assertEquals(AirSourceId.OPEN_METEO, AirSourceId.AGAAR.at(Places.china.first()))
        assertEquals(AirSourceId.AGAAR, AirSourceId.AGAAR.at(Places.ULAANBAATAR))
    }

    @Test fun eachScaleHasItsOwnLevels() {
        val agaar = AgaarSource.airFrom(150, 150, null)
        assertEquals(AirScale.AGAAR, agaar.scale)
        assertEquals(150, agaar.index)
        assertEquals(2, agaar.level)
        val us = AirQuality(usAqi = 180)
        assertEquals(AirScale.US, us.scale)
        assertEquals(3, us.level)
        AirScale.entries.forEach { scale ->
            assertEquals(6, scale.ranges.size)
            assertTrue(scale.fraction(45) < scale.fraction(210))
            assertEquals(1f, scale.fraction(900), 0f)
        }
    }
}
