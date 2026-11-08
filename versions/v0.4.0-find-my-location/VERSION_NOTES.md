# v0.4.0-find-my-location

Date: 2026-11-08

## What changed since v0.3.0
- "Use my location" at the top of city search.
  - Asks only for approximate location (ACCESS_COARSE_LOCATION), which is enough for weather.
  - Uses Android's own LocationManager and Geocoder, so it needs no Google Play services or key.
  - Uses a recent fix (under 10 minutes old) right away. Otherwise it asks for a fresh fix,
    giving up after 12 seconds and falling back to the last known position.
  - Names the place with a built-in city when one is within 25 km, so Mongolian cities keep their
    proper names. Otherwise it uses the device geocoder, and failing that the coordinates
    (e.g. "47.92°N 106.92°E").
- Following: after "Use my location", each refresh checks the position again and moves the
  forecast if the phone has moved more than 2 km. A crosshair icon replaces the pin while
  following. Choosing a city by hand turns following off.
- If permission is refused, the app explains why and offers a button into Android's app settings.
  If location is off or nothing answers, it says so.

## Checks
20 unit tests pass, 3 of them new (distance, nearest city, coordinate labels). On the Android 37
emulator: the permission dialog offered approximate location only, refusing showed the
explanation, Berlin was named by the geocoder, and Ulaanbaatar was matched to the built-in city
about 5 seconds after tapping. Picking Darkhan turned following off.

## Known limits
- Built-in cities with Cyrillic and traditional-script names still cover Mongolia only. Other
  places are found by Latin-spelling search or by location.
- Finding a location first took about 30 seconds. The cause was trusting a location's
  wall-clock time, which can be wrong. It now uses Android's elapsed-time clock and an overall
  time limit.
