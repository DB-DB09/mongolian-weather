# v0.23.3.3-unit-converter

Version 0.23.3.3 (versionCode 52). Date: 2026-11-29.
Feature 0.23.3, units on a page of their own: step 3 of 3 (feature complete).
Release APKs: ../mongolian-weather-releases/v0.23.3.3/.

## What changed
- A **Converter** card at the end of the Units page: pick a kind (length, temperature, speed, pressure), type an amount,
  pick its unit, and every other unit of that kind is listed. For example 1 m = 39.37 in = 3.2808 ft = 1.0936 yd.
  - Length: mm, cm, m, km, in, ft, yd, mi (1 in = 2.54 cm, 1 ft = 30.48 cm, 1 yd = 91.44 cm, 1 mi = 1,609.344 m: exact by definition).
  - Temperature: °C, °F, K. Speed: m/s, km/h, mph, kn. Pressure: hPa, kPa, mmHg, inHg.
  - Results to five significant figures without trailing zeros. A comma works as the decimal mark.
  - Cyrillic shows local symbols (м, см, фут, ярд, миль, м/с, км/ц, гПа…); other languages show international ones.
- The conversion is plain, separately tested code (data/Converter.kt). The amount and units stay as they were when you
  leave and come back.
- New strings: converter, lengthTitle, speedTitle (traditional-script texts are drafts).

## The whole feature (0.23.3.1 to 0.23.3.3)
| Step | What |
|---|---|
| 0.23.3.1 | Units moved to their own page; one row in Settings; one rounded card per measure (no loose headings between boxes) |
| 0.23.3.2 | An explanation of the units in each card |
| 0.23.3.3 | The converter |

## Checks
- 81 unit tests pass (3 new in ConverterTest: 1 m in every length unit; miles, temperatures including −40°, speeds,
  and 1013.25 hPa = 760 mmHg = 29.921 inHg; formatting).
- Emulator (screenshots/converter.png): 1 m; 5 ft (1524 mm, 152.4 cm, 60 in…); 5 °C = 41 °F = 278.15 K.
- Release build made; not tested on a real phone.
