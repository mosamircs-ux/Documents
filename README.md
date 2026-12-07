# DocPulse

<img alt="DocPulse Logo" src="graphics/docpulse_icon_512.png" width="120" />

**DocPulse** (`com.docpulse.reader`) is a fast, modern Material 3 document reader, organizer, and editor for Android featuring an Indigo & Teal design and Google AdMob Adaptive Banner support.

## Features
- Supports **PDF, DOCX, plain text, Markdown, CSV, and HTML** documents.
- Edit plain text, Markdown (with live preview & formatting toolbar), and CSV files directly on device.
- Organize folders, search inside documents, filter by file type, sort, and bookmark favorites.
- Switch cleanly between **System, Light, and Dark** DocPulse themes.
- Google AdMob **Adaptive Banner** integration (automatic test IDs in `debug`, configurable live IDs via `gradle.properties` or environment variables in `release`).

## Release Configuration
1. Set your live AdMob IDs in `gradle.properties` (or env vars `ADMOB_APP_ID` / `ADMOB_BANNER_AD_UNIT_ID`).
2. Configure release signing in `keystore.properties` (see `keystore.properties_sample`) or `SIGNING_*` environment variables.
3. Build Google Play release App Bundle:
   ```bash
   ./gradlew bundleGplayRelease
   ```
   Or release APK:
   ```bash
   ./gradlew assembleGplayRelease
   ```

## License & Attribution
DocPulse is a rebranded derivative based on **Fossify Documents** (`https://github.com/FossifyOrg/Documents`) and is distributed under the **GNU General Public License v3.0** (`LICENSE`).
