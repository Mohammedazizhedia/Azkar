# Emerald Sanctuary — Android integration status

## Merged implementation

- PR #164 established Emerald Sanctuary as the default light/dark palette.
- PR #165 added Penpot-ready editable SVG boards and canonical tokens. These repository assets do not prove import into the user's hosted Penpot workspace.
- PR #166 added the restrained geometric home background and matte/opaque defaults. Previously persisted glass preferences remain respected.
- PR #168 merged at `a8747ba708f2f2de749b87edd96d9b884073ec52`. It styles Daily Plan and Prayer, refines Adhkar Management surfaces, and removes Aurora glow from the Quran reader shell while preserving white Mushaf paper.

## Remaining acceptance work

1. Settings navigation now has a matte outlined rail and a clearer emerald selected state; existing settings state, callbacks and persistence remain unchanged. Complete the full visual comparison against the Settings reference frame in `design/penpot-import/azkar-v2-emerald-sanctuary.svg`.
2. Compare Quran Reader, Daily Plan, Adhkar Management, Prayer and Settings on phone/tablet, portrait/landscape, light/dark.
3. Verify RTL, typography, spacing, contrast, control states, and independent Quran ornament.
4. Verify optional glass behavior and persisted preferences.
5. Run required CI for each implementation PR. Compile/lint is not device visual acceptance.
6. Build a test APK only after visual acceptance gates close.

## Evidence boundary

The repository contains Penpot-importable SVG/JSON assets, not a confirmed hosted Penpot project. PR #168 is a first screen-implementation pass, not proof that every detail or device layout is accepted. No APK is claimed by this step.


## Canonical design source audit — 2026-12-21

- Authoritative source and version comparison: [DESIGN_SOURCE_OF_TRUTH.md](DESIGN_SOURCE_OF_TRUTH.md).
- Confirmed `main/design/penpot-import/` matches the latest `design/penpot-assets-current-main-2026-12-19` assets by exact blob SHA. Older `penpot-assets-mainline` and `azkar-v2-penpot-handoff` variants are superseded.
- The original approved Quran frame remains a separate drawable resource and is consumed by `QuranOrnamentalFrame.kt` in the approved default style/color.
- Legacy Figma files are being preserved under `archive/design/legacy-figma/`; Penpot remains the only active shared UI handoff.
- Full screen-level visual matching and hosted Penpot import remain open. No tests, emulator or APK were run for this audit.
