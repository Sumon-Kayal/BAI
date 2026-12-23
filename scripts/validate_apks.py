#!/usr/bin/env python3
"""Validate BAI APK metadata, build matrix, manifests and debug signatures."""
import argparse
import datetime
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import zipfile

ABIS = ("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
SDKS = {"legacy": (23, 29), "modern": (30, 36)}
APP_ID = "com.sumon.bundleapp.installer"


def require(condition, message):
    if not condition:
        raise ValueError(message)


def build_tools():
    sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    require(sdk, "ANDROID_HOME or ANDROID_SDK_ROOT must be set")
    candidates = [
        path for path in (Path(sdk) / "build-tools").iterdir()
        if re.fullmatch(r"\d+(\.\d+)+", path.name)
        and (path / "aapt2").is_file() and (path / "apksigner").is_file()
    ]
    require(candidates, "No Android build-tools containing aapt2 and apksigner")
    return max(candidates, key=lambda path: tuple(map(int, path.name.split("."))))


def collect(root, flavor, abi, build_type, tools, require_signature=False):
    """Return version and verified (flavor, ABI, path) records."""
    flavors = list(SDKS) if flavor == "all" else [flavor]
    expected_abis = set(ABIS if abi == "all" else [abi])
    versions, version_codes, records = set(), set(), []
    for generation in flavors:
        directory = root / generation / build_type
        metadata = json.loads((directory / "output-metadata.json").read_text())
        require(metadata["applicationId"] == APP_ID, "Incorrect metadata package")
        require(metadata["variantName"] == generation + build_type.capitalize(), "Incorrect metadata variant")
        seen, filenames = set(), set()
        for output in metadata["elements"]:
            filters = output["filters"]
            require(len(filters) == 1 and filters[0]["filterType"] == "ABI",
                    "Expected exactly one ABI per APK; universal APKs are disabled")
            architecture = filters[0]["value"]
            require(architecture in expected_abis and architecture not in seen,
                    f"Unexpected or duplicate ABI: {architecture}")
            seen.add(architecture)
            filename = f"BAI-{generation}-{build_type}-{architecture}.apk"
            require(output["outputFile"] == filename, f"Metadata filename mismatch: {output['outputFile']}")
            filenames.add(filename)
            apk = directory / filename
            require(apk.is_file(), f"Missing APK: {apk}")
            version_name = output["versionName"]
            suffix = "-" + generation
            require(version_name.endswith(suffix), f"Incorrect flavor version: {version_name}")
            version = version_name[:-len(suffix)]
            require(re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]*", version), "Unsafe/missing APK version")
            versions.add(version)
            version_codes.add(output["versionCode"])
            info = subprocess.check_output([tools / "aapt2", "dump", "badging", apk], text=True)
            minimum, target = SDKS[generation]
            require(f"name='{APP_ID}'" in info and f"versionName='{version_name}'" in info
                    and f"versionCode='{output['versionCode']}'" in info, f"Manifest/metadata mismatch: {apk}")
            require(f"minSdkVersion:'{minimum}'" in info and f"targetSdkVersion:'{target}'" in info,
                    f"Incorrect SDK bounds: {apk}")
            require(("application-debuggable" in info) == (build_type == "debug"),
                    f"Unexpected debuggable flag: {apk}")
            with zipfile.ZipFile(apk) as archive:
                require(archive.testzip() is None, f"Corrupt APK: {apk}")
            if build_type == "debug" or require_signature:
                subprocess.run([tools / "apksigner", "verify", apk], check=True)
            records.append((generation, architecture, apk))
        require(seen == expected_abis, f"{generation}: missing ABIs {expected_abis - seen}")
        require({p.name for p in directory.glob("*.apk")} == filenames,
                f"Unexpected APK files in {directory}")
    require(len(versions) == len(version_codes) == 1, "APK versions differ")
    return versions.pop(), records


def package_debug(version, records, dist, sha):
    require(re.fullmatch(r"[0-9a-f]{40}", sha), "Invalid commit SHA")
    short = sha[:7]
    date = datetime.datetime.now(datetime.timezone.utc).date().isoformat()
    dist.mkdir(parents=True, exist_ok=False)
    for flavor, abi, apk in records:
        shutil.copy2(apk, dist / f"BAI-debug-v{version}-{date}-{short}-{flavor}-{abi}.apk")
    changelog = Path("CHANGELOG.md").read_text()
    section = re.search(r"^## \[Unreleased\].*?(?=^## |\Z)", changelog, re.M | re.S)
    details = section.group().strip() if section else "See CHANGELOG.md for development changes."
    (dist / "debug-release-notes.md").write_text(
        f"# BAI {version} internal debug build\n\n"
        f"Commit: `{sha}`\nBuild date (UTC): {date}\n"
        f"Verified APKs: {len(records)}\n\n"
        "Debug-signed APKs for testing only; not production releases.\n\n"
        f"{details}\n", encoding="utf-8"
    )
    if output := os.environ.get("GITHUB_OUTPUT"):
        with open(output, "a", encoding="utf-8") as stream:
            stream.write(f"version={version}\nshort_sha={short}\ncount={len(records)}\n")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--flavor", choices=("all", *SDKS), default="all")
    parser.add_argument("--abi", choices=("all", *ABIS), default="all")
    parser.add_argument("--build-type", choices=("debug", "release"), default="debug")
    parser.add_argument("--root", type=Path, default=Path("app/build/outputs/apk"))
    parser.add_argument("--require-signature", action="store_true", help="also verify release signature")
    parser.add_argument("--dist", type=Path, help="copy verified debug outputs for CI upload")
    parser.add_argument("--sha", default=os.environ.get("GITHUB_SHA", ""))
    args = parser.parse_args()
    if args.dist and args.build_type != "debug":
        parser.error("--dist is for debug builds only")
    try:
        version, records = collect(args.root, args.flavor, args.abi, args.build_type,
                                   build_tools(), args.require_signature)
        if args.dist:
            package_debug(version, records, args.dist, args.sha)
        print(f"Verified {len(records)} {args.build_type} APKs, version {version}")
    except (OSError, ValueError, KeyError, subprocess.CalledProcessError) as exc:
        parser.exit(1, f"APK validation failed: {exc}\n")


if __name__ == "__main__":
    main()
