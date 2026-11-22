# v0.18.0-scenery-and-guide

Version 0.18.0 (versionCode 21). Release APKs: ../mongolian-weather-releases/v0.18.0/ (about 1.8 MB each).
First saved as v0.18.0-scenery-and-guide-wip when a usage limit was reached; finished the next day.

## Pictures (ui/scene/Scenery.kt, new)
- Every scene now has layers: mountains (steppe and Ulaanbaatar), a distant city or ger camp, trees by season, herds, street with moving cars and lamps, birds.
- Ulaanbaatar: apartment blocks and power-station chimneys with smoke when cold.
- Steppe: larches, distant gers with stove smoke, sheep and goats, an ovoo, a dirt track, three horses at a hitching line, grass and flowers or snow drifts; the ger has a solar panel and satellite dish.
- Night: lit windows, city glow, lamp glow, headlights.
- Things in front keep clear of each landmark (Landmark.reach); nothing stands in the water at Golden Gate or the Amsterdam canal.

## Explanations
- 4 new topics: Cold and heat (frostbite times, hypothermia, layers, heat illness), Precipitation (chance, amounts, floods, lightning), Dangerous weather (dzud, blizzards, dust, floods, ice), About forecasts.
- Existing 7 topics expanded (AQI advice per level, winter inversion, carbon monoxide, UV scale, clouds, vitamin D, Beaufort speeds, dust storms, humidity in heat, altitude, ice fog, driving, solar noon).
- Pictures drawn in code: AQI and UV color keys, frostbite time chart, three-layer clothing figure (plus the existing mask picture).
- New "Weather guide" page (card at the end of home) lists all 11 topics; the week page links to Precipitation and Cold and heat.
- Traditional script still shows the explainers in Cyrillic; the 4 new traditional titles are drafts.

## Checks
- 54 unit tests pass (new: both languages share structure and pictures for all topics; topic titles in every language; Ulaanbaatar solar noon 12:35–13:12 all year).
- Checked on the emulator: gallery (day, night, seasons), Ulaanbaatar home at night, guide page, Cold and heat page.
- Widgets checked with the new scenery. Found and fixed: on the clock widget the moon covered the minus sign of the temperature (screenshots/widgets-before-moon-fix.png). SceneSpec gained sunX; the clock widget puts the sun or moon in the middle. The forecast widget leaves out Ulaanbaatar's chimney smoke, which ran behind its rows.
- Vertical (traditional) script: the guide card, guide list and an explainer page (Cyrillic text with the AQI key) checked.
- Release build (minified) installed on the emulator: home with Darkhan (steppe at night), guide and "Dangerous weather" opened with no crash.
- Numbered list items ("• 1. …") now show the number instead of a bullet.
