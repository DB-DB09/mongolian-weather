# v0.15.0-widgets

Date: 2026-11-22

## What changed since v0.14.0
Three home-screen widgets:

| Widget | Size | Shows |
|---|---|---|
| Clock and weather | 4×2 | Time and date, today's temperature, condition, high/low and place |
| Today | 2×2 | Temperature, condition, high/low and place |
| Forecast | 4×2 | Current weather, then today and four more days with icons and high/low |

- Each is drawn over the place's weather picture (sky, season, landmark), rendered to an image
  with the same drawing code as the app. Corners match the launcher's on Android 12+.
- **The clock is Android's TextClock**, so it ticks without the app or any updates. Its date
  follows the phone's language, which keeps it right at midnight without the app running.
- **Updates:** widgets redraw after every refresh in the app and after a language change.
  Android also wakes them about every 30 minutes; if the saved weather is older than that, they
  download new weather themselves (no location: they use the app's saved place).
- Tapping a widget opens the app. Screen readers read the place, temperature, condition and range.
- Widget text in traditional script falls back to Cyrillic (widgets lay text out horizontally).
- Refactor: downloading weather moved from the view model to `data/WeatherRepository.kt`, so the
  app and the widgets share it.
- Debug-only `WidgetPreviewActivity` hosts the widgets like a launcher, for checking them.

## Problems found while checking, and fixed
1. The first build couldn't load at all: widgets only allow certain view types, and the
   spacers were plain `View`s. A launcher would have shown "Can't load widget".
2. On the forecast widget, the building sat under the day columns; it's left out there.
3. On the clock widget, tall buildings would run into the time and date; the building now
   stands in the open middle.
4. On the clock widget, a small condition icon sat on top of the picture's own sun; removed,
   since the picture shows the weather.
5. On the Today widget, Burj Khalifa's spire crossed the high/low line; the building moved
   right and the place name moved to the bottom left.

## Checks
44 unit tests pass. Emulator: all three widgets with Rome, Dubai (the tallest building) and
Ulaanbaatar in Cyrillic with NAMEM data at night; background refresh (saved weather deleted,
Android's update signal sent): the widget downloaded and drew new weather on its own. Release
build: setup with NAMEM and Darkhan works, no parsing errors. Screenshots in `screenshots/`.
Release APKs: `../mongolian-weather-releases/v0.15.0/`.
