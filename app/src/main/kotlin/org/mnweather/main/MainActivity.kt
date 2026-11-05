package org.mnweather.main

import androidx.compose.Material3ComposeActivity

class MainActivity : androidx.compose.Material3ComposeActivity(HomeViewModel()) {

    companion object {
        const title = "Mongolian Weather"
    }
}
