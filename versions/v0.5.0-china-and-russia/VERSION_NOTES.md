# v0.5.0-china-and-russia

Date: 2026-11-08

## What changed since v0.4.0
- 34 built-in cities in Mongolia's neighbours, with their Mongolian names, so Cyrillic search
  finds them:
  - **China (20):** Inner Mongolia first (Хөх хот, Бугат, Ордос, Хайлаар, Эрээн, Улаанхад,
    Шилийн хот, Түнляо), then Бээжин, Шанхай and other large cities.
  - **Russia (14):** Buryatia and the border first (Улаан-Үд, Хиагт, Эрхүү, Чита, Кызыл,
    Горно-Алтайск), Kalmykia's Элст, then Москва and other large cities.
- Traditional-script names are only included where a Mongolian name is well established, such as
  ᠬᠥᠬᠡᠬᠣᠲᠠ for Hohhot and ᠤᠯᠠᠭᠠᠨ ᠦᠳᠡ for Ulan-Ude. Other cities show their Cyrillic name,
  turned sideways, in vertical mode.
- With an empty search box, the search screen lists cities grouped by country: Mongolia, China,
  then Russia.

## Checks
23 unit tests pass, 3 of them new: every city lies inside its country's bounds, there are no
duplicates, and Cyrillic search finds Бээжин, Хөх хот, Москва and Улаан-Үд. On the emulator,
Beijing's live weather loaded, and the Cyrillic language showed Бээжин and the "Оросын хотууд"
section.
