# v0.20.0-moscow-red-square

Version 0.20.0 (versionCode 31). Date: 2026-11-27. Part 1 of 3 of the foreign cities work.

## Request
"okay now moscow and beijing, shanghai as foreign ones looks bare as hell"

## Before
All three were one small building on the generic green hills, with an anonymous grey skyline
behind (screenshots/before-moscow-beijing-shanghai.png: Moscow, Beijing, Shanghai).

## What changed (Moscow)
- The picture is now Red Square looking south. Saint Basil's stands at the end of the square, and to its
  right is the Kremlin wall with its swallowtail merlons and the Spasskaya Tower: clock face, green
  spire and red star. Over the wall are the Senate's green dome, three golden cathedral domes and the white
  Ivan the Great Bell Tower. Paving runs across the square in front. The Kremlin is on the right
  because the home picture puts the building left of centre, and that is how the view looks from the square.
- On the horizon: Moscow State University's stepped tower with its spire, and the glass towers
  of Moscow City (lit floors at night).
- The Kremlin and Saint Basil's are floodlit at night, and the star glows.
- New mechanism: a city can have its own skyline on the far hill (Scenery.cityBackdrop), drawn
  over the generic distant city.
- Debug gallery: new page `--es page wide --es landmark NAME` shows one picture at home-screen
  width by day, at night and in snow.

## Checks
- 56 unit tests pass.
- Emulator: wide view (screenshots/moscow-wide.png) and nine kinds of weather in narrow cells
  (screenshots/moscow-nine.png). On the first try MSU's spire sat behind Spasskaya's and Saint Basil's
  went dark at night; both were fixed before saving.
