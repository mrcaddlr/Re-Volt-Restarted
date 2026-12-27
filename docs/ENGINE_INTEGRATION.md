# RVGL Android runtime integration

## Why this is a separate step

RVGL already runs on Android and uses OpenGL, OpenAL Soft, SDL2, and ENet. However, RVGL's core engine source is not currently published as a normal, buildable source tree. Public project components and an Android package shell do not by themselves provide a rebuildable game engine.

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

Re-Volt game data is not part of this repository. The app must let users point to their own legally obtained game data and must not download, bundle, or redistribute copyrighted game assets.

## Acceptance checks

Before enabling the Play action:
1. Confirm all required native libraries are present for the selected ABI.
2. Confirm the SDL/JNI bridge matches the runtime.
3. Confirm the selected data directory contains the required game structure.
4. Launch on a real ARM64 Android device.
5. Verify pause/resume, audio focus, controller input, touch input, and storage access.
6. Compare handling against a reference RVGL build before claiming physics parity.
