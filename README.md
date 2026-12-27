# Re-Volt Restarted

An Android-focused RVGL project. The goal is to preserve Re-Volt's original handling while modernizing the Android experience and improving visual quality without sacrificing performance.

## Project status

**Android setup shell with automatic RVGL-folder discovery. Playable engine: not integrated yet.**

On first launch, the app opens Android's folder picker directly at Internal storage/RVGL. Confirm that folder once and Android remembers read access. The app validates the expected cars, levels, gfx, and sfx directories. It does not download, copy, move, bundle, or upload game files.

RVGL's documented Android data location is /sdcard/RVGL. The app targets that same folder so an existing RVGL installation can share its game data. Android requires the user-facing Storage Access Framework confirmation on modern versions; the app does not request broad all-files access.

RVGL is the selected engine foundation because it is the established cross-platform Re-Volt implementation and already supports Android. Its core engine source is not publicly available. The official Android project files are public at https://gitlab.com/re-volt/rvgl-android, and the RVGL Base Repository is at https://gitlab.com/re-volt/rvgl-base. A compatible prebuilt native engine library and matching SDL/JNI bridge are still required before the game can launch.

## Principles

- Preserve original driving physics. Any changes must be measured against a reference build, not guessed.
- Reuse the user's existing Internal storage/RVGL data folder. Never download or duplicate game data.
- Target modern 64-bit Android first (arm64-v8a).
- Prioritize stable frame pacing, sensible memory use, and scalable graphics settings.
- Keep release signing stable. The release keystore must live in GitHub Actions secrets, never in source control.

## Build

GitHub Actions runs the game-data validation unit tests and builds a debug APK on pushes and pull requests to main.

To build locally, open this repository in Android Studio or run:

    gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug

The APK is written to app/build/outputs/apk/debug/.

A signed release build is produced only when the persistent signing secrets are configured. See docs/RELEASE_SIGNING.md. The workflow intentionally skips release signing rather than generating a different key on each run.

## Current app behavior

1. On first launch, open the Android folder picker at Internal storage/RVGL.
2. The user confirms the folder once. Its read permission is persisted by Android.
3. The app checks for cars, levels, gfx, and sfx.
4. The app reports whether the folder is valid and remembers it for later launches.

The picker is intentional: modern Android does not let an ordinary app silently browse arbitrary shared-storage folders. This avoids the invasive all-files permission and keeps the existing RVGL folder in place.

## Roadmap

1. Integrate the official Android project files with a matching, permitted RVGL native runtime and SDL/JNI bridge.
2. Bridge the persisted folder access to the native engine's filesystem interface.
3. Launch on a real ARM64 Android device and verify original handling against a reference build.
4. Profile on real devices, then introduce optional visual improvements with quality/performance presets.
5. Add controller support, touch-control customization, and foldable/tablet layouts.

## Licensing and attribution

RVGL and its dependencies retain their respective licenses. Re-Volt game data, models, textures, audio, and trademarks are not included in this repository. Their rights remain with their respective owners. See docs/CONTENT_SOURCES.md and docs/ENGINE_INTEGRATION.md.