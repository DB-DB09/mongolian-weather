# v0.13.1-llm-mistake-review

Date: 2026-11-22

## What this is
A review of all code for mistakes that AI-written code commonly makes, checked with scripts
(unused imports, functions and strings), searches (history-style comments, hard-coded text,
string-built URLs, clock reads) and tests that prove the worst finding before and after.

## Fixed
| # | Mistake | Effect | Fix |
|---|---|---|---|
| 1 | Network calls used OkHttp's blocking `execute()` inside a coroutine | Cancelling (picking another city, leaving) didn't stop the download; it held a thread up to the 20 s timeout | Asynchronous call that's cancelled with the coroutine. New test: cancel time 20.15 s before, 0.35 s after |
| 2 | AccuWeather URLs built by gluing the user's key into text | A key with `#`, `&` or a space broke the request silently | Built with OkHttp's URL builder, which encodes every value. Emulator: a key `abc#&x 1` now gets AccuWeather's "key rejected" answer |
| 3 | Home screen read the clock once during drawing | With the app left open, "Now", the hours list and the sun froze | A clock that ticks on each new minute |
| 4 | The "clear sky" list was written twice (scene and landmarks) | Could drift apart | One definition |
| 5 | Screen-reader label "loading" hard-coded in English | Wrong language | Uses the translated text |
| 6 | Search results announced as radio buttons | Misleading to screen-reader users | Choices are radio buttons; plain actions are buttons |
| 7 | Hourly graph line and dots sized in pixels | Thinner on sharper screens | Sized in dp (same look on a typical phone) |
| 8 | City lists rebuilt on every access | Wasted work on each search keystroke | Built once |
| 9 | A test checked elapsed time | Could fail on a slow machine | Checks how many requests were in flight instead |
| 10 | Dead code: 4 unused strings (in 3 languages), 7 unused imports, an unused `ChoiceGroup` function | Clutter | Removed |
| 11 | A comment narrating history ("used to… now…"), `Places` described as Mongolian-only, README file map missing the picture files | Misleading docs | Corrected |

## Looked at and kept
- `fract()` exists in two files (theme texture and scene); two lines each, in unrelated places.
- Rain, snow and stars in the weather picture use pixel sizes; cosmetic, checked visually.
- No compiler warnings. Every API used compiles against the real libraries, so none were made up.

## Checks
34 unit tests pass (1 new: cancelling stops the download). Scans re-run afterwards: no unused
imports, functions or strings. Emulator: Open-Meteo weather loads, and AccuWeather with a messy
key gives the right error, with no crashes.
