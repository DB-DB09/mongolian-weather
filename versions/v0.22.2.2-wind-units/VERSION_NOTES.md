# v0.22.2.2-wind-units

Version 0.22.2.2 (versionCode 42). Date: 2026-11-28.
Feature 0.22.2, units: step 2 of 5.

## What changed
- Settings > Units > **Wind speed**: m/s (default), km/h, mph or knots.
- Conversions: 1 m/s = 3.6 km/h = 2.237 mph (exact via 1 mile = 1,609.344 m) = 1.944 kn (1 nautical mile
  = 1,852 m). Wind stays in m/s internally.
- Applied to the wind tile on home, the Wind page (headline and the 24-hour chart, including its scale
  floor), and the week page's day details.
- Unit labels per language: m/s "м/с", km/h "км/ц", mph "миль/ц", knots "зангилаа" in Cyrillic.
- New strings: windKmh, windMph, windKnots, windSpeedTitle.

## Checks
- 71 unit tests pass (1 new: wind conversions and the Cyrillic "36 км/ц" label).
- Emulator (screenshots/wind.png): the Units section with Temperature and Wind speed; the Wind page in km/h,
  chart values included.
