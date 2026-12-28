# Azkar Quran — Standalone Application Charter

## Product decision
Build a complete, independent Quran application that is visually and behaviorally compatible with the Azkar product family, while remaining a separate installable Android application.

## Isolation rules (non-negotiable)
- Work only on branch `standalone-quran-app`.
- Never merge this branch into `main`, open a merge PR to the current Azkar app, or modify `main` as part of this project.
- Do not wire the Quran app as a feature/module inside the existing Azkar application.
- Deliver a distinct Android application ID, launcher identity, app data directory, preferences, database, notifications, workers, and release lifecycle.
- The existing Azkar app remains unchanged and independently buildable.
- Copy/adapt only the required Quran functionality, visual tokens, assets, and interoperable contracts from the current application. Do not copy unrelated adhkar, prayer, widget, or daily-plan features.
- Preserve source provenance, licenses, package checksums, and original Quran text exactly. Never replace or mutate canonical Quran text through optional content packages.

## Compatibility contract with Azkar
- Reuse the Azkar family visual language: emerald, matte dark, restrained gold, ivory/page paper, Arabic typography, RTL, and matching interaction patterns.
- Use a distinct package/application ID (proposed: `ai.bfb.azkar.quran`; verify uniqueness before implementation).
- Keep interoperability optional and explicit: share ayah/selection payloads, deep links, and bookmarks/export formats only through documented versioned contracts. No shared runtime database or hidden coupling.
- Support Android phones and tablets, portrait/landscape, light/dark, offline-first operation, and devices without Google services. Primary device acceptance target: Huawei MatePad 2023 / HarmonyOS 4.2.

## Product scope
Create a full Quran study and Mushaf application, not a reduced reader. Inventory and port/adapt all relevant proven capabilities from the current Azkar Quran reader:
- Quran text and verified Madinah Mushaf pages (604 pages), Hafs 'an Asim, page/surah/juz/hizb navigation, search, last position, bookmarks, reading progress, khatma and reading goals.
- Separate Pages and Text readers; normal/expanded/focus viewport stages; original traditional Quran ornament mode and optional 3D style; page frame, ornaments, page medallions, surah heading, footer metadata; font/contrast/reading controls.
- Ayah selection, multi-ayah share, text/image share templates and preview, notes/reflections, word actions, tafsir panel, difficult-word meanings, tajweed color layers.
- Recitation library, reader/riwaya catalog, streaming/playing, ayah timing where available, downloads, offline playback, playlists/queues, repeat and memorization workflows.
- Tafsir and Quran sciences library: al-Muyassar, al-Sa'di, al-Baghawi, al-Tabari, Ibn Kathir editions where licensing and provenance are verified; translations, word meanings/roots, grammar/i'rab, reasons of revelation, Quranic vocabulary, similar verses, readings, reflection material where reliable and licensed.
- Signed content catalog, download center, package verification, checksums, progress/retry/resume/cancel, storage management, offline install/remove, source/version/license display.
- Search, bookmarks, notes, recitation state, settings, accessibility, responsive tablet study layouts, robust loading/error/empty states.
- Additional distinctive capabilities only after source, licensing, accuracy, and offline policy are assessed.

## Content and trust rules
- Quran text, ayah boundaries, page mapping, and canonical ordering are immutable and source-pinned.
- Optional datasets must be isolated by content type, edition, language, source, version, license, and checksum.
- No fabricated tafsir, attribution, recitation, timing, virtue, or metadata.
- Distinguish what is bundled, downloadable, synced online, and merely linked to an external provider.
- External content is not considered integrated until it is tested, license-checked, version-pinned, checksum-verified, and usable in the app.
- Respect licenses and attribution requirements; do not redistribute a dataset or audio unless its license permits it.

## Quality gates
- Static source audit and feature matrix before porting.
- Data audit: 114 surahs, 6,236 ayahs, 604 pages, ordering/mapping and source integrity.
- Package audit: metadata, coverage, hash, license, install/remove, offline behavior, interrupted download and recovery.
- UI audit: phone/tablet, portrait/landscape, light/dark, RTL, large text, accessibility, safe areas, no clipping/overlap.
- Functional audit: navigation, selection, audio, study panels, search, bookmarks, notes, share, downloads and offline launch.
- CI: compile, unit tests, lint, source validation, dependency/license checks. No APK or emulator unless explicitly requested.
- A feature is not "done" until its acceptance test and source evidence are recorded.

## Definition of done
A separate signed/debug-installable app with a unique identity; all accepted Quran reader capabilities and approved external extensions; audited Quran/content integrity; tested phone/tablet layouts and offline workflows; documented interoperability with Azkar; and no changes merged into the existing Azkar app.
