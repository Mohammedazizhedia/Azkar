# Current Azkar Mushaf — Completion Audit (Pass 2)

Audit date: 2026-12-28  
Audited baseline: `standalone-quran-app`, based on `main` commit `773aa85a8c074845f19fd890ad81551c268164e2`.  
Scope: current source, Quran-related tests, package stores/installers, daily-plan contracts, and design handoff. This is a source audit, not device acceptance.

## Executive decision

The current Mushaf has a substantial working foundation. We should **not replace its rendering engine with a random complete app**. The best technical base is already integrated: Quran.ws QVP native vector rendering + verified page/letter package handling + the existing Azkar reader/study/audio/daily-plan services.

The current reader is not yet a proven release-ready whole. Finish the following gaps before porting it into the shared two-host architecture.

## Confirmed foundations in source

| Area | Existing foundation | Evidence / boundary |
|---|---|---|
| Printed Mushaf | Quran.ws QVP Android renderer 0.11.0, pinned AAR SHA-256, QVP page decoding, 604-page package contract and page store | `QuranWsPageSurface.kt`, `QuranWsPageStore.kt`, `QuranWsMadinahPagesInstaller.kt`, `androidApp/build.gradle.kts`. Exact physical-device behavior remains unverified. |
| Word/ayah interaction | QVP word tap, long-press selection, selected ayahs, word-key highlights, optional QVL letter layer | Source exposes exact word identities and selected-ayah callbacks. Verify all page/letter pairings against the release manifest. |
| Reader modes | Pages and Text surfaces; normal/expanded/focus presentation stages; zoom and page gestures | Stage and gesture code exists. The known viewport issue (page uses substantially less than available screen) is still an acceptance defect until measured and corrected on phone/tablet. |
| Mushaf decorations | QVP ornament data plus approved Azkar ornamental frame as a separate overlay | Keep Quran page content and paper independent from decorations. Do not replace approved art with a generic frame. |
| Quran text | Quran.ws Hafs source adapter and Tanzil-based source/provenance path | Preserve the exact selected Hafs edition and word boundaries. Do not silently merge text editions. |
| Navigation/search | Surah/page/juz navigation, offline search, last position and bookmarks | Domain/store/test coverage exists; verify all navigation targets against the canonical page map. |
| Study | Quranics V5 word-meaning package, exact QVP word keys, difficult-word highlights, tajweed scheme support, tafsir package store and lookup | The installer/store code exists. Each actual edition still needs its own binary/hash/license/coverage verification and an end-to-end offline acceptance test. |
| Recitation | MP3Quran v4 catalog, stable recitation codes, ayah timing, queues, explicit clip/surah downloads and local store | Do not equate API access with redistribution rights. Verify provider terms, redirected hosts, timing accuracy, offline playback and Huawei behavior. |
| Sharing | Multi-ayah selection (up to 30), ordered payload collection, image/text path, share-card renderer and Android multiple-file handoff | Source path exists; test long passages, Arabic fidelity, overflow, template preview and actual share/save flows. |
| Daily plan | Quran rule repository, Quran rule editor, V2 plan projection/session context and unit/instrumentation tests | Foundation exists. Complete end-to-end mapping from projected Quran item → exact target pages/ayahs → reader progress → completion, with no duplicate plan item or false completion. |
| User data | Reading settings, last page, bookmarks, reflections and recitation storage contracts | Reflections currently use SharedPreferences; decide privacy-safe storage/encryption before standalone extraction and migrate without data loss. |

## Work that must be completed in the current Mushaf first

### P0 — reading surface and data correctness
1. **Viewport utilization:** repair and prove the three existing stages, not add duplicate modes:
   - Stage 0: normal Hafs printed-page fit, default.
   - Stage 1: expanded page using available viewport while preserving proportions.
   - Stage 2: focus, remove frame/chrome and maximize reading area.
   - Current source already calls QVP magnification/fill-height. The user's reported ~60% viewport use means this is not accepted. Inspect the parent Compose constraints, page/dress sizing and tablet/phone insets; no stretching or cropping of Quran text.
2. **604-page integrity:** validate every QVP page and its paired QVL letter layer against the signed manifest, including page number, format version, byte size and SHA-256. Verify the exact page release used by the current branch; do not infer completion from the installer code alone.
3. **Canonical text mapping:** validate all 6,236 ayahs, 604 pages and QVP word identities. Retain the documented four segmentation-exception ayahs and two orthographic word exceptions rather than inventing fuzzy matches.
4. **Gesture reliability:** prove swipe/page-turn, pinch stage transitions, zoom, word tap, long-press ayah selection and scrolling do not conflict. Add regression tests for boundaries and transition state.
5. **Reader crash path:** run static path review for QVP page decode, package recovery, ornament dressing, settings load and page transition. The prior crash report is not closed until reproducible tests and user-device verification pass.

