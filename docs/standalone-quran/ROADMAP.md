# Quran Replacement — Closed Roadmap

## Gate 0 — Discovery and baseline (current)
- [x] First-pass inventory of 146 Quran-related repository paths, major reader/store/worker files, specs and tests.
- [ ] Complete transitive dependency review of every Quran source, helper, resource and test.
- [ ] Inspect Quran-related branches/content repositories; identify latest proven source for each feature.
- [ ] Build parity matrix: complete / partial / hidden / broken / absent, including all current Mushaf features.
- [x] First-pass inventory of Quran text, 604 Madinah pages, Quranics V5 meanings, tajweed scheme, five tafsir package paths, MP3Quran v4 catalog/audio and content catalogs.
- [ ] Verify every binary archive, inner file, exact coverage, source/license and timing dataset.
- [ ] Validate dataset coverage, version, checksum, source and licensing claims.
- [ ] Record copy/adapt/rebuild decisions for each component.
- [ ] Map Azkar daily plan entities, Quran routines, completion/progress and notifications to the new Quran core.
- [ ] Define user-data migration and rollback for bookmarks, last position, progress, notes and preferences.
- [ ] Evaluate Quranpedia study services and QUL resources individually; decide Content Sync only with compliant backend and seven-day sync lifecycle.
- **Exit:** signed-off audit, feature parity and two-host architecture; no ambiguity about copied or external components.

## Gate 1 — Shared Quran implementation and two hosts
- [ ] Create canonical reusable Quran core/feature modules.
- [ ] Add Azkar host integration path and standalone Android host/build task.
- [ ] Standalone host has unique app identity, storage namespace, preferences, DB and independent lifecycle.
- [ ] Azkar host uses existing app identity, design/navigation/settings and real daily plan.
- [ ] Standalone host launches and works without Azkar installed or running.
- [ ] Keep current Mushaf intact as rollback; do not change `main` during development.
- **Exit:** both host configurations compile and launch independently; one shared Quran implementation.

## Gate 2 — Mushaf parity and reading foundation
- [ ] Preserve every current Mushaf feature and behavior; fix known defects.
- [ ] Port verified Quran text and Madinah page rendering.
- [ ] Pages/Text separation and atomic page switching.
- [ ] Correct normal/expanded/focus viewport behavior on phone/tablet.
- [ ] Traditional original style default; optional 3D style.
- [ ] Search, surah/juz/hizb/page navigation, last position, bookmarks and progress.
- **Exit:** feature parity checklist passes; content/page mappings pass integrity tests.

## Gate 3 — Azkar daily plan and user-data continuity
- [ ] Integrate Quran routines/goals, daily targets, completion and progress with Azkar daily plan.
- [ ] Ensure daily plan surfaces and Mushaf remain synchronized without duplicate Quran plans.
- [ ] Migrate existing bookmarks, reading position, progress, notes and relevant settings safely.
- [ ] Add rollback switch/path until replacement is stable.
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
- [ ] Memorization/repetition, khatma and reading plans.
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
- Develop on `standalone-quran-app` and keep this roadmap, PROJECT_STATE and CHANGELOG current.
- No new scope outside this closed plan without user approval.
- No APK builds, emulator sessions or changes to `main` unless explicitly requested/approved.
