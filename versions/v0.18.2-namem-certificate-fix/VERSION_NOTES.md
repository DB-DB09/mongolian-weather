# v0.18.2-namem-certificate-fix

Version 0.18.2 (versionCode 23). Release APKs: ../mongolian-weather-releases/v0.18.2/.

## Bug reported
On a Redmi Note 11 5G (MediaTek, China ROM, MIUI 14 / Android 13): after setup with "Use my location", the app said it couldn't connect to the internet, even after picking a city by hand. The user then found that only the NAMEM source failed; Open-Meteo worked.

## Found on the phone (logcat over USB)
- The app used to discard why a download failed, so v0.18.2 first added a log line per failure (server name and exception only; the URL is left out because it can hold an API key).
- The log showed: `weather.gov.mn: javax.net.ssl.SSLHandshakeException: ... Trust anchor for certification path not found.`
- weather.gov.mn's chain: *.weather.gov.mn → Sectigo Public Server Authentication CA DV R36 → Sectigo Public Server Authentication Root R46 (2021). That root isn't in this phone's system store; the emulator (newer Android) has it. Every TLS failure was shown as the generic "couldn't connect to the internet".

## Fix
- res/raw/sectigo_server_root_r46.pem: the self-signed R46 root, downloaded from Sectigo's AIA link (crt.sectigo.com) and checked by SHA-256 fingerprint 7B:B6:47:A6:2A:EE:AC:88:BF:25:7A:A5:22:D0:1F:FE:A3:95:E0:AB:45:C7:3F:93:F6:56:54:EC:38:F2:5A:06; weather.gov.mn's live chain verifies against it. Valid to 2046-03-21.
- res/xml/network_security_config.xml, referenced from the manifest: for weather.gov.mn (and subdomains) only, trust the system store plus this root. All other sites use the phone's own store unchanged.
- source/WeatherSource.kt: download failures are logged (tag MnWeather, host + exception).
- A "phone is blocking the app" message was tried during diagnosis and removed again; it was the wrong cause.

## Checks
- 54 unit tests pass; release build.
- Real phone (the Redmi above), release build: before the fix NAMEM failed with the trust-anchor error in logcat; after the fix the user confirmed NAMEM loads.
