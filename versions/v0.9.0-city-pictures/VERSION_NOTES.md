# v0.9.0-city-pictures

Date: 2026-11-22

## What changed since v0.8.2
The weather picture's building now follows the place, instead of always being a ger.
Sky, weather, temperature colors and day/night work exactly as before.

| Place | Building |
|---|---|
| Beijing | Temple of Heaven (Hall of Prayer for Good Harvests) |
| Rest of China | Pagoda |
| Moscow | Saint Basil's Cathedral |
| Rest of Russia | White church with golden onion domes |
| Astana | Bayterek tower |
| Rome, rest of Italy | Colosseum |
| London, rest of the UK | Big Ben and Parliament |
| Paris, rest of France | Eiffel Tower |
| Mongolia, Kazakhstan, Inner Mongolia, Buryatia, Tuva, Kalmykia | Ger (as before) |
| Everywhere else | A few houses |

- A city's landmark applies within 40 km of its centre, so searched places work too
  (London, England gets Big Ben; London, Ontario gets the houses).
- Otherwise the country decides. Searched places now keep their country code from
  Open-Meteo. Places with no country (saved by older versions, or named only by
  coordinates) borrow the country of a built-in city within 250 km.
- At night windows light up, the Colosseum's arches glow, the Eiffel Tower turns gold,
  Bayterek's sphere glows and Big Ben's clock face is lit.
- All drawings are made in code (`ui/scene/LandmarkDrawings.kt`); no images were added.
- The debug picture gallery has new pages: landmarks, landmarks-night, landmarks-snow.

## Checks
30 unit tests pass (4 new: famous cities, country fallback, steppe regions keep the ger,
places without a country). On the emulator: all ten drawings checked by day, at night and
in snow (screenshots in `screenshots/`), and searching London, England showed Big Ben on
the home screen under a cloudy sky. One drawing flaw found and fixed during the check:
Parliament's last windows stuck out past the building.
