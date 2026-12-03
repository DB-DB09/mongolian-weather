# v0.24.6.2-chart-setting

Version 0.24.6.2 (versionCode 63). Date: 2026-12-03.
Feature 0.24.6, the air quality chart as a line, with bars as a choice: step 2 of 2 (feature complete).

## What changed
- Settings has a new section, **Charts**, after Units, with two choices for the air quality page's 24-hour chart:
  - Line (default): "Air quality for the next 24 hours as a line, like the temperature";
  - Bars: "… as one bar per hour" (the chart from 0.24.4.2 and before).
- Stored with the other settings (AppSettings.airChart, preference "air_chart"); provided to the pages as LocalAirChart.
- New strings charts, airChartLine(Desc), airChartBars(Desc) (traditional-script texts are drafts).

## Checks
- 90 unit tests pass (no new tests: the setting is stored like the others, in SharedPreferences, which the unit
  tests don't cover).
- Emulator, English: the Charts section (screenshots/settings-charts-line.png); choosing Bars
  (settings-charts-bars.png) turns the air quality chart into bars (air-bars-chosen.png); choosing Line turns it back.
