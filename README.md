# Re-Volt Restarted

An Android-focused RVGL project. The goal is to preserve Re-Volt's original handling while modernizing the Android experience and improving visual quality without sacrificing performance.

## Project status

**Android setup shell: implemented. Playable engine: not integrated yet.**

The app now has a native Android setup screen, persistent game-folder selection through Android's Storage Access Framework, and a basic game-data directory check. It deliberately does not show a fake Play button while the native engine is absent.

RVGL is the selected engine foundation because it is the established cross-platform Re-Volt implementation and already supports Android. Its core engine source is not publicly available. The official Android project files are public at [re-volt/rvgl-android](https://gitlab.com/re-volt/rvgl-android), and the [RVGL Base Repository](https://gitlab.com/re-volt/rvgl-base) provides public development components. A compatible prebuilt native engine library is still required.

## Principles

- Preserve original driving physics. Any changes must be measured against a reference build, not guessed.
- Keep original game data out of this repository and APK. Users select their own legally obtained game data.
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
2. The app persists the folder permission and checks for the expected `cars`, `levels`, `gfx`, and `sfx` directories.
3. The app clearly reports that engine integration is still pending.

No game data is copied to a server or included in the APK.

## Roadmap

1. Integrate the official Android project files with a matching, permitted RVGL native runtime and SDL/JNI bridge.
2. Add robust first-run game-data verification and engine launch.
3. Verify original handling against a reference build.
4. Profile on real devices, then introduce optional visual improvements with quality/performance presets.
5. Add controller support, touch-control customization, and foldable/tablet layouts.

## Licensing and attribution

RVGL and its dependencies retain their respective licenses. Re-Volt game data, models, textures, audio, and trademarks are not included here. Their rights remain with their respective owners. See [docs/ENGINE_INTEGRATION.md](docs/ENGINE_INTEGRATION.md) before adding third-party runtime files.
