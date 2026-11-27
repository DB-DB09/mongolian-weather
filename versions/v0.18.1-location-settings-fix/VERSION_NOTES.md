# v0.18.1-location-settings-fix

Version 0.18.1 (versionCode 22). Release APKs: ../mongolian-weather-releases/v0.18.1/.

## Bug reported
"on setup screen it doesn't go to setting": in setup's location step (and the search screen), "Use my location" didn't lead to the Android setting that would fix the problem.

## Found on the emulator
1. With location switched off on the device, the app only said "Check that location is turned on", with no button to the setting.
2. After allowing the permission in Android's app settings and coming back, the note still said permission was off; the user had to tap "Use my location" again.

## Fix
- LocationProblem gained LOCATION_OFF (LocationFinder.isLocationOn()). Its note says location is off and has a "Turn on location" button that opens Android's location settings.
- "Open settings" (permission refused) still opens the app's settings page.
- If a phone lacks either settings page, the button opens the main settings instead of doing nothing.
- On returning from settings, the app tries again by itself: setup finishes as soon as the location is found.
- New strings: locationOff, turnOnLocation (Cyrillic, English, traditional draft).

## Checks
- 54 unit tests pass.
- Emulator, debug and release: location off → Turn on location → Location settings → switched on → Back → place found, setup finished. Permission refused twice → Open settings → app settings → permission granted → Back → place found, setup finished.
- Not tested on a real phone. Phone makers' settings pages can differ, hence the fallback.
