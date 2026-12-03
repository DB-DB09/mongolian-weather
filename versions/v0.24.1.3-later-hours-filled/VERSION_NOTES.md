# v0.24.1.3-later-hours-filled

Version 0.24.1.3 (versionCode 55). Date: 2026-12-03.
Feature 0.24.1, hour by hour for any day: step 3 of 3 (feature complete).
Release APKs: ../mongolian-weather-releases/v0.24.1.3/ (same signing certificate as 0.23.3.3).

## What changed
- When the chosen source's hours run out, the later hours come from Open-Meteo (GapFill). AccuWeather gives 12 hours
  and NAMEM 3-hour steps for a few days; Open-Meteo gives hours for all 10 days. So every day page has hours.
  - The chosen source's own hours are never replaced. Open-Meteo's start where the last one ends: for NAMEM's
    3-hour blocks, three hours after the last block starts.
  - Open-Meteo is already asked alongside any other source (0.23.2.1), so there is no extra download.
- "Data from" names them: "Later hours: Open-Meteo" ("Цаашдын цагууд" in Cyrillic; the traditional-script text is a draft).
- New FillPart.HOURS; new string laterHours.

## The whole feature (0.24.1.1 to 0.24.1.3)
| Step | What |
|---|---|
| 0.24.1.1 | Open-Meteo hourly for all 10 days; the home row and 24-hour charts still show the next day |
| 0.24.1.2 | Tapping a day shows that day hour by hour (time, icon, temperature line, chance of rain) |
| 0.24.1.3 | Hours past the chosen source's last one come from Open-Meteo, named under "Data from" |

## Checks
- 87 unit tests pass (2 new in GapFillTest: Open-Meteo hours start three hours after NAMEM's last block and run to the
  end, "Later hours" appears under "Data from"; nothing is added when the source reaches as far).
- Emulator, NAMEM as source, Ulaanbaatar:
  - screenshots/tuesday-hours-from-open-meteo.png: Tuesday (past NAMEM's 3-hour forecast) shows 00:00, 01:00 … hourly.
  - screenshots/data-from-later-hours.png: "Later hours: Open-Meteo" under "Data from".
  - screenshots/traditional-down-day-hours.png: the day page in traditional script, scroll-down layout.
- Not checked: the sideways traditional layout of the day page, AccuWeather with a real key, a real phone.
- Seen but not changed: on the day page in the scroll-down traditional layout, the high/low lines in the week trend
  have small breaks between columns (the vertical day names make the columns' charts start at different heights).
  This was there before this feature.
