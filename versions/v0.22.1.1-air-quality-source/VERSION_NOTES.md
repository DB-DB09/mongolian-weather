# v0.22.1.1-air-quality-source

Version 0.22.1.1 (versionCode 38). Date: 2026-11-28.
Feature 0.22.1, choosing a source for each kind of data: step 1 of 3.

## Request
"i kinda want more option for setting like only using nanem for airt quality or only using openmeteo
for weather, and i want to be able to change metric to fahrenheit, of course every single added
feature have be subservions and theri subversions like 21.1.1 like this"

Version scheme from here: 0.22 = this round of settings; 0.22.1 = choosing sources, 0.22.2 = units;
the last number is each step.

## What changed
- New setting **Air quality source**: Open-Meteo (CAMS model, any place, 24-hour forecast) or NAMEM
  (measured at its air stations in Mongolian cities, no forecast). It is separate from the weather source,
  so you can have Open-Meteo weather with NAMEM air, or the reverse.
- NAMEM air quality (NamemSource.fetchAir/parseAir): POST api/get/agaar/multi, nearest station within
  50 km that reports particles. NAMEM gives Mongolia's index per pollutant ("АЧИ"). It is turned back into
  µg/m³ with the agaar.mn breakpoints used by Breezy Weather, then into the US AQI with the EPA's PM2.5
  (2024 revision) and PM10 breakpoints (new data/Aqi.kt). Only PM2.5 and PM10 are used.
- If NAMEM fails, has no station near, or hasn't answered within 8 s, Open-Meteo's reading stands in,
  marked as such. The air tile gets an asterisk and the Air quality page says "NAMEM didn't answer, so this is
  Open-Meteo's estimate". Open-Meteo is asked at the same time, so the fallback costs no extra wait.
- The app shows the weather as soon as it arrives and fills in air quality when it's ready, so a slow air
  source never holds up the forecast. The widgets fetch both together.
- The NAMEM weather-source card no longer says air quality always comes from Open-Meteo.
- New strings: airSource, airOpenMeteoDesc, airNamemDesc, airFromNamem, airStandIn (traditional-script texts
  are short drafts).

## NAMEM's air service right now
Tested 2026-11-28: weather.gov.mn's forecast endpoint answered in 0.8 s; api/get/agaar/multi timed out twice
after 30 s, as in v0.14.0. agaar.mn has a certificate that doesn't match its name, so it can't be used either.
The NAMEM reader therefore follows Breezy Weather's format for this endpoint and **has not been tested against a
live reply**. A test feeds it a reply in that format.

## Checks
- 64 unit tests pass (8 new in AirSourceTest): the EPA and Mongolian breakpoints; picking the nearest
  station that has particles; no station near Khovd; and choosing between the sources when NAMEM answers, fails,
  has no station, or hangs (gives up at the wait, not after a minute).
- Emulator: the new Settings section (screenshots/air-setting.png). With NAMEM chosen and its service down, the
  tile shows "*" and the Air quality page shows the note (screenshots/air-namem.png).
