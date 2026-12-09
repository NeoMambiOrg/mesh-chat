# Mesh Chat

[![CI](https://github.com/NeoMambiOrg/mesh-chat/actions/workflows/ci.yml/badge.svg)](https://github.com/NeoMambiOrg/mesh-chat/actions/workflows/ci.yml)
[![License: GPL v3+](https://img.shields.io/badge/License-GPL%20v3%2B-blue.svg)](LICENSE)

**Mesh Chat** is a free, private messenger for Android and iOS that works
**without internet, servers or accounts**. Nearby phones talk to each other
over Bluetooth Low Energy and relay messages for one another, forming a mesh.
When internet is available, an optional encrypted relay can bridge distant
meshes.

It is built with Compose Multiplatform on top of the
[Freedom Mesh SDK](https://github.com/NeoMambiOrg/freedom-mesh), and its
design comes from [bitchat](https://github.com/permissionlesstech/bitchat) —
see [CREDITS.md](CREDITS.md). The app's interface is in Spanish.

## Features

- **End-to-end encrypted** private chats with Noise XX
  (X25519, ChaCha20-Poly1305, SHA-256). Intermediate phones and the relay only
  forward ciphertext.
- **Self-organising BLE mesh** with multi-hop relaying, so messages reach
  people beyond direct Bluetooth range.
- **Public nearby chat** with signed messages.
- **Voice notes, photos and files**, fragmented automatically over BLE.
- **Verified contacts** by scanning each other's QR code in person.
- **Optional internet relay** that never sees message content.
- **No account, phone number or email.** The identity is generated on the
  device and can be wiped at any time.
- **No tracking**: no Firebase, no analytics, no crash reporting, no Google
  Play services.
- Material 3 with light/dark themes; adaptive layouts for phones, tablets,
  iPad and foldables.

## Download

- Google Play: <https://play.google.com/store/apps/details?id=com.neomambi.meshchat>
- App Store (iPhone and iPad): bundle `com.neomambi.mesh.chat`
- Unsigned APKs for testing are attached to each
  [GitHub release](https://github.com/NeoMambiOrg/mesh-chat/releases).

## How it works

```
        BLE mesh                         WSS relay (optional)
 ┌─────────┐ ←——→ ┌─────────┐ ←——→ ┌──────────┐ ←——→ ┌─────────┐
 │ Phone A │      │ Phone B │      │  Relay   │      │ Phone C │
 └─────────┘      └─────────┘      └──────────┘      └─────────┘
      └─────────── Noise XX session A ↔ C (keys never leave A and C) ───────────┘
```

Every message travels as a mesh packet with a TTL and a unique id. Phones in
between and the relay are opaque transports. When BLE and the relay are both
available they are used in parallel and the receiver drops the duplicate.
Protocol details are documented in the Freedom Mesh repository.

## Building

Requirements: JDK 17+, Android SDK (compileSdk 37), and Xcode 26 on macOS for
iOS.

```sh
./gradlew :composeApp:assembleDebug          # Android debug APK
./gradlew :composeApp:installDebug           # install on a connected device
./gradlew :composeApp:testDebugUnitTest      # unit tests
./gradlew :composeApp:assembleRelease        # unsigned release APK (without keystore.properties)
```

For iOS, open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` scheme,
or build the framework only:

```sh
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64
```

The app downloads the Freedom Mesh SDK from
`https://neomambiorg.github.io/freedom-mesh/maven`. Another repository URL can
be passed with `-PfreedomMesh.repo=<url>` (for example a `file://` path to a
locally published SDK).

### Building against a local SDK

To work on the SDK and the app at the same time, clone both repositories side
by side and enable the Gradle composite build:

```sh
git clone https://github.com/NeoMambiOrg/freedom-mesh.git
git clone https://github.com/NeoMambiOrg/mesh-chat.git
cd mesh-chat
./gradlew :composeApp:assembleDebug -PfreedomMesh.local=true
```

The released artifact is then replaced by `../freedom-mesh`. Use
`-PfreedomMesh.path=/other/path` if the SDK lives elsewhere, or put
`freedomMesh.local=true` in `~/.gradle/gradle.properties` to make it the
default on your machine.

### Release signing

Without `keystore.properties` the release build is unsigned. Maintainers copy
`keystore.properties.example` and point it to keystores stored outside the
repository. Store publishing is described in [RELEASING.md](RELEASING.md).

## Project layout

| Path | Contents |
| --- | --- |
| `composeApp/src/commonMain` | Shared UI (Compose), view models, storage (Room), settings, relay preference |
| `composeApp/src/androidMain` | Android entry point, foreground service, CameraX/ZXing QR scanner, media |
| `composeApp/src/iosMain` | iOS entry point, AVFoundation QR scanner, media |
| `iosApp/` | Xcode project (SwiftUI host) |
| `fastlane/` | Store release automation (no secrets) |

The relay host is set in `composeApp/src/commonMain/kotlin/com/neomambi/meshchat/MeshConfig.kt`.

## Privacy and security

Private messages are end-to-end encrypted; public chat is readable by anyone
nearby. Bluetooth presence and timing are observable, and the optional relay
sees which fingerprints exchange messages and when. The cryptography has not
been independently audited. See the
[Freedom Mesh security model](https://github.com/NeoMambiOrg/freedom-mesh#security-model)
and report vulnerabilities as described in [SECURITY.md](SECURITY.md).

## Contributing

Contributions are welcome — see [CONTRIBUTING.md](CONTRIBUTING.md). Commits
must be signed off (DCO). This project follows the
[Contributor Covenant](CODE_OF_CONDUCT.md).

## License

Copyright (C) 2024-2026 Neo Mambi, LLC.

Mesh Chat is free software: you can redistribute it and/or modify it under the
terms of the GNU General Public License as published by the Free Software
Foundation, either version 3 of the License, or (at your option) any later
version. See [LICENSE](LICENSE).

"Neo Mambí" and the app icon identify the official builds; please use a
different name and icon for modified versions you distribute.

Third-party components are listed in
[THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md) and in the app under
*Ajustes → Legal → Licencias de código abierto*.
