# v0.24.5.1-hair-to-scale

Version 0.24.5.1 (versionCode 60). Date: 2026-12-03.
Feature 0.24.5, a clearer particle size picture: step 1 of 2.

## What changed
- The picture in "What PM2.5 and PM10 are" (air quality explanation) is redrawn. Before (screenshots/before-air-pages.png,
  from v0.21.0): a brown strip for the hair with two small dots beside it, which testers found hard to read.
- Now the hair is seen end on, cut across, as a circle 70 µm wide, and the particles are drawn inside it at the same
  scale: one PM10 particle (10 µm) and a row of 28 PM2.5 particles (2.5 µm) running from edge to edge.
  Under it: "28 PM2.5 particles side by side are as wide as one hair." and "All drawn to the same scale."
- A key beside the picture: colour, name and size, and where each comes from (PM10: dust, pollen; PM2.5: smoke, soot).
- The labels are now ordinary text beside the drawing instead of text drawn into it.
- New strings pmAcross, pm10Kind, pm25Kind, toScale (the traditional-script page shows the Cyrillic explanation, as
  before; its own drafts exist for completeness).

## Checks
- 90 unit tests pass (drawing only; no new tests).
- Emulator, English (screenshots/particle-sizes.png and the zoom): 28 dots span the circle exactly.
- Not checked: Cyrillic on the emulator, a real phone.
