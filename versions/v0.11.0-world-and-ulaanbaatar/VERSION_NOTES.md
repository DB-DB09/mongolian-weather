# v0.11.0-world-and-ulaanbaatar

Date: 2026-11-22

## What changed since v0.10.0
Twelve more pictures, 30 in total:

| Place | Picture |
|---|---|
| Tokyo | Tokyo Tower (lit at night) |
| Rest of Japan | Torii gate with Mount Fuji |
| Seoul | N Seoul Tower on Namsan (lit at night) |
| Rest of South Korea | Palace gate, like Gwanghwamun |
| Istanbul, Turkey | Domed mosque with four minarets (floodlit at night) |
| Dubai, UAE | Burj Khalifa with neighbouring towers |
| Berlin, Germany | Brandenburg Gate with the Quadriga |
| Barcelona, Spain | Sagrada Família |
| Amsterdam | Gabled canal houses reflected in the canal |
| Rest of the Netherlands | Windmill with turning sails; tulips in mild weather by day |
| Ulaanbaatar (within 20 km) | Zaisan memorial on its hill |
| Around Tsonjin Boldog (within 15 km) | Chinggis Khaan equestrian statue |

- **Ulaanbaatar no longer shows the ger.** It's the default city, so this is the picture most
  people see first. Ulaanbaatar and the statue use small radii so nearby towns, such as
  Zuunmod 24 km away, keep the ger.
- Hills under buildings (Zaisan, Namsan) take the season's land color, green in summer and
  snowy in winter, a shade darker so they still show.
- The windmill's sails turn with the scene's animation.
- The debug gallery now pages through all pictures, nine per screen, by day, at night or in snow.

## Fixes found while checking on the emulator
- Zaisan's hill stayed brown under snow; it now follows the season.
- The Chinggis statue almost vanished against snow; its steel and base are now darker.
- The canal water and San Francisco's bay stopped short of the screen edge; they now reach it.
- An older test used Tokyo as an example of a place with no picture; it now uses Nairobi.

## Checks
32 unit tests pass (1 new covering every new city and country, Ulaanbaatar and the statue).
All twelve drawings checked by day, at night and in snow on the emulator; Ulaanbaatar checked on
the real home screen (a clear -13° night). Screenshots in `screenshots/`.
