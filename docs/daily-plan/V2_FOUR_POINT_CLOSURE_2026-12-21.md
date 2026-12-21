## 2026-12-21 follow-up — V2-only app runtime

- PR #227 merged the first UI cutover: no V1 dashboard route or V2-to-V1 fallback button remains.
- Follow-up PR #228 merged as `94c05001453b57750c97fd92d7ab8b542ab8061f` from branch `cleanup/remove-v1-runtime-readers-2026-12-21`; it removes the remaining active readers: home summary, reminder scheduling/receiver validation, notification deep links, and Quran widget progress now resolve through V2 projections and progress ledgers.
- V1-only calendar provider/month source and the obsolete V1 closure coordinator were removed with their isolated tests. The old dashboard composable was removed; the remaining legacy task/store definitions are retained only for read-only migration and historical record recovery.
- No user data, old preference keys, migration journal, or historical archive was deleted or rewritten.
- Source-level only: no tests, APK, emulator, or physical-device validation. Do not treat this as proof of runtime acceptance.

---

# Daily Plan V2 — Four-point closure checkpoint

Date: 2026-12-21  
Base: `main` at `58abddd3062fc480f86550dafe8904e72df93f63`  
Branch: `fix/daily-plan-v2-four-point-closure-2026-12-21`

## 1. Create / save / read back — source-level closed

- `DailyPlanRuleStore.save` now decodes the persisted bundle and compares it with the requested bundle before returning success.
- `DailyPlanDateProgressStore.writeSnapshot` now decodes the stored date record and compares the complete snapshot.
- `DailyPlanDhikrProgressStore.apply` now reads the date ledger back and confirms both the resulting count and idempotency event ID.
- `DailyPlanV2PrayerProgressStore.save` already had canonical readback verification and remains the typed prayer ledger.

## 2. One progress path for the three axes — source-level closed

- Adhkar member selection remains distinct from repetition count. The V2 daily view now exposes date-scoped increment/decrement controls backed by `DailyPlanDhikrProgressStore`; the global/lifetime counter is not reused.
- Quran progress remains date- and projection-scoped in `DailyPlanDateProgressStore`, keyed by stable `projectionId`; the immutable close coordinator consumes this ledger.
- Built-in prayer rows now read/write the typed `PrayerAccountabilityDay` ledger directly. Fard outcome, Rawatib, adhan response, post-adhan dua, post-prayer adhkar, Qiyam and Shaf/Witr map to their typed fields. Custom prayer goals and Duha continue to use their V2 task-progress representation because they are not represented by the same legacy typed fields.
- The closure scorer already consumes these ledgers with axis-specific scoring and stable projection identity.

## 3. Date lifecycle / closure / archive / achievement — existing source path confirmed

- Operational date resolution, previous/next day navigation and month-calendar date selection are present.
- Rule recurrence projects into the selected date; date overrides remain separate.
- Closing a day builds the V2 snapshot under the shared mutation lock, stores projection + progress + typed prayer payload + scores + digest, and verifies the archived record. Closed dates resolve read-only.
- Daily/weekly/monthly/yearly achievement aggregation reads the current open V2 projection and immutable V2 archives; it does not fabricate V2 history from V1 summaries.

## 4. V1 → V2 parity — safety gate closed; final cutover intentionally held

- The read-only dry run fingerprints each V1 date and checks lossless mapping.
- Migration staging is per-date, journaled, read back, and fingerprint-verified; typed prayer data is compared canonically with V1.
- The verified reader rechecks the current V1 fingerprint and staged fingerprint on every resolution. Missing, changed, conflicting or corrupt data falls back to V1 rather than guessing.
- V1 source keys and closed historical snapshots are not deleted or rewritten. No global migration commit or destructive cutover is performed in this change.
- Final V1 retirement remains blocked until real-device date-by-date parity, archive/history acceptance, rollback-window review and explicit cutover approval. This is a deliberate data-safety gate, not a missing implementation to bypass.

## Validation boundary

Per the current instruction, no automated tests, emulator, APK build or physical-device validation were run. These changes are source-level only and must not be described as device-verified. Keep this PR in Draft until source review and the user's requested validation gate.
