# v0.7.0-smoother-ui

Date: 2026-11-21

A pass over the parts of the interface that felt clunky. The problems were found by
screenshotting every main screen first, in `screenshots/before/`. The results are in
`screenshots/after/`.

## What changed since v0.6.0
- **Settings and setup:** each group of choices (language, theme, design, weather source) is now
  one card with list rows, hairline dividers and radio buttons. Before, every choice was its own
  large card, which made the screen long and heavy.
- **Traditional-script option:** the tall vertical label now has "Монгол бичиг (босоо)" beside
  it, so the row is clear to Cyrillic readers too.
- **City search:** a rounded search bar with a search icon replaces the tall outlined box. Cities
  are one grouped list per country instead of a card per city.
- **Loading:** pulsing placeholder shapes in the layout of the real screen, instead of a spinner
  and a floating "Loading…".
- **Home:**
  - The city name has a ▾, so it reads as tappable.
  - The refresh button is gone, because pull-to-refresh already does that.
  - The hourly card only keeps a rain row when some hour has rain, and its temperature line is
    slimmer.
  - The daily list only shows a rain column when some day has rain.
  - Info tiles size to their content, and a single leftover tile stays half width instead of
    filling the row.
- **Navigation:** screens slide and fade. Opening a screen moves in from the right, and going back
  moves the other way.
- All four designs (Material 3, Linear, Cardboard, Retro) keep their own look in the new lists.
  Vertical script keeps its side-by-side cards.

## Checks
23 unit tests pass. On the Android 37 emulator: home, settings and search before and after;
settings in the light theme and in Cardboard; vertical settings in Retro; and the loading
placeholders, captured on a throttled network.
