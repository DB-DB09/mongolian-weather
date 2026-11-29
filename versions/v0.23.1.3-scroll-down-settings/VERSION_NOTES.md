# v0.23.1.3-scroll-down-settings

Version 0.23.1.3 (versionCode 48). Date: 2026-11-29.
Feature 0.23.1, traditional script that scrolls down: step 3 of 3 (feature complete).
Release APKs: ../mongolian-weather-releases/v0.23.1.3/.

## What changed
In down mode, the last screens now stack top to bottom:
- **Settings**: sections with vertical headings, option groups as rows (vertical names and descriptions side by side;
  Latin parts like "Material 3" and "°C · m/s" lie flat), the source cards, the AccuWeather key field and the about text.
- **Search**: the location button, then grouped results as rows with vertical place names.
- **Setup**: all four steps, with the title at the top, the theme preview across the width, and the Back / Next controls
  at the bottom. The location step has its intro, the location button, "or" and the search field.
- Helpers that are about text direction rather than layout keep following the script, for example a title and its description
  shown side by side as two vertical columns.

## The whole feature (0.23.1.1 to 0.23.1.3)
| Step | What |
|---|---|
| 0.23.1.1 | The sideways/down setting (traditional script only), vertical text that wraps in bands, the home screen |
| 0.23.1.2 | Detail pages and charts, the week page, the guide, the shared page frame |
| 0.23.1.3 | Settings, search and setup |
Sideways stays the default and is unchanged.

## Checks
- 74 unit tests pass.
- Emulator, traditional script in down mode (screenshots/settings-down.png): Settings scrolled (language and scrolling,
  theme and design, units), search, and setup run again through all four steps, finishing with Ulaanbaatar.
- Release build made; not tested on a real phone.
