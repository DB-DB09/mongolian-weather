# v0.17.0-week-and-explainers

Date: 2026-11-22

## What changed since v0.16.0

### Week page, like Breezy Weather's daily page
Tapping a day on the home screen (a row, or a column in traditional script) opens it:
- a trend across all forecast days: name, icon, highs and lows joined day to day, and the
  chance of precipitation; tapping a column selects that day, and the strip scrolls to keep the
  selected day in view (also when opened on a later day);
- the selected day: high and low, condition, feels-like range, chance and amount of
  precipitation, strongest wind with its direction, maximum UV, sunrise, sunset and daylight.
New daily data: Open-Meteo's apparent temperature range, precipitation sum, maximum wind and
dominant direction; AccuWeather's RealFeel range, total liquid and the windier half-day;
NAMEM's feels-like and wind.

### About pages behind every detail page
Each detail page starts with an "About" link to a page explaining the measure.
- **Air quality:** what the AQI number means; what PM2.5 and PM10 are and where Ulaanbaatar's
  come from; short- and long-term effects and who is most at risk; which masks help, with a
  drawn picture (an N95/KN95/FFP2 respirator, recommended, beside a surgical or cloth mask with
  air escaping round its edges, not enough), how to fit one, and who shouldn't rely on one;
  what to do indoors.
- **UV, wind, humidity, pressure, visibility, sunrise:** what each is, how to read it, and for
  UV the health effects and protection.
- Health statements follow the WHO, the US EPA and the US CDC/NIOSH; every page lists its sources.
- Traditional script shows the Cyrillic text, with a note in traditional script saying so. Long
  health advice needs a fluent writer of the script, and wrong advice would be worse than none.
- The daylight figures on the sunrise page (about 8 h 25 min to about 16 h in Ulaanbaatar) were
  checked with the app's sun calculation, and a test keeps them checked.

## Checks
51 unit tests pass (4 new: every page has an explainer in both languages with matching
structure, masks only on the air page, Ulaanbaatar's solstice daylight, Open-Meteo's new daily
values). Emulator: week page by tapping days (short names, selection kept in view), air quality
About page with the mask picture, and the traditional-script note; release build opens the
week page with live data. Screenshots in `screenshots/`.
Release APKs: `../mongolian-weather-releases/v0.17.0/`.
