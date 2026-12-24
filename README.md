# Bundle APKs Installer (BAI)

<a name="readme-top"></a>

<div align="center">

<img src="assets/BAI%20Banner.png" alt="BAI Banner">

<p><b>Install and back up split APK packages — with rootless, root/shell, or Shizuku support.</b></p>

<p>
<a href="LICENSE"><img src="https://img.shields.io/badge/License-GPLv3-blue.svg" alt="License"></a>
<a href="https://github.com/Sumon-Kayal/BAI/releases/latest"><img src="https://img.shields.io/github/v/release/Sumon-Kayal/BAI" alt="Release"></a>
<a href="https://github.com/Sumon-Kayal/BAI/releases"><img src="https://img.shields.io/github/downloads/Sumon-Kayal/BAI/total" alt="Downloads"></a>
<a href="https://github.com/Sumon-Kayal/BAI/releases/latest"><img src="https://img.shields.io/badge/Download-GitHub_Releases-2ea44f?logo=github&logoColor=white" alt="Download"></a>
</p>

<p>
<a href="https://github.com/Sumon-Kayal/BAI/actions/workflows/app-builder.yml"><img src="https://github.com/Sumon-Kayal/BAI/actions/workflows/app-builder.yml/badge.svg" alt="App Builder"></a>
<a href="https://github.com/Sumon-Kayal/BAI/actions/workflows/codeql.yml"><img src="https://github.com/Sumon-Kayal/BAI/actions/workflows/codeql.yml/badge.svg" alt="CodeQL"></a>
<a href="https://github.com/Sumon-Kayal/BAI/actions/workflows/debug-release.yml"><img src="https://github.com/Sumon-Kayal/BAI/actions/workflows/debug-release.yml/badge.svg" alt="Debug Release"></a>
</p>

</div>

> [!NOTE]
> BAI is distributed through this repository's [GitHub Releases](https://github.com/Sumon-Kayal/BAI/releases/latest) — it is not published on Google Play or F-Droid.

**BAI (Bundle APKs Installer)** is an Android application for installing and backing up APK packages, including split APK bundles commonly distributed through Android App Bundles.

It can install multiple APKs as a single application package and provides several installation backends, including the standard Android package installer, root/shell-based installation, and Shizuku where available. BAI installs APK files generated from Android App Bundles; it does not build APKs directly from `.aab` files.

> [!IMPORTANT]
> This documentation describes the **4.7 development codebase** (`versionCode` 61), not the older public 4.6 release. The 4.7 build produces Legacy and Modern variants; production release signing and representative device validation remain pending.

## Table of contents

