package org.mnweather.ui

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

/** A wind speed (stored in m/s) as "12 km/h". */
fun Units.windText(ms: Double, s: Strings): String = "${wind(ms).roundToInt()} ${wind.label(s)}"
