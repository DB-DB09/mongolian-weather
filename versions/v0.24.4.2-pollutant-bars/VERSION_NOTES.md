# v0.24.4.2-pollutant-bars

Version 0.24.4.2 (versionCode 59). Date: 2026-12-03.
Feature 0.24.4, an air quality page like Breezy Weather's: step 2 of 2 (feature complete).

## What changed
- Open-Meteo's air quality request also asks for ozone, nitrogen dioxide, sulphur dioxide and carbon monoxide now
  (µg/m³). AirQuality has new fields o3, no2, so2, co (default null, so saved data still loads).
- A **Pollutants** card replaces the two PM rows. Each pollutant the source gives (Open-Meteo: all six; NAMEM's
  stations: PM2.5 and PM10) is shown as Breezy Weather does: symbol, name, amount, and a bar.
  - The bar compares the amount now with the World Health Organization's 2021 guideline (PM2.5 15, PM10 45, O₃ 100
    over 8 hours, NO₂ 25, SO₂ 40, CO 4000 µg/m³; 24-hour averages otherwise). The track is 4× the guideline, with a
    tick at the guideline itself, and the text says "0.8 × WHO guideline".
  - Colour: within the guideline green, up to 2× yellow, 4× orange, 8× red, beyond purple (same colours as the AQI).
  - A note under the list says what the bars compare with.
  - Sideways in traditional script each pollutant is a column with an upright bar.
- New data/Pollutants.kt; new strings pollutants, pollutantNames, whoTimes, pollutantsNote (traditional-script
  texts are drafts).

## Worth knowing
- The US AQI and the bars can tell different stories: on the emulator the AQI was 154 (Unhealthy) while every
  pollutant was below its WHO guideline at that moment. Open-Meteo's US AQI uses averages over the past hours
  (24 hours for particles), and the bars show the amount now.

## Checks
- 90 unit tests pass (3 new in PollutantTest: the four gases are read from Open-Meteo; a source with particles only
  lists particles only; ratios and colours).
- Emulator, English (screenshots/pollutants.png, pollutants-chart-scale.png): PM2.5 12 µg/m³ 0.8×, PM10 14 0.3×,
  O₃ 80 0.8×, NO₂ 7 0.3×, SO₂ 9 0.2×, CO 901 0.2×.
- Not checked: traditional script, a real phone.
