# Quranic ayah card formatting — 2026-12-09

## Decision

- Preserve the V11 source JSON exactly as received; this change is presentation-only.
- Remove the outer curly braces used as source markup from the rendered Quranic card text. Do not add replacement wrapper braces.
- Keep the Arabic ayah text, embedded verse numbers, basmala element, and trailing surah/ayah reference unchanged.
- Ordinary adhkar text remains unchanged, including literal brace pairs after a basmala when no Quranic reference identifies an ayah.
- This directly addresses V11 records 77 (Al-Falaq) and 78 (An-Nas), whose source text includes outer braces around the ayah body.

## Implementation

- Updated `DhikrTextPresentation.displayContent` to expose the already-normalized `contentText` without re-wrapping it in braces.
- Updated parser cleanup after basmala separation to strip a brace pair only when the record has an explicit Quranic reference.
- Confirmed the adhkar card in `MainActivity.kt` renders `textPresentation.displayContent`, so this presentation fix is used by that card.
- Added JVM regression tests for generic Quranic text, basmala-separated text, Al-Falaq, An-Nas, and preservation of literal braces without a Quranic reference.

## Validation boundary

- GitHub Actions run for the prior head was observed pending; the latest head still needs its own exact-head run to finish.
- No local Gradle test run or build is claimed.
- No source JSON, Quran package, canonical content record, count, benefit, source citation, app version, build number, package ID, or signing configuration is changed.
- No APK or physical-device test is claimed.
