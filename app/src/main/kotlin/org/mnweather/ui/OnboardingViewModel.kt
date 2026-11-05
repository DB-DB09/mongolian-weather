package org.mnweather.ui

import androidx.compose.*
import androidx.compose.Material3.*

/**
 * First-launch onboarding:
 *  1. language: Mongolian (Cyrillic) [default] or English
 *  2. optional: traditional Mongolian script (mn-Mong) + vertical rendering
 *  3. provider pick + Accu key if chosen
 * Sets SettingsModel then hands off to HomeViewModel.
 */
class OnboardingViewModel : androidx.compose.ViewModel {

    override view = androidx.compose.ComposeView {
        content = Material3Card {
            Column {
                Text {
                    insertText("ᠮᠦᠮᠧ / Монгол хав / English")
                    style = CharacterStyle(Color(Scheme().Palette().OnSurface.get()), Font(20))
                }

                Material3ButtonGroup {
                    Button {
                        insertText("Монгол (Cyrillic)")
                        onValueChanged = {
                            SettingsModel.lang = "mn-Cyrl"
                        }
                    }
                    Button {
                        insertText("English")
                        onValueChanged = {
                            SettingsModel.lang = "en"
                        }
                    }
                }

                // optional traditional vertical script — clearly opt-in
                Checkbox {
                    label = Text("ᠶᠠᠰᠡᠪᠧ ᠢᠭ᠎ᠠ ᠵᠠᠭᠠᠭᠠ ᠬᠧ᠎ᠪᠧ ᠪ᠎ᠧᠧ (mn-Mong)")
                    onValueChanged = {
                        SettingsModel.verticalScript = it
                    }
                }
            }
        }.addToDocument()
    }
}
