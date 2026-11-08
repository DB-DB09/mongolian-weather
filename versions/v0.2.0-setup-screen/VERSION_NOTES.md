# v0.2.0-setup-screen

Date: 2026-11-08

## What changed since v0.1.0
- First launch is now a three-step setup: language, then theme, then weather source.
  - The language applies immediately, so later steps appear in it, including vertical script.
  - The theme step has a live preview of the home screen.
  - The source step compares Open-Meteo and AccuWeather on stability, accuracy and forecast
    length. Open-Meteo is marked as recommended because it needs no key and allows 10,000
    requests a day. The screen says no published study shows either is more accurate for Mongolia.
  - Choosing AccuWeather requires a key before setup can finish.
- Settings shows the same comparison and has a "Run setup again" button.
- A new test checks that no traditional-script text was accidentally left in Cyrillic.

## Checks
14 unit tests pass. Setup was tested in all three languages on the Android 37 emulator.

## Looked into but not added
Mongolian national air quality data from NAMEM (weather.gov.mn), which Breezy Weather uses.
Its station list answered on 2026-11-08, but the air quality request didn't respond in
testing, so it wasn't built.
