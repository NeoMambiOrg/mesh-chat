# Releasing Mesh Chat

This guide is for maintainers who publish Mesh Chat to Google Play and the App
Store with [fastlane](https://fastlane.tools). Contributors do not need it.
Android and iOS are always released **together and with the same version**.

The production lanes (`release_all`, `android production`, `ios release`)
enforce the rules below and refuse to run if any of them fails.

## Rules

1. **Same version on both platforms**: identical `versionName` /
   `MARKETING_VERSION` and `versionCode` / `CURRENT_PROJECT_VERSION`.
2. **Release notes** exist in `fastlane/release_notes/es.txt` (the store
   listings are in Spanish; `en.txt` is the English counterpart).
3. **Build both first, upload afterwards**: nothing is uploaded unless both
   platforms build.
4. The app must depend on a **released** Freedom Mesh version (not
   `freedomMesh.local=true`).

## Where things live

| What | File |
| --- | --- |
| Android version (`versionName`, `versionCode`) | `composeApp/build.gradle.kts` |
| iOS version (`MARKETING_VERSION`, `CURRENT_PROJECT_VERSION`) | `iosApp/iosApp.xcodeproj/project.pbxproj` (Debug and Release) |
| Freedom Mesh version | `gradle/libs.versions.toml` (`freedom-mesh`) |
| Release notes | `fastlane/release_notes/es.txt`, `en.txt` |
| Store credentials | `fastlane/.env` + `fastlane/keys/` (never committed; see `fastlane/.env.example`) |
| Android signing | `keystore.properties` (never committed; see `keystore.properties.example`) |

Identifiers: Android `com.neomambi.meshchat`, iOS `com.neomambi.mesh.chat`.

## Setup

- Ruby 3.3 (see `.ruby-version`); run `bundle install`.
- Copy `fastlane/.env.example` to `fastlane/.env` and fill it in: a Google Play
  service account JSON and an App Store Connect API key (`.p8`). Keep the key
  files in `fastlane/keys/` or outside the repository.
- Copy `keystore.properties.example` to `keystore.properties` and point it to
  the upload keystore, stored **outside** the repository.
- iOS signing uses an Apple Distribution certificate and an App Store profile;
  `bundle exec fastlane ios signing` installs them (it creates only what is
  missing and never revokes anything).

## Steps

1. Bump the version on **both** platforms (the build number must be higher
   than the last one published in each store).
2. Update `CHANGELOG.md` and the release notes (short, simple bullet points).
3. Validate:

   ```sh
   bundle exec fastlane validate
   ```

4. Test channels (recommended):

   ```sh
   bundle exec fastlane android internal   # Google Play internal testing
   bundle exec fastlane ios beta           # TestFlight
   ```

5. Production on both stores:

   ```sh
   bundle exec fastlane release_all
   ```

   Android goes to the Google Play **production** track. iOS is uploaded to App
   Store Connect but **not** submitted for review: press *Submit for Review*
   there once the build has been processed.

6. Tag the release (`git tag v1.5.0 && git push origin v1.5.0`); the `Release`
   workflow creates the GitHub Release with the CHANGELOG notes and unsigned
   APK.

## Lane reference

| Lane | What it does |
| --- | --- |
| `fastlane validate` | Checks versions and notes (uploads nothing) |
| `fastlane release_all` | Validate → build Android + iOS → upload both to production |
| `fastlane android internal` / `beta` / `production` | Google Play per track |
| `fastlane android screenshots` | Upload Google Play screenshots only |
| `fastlane ios beta` | TestFlight |
| `fastlane ios release` | App Store Connect (no review submission) |
| `fastlane ios screenshots` | Upload App Store screenshots only |
| `fastlane android build` / `fastlane ios build` | Build only |

Release-note locales default to `es-US` (Google Play) and `es-MX` (App Store);
override them with `PLAY_RELEASE_LOCALE` / `APPSTORE_RELEASE_LOCALE`.
