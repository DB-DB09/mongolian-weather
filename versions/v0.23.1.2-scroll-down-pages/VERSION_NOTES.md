# v0.23.1.2-scroll-down-pages

Version 0.23.1.2 (versionCode 47). Date: 2026-11-29.
Feature 0.23.1, traditional script that scrolls down: step 2 of 3.

## What changed
In down mode, these pages now stack top to bottom with vertical labels:
- **The shared page frame** (ScreenFrame): a top bar with the back arrow and a vertical title, in place of the side rail.
  It is used by the detail, week, guide and settings pages.
- **Detail pages** (air quality, UV, wind, humidity, sunrise, pressure, visibility): cards, the big value with its
  level, info rows (vertical label on the left, value on the right; values with no Mongolian lie flat), the "About"
  link, and the 24-hour chart.
- **Week page**: the trend scrolls inside its card again, and the day details are laid out as above.
- **Weather guide**: the topic list as rows.
- The explainer pages already scrolled down. Their text is in Cyrillic for traditional script, as before.

## Checks
- 74 unit tests pass.
- Emulator, traditional script in down mode (screenshots/pages-down.png): the air quality page (value, level and advice, PM
  values, chart, scale), the week page (trend and day details), and the guide list.
- Found and fixed before saving: the 24-hour chart still checked the script instead of the layout, so all 24 bars were
  squeezed into the card with their labels running together. It now scrolls inside the card as in Cyrillic and English.
