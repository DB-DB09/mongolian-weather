# v0.22.2.5-unit-presets

Version 0.22.2.5 (versionCode 45). Date: 2026-11-28.
Feature 0.22.2, units: step 5 of 5 (feature complete).
Release APKs: ../mongolian-weather-releases/v0.22.2.5/.

## What changed
- Settings > Units now starts with two one-tap presets:
  - **Metric**: °C · m/s · hPa · km · mm (Mongolia's units and the app's defaults).
  - **Imperial (US)**: °F · mph · inHg · mi · in.
  A preset is highlighted only when every unit matches it, so after changing one unit neither is
  (a custom mix). The single-unit groups below still work as before.
- New strings: metric, metricDesc, imperial, imperialDesc (traditional-script texts are drafts).

## The whole feature (0.22.2.1 to 0.22.2.5)
| Step | Units |
|---|---|
| 0.22.2.1 | Temperature °C / °F (home, week, details, setup preview, widgets; the guide stays °C and says so) |
| 0.22.2.2 | Wind m/s / km/h / mph / knots |
| 0.22.2.3 | Pressure hPa / mmHg / inHg, with a note that it is sea-level pressure |
| 0.22.2.4 | Visibility km / mi, precipitation mm / in |
| 0.22.2.5 | Metric and Imperial presets |

## Checks
- 74 unit tests pass (1 new: the presets, and that a changed unit matches neither).
- Emulator (debug): a mixed set highlights neither preset; tapping Imperial (US) selects every unit and home
  shows °F (screenshots/presets.png).
- Vertical traditional script (screenshots/trad-steps.png): the Units section from the presets through
  precipitation; the home screen's "Data from" columns (screenshots/trad-datafrom.png).
- Release build (R8) on the emulator, fresh install: set up with Darkhan, then Imperial (US), NAMEM for current
  conditions and NAMEM for air. Home showed 13° (−10.5 °C), "Now: NAMEM station" and "Air quality: Open-Meteo, in
  place of NAMEM", and the units survived a restart (screenshots/release-imperial.png).
- Not tested on a real phone.
