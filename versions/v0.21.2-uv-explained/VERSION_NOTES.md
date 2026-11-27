# v0.21.2-uv-explained

Version 0.21.2 (versionCode 36). Date: 2026-11-27. Part 3 of 4 of the explanations work.

## What changed (UV page, in English and Cyrillic)
- New picture **SHADOW_RULE**: the same person under a low sun (long shadow, "Low") and a high sun
  (shadow shorter than they are, "Very high"), labelled with the app's UV level names and colours.
- New sections:
  - **When it is strongest**: around solar noon (about 12:40–13:10 in Ulaanbaatar all year, as on
    the Sunrise page), so roughly 11:00–15:00; May to August. Includes the shadow rule.
  - **On snow and in the mountains**: reflection from snow, snow blindness and what to do.
  - **Using sunscreen well**: broad-spectrum, how much (a teaspoon for face and neck, 30–35 ml
    for the whole body), when to reapply, not a reason to stay out longer.
  - **Children**: keep babies under 6 months out of direct sun and ask a doctor before using sunscreen on them.
  - **Skin, eyes and medicines**: darker skin is damaged too; some antibiotics (doxycycline) and some acne and
    heart medicines make skin burn faster.
- The sources line adds the US FDA.

## Facts checked on the web (2026-11-27)
- Babies under 6 months: keep them out of direct sun; sunscreen is generally not recommended
  (Canadian, FDA-citing and dermatology sources).
- The shadow rule is common sun-safety advice, but no WHO source for it was found, so the text
  doesn't credit it to the WHO.

## Checks
- 56 unit tests pass.
- Emulator: the whole page in English (screenshots/uv-pages.png). The first version of the picture
  was too faint in the dark theme (shadow on dark ground, an unclear coloured dot); the ground was
  lightened, the shadow darkened and the dot replaced by a coloured label (screenshots/shadow-zoom.png).
