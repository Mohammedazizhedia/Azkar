# Azkar V2 — Open Workstreams Execution Checkpoint

Updated: 2026-12-19 (UTC)

## Source of truth
- Repository: `Mohammedazizhedia/Azkar`
- Baseline branch: `main`
- Baseline commit at this checkpoint: `b1e674ad83ed343e0aab3cf40d95e5cadd3254c5`
- This checkpoint records observed source and CI state. A source change, open PR, successful compile, or emulator run is not physical-device acceptance.

## Active pull requests

| PR | Workstream | Exact head | Exact-head Android verification | Status |
|---|---|---|---|---|
| #153 | Full offline recitation library | `3f06c2ecd7950a4f5f21a7a7dcba256a6e23bcd4` | Run `50487604641` failed at Kotlin compilation because QuranRecitationLibraryDialog.kt omitted the MaterialTheme import. Fixed in commit `3f06c2ecd7950a4f5f21a7a7dcba256a6e23bcd4`; source collection succeeded; new exact-head run pending for corrected head `3f06c2ecd7950a4f5f21a7a7dcba256a6e23bcd4`. | Open; mergeable; await Android verification. |
| #151 | Per-ayah share studio | `8fc3758030d0ed46776cfae76b0b9b9eb80ac856` | Run `50487668855` in progress; source collection succeeded. Exact-head Kotlin/tests/lint and signing checks passed; emulator instrumentation is running. | Open; mergeable; await Android verification and share-target checks. |
| #152 | Emerald Sanctuary editable vector/Figma handoff | `6da4074ff2bc009c9cc0730db05a599787c1115c` | Run `50487412692` in progress; source collection succeeded. Exact-head Kotlin/tests/lint and signing checks passed; emulator instrumentation is running. | Open; mergeable; SVG source is committed, Figma canvas import is not complete. |
| #155 | Tafsir and difficult-word download entry points | `70d122fd9b41cb458855e87ac32ec2ebe27eafb4` | Previous run `50488135531` covered an earlier head; new exact-head verification pending. | Open; mergeable; direct reader routes, in-app installers, metered-network policy, cancellation cleanup and aligned #331 coverage floor wired. |
| #156 | V2-only daily achievement read model | `65b00176432a15f3eb7610b68a31e765737537df` | Previous run `50488538097` failed because the first implementation accidentally added a duplicate class; duplicate removed and existing class hardened. Run `50489200038` covered the prior head; latest visual-shell change requires a new exact-head run. The existing class is hardened in place; no duplicate declaration remains. | Open; mergeable; hardens the existing repository in `DailyPlanV2ClosureCoordinator.kt` and adds isolation/history tests. |
| #157 | CI transient Maven failure recovery | `d4a46ce9dbfe46453ddddac36691e362804bc28a` | Run `50488679848` in progress; source collection succeeded. Exact-head Kotlin/tests/lint, package validation and signing checks passed; emulator smoke is running. | Open; mergeable; bounded retry for Maven 429/5xx only. |
| #158 | Unified Hijri date-offset preferences | `baeabd4647b2495afae7bef95cd4ebe1f9dd5d85` | Exact-head Android verification pending. | Open; preference migration, strict range validation and UI error reporting implemented; authority/method selection and device confirmation remain open. |

PR #150 was closed unmerged as superseded by #153. Its recitation scope continues in #153; do not reopen or duplicate it.

PR #154 is this checkpoint document. Its Android verification run `50486887911` passed Kotlin compilation, unit tests, Android test compilation, lint, signing-certificate verification and source-package checks, but the emulator job failed while Maven Central returned HTTP 429 for `com.google.code.findbugs:jsr305:3.0.2`. This is a transient dependency-resolution failure, not evidence of an application test failure. PR #157 adds bounded retry/backoff; rerun the checkpoint after that workflow change is merged.

## Ten-workstream closure register

