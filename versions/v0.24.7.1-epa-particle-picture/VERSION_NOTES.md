# v0.24.7.1-epa-particle-picture

Version 0.24.7.1 (versionCode 64). Date: 2026-12-03.
Feature 0.24.7, a real picture of particle sizes: step 1 of 1 (feature complete).
Release APKs: ../mongolian-weather-releases/v0.24.7.1/ (covers 0.24.6.1 to 0.24.7.1).

## What changed
- The drawn hair circle (0.24.5.1, screenshots/before-drawn-hair.png) still didn't read well to testers, so "What
  PM2.5 and PM10 are" now shows the US EPA's particle size picture: a human hair (50–70 µm), fine beach sand (90 µm),
  PM10 (blue, < 10 µm: dust, pollen, mould) and PM2.5 (red, < 2.5 µm: combustion particles).
  - Source: https://www.epa.gov/pm-pollution/particulate-matter-pm-basics, file
    /sites/default/files/2016-09/pm2.5_scale_graphic-color_2.jpg (1950×1361, CMYK). The page shows no other credit;
    EPA web content is public domain unless marked otherwise. In the app it is credited under the picture and in
    Settings → About ("Particle size picture: US EPA (public domain)").
  - Stored as res/drawable-nodpi/epa_pm_sizes.jpg: converted to sRGB, 1100 px wide, 104 KB.
- The picture's labels are English, so a key follows in the page's language: fine beach sand 90 µm, human hair
  50–70 µm, PM10 10 µm (dust, pollen), PM2.5 2.5 µm (smoke, soot), coloured as in the picture; then "28 PM2.5
  particles side by side are as wide as one hair."
- "How far they get in" (0.24.5.2) stays; its arrows are now blue (PM10) and red (PM2.5), as in the picture.
- "All drawn to the same scale" is gone (the picture is an illustration, not to scale). New strings beachSand,
  epaCredit (traditional-script texts are drafts).

## Checks
- 90 unit tests pass.
- Emulator, English (screenshots/epa-picture-and-key.png, how-deep.png).
- Not checked: Cyrillic and traditional script for this step, a real phone.
