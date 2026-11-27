# v0.20.2-shanghai-lujiazui

Version 0.20.2 (versionCode 33). Date: 2026-11-27. Part 3 of 3 of the foreign cities work.
Release APKs: ../mongolian-weather-releases/v0.20.2/.

## What changed (Shanghai)
- Shanghai had the generic Chinese pagoda. It now has its own picture, **LUJIAZUI**: the Pudong skyline
  seen from the Bund across the Huangpu. The Oriental Pearl Tower stands in front (slanting legs, three
  columns, two pink spheres, a small sphere and a spire). Behind and to the right are Jin Mao Tower (stepped,
  pagoda-like tiers with a spire), the Shanghai World Financial Center (a tapering slab with the opening at
  its top) and the twisting Shanghai Tower, tallest of all, with lower towers along the bank. The river
  fills the front. At night the towers' floors are lit and their lights are reflected in the water.
- The rest of China keeps the pagoda (the test now uses Guangzhou for that). Shanghai and
  Pudong searched by coordinates both get Lujiazui.
- Fix found while checking: the front-tree layer stood trees in the water on waterfront pictures. It is now
  off for Shanghai and the Golden Gate, where water fills the front. Amsterdam's canal houses keep theirs,
  since they stand on the grassy bank in front of the canal (screenshots/wf-check.png).

## Checks
- 56 unit tests pass (Shanghai and Pudong added to the landmark test).
- Emulator: wide view (screenshots/shanghai-wide.png) and nine kinds of weather
  (screenshots/shanghai-nine.png).
- Release build (R8) on the emulator: fresh setup, Shanghai chosen by search, live weather at night
  (screenshots/shanghai-home.png).
- Not tested on a real phone.

## The foreign cities work (v0.20.0 to v0.20.2)
| Version | City | Now |
|---|---|---|
| v0.20.0 | Moscow | Red Square: Saint Basil's, Kremlin wall, Spasskaya Tower, domes; MSU and Moscow City skyline |
| v0.20.1 | Beijing | Larger Temple of Heaven, red wall, cypresses; CBD skyline |
| v0.20.2 | Shanghai | Lujiazui across the Huangpu (new picture) |
