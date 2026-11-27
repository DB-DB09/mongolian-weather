# v0.21.3-humidity-explained

Version 0.21.3 (versionCode 37). Date: 2026-11-27. Part 4 of 4 of the explanations work.
Release APKs: ../mongolian-weather-releases/v0.21.3/.

## What changed (Humidity page, in English and Cyrillic)
- New picture **DEW_POINT**: summer comfort by dew point. Up to 13° is dry and comfortable, 13–18°
  sticky, above 18° oppressive. These are the US National Weather Service's levels (55 °F and 65 °F) in °C.
- New sections:
  - **Why the percentage changes through the day**: highest at dawn, lowest in the afternoon.
  - **Dew point and comfort**: the levels above; why Mongolia's summer heat feels dry.
  - **Winter air indoors**: −30° air warmed to 22° has under 3% relative humidity.
  - **What dry air does**: symptoms; humidifier hygiene, laundry, moisturiser, aiming for
    30–50%.
  - **Ice fog**: uncommon above −30°, almost always near −45° with a moisture source (AMS
    Glossary); it thickens Ulaanbaatar's winter smog.
- The sources line adds the US National Weather Service and the American Meteorological Society.
- New string dewLevels (traditional-script texts are drafts).

## Facts checked on the web (2026-11-27)
- NWS dew point comfort levels (via an NWS-citing page; NWS La Crosse page found).
- AMS Glossary "Ice fog": rare above −30 °C, almost always present near −45 °C with a vapour
  source.
- "Under 3%" is worked out from saturation vapour density, not looked up: about 0.33 g/m³ over ice at
  −30°, about 19.4 g/m³ at 22°, with the air expanding as it warms.

## Checks
- 56 unit tests pass.
- Emulator: the whole Humidity page in English (screenshots/humidity-pages.png), and the Pressure
  page in Cyrillic, with the picture labels and new sections (screenshots/pressure-cy.png).
- Release build made; not tested on a real phone.

## The explanations work (v0.21.0 to v0.21.3)
| Version | Page | New picture | New sections |
|---|---|---|---|
| v0.21.0 | Air quality | Particle sizes | Other pollutants, WHO limits, spring dust storms, exercise on smoggy days |
| v0.21.1 | Pressure | Highs and lows | Highs and lows, reading the trend, Tosontsengel record, cooking at altitude, pressure and how you feel |
| v0.21.2 | UV | Shadow rule | When it is strongest, snow and mountains, sunscreen, children, skin/eyes/medicines |
| v0.21.3 | Humidity | Dew point scale | Daily change, dew point and comfort, winter air indoors, dry air, ice fog |
