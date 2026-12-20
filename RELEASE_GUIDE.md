# Motion Effect — Android release & update

The website and Android app read the latest **published stable GitHub Release** from this repository.

## Publish a new APK

1. In `app/build.gradle.kts`, increase both `versionCode` and `versionName`.
   - Example: `versionCode = 2`
   - Example: `versionName = "0.1.1"`
2. Build a signed APK using the **same signing key used for the previous installed version**.
3. Open GitHub → Releases → Draft a new release.
4. Use a matching tag such as `v0.1.1`.
5. Attach the APK file (a file ending in `.apk`).
6. Add release notes/changelog and publish the release. Do not leave it as a draft or prerelease.

## What happens automatically

- The website's Download APK button reads the latest release and links directly to its APK asset.
- The Android app checks the latest stable release when it opens. If the release tag is newer than the installed app version and an APK is attached, it shows an update dialog.
- The update button opens the APK download URL. Android will ask the user to confirm installation.

## Important signing rule

Android only installs an update over an existing app when the APK uses the same application ID and signing certificate, and its versionCode is higher. Keep the release keystore safe. Do not publish a fresh CI debug-signed APK as an update: GitHub-hosted runners may generate a different debug key on each run.

The app currently starts at versionName `0.1.0` and versionCode `1`.
