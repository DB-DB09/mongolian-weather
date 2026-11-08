# v0.3.0-four-designs

Date: 2026-11-08

Part 5 of 5 of the designs work. On 2026-11-27 this version was split into five smaller steps
for the history: v0.2.1-design-page-placeholder, v0.2.2-material-3-design, v0.2.3-linear-design
and v0.2.4-cardboard-design, then this one, which adds the fourth design, **Retro**. Those four
were made afterwards from this version's code by taking the later designs out. The notes below
are the original ones and describe all the designs work since v0.2.0.

## What changed since v0.2.0
- Four selectable designs, which change shapes, borders, shadows, colors, fonts and buttons
  across the whole app:
  - **Material 3**, for every theme. The previous look, with wallpaper colors on Android 12+.
  - **Linear**, OLED theme only. Thin borders, small corners, a single indigo accent and tight
    headings, in the style of modern web apps.
  - **Cardboard**, light theme only. Kraft-paper colors and faint paper fibers, small corners,
    hard offset "stacked box" shadows, serif headings and stamped monospace labels.
  - **Retro**, for every theme. Android 11–era Material 2: 4dp corners, drop shadows,
    CAPITAL wide-tracked buttons, a colored app bar, and fixed blue and teal colors.
- Setup step 2 is now "Theme and design". A pinned preview at the top (at the left in vertical
  script) updates instantly whenever a theme or design is tapped.
- Designs the chosen theme doesn't support are dimmed and say which theme they need.
  Switching to an unsupported theme falls back to Material 3.
- Settings has a Design section.

## Checks
17 unit tests pass, 3 of them new for the theme and design rules. All four designs were
checked on the Android 37 emulator in setup and on the home screen, along with the fallback
rule and the design step in vertical traditional script.
