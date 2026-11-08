# v0.2.2-material-3-design

Date: 2026-11-08 (split out on 2026-11-27). Part 2 of 5 of the designs work.

## What changed since v0.2.1
- First design: **Material 3**. Today's Android look: round corners, and colors from the
  wallpaper on Android 12 and later. It replaces the placeholder in setup and in Settings.
- The chosen design is now a setting (DesignStyle, saved as "design"), and MnWeatherTheme
  applies its colors, typography and shapes.

## How this version was made
v0.3.0-four-designs was built in one step on 2026-11-08. On 2026-11-27 it was split into five
smaller steps so the history shows how the designs were added: v0.2.1 to v0.2.4, then v0.3.0
itself as the fifth. Each of these steps is v0.3.0's code with the later designs taken out;
it was not saved separately at the time. Each one builds and its tests pass, and its theme step
was checked on the Android 37 emulator (screenshots/theme-step.png).

## Checks
14 unit tests pass.
