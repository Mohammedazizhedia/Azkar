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


## Word-level meanings and difficult-word glossary — source gate
- Candidate provider for Arabic word-level meaning data: Quranic Universal Library (QUL) / Tarteel. QUL states that resources may have different rights and that each resource's own licensing must be checked; a general statement that QUL data can be used in commercial projects is not a blanket license for every resource.
- Before importing any Arabic gloss/word-meaning dataset, pin the exact QUL resource ID, language, author/publisher, version, source checksum, redistribution terms, and required attribution. Keep the source wording and its meaning type (lexical gloss, contextual meaning, or explanatory note) distinct.
- Quranic Arabic Corpus morphology is a separate candidate only for linguistic annotations. Its FAQ describes GNU GPL terms and non-commercial research use; do not include it in a distributable commercial app without written permission/compatible licensing review.
- Do not synthesize an Arabic word meaning from an English gloss or machine translation and present it as a verified tafsir. If no vetted Arabic source is available, show no gloss rather than a guessed meaning.
- Word-level spans must be validated against the exact source ayah string. The app's visual "difficult word" flag is editorial metadata, not a claim that the word is objectively difficult for every reader.
