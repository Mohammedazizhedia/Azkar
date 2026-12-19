# Azkar V2 — Open Workstreams Execution Checkpoint

Updated: 2026-12-19 (UTC)

## Source of truth
- Repository: `Mohammedazizhedia/Azkar`
- Baseline branch: `main`
- Baseline commit at checkpoint: `057494a01780316b8a81ddd622fc5635a7ead829`
- This document records observed state only. A source change, open PR, or successful compile is not device acceptance.

## Active pull requests
| PR | Workstream | Head | Exact-head verification at checkpoint | Status |
|---|---|---|---|---|
| #153 | Full offline recitation library | `ae540da99d823dd1323ec6e111e010d9ecf5a03a` | Run `50486768008`: stable Debug signing certificate passed; Kotlin/tests/lint/source-package job still running. | Open; do not merge until all required checks pass. |
| #151 | Per-ayah share studio | `a10f994ee0022165c30a6a8b50589ac50afa556f` | Run `50486563625` pending; source collector succeeded separately. | Open; exact-head CI and real share-target checks remain. |
| #152 | Emerald Sanctuary editable vector/Figma handoff | `c21c82f3b8d0e19a926536cd3ab6f84d8c5dfd7e` | Run `50486094220` pending; source collector succeeded separately. | Open; SVG source is committed, Figma canvas import is not complete. |

PR #150 was closed unmerged as superseded by #153. Its recitation scope continues in #153; do not reopen or duplicate it.

## Nine-workstream closure register

| # | Workstream | Source state | Remaining closure evidence |
|---|---|---|---|
| 1 | Adhkar management | PR #147 merged. | On-device matrix/group/count-rule save → reopen → readback; opaque full-screen surface on phone/tablet. |
| 2 | Mushaf and Tajweed | PR #146 merged; QVP/QVL/QTD1 integration is in source. | Install page/scheme packages in-app; visually verify letter-level Tajweed and pure-white paper on target devices. |
| 3 | Offline tafsir | Four packages published; three editions cover 6,236/6,236 ayahs and Ibn Kathir Dar al-Kutub covers 6,228/6,236 with eight catalogued gaps. | In-app installation and offline lookup/coverage/fallback test for each edition. |
| 4 | Difficult words | Quranics Hafs package and exact word-key/text matching path are in source. | Install package; verify highlighting across pages, repeated-word safety and exclusions on device. |
| 5 | Reciters | PR #153 is the active successor to #150; full-library/resume/local timing path is under CI. | Exact-head CI, emulator instrumentation, then pause/resume/delete/offline playback/audio-focus tests on Huawei MatePad and Android phone. |
| 6 | Ayah sharing | PR #151 adds per-ayah attribution, optional translation/tafsir and multi-card output. | Exact-head CI; Save-to-device and multi-target WhatsApp/Instagram/other receiver validation on phone/tablet. |
| 7 | Mushaf visual design | Native vector frame and separate white paper are in main; #152 adds editable reference boards/tokens. | Compare actual Compose reader against approved visual design at zoom, RTL, portrait/landscape and phone/tablet sizes. |
| 8 | Figma handoff | Two editable SVG boards and canonical tokens are committed in #152. | Import SVGs into the existing Figma Design file, ungroup/rebuild reusable native components, inspect and save a populated canvas. Figma MCP currently returned a Starter-plan call-limit error; no canvas import is claimed. |
| 9 | V2 integration/release | V2 preview, date progress/closure, calendar and migration bridge exist in main. | Exact-head/post-merge CI, emulator/device smoke, V1/V2 isolation, persistence/readback, timezone/date rollover, no-flicker and pinned-signing acceptance. V1 remains production-authoritative until all gates pass. |

## Safety and release gates
1. Do not merge any candidate while exact-head verification is pending or failing.
2. Do not label offline tafsir, difficult-word coverage, or recitation as complete until package installation and airplane-mode behavior are proven.
3. Never infer missing ayah timing or word offsets.
4. Keep Quran source text and licensed commentary provenance intact.
5. Keep package/application identity, signing certificate, and user-approved launcher icon unchanged.
6. Do not build or distribute an APK merely because a PR exists. The APK is a separate release gate after the candidate PRs and post-merge main CI pass.
7. Physical device acceptance is not inferred from CI or emulator success.

## Immediate execution order
1. Finish exact-head CI for #153, #151 and #152; repair only observed failures and rerun on the resulting exact head.
2. Merge only verified, non-conflicting PRs; rebase/retest later candidates after each main update.
3. Complete Figma import through an available Figma write path; if the Starter MCP quota remains blocked, retain the SVG handoff as a documented fallback and do not claim Figma completion.
4. Execute the nine workstream acceptance matrix, including device-only tests.
5. Build the update-compatible APK only after all merge and CI gates, preserving the pinned signing key and application identity.
