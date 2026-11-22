# v0.13.0-location-setup

Date: 2026-11-22

## What changed since v0.12.0
Setup has a fourth and last step, **Choose your location**, modelled on Breezy Weather's
empty-location screen:

- A large **Use my location** button. It asks for approximate location (only the first time),
  shows "Finding your location…", and opens the home screen following the device.
- Below an "or" divider, a **city search bar**. Results (built-in cities first, then Open-Meteo's)
  appear under it as you type; tapping one opens the home screen for that city.
- Either choice finishes setup, so this step has no Start button; Back still works.
- If permission is refused, the step explains it and offers **Open settings**, and the search
  bar stays available. If the location can't be found, it says so.
- In traditional script, the search bar runs across the top and the location button and
  results follow in columns below it, so results are in view as you type.

Shared with the search screen rather than copied: the permission request, the problem message,
the search bar and the result list. After setup, the search screen opens empty.

New text in all three languages: "Choose your location", the one-line explanation and "or".
The traditional-script versions are drafts like the rest and need a fluent reader's check.

## Checks
33 unit tests pass. On the emulator, from a fresh install each time:
1. Use my location (emulator placed in Rome): permission prompt, then Rome's weather with the
   Colosseum and the following-location icon.
2. Search "Seoul", tap the result: Seoul's weather.
3. Refuse permission: the explanation and Open settings appear; search still works.
4. Traditional script: layout fits the screen; typing shows results below the bar.
Two layout fixes came from these checks: the vertical search bar was cut off at the screen
edge, and its results first appeared off-screen to the right.
Screenshots in `screenshots/`.
