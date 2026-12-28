# Quran Replacement — Closed Roadmap

## Gate 0 — Discovery, current-reader completion and baseline (current)
- [x] First-pass inventory of 146 Quran-related paths, major reader/store/worker files, specs and tests.
- [x] Source-level inventory of current Mushaf foundations and major blockers (Pass 2).
- [x] Verify Penpot-ready Quran Reader board, component board, semantic tokens, Mushaf preview and approved frame asset exist.
- [x] Compare ready Mushaf projects: Quran.ws QVP, WARATTIL, Mushaf Imad and Quran for Android; record license and adoption decisions.
- [ ] Complete transitive dependency review of every Quran source/helper/resource/test.
- [ ] Build complete feature parity matrix: complete / partial / hidden / broken / absent.
- [ ] Verify every QVP/QVL page package and inner asset against the signed release manifest; exact 604-page inventory.
- [ ] Validate Quran text/ayah/page/word mapping, including documented segmentation exceptions.
- [ ] Verify every tafsir/translation/word/tajweed binary archive, hash, exact coverage, source and license.
- [ ] Complete MP3Quran v4 rights, redirect, timing, download, offline and device audit.
- [ ] Complete Share Studio visual/functional acceptance and reflections privacy decision.
- [ ] Fix and prove normal/expanded/focus page viewport utilization on phone/tablet.
- [ ] Verify page gestures, crash paths, settings persistence, RTL, accessibility and landscape.
- [ ] Map V2 daily-plan projected Quran items to exact targets, session progress, completion and reminders.
- [ ] Define data migration and rollback for bookmarks, last position, progress, notes, settings and downloaded packages.
- [ ] Record copy/adapt/rebuild decision for each component.
- **Exit:** current Mushaf P0/P1 completion checks closed; signed-off feature parity, data/licenses, and two-host architecture.

## Gate 1 — Shared Quran implementation and two hosts
- [ ] Extract platform-neutral Quran domain/validation/search/target logic into a reusable Quran core.
- [ ] Extract Android Quran data, page stores/installers, study packages, audio and workers into reusable Android modules.
- [ ] Split monolithic reader into page surface, text reader, navigation, study, audio, share and settings components.
- [ ] Add Azkar host integration path and standalone Android host/build task.
- [ ] Standalone host has unique app identity, storage namespace, preferences, DB and independent lifecycle.
- [ ] Azkar host uses existing app identity, navigation/settings and real daily plan.
- [ ] Standalone host launches and works without Azkar installed or running.
- [ ] Keep current Mushaf intact as rollback; do not change `main` during development.
- **Exit:** both host configurations compile and launch independently while using the same Quran implementation.

## Gate 2 — Mushaf parity and reading foundation
- [ ] Preserve every current Mushaf feature and behavior; fix known defects.
- [ ] Use verified Quran text and the complete 604-page QVP Mushaf with paired letter layers where licensed.
- [ ] Pages/Text separation and atomic page switching.
- [ ] Correct normal/expanded/focus viewport behavior on phone/tablet.
- [ ] Traditional original style default; optional Azkar 3D/ornament style.
- [ ] Search, surah/juz/hizb/page navigation, last position, bookmarks and progress.
- **Exit:** feature parity checklist passes; content/page mappings pass integrity tests.

## Gate 3 — Azkar daily plan and user-data continuity
- [ ] Integrate Quran routines/goals, daily targets, completion and progress with Azkar V2 daily plan.
- [ ] Ensure daily plan surfaces and Mushaf stay synchronized without duplicate Quran plans.
- [ ] Migrate bookmarks, reading position, progress, notes and relevant settings safely.
- [ ] Add rollback path until replacement is stable.
- **Exit:** daily plan and migration acceptance pass on test data; no loss of current user state.

## Gate 4 — Study and Quran sciences
- [ ] Ayah selection, notes/reflections, multi-ayah share and preview.
- [ ] Tafsir framework and verified editions.
- [ ] Word meanings, roots, difficult words, tajweed overlays.
- [ ] Translation, i'rab/grammar, asbab al-nuzul, similar ayat and approved datasets.
- **Exit:** each dataset has provenance/license/coverage verification and correct offline behavior.

## Gate 5 — Recitation and memorization
- [ ] Reader catalog and riwaya metadata.
- [ ] Playback, controls, queues/playlists, repeat, ayah and word timing when reliable.
- [ ] Download, integrity validation, storage controls and offline playback.
- [ ] Memorization/repetition and khatma workflows.
- **Exit:** no overlap with Mushaf; playback/offline workflows pass tests.

## Gate 6 — External extensions and interoperability
- [ ] Integrate only external services/datasets that pass source and license audit.
- [ ] Versioned standalone share/deep-link/export contracts where useful; no hidden runtime coupling.
- [ ] Graceful offline behavior and clear online-only labels.
- **Exit:** external integrations documented and independently removable.

## Gate 7 — Full quality gate, APK option and replacement approval
- [ ] Phone/tablet, portrait/landscape, light/dark, RTL, large-font and accessibility audit.
- [ ] Quran/data/source integrity; package install/update/remove/recovery tests.
- [ ] Compile both Azkar host and standalone host; unit tests, lint, dependency/license/security review.
- [ ] Device acceptance including Huawei MatePad 2023 / HarmonyOS 4.2.
- [ ] Standalone APK produced only when explicitly requested.
- [ ] User review and explicit approval of replacement.
- **Exit:** all P0/P1 defects closed; user accepts candidate; then selectively merge the approved implementation into `main`, keeping rollback until stable.

## Operating rules
- Develop on `standalone-quran-app`; keep this roadmap, PROJECT_STATE and CHANGELOG current.
- No scope outside this closed plan without user approval.
- No APK builds, emulator sessions or changes to `main` unless explicitly requested/approved.
