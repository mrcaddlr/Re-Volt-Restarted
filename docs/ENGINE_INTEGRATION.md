# RVGL Android runtime integration

## Upstream components

- Official Android project: https://gitlab.com/re-volt/rvgl-android
- Public RVGL base repository: https://gitlab.com/re-volt/rvgl-base
- RVGL Core Assets project: https://gitlab.com/re-volt/rvgl_core_assets (the linked project README reports only 83 of 302 assets complete and states all rights reserved; do not treat it as a complete, freely redistributable asset pack)
- RVGL documentation: https://re-volt.gitlab.io/rvgl-docs/os-specifics.html

The RVGL developers have stated that the public project repositories include the Android packaging components and prebuilt Android native binaries, while the core RVGL source itself is not public. This means a compatible upstream runtime can be packaged only after its binary and Java bridge are verified as one matched release set. The public RVGL Core Assets README currently reports 83 of 302 assets complete and carries an all-rights-reserved notice, so it is not a complete drop-in replacement and is not assumed redistributable.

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

The Android RVGL build requires game data and does not include the original game data in its minimal APK. The app currently provides browser shortcuts to the archives published by Re-Volt I/O. Those shortcuts are external links, not an in-app downloader. The user is responsible for reviewing the source site's terms and the rights applicable to the files before using them.

The Dreamcast pack is optional. The PSX soundtrack is a separate OGG archive and is not required to validate the base game-data directory structure. Re-Volt I/O's download page describes its game-file downloads as a preservation effort; it does not grant this project rights to mirror or redistribute those files.

The app does not fetch, host, bundle, or upload game data. It currently stores a user-selected folder URI and checks for the expected top-level directories (`cars`, `levels`, `gfx`, `sfx`). This is a preliminary sanity check, not proof that every required asset is present.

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
