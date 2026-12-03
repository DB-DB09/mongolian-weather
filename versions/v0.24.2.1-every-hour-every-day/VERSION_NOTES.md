# v0.24.2.1-every-hour-every-day

Version 0.24.2.1 (versionCode 56). Date: 2026-12-03.
Feature 0.24.2, every hour of every day: step 1 of 1 (feature complete).
Release APKs: ../mongolian-weather-releases/v0.24.2.1/.

## What changed
- Every day now has all 24 hours (00:00 to 23:00; today from the current hour), whichever source is chosen.
  Before, NAMEM days went in 3-hour steps (02:00, 05:00, 08:00 …), 8 entries a day.
- GapFill takes whole hours from Open-Meteo for every hour the chosen source doesn't give:
  - between NAMEM's 3-hour steps,
  - before the source's forecast starts (NAMEM's 3-hour forecast can start hours from now; at 19:00 it started at 20:00),
  - after the source's last hour (replaces 0.24.1.3's "later hours" rule).
  The source's own hours are kept as they are. Hours that have ended are still dropped before anything is shown.
- The home screen's Hourly row is therefore hourly with NAMEM too (25 entries instead of 9 blocks).
- "Data from" names these hours "Other hours: Open-Meteo" (Cyrillic "Бусад цагууд"; traditional-script text is a draft).

## Known effect
- With NAMEM, neighbouring hours come from two different forecasts, so they can disagree: on Saturday NAMEM's 02:00 said
  −16° and 30 % while Open-Meteo's 01:00 and 03:00 said −14°/−13° and 80–97 %. Each value is a real forecast; nothing is
  averaged or invented.

## Checks
- 87 unit tests pass. GapFillTest changed: every hour of two days is present in order with NAMEM's blocks kept;
  hours before the source's forecast starts are filled; the existing tests now look NAMEM's second block up by its time.
- Emulator, NAMEM as source, Ulaanbaatar at 19:00, traditional script (scroll-down layout):
  - screenshots/home-hourly-with-namem.png: now (19:00), 20:00, 21:00, 22:00 … one per hour.
  - screenshots/saturday-00-to-05.png and saturday-09-to-13.png: Saturday hour by hour.
- Not checked: English/Cyrillic on the emulator for this step (no layout change), sideways traditional layout, a real phone.
