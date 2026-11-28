# v0.22.2.1-fahrenheit

Version 0.22.2.1 (versionCode 41). Date: 2026-11-28.
Feature 0.22.2, units: step 1 of 5.

## What changed
- New **Units** section in Settings, starting with **Temperature: Celsius (°C) or Fahrenheit (°F)**.
- All data stays in °C internally (sources, cache, the weather pictures' temperature bands); the
  conversion happens only when a number is shown, through one formatter (data/Units.kt, provided to
  the screens as LocalUnits). Charts and bars are unchanged because °F is a linear rescaling.
- Converted everywhere a temperature is shown: home (now, feels like, high/low, hourly, daily), the
  week page's chart and day details, the dew point, setup's theme preview, and all three widgets. Changing
  the unit redraws the widgets at once and fetches nothing.
- The weather guide stays in °C, text and pictures alike: its figures come from °C sources
  (Environment Canada's frostbite chart and so on), and converting dozens of sentences risks errors. In °F
  mode, pages that quote temperatures start with "Temperatures on this page are in °C."
- New strings: units, temperature, celsius, fahrenheit, guideInCelsius (traditional-script texts are drafts).

## Checks
- 70 unit tests pass (1 new: UnitsTest, including −40° where the scales meet).
- Emulator in °F (screenshots/fahrenheit.png): home 17° (about −8 °C), the week page, and all three widgets. The
  setting is in screenshots/units-setting.png.
- Found on the emulator and fixed before saving: the frostbite chart had been converted to °F while the text
  under it and the page note were in °C. The guide's pictures now stay in °C too (screenshots/guide-f2.png).
