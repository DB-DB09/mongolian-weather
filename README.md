# Mongolian Weather

An Android weather app for Mongolia, in Kotlin and Jetpack Compose. The design is
inspired by Pixel Weather, and the data sources were informed by
[Breezy Weather](../breezy-weather).

- **Three languages:** Mongolian Cyrillic (default), traditional Mongolian script and English.
- **True vertical layout:** traditional script runs top to bottom in left-to-right columns,
  and the whole app scrolls sideways to match.
- **Weather pictures:** a steppe and ger scene, drawn in code, that changes with the
  temperature, the condition and day or night.
- **City and country pictures:** 149 pictures, all drawn in code. The one shown is the nearest
  sight that reaches the place, then the country's own, then a few houses. Places with several
  sights take turns, one a day.
  - Mongolia: every province centre except Choir has its own sight, such as Khövsgöl Lake, the Flaming
    Cliffs, Khongor Dunes, Amarbayasgalant, Taikhar Rock, the eagle hunters of Bayan-Ölgii and
    the gazelles of Dornod. Ulaanbaatar takes turns with seven. Open steppe keeps the ger.
  - Nearby: Lake Baikal, the Centre of Asia in Kyzyl, the Golden Abode in Elista, Five Pagoda
    Temple in Hohhot, the dinosaurs of Erenhot and others.
  - The rest of the world: about 80 more, from the Great Wall and Taj Mahal to the pyramids,
    Niagara, Machu Picchu, Uluru and Antarctica's penguins.

  See `data/Landmarks.kt`. Preview them on a debug build, ten per screen, with
  `adb shell am start -n org.mnweather/.SceneGalleryActivity --es page landmarks --ei part 0`
  (parts 0–14; add `--ez night true` or `--ez snow true`), or one picture in nine kinds of
  weather with `--es page one --es landmark GANDAN`.
- **City search in Mongolian:** cities and countries are named in Mongolian, never Russian. About
  1,800 names are built in (`src/main/resources/org/mnweather/cities.tsv`), including every sum,
  and work offline; Open-Meteo's geocoder finds the rest. Smaller foreign towns without a known
  Mongolian name show in Latin letters.
- **Themes:** OLED black (default), dark and light, using Material You colors on Android 12+.
- **Designs:** Material 3 (any theme), Linear (OLED only), Cardboard (light only) and
  Retro, an Android 11–style Material 2 look (any theme). Chosen in setup with a live preview.
- **Sources:** Open-Meteo with no key, AccuWeather with your own key, or NAMEM (ЦУОШГ),
  Mongolia's national weather service: readings from the nearest reporting station and its
  3-hourly and 5-day forecasts. Outside Mongolia, NAMEM falls back to Open-Meteo. Air
  quality has its own choice: Open-Meteo (the default), agaar.mn's stations on agaar.mn's own
  index, or NAMEM, whose air service didn't answer when tested. Open-Meteo stands in, and says so.
- **Home screen page:** Settings can hide each home card and change their order by dragging.
- **Map:** on Mongolian cities' pages, between the week and the tiles: a plain drawing of Mongolia
  with two layers. Air quality is agaar.mn's hourly stations, with a close-up of Ulaanbaatar, on
  agaar.mn's own index (not the US AQI). Temperature is Open-Meteo's, at 23 cities and 51 points
  between them, colored in 4° bands. Shapes are built in, so there are no map tiles or keys.
- **First-launch setup:** language, then theme with a live preview, then weather source with each
  option's stability, accuracy and forecast length, then location, as in Breezy Weather: a
  "Use my location" button (asks for approximate location, then finds you) or a city search bar.
  Choosing either finishes setup. It can be run again from Settings.
- **Detail pages:** tapping a tile (air quality, UV, wind, humidity, sunrise, pressure,
  visibility) opens its page: the value and what it means (EPA health advice for air quality,
  WHO sun advice for UV), a 24-hour chart, and more where the data allows: PM2.5 and PM10 and
  the AQI scale, coming days' UV, a wind compass, dew point, daylight length and the coming
  days' sun times, and the pressure trend.
- **Week page:** tapping a day opens a trend of highs and lows across the days, and the chosen
  day's feels-like range, precipitation chance and amount, strongest wind, UV and sun times.
- **About pages:** each detail page links to an explanation of the measure: for air quality,
  what PM2.5 and PM10 are, short- and long-term health effects, and which masks help, with a
  drawn picture (N95/KN95/FFP2 versus surgical or cloth). Health content follows the WHO, US EPA
  and US CDC/NIOSH, and each page names its sources. In traditional script these pages show the
  Cyrillic text for now, with a note saying so.
