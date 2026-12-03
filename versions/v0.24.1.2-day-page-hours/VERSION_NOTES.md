# v0.24.1.2-day-page-hours

Version 0.24.1.2 (versionCode 54). Date: 2026-12-03.
Feature 0.24.1, hour by hour for any day: step 2 of 3.

## What changed
- Tapping a day (on the home screen's Daily list, or a column on the day page) now shows an **Hourly** card for that
  day, under the day's high and low: time, weather icon, temperature with the line joining the hours, and the chance of
  precipitation. It is the same row as on the home screen.
- The hours are the ones that start on that date in the place's own time zone (`hoursOn`).
- In traditional script laid sideways the hours sit in one row and the page scrolls; otherwise the row scrolls on its own.
- A day with no hours from the source has no Hourly card.

## Checks
- 85 unit tests pass.
- Emulator, NAMEM as source (3-hour steps):
  - screenshots/saturday-hours.png: Saturday shows 02:00, 05:00 … with temperatures −16° to −17° (day: −15° / −17°)
    and 30–60 % chance of snow.
  - screenshots/tuesday-no-hours-yet.png: Tuesday is past NAMEM's 3-hour forecast, so it has no Hourly card yet.
    Step 3 fills those days from Open-Meteo.
