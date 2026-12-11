# Build Ash's Xtreme APK using only your phone

This project includes a GitHub Actions workflow at `.github/workflows/build-apk.yml`.

1. On your phone, open GitHub in a browser and sign in (create a free account if needed).
2. Create a **new public or private repository** named `ashs-xtreme`.
3. Upload the contents of this ZIP to the repository root (extract the ZIP first if GitHub's mobile upload flow requires individual files; a GitHub mobile app/browser can upload files, or use a browser-based upload client).
4. Open the repository's **Actions** tab and enable workflows if prompted.
5. Select **Build Ash's Xtreme APK**, tap **Run workflow**, and wait for the run to finish.
6. Open the completed workflow run, scroll to **Artifacts**, and download `ashs-xtreme-debug-apk`.
7. Extract the downloaded artifact ZIP; install `app-debug.apk` on your Android phone. Android may ask you to allow installs from that browser/file manager.

This produces a debug APK for personal testing. It is not a Play Store release. The Bluetooth screen is still a placeholder; actual cluster communication has not been implemented or tested.
