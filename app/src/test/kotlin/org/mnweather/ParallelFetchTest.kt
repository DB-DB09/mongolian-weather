package org.mnweather

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mnweather.data.Places
import org.mnweather.source.AccuWeatherSource
import org.mnweather.source.Http
import org.mnweather.source.LocationKeyCache
import java.util.concurrent.atomic.AtomicInteger

/** AccuWeather's three forecast requests should wait on the network together, not in turn. */
class ParallelFetchTest {
    private class SlowServer(private val millis: Long) : Http() {
        val inFlight = AtomicInteger()
        val mostAtOnce = AtomicInteger()

        override suspend fun get(url: String): String {
            mostAtOnce.accumulateAndGet(inFlight.incrementAndGet(), ::maxOf)
            delay(millis)
            inFlight.decrementAndGet()
            return when {
                "currentconditions" in url -> """[{"WeatherIcon":1,"IsDayTime":true,"Temperature":{"Metric":{"Value":-5.0}}}]"""
                "daily" in url -> """{"DailyForecasts":[]}"""
                else -> "[]"
            }
        }
    }

    private val cachedKey = object : LocationKeyCache {
        override fun get(placeId: String) = "28143|Asia/Ulaanbaatar"
        override fun put(placeId: String, key: String) = Unit
    }

    @Test
    fun accuRequestsRunTogether() = runBlocking {
        val server = SlowServer(millis = 400)
        val source = AccuWeatherSource(apiKey = { "key" }, locationKeys = cachedKey, http = server)
        val started = System.nanoTime()
        val weather = source.fetch(Places.ULAANBAATAR)
        val tookMillis = (System.nanoTime() - started) / 1_000_000
        assertEquals(-5.0, weather.current.tempC, 0.0)
        assertEquals(3, server.mostAtOnce.get())
        // One round trip of waiting (400 ms), not three (1200 ms).
        assertTrue("took $tookMillis ms", tookMillis < 900)
    }
}
