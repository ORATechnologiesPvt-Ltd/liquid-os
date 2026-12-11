# Custom Cars Drive — BLINK

Android wrapper for the Custom Cars Drive web game (GTA-style 3D driving game).
The app opens the published game in a fullscreen WebView, so the game plays
like a native app. Internet is required to load the game.

## Build the APK with GitHub Actions
1. Push this project to GitHub (new repo, branch `main`).
2. The workflow in `.github/workflows/build.yml` runs on push.
3. APK appears under Actions → Artifacts as `custom-cars-drive-debug`, and as a Release tagged `apk-<run number>`.

Same workflow pattern as liquid-os / ora-camera / calculator in ORATechnologiesPvt-Ltd.
