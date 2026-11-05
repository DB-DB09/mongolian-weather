# v0.1.0-now-with-actual-weather

Date: 2026-11-05

The first version that builds and runs. Everything from v0.0.1 was rewritten.

## What's in it
- A real Android project with Gradle, using the same library versions as Breezy Weather.
- Live weather from Open-Meteo with no key, or from AccuWeather with the user's own key.
  Air quality comes from Open-Meteo for both sources.
- Pixel Weather–inspired home screen: a large picture with the temperature, then hourly,
  10-day, air quality, UV, wind, humidity, sunrise/sunset, pressure and visibility cards.
- Weather pictures drawn in code: a steppe and ger scene whose ground follows 7 temperature
  bands, whose sky follows 14 conditions, with day and night versions.
- Three languages: Mongolian Cyrillic (default), traditional Mongolian script and English.
  Traditional script is drawn vertically in left-to-right columns, and the whole app scrolls
  sideways in that mode.
- Themes: OLED black (default), dark and light.
- City search, with 22 built-in Mongolian cities so Cyrillic search works.
- The last forecast stays on screen when offline.
- First launch asks only for the language.

## Checks
13 unit tests pass. Tested on the Android 37 emulator.

## Note on this copy
No copy was saved at the time. This folder was rebuilt on 2026-11-08 by removing the
v0.2.0 setup-screen changes from the code. It builds and passes the same 13 tests the
original passed.
