# v0.16.0-detail-pages

Date: 2026-11-22

## What changed since v0.15.0

### OLED colours follow Material You
The Linear design (OLED only) had a fixed indigo-purple accent (#7B83F0). It now takes its
accent colours from Material You, the wallpaper palette on Android 12 and later, like Material 3
does; before Android 12 it uses the same plain blue as Material 3. Its black surfaces and
hairline borders are unchanged.

### Detail pages, like Breezy Weather's
Every tile on the home screen opens a page of its own:

| Page | Contents |
|---|---|
| Air quality | AQI, level and US EPA health advice; PM2.5 and PM10; 24-hour chart coloured by level; the AQI scale with the current level highlighted |
| UV index | UV, level and WHO sun advice; 24-hour chart; coming days' maximum UV; the scale |
| Wind | Speed and direction; large compass; 24-hour speed chart with direction arrows |
| Humidity | Humidity; dew point (Magnus formula); 24-hour chart |
| Sunrise | Sun arc, sunrise, sunset and daylight; coming days' sun times and daylight |
| Pressure | Pressure and its 3-hour trend (rising, falling, steady); 24-hour chart |
| Visibility | Visibility; 24-hour chart |

- New hourly data: Open-Meteo now sends hourly feels-like, humidity, pressure, wind, UV and
  visibility, plus 24 hours of air quality. AccuWeather's 12-hour forecast adds feels-like,
  humidity, wind, UV and visibility. NAMEM adds wind and feels-like per three-hour block.
  Where a source has no hourly values, the page says so instead of drawing an empty chart.
- Traditional script gets the left-to-right column layout, like the rest of the app.
- New text in all three languages (traditional-script versions are drafts).
- NAMEM's three-hour blocks now stay listed until the next block starts, not for one hour.

## Problems found while checking, and fixed
1. Coming back from a detail page scrolled the home screen to the top. Each screen now keeps
   its state while another is shown.
2. A UV value of 0 was drawn as a dot that hung below the chart over the time labels.
3. The lowest point on line charts sat too close to the time labels.

## Checks
47 unit tests pass (3 new: dew point, hourly air quality, three-hour blocks). Emulator: every
page opened from the home screen, in English and in traditional script; release build opens
the air quality page with live data and no parsing errors. Screenshots in `screenshots/`.
Release APKs: `../mongolian-weather-releases/v0.16.0/`.
