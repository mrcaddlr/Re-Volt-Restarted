# RVGL Android runtime integration

## Upstream components

- Official Android project: https://gitlab.com/re-volt/rvgl-android
- Public RVGL base repository: https://gitlab.com/re-volt/rvgl-base
- RVGL Core Assets project: https://gitlab.com/re-volt/rvgl_core_assets
- RVGL Android storage documentation: https://re-volt.gitlab.io/rvgl-docs/os-specifics.html

RVGL's Android documentation states that the engine searches for game data in /sdcard/RVGL (also exposed on modern Android as /storage/emulated/0/RVGL). RVGL itself supplies the engine and original handling. This project should use that existing installation rather than fetching another copy of game data.

The public Android packaging components and prebuilt binaries must be treated as a matched release set. The core RVGL engine source is not public. A compatible native runtime can be integrated only after its binary, Java bridge, ABI, and redistribution terms have been verified together.

## Why this is a separate step

RVGL uses OpenGL for graphics, OpenAL Soft for audio, SDL2 for input/platform integration, and ENet for networking. A generic Android activity or an arbitrary native library is not enough to start the game.

The Android runtime must be treated as a matched set:

- RVGL native engine library (commonly libmain.so)
- SDL/JNI Java bridge matching the engine's SDL ABI
- Any companion native libraries required by that exact RVGL build
- Runtime assets/configuration that are permitted to redistribute

Do not mix an SDL Java bridge with an engine binary from a different release without checking compatibility. Do not silently ship a stub library or a binary from an unrelated game.

## Required target

Initial target: arm64-v8a.

The integration commit must record:

- Upstream project and exact release/tag/commit
- License and redistribution permission for each binary/source component
- SHA-256 for every integrated binary
- ABI and Android API compatibility
- SDL version/ABI pairing
- Required companion libraries

## Existing game data

The app expects the user's existing folder at:

    Internal storage/RVGL
    /storage/emulated/0/RVGL

The folder should contain the expected top-level directories cars, levels, gfx, and sfx. This is a preliminary sanity check, not proof that every required asset is present.

The app does not fetch, host, bundle, copy, move, or upload game data. On first launch it opens Android's Storage Access Framework folder picker at primary:RVGL. The user confirms the folder, and the app persists read-only access. This avoids requesting broad all-files access.

### Native filesystem bridge

A Storage Access Framework tree URI is not a normal filesystem path. The current setup shell can enumerate the folder through DocumentsContract, but it cannot simply pass that URI to RVGL as /sdcard/RVGL. Before engine launch is enabled, the integration must provide a supported way for the native runtime to access the same existing data. Do not silently copy the full game data into app-private storage or ask the user to duplicate it.

## Acceptance checks

Before enabling the Play action:

1. Confirm all required native libraries are present for arm64-v8a.
2. Confirm the SDL/JNI bridge matches the runtime.
3. Confirm the selected data directory contains the required game structure.
4. Bridge the selected SAF tree to the engine's filesystem interface while preserving the user's existing folder.
5. Launch on a real ARM64 Android device.
6. Verify pause/resume, audio focus, controller input, touch input, and storage access.
7. Compare handling against a reference RVGL build before claiming physics parity.