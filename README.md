# Ash's Xtreme — Android companion app

Native Kotlin + Jetpack Compose app for the 2024 Hero Xtreme 125R, Stallion Black.

## Features
- Futuristic dark UI with neon red and cyan accents.
- Home, Live Speed, Garage and More sections.
- Phone-GPS live speed display while the Live Speed screen is open; no ride recording or trip history.
- Bluetooth scan/connect and advertised GATT service display; protocol functionality remains subject to verification.
- Garage with manually entered odometer, configurable service interval and next-service estimate.
- Editable oil-change history and fuel-fill history (date, litres, amount and manual odometer). Monthly fuel expense is calculated from saved fill-ups.
- PUC, insurance expiry dates and bike-care checklist.
- Records are stored locally on the phone. No Ajjas integration.

## Build
Use Android Studio or the included GitHub Actions workflow (`Build Ash's Xtreme APK`).

## Notes
GPS speed is a phone-GPS estimate, not motorcycle cluster speed. Odometer readings are manually entered and are not read from the cluster.


## Version 1.8 startup intro

- Plays the user-approved, Gemini-watermark-cropped 1080×1920 startup video full-screen with its original audio.
- Hides Android system bars during playback, then restores them when the video finishes.
- Uses the two user-supplied Hero Xtreme 125R product images; the motorcycle itself is not AI-redrawn.
- Bundles the final video locally, so playback does not require internet access.
- The intro ends automatically and returns to the existing Home screen. If video playback fails, the app continues into Home.
