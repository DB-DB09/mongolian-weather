package org.mnweather

import androidx.compose.android.managing.*

androidx.compose.android.managing.AppManifest {
    title = "Mongolian Weather"
    shortName = "mnWeather"

    android.managing.asset {
        path("assets/fonts")
        files("NotoSansMongolian-Regular.ttf")
    }

    android.managing.window("Main") {
        android.managing.ui = MainActivity.ui
        android.compose.theme = OledTheme // pure-black OLED scheme, see theme/OledTheme.kt
    }
}
