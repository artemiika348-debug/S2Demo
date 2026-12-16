# Voxel Survival 3D

A first-person voxel sandbox for Android, built with Three.js and rendered inside a local Android WebView.

## Prototype features
- Procedurally generated block terrain, trees, a pond and a brick house.
- First-person movement, touch joystick and swipe camera controls.
- Break/place block controls and a small block hotbar.
- Friendly cows, pigs and sheep; no hostile mobs.
- A dedicated centered third hand for the питомец interaction.
- Day/night lighting and torch point lights.
- Three.js is downloaded into the APK during CI, so the installed game does not need a CDN connection.

## Build an Android APK
Every push to main and every manual workflow dispatch runs the Android APK build.

1. Open the repository Actions tab.
2. Select Build Voxel Survival Android APK.
3. Wait for the run to finish successfully.
4. Download the voxel-survival-android-debug-apk artifact.
5. Extract app-debug.apk and install it on an Android device (allow installation from this source if Android asks).

The workflow creates a debug APK. It is suitable for testing and sideloading, not Play Store publishing.