### P1 — finish study, audio and share
6. **Offline study packages:** for every enabled tafsir/translation/word/tajweed package, verify source edition, license, outer archive hash, inner file hashes, exact coverage and offline lookup. A selector or download link is not proof that a package is installed.
7. **Recitation:** verify v4 catalog, clip 302/202/404/429/503 handling, trusted final hosts, timing files, explicit user download, atomic storage, offline playback and deletion. Do not bundle audio without rights.
8. **Share Studio:** verify multi-ayah rendering/export, all approved formats, source attribution, preview/edit controls, save and Android share handoff. Never silently truncate Arabic text.
9. **Personal notes:** move reflections to an appropriate private store before standalone packaging; keep notes separate from canonical Quran content.
10. **Accessibility and responsive UI:** TalkBack labels/actions, touch targets, large Arabic text, RTL, landscape and phone/tablet safe areas.

### P1 — daily-plan continuity
11. Connect V2 projected Quran tasks to exact target ranges and the same session identity throughout the reader.
12. Count progress only for pages/ayahs actually read within the task range; opening a page must not automatically complete it.
13. Test one-time and repeating Quran targets, dates, reminders, pause/skip/reopen, completion and archive/restore.
14. Preserve existing plan state and avoid creating a second independent Quran plan in the Azkar host.

## Architecture blocker before the new app

The repository currently includes only `:core-domain` and `:androidApp` in `settings.gradle.kts`. Most Quran UI, data stores, installers, workers and even some domain models are still under `androidApp`; `QuranReaderScreen.kt` is a very large monolithic Compose source file. Therefore the current reader is **not yet a reusable feature module**.

Before adding the standalone APK host:
- Extract platform-neutral Quran domain models, page/word mapping, search, reading targets and validation into a dedicated Quran core module.
- Extract Android data/storage/install/audio adapters into a reusable Android Quran data module.
- Split the reader into page surface, text reader, navigation, study, audio, share and settings components with stable contracts.
- Keep Azkar daily-plan adapters in the Azkar host; do not make the reusable Quran core depend on Azkar's daily-plan implementation.
- Keep a standalone host that uses the same Quran core but supplies its own plan adapter and storage namespace.
- Add a migration adapter for current bookmarks, last page, notes, reading settings and downloaded content.

## Evidence boundary

- Source files and tests demonstrate implementation contracts, not successful execution on the user's device.
- No emulator or physical device was run for this audit.
- No APK was built.
- No code was changed in `main`.
- Gate 0 remains open until the data/license, end-to-end, architecture and current-reader defect checks above are closed.



## QVP 0.11.0 viewport contract review — 2026-12-28
- Reviewed the exact upstream v0.11.0 source tag (commit 3b65c408c4e97c8ad852379669a29c41fb121503); GitHub reports the signed tag valid. This is not an independent AAR-byte verification.
- QVP fillHeight adds vertical leading between printed lines to fill viewport height; it does not widen text or scale glyphs. QVP printed-page fit preserves aspect ratio and may be height-limited on landscape displays.
- The current app sets the same MAGNIFY + fillHeight configuration for stages 1 and 2. Stage 2 removes footer/frame chrome, but no distinct initial width-first scale is configured. Thus source inspection does not support a claim that stage 1 expands page width or stage 2 independently zooms further.
- Required next evidence: measured content/page bounds and fit matrix for representative pages in phone/tablet portrait/landscape, with and without ornament dress; then gesture, word-hit and overlay alignment checks.
- No source patch, AAR binary verification, build, APK, emulator or device test.


## Standalone reader follow-up — 2026-12-29
- Exact-head CI run `52532921866` passed on `f1a6f4d`: unit tests, Android test compilation, Kotlin Debug/Release compilation, lint, and Quran source/package validation. This is code/CI evidence only; no APK or emulator ran.
- Static review found the Focus-stage floating Back control bypassed the staged Back handler. It was corrected to use the same handler as Normal/Expand, restoring the intended Focus → Expand → Normal → exit sequence. Fix commit: `0ffb3299218e16b1467ea6f5f16f510b22605c70`.
- Remaining P0 evidence is still open: CI has not yet demonstrated full per-page QVP/QVL inventory and sidecar mapping for the exact installed release unless the archive-backed checks are actually available in the workflow; the device viewport, gesture, touch-hit, lifecycle and crash acceptance also remain open. The existing tests verify important installer recovery, hashes, headers, all-page text availability, and the full word-sidecar audit when the CI archive is supplied, but those contracts are not a substitute for physical-device acceptance.

