package org.mnweather

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mnweather.data.AirQuality
import org.mnweather.data.AirSourceId
import org.mnweather.data.Aqi
import org.mnweather.data.Places
import org.mnweather.data.WeatherRepository
import org.mnweather.source.FetchError
import org.mnweather.source.FetchException
import org.mnweather.source.NamemSource

class AirSourceTest {
    @Test
    fun usAqiFromParticles() {
        // EPA breakpoints: PM2.5 9.0 and 35.4 µg/m³ are the tops of "good" and "moderate".
        assertEquals(50, Aqi.usFromPm25(9.0))
        assertEquals(100, Aqi.usFromPm25(35.4))
        assertEquals(200, Aqi.usFromPm25(125.4))
        assertEquals(50, Aqi.usFromPm10(54.0))
        // The worse of the two counts.
        assertEquals(Aqi.usFromPm25(60.0), Aqi.usFrom(pm25 = 60.0, pm10 = 40.0))
        assertNull(Aqi.usFrom(null, null))
    }

    @Test
    fun mongolianIndexBackToConcentration() {
        // agaar.mn breakpoints: index 50 is 35 µg/m³ of PM2.5, index 100 is 50, index 200 is 150.
        assertEquals(35.0, Aqi.pm25FromMongolian(50.0)!!, 1e-9)
        assertEquals(42.5, Aqi.pm25FromMongolian(75.0)!!, 1e-9)
        assertEquals(150.0, Aqi.pm25FromMongolian(200.0)!!, 1e-9)
        assertEquals(100.0, Aqi.pm10FromMongolian(100.0)!!, 1e-9)
        assertNull(Aqi.pm25FromMongolian(-1.0))
    }

    // Shaped like Breezy Weather's NamemAirQualityResult; NAMEM's service didn't answer while this was written.
    private val air = """{"data":[
        {"sid":1,"sta_name":"Far away","lat":49.49,"lon":105.92,"elementList":[{"id":"pm25","unit":"АЧИ","current":40}]},
        {"sid":2,"sta_name":"No particles","lat":47.92,"lon":106.92,"elementList":[{"id":"so2","unit":"АЧИ","current":30}]},
        {"sid":3,"sta_name":"Near","lat":47.93,"lon":106.90,"elementList":[
            {"id":"pm25","unit":"АЧИ","current":150},{"id":"pm10","unit":"АЧИ","current":80},
            {"id":"pm25","unit":"мкг/м3","current":999}]}]}"""

    @Test
    fun nearestStationWithParticlesIsUsed() {
        val a = NamemSource.parseAir(air, Places.ULAANBAATAR)!!
        // Index 150 of PM2.5 is halfway from 50 to 150 µg/m³; the concentration row (unit мкг/м3) is ignored.
        assertEquals(100.0, a.pm25!!, 1e-9)
        assertEquals(Aqi.usFrom(100.0, a.pm10), a.usAqi)
        assertEquals(AirSourceId.NAMEM.id, a.sourceId)
        assertNull(a.standInFor)
    }

    @Test
    fun noStationNearby() {
        val khovd = Places.mongolia.first { it.nameEn == "Khovd" }
        assertNull(NamemSource.parseAir(air, khovd))
    }

    private val model = AirQuality(usAqi = 120, pm25 = 44.0)
    private val measured = AirQuality(usAqi = 180, pm25 = 110.0, sourceId = AirSourceId.NAMEM.id)

    @Test
    fun openMeteoChosen() = runBlocking {
        val a = WeatherRepository.pickAir(AirSourceId.OPEN_METEO, { model }, { error("NAMEM shouldn't be asked") })
        assertEquals(model, a)
    }

    @Test
    fun namemAnswers() = runBlocking {
        assertEquals(measured, WeatherRepository.pickAir(AirSourceId.NAMEM, { model }, { measured }))
    }

    @Test
    fun namemFailsOrHasNoStation() = runBlocking {
        val failed = WeatherRepository.pickAir(AirSourceId.NAMEM, { model }, { throw FetchException(FetchError.NETWORK) })
        assertEquals(AirSourceId.OPEN_METEO.id, failed!!.sourceId)
        assertEquals(AirSourceId.NAMEM.id, failed.standInFor)
        val none = WeatherRepository.pickAir(AirSourceId.NAMEM, { model }, { null })
        assertEquals(AirSourceId.NAMEM.id, none!!.standInFor)
    }

    @Test
    fun namemHangs() = runBlocking {
        val started = System.nanoTime()
        val a = WeatherRepository.pickAir(AirSourceId.NAMEM, { model }, { delay(60_000); measured }, waitMillis = 200)
        val ms = (System.nanoTime() - started) / 1_000_000
        assertEquals(AirSourceId.NAMEM.id, a!!.standInFor)
        // Gave up at the wait, not after the minute NAMEM would have taken.
        assert(ms < 5_000) { "took $ms ms" }
    }

    @Test
    fun agaarFailsAndIsNamed() = runBlocking {
        val a = WeatherRepository.pickAir(AirSourceId.AGAAR, { model }, { throw FetchException(FetchError.NETWORK) })!!
        assertEquals(AirSourceId.OPEN_METEO.id, a.sourceId)
        assertEquals(AirSourceId.AGAAR.id, a.standInFor)
        assertNull("the US scale again", a.agaarIndex)
    }
}
