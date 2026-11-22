# v0.8.1-code-review-fixes

Date: 2026-11-22

## What changed since v0.8.0
A read-through of every source file for code that is logically wrong. Fixes:

1. **Crash risk on Android 8–11 (location).** With only approximate-location permission,
   Android before 12 refuses the GPS provider and throws a SecurityException. The app tried
   GPS when the network provider gave nothing, which would crash it. GPS is now only used on
   Android 12 and later, and a refused provider counts as "no location" instead of crashing.
   Not reproduced: the only emulator here runs Android 17. This fix follows Android's
   documented permission rules.
2. **"Use my location" could override a chosen city.** If a city was tapped while the
   location search was still running, the search finished afterwards and replaced the city.
   Picking a city now cancels the search.
3. **No refresh when returning to the app.** Weather was only fetched when the app process
   started. Opening it again from recents hours later showed old data. It now refreshes
   whenever the app comes to the foreground; data under 30 minutes old is kept, which saves
   AccuWeather quota.
4. **Old data shown as current.** Saved data from hours or days earlier labelled its first
   hour "Now" and showed past days, including yesterday's high and low in the hero. Hours that
   have ended and days before today are now dropped before display.
5. **"Now" with AccuWeather.** AccuWeather's hourly list starts at the next hour, but the first
   entry was always labelled "Now". "Now" is now shown only for the hour under way.
6. **Sun position.** The sunrise tile placed the sun at the time of the last fetch, not the
   current time.
7. **Smaller:** the loading placeholder's pulse no longer redraws the whole layout every frame,
   and both weather sources share one network client.

## Looked at and left alone
- AccuWeather icon 25 ("Sleet") maps to hail. Breezy Weather does the same, so it was kept.
- The search box keeps its last text when reopened.

## Checks
26 unit tests pass (3 new: hours that ended, days before today, fresh data unchanged).
On the emulator (Android 17): setup, live weather with "Now" on the current hour, and
leaving and returning to the app all work with no crash.
