package org.mnweather.ui.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import org.mnweather.data.DesignStyle
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import org.mnweather.data.AppTheme

private val FallbackDark = darkColorScheme(
    primary = Color(0xFFA8C7FF),
    onPrimary = Color(0xFF002F67),
    primaryContainer = Color(0xFF004591),
    onPrimaryContainer = Color(0xFFD6E3FF),
)

private val FallbackLight = lightColorScheme(
    primary = Color(0xFF2A5EA8),
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF001B3F),
)

/** True black everywhere OLED pixels can be off, with slightly lifted cards. */
private fun ColorScheme.toOled() = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0B0B0D),
    surfaceContainer = Color(0xFF111114),
    surfaceContainerHigh = Color(0xFF18181C),
    surfaceContainerHighest = Color(0xFF202025),
)

@Composable
fun MnWeatherTheme(theme: AppTheme, design: DesignStyle, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    // Material You's palette from the wallpaper on Android 12 and later; a plain blue before that.
    val darkAccent = if (dynamic) dynamicDarkColorScheme(context) else FallbackDark
    val scheme = when (design) {
        DesignStyle.LINEAR -> linearColors(darkAccent)
        DesignStyle.CARDBOARD -> CardboardColors
        DesignStyle.RETRO -> retroColors(theme)
        DesignStyle.MATERIAL3 -> when (theme) {
            AppTheme.OLED -> darkAccent.toOled()
            AppTheme.DARK -> darkAccent
            AppTheme.LIGHT -> if (dynamic) dynamicLightColorScheme(context) else FallbackLight
        }
    }
    CompositionLocalProvider(LocalDesign provides tokensFor(design)) {
        MaterialTheme(colorScheme = scheme, typography = typographyFor(design), content = content)
    }
}
