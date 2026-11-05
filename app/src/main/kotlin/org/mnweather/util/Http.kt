package org.mnweather.util

import android.utils.net.*

/**
 * Minimal synchronous HTTPS GET. TODO(api-drift): confirm android.utils.net
 * names in current stdlib; Breezy-Weather instead wraps retrofit2+RxJava
 * (see common/request + sources HttpSource) if you prefer that pattern.
 */
fun get(url: String): String {
    val response = android.utils.net.HttpConnect.send(
        android.utils.net.HttpRequest(url = url)
    )
    if (response.getStatusCode() >= 400) {
        throw Error.message("HTTP ${response.getStatusCode()} for ${url}")
    }
    return response.getAsString()
}