| # | Workstream | Source state | Remaining closure evidence |
|---|---|---|---|
| 1 | Adhkar management | PR #147 merged; management center, matrix and count-rule logic are in main. | On-device matrix/group/count-rule save → close → reopen → readback; opaque full-screen surface on phone/tablet. |
| 2 | Mushaf and Tajweed | PR #146 merged; QVP/QVL/QTD1 integration and separate white paper/vector frame are in source. | Install page/scheme packages in-app; visually verify letter-level Tajweed, white paper and page alignment on target devices. |
| 3 | Offline tafsir | Five editions have in-app package workers/installers: Muyassar, Saadi, Tabari, Baghawi and Ibn Kathir. Three Quranpedia editions cover 6,236/6,236 ayahs; Ibn Kathir Dar al-Kutub book #331 covers 6,228/6,236 with eight catalogued gaps (the separate book #136 dump has 6,057 and is not the installed edition). The builder/store floor now matches the pinned 6,228 package. PR #155 replaces the misleading reader message with a direct filtered installer route and applies the metered-network preference. | Exact-head CI; install each edition; verify offline lookup, coverage count, eight-gap fallback, cancel/retry and removal on device. |
| 4 | Difficult words | The separate Tanzil Hafs Uthmani v1.1 + Quranics v5 package is pre-aligned to exact QVP word indexes and UTF-16 offsets: 6,232/6,236 ayahs, 76,524 Arabic glosses and 17,769 rare-word highlights; four segmentation-exception ayahs and two orthographic words are deliberately unhighlighted. Installation validates each span against unchanged ayah text and rejects overlap/duplicate indexes. The Quranpedia meanings dump is not used for highlighting. PR #155 routes the reader action to this verified in-app installer, applies the metered-network preference and deletes partial files on cancellation. | Exact-head CI; install package; verify highlighting across pages, repeated-word safety, exclusions and offline operation on device. |
| 5 | Reciters | PR #153 extends the full-library path with exact per-reciter timed-surah IDs (no assumption that coverage means the first N surahs), first-request byte-range verification, strict response-size checks, pause flush, complete recovery-file deletion and overflow-safe timing offsets. The current adapter still uses the documented v3 endpoints; the provider marks v3 deprecated and maps them to v4, so stable-code v4 migration remains a compatibility follow-up before v3 retirement. | Exact-head CI and emulator instrumentation; then pause/resume/delete/offline playback/audio-focus tests on Huawei MatePad and Android phone. Track v4 migration against the official [timing guide](https://docs.mp3quran.net/sync-with-timings) and [v3 API reference](https://mp3quran.net/ar/api). |
| 6 | Ayah sharing | PR #151 adds per-ayah attribution, optional translation/tafsir, multi-card output, off-main-thread rendering and concise deduplicated batch captions. | Exact-head CI; Save-to-device and multi-target WhatsApp/Instagram/other receiver validation on phone/tablet. |
| 7 | Mushaf visual design | Native vector frame and separate white paper are in main; #152 adds editable reference boards/tokens and SVG handoff. | Compare actual Compose reader against approved visual design at zoom, RTL, portrait/landscape and phone/tablet sizes. |
| 8 | Figma handoff | Two editable SVG boards and canonical tokens are committed in #152. Correct existing Design file key: `Mq7Zc1cTGj8Lo9MYL8Ye30`. Upload URL generation succeeded, but the SVG payloads have not been posted and no populated canvas is verified. The Figma write call returned a Starter-plan call-limit error. | Complete the actual SVG upload/import, ungroup/rebuild reusable native components, inspect and save a populated canvas. Until then, SVG handoff is a fallback, not Figma completion. |
| 9 | V2 integration/release | V2 preview, date progress/closure, calendar and migration bridge exist. MainActivity's home-plan action explicitly sets `showDailyPlanV2 = true` and `showStatistics = false`, so the current source routes to V2 rather than the legacy statistics plan. `DailyPlanV2AchievementRepository` is already declared in `DailyPlanV2ClosureCoordinator.kt`; its previous implementation did not validate archived axes and could create a live preview for a historical as-of date. PR #156 hardens that existing class: V2 archives only for history, live preview only for the actual operational date, and validation of all axes/overall score. It also blends the V2 page shell into the app background; PrayerDashboardScreen glass cards already explicitly use `borderWidth = 0.dp`, pending device visual confirmation. | PR #156 exact-head CI and merge; verify V1/V2 isolation, archived historical days, omission of missing history, no historical reconstruction, persistence/readback, timezone/day rollover and no-flicker. V1 remains production-authoritative until all gates pass. |
| 10 | Hijri calendar preferences | The separate Hijri occasions screen supports a persisted ±2-day manual offset. PR #158 makes IslamicCalendarPreferencesStore canonical, migrates the legacy MainActivity key once, preserves canonical precedence, and surfaces corrupt persisted values. | Exact-head CI; verify migration, restart persistence and shared screen state on device. A selectable moon-sighting authority/calculation method remains open. |

## Stale branch audit — do not merge wholesale

