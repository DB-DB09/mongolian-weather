# v0.24.1.1-hours-for-every-day

Version 0.24.1.1 (versionCode 53). Date: 2026-12-03.
Feature 0.24.1, hour by hour for any day: step 1 of 3.

## What changed
- Open-Meteo is now asked for hourly data over the whole forecast (10 days, 240 hours) instead of the next 25 hours
  (`forecast_hours=25` removed from the request; `forecast_days=10` already applied to hourly too).
- `WeatherData.hourly` now holds every hour the source forecasts. Two helpers in data/Models.kt:
  - `nextHours()`: the first hour through the same time tomorrow (25 hourly steps, or 9 of NAMEM's 3-hour steps).
    The home screen's Hourly row and the detail pages' 24-hour charts use it, so they look as before.
  - `hoursOn(date)`: the hours that start on a date in the place's own time zone, for the day page (step 2).
- The home screen's `HourCells` takes a list of hours and a time zone, and is shared (internal) so the day page can use it.
- Nothing visible changes in this step, except that with NAMEM the home row now stops after 24 hours (9 blocks); before,
  it showed every 3-hour block NAMEM sent.

## Checks
- 85 unit tests pass (4 new in DayHoursTest: 25 hours for the home row, 9 NAMEM blocks, a whole day's 24 hours in
  Ulaanbaatar time not UTC, and an empty list past the forecast).
- Emulator (screenshots/home-next-24h.png): home screen with NAMEM as the source, Hourly row as before.
- This snapshot's day page (WeekScreen.kt) is the 0.23.3.3 one; step 2 changes it. The snapshot compiles on its own.
