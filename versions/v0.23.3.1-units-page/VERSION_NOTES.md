# v0.23.3.1-units-page

Version 0.23.3.1 (versionCode 50). Date: 2026-11-29.
Feature 0.23.3, units on a page of their own: step 1 of 3.

## Request
"i want that measure thing to be in one menu where you click on it it shows different page so you can adjust there with
explations or just some exchange thing wheer 1m is that inch or foot and roundness looked bit off". On the roundness: "on
setting it's just flat with no settings then there is roundess that shouldn't be there".

## What changed
- Settings' Units section is now **one row**: the set in use ("Metric", "Imperial (US)" or "Custom") with its units
  ("°C · m/s · hPa · km · mm") and an arrow. Tapping it opens the new **Units** page.
- The Units page has the presets, then **one card per measure** (temperature, wind speed, pressure, visibility, precipitation).
  Each card's header gives how the units compare, for example "1 m/s = 3.6 km/h = 2.24 mph = 1.94 kn" or "1013 hPa = 760 mmHg
  = 29.92 inHg". The pressure card ends with the sea-level note.
- **Roundness**: before, Units in Settings was a run of flat sub-headings (Temperature, Wind speed…) each followed by its
  own small rounded box (screenshots/settings-before.png). Now the header is inside each card, so every card is one rounded group
  with no loose headings between boxes, the same as the other settings sections.
- Back from Units returns to Settings, sliding the right way.
- New string: unitsCustom (traditional-script text is a draft).

## Checks
- 77 unit tests pass.
- Emulator (screenshots/units-page.png): the Settings row, and the Units page from the presets to precipitation. On the first try the
  row's arrow sat right after the text; it now sits at the row's end.
