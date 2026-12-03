# v0.24.6.1-air-line-chart

Version 0.24.6.1 (versionCode 62). Date: 2026-12-03.
Feature 0.24.6, the air quality chart as a line, with bars as a choice: step 1 of 2.

## What changed
- The air quality page's "Next 24 hours" chart is now a line, like the temperature line, instead of bars
  (screenshots/before-bars.png, from 0.24.4.2).
- The line chart can colour itself by level: each stretch of line takes the colour of the worse of its two hours,
  and each point the colour of its own level (Good green … Hazardous maroon). The other detail pages' line charts
  (pressure) keep their single colour.
- New enum AirChartStyle (LINE, BARS) and a LocalAirChart, LINE for now; step 2 adds the setting.

## Checks
- 90 unit tests pass (drawing only).
- Emulator, English (screenshots/air-line-chart.png): 154 → 98 over the evening, red, then orange, then yellow.
