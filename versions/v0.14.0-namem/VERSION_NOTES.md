# v0.14.0-namem

Date: 2026-11-22

## Why NAMEM didn't work before
Two different problems had been mixed up:
- The earlier "HTTP 411" was a broken test request (a POST with no `Content-Length`), not the
  server refusing. NAMEM's weather endpoints answer in about 0.15 s.
- NAMEM's **air-quality** endpoint (`api/get/agaar/multi`) really is down: no reply in 25 s,
  then none in 70 s. That's the part that was originally asked for, and it still can't be used.

## What changed since v0.13.1
- **NAMEM (ЦУОШГ) is a third weather source**, in setup and Settings, described honestly
  (government site, no key, unreachable at times, air quality from Open-Meteo).
- Each place is matched to the nearest of NAMEM's 321 stations for its forecast:
  3-hourly for 3 days and daily for 5. The station is remembered per place, so the 70 KB
  station list is fetched once per new place.
- **Current readings come from the nearest station that is still reporting.** Ulaanbaatar's
  nearest station (226, Khan-Uul) last reported in June 2025, so up to three stations within
  30 km are asked at once and the nearest fresh reading is used (292 for Ulaanbaatar).
  Readings older than 3 hours are ignored; so is wind data older than 3 hours (station 292's
  wind reading is from 2025).
- **Today's row is built in the app**, because NAMEM's daily list starts tomorrow: today's
  observed low and high plus the remaining three-hour forecasts.
- **Day and night, sunrise and sunset are calculated in the app** (new `data/Sun.kt`), since
  NAMEM gives none. Checked against Open-Meteo's times for Ulaanbaatar: within 2 minutes.
- The western provinces (Bayan-Ölgii, Uvs, Khovd) use their own clock (Asia/Hovd).
- Outside Mongolia (no station within 60 km), Open-Meteo supplies the weather.
- The present-weather code (WMO table 4677) sets the current condition only when it describes
  weather happening now; otherwise the forecast's condition is used. Breezy Weather reads the
  low-cloud amount field (`Nh`) as a weather code instead.
- Also fixed: the search box kept the last city's name; picking a city now clears it.

## Checks
44 unit tests pass (10 new, using real NAMEM responses as fixtures). Live on the emulator:
Ulaanbaatar −13° (station 292's −13.3), feels like −18°, today −16° / −8°; Khovd on the
western clock; Rome via the Open-Meteo fallback. No crashes.
