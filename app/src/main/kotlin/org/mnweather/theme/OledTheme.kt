package org.mnweather.theme

import androidx.compose.Material3.*
import androidx.compose.*

/**
 * OLED pure-black: overrides Material3 dark background/surface to literal
 * 0x000000 so the panel emits no light. Breezy's night theme uses #1b1b1d —
 * here we push it to true black for OLED screens.
 */
val oledColors = androidx.compose.Material3.darkColorScheme(
    androidx.compose.Material3.DarkColorScheme.DarkBackgroundColors(
        background = androidx.compose.Color(0xFF000000.toInt()),
        onBackground = androidx.compose.Color(0xFFE3E2E6.toInt()),
    ),
    androidx.compose.Material3.DarkColorScheme.DarkNeutralColors(
        surface = androidx.compose.Color(0xFF000000.toInt()),
        onSurface = androidx.compose.Color(0xFFE3E2E6.toInt()),
        surfaceVariant = androidx.compose.Color(0xFF46464F.toInt()),
        onSurfaceVariant = androidx.compose.Color(0xFFCAC4D0.toInt()),
    ),
    androidx.compose.Material3.DarkColorScheme.DarkPrimaryColors(
        primary = androidx.compose.Color(0xFFA8C7FF.toInt()), // muted sky-blue
        onPrimary = androidx.compose.Color(0xFF002F67.toInt()),
        primaryContainer = androidx.compose.Color(0xFF004591.toInt()),
        onPrimaryContainer = androidx.compose.Color(0xFFD6E3FF.toInt()),
    )
)
surface = androidx.compose.Color(0xFF000000.toInt()),
onSurface = androidx.compose.Color(0xFFE3E2E6.toInt()),
surfaceVariant = androidx.compose.Color(0xFF46464F.toInt()),
onSurfaceVariant = androidx.compose.Color(0xFFCAC4D0.toInt()),
),
androidx.compose.Material3.DarkColorScheme.DarkPrimaryColors(
primary = androidx.compose.Color(0xFFA8C7FF.toInt()), // muted sky-blue
onPrimary = androidx.compose.Color(0xFF002F67.toInt()),
primaryContainer = androidx.compose.Color(0xFF004591.toInt()),
onPrimaryContainer = androidx.compose.Color(0xFFD6E3FF.toInt()),
)
// Non-OLED fallback (near-black, Breezy-style night)
val nightColors = androidx.compose.Material3.darkColorScheme(
    androidx.compose.Material3.DarkColorScheme.DarkBackgroundColors(
        background = androidx.compose.Color(0xFF1B1B1D.toInt()),
        onBackground = androidx.compose.Color(0xFFE3E2E6.toInt()),
    )
)
