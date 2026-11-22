package org.mnweather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Test
import org.mnweather.source.FetchException
import org.mnweather.source.Http
import java.net.ServerSocket
import kotlin.concurrent.thread

/**
 * Cancelling a refresh (say, because another city was picked) must stop its download,
 * not leave it waiting on the network until the 20-second read timeout.
 */
class CancelTest {
    @Test
    fun cancellingStopsTheDownload() = runBlocking {
        ServerSocket(0).use { server ->
            // Accepts the connection, then never answers.
            thread(isDaemon = true) { runCatching { server.accept() } }
            val job = launch(Dispatchers.Default) {
                try {
                    Http().get("http://127.0.0.1:${server.localPort}/")
                } catch (_: FetchException) {
                }
            }
            delay(300)
            // Fails if the download ignores cancellation and keeps waiting.
            withTimeout(3_000) { job.cancelAndJoin() }
        }
    }
}
