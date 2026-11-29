# v0.23.2.1-fill-gaps

Version 0.23.2.1 (versionCode 49). Date: 2026-11-29.
Feature 0.23.2, filling what the chosen source lacks: step 1 of 1.

## Request
"i chose nanem it remofves pressure and others as nanem don't have it i want it to be like breezy weather weher you choose
one sections source and it does but also it kept other pressure humidity thing in main because it uses different source"
(Asked which source should fill the gaps; the answer was "Open-Meteo, automatically".)

## What changed
- When the weather source is NAMEM or AccuWeather, Open-Meteo is fetched alongside it. Every value the chosen source left
  empty is filled from Open-Meteo for the same time (new data/GapFill.kt): now, each forecast hour (matched by start time;
  NAMEM's 3-hour steps fall on Open-Meteo's hours) and each day (matched by date). This covers feels-like, humidity,
  pressure, wind, UV, visibility, precipitation and sunrise/sunset.
- Nothing the chosen source gave is replaced: NAMEM's temperatures, conditions, precipitation chances and so on stay
  NAMEM's. Wind speed and direction are taken together, from one source.
- So with NAMEM, the UV, humidity, pressure and visibility tiles and pages come back (before, they disappeared), and the
  pressure and humidity charts have values at NAMEM's steps.
- "Data from" adds a line naming what was filled in, for example "Feels like, Humidity, Pressure, Wind, UV index,
  Visibility, Precipitation: Open-Meteo".
- If Open-Meteo can't be reached, the chosen source's data is shown as before, with no error. The order is: chosen
  source, then NAMEM's station reading if "now" comes from NAMEM, then filling.

## Checks
- 77 unit tests pass (3 new in GapFillTest: only empty values filled, hours 3 hours apart matched, days by date;
  nothing filled when nothing is missing; the "Data from" wording).
- Emulator, NAMEM as weather source, Ulaanbaatar (screenshots/gapfill.png): every tile present (UV 0, humidity
  84%, pressure 1013 hPa, visibility 3.7 km), the pressure page with its chart, and the "Data from" lines.
