# BAI v4.7 — Roadmap and maintainer handover

## Architecture and output matrix

One common codebase with two platform source sets, four CPU architectures per
generation, and no universal APK. Use the variant appropriate to the OS version.
Both variants share the same application ID and cannot be installed side by side.

| Flavor | Recommended OS | `minSdk` | `targetSdk` | ABIs |
| --- | --- | --- | --- | --- |
| Legacy | Android 6–10 | 23 | 29 | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` |
| Modern | Android 11–16 | 30 | 36 | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` |

The build uses version name `4.7` (`4.7-legacy` / `4.7-modern`), version code 61, compile SDK 37, AGP 9.3.2 and Gradle 9.7.1. JDK 21 or 25 can be used for local invocation; the daemon toolchain is pinned to Java 25. The application compiles with Java 17 compatibility and FlexFilter with Java 21.
`src/main` contains shared implementation; `src/legacy` and `src/modern` contain
generation-specific file picking, storage permissions and manifest entries.

- Use `model/apksource/ApkSourceBuilder` for all APK sources and backup storage.
  ZIP streaming falls back to ZipFile before any APK is returned; it does not
  replay entries already delivered to an installer.
- Legacy uses the existing FilePicker AAR. The vendored FilePicker source is
  retained for reference; Modern uses the system SAF picker only.
- The old Legacy Installer implementation is still reachable. Do not remove it
  as dead code. Shared signing preferences use the apksig 9.3.2 subsystem.
- The launcher icon menu offers Original, Navy and Mint. The OS persists the
  enabled launcher alias; the MainActivity remains available to VIEW intents and TV.
  Launchers may take time to refresh or require a shortcut to be re-added.

## Build and CI

```bash
./gradlew assembleLegacyDebug assembleModernDebug
python3 scripts/validate_apks.py
./gradlew assembleLegacyRelease assembleModernRelease
python3 scripts/validate_apks.py --build-type release

./gradlew assembleModernDebug -PbaiAbi=arm64-v8a
python3 scripts/validate_apks.py --flavor modern --abi arm64-v8a

./gradlew :libs:flexfilter:testDebugUnitTest :app:testLegacyDebugUnitTest :app:testModernDebugUnitTest
```

AGP writes each APK and its matching output metadata into
`app/build/outputs/apk/<flavor>/<buildtype>/`. Default builds produce four ABI
outputs per flavor; targeted debug builds can select one ABI using `-PbaiAbi`.

| Workflow | Behavior |
| --- | --- |
| [Debug Release](.github/workflows/debug-release.yml) | Manual; test mode selects generation and ABI(s), uploads a 14-day artifact; prerelease mode verifies and publishes all eight debug APKs |
| [App Builder](.github/workflows/app-builder.yml) | Push, PR and manual; FlexFilter and both flavor unit tests, eight verified debug APKs, 14-day artifact; Android lint dead-code checks and optional R8 analysis |
| [CodeQL](.github/workflows/codeql.yml) | Push, PR, manual and weekly schedule; JDK 21 and security analysis of the Modern build |
| [Release](.github/workflows/release.yml) | Manual existing tag; JDK 17 setup, eight APKs, mandatory signing secrets and expected-certificate verification before publishing |
| [Stale](.github/workflows/stale.yml) | Daily schedule; marks issues and PRs stale after 60 inactive days, closes after 7 additional days |

All six action dependencies have pinned stable versions: Checkout `v7.0.1`, Setup Java `v6.3.0`, Upload Artifact `v7.0.2`, CodeQL `v4.39.7`, GH Release `v3.1.0` and Stale `v11.0.0`. The merged App Builder has separate build/test and dead-code jobs. The dead-code job makes the Gradle wrapper executable before invoking Android lint and runs lint for both debug flavors and FlexFilter, prints diagnostics from all generated text reports, and uploads these reports for inspection; R8 usage analysis is optional when a minified variant is available. CodeQL and Stale must be enabled in repository Actions settings to run.

Verify Actions runs belong to the intended PR source commit and workflow.
A passing Java setup signature check verifies the JDK distribution, not APKs;
the debug artifact validator separately checks APK signatures.

Follow the [release signing guide](SIGNING.md) for release key configuration. Use
`python3 scripts/validate_apks.py --build-type release --require-signature`
for signed release APKs. Do not publish a stable release until production
signatures and installation on representative devices are verified. The existing
production release workflow publishes after its checks pass; it has no dry-run mode. Test production signing locally before dispatching it.

## Stabilization priorities

| Item | Current state |
| --- | --- |
| Platform split, version matrix and ZIP source migration | Implemented |
| APK signing dependency and settings | Implemented; representative key parsing and scheme regression checks |
| APK naming and metadata | Implemented using public AGP variant API |
| Debug and targeted test workflows | Implemented; GitHub manual run validation still needed |
| CI regression and security | App Builder previously passed both jobs after the action upgrades, but Android lint and R8 were skipped because the Gradle wrapper was not executable. The wrapper permission and CI setup are corrected. Lint executed in the first corrected run and exposed existing diagnostics. The follow-up fixes address API-23 signing, notification permission handling, back navigation, private installation-status broadcasts and confirmed unused resources; the clean-tree check permits only untracked Room schema exports. Verify the lint results on each candidate commit. R8 is optional (release minification is disabled). CodeQL requires re-enabling and a successful scan. |
| Obsolete code | Old APK-source builder and unused donation resources removed; active Legacy Installer and FilePicker source retained |
| Launcher icon choices | Implemented; verify on physical devices and launchers |
| Localized text | All 330 translatable strings and 7 translatable arrays are present in each of the 19 non-English locales; linguistic and on-device review pending |
| Production signing/release | Release workflow updated to current action pins; actual production signing and release publishing pending |

## Release validation still required

Automated unit tests cover filter configurations, worker recovery, installation
session callback/package identity, ZIP fallback, signing scheme selection,
key parsing and launcher alias switching. They do not replace a device pass.

Perform the following checks on representative Android 6, Android 10,
Android 11 and Android 15/16 devices or emulators before tagging a stable
release:

- Install single APKs and split bundles using rootless, root, and Shizuku paths.
- Check confirmation and terminal install callbacks, cancellation and failures.
- Back up and restore packages, including large archives and interrupted operations.
- Verify the Legacy file browser, Modern SAF access and persistent folder grants.
- Import signing keys, re-sign an APK and verify the output; confirm v1 on API 23.
- Verify MIUI behavior, Coolbar layouts, filter selection and all launcher icons
  (including upgrade from previous versions and launcher refresh).
- Review localized strings on representative devices for linguistic quality,
  truncation, and right-to-left layout.
- Inspect CI artifacts and signatures, test the production keystore, and confirm
  release notes/versioning before publishing.

Keep the roadmap, changelog, build instructions, and output matrix consistent.
