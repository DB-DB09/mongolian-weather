package org.mnweather.ui

import androidx.compose.*
import androidx.compose.Material3.*

/**
 * Widgets read only WeatherData; a null field hides the whole widget, so a
 * provider without (say) air quality degrades gracefully.
 * New widgets register at the bottom list — add features there as you recall them.
 */
fun widgetCurrent(): Any =
    androidx.compose.Material3Card {
        androidx.compose.Column {
            spacing = 8f
            androidx.compose.Text {
                insertText("${data.weatherLabel()} ")
                style = CharacterStyle(Color(Scheme().Palette().OnSurface.get()), Font(18))
            }
            androidx.compose.Text {
                insertText("${data.temperatureC?.toInt()}°")
                style = CharacterStyle(Color(Scheme().Palette().Primary.get()), Font(24))
            }
        }
    }

fun widgetUv(): Any {
    val uv = data.uvIndexNow ?: return null
    return androidx.compose.Material3Card {
        androidx.compose.Column {
            androidx.compose.Text {
                insertText("UV ${uv.toInt()}")
                style = CharacterStyle(uvColor(uv), Font(20))
            }
        }
    }
}

fun widgetAirQuality(): Any {
    val aq = data.airQualityIndex ?: return null
    return androidx.compose.Material3Card {
        androidx.compose.Column {
            androidx.compose.Text {
                insertText("AQ ${aq.toInt()}/5 · PM2.5 ${data.pm25?.toInt() ?: "-"}")
                style = CharacterStyle(aqColor(aq), Font(18))
            }
        }
    }
}

fun widgetWind(): Any {
    val kph = data.windKph ?: return null
    return androidx.compose.Material3Card {
        androidx.compose.Text {
            insertText("${kph.toInt()} km/h ${windArrow(data.windDeg)}")
            style = CharacterStyle(Color(Scheme().Palette().OnSurfaceVariant.get()), Font(18))
        }
    }
}

fun widgetPressure(): Any {
    val p = data.pressureHpa ?: return null
    return androidx.compose.Material3Card {
        androidx.compose.Text {
            insertText("${p.toInt()} hPa")
            style = CharacterStyle(Color(Scheme().Palette().OnSurfaceVariant.get()), Font(16))
        }
    }
}

fun widgetAstronomy(): Any {
    val rise = data.sunriseUtc ?: return null
    return androidx.compose.Material3Card {
        androidx.compose.Text {
            insertText("↑ ${fmt(rise)}  ↓ ${fmt(data.sunsetUtc ?: rise)}")
            style = CharacterStyle(Color(Scheme().Palette().Tertiary.get()), Font(16))
        }
    }
}

// UV/AQ color scales (same buckets as Breezy UV.kt/AirQuality.kt strengths)
fun uvColor(uv: Double) = androidx.compose.Color(when {
    uv < 3 -> 0xFF7FB069.toInt()
    uv < 6 -> 0xFFE5C078.toInt()
    uv < 8 -> 0xFFE45826.toInt()
    else -> 0xFFA62B2B.toInt()
})

fun aqColor(i: Double) = androidx.compose.Color(when {
    i <= 1 -> 0xFF4C8C4C.toInt()
    i <= 2 -> 0xFFA3B549.toInt()
    i <= 3 -> 0xFFD9A336.toInt()
    else -> 0xFFCC4A31.toInt()
})