- `fix/daily-plan-v2-flicker-2026-12-18`: its one-commit prayer-default refresh guard is already present in main; branch is 328 commits behind.
- `fix/adhkar-management-opaque-screen-2026-12-19`: its opaque management surface fix is already present in main; branch is 17 commits behind.
- `fix/daily-plan-date-time-and-quran-download-ux-2026-12-19`: divergent and behind; shared editor, prayer-goal, encyclopedia, Hijri and count-rule files match main, while its differing dashboard/reader files are older than main. Do not merge the branch wholesale.
- `integration/azkar-management-center-v2-2026-12-18`: 16 ahead/322 behind; shared manager/Hijri/repository files match main, while main has newer management screen, count-rule error handling and importer protections. Do not merge wholesale.
- `feat/quran-vector-assets-2026-12-19`: vector XML assets are already in main; its download-center implementation is older than main. Do not merge wholesale.
- `work/v2-achievement-read-model-2026-12-17`: its final branch state deletes the repository while retaining a test that references it. PR #156 restores the class and adds the missing V2-only tests; do not merge this branch.
- `work/v2-closure-archive-2026-12-17`: adds a specification document only; the archive implementation already exists in main. No code merge required.
- `fix/settings-quran-downloads-and-wird-ux-2026-12-19-mainline` and its earlier sibling: the Wird editor, settings repository, reading-settings model, and key tests match main; differing download-center, tafsir-store/worker and Tajweed-scheme files are older than main. Do not merge either branch wholesale.
- `integration/v2-quran-assets-sources-2026-12-19`: source-audit docs, SVG sources and the external-source collection guide are already identical in main; its workflow/UI versions are older. No merge required.
- `fix/ci-run-verification-on-every-push-2026-12-19`: its push/PR trigger configuration is already in main; PR #157 adds the missing transient Maven retry behavior.
- `fix/adhkar-file-import`: its CSV importer is older than main. Main already has safer Arabic-Indic digit parsing, ambiguous-count editorial review, and strict CSV quote handling. Do not roll back to this branch.
- `audit/v11-hadith-authenticity-2026-12-09`: its review queue document is already present in main; it is an inventory/triage document, not independent hadith authentication.
- `fix/tafsir-pins-and-license-2026-12-19`: fully behind main with no unique commits.
- `work/v2-daily-plan-workspaces-preview-2026-12-17` and `feature/prayer-dashboard-redesign-phase1-2026-12-11`: fully behind main with no unique commits to merge.

## Safety and release gates
1. Do not merge a candidate while exact-head verification is pending or failing.
2. Do not label offline tafsir, difficult-word coverage, or recitation complete until installation and airplane-mode behavior are proven.
3. Never infer missing ayah timing or word offsets; use exact provider coverage and fail closed on invalid timing.
4. Keep Quran source text and licensed commentary provenance intact.
5. Keep package/application identity, signing certificate, and user-approved launcher icon unchanged.
6. Do not build or distribute an APK merely because a PR exists. APK is a separate release gate after verified merges and post-merge main CI.
7. Physical-device acceptance is not inferred from CI or emulator success.

## Immediate execution order
1. Finish exact-head Android verification for #151, #152, #153, #155, #156 and #157; repair only observed failures and rerun on the resulting exact head.
2. Merge the CI retry change after its checks pass; then sync #153's workflow file to the new main workflow and rerun it.
3. Merge verified, non-conflicting source PRs one at a time; re-check and rerun later candidates after each main update, especially the PRs touching `QuranReaderScreen.kt`.
4. Complete the actual Figma canvas import through an available write path; otherwise retain the SVG handoff and explicitly leave Figma incomplete.
5. Execute the nine-workstream acceptance matrix on Huawei MatePad and Android phone.
6. Build the update-compatible APK only after all merge, CI and device gates, preserving the pinned signing key and application identity.


## 2026-12-19 15:35 local status refresh

- All eight PRs #151–#158 remain open and GitHub currently reports each as mergeable; none is merged.
- #151 and #152 passed the no-APK Kotlin/tests/lint/source validation and stable signing-key verification. Their emulator instrumentation attempts failed because ADB could not connect to emulator TCP port 5554 (connection refused); this is an emulator startup/runner failure, not a reported assertion failure. The APK job was correctly skipped.
- #157 passed Kotlin/tests/lint/package and signing checks; its emulator attempt hit the same TCP 5554 connection refusal. The Maven retry change itself is not the failing stage.
- #153: after the earlier missing MaterialTheme import fix, the next exact-head run exposed a missing java.io.File import in the Android instrumentation test. Fixed in commit a65f3ac6dfe1358da9d70f051486aaf6bceb3af6; corrected-head CI runs 50493768011/50493767992 are queued. Do not mark complete until they pass.
- #156: the exact-head run exposed two stale test calls to the V2 achievement aggregate API (missing operational-date argument and timezone). Fixed in commit 9103a49e51e902516d24aaba3fbe2ce6576af048; corrected-head run 50493772176 is queued.
- #155 Android instrumentation remains in progress (run 50489973281); its Kotlin/tests/lint and signing checks passed.
- #158 Android instrumentation remains in progress (run 50491506858); its Kotlin/tests/lint and signing checks passed.
- No release APK has been built; no PR has been merged; V1 remains production-authoritative.