- Follow-up static review found the Activity's generic system BackHandler could still exit the Mushaf directly while Focus/Expand was active. Added a reader-scoped BackHandler for stages 1–2, so system Back now uses the same staged transition as the visible Back controls. Commit `c32a85ba865df02176fad698564d35a1e6267a3e`; exact-head verification pending.


## Staged BackHandler compile repair — 2026-12-29
- The exact-head verification run `52540227224` failed in `:quran-reader-ui:compileDebugKotlin` and `:quran-reader-ui:compileReleaseKotlin`: `androidx.activity.compose.BackHandler` was unresolved because the reusable UI module did not declare `androidx.activity:activity-compose`.
- Added the same pinned `1.10.0` Activity Compose dependency already used by the Azkar host to `:quran-reader-ui` in commit `9465716d1e87f8ae6d99ece6af793d3457f6bdf0`.
- The staged visible/system Back fix is therefore source-corrected but not yet CI-verified on the new head. The failed run also passed all Quran source/package validation steps; no APK or emulator ran.
- Separate viewport audit remains open: the shared surface currently requests the same QVP MAGNIFY mode for stages 1 and 2 and passes `fillHeight = false`; stage 2 primarily gains space by removing chrome. Do not claim the width-first expanded stage is complete until measured viewport evidence and a distinct stage behavior are implemented and validated.


## Stage 1 viewport implementation — 2026-12-29
- Updated `QuranReaderSurface.kt` so Stage 1 enables the QVP 0.11.0 native `fillHeight` layout, while Stage 0 remains the printed fit and Stage 2 remains chrome/frame-free focus. The shared page surface already detects this change and calls `relayout()` + `resetView()` when `fillHeight` changes.
- The pinned upstream v0.11.0 Android source confirms `fillHeight` opens printed line leading to fill the padded viewport; it does not stretch glyphs or change the printed page width. This is a distinct Stage 1 behavior, but it does **not** by itself close the requested width-utilization defect. Measure page bounds and assess width-first scaling separately before acceptance.
- Source change commit: `9d92be772de2e0054a0b8688ed176f4c5c6952bd`. Exact-head CI and phone/tablet visual acceptance remain pending. No APK/emulator.



## Canonical QVP sidecar shared-ID validation — 2026-12-29
- The real Quran.ws v0.11.0 data specification states that each `NNN.words.json` entry carries `w`, the word number from the quran-text release; it is intentionally not the QVP word key because numbering has gaps.
- Strengthened `QuranWsHafsTextSource.verifyPageWordSidecar` to require `w` and compare it against the Hafs shared word number resolved from each `surah:ayah:wordWithinAyah` key. Added a regression test for a mismatched `w`; the page-one fixture now includes the real shared IDs. The archive-backed CI test exercises all 604 real sidecars when the verified release archive is supplied.
- This closes the prior gap where exact key sets were checked but the sidecar's cross-release shared IDs were not. Exact text-form and exception audit remain separate; do not infer physical-device acceptance from this unit test.
- Source and test changes are awaiting exact-head CI. No APK/emulator.


## QVL header/page pairing audit — 2026-12-29
- Strengthened the pinned-release verifier to check every present QVL layer's minimum header size, QVL1 magic, format version and embedded page number against its filename; duplicate/missing page identities now fail the 604-page inventory check.
- This complements the installer/store checks and prevents a release archive with valid-looking QVL magic but mismatched page identities from passing CI. Optional absence remains permitted by the release verifier; the installed app contract still determines whether the selected package is installable.
- Exact-head CI pending; no APK/emulator.


## Pass 100 — page header metadata and source reuse (2026-12-31)
- The standalone Activity was not populating `QuranReaderSurfacePage.surahName`, `juzNumber` or `hizbNumber`, so the shared header displayed its generic default and omitted the page location.
- The Madinah surah-name and page-start maps already existed in `androidApp/.../QuranReaderScreen.kt`. They are now centralized in the existing `QuranWsHafsTextSource.kt`; the Azkar reader consumes that same helper, eliminating the duplicate rather than adding a second mapping.
- The standalone page model now receives exact metadata from the installed Tanzil package, with the shared page map as fallback for surah/juz when the optional text package is absent.
- Added unit tests for page 1, page 2, page 50, page 604, juz 1/2/30 and invalid lookups.
- The earlier Stage 1/2 notes above are historical; the current Stage 2 code now uses viewport-aware fill-height and removes the frame/chrome. The actual width/height and frame acceptance remain device-measured work, not source-complete claims.
- Exact-head CI and Huawei visual acceptance pending. No APK/emulator.
