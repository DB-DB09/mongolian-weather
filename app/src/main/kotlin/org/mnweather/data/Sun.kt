package org.mnweather.data

import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Where the sun is, for sources that don't say (NAMEM gives no sunrise, sunset or
 * day/night). Uses the low-precision solar formulas from the Astronomical Almanac,
 * good to about a minute for sunrise and sunset at Mongolia's latitudes.
 */
object Sun {
    /** The sun's height above the horizon, in degrees, at [epochSec]. */
    fun elevation(epochSec: Long, lat: Double, lon: Double): Double {
        val n = epochSec / 86_400.0 + 2_440_587.5 - 2_451_545.0 // days since J2000.0
        val meanLongitude = (280.460 + 0.9856474 * n).mod(360.0)
        val meanAnomaly = Math.toRadians((357.528 + 0.9856003 * n).mod(360.0))
        val eclipticLongitude = Math.toRadians(
            meanLongitude + 1.915 * sin(meanAnomaly) + 0.020 * sin(2 * meanAnomaly),
        )
        val obliquity = Math.toRadians(23.439 - 0.0000004 * n)
        val declination = asin(sin(obliquity) * sin(eclipticLongitude))
        val rightAscension = atan2(cos(obliquity) * sin(eclipticLongitude), cos(eclipticLongitude))
        val siderealHours = (18.697374558 + 24.06570982441908 * n).mod(24.0)
        val hourAngle = Math.toRadians(siderealHours * 15 + lon) - rightAscension
        val latitude = Math.toRadians(lat)
        return Math.toDegrees(
            asin(sin(latitude) * sin(declination) + cos(latitude) * cos(declination) * cos(hourAngle)),
        )
    }

    /** The sun's upper edge is above the horizon, allowing for refraction. */
    fun isDay(epochSec: Long, lat: Double, lon: Double): Boolean = elevation(epochSec, lat, lon) > HORIZON

    /**
     * Sunrise and sunset during the 24 hours from [dayStartSec], or null when the sun
     * doesn't both rise and set that day (polar day or night).
     */
    fun riseAndSet(dayStartSec: Long, lat: Double, lon: Double): Pair<Long, Long>? {
        var rise: Long? = null
        var set: Long? = null
        var previous = dayStartSec
        var wasUp = isDay(previous, lat, lon)
        var t = dayStartSec + STEP
        while (t <= dayStartSec + 86_400) {
            val up = isDay(t, lat, lon)
            if (up != wasUp) {
                val crossing = refine(previous, t, lat, lon)
                if (up) rise = rise ?: crossing else set = set ?: crossing
            }
            previous = t
            wasUp = up
            t += STEP
        }
        return if (rise != null && set != null) rise to set else null
    }

    /** Narrows a horizon crossing between [a] and [b] down to the second. */
    private fun refine(a: Long, b: Long, lat: Double, lon: Double): Long {
        var lo = a
        var hi = b
        val upAtLo = isDay(lo, lat, lon)
        while (hi - lo > 1) {
            val mid = (lo + hi) / 2
            if (isDay(mid, lat, lon) == upAtLo) lo = mid else hi = mid
        }
        return hi
    }

    private const val HORIZON = -0.833
    private const val STEP = 600L
}
