# Feature-path audit — 2026-12-21

## Integration rule

`main` is the only application integration source. The audit compared the 198 branch refs present at the start of the review against main, then separately reviewed the two Build 15 follow-up refs and the Build 16 candidate. The 201-ref inventory is in `BRANCH_INVENTORY_2026-12-21.md`. Old branch age or commit count is not evidence of completeness.

## Current V2/application paths

| Area | Current mainline path | Decision |
|---|---|---|
| Mushaf reader | `QuranReaderScreen`, `QuranWsPageSurface`, `QuranWsPageStore`, signed catalog, dedicated page downloader/installer and package contract | Retain current mainline. Page worker, repository and reader all use `quran-ws/madinah-pages-data-v0.7.0`; reader refreshes the page inventory after package installation. MainActivity routes every Quran entry through `openQuranReaderDestination()`, which clears competing full-screen routes. No old Quran branch is merged wholesale. Device page rendering remains unaccepted until the user sees a real page. |
| Daily Plan V2 | `DailyPlanDashboardV2Preview`, source/presentation adapters, rule repositories, progress stores, closure/archive, calendar and verified migration reader | Retain current V2 architecture. The selected-date fallback bug is addressed by the Build 16 candidate: safe legacy dates can open independent V2 workspaces while the old plan remains separately accessible. Corrupt or mismatched migration data still fails closed. |
| Adhkar shelf / reader | MainActivity shelf navigation, stable placement/canonical IDs, session progress, `DailyPlanAdhkarRuleRepository` | PR #209 and PR #210 are merged. Keep the single Back handler; moving one adhkar between periods splits only that item and preserves siblings/progress. Do not restore superseded shelf branches. |
| Prayer dashboard | `PrayerDashboardScreen`, prayer accountability/routine repositories and V2 prayer-goal rules | Keep current mainline. Older prayer recomposition/refresh branches (#99–#112) are historical and must not be merged wholesale. Runtime/notification acceptance remains separate. |
| Bubble experience | `OutsideAppDhikrBubbleService`, `DhikrFloatingBubbleOverlay`, `ChainOfBubblesOverlay`, activation policy and preferences | The current code path exists in mainline. Earlier bubble branches and PRs #51–#87 are historical/superseded; do not re-import their older overlay implementations. Actual outside-app visibility, lock-screen behavior and chain speed still require device acceptance. |
| Management center / encyclopedia | `AzkarManagementCenterScreen`, custom group repositories, personal library, Hijri occasions and ijtihadi count rules | The mainline screens and domain stores are present. PR #137/#138 and the older source-consolidation branch are not safe whole-branch merges; selectively port only a missing, proven feature after comparing against current V11 contracts. |
| Quran sharing / recitation / tafsir | Quran ayah share renderer, recitation library/download workers, offline tafsir stores and signed catalog | Keep merged mainline implementations (share studio PR #151 and recitation library PR #153). Older recitation variants #148–#150 are superseded. |
| Design system | `design/penpot-import`, `docs/design/DESIGN_SOURCE_OF_TRUTH.md`, Emerald Sanctuary integration and Mushaf visual-system docs | Current Penpot source and tokens are retained. Older Figma/design-source branches are archival inputs, not a reason to overwrite current Compose screens. |
| Quran content | `quran-content` branch | Keep as a separate content-publishing source; never merge its data branch into the app source as an ordinary code branch. |

## Archived / excluded work

- PR #208 was closed without merge; its useful work was superseded by the Build 15 line and must not be re-merged.
- PR #209 is merged as Build 15. PR #210 is merged and removes the duplicate shelf Back handler.
- Closed unmerged PRs and no-PR branches are retained as historical references and listed in the branch register. They are not active V2 sources.
- Large old-base branches such as `integration/source-consolidation`, `refactor/compose-architecture-preserve-features`, `feature/dhikr-encyclopedia-management` and older bubble/settings/Quran variants must not be merged wholesale. Their unique files require a fresh per-file comparison and acceptance evidence first.
- V1 remains available as a compatibility/fallback path until data migration parity is proven. Do not delete V1 storage or migration journals as part of V2 cleanup.

## Remaining acceptance gates

1. Build 16 APK-only workflow must pass compile, package ID, version/build and signing-certificate checks.
2. User must verify that the current date allows V2 Create/View/Achievement while the previous V1 plan remains accessible.
3. User must see an actual Mushaf page render and confirm reader navigation.
4. Adhkar reader/counters, bubble visibility, prayer screens and tablet/phone layout remain device-acceptance items.
5. Open P0/P1 issues #126, #132, #133 and #135 are not marked complete merely because the code compiles.

This audit records source-path decisions; it does not claim 100% runtime acceptance without a device check.
