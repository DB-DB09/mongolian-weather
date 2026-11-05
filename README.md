# Mongolian Weather

Kotlin + androidx Jetpack Compose weather app for Mongolian audiences.
Provider layer adapted from [Breezy-Weather](../Breezy-Weather) (its `sources/`
package: endpoints, request flow, and preferences modeled after it).

> Breezy-Weather is **LGPL-3**; this project keeps that attribution requirement.
> If this app ships, keep the LGPL attribution in the About screen.

## Localization design

| Script | Code | Role |
|---|---|---|
| English | `en` | fallback |
| Mongolian (Cyrillic) | `mn-Cyrl` | **default** — normal localization |
| Traditional Mongolian (ᠮᠣᠨᠦᠪᠧ) | `mn-Mong` | **optional**, chosen in first-launch onboarding; enables vertical rendering |

First-launch onboarding (`OnboardingViewModel`) asks: language (en / mn-Cyrl)
and whether traditional vertical script is desired.

## Feature map

| Feature | File (`app/src/main/kotlin/org/mnweather/`) |
|---|---|
| Entry point | `main/MainActivity.kt` |
| Home screen | `ui/HomeViewModel.kt` |
| Vertical Mongolian text | `vertical/VerticalMongolianText.kt` |
| Providers: Open-Meteo / AccuWeather | `sources/OpenMeteoService.kt`, `sources/AccuWeatherService.kt`, `sources/SourceManager.kt` |
| Unified model (UV, air quality, …) | `model/WeatherModel.kt` |
| Widgets (current, UV, AQ, wind…) | `ui/Widgets.kt` |
| Settings (provider, API key, theme, language) | `ui/SettingsViewModel.kt` |
| OLED pure-black theme | `theme/OledTheme.kt` |
| Strings per locale | `locale/MnStrings.kt` |
| JSON parser / HTTP GET | `util/Json.kt`, `util/Http.kt` |

## Assets

- `app/src/main/assets/fonts/NotoSansMongolian-Regular.ttf` — downloaded from
  google/fonts repo (OFL license), covers traditional Mongolian script.
  Cyrillic Mongolian renders with any Cyrillic font; Noto also covers it.

## To build

Open this folder as an Android Studio Kotlin project (androidx Compose
template). Files marked `TODO(api-drift)` touch APIs that moved between
compose stdlib versions — IDE will guide exact signatures.

## AccuWeather key

Entered in Settings (`SettingsViewModel`), persisted to the properties file,
never hardcoded (unlike Breezy's optional BuildConfig fallback).
