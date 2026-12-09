# Quranic ayah card formatting — 2026-12-09

## Decision

- Preserve the V11 source JSON exactly as received; this change is presentation-only.
- Remove the outer curly braces used as source markup from the rendered Quranic card text. Do not add replacement wrapper braces.
- Keep the Arabic ayah text, embedded verse numbers, basmala element, and trailing surah/ayah reference unchanged.
- Ordinary adhkar text remains unchanged.
- This directly addresses V11 records 77 (Al-Falaq) and 78 (An-Nas), whose source text includes outer braces around the ayah body.

## Implementation

- Updated `DhikrTextPresentation.displayContent` to expose the already-normalized `contentText` without re-wrapping it in braces.
- Updated JVM tests for generic Quranic text and basmala-separated surah text.
- Added explicit Al-Falaq and An-Nas presentation regression coverage, including verse numbers and surah/ayah references.

## Validation boundary

- Tests are added but have not yet been run in GitHub Actions at this checkpoint.
- No source JSON, Quran package, canonical content record, count, benefit, source citation, app version, build number, package ID, or signing configuration is changed.
- No APK or physical-device test is claimed.
