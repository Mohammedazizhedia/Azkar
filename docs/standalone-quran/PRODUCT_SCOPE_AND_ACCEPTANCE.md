# Standalone Quran Encyclopedia — Product Scope and Acceptance

**Status:** consolidated scope baseline from the project discussions; features below are not presumed implemented and remain subject to user review.  
**Implementation branch:** standalone-quran-app  
**Architecture rule:** one Quran engine, two hosts (Azkar-integrated and standalone).  
**No APK, emulator, device run or merge to main without explicit user approval.**

## Product definition

The deliverable is a complete independent Quran application and encyclopedia, not merely a standalone Mushaf viewer. The same reusable Quran engine must later serve Azkar without maintaining a duplicate reader or content pipeline.

## 1. Mushaf reader and Quran engine

- Complete 604-page Madinah Mushaf, Hafs an Asim, exact verified text and page layout.
- Page, surah, juz, hizb and ayah navigation; search by exact Quran text.
- Three presentation stages: normal Hafs page, expanded page, and distraction-free focus. The actual page area must use the maximum practical screen space without stretching, clipping or hiding Quran content.
- Phone/tablet, portrait/landscape, responsive layout, stable settings and back navigation.
- Word/ayah interaction, long-press actions, selected-ayah sharing, bookmarks and notes.
- Tajweed display with explicit legend, independent enable/disable and user-controlled colors.
- Page ornaments, frame and cards remain configurable and must not reduce the default page area unnecessarily.
- Audio controls must never cover Quran text; selected-ayah share highlight must clear after sharing.

**Acceptance:** all 604 pages open; no blank landscape state or reader crash; normal/expanded/focus stages behave distinctly; word/ayah hit-testing aligns with the rendered Mushaf; no text is clipped; settings survive process restart.

## 2. Quran knowledge encyclopedia

Each dataset is an independently versioned, attributed and licensed edition. No source may be silently merged with another.

- Multiple tafsirs with edition selection and side-by-side comparison.
- Translations by language and translator.
- Word meanings and contextual glosses.
- Morphology, roots, grammar and i'rab as distinct data types.
- Asbab al-nuzul.
- Qira'at and riwayah metadata, kept separate from the selected Hafs display.
- Mutashabihat, nasikh/mansukh, topics, related ayahs and study notes.
- Search by exact ayah text, surah/page/juz, word meaning, root or topic only when the relevant licensed dataset is installed.
- Source attribution, edition/version, partial-coverage indication and clear unavailable states.

**Acceptance:** every displayed item has a source and edition; every word span maps to the exact canonical ayah; no unsupported attribution or invented coverage; partial datasets are clearly marked; disabling a dataset does not alter the canonical Quran text.

## 3. Quran Wird Center

This is a complete planning and execution center, not a single daily counter.

- Create and manage multiple independent, simultaneous wirds.
- Targets by page, ayah/range, surah, juz or hizb.
- Daily, weekly, monthly and yearly recurrence; start/end dates; selected days; preferred time.
- Variable sequential wirds and fixed scheduled surah rules.
- Partial progress, multiple reading sessions, pause/resume, skip, completion and archive.
- Calendar showing planned, completed, partial, missed and rescheduled items.
- Missed-wird recovery and safe redistribution of remaining targets.
- Notifications with per-wird controls and quiet periods.
- Reader opens directly at the correct start position.
- Progress is recorded from actual reading/session events, not merely opening a page.
- Multiple wirds must not double-count the same reading event unless the user explicitly configures separate goals.

**Acceptance:** recurrence and calendar boundaries are deterministic; reopening a session does not duplicate progress; missed items can be recovered; multiple simultaneous plans remain independent; reminders respect host scheduling and time zone.

## 4. Khatmah Management Center

- Multiple concurrent khatmat with separate start date, target completion date and pace.
- Complete Quran, selected surahs or user-defined ranges.
- Automatic daily allocation based on remaining content and remaining days.
- Progress, remaining pages/ayahs, projected completion and schedule adjustment.
- Partial days, missed days, make-up reading, pause/resume and completion history.
- Khatmah-specific calendar, reminders and reports.

