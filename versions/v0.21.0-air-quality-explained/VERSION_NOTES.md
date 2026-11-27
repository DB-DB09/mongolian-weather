# v0.21.0-air-quality-explained

Version 0.21.0 (versionCode 34). Date: 2026-11-27. Part 1 of 4 of the explanations work.

## Request
"now i want to add more explanations on air quaolilty, pressure, uv light, humidity, obviously with subversions"

## What changed (Air quality page, in English and Cyrillic)
- New picture **PM_SIZES** in "What PM2.5 and PM10 are": a human hair (50–70 µm, US EPA)
  beside a PM10 and a PM2.5 particle, all drawn to the same scale.
- New sections:
  - **Other pollutants in the index**: ozone (sunny summer afternoons), nitrogen dioxide
    (traffic), sulphur dioxide (coal) and carbon monoxide; the AQI shows the worst of them.
  - **How clean is clean enough**: the WHO 2021 guidelines. PM2.5: 5 µg/m³ yearly and 15 daily.
    PM10: 15 and 45. No level is known to be completely harmless.
  - **Spring dust storms**: March–May Gobi dust and PM10, staying indoors, respirator and glasses,
    driving.
  - **Exercise on smoggy days**: why exercise raises the dose, moving workouts indoors, the cleanest
    time of a winter day, keeping away from roads, warning signs.
- The sources line names the WHO 2021 guidelines.
- New string humanHair (traditional-script text is a draft).

## Facts checked on the web (2026-11-27)
WHO 2021 PM2.5/PM10 guideline values (WHO global air quality guidelines, via DieselNet, IQAir
and Wikipedia's "Air quality guideline").

## Checks
- 56 unit tests pass. The explainer test checks that both languages have the same sections,
  paragraphs, bullets and pictures.
- Emulator: the whole page scrolled through in English (screenshots/air-pages.png).
