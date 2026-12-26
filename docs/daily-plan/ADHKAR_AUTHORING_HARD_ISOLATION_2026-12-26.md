# Adhkar authoring hard isolation — 2026-12-26


## 2026-12-26 — Daily-plan adhkar authoring isolation
- Replaced the active `DailyPlanAdhkarRuleEditorDialog` implementation with a dedicated group-first component in `DailyPlanAdhkarGroupFirstDialog.kt`.
- Renamed the former mixed implementation to `LegacyDailyPlanAdhkarRuleEditorDialog`; it is retained only for editing previously linked legacy groups and is not used for new-group creation.
- The new flow confirms the group name first, then supports selecting complete V11 sections, subgroups, or individual dhikr, schedule placement, time, and recurrence.
- Selection persistence uses all selected source placements, including selections hidden by the current search filter.
- Static isolation check: the new component contains no legacy link/composite-group authoring state or repository access.
- Device validation and Android compilation remain pending; do not treat this change as fully verified until CI and a device test pass.
