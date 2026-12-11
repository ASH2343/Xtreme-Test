# Ash's Xtreme — Android Alpha

A native Android (Kotlin + Jetpack Compose) companion app concept for the 2024 Hero Xtreme 125R, Stallion Black.

## Current scope
- Futuristic dark UI with neon red and cyan accents.
- Home, Live Speed, Garage, Navigation, and More sections.
- Turn-by-turn navigation: enter a destination (or tap Home/Work/recent) and the app opens Google Maps in two-wheeler mode, with avoid tolls/highways options.
- Bike photo is bundled in the app at `app/src/main/res/drawable-nodpi/bike_hero.jpg` (no internet needed). Replace that file with your own photo (keep the same name).
- On-demand phone-GPS speed display while the Live Speed screen is open and Live GPS is enabled.
- GPS permission request and signal accuracy status.
- No ride recording, no trip history, no route/distance logging, and no Ajjas integration.
- Cluster connection screen is a UI placeholder for the confirmed notification/battery functions; actual Bluetooth protocol implementation and device testing remain future work.

## Build
Open this folder in Android Studio and allow Gradle sync. Build via **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Notes
GPS speed is a phone-GPS estimate, not the motorcycle's instrument-cluster speed. It may be unavailable or inaccurate while stationary, indoors, or with poor satellite reception. Location updates stop when Live GPS is switched off or the Live Speed screen leaves composition. No location data is persisted.
