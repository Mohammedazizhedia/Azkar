# Legacy and V1 compatibility boundary

**Active baseline:** Azkar V2 runtime + V13 encyclopedia on `main`.

## Removed from active runtime
- V1 Daily Plan dashboard source and V1-only tests are archived under `docs/archive/legacy/`; they are outside Gradle source sets.
- Root app palette no longer has a null-backed legacy custom-background/HEX fallback. All app surfaces use the selected canonical palette; glass settings adjust opacity only.
- The existing Home dashboard remains the only home route; no old parallel home screen is reintroduced.

## Retained, isolated compatibility infrastructure
- Daily Plan legacy payload decoding, migration coordinator/journal, staged progress and verified readback exist only to preserve and safely migrate historical user data.
- The read-only historical presentation adapter may display already-migrated records; it does not author V1 tasks or own V2 progress.
- Legacy IDs, preference keys and enum values may remain where required for decoding old saved data. They are not selectable active features and must not fork current behavior.
- Archived design/prompts/source snapshots under `docs/archive/` are reference-only and must never be compiled or treated as current specifications.

## Non-negotiable rules
1. New features and writes target V2-native models and the active V13 encyclopedia only.
2. Never write new V1 records or use V1 UI/routes as fallback.
3. Preserve historical records and user progress; do not delete migration infrastructure until data-parity, recovery and device acceptance prove it safe.
4. Keep Quran paper, Tajweed, selection and editorial-status colors semantic; they are not legacy app-theme sources.
5. When a compatibility path is no longer needed, archive its exact source and tests outside active source sets before removing runtime references.

## Related records
- `docs/daily-plan/LEGACY_V1_ISOLATION.md`
- `docs/daily-plan/PRAYER_V1_COMPATIBILITY_MATRIX.md`
- `docs/daily-plan/V1_V2_PRAYER_MIGRATION_PROTOCOL.md`
- `docs/archive/legacy/`