- [Screenshots](#screenshots)
- [Features](#features)
- [Installation methods](#installation-methods)
- [Supported Android versions](#supported-android-versions)
- [Supported CPU architectures](#supported-cpu-architectures)
- [State of BAI](#state-of-bai)
- [What's different from upstream SAI](#whats-different-from-upstream-sai)
- [Download](#download)
- [Building from source](#building-from-source)
  - [Linux](#linux)
  - [Windows](#windows)
  - [Android Studio](#android-studio)
- [Release signing](#release-signing)
- [Continuous integration](#continuous-integration)
- [Translations](#translations)
- [Exported `.apks` metadata](#exported-apks-metadata)
- [Contributing](#contributing)
- [Documentation](#documentation)
- [EULA](#eula)
- [License](#license)

## Screenshots

These screenshots show the earlier 4.6 interface; file-picking options differ by generation in 4.7.

<details>
<summary><strong>App UI</strong></summary>

<div align="center">
<img src="assets/Screenshots/001_Screenshot_2026-08-30-00-56-55-251_com.sumon.bundleapp.installer.jpg" width="200" alt="Installer tab with no active sessions and an Install APKs button">
<img src="assets/Screenshots/002_Screenshot_2026-08-30-00-57-01-433_com.sumon.bundleapp.installer.jpg" width="200" alt="Install source dialog: internal file picker vs system file picker">
<img src="assets/Screenshots/003_Screenshot_2026-08-30-00-57-06-305_com.sumon.bundleapp.installer.jpg" width="200" alt="Internal file picker browsing storage to select APK files">
<img src="assets/Screenshots/004_Screenshot_2026-08-30-00-57-15-393_com.sumon.bundleapp.installer.jpg" width="200" alt="Backup tab prompting to select a directory for backups">
<img src="assets/Screenshots/005_Screenshot_2026-08-30-00-57-22-938_com.sumon.bundleapp.installer.jpg" width="200" alt="Backup directory picker dialog: internal vs system file picker">
<img src="assets/Screenshots/006_Screenshot_2026-08-30-00-57-32-053_com.sumon.bundleapp.installer.jpg" width="200" alt="System file picker for choosing the backup directory">
<img src="assets/Screenshots/007_Screenshot_2026-08-30-00-57-46-995_com.sumon.bundleapp.installer.jpg" width="200" alt="Settings: Languages and UI section with auto theme enabled">
<img src="assets/Screenshots/008_Screenshot_2026-08-30-00-57-57-238_com.sumon.bundleapp.installer.jpg" width="200" alt="Settings: UI section with BAI (F-Droid) theme and app features enabled">
<img src="assets/Screenshots/009_Screenshot_2026-08-30-00-58-04-803_com.sumon.bundleapp.installer.jpg" width="200" alt="Theme picker grid showing BAI, Ruby, Rena, Pixel, and other themes">
<img src="assets/Screenshots/010_Screenshot_2026-08-30-00-58-11-544_com.sumon.bundleapp.installer.jpg" width="200" alt="Settings screen showing the full Languages and UI section">
<img src="assets/Screenshots/011_Screenshot_2026-08-30-00-58-16-062_com.sumon.bundleapp.installer.jpg" width="200" alt="Dialog for picking separate light and dark themes">
<img src="assets/Screenshots/012_Screenshot_2026-08-30-00-58-57-339_com.sumon.bundleapp.installer.jpg" width="200" alt="Installer backend dialog: Rootless, Rooted, or Shizuku">
<img src="assets/Screenshots/013_Screenshot_2026-08-30-00-59-04-732_com.sumon.bundleapp.installer.jpg" width="200" alt="Install location dialog: system, internal, or external storage">
<img src="assets/Screenshots/014_Screenshot_2026-08-30-00-59-21-843_com.sumon.bundleapp.installer.jpg" width="200" alt="File sorting options dialog in the file picker">
<img src="assets/Screenshots/015_Screenshot_2026-08-30-00-59-34-754_com.sumon.bundleapp.installer.jpg" width="200" alt="Settings: Parser, Backup, and Other sections with About link">
<img src="assets/Screenshots/016_Screenshot_2026-08-30-00-59-39-038_com.sumon.bundleapp.installer.jpg" width="200" alt="Backup tab prompting to select a backup directory">
<img src="assets/Screenshots/017_Screenshot_2026-08-30-00-59-43-004_com.sumon.bundleapp.installer.jpg" width="200" alt="Backup directory picker dialog shown over the backup prompt">
<img src="assets/Screenshots/018_Screenshot_2026-08-30-00-59-49-248_com.sumon.bundleapp.installer.jpg" width="200" alt="About screen with app version, credits, and GitHub/Licenses links">
<img src="assets/Screenshots/019_Screenshot_2026-08-30-00-59-54-959_com.sumon.bundleapp.installer.jpg" width="200" alt="License viewer showing the GPL header and distribution terms">
<img src="assets/Screenshots/020_Screenshot_2026-08-30-01-00-06-213_com.sumon.bundleapp.installer.jpg" width="200" alt="License viewer showing additional GPL permission clauses">
<img src="assets/Screenshots/021_Screenshot_2026-08-30-01-00-10-699_com.sumon.bundleapp.installer.jpg" width="200" alt="License viewer showing project source code and contact links">
</div>

</details>

<details>
<summary><strong>Permission &amp; setup screens</strong></summary>

<div align="center">
<img src="assets/Screenshots/022_Screenshot_2026-08-30-01-00-25-851_com.miui.securitycenter.jpg" width="200" alt="MIUI Security Center app info page for BAI">
<img src="assets/Screenshots/023_Screenshot_2026-08-30-01-00-34-101_com.google.android.permissioncontroller.jpg" width="200" alt="Android app permissions screen showing Storage allowed for BAI">
<img src="assets/Screenshots/024_Screenshot_2026-08-30-01-00-41-481_com.miui.securitycenter.jpg" width="200" alt="MIUI Security Center behavior settings for BAI">
<img src="assets/Screenshots/025_Screenshot_2026-08-30-01-00-47-416_com.miui.securitycenter.jpg" width="200" alt="MIUI Security Center detailed app info with version and install date">
</div>

</details>

## Features

- Install split APKs and APK bundles as a single application.
- Install `.apk`, `.apks`, `.apkm`, `.xapk` APK collections, and other supported ZIP-based APK collections. XAPK OBB extraction is not supported.
- Select multiple APK files or a single archive containing the required APKs.
- Rootless installation when supported by the device.
- Root/shell-based installation on devices where the required access is available.
- Shizuku-based installation support.
- Back up installed applications and their APK components (not app data or OBB files). Managed backups are currently in beta.
- Export backups in `.apks` format.
- Built-in support for the `.apks` metadata format used by BAI.
- Legacy internal or system file picking; Modern uses the Android Storage Access Framework (SAF) exclusively.
- Per-app language selection from **Settings → Languages → App language**.
- Select Original, Navy, or Mint launcher icons from Settings.
- Optional APK re-signing before installation, with import or generation of a signing key and configurable signature schemes (v1, v2, v3, subject to device compatibility).
- Light and dark themes.
- Edge-to-edge display that insets content properly around the system bars.
- Android TV/Leanback launcher support.

## Installation methods

BAI can use different installation backends depending on the device and configuration:

- **Android package installer / rootless:** Uses Android's package installation APIs where possible.
- **Shizuku:** Allows package installation through Shizuku when Shizuku Server is running and BAI has been authorized.
- **Root/shell:** Available on devices where the required shell/root access is present.

The available method can vary by Android version, ROM, device configuration, and installed services.

## Supported Android versions

| Edition | Recommended Android version | Minimum SDK | Target SDK |
| --- | --- | --- | --- |
| Legacy | Android 6–10 | API 23 | API 29 |
| Modern | Android 11–16 | API 30 | API 36 |

Both editions compile against Android SDK 37 and share the same application ID (`com.sumon.bundleapp.installer`). They cannot be installed side by side. Legacy may install on newer versions, but Modern is the supported edition for Android 11 and later.

## Supported CPU architectures

Release and debug builds are generated separately for these ABIs:

```text
armeabi-v7a
arm64-v8a
x86
x86_64
```

There is no universal APK in the CI builds.

## State of BAI

BAI is a maintained fork of [SAI (Split APKs Installer)](https://github.com/Aefyr/SAI). BAI is independently maintained on top of that codebase.

BAI uses SAI's installer and backup code as its foundation while carrying its own package name, build system, translations, UI changes, and maintenance work.

If you are looking for a dedicated Android backup solution rather than an installer, the original SAI project recommends applications such as [OAndBackupX](https://f-droid.org/packages/com.machiav3lli.backup/) and [Swift Backup](https://play.google.com/store/apps/details?id=org.swiftapps.swiftbackup).

## What's different from upstream SAI

- **Separate package name:** `com.sumon.bundleapp.installer`, allowing BAI to coexist with the original SAI.
- **GitHub Releases distribution:** BAI is distributed from this repository instead of through Google Play or F-Droid.
- **Two platform flavors:** BAI shares one common source set, with Legacy for API 23–29 and Modern for API 30–36. The Google Play billing flavor has been removed.
- **Donation/billing code removed:** Donation UI and billing-status handling are not included.
- **Offline EULA:** The EULA is bundled with the application and can be displayed without a network request.
- **Per-app language and icon settings:** Select the app language and Original, Navy or Mint launcher icon in Settings.
- **Modern Android build:** BAI currently uses Android Gradle Plugin 9.3.2, Gradle 9.7.1, JDK 21 for normal CI setup (Gradle daemon pinned to Java 25), compile SDK 37, Legacy min/target SDK 23/29 and Modern min/target SDK 30/36.
- **Faster Shizuku-based operations:** commands run through Shizuku reuse a single long-lived shell session instead of starting a new process for every command.
- **Vendored dependencies:** `flexfilter` and `pseudoapksigner` are included in the source tree instead of being fetched from JitPack.
- **CI security scanning:** CodeQL runs through `.github/workflows/codeql.yml`.
- **ABI-specific releases:** CI produces separate APKs for `armeabi-v7a`, `arm64-v8a`, `x86`, and `x86_64`.

## Download

The latest public builds are available from the repository's [GitHub Releases](https://github.com/Sumon-Kayal/BAI/releases/latest).

### Which APK do I want?

The **4.7 development build** produces eight APKs from one codebase — two Android generations, times four CPU architectures. The existing public `4.6` release instead has four ABI-specific APKs without generation suffixes. For 4.7 builds, pick one of each:

#### 1. Which Android version?

| Edition | Covers | Pick this if |
| --- | --- | --- |
| **BAI Legacy** | Android 6–10 (API 23–29) | Your device is currently running Android 6–10 |
| **BAI Modern** | Android 11–16 (API 30–36) | Your phone is running Android 11 or newer |

Check your version under Settings → About phone if you're not sure.

#### 2. Which CPU architecture?

Most phones from the last several years are **arm64-v8a**. If a build doesn't install, or your device is older/32-bit, try **armeabi-v7a**. `x86`/`x86_64` are for emulators and x86-based devices, not typical phones.

4.7 production asset filenames follow `BAI-<release-tag>-<legacy|modern>-<abi>.apk` (with unsafe tag characters replaced by hyphens). Debug assets include the built APK version, UTC date and short commit SHA. The published 4.6 assets use `BAI-4.6-<abi>.apk`.

### Stable releases

Stable releases are created by manually running the `release.yml` workflow in
GitHub Actions and providing an existing version tag in the `release_tag` input.
Choose a tag that points to a compatible two-flavor source revision. The previous public release uses the tag `4.6`; it predates the 4.7 two-flavor build. Do not point the new eight-APK workflow at an incompatible older revision or assume that selecting a tag creates a test-only build.

The release workflow builds all eight platform-generation × ABI combinations and publishes them to the corresponding GitHub Release, with a compatibility table in the release notes.

Stable publishing requires all four repository signing secrets. The workflow signs all eight APKs with the same keystore, verifies their signing certificate and refuses to publish unsigned APKs.

### Debug builds

Debug builds are created by manually running the `debug-release.yml` workflow
in GitHub Actions against the selected branch or ref.

Select `prerelease` in the `mode` input for a full internal debug release. These APKs are:

- built for both platform generations across all four supported ABIs (eight APKs total);
- signed with Android's debug keystore;
- uploaded as workflow artifacts with 14-day retention; and
- published as a commit-specific `debug-v<version>-<short-sha>` GitHub prerelease.

For a downloadable artifact without publishing a prerelease, select `test` (the default mode). Select Legacy or Modern and either all four ABIs or one architecture. The run summary links to the artifact (14-day retention; GitHub access required). Generation and architecture selections apply only to test mode.

Both modes validate the APK package, version, SDK bounds, output metadata, count, ZIP integrity and APK signature. Versions come from the built APKs (`4.7-legacy` and `4.7-modern` in this development version). The collected asset names follow `BAI-debug-v<version>-<UTC-date>-<short-sha>-<flavor>-<abi>.apk`. Debug signatures are not the production signing identity.

Debug builds are intended for testing and development rather than normal public distribution.

## Building from source

### Requirements

- JDK 21 or 25 for local Gradle invocation; the Gradle daemon toolchain is pinned to Java 25 in `gradle/gradle-daemon-jvm.properties` (Gradle can provision it using the Foojay resolver). The app compiles with Java 17 compatibility; FlexFilter uses Java 21.
- Android SDK platform 37 and Android build-tools (`aapt2` and `apksigner` for the validator)
- Python 3 for `scripts/validate_apks.py` (the current validator uses Unix-style build-tools executable names)
- Git
- Internet access for the initial Gradle dependency download

The project uses Android Gradle Plugin 9.3.2 and the Gradle 9.7.1 Wrapper, so you do not need to install Gradle separately. Check out the intended 4.7 development branch or tag after cloning; older source revisions may have different build instructions. Set `ANDROID_HOME` or `ANDROID_SDK_ROOT` for the APK validator.

### Linux

1. Clone the repository:

   ```bash
   git clone https://github.com/Sumon-Kayal/BAI.git
   cd BAI
   ```

2. Make the Gradle Wrapper executable if necessary:

   ```bash
   chmod +x gradlew
   ```

3. Build release APKs (both platform generations, all four ABIs each — eight APKs):

   ```bash
   ./gradlew assembleRelease
   ```

   Or just one platform generation while iterating:

   ```bash
   ./gradlew assembleLegacyRelease   # or assembleModernRelease
   ```

4. Or build debug APKs the same way:

   ```bash
   ./gradlew assembleDebug
   ```

Local release outputs are unsigned unless you configure `keystore.properties` as described in [the signing guide](SIGNING.md). The generated APKs are placed under:

```text
app/build/outputs/apk/legacy/release/
app/build/outputs/apk/modern/release/
app/build/outputs/apk/legacy/debug/
app/build/outputs/apk/modern/debug/
```

### Windows

1. Clone the repository:

   ```powershell
   git clone https://github.com/Sumon-Kayal/BAI.git
   cd BAI
   ```

2. Build a release APK (or `assembleLegacyRelease`/`assembleModernRelease` for one platform generation only):

   ```powershell
   .\gradlew.bat assembleRelease
   ```

3. Or build a debug APK:

   ```powershell
   .\gradlew.bat assembleDebug
   ```

The generated APKs are placed under:

```text
app\build\outputs\apk\legacy\release\
app\build\outputs\apk\modern\release\
app\build\outputs\apk\legacy\debug\
app\build\outputs\apk\modern\debug\
```

### Android Studio

You can also open the cloned repository directly in Android Studio.

Allow Android Studio to sync the Gradle project and install any missing Android SDK components requested by the project. Then use **Build → Make Project** or the Gradle tasks to build the application.

### ABI-specific outputs

Release and debug builds are configured for:

```text
armeabi-v7a
arm64-v8a
x86
x86_64
```

Outputs are named `BAI-<legacy|modern>-<debug|release>-<abi>.apk` under `app/build/outputs/apk/<flavor>/<buildtype>/`. AGP generates matching `output-metadata.json` automatically.

To build just one ABI for testing:

```bash
./gradlew assembleModernDebug -PbaiAbi=arm64-v8a
python3 scripts/validate_apks.py --flavor modern --abi arm64-v8a
```

Omit `-PbaiAbi` to build all four architectures for the chosen flavor. There is no universal APK. See [the v4.7 roadmap and handover](BAI-v4.7-roadmap.md) for regression commands and release limitations.

## Release signing

See the [Release Signing Guide](SIGNING.md) for creating or reusing a distribution signing key and wiring it into GitHub Actions. This key signs BAI itself; it is separate from the AndroidKeyStore-backed APK re-signing feature available inside the app.

<a name="release-ci"></a>

## Continuous integration

The repository contains separate workflows for different build and maintenance tasks:

| Workflow | Purpose |
| --- | --- |
| [`release.yml`](.github/workflows/release.yml) | Builds ABI-specific release APKs and publishes versioned GitHub Releases |
| [`debug-release.yml`](.github/workflows/debug-release.yml) | Manual test mode for selected generation/ABI artifacts; prerelease mode verifies and publishes all eight debug APKs |
| [`app-builder.yml`](.github/workflows/app-builder.yml) | Push, PR and manual; unit tests, eight verified debug APKs, 14-day artifact, Android lint dead-code checks and optional R8 analysis |
| [`codeql.yml`](.github/workflows/codeql.yml) | Configured for security analysis on pushes, pull requests, manual runs and a weekly schedule; compiles the Modern flavor |
| [`stale.yml`](.github/workflows/stale.yml) | Daily scheduled maintenance; marks issues/PRs stale after 60 inactive days and closes after another 7 days |

Release and Debug Release must be started manually in GitHub Actions. For a production release, provide the existing version tag to build in the `release_tag` input. Debug Release builds the selected branch or ref. App Builder and CodeQL also support the native branch selector for manual runs. All action dependencies use exact commit SHA pins (Checkout `v7.0.1`, Setup Java `v6.3.0`, Upload Artifact `v7.0.2`, CodeQL `v4.39.7`, GH Release `v3.1.0`, Stale `v11.0.0`). App Builder, Debug Release and CodeQL set up Java 21; production Release sets up Java 17, with the daemon toolchain configured by the checked-out revision.

> [!NOTE]
> Scheduled and automatic workflows require GitHub to keep them enabled. If GitHub has disabled CodeQL or Stale for inactivity, re-enable the workflow in Actions before relying on it.

## Translations

BAI includes a per-app language selector and currently ships resources for 20 languages. All 350 translatable strings and 8 translatable arrays are present in the 19 non-English locales; linguistic and on-device reviews remain necessary.

<details>
<summary>Show supported languages</summary>

- Arabic
- Azerbaijani
- Bulgarian
- Chinese (Simplified)
- Chinese (Traditional)
- English
- French
- German
- Greek
- Italian
- Japanese
- Korean
- Polish
- Portuguese (Brazil)
- Russian
- Spanish
- Swedish
- Turkish
- Ukrainian
- Vietnamese

</details>

Translations follow the project's [translation contribution guidelines](CONTRIBUTING.md#translations).

## Exported `.apks` metadata

BAI adds v1 and v2 JSON metadata and, when available, an app icon to `.apks` files it exports. APK-only backups do not include app data or OBB files.

The format is documented in [META-FORMAT.md](META-FORMAT.md).

## Contributing

Contributions are welcome.

Please read the [Contributing Guide](CONTRIBUTING.md) before opening an issue or pull request.

## Documentation

- [Changelog](CHANGELOG.md) — version history and changes for each release.
- [`.apks` Metadata Format](META-FORMAT.md) — documentation for BAI's exported `.apks` metadata.
- [Contributing guide](CONTRIBUTING.md) — contribution and pull request guidelines.
- [Release signing guide](SIGNING.md) — keystore creation and release signing.
- [BAI v4.7 roadmap](BAI-v4.7-roadmap.md) — architecture, CI, and remaining release validation.

## EULA

By using Bundle APKs Installer (BAI), you agree to the terms in the [End-User License Agreement](EULA.md).

Please read the EULA before installing or distributing the application.

## License

BAI is licensed under the [GNU General Public License v3.0 or later](LICENSE), as stated in the EULA.

The BAI name, project identity, and branding are associated with the BAI project maintained by Sumon Kayal. Logo artwork was generated using Google Gemini.

<p align="right">(<a href="#readme-top">back to top</a>)</p>
