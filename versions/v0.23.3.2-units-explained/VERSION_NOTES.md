# v0.23.3.2-units-explained

Version 0.23.3.2 (versionCode 51). Date: 2026-11-29.
Feature 0.23.3, units on a page of their own: step 2 of 3.

## What changed
- Each card on the Units page now explains its units, in English and Cyrillic (new i18n/UnitTexts.kt). Traditional script
  shows the Cyrillic text, as the weather guide does.
  - **Temperature**: where °C and °F are used, the freezing and boiling points of water in each, and that the scales meet at −40°.
  - **Wind**: m/s in Mongolian forecasts, km/h, mph, and knots (nautical miles per hour) at sea and in aviation; a breeze that
    keeps leaves moving is 3–5 m/s (Beaufort 3); from about 15 m/s walking against the wind is hard (Beaufort 7).
  - **Pressure**: hPa = millibar; mmHg as the height of a barometer's mercury column, long used in Mongolia and Russia; inHg in
    the US; 1013 hPa is normal at sea level.
  - **Visibility**: 1 mi = 1.609 km; fog means visibility under 1 km.
  - **Precipitation**: 1 mm = one litre per square metre; 1 in = 25.4 mm; snow is measured as melted water, about 1 cm of fresh
    snow per mm (the common 10:1 rule), drier snow being fluffier.
- Title, comparison and explanation form one block at the top of each card. A first version had a divider between
  the header and the explanation; it was merged before saving.

## Checks
- 78 unit tests pass (1 new: every measure explained in both languages, with traditional script using the Cyrillic).
- Emulator (screenshots/units-explained.png): the Units page in English, and in Cyrillic (the last frame, taken before the
  divider fix).
