# v0.22.1.2-current-conditions-source

Version 0.22.1.2 (versionCode 39). Date: 2026-11-28.
Feature 0.22.1, choosing a source for each kind of data: step 2 of 3.

## What changed
- New setting **Current conditions**: from the weather source (as before), or **measured at NAMEM's
  nearest station** (within 30 km, Mongolia only), laid over whichever forecast is chosen. So you
  can have Open-Meteo's forecast with NAMEM's measured "now".
- Only what the station measured is replaced: temperature, feels-like, humidity, pressure, wind (if
  the wind reading is itself fresh) and the observed weather (if it is happening now). UV, visibility
  and day or night stay the forecast's. The feels-like goes with the temperature, so the model's
  feels-like is never shown next to a measured temperature.
- A reading over 3 hours old counts as none. If there is no fresh reading, or no station near, the
  forecast's own present stands in. That is recorded in the data (nowStandInFor), and 0.22.1.3 shows it.
- NAMEM is asked at the same time as the forecast, with the same 8-second limit as for air quality.
  With NAMEM as the weather source this setting changes nothing, since NAMEM's forecast already uses
  its stations.
- Code: NAMEM's "latest fresh reading" logic is now its own function (NamemSource.parseReading),
  used by both NAMEM's forecast and the new overlay (WeatherRepository.withReading).
- New strings: nowSource, nowForecastDesc, nowNamemDesc (traditional-script texts are drafts).

## What NAMEM's stations were reporting (2026-11-28, about 14:50 UTC)
- Darkhan (sid 244): fresh, −10.5°. Erdenet (sid 236): fresh, −8.8°.
- Ulaanbaatar: none fresh. Station 292 last reported 2026-11-27 14:00 UTC; Khan-Uul (226) and
  Buyant-Ukhaa (291) last reported in June 2025. In Ulaanbaatar, the forecast's own figures
  stand in for now.

## Checks
- 66 unit tests pass: 2 new in NowSourceTest (a real station reading laid over a forecast; an old reading
  ignored and marked), and the existing NAMEM tests pass on the refactored code.
- Emulator, Darkhan with Open-Meteo weather (screenshots/darkhan-now-compare.png): left, the
  forecast's present (−11°, feels −15°, humidity 86%, 1020 hPa); right, NAMEM's station (−10°, feels
  −10°, humidity 75%, 1021 hPa), with the same Open-Meteo forecast. The setting is in
  screenshots/now-setting.png.
