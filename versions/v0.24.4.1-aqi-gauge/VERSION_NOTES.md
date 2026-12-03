# v0.24.4.1-aqi-gauge

Version 0.24.4.1 (versionCode 58). Date: 2026-12-03.
Feature 0.24.4, an air quality page like Breezy Weather's: step 1 of 2.

## What changed
- The top of the air quality page is now a gauge (new file ui/detail/AirViews.kt) instead of a plain big number:
  - a 270° arc running from 0 to 300+ (US AQI), divided into the bands Good, Moderate, Unhealthy for sensitive
    groups, Unhealthy and Very unhealthy, each faintly in its colour;
  - the arc is filled up to the present index in its band's colour, with a marker where it stops;
  - the number and "US AQI" in the middle, "0" and "300+" under the ends;
  - the level's name in its colour, and what to do, underneath.
- In traditional script laid sideways the gauge and the texts sit side by side.

## Checks
- 87 unit tests pass (drawing only; no new tests).
- Emulator, English (screenshots/air-gauge.png): AQI 154, Unhealthy; the arc fills just past the top.
- Not checked: traditional script, a real phone.
