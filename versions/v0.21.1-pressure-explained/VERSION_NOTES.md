# v0.21.1-pressure-explained

Version 0.21.1 (versionCode 35). Date: 2026-11-27. Part 2 of 4 of the explanations work.

## What changed (Pressure page, in English and Cyrillic)
- New picture **HIGH_LOW**: a high (sun, wind turning clockwise and outward) and a low (rain,
  wind turning anticlockwise and inward), as in the Northern Hemisphere (screenshots/hl-zoom.png).
- New sections:
  - **Highs and lows**: sinking, drying air and clear skies in a high; rising air, cloud and
    precipitation in a low; how the wind turns around each.
  - **Reading the trend**: steady, falling slowly, falling fast (several hPa in three hours),
    rising.
  - **A world record in Mongolia**: 1,089.1 hPa at Tosontsengel, Zavkhan, on 30 December 2004.
    This is the WMO record for sea-level pressure at stations above 750 m. The section also says why
    such stations have their own category (adjusting to sea level inflates the value).
  - **Cooking at altitude**: water boils at about 95–96° in Ulaanbaatar.
  - **Pressure and how you feel**: migraine and joint pain; the evidence is mixed.
- The sources line adds the WMO extremes archive and the US National Weather Service.
- New strings: pressureHigh, pressureLow (traditional-script texts are drafts).

## Facts checked on the web (2026-11-27)
- WMO extremes table (2025): highest sea-level pressure above 750 m, 1,089.1 hPa, Tosontsengel,
  30 Dec 2004. Below 750 m: 1,083.8 hPa, Agata, Russia, 1968 (not used in the text). A reported
  2025 reading at Tsetsen-Uul has not been confirmed by the WMO and is left out.

## Checks
- 56 unit tests pass.
- Emulator: the whole page in English (screenshots/pressure-pages.png). The picture's arrow
  directions were checked in a close-up.
