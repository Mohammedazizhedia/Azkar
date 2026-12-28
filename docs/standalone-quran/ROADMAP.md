# Standalone Quran — Closed Roadmap

## Gate 0 — Discovery and baseline (current)
- [x] First-pass inventory of 146 Quran-related repository paths, major reader/store/worker files, specs and tests.
- [ ] Complete transitive dependency review of every Quran source, helper, resource and test.
- [ ] Inspect all Quran-related Git branches and content repositories; identify the latest proven source for each feature.
- [ ] Build a feature matrix: complete / partial / hidden / broken / absent.
- [x] First-pass inventory of Quran text, 604 Madinah pages, Quranics V5 meanings, tajweed scheme, five tafsir package paths, MP3Quran v4 catalog/audio and content catalogs.
- [ ] Verify each binary archive, inner file, exact coverage, source/license and timing dataset.
- [ ] Validate dataset coverage, version, checksum, source and licensing claims.
- [ ] Record the copy/adapt/rebuild decision for each component.
- [ ] Add word/letter-synchronized playback using exact word identities and MP3Quran timing data, subject to reliability and source review.
- [ ] Evaluate Quranpedia's 12 ayah-study services and per-book tafsir catalog; evaluate QUL resources individually.
- [ ] Decide Content Sync integration only with a compliant backend and seven-day sync lifecycle.
- **Exit:** signed-off audit and architecture; no unresolved ambiguity about what will be copied or what is externally sourced.

## Gate 1 — Isolated application foundation
- [ ] Create a standalone Android application module and unique application ID.
- [ ] Give it independent app name/icon, storage, preferences, database, workers, notifications, and build/version identity.
- [ ] Reuse only necessary Quran dependencies, source assets, typography, and Azkar design tokens.
- [ ] Ensure the existing Azkar app build/configuration remains untouched.
- **Exit:** separate app compiles and launches independently; no runtime dependency on the existing app module.

## Gate 2 — Mushaf and reading foundation
- [ ] Port verified Quran text and Madinah page rendering.
- [ ] Pages/Text separation and atomic page switching.
- [ ] Correct natural/expanded/focus viewport behavior on phone/tablet.
- [ ] Traditional original style default; optional 3D style.
- [ ] Search, surah/juz/hizb/page navigation, last position, bookmarks and progress.
- **Exit:** content and page mappings pass integrity tests; reading/navigation acceptance passes.

## Gate 3 — Study and Quran sciences
- [ ] Ayah selection, notes/reflections, multi-ayah share and preview.
- [ ] Tafsir framework and verified editions.
- [ ] Word meanings, roots, difficult words, tajweed overlays.
- [ ] Translation, i'rab/grammar, asbab al-nuzul, similar ayat and other approved datasets.
- **Exit:** each dataset has provenance/license/coverage verification and correct offline behavior.

## Gate 4 — Recitation and memorization
- [ ] Reader catalog and riwaya metadata.
- [ ] Playback, recitation controls, queues/playlists, repeat, ayah timing when available.
- [ ] Download, integrity validation, storage controls and offline playback.
- [ ] Memorization/repetition and reading/khatma plans.
- **Exit:** no overlap with Mushaf; playback and offline workflows pass device-independent tests.

## Gate 5 — External extensions and interoperability
- [ ] Integrate only distinguished external services/datasets that pass source and license audit.
- [ ] Versioned optional share/deep-link/export contract with Azkar; no shared runtime state.
- [ ] Graceful offline behavior and clear online-only labels.
- **Exit:** external integrations are documented and independently removable.

## Gate 6 — Full quality gate and release candidate
- [ ] Phone/tablet, portrait/landscape, light/dark, RTL, large-font and accessibility audit.
- [ ] Quran/data/source integrity; package install/update/remove/recovery tests.
- [ ] Compile, unit tests, lint, dependency/license/security review.
- [ ] User review of APK only when explicitly requested.
- **Exit:** all P0/P1 defects closed; user accepts candidate. Project remains isolated until explicit approval of a future release strategy.

## Operating rules
- Work only on `standalone-quran-app`.
- Keep this roadmap, PROJECT_STATE, and CHANGELOG current after each meaningful milestone.
- No new feature creep outside the closed scope without user approval.
- No APK builds, emulator sessions, or merges unless explicitly requested.
