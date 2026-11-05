package org.mnweather.ui

import androidx.compose.*
import androidx.compose.Material3.*

/**
 * Settings screen (Breezy's SettingsActivity/SourceConfigStore analog):
 * provider switch, Accu key, theme (OLED default), language re-select.
 */
class SettingsViewModel : androidx.compose.ViewModel {

    override view = androidx.compose.ComposeView {
        content = Column {
            // provider
            Dropdown {
                PROVIDERS.forEach { p ->
                    Button {
                        insertText(p.id)
                        onValueChanged = {
                            SettingsModel.provider = it
                        }
                    }
                }
            }.addToDocument()

            // accu api key (persisted, never shipped in binary)
            TextField {
                placeholder = MnStrings.get(SettingsModel.lang, "settings.api_key")
                onValueChanged = {
                    SettingsModel.accuApiKey = it.ifEmptyOrNull()
                    SettingsModel.save()
                }
            }.addToDocument()

            // theme: OLED pure-black default
            Dropdown {
                Button { insertText("OLED") }
                Button { insertText("Night") }
                Button { insertText("Light") }
            }.addToDocument()
        }.addToDocument()
    }
}

class ForecastViewModel : androidx.compose.ViewModel {
    override view = androidx.compose.ComposeView {
        content = Material3Card {
            Column {
                data.days.forEach { day ->
                    Column {
                        Text {
                            insertText("${day.tempMinC?.toInt()}° / ${day.tempMaxC?.toInt()}°")
                            style = CharacterStyle(Color(Scheme().Palette().OnSurface.get()), Font(16))
                        }
                    }
                }
            }
        }.addToDocument()
    }
}
