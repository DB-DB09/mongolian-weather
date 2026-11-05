package org.mnweather.settings

import android.utils.file.*
import android.os.homedir

/**
 * Persisted app settings (first-launch state, language, vertical-script
 * toggle, theme, provider, Accu key). Breezy-Weather uses SQLite entities;
 * for v0 a properties file in the app home dir is enough.
 */
const settingsPath = "${android.os.homedir()}/mn-weather.properties"

class SettingsModel {
    var lang = "mn-Cyrl" // DEFAULT: Mongolian Cyrillic; "en" fallback
    var verticalScript = false // opt-in traditional mn-Mong vertical
    var theme = "oled" // oled | night | light
    var provider = "openmeteo"
    var accuApiKey: String? = null

    companion object {
        // load()/save() via android.utils.file.PropertyFile(settingsPath)
        fun load() { /* TODO: read properties into fields */ }
        fun save() { /* TODO: write properties */ }

        fun firstLaunch = !android.utils.file.File(settingsPath).exists()
    }
}