- **Home-screen widgets:** Clock and weather (4×2: time, date and today's weather), Today
  (2×2) and Forecast (4×2: current weather and five days), drawn over the place's weather
  picture. The clock is Android's own, so it keeps time without the app; the date follows
  the phone's language. Widgets redraw after each refresh in the app and, on their own, about
  every 30 minutes, downloading new weather if it's older than that. In traditional script,
  widget text falls back to Cyrillic. Check them on a debug build with
  `adb shell appwidget grantbind --package org.mnweather` then
  `adb shell am start -n org.mnweather/.WidgetPreviewActivity`.
- **Local units:** °C, m/s and hPa, with air quality on the US AQI scale.

## Build

Needs JDK 17 or newer and the Android SDK with API 37.

```sh
./gradlew testDebugUnitTest   # unit tests
./gradlew assembleDebug       # app/build/outputs/apk/debug/app-debug.apk
```

Debug builds also include a gallery of every weather picture:

```sh
adb shell am start -n org.mnweather/.SceneGalleryActivity --es page bands
```

The pages are `bands`, `night` and `conditions`.

## Release APKs

```sh
./gradlew assembleRelease
```

This builds optimized, signed APKs in `app/build/outputs/apk/release/`:

| File | For | Size |
|---|---|---|
| `app-arm64-v8a-release.apk` | Almost all phones from about 2017 on | ~1.6 MB |
| `app-armeabi-v7a-release.apk` | Older 32-bit phones | ~1.6 MB |
| `app-universal-release.apk` | Any device, including emulators | ~1.7 MB |

Each has its own version code (universal ends in 0, arm32 in 1, arm64 in 2), so an app store can
serve the right one. Splitting saves little, because the app is almost all processor-independent
code. The big saving is release versus debug: a debug APK is about 14 MB.

Signing uses the key in `../mongolian-weather-signing/`, which is kept outside the project so
version snapshots never copy it. Without that folder, release builds come out unsigned and won't
install. Back that folder up: updates only install over an existing install when they're signed
with the same key.

## Where things are

Under `app/src/main/kotlin/org/mnweather/`:

| Area | File |
|---|---|
| Screens and navigation | `MainActivity.kt` |
| App state, refresh, search | `ui/MainViewModel.kt` |
| Home, in both layouts | `ui/home/HomeScreen.kt` |
| Setup, settings, city search | `ui/settings/SettingsScreens.kt` |
| Which home cards show, and their order | `data/HomeCards.kt`, `ui/settings/HomeCardsScreen.kt` |
| The map | `ui/map/`, `source/AgaarSource.kt`, `data/MapData.kt`, `src/main/resources/org/mnweather/map-*.tsv` |
| Vertical text | `ui/text/VerticalText.kt` |
| Weather pictures and icons | `ui/scene/WeatherScene.kt` |
| Home-screen widgets | `widget/Widgets.kt`, `res/layout/widget_*.xml` |
| Detail, week and about pages | `ui/detail/`, text in `i18n/Explainers.kt` |
| City and country pictures | `data/Landmarks.kt` (which picture where), `ui/scene/LandmarkDrawings.kt` (the drawings) |
| Themes and designs | `ui/theme/Theme.kt`, `ui/theme/Design.kt` |
| All text, in all three languages | `i18n/Strings.kt` |
| Open-Meteo, AccuWeather, NAMEM and agaar.mn | `source/` |
| Data models, built-in cities, saved settings | `data/` |

## Temperature bands

| Band | Range | Picture |
|---|---|---|
| Extreme cold | below -25° | Snow, sun halo, sparkling ice crystals, stove smoke |
| Freezing | -25° to -10° | Snow, stove smoke |
| Cold | -10° to 0° | Frost, stove smoke |
| Cool | 0° to 10° | Dry autumn steppe, stove smoke |
| Mild | 10° to 20° | Light green steppe |
| Warm | 20° to 30° | Rich green steppe, sun rays |
| Hot | 30° and above | Golden, dry steppe, larger sun |

## Before releasing

- **Traditional Mongolian text:** the spellings in `i18n/Strings.kt` and `data/Places.kt`
  are drafts and need review by a fluent reader. The tests check that nothing is missing,
  not that the spelling is right.
- **AccuWeather:** successful responses are only tested against sample data based on
  Breezy Weather's field names. Try it with a real key. The app uses 5-day and 12-hour
  forecasts on the assumption that free keys allow them.
- **Open-Meteo:** the free API is for non-commercial use. A commercial release needs a paid plan.
- **Signing:** release builds need your own signing key.

## Credits

- Weather data: [Open-Meteo](https://open-meteo.com/) (CC BY 4.0), AccuWeather and
  [NAMEM](https://weather.gov.mn/), Mongolia's National Agency for Meteorology and Environmental Monitoring.
- Map: air quality from [agaar.mn](https://agaar.mn/), shapes from [Natural Earth](https://www.naturalearthdata.com/)
  (public domain), Ulaanbaatar's rivers and roads © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors (ODbL).
- API endpoints and field names were informed by Breezy Weather (LGPL-3.0). This project
  doesn't copy its code. If you do reuse any, keep its license terms.
- Font: Noto Sans Mongolian, under the SIL Open Font License. The license text is in
  `app/src/main/assets/licenses/`.
