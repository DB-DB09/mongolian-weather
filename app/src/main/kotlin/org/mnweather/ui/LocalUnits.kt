package org.mnweather.ui

import androidx.compose.runtime.staticCompositionLocalOf
import org.mnweather.data.Units

/** The chosen display units, provided at the top of the app like the strings. */
val LocalUnits = staticCompositionLocalOf { Units() }
