# Tanzil metadata source pin

The offline Quran package builder consumes structural metadata from:

- URL: https://tanzil.net/res/text/metadata/quran-data.xml
- Edition: Tanzil metadata v1.0 (2008–2009)
- SHA-256: 8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a
- UTF-8 size of the reviewed snapshot: 77,234 bytes
- License declared by the source XML: CC-BY

The hash was independently recomputed from a recovered source snapshot whose repository provenance names the official Tanzil URL, and matches the dated 2026-11-03 acquisition record documented in the Quran metadata audit. The builder verifies the downloaded bytes before parsing them. A mismatch stops package generation; it must never silently accept changed structural boundaries.

## Updating the pin

1. Retrieve the official URL in a reproducible environment and retain the exact response bytes.
2. Record retrieval date, byte size, SHA-256, metadata version, and source license.
3. Review all 604 page, 30 Juz, and 240 Hizb-quarter boundaries against the approved reference; rerun the full 6,236-ayah comparison and update its fixture/report.
4. Update METADATA_SHA256 only after review and add/adjust tests and provenance documentation in the same change.
5. Run the Android verification workflow and confirm the source-package artifact was generated from the reviewed input.

The current pin protects against silent upstream changes. It does not assert that the live endpoint will never change; a legitimate upstream update requires an intentional reviewed pin change.
