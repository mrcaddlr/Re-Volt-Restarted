# RVGL Android runtime integration

## Upstream components

- Official Android project: https://gitlab.com/re-volt/rvgl-android
- Public RVGL base repository: https://gitlab.com/re-volt/rvgl-base
- RVGL documentation: https://re-volt.gitlab.io/rvgl-docs/os-specifics.html

The RVGL developers have stated that the public project repositories include the Android packaging components and prebuilt Android native binaries, while the core RVGL source itself is not public. This means a compatible upstream runtime can be packaged without rebuilding the closed core, but the binary and Java bridge must be treated as one matched release set.

## Why this is a separate step

RVGL uses OpenGL for graphics, OpenAL Soft for audio, SDL2 for input/platform integration, and ENet for networking. A generic Android activity or an arbitrary native library is not enough to start the game.

The Android runtime must be treated as a matched set:

- RVGL native engine library (`libmain.so`)
- SDL/JNI Java bridge matching the engine's SDL ABI
- Any companion native libraries required by that exact RVGL build
- Runtime assets/configuration that are permitted to redistribute

Do not mix a current SDL Java bridge with an older engine binary without checking compatibility. Do not silently ship a stub library or a binary from an unrelated game.

## Required target

Initial target: `arm64-v8a`.

The integration commit must record:
- Upstream project and exact release/tag/commit
- License and redistribution permission for each binary/source component
- SHA-256 for every downloaded binary
- ABI and Android API compatibility
- SDL version/ABI pairing
- Required companion libraries

## Game data

The Android RVGL build requires game data and does not include the original game data in its minimal APK. The project app currently stores a user-selected folder URI and checks for the expected top-level directories (`cars`, `levels`, `gfx`, `sfx`). This is a preliminary sanity check, not proof that every required asset is present.

Re-Volt game data is not part of this repository. The app must not download, bundle, or redistribute copyrighted game assets.

## Android storage compatibility

The official Android documentation describes legacy shared-storage paths such as `/sdcard/RVGL`. This project uses the Storage Access Framework and persists a folder URI instead of assuming a raw filesystem path. Before connecting the native engine, implement and test a supported bridge from that URI to the engine's expected data access model. Do not assume that a SAF URI can be passed as a normal filesystem path.

## Acceptance checks

Before enabling the Play action:
1. Confirm all required native libraries are present for the selected ABI.
2. Confirm the SDL/JNI bridge matches the runtime.
3. Confirm the selected data directory contains the required game structure.
4. Bridge the selected SAF tree to the engine's storage model without broad storage permissions.
5. Launch on a real ARM64 Android device.
6. Verify pause/resume, audio focus, controller input, touch input, and storage access.
7. Compare handling against a reference RVGL build before claiming physics parity.
