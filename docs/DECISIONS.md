# Architecture & Product Decisions

## Approved product decisions

| Area | Approved decision |
|---|---|
| Platforms | Android Native and HarmonyOS Native are both in scope and are to be developed in parallel, with platform-appropriate implementations. |
| Android | Kotlin, Jetpack Compose, Android Glance. |
| HarmonyOS | ArkTS and ArkUI; Android Glance is not treated as a native HarmonyOS widget implementation. |
| Google services | Mode A — No Google Services in the app. |
| Quran | Offline Quran; tafsir packages are optional downloads. |
| Prayer times | User selects the calculation method during setup. |
| Audio | Offline Adhan and recitation. |
| Language | Follow device language. |
| App lock | Optional and disabled by default. |
| Settings engine | Build independently, then evaluate reuse in SuperHub. |
| Repository | `Mohammedazizhedia/Azkar`, private, default branch `main`. |
| Package ID | Current observed Android ID is `ai.bfb.azkar`; final identity remains subject to user confirmation. Do not change without approval. |
| Widgets | Expandable library without a fixed 30-template ceiling; Widget Studio is required. |
| Dashboard | Daily/weekly/monthly/yearly dashboard and editable reusable daily plans. |
| Data portability | Import the user's Excel file when supplied; support exporting all or selected content in multiple formats. |
| Customization | Categories and adhkar can be renamed, reordered, moved, and customized. |
| Sync/security | Preserve the approved encrypted backup and sync channels; do not silently drop any channel. |
| Professional additions | Azkar Intelligence, Smart Counter Recovery, Universal Widget Actions, Content Integrity Center, local Design Presets Marketplace, Device Compatibility Engine are all in scope. |

## Counter behavior
- Changing a target must preserve the completed count. Example: 2/3 becomes 2/5.
- Keep target count and completed count as separate values.
- A lower target must not silently erase completed progress.
- Increment actions must not clamp an already-completed count down to a newly lowered target.
- Global repetition default is persisted. Domain resolution is implemented as item override > category override > global default.
- Changing a parent default must not overwrite explicit category or item overrides. Null overrides restore inheritance.
- Category override editing is now persisted for the current demonstration category; reset returns to the global default.
- Per-item override editing is persisted; reset returns to the category override or global default.
- Current UI demonstrates a single sample category only. Real user-defined group/category management remains in progress.

## Visual identity and approval gates
- Direction: Spiritual Futurism, independent Azkar identity.
- No DejaVu Sans.
- Support RTL/LTR, Light/Dark, responsive phone/tablet layouts, and WCAG contrast targets.
- Do not begin final visual implementation before the user approves the design.
- Final delivery is not approved until the user explicitly says: **اعتمد**.

## Current observed technical facts (not final product decisions)
- Current repository version: `0.2.0-dev`.
- Current build number / Android versionCode: `2`.
- Current Android applicationId: `ai.bfb.azkar`.
- Debug build currently appends `.debug` to applicationId and `-debug` to versionName.
- Current GitHub workflow builds Debug only. Release build/signing is not yet configured.
- Do not commit signing keys or secrets. Stable update-over-install behavior requires a stable signing identity and matching application ID.

## Change control
Do not delete or materially weaken an approved requirement without explicit user approval. Record new decisions here and update `PROJECT_STATE.md`, `ROADMAP.md`, `CHANGELOG.md`, and `docs/HANDOVER.md` in the same change batch.

