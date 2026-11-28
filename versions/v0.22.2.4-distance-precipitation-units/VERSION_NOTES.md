# v0.22.2.4-distance-precipitation-units

Version 0.22.2.4 (versionCode 44). Date: 2026-11-28.
Feature 0.22.2, units: step 4 of 5.

## What changed
- Settings > Units > **Visibility**: km or mi (1 mi = 1.609344 km); **Precipitation**: mm or in (1 in = 25.4 mm).
- Visibility: home tile and the Visibility page (headline and chart). Below 10, one decimal is shown, in
  both units, so fog reads "0.3 km" instead of "0 km" (before, km was always rounded to a whole number).
- Precipitation: the week page's day details, mm to one decimal, inches to two.
- The sea-level pressure note now sits right under the pressure options.
- New strings: miUnit, inUnit ("миль", "инч" in Cyrillic).

## Checks
- 73 unit tests pass (1 new: distance rounding and the fog case; inches).
- Emulator (screenshots/distance.png): the Visibility and Precipitation options; Sunday's details in °F, inches
  and km/h together. The home visibility tile showed 3.5 mi.
