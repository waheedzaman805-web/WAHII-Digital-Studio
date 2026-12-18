# WAHII Digital Studio

Android-only, offline-first creative studio with a Dark Gold interface.

## Planned studio areas
1. Photo Editor
2. 3D Photo Studio (2.5D/parallax photo motion)
3. Video Editor
4. 3D Video Editor
5. Graphic Design
6. Logo Maker
7. Thumbnail Maker
8. 3D Library
9. My Projects

## Current build: 0.1.0
This is the initial Android project scaffold. It includes the Dark Gold home screen, navigation into all nine studio areas, and an image-picker handoff for selected image-based tools.

**Important:** Full editing controls, local project persistence, 3D model packs, timeline editing and MP4 export are not implemented yet. They will be developed in phases and tested on real devices. The app currently requires no login, API key, cloud backend or network permission.

## Device and performance approach
- Minimum Android version: Android 6.0 (API 23)
- Compile/target SDK: 35
- Java/Kotlin target: 17
- Keep the first release lightweight; optimize for entry-level Android phones.
- Start with 720p video export and low-poly 3D assets when those features are implemented.
- Bundle only assets with suitable redistribution/commercial licenses.

## Build
GitHub Actions builds a debug APK on pushes to the main branch and can also be started manually from the Actions tab.

## Build verification
The initial CI run is being triggered to verify that the Android scaffold compiles before adding editor features.
