# Contributing to BAI

Thank you for your interest in contributing to BAI (Bundle APKs Installer)! Contributions of all kinds are welcome, including translations, bug reports, feature suggestions, documentation improvements, and code.

## Project structure: two platform generations

BAI builds as two Gradle product flavors — `legacy` (Android 6–10, API 23–29) and `modern` (Android 11–16, API 30–36) — sharing one `main` source set for everything that doesn't differ by Android version, with `src/legacy/` and `src/modern/` holding only the parts that do (currently: storage/file-picking permissions and a couple of manifest entries).

If you're adding something that behaves differently across Android versions, it likely belongs behind a shared interface in `platform/` with one implementation per flavor, not an inline `SDK_INT` check — see `platform/PlatformPermissions.java` and `platform/PlatformFilePicker.java` for the existing pattern.

## Build and verification

Use JDK 21 or 25, Android SDK platform 37, Python 3 and the included Gradle 9.9.4 wrapper (AGP 9.5.3). The Gradle daemon toolchain requests Java 25; the app compiles with Java 17 compatibility and FlexFilter with Java 21. The shared
APK source implementation is `model/apksource/`; use its builder for install
and backup callers. The old installer API is still active for Legacy Installer
and must not be deleted just because the newer installer exists.

Legacy uses `app/libs/filepicker-release.aar`, while Modern uses Android SAF.
The vendored `libs/filepicker/` tree is retained as a source reference; it is
not a Gradle module in this build. FlexFilter is an active `:libs:flexfilter`
module. See [BAI v4.7 Roadmap](BAI-v4.7-roadmap.md) for the output and validation
matrix.

```bash
./gradlew :libs:flexfilter:testDebugUnitTest :app:testLegacyDebugUnitTest :app:testModernDebugUnitTest assembleLegacyDebug assembleModernDebug
python3 scripts/validate_apks.py
```

Set `ANDROID_HOME` or `ANDROID_SDK_ROOT` with the required Android build-tools. App Builder runs these checks and a separate Android lint dead-code job with optional R8 analysis on pushes and PRs. For a targeted development build, manually run Debug Release in its default `test` mode with a generation and ABI, or pass `-PbaiAbi=arm64-v8a` to a matching assemble task. Do not select `prerelease` unless you intend to publish an internal release.

Keep new shared strings in `app/src/main/res/values/strings.xml`; translation
changes belong on the Translations branch. Do not introduce a duplicate
application class or a second build script for a Gradle module.

## Discussions

For general questions, ideas, feedback, or community discussions, please use [GitHub Discussions](https://github.com/Sumon-Kayal/BAI/discussions).

Use Discussions for:

- Asking questions about BAI.
- Sharing ideas and suggestions.
- Getting help from the community.
- Discussing future plans before opening a feature request.

## Translations

Please **do not** submit translation pull requests to the main branch.

Instead, contribute translations through the dedicated [Translations branch](https://github.com/Sumon-Kayal/BAI/tree/Translations).

The current 20 languages have complete resource-key coverage (330 translatable strings and 7 arrays in each of the 19 non-English locales). Review wording, placeholders, right-to-left layout and on-device truncation as well as key completeness. If your language is not yet available, open a discussion or issue requesting its addition.

## Reporting bugs

If you encounter a bug, please open a [GitHub issue](https://github.com/Sumon-Kayal/BAI/issues/new) describing:

- Your device model and Android version.
- The BAI version you're using.
- Steps to reproduce the issue.
- Any relevant logs or screenshots.

Please avoid reporting installer failures as bugs unless you are reasonably certain they are caused by BAI itself. Many installation failures are caused by device, ROM, package, or archive-specific issues.

## Suggesting features

Before opening a feature request, consider discussing your idea in GitHub Discussions.

If you've identified a well-defined enhancement, open a GitHub Issue describing:

- The feature you'd like to see.
- Why it would be useful.
- Any implementation ideas (optional).

## Code contributions

1. Fork the BAI repository.
2. Create a new branch from the relevant development branch, not from an unrelated release tag.
3. Implement and test your changes.
4. Submit a Pull Request.

Please keep the following in mind:

- Clearly describe what your changes do in the Pull Request description.
- Follow the existing project architecture and coding style.
- Format your code using Android Studio's **Reformat Code** feature (with **Optimize Imports** enabled) before committing.
- Keep commits focused and easy to review.

Thank you for helping improve BAI!
