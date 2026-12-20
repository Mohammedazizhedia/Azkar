## 2026-12-20 — Build 13 branch implementation status

- The unmerged Build 13 correction branch applies the Emerald Sanctuary geometric background to Quran Reader and Daily Plan V2 using the canonical palette/ornament layer.
- Quran paper remains pure white; the ornamental frame stays an independent layer. Reader controls were compacted and direct Surah/Juz selection was added; Daily Plan V2 date navigation and authoring controls were clarified.
- App-wide UI typography now defaults to IBM Plex Sans Arabic; Readex Pro remains the alternate and Amiri Quran remains dedicated to Quran verses. Cairo is listed in the Penpot token package but is not bundled in the current app; device size/weight/line-height acceptance remains open.
- This is a first implementation pass, not full Penpot fidelity. Exact-head CI, light/dark device comparison, phone/tablet layout acceptance and the external Penpot workspace import remain open.

# Azkar V2 — Penpot handoff and Android acceptance

## Repository deliverables

- `design/penpot-import/azkar-v2-emerald-sanctuary.svg` — five RTL screen reference frames, including Settings.
- `design/penpot-import/azkar-v2-component-library.svg` — editable vector component examples.
- `design/penpot-import/tokens.json` — canonical design tokens and constraints.
- `design/penpot-import/README.md` — import workflow and fidelity boundary.

## Completed repository work

- [x] Penpot selected as the free/open-source handoff target; Figma is not an active acceptance dependency.
- [x] SVG sources and tokens are maintained in the repository.
- [x] RTL, Emerald Sanctuary light/dark palette, white Mushaf paper and separate ornament constraints are documented.
- [x] PR #164 palette, PR #165 design assets, PR #166 foundational Compose integration and PR #168 core-screen styling are merged into `main`.
- [x] PR #168 exact-head CI succeeded: stable debug signing certificate, icon asset verification, Kotlin compilation, unit tests, Android test compilation and lint.

## Still open

- [ ] Import the source assets into the user's Penpot workspace and convert repeated patterns to native components.
- [x] Apply a first Settings navigation visual pass: matte outlined section rail and clearer emerald selected state; settings behavior and stored values are unchanged.
- [ ] Complete the full Settings reference comparison and device-level visual acceptance.
- [ ] Perform visual acceptance on phone/tablet, portrait/landscape, light/dark.
- [ ] Verify RTL, typography, spacing, contrast, control states, optional glass preference, and pure-white Quran paper with independent ornament.
- [ ] Build and inspect the APK only after the design and device-acceptance gates pass.

## Closure boundary

Merged code and successful CI prove source integration and automated checks only. They do not prove hosted Penpot import, device-level visual fidelity, or release readiness.
