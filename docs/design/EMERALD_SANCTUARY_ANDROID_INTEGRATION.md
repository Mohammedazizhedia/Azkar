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
