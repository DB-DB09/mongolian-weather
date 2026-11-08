# Version history

| Version | Date | Summary |
|---|---|---|
| v0.0.1-it-did-not-compile | 2026-11-05 | Original code. No build files, used APIs that don't exist, and never compiled. |
| v0.1.0-now-with-actual-weather | 2026-11-05 | Full rebuild: working app with live weather, weather pictures, vertical traditional script, three themes. 13 tests. |
| v0.2.0-setup-screen | 2026-11-08 | Three-step first-launch setup (language, theme, weather source with stability and accuracy comparison). 14 tests. |

Each folder's VERSION_NOTES.md has the details. Each folder is a full copy of the project
without build output. From v0.1.0 on, each one builds directly with `./gradlew assembleDebug`
or `./gradlew testDebugUnitTest`. On another computer, edit `local.properties` in the folder
to point at that computer's Android SDK.
