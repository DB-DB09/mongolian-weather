# v0.2.1-design-page-placeholder

Date: 2026-11-08 (split out on 2026-11-27). Part 1 of 5 of the designs work.

## What changed since v0.2.0
- Setup step 2 is now "Theme and design". The title and a sample of the home screen stay
  pinned at the top (at the left in vertical script) while the choices scroll, so every tap
  shows its effect at once.
- The sample now has a top bar and Refresh and Settings buttons, so a design's buttons can be
  seen later. (They are only a picture; v0.18.3 later made that clear.)
- A Design section, in setup and in Settings, holds a dimmed placeholder: "More designs are on
  the way."
- The design plumbing is in place but has only one look: ui/theme/Design.kt gives every screen
  its shapes, borders and buttons through LocalDesign (designSurface, DesignButton, ButtonText,
  TopBarSurface), set to the same look as v0.2.0. Nothing is stored yet.
- New string: designsComing (the traditional-script text is a draft).

## How this version was made
v0.3.0-four-designs was built in one step on 2026-11-08. On 2026-11-27 it was split into five
smaller steps so the history shows how the designs were added: v0.2.1 to v0.2.4, then v0.3.0
itself as the fifth. Each of these steps is v0.3.0's code with the later designs taken out;
it was not saved separately at the time. Each one builds and its tests pass, and its theme step
was checked on the Android 37 emulator (screenshots/theme-step.png).

## Checks
14 unit tests pass (as in v0.2.0).
