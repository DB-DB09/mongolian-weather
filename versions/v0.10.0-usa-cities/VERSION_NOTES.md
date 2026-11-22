# v0.10.0-usa-cities

Date: 2026-11-22

## What changed since v0.9.0
Eight American pictures added to the city and country pictures:

| Place | Picture |
|---|---|
| New York | Statue of Liberty (torch glows at night) |
| San Francisco | Golden Gate Bridge over the bay (deck lights at night) |
| Washington, D.C. | Capitol (stays floodlit at night) |
| Seattle | Space Needle |
| St. Louis | Gateway Arch (drawn as a real catenary curve) |
| Chicago | Willis Tower and neighbours (red antenna lights at night) |
| Los Angeles, Miami, Honolulu | Palm trees and low pastel buildings |
| Rest of the USA | Downtown skyline |

At night, windows in the American pictures light up in a fixed pattern.
Like the others, the drawings are code, not images (`ui/scene/LandmarkDrawings.kt`).
The debug picture gallery has two new pages: usa and usa-night.

## Checks
31 unit tests pass (1 new: each American city, Houston getting the skyline, and London,
Ontario still getting the houses). On the emulator: all eight drawings checked by day and at
night (screenshots in `screenshots/`). Searching New York on the real home screen showed the
Statue of Liberty in fog at night with the torch glowing. One change came from the check:
the Capitol now stays floodlit at night instead of darkening.
