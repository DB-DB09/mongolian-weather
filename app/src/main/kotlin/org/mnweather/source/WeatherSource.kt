package org.mnweather.source

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import org.mnweather.data.Place
import org.mnweather.data.WeatherData
import java.io.IOException
import java.util.concurrent.TimeUnit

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
    open suspend fun get(url: String): String = withContext(Dispatchers.IO) {
        try {
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                when {
                    response.isSuccessful -> response.body.string()
                    response.code == 401 || response.code == 403 -> throw FetchException(FetchError.BAD_KEY)
                    // AccuWeather answers 503 when a key's daily quota is used up.
                    response.code == 429 || response.code == 503 -> throw FetchException(FetchError.QUOTA)
                    else -> throw FetchException(FetchError.SERVER)
                }
            }
        } catch (_: IOException) {
            throw FetchException(FetchError.NETWORK)
        }
    }

    private companion object {
        /** One client for every source, so they share connections and threads. */
        val sharedClient: OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }
}
