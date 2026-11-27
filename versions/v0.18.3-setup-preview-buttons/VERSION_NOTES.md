# v0.18.3-setup-preview-buttons

Version 0.18.3 (versionCode 24). Release APKs: ../mongolian-weather-releases/v0.18.3/.

## Bug reported
"when i first install and open then to theme options, setting button does nothing": on setup's theme step, the Settings button did nothing.

## Cause
That button is part of the theme step's small sample home screen (ThemePreview), which shows how the chosen theme and design look. Its Refresh and Settings buttons were real Compose buttons with empty click handlers: they pressed and rippled like working buttons but had nothing to do.

## Fix
- ui/settings/SettingsScreens.kt, ThemePreview: touches are consumed in the Initial pointer pass, before the sample buttons see them, so they no longer press or ripple. The whole preview is one accessibility node labelled "Preview", so screen readers skip the fake controls.
- A "Preview" badge in the sample's top bar says it's only a sample.
- New string: preview ("Жишээ", "Preview", traditional draft "ᠵᠢᠱᠢᠶ᠎ᠡ").

## Checks
- 54 unit tests pass; debug and release builds.
- Emulator, fresh install: on the theme step, pressing and tapping the sample Settings button does nothing visible and stays on the step; the Light theme choice still restyles the preview; the badge shows in English and in vertical traditional script.
- Not yet tried on the user's phone.
