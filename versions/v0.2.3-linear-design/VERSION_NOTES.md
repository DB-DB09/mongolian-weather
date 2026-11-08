# v0.2.3-linear-design

Date: 2026-11-08 (split out on 2026-11-27). Part 3 of 5 of the designs work.

## What changed since v0.2.2
- Second design: **Linear**, for the OLED black theme only. Thin borders, small corners, a
  single indigo accent, a slight top highlight on cards and tight headings, in the style of
  modern web apps.
- Theme rules: a design can need a particular theme. Designs the chosen theme doesn't support
  are dimmed and say which theme they need ("Needs the OLED black theme"). Switching to an
  unsupported theme falls back to Material 3, also when settings are loaded.
- New test file DesignTest.kt for these rules.

## How this version was made
v0.3.0-four-designs was built in one step on 2026-11-08. On 2026-11-27 it was split into five
smaller steps so the history shows how the designs were added: v0.2.1 to v0.2.4, then v0.3.0
itself as the fifth. Each of these steps is v0.3.0's code with the later designs taken out;
it was not saved separately at the time. Each one builds and its tests pass, and its theme step
was checked on the Android 37 emulator (screenshots/theme-step.png).

## Checks
17 unit tests pass, 3 of them new.
