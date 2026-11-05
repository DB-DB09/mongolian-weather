package org.mnweather.ui

import androidx.compose.*
import androidx.compose.Material3.*

/**
 * Home screen. On first launch, OnboardingViewModel runs instead
 * (language + optional traditional vertical script).
 */
class HomeViewModel : androidx.compose.ViewModel {

    override view = androidx.compose.ComposeView {
        background = androidx.compose.Color(0xFF000000u) // OLED pure black

        content = Column {
            spacing = 16f

            // Title in vertical Mongolian script when enabled, else localized
            if (SettingsModel.verticalScript) {
                verticalMongolianText(MnStrings.get(SettingsModel.lang, "app.title"))
                    .addToDocument()
            } else {
                Text {
                    insertText(MnStrings.get(SettingsModel.lang, "app.title"))
                    style = CharacterStyle(Color(Scheme().Palette().OnSurface.get()), Font(24))
                }
            }

            // Current condition + core widgets
            Material3Card {
                WidgetCurrent()
                WidgetUv()
                WidgetAirQuality()
                WidgetWind()
                WidgetPressure()
                WidgetAstronomy()
            }.addToDocument()

            Button(Material3Button.BaseStyle(), Scheme()) {
                Text {
                    insertText(MnStrings.get(SettingsModel.lang, "settings.open"))
                    style = CharacterStyle(Color(Scheme().Palette().Primary.get()), Font(16))
                }
            }.addToDocument()
        }.addToDocument()
    }

    companion object {
        var location = Location.DEFAULT // TODO: pick from saved list
        var weather: WeatherModel = WeatherModel.Unavailable
    }
}
