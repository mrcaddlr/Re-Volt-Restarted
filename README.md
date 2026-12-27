# Re-Volt Restarted

An Android-focused RVGL project. The goal is to preserve Re-Volt's original handling while modernizing the Android experience and improving visual quality without sacrificing performance.

## Project status

**Android setup shell with official content-source shortcuts. Playable engine: not integrated yet.**

The app has a native Android setup screen, persistent game-folder selection through Android's Storage Access Framework, a basic game-data directory check, and shortcuts to the downloads published by Re-Volt I/O. The shortcuts open the source-hosted archives in the device browser. They do not bundle, mirror, or upload those files.

RVGL is the selected engine foundation because it is the established cross-platform Re-Volt implementation and already supports Android. Its core engine source is not publicly available. The official Android project files are public at [re-volt/rvgl-android](https://gitlab.com/re-volt/rvgl-android), and the [RVGL Base Repository](https://gitlab.com/re-volt/rvgl-base) provides public development components. A compatible prebuilt native engine library is still required.

## Principles

- Preserve original driving physics. Any changes must be measured against a reference build, not guessed.
- Keep game data out of this repository and APK. The app links to sources published by Re-Volt I/O; rights to original game assets and music remain with their respective owners.
- Target modern 64-bit Android first (`arm64-v8a`).
- Prioritize stable frame pacing, sensible memory use, and scalable graphics settings.
- Keep release signing stable. The release keystore must live in GitHub Actions secrets, never in source control.

## Build

GitHub Actions runs the game-data validation unit tests and builds a debug APK on pushes and pull requests to `main`.

To build locally, open this repository in Android Studio or run:

```sh
gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`.

A signed release build is produced only when the persistent signing secrets are configured. See [docs/RELEASE_SIGNING.md](docs/RELEASE_SIGNING.md). The workflow intentionally skips release signing rather than generating a different key on each run.

## Current app behavior

1. Choose the root folder containing the RVGL game data.
2. Use the three Re-Volt I/O shortcuts to open the core assets, optional Dreamcast pack, and PSX soundtrack archives in the device browser.
3. Extract downloaded archives into the selected game folder using a file manager.
4. The app checks for the expected `cars`, `levels`, `gfx`, and `sfx` directories.
5. The app clearly reports that engine integration is still pending.

The app does not download files in the background, unpack archives, or copy them into the selected folder automatically. It does not send game data to a server or include game data in the APK.

## Roadmap

1. Integrate the official Android project files with a matching, permitted RVGL native runtime and SDL/JNI bridge.
2. Add robust first-run game-data verification and engine launch.
3. Verify original handling against a reference build.
4. Profile on real devices, then introduce optional visual improvements with quality/performance presets.
5. Add controller support, touch-control customization, and foldable/tablet layouts.

## Licensing and attribution

RVGL and its dependencies retain their respective licenses. Re-Volt game data, models, textures, audio, and trademarks are not included in this repository. Their rights remain with their respective owners. Re-Volt I/O provides the linked archives for game-preservation purposes; that site's availability is not a blanket redistribution license. See [docs/CONTENT_SOURCES.md](docs/CONTENT_SOURCES.md) and [docs/ENGINE_INTEGRATION.md](docs/ENGINE_INTEGRATION.md).
