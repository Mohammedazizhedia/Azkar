# Decision — Single-owner feature architecture for Azkar

**Date:** 2026-12-12 (Egypt time)  
**Status:** APPROVED for implementation on the isolated rebuild branch  
**Scope:** User dhikr-group management and its entry points

## Decision
Each capability has one canonical owner and one source of truth. Settings → Dhikr Management is the sole owner of user-group management mutations. Other screens expose contextual entry points and lightweight presentation/selection behavior; they do not reimplement management workflows or persistence.

- **Settings → Dhikr Management:** create/rename groups, descriptions/colors, empty groups, root/subgroup creation, reorder/reparent, member add/remove/move, and confirmed subtree deletion.
- **Dhikr selection:** browse the hierarchy, expand/collapse, select roots/subgroups/individual dhikr, show selection summaries, and provide a lightweight “Manage groups” navigation shortcut. No embedded editor or group mutations.
- **Counter/focus screens:** own counting and progress only. Group-management shortcuts route to the canonical manager or selector.
- **Data ownership:** one V2 repository/controller is the only write path; batch selection uses the V2 tree-selection resolver. No screen may retain an independent V1 writer.

## Optimization constraints
- Share domain/controller/state contracts, not a heavyweight composed screen.
- Lazy-load the management destination; selection must not compose or preload the full management editor.
- Load the tree once per relevant screen lifecycle and refresh through explicit state updates, not repeated full reads on recomposition.
- Use stable group/dhikr IDs, immutable snapshots, targeted updates, and bounded/lazy lists.
- Keep transient UI state local where possible; avoid duplicate mutable copies and broad invalidation.
- Preserve RTL, accessibility, responsive phone/tablet behavior, and counter/progress identities.
- Measure recomposition, navigation latency, memory and scrolling on representative devices before setting numeric budgets; do not claim gains without measurements.

## Migration sequence and safety
1. Convert both MainActivity V1 group flows in one coordinated change; no mixed V1/V2 writers.
2. Move management mutations to the canonical Settings destination; replace selector editor/reorder/delete controls with navigation shortcuts and tree selection only.
3. Wire root/subgroup selection to V2 semantics while preserving empty groups and deterministic ordering.
4. Add tests for routing, selection, no duplicate writes, state refresh, RTL/layout and legacy import compatibility.
5. Run exact-head CI. Device data migration remains read-only/backup-backed and is not authorized by this decision.

## Protected invariants
No canonical dhikr deletion, counter/progress reset, package ID/version/build/signing change, APK/Release, merge to main, or deletion/archive of old source. Preserve legacy IDs, membership order, timestamps, descriptions and colors.

## Rationale
A single owner prevents behavioral drift and conflicting writes. Lightweight shortcuts avoid duplicated UI and management-only composition in selection contexts. Shared domain/controller logic improves maintainability and testability; runtime/memory gains remain subject to profiling.
