# v0.22.2.3-pressure-units

Version 0.22.2.3 (versionCode 43). Date: 2026-11-28.
Feature 0.22.2, units: step 3 of 5.

## What changed
- Settings > Units > **Pressure**: hPa (default), mmHg ("мм м.у.б" in Cyrillic) or inHg.
  1 hPa = 0.750062 mmHg = 0.0295300 inHg; inHg is shown to two decimals, the others as whole numbers.
- Applied to the pressure tile on home and the Pressure page (headline and chart). The rising/falling
  trend is still judged in hPa (more than 1 hPa in 3 hours), whatever unit is shown.
- Below the options, a note that every unit shows **sea-level** pressure, while Mongolian forecasts often give
  the pressure at the station's own height in mm. In Ulaanbaatar that is about 120 mm lower, around 650.
  This is so "767 mmHg" isn't taken for a mistake. (Check: NAMEM station 292 reported 864.4 hPa at
  the station = 648 mmHg, and 1022.4 hPa at sea level = 767 mmHg, on 2026-11-27.)
- New strings: pressureMmHg, pressureInHg, pressureTitle, pressureSeaLevelNote (traditional-script texts
  are drafts; the note is left out there).

## Checks
- 72 unit tests pass (1 new: rounding, and the standard atmosphere 1013.25 hPa = 760 mmHg = 29.92 inHg).
- Emulator (screenshots/pressure.png): the Pressure options with the note; the Pressure page in inHg
  (30.04, falling) with its chart.
