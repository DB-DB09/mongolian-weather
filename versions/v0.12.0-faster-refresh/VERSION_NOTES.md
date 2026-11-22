# v0.12.0-faster-refresh

Date: 2026-11-22

## Measured first (release build, Android 17 emulator)
| What | Time |
|---|---|
| Cold start to first frame | about 1.2 s (software-rendered emulator) |
| Reading settings at start | 0.3–0.7 ms |
| Reading saved weather at start | 1.3–8 ms |
| Open-Meteo refresh (forecast and air quality together) | 130–180 ms; 550 ms for the first one |
| Saving weather | under 1 ms, but on the main thread |
| Refresh while following location, no fresh fix | **10.4 s before the download even started** |

Storage was already fast, and the Open-Meteo download is a single round trip, so the work went
where the time actually went.

## What changed since v0.11.0
1. **Following location no longer delays the weather.** Finding the device now runs alongside
   the download for the place already shown. Only if the device has moved more than 2 km does
   the app switch place and fetch again.
2. **AccuWeather's three requests run at the same time** (current, daily, hourly): one network
   wait instead of three.
3. **Naming a new place** asks for the English and Mongolian names at the same time.
4. **Saving weather** happens after it's shown, off the main thread, and through Android's
   AtomicFile, so a crash or full storage mid-write can't leave a broken file.

## Results (same emulator, same conditions)
| What | Before | After |
|---|---|---|
| Following, location silent (12 s limit) | weather after ~10.5 s | weather after 0.17–0.25 s |
| Following, device moved to Darkhan | — | switched place and weather in 0.14 s |
| AccuWeather with 400 ms per request (unit test) | ~1.2 s | ~0.4 s, all three requests in flight together |

Restarting offline still shows the saved weather, so the new save path is read back correctly.
APK sizes are unchanged (about 1.6–1.7 MB). Compose's startup profile was already included
through profileinstaller, so nothing was needed there.

## Checks
33 unit tests pass (1 new: AccuWeather requests run together). Timing logs used for the
measurements were removed before this snapshot.

Release APKs for this version: `../mongolian-weather-releases/v0.12.0/`.
