# v0.6.0-kazakhstan

Date: 2026-11-08

## What changed since v0.5.0
- 16 built-in cities in Kazakhstan, listed after Russia in search. The east comes first, nearest
  Bayan-Ölgii (Өскемен, Семей, Павлодар), then Астана, Алматы and other large cities.
- Names are in Cyrillic, which also matches how Kazakh is written. No traditional-script city
  names were added, because none are well established in Mongolian. The section heading has a
  draft traditional form, ᠬᠠᠰᠠᠭ ᠤᠨ ᠬᠣᠲᠠ ᠨᠤᠭᠤᠳ.
- Built-in cities now total 72: Mongolia 22, China 20, Russia 14, Kazakhstan 16. Anywhere else
  can still be found by Latin-spelling search or "Use my location".

## Checks
23 unit tests pass. The country-bounds test now covers Kazakhstan, and the search test also finds
Алматы and Өскемен. On the emulator, "Казахстаны хотууд" was listed and Алматы's live weather
loaded.