**Acceptance:** no progress is inferred from opening the reader; page/ayah completion is based on verified reading events; changing a deadline redistributes only the remaining target and preserves history.

## 5. Hifz, Muraja'ah and Tasmee Center

### Memorization and revision
- New memorization plans and separate revision schedules.
- Hide/reveal full page, surah, ayah, selected words or portions of an ayah.
- Progressive reveal and recall tests.
- Random ayah, continuation-from-middle, opening/ending ayah and mutashabihat tests.
- Track mastery by surah, page, ayah and word.
- Record mistakes: omission, substitution, order, repetition and hesitation.
- Build revision sessions from weak or overdue material.
- Teacher/student review workflow where supported.

### Tasmee and audio-assisted practice
- Record and replay the user's recitation.
- Synchronize verified reciter audio to ayah and word timings where supplied by the source.
- ASR may assist with text-level omission/substitution detection only when validated; do not claim reliable tajweed, makhraj or full recitation scoring from generic speech recognition.
- Offline memorization/revision tools wherever no external processing is required.

**Acceptance:** tests never reveal hidden content before the user's action; results link to exact ayah/word references; scoring limitations are explicit; user recordings remain private and deletable; no automatic upload.

## 6. Recitation and Audio Library

- Browse reciters, recitations, qira'at/riwayah and published surah coverage.
- Stream a selected surah or ayah/range where the source supports it.
- Queue multiple surahs sequentially; explicit pause, resume, cancel, retry and delete.
- Download clips or whole surahs only after explicit selection.
- Offline playback must not make network requests.
- Ayah/word synchronization and repeat ranges when verified timing data exists.
- Show reciter, riwayah, recording source, quality, file size and integrity status.
- Recording-level rights and offline redistribution/cache permissions are a release gate. API availability, a URL or checksum is not by itself a recording license.

**Acceptance:** published byte count/hash verified before installing full-surah files; clips never silently become whole-surah downloads; queue is sequential; offline playback works after network is disabled; only cleared recordings can be offered for redistribution/offline packaging.

## 7. Personal Quran Library

- Bookmarks, last-read position, personal notes/reflections and tags.
- Reading history and progress.
- Saved ayah collections and study lists.
- Private user data export/import and recovery.
- Independent storage namespaces for standalone and Azkar hosts by default.

**Acceptance:** user-authored notes and bookmarks survive upgrades; deletion/export is explicit; no host overwrites the other host's data.

## 8. Content and Download Center

- Signed catalog with stable package IDs, source, edition, version, license, attribution, coverage, size and SHA-256.
- Separate packages for Quran text, Mushaf pages, tafsir, translation, Tajweed, meanings, morphology, audio and study datasets.
- Resumable downloads, verified HTTP ranges, retry/cancel, atomic install, rollback and recovery.
- Storage estimates, reserve space, installed/partial/failed status, update and delete controls.
- No download button for a package without a complete source, license, validator, installer and reader path.

**Acceptance:** invalid signatures, wrong hashes, malformed archives, incomplete coverage and interrupted installs never become active content; updates preserve the last valid package.

## 9. Calendar, Time and Notifications

- Wird, khatmah, hifz and revision schedules share one scheduling contract.
- Azkar host reuses the existing Azkar calendar/time/notification source; do not create a parallel clock/calendar there.
- Standalone host owns its independent calendar/time/notification source.
- Time zone and daylight/time changes must not duplicate or silently skip scheduled items.

**Acceptance:** both hosts implement the same schedule contract while retaining their own time source, notification IDs and persistence.

## 10. Statistics and Reports

- Daily, weekly, monthly and yearly reading totals.
- Pages/ayahs read, completed wirds, khatmah progress and revision sessions.
- Hifz mastery, weak points, mistakes and review backlog.
- Streaks and consistency without treating a missed day as Quran progress.
- Exportable personal reports.

