# Azkar Design Source of Truth

Audit date: 2026-12-21  
Authoritative branch: `main`  
Authoritative handoff: **Azkar V2 — Emerald Sanctuary (Penpot-ready source)**

## Canonical files — use these exact files

| Purpose | Canonical path | Git blob SHA |
|---|---|---|
| Five RTL screen boards (Home, Quran Reader, Daily Plan, Adhkar Management, Settings) | `design/penpot-import/azkar-v2-emerald-sanctuary.svg` | `7ee2640936f20d956a33ad6de8b12ad176e6fb75` |
| Editable component board | `design/penpot-import/azkar-v2-component-library.svg` | `6099bc4a3cdbf6c8249f2d0339c7b616b36c5d4a` |
| Semantic tokens (RTL, typography, spacing, radii, dark/light palettes, white Mushaf paper) | `design/penpot-import/tokens.json` | `f15c4bd50dd1c6d5bfd4efecc530c8fbd306c448` |
| Import and fidelity instructions | `design/penpot-import/README.md` | Current `main` version |

These are the latest matching Penpot assets verified in the repository audit. Their blob SHAs are identical to branch `design/penpot-assets-current-main-2026-12-19`, which supplied merged PR #165. The current `main` copy is therefore the canonical copy; do not create another parallel copy.

## Version comparison

- `design/penpot-assets-current-main-2026-12-19`: exact same three asset SHAs as `main`; already represented by merged PR #165.
- `design/penpot-assets-mainline-2026-12-19`: older SVG/component SHAs and older token SHA `767707a51791c4a7051a59a58b672f807af2c7d6`. Its Mushaf paper token is `#FFFDF7` and does not preserve the final pure-white semantic token consistently.
- `design/azkar-v2-penpot-handoff-2026-12-19`: older source SHAs and token SHA `02792eb365ac5da10caaee049eba350a38af3495`; it predates the semantic light/dark token completion.
- `design/azkar-v2-figma-source-2026-12-19` and the old `docs/design/azkar-v2` handoff are legacy Figma-era material, not the active target. The old docs SVG/README were preserved under `archive/design/legacy-figma/` in this branch.
- PR #177 was closed unmerged. Its app-wide palette/background changes are not the design authority and must not be merged as a substitute for implementing the Penpot boards.

## Quran artwork — separate, approved asset

- Approved ornament image: `androidApp/src/main/res/drawable-nodpi/quran_ornamental_frame_approved.webp`
- Blob SHA: `149804147b3fd73cdd0ee9b32adff7c7bbbfe1e1`
- Runtime binding: `QuranOrnamentalFrame.kt` loads `R.drawable.quran_ornamental_frame_approved` for the approved default style/color.
- Keep the Quran paper white and the ornament as a separate overlay. Do not replace this artwork with a generic Canvas approximation or a background texture.
- The Quran Reader SVG contains explanatory placeholder copy only; it is not Quran content and must never be copied into the reader.

## Implementation and fidelity boundary

- PR #165: Penpot-ready boards and canonical tokens merged.
- PR #166: initial Emerald Compose integration merged.
- PR #168: first core-screen matte styling pass merged.
- PR #169: first Settings navigation styling pass merged.
- These merges do **not** mean full screen-by-screen fidelity or device acceptance is complete. The implementation status and remaining gates are tracked in `docs/design/EMERALD_SANCTUARY_ANDROID_INTEGRATION.md` and `ROADMAP.md`.
- The repository has editable SVG/token handoff files. A hosted Penpot workspace import is **not** verified or claimed complete.

## Rules from now on

1. Read and implement from the canonical `main/design/penpot-import/` files above.
2. Do not use old Figma boards or older Penpot branch variants when implementing new screens.
3. Do not overwrite or reinterpret the approved Quran frame.
4. When a newer approved design is introduced, compare its complete asset set and token schema against these SHAs, then update this manifest in the same change.
5. Preserve replaced design files under `archive/design/<source-and-date>/`; never silently delete the previous approved source.
6. No APK build or automated tests are part of this design-source audit.
