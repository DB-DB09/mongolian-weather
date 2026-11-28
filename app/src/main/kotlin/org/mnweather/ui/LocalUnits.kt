package org.mnweather.ui

import org.mnweather.data.PrecipUnit
import org.mnweather.data.DistanceUnit
import org.mnweather.data.PressureUnit
import kotlin.math.roundToInt
import org.mnweather.i18n.Strings
import org.mnweather.data.WindUnit
import androidx.compose.runtime.staticCompositionLocalOf
import org.mnweather.data.Units

/** The chosen display units, provided at the top of the app like the strings. */
val LocalUnits = staticCompositionLocalOf { Units() }

/** The wind unit's short label in the current language. */
fun WindUnit.label(s: Strings): String = when (this) {
    WindUnit.MS -> s.windUnit
    WindUnit.KMH -> s.windKmh
    WindUnit.MPH -> s.windMph
    WindUnit.KNOTS -> s.windKnots
}

/** The pressure unit's short label in the current language. */
fun PressureUnit.label(s: Strings): String = when (this) {
    PressureUnit.HPA -> s.pressureUnit
    PressureUnit.MMHG -> s.pressureMmHg
    PressureUnit.INHG -> s.pressureInHg
}

fun DistanceUnit.label(s: Strings): String = if (this == DistanceUnit.KM) s.kmUnit else s.miUnit

fun PrecipUnit.label(s: Strings): String = if (this == PrecipUnit.MM) s.mmUnit else s.inUnit

/** A visibility (stored in km) as "12 km" or "0.4 mi". */
fun Units.distanceText(km: Double, s: Strings): String = "${distanceNumber(km)} ${distance.label(s)}"

/** A precipitation amount (stored in mm) as "0.8 mm" or "0.03 in". */
fun Units.precipText(mm: Double, s: Strings): String = "${precipNumber(mm)} ${precip.label(s)}"

/** A wind speed (stored in m/s) as "12 km/h". */
fun Units.windText(ms: Double, s: Strings): String = "${wind(ms).roundToInt()} ${wind.label(s)}"
