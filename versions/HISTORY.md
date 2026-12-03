# Version history

| Version | Date | Summary |
|---|---|---|
| v0.0.1-it-did-not-compile | 2026-11-05 | Original code. No build files, used APIs that don't exist, and never compiled. |
| v0.1.0-now-with-actual-weather | 2026-11-05 | Full rebuild: working app with live weather, weather pictures, vertical traditional script, three themes. 13 tests. |
| v0.2.0-setup-screen | 2026-11-08 | Three-step first-launch setup (language, theme, weather source with stability and accuracy comparison). 14 tests. |
| v0.2.1-design-page-placeholder | 2026-11-08 (split 2026-11-27) | Designs, part 1 of 5: setup's "Theme and design" step with a pinned live preview, and a Design section with a "more designs are on the way" placeholder. Design plumbing with one look. 14 tests. Screenshot included. |
| v0.2.2-material-3-design | 2026-11-08 (split 2026-11-27) | Designs, part 2 of 5: Material 3, the first design, stored as a setting. 14 tests. Screenshot included. |
| v0.2.3-linear-design | 2026-11-08 (split 2026-11-27) | Designs, part 3 of 5: Linear (OLED only), plus theme rules: unsupported designs dimmed, fallback to Material 3. 17 tests. Screenshot included. |
| v0.2.4-cardboard-design | 2026-11-08 (split 2026-11-27) | Designs, part 4 of 5: Cardboard (light only), with paper texture and stacked-box shadows. 17 tests. Screenshot included. |
| v0.3.0-four-designs | 2026-11-08 | Designs, part 5 of 5: Retro (Android 11–style Material 2). The whole step: four designs (Material 3, Linear, Cardboard, Retro) with theme rules and a live preview in setup. 17 tests. |
| v0.4.0-find-my-location | 2026-11-08 | "Use my location" with approximate-location permission, place naming and following. 20 tests. |
| v0.5.0-china-and-russia | 2026-11-08 | 34 built-in cities in China and Russia with Mongolian names; search grouped by country. 23 tests. |
| v0.6.0-kazakhstan | 2026-11-08 | 16 built-in cities in Kazakhstan; 72 built-in cities in total. 23 tests. |
| v0.7.0-smoother-ui | 2026-11-21 | UI clean-up: grouped settings and search lists, search bar, loading placeholders, compact home, screen transitions. Before/after screenshots included. 23 tests. |
| v0.8.0-lighter-apks | 2026-11-21 | Signed release APKs split for arm64 and arm32 (~1.6 MB each, from ~14 MB debug), plus universal. 23 tests. |
| v0.8.1-code-review-fixes | 2026-11-22 | Code review fixes: possible location crash on Android 8–11, location/city race, refresh on return, old data shown as current, AccuWeather "Now" label, sun position. 26 tests. |
| v0.8.2-second-review | 2026-11-22 | Second review: "Updated" shows the date for old data; following stops when location permission is revoked. 26 tests. |
| v0.9.0-city-pictures | 2026-11-22 | City and country pictures: Temple of Heaven, pagoda, Saint Basil's, onion-dome church, Bayterek, Colosseum, Big Ben, Eiffel Tower, ger, town. Screenshots included. 30 tests. |
| v0.10.0-usa-cities | 2026-11-22 | US city pictures: Statue of Liberty, Golden Gate, Capitol, Space Needle, Gateway Arch, Willis Tower, palms, skyline. Screenshots included. 31 tests. |
| v0.11.0-world-and-ulaanbaatar | 2026-11-22 | Twelve more pictures: Tokyo, Japan, Seoul, Korea, Turkey, UAE, Germany, Spain, Amsterdam, Netherlands, Zaisan for Ulaanbaatar, Chinggis statue. 30 pictures in all. Screenshots included. 32 tests. |
| v0.12.0-faster-refresh | 2026-11-22 | Faster refresh: weather no longer waits for location (~10.5 s to ~0.2 s), AccuWeather requests in parallel, crash-safe save off the main thread. Measurements included. 33 tests. |
| v0.13.0-location-setup | 2026-11-22 | Breezy-style location step at the end of setup: Use my location button (permission, then find) or city search. Screenshots included. 33 tests. |
| v0.13.1-llm-mistake-review | 2026-11-22 | Review for common AI-code mistakes: network calls now cancellable (20 s to 0.35 s), URL encoding, ticking clock, accessibility, dead code removed. 34 tests. |
| v0.14.0-namem | 2026-11-22 | NAMEM, Mongolia's national weather service, as a third source: nearest reporting station, 3-hourly and 5-day forecasts, sun times computed in-app. Its air-quality service is still down. 44 tests. |
| v0.15.0-widgets | 2026-11-22 | Home-screen widgets: Clock and weather, Today, Forecast, over the weather picture; refresh themselves every ~30 min. Screenshots included. 44 tests. |
| v0.16.0-detail-pages | 2026-11-22 | Tiles open detail pages (air quality, UV, wind, humidity, sunrise, pressure, visibility) with 24-hour charts; Linear's fixed purple replaced by Material You colours. Screenshots included. 47 tests. |
| v0.17.0-week-and-explainers | 2026-11-22 | Week page (daily trend and day details) and About pages for every measure, incl. air-quality health effects and a mask picture (N95/KN95/FFP2 vs surgical/cloth). Screenshots included. 51 tests. |
| v0.18.0-scenery-and-guide | 2026-11-22/23 | Fuller pictures (scenery layers), 4 new explainer topics + expanded ones, explainer pictures, Weather guide page; widget moon fix. Screenshots included. 54 tests. Released (0.18.0, code 21). |
| v0.18.1-location-settings-fix | 2026-11-27 | Bug fix: "Use my location" now opens the right Android setting (location switch when it's off, app permissions when refused) and continues by itself on return. 54 tests. Released (0.18.1, code 22). |
| v0.18.2-namem-certificate-fix | 2026-11-27 | Bug fix: NAMEM failed on phones without the Sectigo R46 root (seen on a China-ROM Redmi Note 11 5G) and showed "couldn't connect to the internet". The root is now bundled for weather.gov.mn only; download failures are logged. Confirmed on the phone. 54 tests. Released (0.18.2, code 23). |
| v0.18.3-setup-preview-buttons | 2026-11-27 | Bug fix: the Refresh and Settings buttons on setup's theme preview looked real but did nothing; the preview now ignores taps and is labelled "Preview". 54 tests. Released (0.18.3, code 24). |
| v0.19.0-gandan | 2026-11-27 | Mongolian sights 1: Gandan Monastery's Migjid Janraisig temple as a second Ulaanbaatar picture; Ulaanbaatar now changes picture each day. Gallery page for one picture in nine kinds of weather. 55 tests. Screenshot included. |
| v0.19.1-government-palace | 2026-11-27 | Mongolian sights 2: the Government Palace on Sükhbaatar Square with the seated Chinggis Khaan colonnade, a third Ulaanbaatar picture. 55 tests. Screenshots included. |
| v0.19.2-blue-sky-tower | 2026-11-27 | Mongolian sights 3: the Blue Sky Tower, a blue glass sail lit floor by floor at night; a fourth Ulaanbaatar picture. 55 tests. Screenshots included. |
| v0.19.3-darkhan-morin-khuur | 2026-11-27 | Mongolian sights 4: Darkhan gets its Morin Khuur (horse-head fiddle) statue, the first Mongolian city besides the capital with its own picture. 56 tests. Screenshots included. |
| v0.19.4-kharkhorin-erdene-zuu | 2026-11-27 | Mongolian sights 5: Kharkhorin added as a built-in city, with Erdene Zuu Monastery's stupa wall and temple roofs. 56 tests. Screenshots included. |
| v0.19.5-moron-deer-stones | 2026-11-27 | Mongolian sights 6: Mörön gets the Uushigiin Uver deer stones; README updated. 56 tests. Released (0.19.5, code 30). Screenshots included. |
| v0.20.0-moscow-red-square | 2026-11-27 | Foreign cities 1: Moscow becomes Red Square: Saint Basil's, Kremlin wall, Spasskaya Tower, golden domes, Ivan the Great; MSU and Moscow City on the horizon. Wide gallery page. 56 tests. Before/after screenshots included. |
| v0.20.1-beijing-temple-of-heaven | 2026-11-27 | Foreign cities 2: Beijing's Temple of Heaven larger with balustraded terraces, red enclosure wall and cypresses; CBD skyline (China World III, CCTV HQ, CITIC Tower). 56 tests. Screenshots included. |
| v0.20.2-shanghai-lujiazui | 2026-11-27 | Foreign cities 3: Shanghai gets its own picture, the Lujiazui skyline (Oriental Pearl, Jin Mao, SWFC, Shanghai Tower) across the Huangpu; no more trees standing in the water. 56 tests. Released (0.20.2, code 33). Screenshots included. |
| v0.21.0-air-quality-explained | 2026-11-27 | Explanations 1: Air quality gets a particle-size picture and sections on other pollutants, WHO 2021 limits, spring dust storms and exercise on smoggy days. 56 tests. Screenshot included. |
| v0.21.1-pressure-explained | 2026-11-27 | Explanations 2: Pressure gets a highs-and-lows picture and sections on highs and lows, reading the trend, Tosontsengel's world record, boiling at altitude and pressure and health. 56 tests. Screenshots included. |
| v0.21.2-uv-explained | 2026-11-27 | Explanations 3: UV gets a shadow-rule picture and sections on when UV is strongest, snow and mountains, using sunscreen, children, and skin, eyes and medicines. 56 tests. Screenshots included. |
| v0.21.3-humidity-explained | 2026-11-27 | Explanations 4: Humidity gets a dew point comfort scale and sections on the daily change, winter air indoors, what dry air does and ice fog. 56 tests. Released (0.21.3, code 37). Screenshots included. |
| v0.22.1.1-air-quality-source | 2026-11-28 | Sources 1: separate Air quality source setting (Open-Meteo or NAMEM stations); Mongolian AQI converted to US AQI; Open-Meteo stands in, marked, when NAMEM doesn't answer (it didn't while testing). 64 tests. Screenshots included. |
| v0.22.1.2-current-conditions-source | 2026-11-28 | Sources 2: Current conditions can come from NAMEM's nearest station, laid over any forecast; the forecast's own stands in when no reading is fresh (none in Ulaanbaatar today). 66 tests. Screenshots included. |
| v0.22.1.3-data-from | 2026-11-28 | Sources 3: "Data from" lines on home show each part's source and any stand-in. Feature 0.22.1 complete. 69 tests. Released (0.22.1.3, code 40). Screenshot included. |
| v0.22.2.1-fahrenheit | 2026-11-28 | Units 1: Settings > Units > Temperature, °C or °F, applied to home, week, details, setup preview and widgets; the guide stays °C and says so. 70 tests. Screenshots included. |
| v0.22.2.2-wind-units | 2026-11-28 | Units 2: wind speed in m/s, km/h, mph or knots on home, the Wind page and its chart, and the week page. 71 tests. Screenshot included. |
| v0.22.2.3-pressure-units | 2026-11-28 | Units 3: pressure in hPa, mmHg or inHg on home and the Pressure page, with a note that it is sea-level pressure. 72 tests. Screenshot included. |
| v0.22.2.4-distance-precipitation-units | 2026-11-28 | Units 4: visibility in km or mi (one decimal below 10, so fog isn't "0"), precipitation in mm or in. 73 tests. Screenshot included. |
| v0.22.2.5-unit-presets | 2026-11-28 | Units 5: one-tap Metric and Imperial (US) presets. Feature 0.22.2 complete. 74 tests. Released (0.22.2.5, code 45). Screenshots included. |
| v0.23.1.1-scroll-down-home | 2026-11-29 | Scroll down 1: traditional script gets a sideways/down scrolling setting; vertical text wraps in bands; home screen laid out top to bottom in down mode. 74 tests. Screenshots included. |
| v0.23.1.2-scroll-down-pages | 2026-11-29 | Scroll down 2: detail pages, charts, week page and guide stack top to bottom in down mode. 74 tests. Screenshot included. |
| v0.23.1.3-scroll-down-settings | 2026-11-29 | Scroll down 3: Settings, search and setup in down mode. Feature 0.23.1 complete. 74 tests. Released (0.23.1.3, code 48). Screenshot included. |
| v0.23.2.1-fill-gaps | 2026-11-29 | Fill gaps: values the chosen source lacks (NAMEM: humidity, pressure, UV, visibility…) are filled from Open-Meteo, Breezy Weather style, and named under "Data from". 77 tests. Screenshot included. |
| v0.23.3.1-units-page | 2026-11-29 | Units 1: Settings has one Units row that opens a Units page; one rounded card per measure with how its units compare (no loose headings between boxes). 77 tests. Screenshots included. |
| v0.23.3.2-units-explained | 2026-11-29 | Units 2: each card on the Units page explains its units (where they're used, everyday examples), in English and Cyrillic. 78 tests. Screenshot included. |
| v0.23.3.3-unit-converter | 2026-11-29 | Units 3: a converter on the Units page (length, temperature, speed, pressure; e.g. 1 m = 39.37 in = 3.2808 ft). Feature 0.23.3 complete. 81 tests. Released (0.23.3.3, code 52). Screenshot included. |
| v0.24.1.1-hours-for-every-day | 2026-12-03 | Hours for every day 1: Open-Meteo hourly for all 10 forecast days instead of 25 hours; home row and 24-hour charts still show the next day only. 85 tests. Screenshot included. |
| v0.24.1.2-day-page-hours | 2026-12-03 | Hours for every day 2: tapping a day shows that day hour by hour (time, icon, temperature line, chance of rain). 85 tests. Screenshots included. |
| v0.24.1.3-later-hours-filled | 2026-12-03 | Hours for every day 3: hours past the chosen source's last one (AccuWeather 12 h, NAMEM a few days) come from Open-Meteo, named "Later hours" under "Data from". Feature 0.24.1 complete. 87 tests. Released (0.24.1.3, code 55). Screenshots included. |
| v0.24.2.1-every-hour-every-day | 2026-12-03 | Every hour of every day: hours NAMEM doesn't give (between its 3-hour steps, before its forecast starts, after its last) come from Open-Meteo, so every day has 24 hours. "Other hours: Open-Meteo" under "Data from". 87 tests. Released (0.24.2.1, code 56). Screenshots included. |
| v0.24.3.1-unbroken-lines | 2026-12-03 | Traditional script: labels in a row share the tallest height, so the temperature lines in the hourly row and the week trend no longer crack. 87 tests. Before/after screenshots. |
| v0.24.4.1-aqi-gauge | 2026-12-03 | Air quality page 1: a Breezy Weather-style gauge (270° arc in the AQI bands, filled to the present index, number in the middle). 87 tests. Screenshot included. |
| v0.24.4.2-pollutant-bars | 2026-12-03 | Air quality page 2: all six pollutants (PM2.5, PM10, O₃, NO₂, SO₂, CO) with bars against the WHO 2021 guideline, Breezy Weather style. Feature 0.24.4 complete. 90 tests. Screenshots included. |
| v0.24.5.1-hair-to-scale | 2026-12-03 | Particle sizes 1: the hair drawn end on with one PM10 and a row of 28 PM2.5 particles inside it, to scale, with a key. 90 tests. Before/after screenshots. |
| v0.24.5.2-how-deep-they-go | 2026-12-03 | Particle sizes 2: a diagram of how far PM10 and PM2.5 get into the body (nose and throat → airways → lungs → blood); compact pollutant rows in scroll-down traditional script. Feature 0.24.5 complete. 90 tests. Released (0.24.5.2, code 61). Screenshots included. |
| v0.24.6.1-air-line-chart | 2026-12-03 | Air chart 1: the air quality 24-hour chart is a line like the temperature's, coloured by AQI level. 90 tests. Before/after screenshots. |
| v0.24.6.2-chart-setting | 2026-12-03 | Air chart 2: a Charts section in Settings to choose the air quality chart style, Line (default) or Bars. Feature 0.24.6 complete. 90 tests. Screenshots included. |
| v0.24.7.1-epa-particle-picture | 2026-12-03 | The US EPA's particle size picture (public domain, credited) replaces the drawn hair circle, with a key in the page's language; the depth diagram stays. 90 tests. Released (0.24.7.1, code 64). Screenshots included. |

Each folder's VERSION_NOTES.md has the details. Each folder is a full copy of the project
without build output. From v0.1.0 on, each one builds directly with `./gradlew assembleDebug`
or `./gradlew testDebugUnitTest`. On another computer, edit `local.properties` in the folder
to point at that computer's Android SDK.
