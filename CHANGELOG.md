# Changelog

All notable changes to Mesh Chat are documented in this file. The format is
based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Versions are
shown as `versionName (build)`.

## [Unreleased]

## [1.5.0 (10)] - 2026-12-09

### Added
- Mesh Chat is free software under GPL-3.0-or-later, developed in the open.
- The mesh stack now comes from the open
  [Freedom Mesh SDK](https://github.com/NeoMambiOrg/freedom-mesh) 0.1.0.
- New QR code scanner (CameraX + ZXing on Android, AVFoundation on iOS) that
  does not need Google Play services; QR codes are generated with QRose.
- The open-source licences screen lists Mesh Chat, Freedom Mesh, bitchat and
  every bundled library.

### Fixed
- iOS could not decompress packets compressed by Android peers; raw DEFLATE is
  now implemented with zlib on iOS.

### Changed
- Google Play listing locale changed from `es-419` to `es-US`.

### Removed
- Firebase (Analytics, Crashlytics), Google ML Kit and Google Play services.
  The app sends no analytics or crash reports.
- The diagnostics toggle in Settings (it only controlled the removed analytics).

## [1.4.1 (9)]

Last release before the source was opened.

[Unreleased]: https://github.com/NeoMambiOrg/mesh-chat/compare/v1.5.0...HEAD
[1.5.0 (10)]: https://github.com/NeoMambiOrg/mesh-chat/releases/tag/v1.5.0
