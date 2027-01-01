# Kryzowatch native client

Starter native application built with C++17, Qt 5.15.2, Qt Quick and CMake.

## Target platforms

- Windows 7 / 8 / 8.1 / 10 / 11 (build with a compatible Qt 5.15 toolchain; legacy Windows support must be verified per compiler/runtime)
- Android (use a matching Qt Android kit and SDK/NDK)
- iOS (use a matching Qt iOS kit and Xcode; build on macOS)
- Linux (use a matching Qt kit and target distribution baseline)

## Build

Install Qt 5.15.2 with the target platform kit and CMake. Configure this folder with CMake, then build using the selected kit. The exact configure command depends on the host and Qt kit.

This is a UI shell only. API integration, login screens, catalogue, player, subtitles, downloads and DRM are not implemented yet. Do not claim OS compatibility until install and runtime tests pass on that OS version.
