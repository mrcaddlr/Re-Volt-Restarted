# Re-Volt Restarted

An Android-focused RVGL project. The goal is to preserve Re-Volt's original handling while modernizing the Android experience and improving visual quality without sacrificing performance.

## Project status

**Foundation stage.** This repository currently contains the Android project shell and CI build. It is not yet a playable game.

RVGL is the selected engine foundation because it is the established cross-platform Re-Volt implementation and already supports Android. Its core engine source is not publicly available, so this project must integrate a compatible, legally redistributable RVGL Android runtime rather than pretending the engine can be rebuilt from source.

## Principles

- Preserve original driving physics. Any changes must be measured against a reference build, not guessed.
- Keep original game data out of this repository and APK. Users provide their own legally obtained game data.
- Target modern 64-bit Android first (`arm64-v8a`).
- Prioritize stable frame pacing, sensible memory use, and scalable graphics settings.
- Keep release signing stable. The release keystore must live in GitHub Actions secrets, never in source control.

## Build

The debug Android shell is built by GitHub Actions on pushes and pull requests.

The playable engine package is a separate integration milestone. Do not add a random or mismatched `libmain.so`: RVGL's SDL/JNI glue and native library must come from a compatible release set.

## Roadmap

1. Establish Android build and release automation.
2. Integrate a compatible RVGL Android runtime and its required SDL/native dependencies.
3. Add first-run game-data selection and validation without bundling proprietary game assets.
4. Verify original handling against a reference build.
5. Profile on real devices, then introduce optional visual improvements with quality/performance presets.
6. Add controller support, touch-control customization, and foldable/tablet layouts.

## Licensing and attribution

RVGL and its dependencies retain their respective licenses. Re-Volt game data, models, textures, audio, and trademarks are not included here. Their rights remain with their respective owners. See `docs/ENGINE_INTEGRATION.md` before adding third-party runtime files.
