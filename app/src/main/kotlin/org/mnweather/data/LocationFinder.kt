package org.mnweather.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Finds the device's approximate location and names it. Uses Android's own
 * LocationManager and Geocoder, so it needs no Google Play services and no key.
 * Approximate location is enough for weather and asks less of the user.
 */
class LocationFinder(private val context: Context) {

    fun hasPermission(): Boolean =
        context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    /** Whether location is switched on for the whole device (the quick-settings toggle). */
    fun isLocationOn(): Boolean {
        val manager = context.getSystemService(LocationManager::class.java) ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            manager.isLocationEnabled
        } else {
            listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
                .any { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
        }
    }

    /** Returns null when there's no permission, location is off, or nothing answers in time. */
    @SuppressLint("MissingPermission")
    suspend fun locate(): Location? {
        if (!hasPermission()) return null
        val manager = context.getSystemService(LocationManager::class.java) ?: return null
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            // Before Android 12, GPS needs precise location permission, and asking without it throws.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.GPS_PROVIDER)
        }.filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }

        // Age comes from the elapsed-time clock: a fix's wall-clock time can be wrong.
        fun ageMillis(l: Location) = (SystemClock.elapsedRealtimeNanos() - l.elapsedRealtimeNanos) / 1_000_000
        val lastKnown = providers
            .mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            .minByOrNull { ageMillis(it) }
        if (lastKnown != null && ageMillis(lastKnown) < RECENT_MILLIS) return lastKnown

        // Ask for a fresh fix, but within one overall time limit; an older fix beats none.
        return withTimeoutOrNull(TOTAL_TIMEOUT_MILLIS) {
            var fresh: Location? = null
            for (provider in providers) {
                fresh = withTimeoutOrNull(PROVIDER_TIMEOUT_MILLIS) {
                    // Permission can be revoked while the app is open; that counts as no fix.
                    try {
                        current(manager, provider)
                    } catch (_: SecurityException) {
                        null
                    } catch (_: IllegalArgumentException) {
                        null
                    }
                }
                if (fresh != null) break
            }
            fresh
        } ?: lastKnown
    }

    @SuppressLint("MissingPermission")
    private suspend fun current(manager: LocationManager, provider: String): Location? =
        suspendCancellableCoroutine { cont ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val signal = CancellationSignal()
                manager.getCurrentLocation(provider, signal, context.mainExecutor) { cont.resume(it) }
                cont.invokeOnCancellation { signal.cancel() }
            } else {
                // Android 10 and older: every listener method must be implemented there.
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (cont.isActive) cont.resume(location)
                    }

                    @Deprecated("Required before Android 11")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

                    override fun onProviderEnabled(provider: String) = Unit

                    override fun onProviderDisabled(provider: String) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                cont.invokeOnCancellation { manager.removeUpdates(listener) }
            }
        }

    /**
     * A built-in city when one is close, since those have proper Mongolian names.
     * Otherwise the device's geocoder, and failing that, the coordinates.
     */
    suspend fun placeFor(lat: Double, lon: Double): Place {
        val known = withContext(Dispatchers.Default) {
            Places.nearest(lat, lon, NEAREST_CITY_KM) ?: WorldCities.nearestInMongolia(lat, lon, NEAREST_CITY_KM)
        }
        if (known != null) return known.copy(lat = lat, lon = lon)
        // Both names at once: each lookup can take a network round trip.
        val (english, mongolian) = coroutineScope {
            val en = async { geocode(lat, lon, Locale.ENGLISH) }
            val mn = async { geocode(lat, lon, Locale.forLanguageTag("mn")) }
            en.await() to mn.await()
        }
        return Place(
            nameEn = english?.label() ?: coordinateLabel(lat, lon),
            nameCyrl = mongolian?.label()?.takeIf { it.hasCyrillic() },
            lat = lat,
            lon = lon,
            region = english?.adminArea,
            country = english?.countryCode,
            regionCyrl = mongolian?.adminArea?.takeIf { it.hasCyrillic() },
        )
    }

    private fun Address.label(): String? = locality ?: subAdminArea ?: adminArea ?: featureName

    private suspend fun geocode(lat: Double, lon: Double, locale: Locale): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, locale)
        return withTimeoutOrNull(GEOCODE_TIMEOUT_MILLIS) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(null)
                        }
                    })
                }
            } else {
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    runCatching { geocoder.getFromLocation(lat, lon, 1)?.firstOrNull() }.getOrNull()
                }
            }
        }
    }

    private companion object {
        const val RECENT_MILLIS = 10 * 60 * 1000L
        const val PROVIDER_TIMEOUT_MILLIS = 6_000L
        const val TOTAL_TIMEOUT_MILLIS = 12_000L
        const val GEOCODE_TIMEOUT_MILLIS = 8_000L
        const val NEAREST_CITY_KM = 25.0
    }
}
