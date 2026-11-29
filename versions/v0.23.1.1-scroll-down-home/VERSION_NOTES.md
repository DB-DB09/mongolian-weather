# v0.23.1.1-scroll-down-home

Version 0.23.1.1 (versionCode 46). Date: 2026-11-29.
Feature 0.23.1, traditional script that scrolls down: step 1 of 3.

## Request
"now i want to experiment with my traditional mongolian script version, my friend and tester said it would be
bit more usable if it scrolls down instead of side way"

## What changed
- New setting, shown only when the language is traditional script: **scrolling, sideways ⇆ (default, the
  classic layout) or down ⇅ (experimental)**. Letters stay vertical either way; down stacks the cards top to bottom
  like the Cyrillic and English layouts.
- Until now one switch (the script) decided both how letters run and how pages scroll. That is now two things:
  the script's `vertical`, and a new `LocalSideways` for the page layout. Layout choices use `sideways()`.
- **Vertical text that wraps in bands** (VerticalText). With a height limit (sideways pages) it works exactly as before.
  Without one (pages that scroll down), lines are 220 dp long. When the columns fill the available width, the text
  continues in a new band below, so a long paragraph becomes a block of columns rather than one endless column.
- In down mode, text with no Mongolian letters in it (temperatures, times, units, "Open-Meteo") lies flat, and
  Mongolian text stands vertical (ScriptText). Sideways mode is unchanged.
- **Home screen** in down mode: the top bar with a vertical place name; the hero with the temperature and,
  beside each other, the condition, feels-like, high and low; the hourly and daily cards (day rows grow to fit
  vertical day names); the tiles; the guide link; and "Updated" and "Data from" as a row of vertical labels.
- Other screens (details, week, guide, settings, search, setup) still use the sideways layout in this step;
  0.23.1.2 and 0.23.1.3 convert them.
- New strings: scrollTitle, scrollSideways, scrollSidewaysDesc, scrollDown, scrollDownDesc. The traditional ones
  are drafts (гүйлгэх чиглэл, хажуу тийш, зүүнээс баруун, доош (туршилт), дээрээс доош) to be checked.

## Checks
- 74 unit tests pass. The first build failed StringsTest because the traditional strings had been written in Cyrillic
  as placeholders; they are now traditional-script drafts.
- Emulator, traditional script, fresh install: the setting in Settings (screenshots/scroll-setting.png); home
  sideways (first frame) and down (the rest), scrolled top to bottom (screenshots/home-down.png).
