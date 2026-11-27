package org.mnweather.source

import android.util.Log
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.mnweather.data.Place
import org.mnweather.data.WeatherData
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resumeWithException

interface WeatherSource {
    suspend fun fetch(place: Place): WeatherData
}

enum class FetchError { NETWORK, NO_KEY, BAD_KEY, QUOTA, SERVER, BAD_DATA }

class FetchException(val kind: FetchError) : Exception(kind.name)

interface LocationKeyCache {
    fun get(placeId: String): String?
    fun put(placeId: String, key: String)
}

internal val sourceJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

/**
 * Plain GET that converts failures to [FetchError], so URLs and keys never reach the UI.
 * Open so tests can stand in a fake server.
 */
open class Http(private val client: OkHttpClient = sharedClient) {
    open suspend fun get(url: String): String {
        val request = try {
            Request.Builder().url(url).build()
        } catch (_: IllegalArgumentException) {
            throw FetchException(FetchError.SERVER)
        }
        return call(request)
    }

    /** Runs [request], turning failures into [FetchError]s. */
    protected suspend fun call(request: Request): String {
        val call = client.newCall(request)
        // Asynchronous, so cancelling the coroutine (another city picked, screen left)
        // cancels the request itself instead of leaving a thread waiting on the network.
        return suspendCancellableCoroutine { cont ->
            cont.invokeOnCancellation { call.cancel() }
            call.enqueue(
                object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        logFailure(call, e)
                        cont.resumeWithException(FetchException(FetchError.NETWORK))
                    }

                    override fun onResponse(call: Call, response: Response) {
                        val result = try {
                            response.use { r ->
                                when {
                                    r.isSuccessful -> Result.success(r.body.string())
                                    r.code == 401 || r.code == 403 -> Result.failure(FetchException(FetchError.BAD_KEY))
                                    // AccuWeather answers 503 when a key's daily quota is used up.
                                    r.code == 429 || r.code == 503 -> Result.failure(FetchException(FetchError.QUOTA))
                                    else -> Result.failure(FetchException(FetchError.SERVER))
                                }
                            }
                        } catch (e: IOException) {
                            logFailure(call, e)
                            Result.failure(FetchException(FetchError.NETWORK))
                        }
                        cont.resumeWith(result)
                    }
                },
            )
        }
    }

    /** Host and exception only: the path and query can hold an API key. */
    private fun logFailure(call: Call, e: IOException) {
        Log.w("MnWeather", "${call.request().url.host}: ${e.javaClass.name}: ${e.message}")
    }

    companion object {
        /** One client for every source, so they share connections and threads. */
        val sharedClient: OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }
}
