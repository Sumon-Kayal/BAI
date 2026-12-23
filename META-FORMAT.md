# Exported APK metadata format

## Overview

Since version 3.10, SAI has added metadata to the `.apks` files it exports. BAI uses this metadata format.

The metadata consists of three files in the root directory of an `.apks` file, which is a renamed ZIP archive:

- `icon.png`
- `meta.sai_v1.json`
- `meta.sai_v2.json`

## `icon.png`

The app icon in PNG format. The image size depends on the device DPI; there is no required exact size.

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
| `meta_version` | long | Metadata file version. |
| `min_sdk` | long | Minimum Android SDK version supported by the app. |
| `target_sdk` | long | Target Android SDK version of the app. |
| `backup_components` | array | Backup component objects, described below. |

### Backup components

| Field | Type | Description |
| --- | --- | --- |
| `type` | string | Backup component type. |
| `size` | long | Backup component size in bytes. |
| `data` | optional string | Optional data specific to the component. |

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
