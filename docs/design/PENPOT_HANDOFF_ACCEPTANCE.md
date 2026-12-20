# Azkar V2 — Penpot handoff and Android acceptance

## Repository deliverables

- `design/penpot-import/azkar-v2-emerald-sanctuary.svg` — five RTL screen reference frames, including Settings.
- `design/penpot-import/azkar-v2-component-library.svg` — editable vector component examples.
- `design/penpot-import/azkar-v2-mushaf-focus.svg` — dedicated portrait/landscape Mushaf focus board, independent ornament/medallion layers, glyph-color and selection-action states.
- `design/penpot-import/tokens.json` — canonical design tokens and constraints.
- `design/penpot-import/README.md` — import workflow and fidelity boundary.

## Completed repository work

- [x] Penpot selected as the free/open-source handoff target; Figma is not an active acceptance dependency.
- [x] SVG sources and tokens are maintained in the repository.
- [x] RTL, Emerald Sanctuary light/dark palette, white Mushaf paper and separate ornament constraints are documented.
- [x] PR #164 palette, PR #165 design assets, PR #166 foundational Compose integration and PR #168 core-screen styling are merged into `main`.
- [x] PR #168 exact-head CI succeeded: stable debug signing certificate, icon asset verification, Kotlin compilation, unit tests, Android test compilation and lint.

## Still open

- [ ] Import all source assets (including the dedicated Mushaf focus board) into the user's Penpot workspace and convert repeated patterns to native components.
- [x] Apply a first Settings navigation visual pass: matte outlined section rail and clearer emerald selected state; settings behavior and stored values are unchanged.
- [ ] Complete the full Settings reference comparison and device-level visual acceptance.
- [ ] Perform visual acceptance on phone/tablet, portrait/landscape, light/dark.
- [ ] Verify RTL, typography, spacing, contrast, control states, optional glass preference, and pure-white Quran paper with independent ornament.
- [ ] Build and inspect the APK only after the design and device-acceptance gates pass.

## Closure boundary

Merged code and successful CI prove source integration and automated checks only. They do not prove hosted Penpot import, device-level visual fidelity, or release readiness.


## Added design scope — Mushaf focus board
- [x] Create a dedicated editable SVG reference for portrait and landscape reader compositions.
- [x] Name the page, ornament frame, and page medallion as separate SVG groups to make layer separation explicit.
- [x] Specify compact reader chrome, focus mode, glyph-only color states, and selected-ayah actions.
- [ ] Import the new board into the user's hosted Penpot workspace; no hosted import is claimed.
- [ ] Implement/verify exact frame-to-page zoom coupling, clipping, persistence, text-glyph color, selection retention, and device visual fidelity in Android.
