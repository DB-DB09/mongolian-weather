# v0.24.3.1-unbroken-lines

Version 0.24.3.1 (versionCode 57). Date: 2026-12-03.
Feature 0.24.3, unbroken temperature lines in traditional script: step 1 of 1 (feature complete).

## What changed
- In traditional script the temperature lines had cracks: each column's label is drawn vertically, so its height
  depends on the word ("now" is taller than "20:00"; day names differ in length). Whatever sat under a taller label
  moved down, and the line drawn across the columns no longer met up.
- New in ui/text/VerticalText.kt: `SharedHeight` / `SharedHeightLabel`. Every label in a row reports its height and
  takes the tallest one, sitting at the bottom of it, so icons, temperatures and the line are at the same height in
  every column.
- Used for the hourly row (home screen and day page) and the day page's week trend. The home screen's sideways day
  columns already used a fixed-height name box and are unchanged.

## Checks
- 87 unit tests pass (layout only; no new tests).
- Emulator, traditional script, scroll-down layout (before/after screenshots):
  - home hourly row: the line from "now" to 20:00 was broken; now continuous.
  - day page week trend: the high and low lines broke between columns; now continuous.
- Not checked: the sideways traditional layout (same helper), a real phone.
