# v0.8.0-lighter-apks

Date: 2026-11-21

## What changed since v0.7.0
- Release builds are signed and split by phone processor:

  | APK | Size | Version code |
  |---|---|---|
  | arm64-v8a (64-bit phones) | 1664 KB | 82 |
  | armeabi-v7a (32-bit phones) | 1664 KB | 81 |
  | universal (any device) | 1716 KB | 80 |

- A debug build is about 14 MB. The release build is about 1.7 MB because R8 removes unused
  code and resources. Splitting by processor saves only about 27 KB more, because the app has
  one small native library (`libandroidx.graphics.path.so`, 7–11 KB per processor, pulled in by
  AndroidX graphics) and is otherwise processor-independent code.
- A release signing key was created outside the project (`../mongolian-weather-signing/`),
  so snapshots never contain it.
- The app's version is now 0.8.0. It had been left at 0.1.0 since the rebuild.
- Debug builds are unchanged: still one APK.

## Checks
23 unit tests pass. All three APKs verify with apksigner, are signed by the same certificate
(SHA-256 c99dd12c…a4a705), and report the expected processor and version code.

The arm64 APK was installed on the Android 37 emulator, which runs it through ARM translation.
Setup, live weather, settings and changing city all worked, with no errors from the code
shrinking. The universal APK also installed. The arm32 APK couldn't be run, because the
emulator only supports 64-bit apps. It needs a check on a real 32-bit phone.

The built APKs are copied to `../mongolian-weather-releases/v0.8.0/`.
