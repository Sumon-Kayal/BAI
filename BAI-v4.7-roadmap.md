# BAI v4.7 — Roadmap and maintainer handover

## Architecture and output matrix

One common codebase with two platform source sets, four CPU architectures per
generation, and no universal APK. Use the variant appropriate to the OS version.
Both variants share the same application ID and cannot be installed side by side.

| Flavor | Recommended OS | `minSdk` | `targetSdk` | ABIs |
| --- | --- | --- | --- | --- |
| Legacy | Android 6–10 | 23 | 29 | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` |
| Modern | Android 11–16 | 30 | 36 | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` |

The build uses compile SDK 37, AGP 9.3.2, Gradle 9.7.1 and JDK 21 recommended.
The application targets Java 17; the FlexFilter module targets Java 21.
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
| [Debug Release](.github/workflows/debug-release.yml) | Manual; all eight debug APKs, verified before artifact upload and commit-specific prerelease |
| [Test Debug Release](.github/workflows/test-debug-release.yml) | Manual; Legacy or Modern and all ABIs or one ABI; artifact only, 14-day retention and download link |
| [App Builder](.github/workflows/app-builder.yml) | Push, PR and manual; all eight verified debug APKs, artifact only, 14-day retention |
| [BAI regression](.github/workflows/regression.yml) | Push, PR and manual; both variant test suites, FlexFilter tests, all eight debug APKs validated |
| [CodeQL](.github/workflows/codeql.yml) | Push, PR, manual and weekly schedule; JDK 21 and security analysis of the Modern build |
| [Dead Code Check](.github/workflows/Dead%20code%20check.yml) | Dead-code report |
| [Release](.github/workflows/release.yml) | Existing manual production workflow retained unchanged |

Verify Actions runs belong to the intended PR source commit and workflow.
A passing Java setup signature check verifies the JDK distribution, not APKs;
the debug artifact validator separately checks APK signatures.

Follow the [release signing guide](SIGNING.md) for release key configuration. Use
`python3 scripts/validate_apks.py --build-type release --require-signature`
for signed release APKs. Do not publish a stable release until production
signatures and installation on representative devices are verified. The existing
release workflow is deliberately not altered in this development pass.

## Stabilization priorities

| Item | Current state |
| --- | --- |
| Platform split, version matrix and ZIP source migration | Implemented |
| APK signing dependency and settings | Implemented; representative key parsing and scheme regression checks |
| APK naming and metadata | Implemented using public AGP variant API |
| Debug and targeted test workflows | Implemented; GitHub manual run validation still needed |
| CI regression and security | Regression workflow configured; verify against candidate commit |
| Obsolete code | Old APK-source builder and unused donation resources removed; active Legacy Installer and FilePicker source retained |
| Launcher icon choices | Implemented; verify on physical devices and launchers |
| Localized text | All 350 translatable strings and 8 translatable arrays are present in each of the 19 non-English locales; linguistic and on-device review pending |
| Production signing/release | Release workflow unchanged; actual production signing and release publishing pending |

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
