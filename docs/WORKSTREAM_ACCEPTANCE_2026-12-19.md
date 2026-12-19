# Azkar V2 — Nine-workstream acceptance register
Updated: 2026-12-19

This register is the closure checklist for the nine workstreams. A merged PR or a passing Kotlin build is not, by itself, device acceptance. A workstream is closed only when its code is on `main`, exact-head CI passes, its defined automated checks pass, and any device-only behavior is verified on the target hardware.

## Status at this checkpoint

| # | Workstream | Source / delivery state | Closure evidence still required |
|---|---|---|---|
| 1 | Adhkar management | PR #147 merged. The management hub and child routes now render on an opaque full-screen surface. | Verify matrix/group/count-rule save → reopen → apply readback on device; ensure no underlying Adhkar screen bleed-through on tablet and phone. |
| 2 | Mushaf and Tajweed | PR #146 merged. QVP renderer, 604 QVL letter layers, and official QTD1 scheme integration are in source. | Install page package + scheme inside app; visually confirm letter-level Tajweed and white paper on device, with toggle off/on and page changes. |
| 3 | Offline tafsir | PR #146 merged. Al-Baghawi, Al-Sa'di and Al-Tabari packages contain 6,236 ayahs; Ibn Kathir Dar al-Kutub contains 6,228/6,236 with eight catalogued gaps. | Install each archive through Download Center; reopen reader in airplane mode and verify lookup, coverage display, and online fallback only for uncovered ayahs. |
| 4 | Difficult words | Quranics Hafs word-meaning package is pinned and installable; QVP matching requires the same `surah:ayah:word` identity AND exact source-word text. | Install the package and visually confirm expected words highlight on multiple pages; verify repeated-word mismatches remain unhighlighted. |
| 5 | Reciters and recitation | PR #153 (supersedes closed PR #150) adds 114-surah library management, cached/validated timed-reciter catalogue, sequential full-library download queue per reciter, resumable per-surah downloads, complete per-surah timing validation, local timing and offline playback. Exact-head CI is running with a KVM/TCG emulator fallback. A single unavailable/invalid surah is reported in its row and must not cancel the remaining sequential library queue. | Exact-head CI + emulator tests; verify pause/resume, delete, complete timing coverage, local playback, audio focus and reader lifecycle on device. |
| 6 | Ayah sharing | PR #151 adds optional per-ayah translation/attributed offline tafsir (metadata read from the verified installed manifest), saved template choice, and multi-card sharing for long selections. Exact-head CI is pending. | Exact-head CI; verify all cards and metadata on WhatsApp/Instagram/other share targets; verify Save-to-device and long text on phone/tablet. |
| 7 | Mushaf visual design | Compose frame is vector-drawn and independent of Quran paper; white page is enforced by the QVP surface. This PR adds five editable SVG reference screens and canonical design tokens. | Compare actual reader against the approved Emerald Sanctuary design; check zoom, crop, RTL, and portrait/landscape on target devices. |
| 8 | Figma handoff | Figma Design file was created. Figma MCP canvas writes were blocked by the Starter-plan tool-call limit. PR #152 supplies grouped editable screen and component SVG boards plus tokens as the fallback. | Import both SVG boards into the Figma file, ungroup/rebuild reusable native components, and verify the final editable Figma canvas. The SVG fallback is not misrepresented as an already-populated Figma file. |
| 9 | V2 integration and release acceptance | V2 dashboard, date-scoped progress/closure, migration read bridge, calendar and reminder code/tests are present in `main`. | Confirm post-merge main CI and emulator smoke tests; validate V1/V2 isolation, persistence/readback, date transitions, no flicker, and release signing; complete physical Huawei MatePad + Android phone acceptance. |

## Hard closure rules

1. Do not merge a PR with a failed or pending exact-head verification run.
2. Do not claim offline support until the package is installed in-app and its reader lookup works with network disabled.
3. Do not claim all Ibn Kathir ayahs are offline; the verified edition currently has eight explicit gaps.
4. Do not highlight a difficult word unless both QVP word identity and exact word text match.
5. Do not infer ayah playback offsets. A read without complete verified timing for the selected ayah must fail safely.
6. Do not claim Figma canvas completion from an SVG source file; the SVG is the editable import fallback while the Figma MCP quota is blocked.
7. Do not claim physical device acceptance from GitHub CI or emulator tests.
8. Keep the application ID, signing key/certificate, and user-approved icon unchanged.

## Current candidate PRs
- PR #151 — ayah share studio.
- PR #152 — editable vector design handoff and tokens.
- PR #153 — reciter offline library (replaces closed PR #150).

After each candidate merges, update this register and the project state from the actual merge SHA and exact-head run, not from branch intent.
