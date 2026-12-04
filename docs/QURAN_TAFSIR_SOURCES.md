# Quran, Tafsir, and Recitation Data Governance

Last reviewed: 2026-12-04

## Quran text target

- Reading: Hafs 'an Asim.
- Script: Uthmani, exact source string preserved.
- Candidate text source: Tanzil Project Quran Text, Uthmani, version 1.1.
- Official download page: https://tanzil.net/download/
- License terms: https://tanzil.net/docs/text_license
- The published terms permit verbatim redistribution with source attribution and a link to Tanzil; changing the text is not permitted. Preserve the copyright/license notice in the package and app credits.
- Do not normalize, autocorrect, remove marks, or alter verse text for search, display, export, or rendering. A separate search-only normalized index is allowed and must never replace the display string.
- Every package must include source, version, license, SHA-256, riwaya, script, 114-surah/6236-ayah completeness metadata, and integrity verification before display.
- Colored tajweed requires a separately sourced and licensed rule/segment dataset. Do not infer tajweed colors from guessed character ranges. The UI must include a legend and an off switch.
- Page-faithful Madinah Mushaf rendering requires the selected licensed page images/font/layout assets and verified page/ayah mapping. Do not claim page-perfect rendering until that asset set is integrated and checked.

## Tafsir packages

Required selectable Arabic editions:
1. Tafsir Ibn Kathir.
2. Tafsir al-Tabari.
3. Tafsir al-Sa'di.
4. Tafsir al-Muyassar (optional).

Each edition is a separate optional downloadable package, with author/editor/publisher, edition/version, source URL, exact license and redistribution terms, SHA-256, language, and attribution. Render in a Bottom Sheet from the selected ayah. Keep source wording verbatim unless the edition license explicitly permits adaptation. Do not bundle or redistribute an edition until its exact source and license have been verified; a book being old or widely available does not itself prove the digital edition is public domain.

## Recitation

- Offline recitation and offline Adhan are product requirements.
- Each reciter/audio edition requires explicit redistribution rights, source attribution, file-level checksums, and an optional download manager.
- Do not bundle recordings based only on streaming availability or a generic API permission.

## Implementation boundary

Current code contains Quran/Tafsir provenance models and validation tests only. No full Quran text, page images, tajweed dataset, tafsir corpus, recitation audio, package installer, or reading UI is included yet. This document is a data-governance gate, not a claim that the Mushaf is complete.
