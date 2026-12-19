# Azkar V2 — Penpot handoff acceptance

## Deliverables in this repository
- `design/penpot-import/azkar-v2-emerald-sanctuary.svg` — five RTL screen reference frames.
- `design/penpot-import/azkar-v2-component-library.svg` — editable vector component examples.
- `design/penpot-import/tokens.json` — canonical design tokens and constraints.
- `design/penpot-import/README.md` — import workflow and explicit fidelity boundary.

## Acceptance checks
- [x] Figma removed as an active dependency and acceptance target.
- [x] Free/open-source alternative selected: Penpot.
- [x] Existing vector screens, component board and tokens carried forward into a Penpot-specific source folder.
- [x] Arabic-first RTL, Emerald Sanctuary palette, semantic dark/light tokens, white Mushaf paper and separate ornament constraints documented.
- [x] No claim that Penpot account/file import or Android UI implementation has already occurred.
- [ ] Import the three source assets into the user's Penpot workspace and convert repeated patterns to native components.
- [ ] Compare the resulting design against live Android screens on phone/tablet, portrait/landscape and light/dark; verify text contrast and control states.
- [ ] Implement approved screen corrections in Compose and pass device acceptance.

## Closure boundary
The repository-side design handoff is complete and self-contained. The external Penpot workspace import and app implementation are deliberately not marked complete until their evidence exists.
