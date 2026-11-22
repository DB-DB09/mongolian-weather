# v0.8.2-second-review

Date: 2026-11-22

## What changed since v0.8.1
A second read-through of every file, including the weather pictures, text, manifests,
build files and the v0.8.1 fixes themselves. Fixes:

1. **"Updated" didn't say which day.** It showed only the time (for example "Updated 14:30"),
   so data from days ago looked like today's. It now adds the date ("11-20 14:30") when the
   data isn't from today.
2. **Following location after permission was turned off.** If location permission was revoked
   in Android settings, the app kept the "following" crosshair but could no longer move.
   It now stops following and keeps the last place.
3. **Small:** the weather picture built a new set of conditions on every animation frame;
   it's now built once.

## Looked at and left alone
- The v0.8.1 fixes were re-checked and are correct.
- Rain, snow and stars are sized in screen pixels rather than dp, so they look slightly
  thinner on very high-density screens. Cosmetic; checked visually earlier.
- The debug-only scene gallery is exported only in debug builds, not in release.

## Checks
26 unit tests pass. On the emulator (Android 17), the home screen loads live weather with no crash.
