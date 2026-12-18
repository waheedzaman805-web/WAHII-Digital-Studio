# WAHII Digital Studio

Android-only, offline-first creative studio with a Dark Gold interface.

## Studio areas
1. Photo Editor
2. 2.5D Photo Studio
3. Video Editor
4. 3D Product Studio
5. Graphic Design
6. Logo Maker
7. Thumbnail Maker
8. 3D Library
9. My Projects

## Implemented in the current development build
- Dark Gold home screen and navigation.
- Photo import, brightness, contrast, saturation and warmth adjustments.
- Black & white, vivid and matte filters.
- Rotate, square crop, horizontal flip, text overlays, basic stickers and a gold frame.
- Basic Graphic Design canvas for square posts, stories and landscape banners.
- Logo Maker workspace with symbol choices and transparent PNG background option.
- Thumbnail Maker workspace with a 16:9 canvas and themed backgrounds.
- Offline 2.5D layered depth-style still image effect.
- 3D-style product showcase mockups for perfume, watch, shoe, gift box and smartphone.
- Video import and playback preview.
- MP4 trim/export using Android media APIs.
- My Projects: local save, open, rename and delete.

## Not yet complete
- Full layer-based photo editor and AI/manual subject background removal.
- Full graphic design templates, editable layers and advanced typography.
- True 3D mesh library with licensed downloadable/bundled models.
- Real-time 3D model manipulation, lighting and animated 3D video export.
- Full video timeline with multi-clip editing, transitions, audio mixing, captions and effects.
- Animated 2.5D photo video export.
- Complete device testing, performance optimization and release signing.

The 3D Product Studio currently creates 3D-style rendered image mockups; it is not a true 3D engine. The 2.5D Photo Studio currently creates a still image, not a motion video. The Video Editor currently supports import, preview and trim/export, not a complete multi-track timeline.

## Technical configuration
- Minimum Android: Android 6.0 (API 23)
- Compile/target SDK: 35
- Java/Kotlin: 17
- No login, cloud backend, API key or network permission is required for current offline features.
- Keep performance suitable for entry-level Android devices.
- Only add assets with suitable redistribution and commercial-use licenses.

## Build
GitHub Actions builds a debug APK on pushes to the main branch and can also be started manually from the Actions tab. A successful CI build confirms compilation; it does not replace real-device testing.
