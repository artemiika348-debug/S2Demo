# CounterHofes

CounterHofes is an original landscape-first mobile tactical FPS prototype for Android.

## Current prototype
- Native Android shell with immersive landscape orientation.
- Three.js WebGL scene rendered in a local WebView asset.
- Original procedural industrial training yard.
- First-person movement, touch look, virtual joystick, firing and target practice.
- No Counter-Strike logos, maps, models, sounds, or other proprietary assets are used.

## Build
The GitHub Actions workflow builds a debug APK on pushes to `main`.

Open the **Actions** tab, select **Build Android APK**, and download the `counterhofes-debug-apk` artifact after a successful run.

The 3D scene currently loads Three.js from jsDelivr, so the first launch requires an internet connection.
