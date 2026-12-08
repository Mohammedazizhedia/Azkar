# Quran metadata integrity — 2026-12-09

## Scope

This focused change hardens the existing offline Hafs package domain validator. It does not modify Quran text, page artwork, the reader UI, user progress, package identity, signing, or the download/publishing workflow.

## New invariant

A complete 6,236-ayah / 114-surah package must now satisfy all of the following for its location metadata:

- All 604 Madinah page numbers are present and page numbers never move backwards through the ayah sequence.
- All 30 Juz numbers are present and Juz numbers never move backwards through the ayah sequence.
- All 240 Hizb-quarter numbers are present and Hizb-quarter numbers never move backwards through the ayah sequence.
- Existing surah/ayah count, sequence, source, license, and checksum checks remain unchanged.

The checks validate structural ordering and coverage only. They do not certify that a supplied page/Juz/Hizb map is the official Madinah mapping; that still requires comparison against a trusted, licensed complete corpus and checksum-pinned source.

## Regression tests added

- Reject a package missing the final Juz while preserving the total ayah count.
- Reject a package missing the final Hizb quarter while preserving the total ayah count.
- Reject Juz metadata that moves backwards.
- Reject Hizb-quarter metadata that moves backwards.

## Validation status

- Source and JVM test changes are committed on `fix/quran-metadata-integrity-2026-12-09`.
- Exact-head CI has not yet run; do not mark tests, compile, lint, or package validation as passed.
- No APK was requested or built.
- Version `0.3.0-dev`, build `10`, and application/package identity remain unchanged.
- Physical-device and real-corpus acceptance remain open under Issue #5.