**Acceptance:** report totals reconcile with the underlying event ledger; reading, memorization and revision are separate measures.

## 11. Appearance, Accessibility and Personalization

- Light/dark themes and Quran paper themes.
- Adjustable Arabic font/scale, line spacing, contrast and display density.
- Frame, ornaments, Tajweed colors and difficult-word highlighting.
- Audio playback speed, repeat, reciter and riwayah choices.
- Phone/tablet layouts and portrait/landscape behavior.

**Acceptance:** settings are persisted, accessible, and do not alter canonical Quran content or cause clipping/overlap.

## 12. Cross-host integration

- The standalone app is independently installable and usable without Azkar.
- Azkar integrates the same reader/engine through a host adapter.
- Future reading-progress sync between Azkar and standalone is opt-in, versioned and conflict-aware; no cloud sync or data sharing without separate approval.
- Standalone calendar and Azkar calendar remain separate; the engine consumes host-provided scheduling services.

## Closed implementation gates

1. **Source and dependency closure:** licenses, provenance, hashes, coverage, storage, backup/restore and worker lifecycle.
2. **Shared engine:** page rendering, text, word/ayah mapping, audio and search.
3. **Core centers:** Wird, Khatmah, Hifz, Muraja'ah and Tasmee.
4. **Knowledge and content:** tafsir, translations, meanings, Tajweed, morphology, study datasets and download center.
5. **Standalone host:** independent home/navigation, calendar/time, notifications, settings and private library.
6. **Azkar host adapter:** reuse Azkar services without duplicating the engine or breaking daily-plan integration.
7. **Acceptance:** CI, phone and Huawei MatePad device tests, offline tests, data migration/recovery, and user review.

A center is not complete because its screen exists. It is complete only when its data model, workflows, persistence, tests, source rights (where relevant), offline behavior and device acceptance are complete.

## Current implementation truth — superseding the initial scaffold status (2026-12-31)

- The shared modules `:quran-domain`, `:quran-data`, and `:quran-reader-ui` exist and are integrated into the standalone `:quranApp` host. The standalone application ID is `ai.bfb.azkar.quran.standalone`; the active development branch is `standalone-quran-app`.
- Reader: the 604-page Quran.ws Madinah QVP/QVL page path, verified letter sidecars, Tajweed scheme, optional QVO ornaments, shared reader surface, saved last page, staged Normal/Expand/Focus modes, search and personal library are implemented in source. The optional Tanzil Uthmani/Hafs text package has a signed-catalog download/install path and shared storage repository. The reader header now receives actual surah/juz metadata, with hizb from the installed text package and a shared-map fallback when it is absent.
- Content: signed catalog, Quranpedia tafsir archives, Quranics V5 word meanings, Tajweed source payload and Tanzil text-source verification have recorded CI validation. Translation installation remains incomplete; translation UI activates only for a compatible installed payload.
- Study: Wird/Khatmah scheduling and reading progress, Hifz/Muraja'ah sessions and mastery, Tasmee private recording and attempt storage, topic links, statistics and personal library have connected source implementations. Source presence is not equivalent to complete device acceptance.
- Tasmee: Arabic normalization, CTC decoding, bounded local audio decoding, ONNX runner, conservative verse/span matching and word feedback are implemented in source. The model/text data package is optional and user-initiated; the reduced ARM64 ONNX Runtime is a build-time app dependency. Actual on-device inference and held-out recitation accuracy are not yet accepted.
- Recitations stream from the validated catalogue; offline redistribution remains disabled pending recording-specific rights. No unsupported audio package is exposed as downloadable.
- Current open gates: exact-head CI; Huawei MatePad and phone testing for package install/offline reading, audio permission/recording/inference, memory/performance, portrait/landscape, all reader sizes, frame/QVO rendering, accessibility/TalkBack, lifecycle and data recovery; complete licensed translation and remaining study/share workflows.
- No APK or emulator unless explicitly requested. No merge to `main` without explicit approval.
