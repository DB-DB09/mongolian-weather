# v0.19.0-gandan

Version 0.19.0 (versionCode 25). Date: 2026-11-27. Part 1 of the Mongolian sights work.

## Request
"search web to find any notable sight of mongolian cities, and add more types of picture to
ulaanbaatar, make sure to do subversions for each pictures"

## Research (web search, 2026-11-27)
Sights checked for Ulaanbaatar: Gandan Monastery, Sükhbaatar Square with the Government Palace,
and the Blue Sky Tower. For other cities: Darkhan's Morin Khuur statue, Kharkhorin's Erdene
Zuu Monastery, and the Uushigiin Uver deer stones near Mörön. Sources included Wikipedia
(Gandan Monastery, Sükhbaatar Square, Government Palace, Erdene Zuu), Lonely Planet and
travel guides. One picture per sub-version, starting with this one.

## What changed
- New picture **GANDAN**: Migjid Janraisig Süm at Gandan Monastery, Mongolia's main monastery.
  Its tall white temple houses the 26.5 m Avalokiteśvara statue. Drawn as white walls with tall
  windows in red frames, a red door, a two-tiered Chinese-style roof (the sources mention
  Mongolian, Tibetan and Chinese styles) and a golden ganjir on top, between two white stupas.
  Floodlit at night, with lit windows. Uses the Ulaanbaatar surroundings (mountains, apartments,
  power station).
- **Ulaanbaatar now has more than one picture.** It shows one a day, in turn (Zaisan, then
  Gandan), chosen by date so the home screen and widgets agree all day. Landmarks.forPlace takes
  the date; the home screen picks again when the day changes.
- Debug gallery: new page `--es page one --es landmark NAME` shows one picture in nine kinds
  of weather (screenshots/gandan.png).
- New test: Ulaanbaatar shows every one of its pictures in turn, and the same day always gives the same one.

## Checks
- 55 unit tests pass.
- Emulator: Gandan in clear, partly cloudy, cloudy, rain, snow, fog, clear night, freezing
  night and a night thunderstorm (screenshots/gandan.png).
