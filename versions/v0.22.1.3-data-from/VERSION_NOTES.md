# v0.22.1.3-data-from

Version 0.22.1.3 (versionCode 40). Date: 2026-11-28.
Feature 0.22.1, choosing a source for each kind of data: step 3 of 3 (feature complete).
Release APKs: ../mongolian-weather-releases/v0.22.1.3/.

## What changed
- The home screen ends with **Data from**, under "Updated", listing which source supplied each part:
  - Forecast: the weather source.
  - Now: shown only when it isn't the forecast's own, either "NAMEM station" or
    "Open-Meteo, in place of NAMEM" when no fresh reading was found.
  - Air quality: its source, or "Open-Meteo, in place of NAMEM" when NAMEM didn't answer.
  So a mix of sources, or a stand-in, is never hidden. In vertical script the lines are columns.
- New strings: dataFrom, forecastLabel, namemShort, namemStation, inPlaceOf (traditional-script texts are drafts).

## The whole feature (0.22.1.1 to 0.22.1.3)
| Step | What |
|---|---|
| 0.22.1.1 | Air quality source: Open-Meteo or NAMEM's stations, with Open-Meteo standing in (marked) when NAMEM doesn't answer |
| 0.22.1.2 | Current conditions source: the forecast's own, or NAMEM's nearest station laid over any forecast |
| 0.22.1.3 | "Data from" lines showing where each part came from |

## Checks
- 69 unit tests pass (3 new in DataFromTest: one source, mixed sources and stand-ins, Cyrillic wording).
- Emulator (screenshots/datafrom.png), Open-Meteo weather with both "now" and air quality set to NAMEM:
  - Darkhan: "Now: NAMEM station", because its station was reporting.
  - Ulaanbaatar: "Now: Open-Meteo, in place of NAMEM", because no Ulaanbaatar station had a fresh reading.
  - Both: "Air quality: Open-Meteo, in place of NAMEM", because NAMEM's air service was down.
- Release build made; not tested on a real phone.
