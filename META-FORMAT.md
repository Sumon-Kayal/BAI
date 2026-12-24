# Exported APK metadata format

## Overview

Since version 3.10, SAI has added metadata to the `.apks` files it exports. BAI uses this metadata format.

BAI writes UTF-8 JSON metadata to the root of its `.apks` ZIP archive, along with the selected APK files. The archive contains both metadata versions for compatibility with SAI and BAI:

- `meta.sai_v2.json` (written first)
- `meta.sai_v1.json` (backward compatibility)
- `icon.png` (optional; only written when the icon can be saved)

The app backs up APK files only, not app data or OBB files. Exporting a single APK as a plain `.apk` does not add this archive metadata.

## `icon.png`

The optional app icon in PNG format. The image size depends on device DPI; there is no required exact size. A missing icon does not invalidate the metadata.

## `meta.sai_v1.json`

This JSON file contains metadata about the app. The versioned filename allows the format to be identified and updated later.

All fields are contained in the root JSON object. The following table describes the fields; it is not a formal [JSON Schema](https://json-schema.org/).

| Field | Type | Description |
| --- | --- | --- |
| `package` | string | App package name. |
| `label` | string | App name or label. |
| `version_code` | long | App version code. |
| `version_name` | string | App version name. |
| `export_timestamp` | long | Export time in milliseconds since the Unix epoch. |

### Example (v1)

```json
{
  "export_timestamp": 1586784470720,
  "label": "GitHub",
  "package": "com.github.android",
  "version_code": 73,
  "version_name": "1.1.0"
}
```

## `meta.sai_v2.json`

Introduced in SAI 4.0, this updated JSON format adds information about split APKs, minimum and target SDK versions, and backup components for managed backups.

All fields are contained in the root JSON object. The following table describes the fields; it is not a formal [JSON Schema](https://json-schema.org/).

| Field | Type | Description |
| --- | --- | --- |
| `package` | string | App package name. |
| `label` | string | App name or label. |
| `version_code` | long | App version code. |
| `version_name` | string | App version name. |
| `export_timestamp` | long | Export time in milliseconds since the Unix epoch. |
| `split_apk` | boolean | True if the app is a split APK. |
| `meta_version` | long | Metadata file version; currently `2`. |
| `min_sdk` | optional long | Minimum Android SDK version of the backed-up app; absent on API 23 (Android 6). |
| `target_sdk` | optional long | Target Android SDK version of the backed-up app; absent on API 23 (Android 6). |
| `backup_components` | optional array | Backup component objects; BAI adds an APK-files component when writing an `.apks` backup. |

### Backup components

| Field | Type | Description |
| --- | --- | --- |
| `type` | string | Currently `apk_files` for a BAI-created backup. |
| `size` | long | Sum of the selected APK file sizes in bytes (not the size of the entire ZIP archive). |

BAI does not write or consume a `data` field in these component objects. Readers should tolerate absent optional fields and older v1 archives.

### Example (v2)

```json
{
  "backup_components": [
    {
      "size": 6223899,
      "type": "apk_files"
    }
  ],
  "export_timestamp": 1591311108223,
  "split_apk": true,
  "label": "GitHub",
  "meta_version": 2,
  "min_sdk": 23,
  "package": "com.github.android",
  "target_sdk": 29,
  "version_code": 109,
  "version_name": "1.2.0"
}
```
