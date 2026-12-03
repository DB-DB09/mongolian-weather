# v0.24.5.2-how-deep-they-go

Version 0.24.5.2 (versionCode 61). Date: 2026-12-03.
Feature 0.24.5, a clearer particle size picture: step 2 of 2 (feature complete).
Release APKs: ../mongolian-weather-releases/v0.24.5.2/ (covers 0.24.3.1 to 0.24.5.2).

## What changed
- Under the particle sizes, a second diagram, "How far they get in": four zones from top to bottom (nose and throat,
  airways, deep in the lungs, blood), redder the deeper they are, and an arrow for each size. PM10's arrow ends in
  the airways; PM2.5's reaches the blood. This draws what the section's text says (US EPA, WHO).
- New strings pmDepthTitle and pmDepthZones (traditional-script texts are drafts).
- Also fixed here, from 0.24.4.2: in traditional script laid down the page, each pollutant row was stretched by its
  vertical name and the vertical "× WHO guideline" text (screenshots/pollutants-traditional-before-fix.png). Now the
  name stands upright beside the bar and the ratio is a short "0.8 × WHO" (after-fix screenshot).

## Checks
- 90 unit tests pass (StringsTest now also checks 6 pollutant names and 4 zones in every language).
- Emulator:
  - English: screenshots/how-deep-english.png (arrows end at "Airways" and "Blood").
  - Cyrillic: explainer-cyrillic.png (hair to scale and the depth diagram), pollutants-cyrillic.png.
  - Traditional script, scroll-down layout: gauge-traditional.png, pollutant rows before and after the fix.
- Not checked: the sideways traditional layout of the air page, a real phone.
