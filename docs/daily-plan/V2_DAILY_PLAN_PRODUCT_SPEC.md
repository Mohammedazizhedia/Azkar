> **Superseded for the user-facing creation flow as of 2026-12-26.** The current authoritative design is [Daily Plan Group & Schedule Redesign](DAILY_PLAN_GROUP_SCHEDULE_REDESIGN_2026-12-26.md). The V2 engine, projection, progress, closure, and migration contracts below remain useful implementation history unless explicitly superseded by the new document.

# Daily Plan V2 — Product Specification

**Status:** Approved product direction; implementation in progress  
**Repository:** `Mohammedazizhedia/Azkar`  
**Integration branch:** `rebuild/clean-application-2026-12-11`  
**Runtime boundary (2026-12-21):** V2 is the only app-facing Daily Plan workspace. The old dashboard and fallback navigation are removed; historical records remain an internal read-only migration source.

## 1. Product structure

The Daily Plan has exactly three primary destinations:

1. **Create (إنشاء)**
2. **View (عرض)**
3. **Achievement (إنجاز)**

The three worship axes are not top-level destinations. They appear inside the relevant workspace.

### Create

Create contains three independent axes:

- Adhkar (الأذكار)
- Quran (القرآن)
- Prayer (الصلاة)

Each axis contains the same two creation modes:

- **Routine (روتيني):** a reusable rule that automatically projects an item into every applicable operational date.
- **Non-routine (غير روتيني):** a dated/scheduled item that does not repeat unless the user explicitly creates a repeating schedule. One-time is the default.

The hierarchy is always:

`Create → Axis → Routine / Non-routine → Axis-specific editor`

### View

View displays three separate axis cards: Adhkar, Quran, Prayer. Selecting a card opens that axis's own read/display workspace. It must not launch the creation flow.

### Achievement

Achievement is a separate progress and history workspace across all three axes. It shows date-scoped progress, historical records, and summaries without confusing planned items with completed actions.

## 2. Recurrence contract

Routine recurrence is a general calendar rule, not a one-off date selection.

Supported routine frequencies:

- Daily: every applicable day.
- Weekly: one or more selected weekdays, every week by default.
- Monthly: selected day(s) or an explicitly chosen monthly pattern.
- Yearly: selected month/day, with a documented policy for dates absent in some years.

**Critical weekday semantics:** selecting Monday means every Monday, not only the next Monday or the Monday in the first selected week. Selecting Monday + Thursday means every Monday and every Thursday. The selected weekday set is evaluated continuously across calendar weeks. An optional start date controls when the rule begins; it must not turn the selected weekday into a one-time occurrence.

Routine rules may also include an active-from/active-until range, enabled/disabled state, and relevant time-of-day period:
- Morning
- Evening
- During the day
- No specific period / Free (حر)

Period is scheduling metadata. It is distinct from the source/content category of an Adhkar record.

Non-routine scheduling supports a specific date and optional time/due-time metadata. It must not silently become a daily or weekly routine.

## 3. Axis-specific authoring

### Adhkar

- Select Morning Adhkar, Evening Adhkar, or search/browse the complete canonical V11 encyclopedia.
- Opening Morning/Evening reveals its contents; user may select individual records or all.
- Preserve canonical source text, source identity, ordering, and provenance.
- Support per-item repetitions/targets and ordering.
- Prevent duplicate canonical records in the same effective placement/date.
- Keep source/content classification separate from schedule period; Free (حر) is a schedule-period choice, not a new encyclopedia category.

### Quran

- Both Routine and Non-routine modes are available.
- Routine examples: Surah Al-Kahf every Friday; another Surah every Monday and Thursday.
- Choose Surah from the canonical list of 114; choose Juz from the canonical list of 30; support Hizb; or enter a start/end page range.
- Use canonical target references. Validate target/page boundaries against the installed verified Quran corpus before opening the reader.
- Each projected date receives independent progress. Editing a future rule must not rewrite a closed date or erase historical reading progress.

### Prayer

- Both Routine and Non-routine modes are available.
- Support prayer-related actions/acts with applicable times, periods, and recurrence.
- Keep creation of prayer routines distinct from the prayer-times/calendar workspace.
- Reuse existing prayer accountability and time sources; do not invent prayer times or create a competing record store.

## 4. Projection, identity, and history

- Every applicable date gets its own projection and independent progress.
- Routine projection is computed from the rule for the selected date; it is not copied from yesterday.
- Overlapping rules must not silently duplicate the same canonical content in the same axis/placement. Conflicts must be detected or resolved by explicit policy.
- Rule edits affect open/future projections only.
- Closed-day snapshots are immutable and take precedence for historical display.
- Date overrides are date-scoped and must not mutate source rules.
- The app exposes the V2 daily-plan workspaces only; no V1 dashboard or fallback navigation is available.
- Historical legacy records remain an internal, read-only migration source until per-date parity, readback, recovery, and device acceptance gates pass. Unverified dates fail closed inside V2.
- Never convert a V2 item into a V1 `DailyPlanTask` merely to reuse a V1 editor.
- Do not alter package ID, signing identity, VERSION, BUILD_NUMBER, or production `main` as part of this work.

## 5. Visual and interaction direction

Use the already approved Azkar visual language:
- Emerald Sanctuary: deep matte black, subdued non-glossy gold, emerald accents, Islamic geometric ornaments.
- Professional elevated/3D cards with restrained depth; no glossy excess or clutter.
- RTL-first Arabic layouts; support both dark and light modes.
- Routine cards use green as their identifying treatment; non-routine is visually distinct.
- Simple defaults with advanced recurrence options available without overwhelming the main flow.
- Preserve the previously approved visual references and screen hierarchy; do not substitute unrelated generic designs.

## 6. Closed implementation roadmap

### Phase A — Contract and engine
- [ ] Add an explicit recurrence model to routine rules: Daily, Weekly(selected weekdays), Monthly, Yearly.
- [ ] Preserve compatibility for existing stored rules with a safe default/migration.
- [ ] Define yearly leap-day and monthly missing-day behavior.
- [ ] Add exhaustive recurrence tests, including weekday continuity across month/year boundaries and start/end boundaries.
- [ ] Verify serialization round trips and unknown/corrupt payload fail-closed behavior.

### Phase B — Unified creation workspaces
- [ ] Build Create → Adhkar/Quran/Prayer → Routine/Non-routine navigation.
- [ ] Build shared recurrence editor and date/time editor.
- [ ] Build V11-backed Adhkar selector and per-item ordering/count controls.
- [ ] Build canonical Quran Surah/Juz/Hizb/page-range selectors.
- [ ] Build Prayer-specific routine and scheduled-action editor.
- [ ] Persist only to V2 rule/date-override stores through the closure guard.

### Phase C — View and projection
- [ ] Build three separate axis display workspaces.
- [ ] Connect selected-date projection to routine and scheduled rules.
- [ ] Deduplicate and validate projection identity without losing distinct placements.
- [ ] Support rule edit/disable/delete and date-specific exceptions.

### Phase D — Achievement and history
- [ ] Connect date-scoped Adhkar, Quran and Prayer progress.
- [ ] Add daily/weekly/monthly/yearly summaries and historical navigation.
- [ ] Ensure closed snapshots are the sole historical source after closure.

### Phase E — Verification and controlled activation
- [ ] Unit tests for recurrence and projection.
- [ ] Storage/serialization/closure regression tests.
- [ ] Compose navigation, RTL, accessibility and state-restoration tests.
- [ ] Exact-head GitHub Actions verification.
- [ ] Huawei MatePad and Android phone acceptance.
- [x] Expose only V2 workspaces and remove the old dashboard/fallback route.
- [ ] Keep unresolved historical records read-only and fail closed inside V2 until verified migration is complete; never route users to an old dashboard.
- [ ] No merge or APK release until the corresponding gates are explicitly passed.

## 7. Current implementation checkpoint (2026-12-16)

- [x] Added Daily, Weekly, single-day Monthly, multi-day Monthly, and Yearly recurrence variants to the shared recurrence domain.
- [x] Added a recurrence field to routine rules; existing routine definitions default to Daily.
- [x] Persisted routine recurrence in the existing schema-1 bundle; older schema-1 routine records without the field decode as Daily.
- [x] Added domain tests for selected weekdays repeating every week across month/year boundaries, daily recurrence, multiple monthly days (skipping unavailable dates), yearly leap-day skipping, and rejection of Once for routines.
- [x] Added Android store round-trip coverage for weekly routine + yearly scheduled recurrence and legacy schema-1 default behavior.
- [ ] Exact-head CI run #3223 was queued/pending at the initial code checkpoint; latest docs/code head must be checked before claiming success.
- [x] Added Quran-specific domain and repository operations to create a recurring Quran routine under the closure guard, plus domain and Android persistence tests.
- [ ] Unified recurrence UI, canonical Surah/Juz lists, page-range selection, edit/delete/reorder UI, and device acceptance remain open.

## 8. Previous verified starting point (2026-12-16)

- Existing domain has `PlanAxis` with Adhkar/Quran/Prayer.
- Existing `RoutineTemplateRule` projects every date in its active range; it currently has no weekday/frequency field.
- Existing `PlanRecurrence` supports Once, Weekly, and Monthly for scheduled rules; it does not yet expose Daily or Yearly.
- Existing V2 Quran one-time authoring UI exists as a limited slice; it does not complete the unified creation experience.
- V2 is now the active app-facing dashboard; the former dashboard UI has been retired. This checkpoint is source-level and still requires device acceptance.
- PR #124 is Draft/open/unmerged. Latest observed head at specification time: `42e3d7c11a52ceebf20c3c28ca094d1ca05cd9de`.
- No claim is made here that the new unified UI, recurrence engine, exact-head CI, APK, or device acceptance is complete.

## 9. Definition of done

The Daily Plan V2 is complete only when a user can create, view, and track Adhkar, Quran, and Prayer through the three workspaces; routine schedules recur on every intended date; non-routine items remain date-bound; progress is independent per date; closed history is immutable; legacy migration is lossless or safely preserved as an internal read-only source without a legacy UI route; and exact-head CI plus real-device acceptance pass.

## Prayer Axis — user-approved extension (2026-12-17)

Detailed specification: [PRAYER_AXIS_SPEC.md](PRAYER_AXIS_SPEC.md).

- Prayer in Daily Plan is the user's devotional plan and accountability workspace; prayer times/notifications remain a separate connected service.
- Routine defaults: five obligatory prayers, applicable Sunnah Rawatib, repeating the adhan and dua after it, Duha, Qiyam, Shaf/Witr, and post-prayer adhkar. Categories and individual prayer entries can be shown/hidden or enabled/disabled in settings.
- Custom prayer goals support one-time or recurring schedules, rakaat targets, and optional verified Quran targets.
- Pre-prayer reminder default is 15 minutes.
- Prayer accountability reminder offsets are 30/60/120 minutes after prayer time and stop on a recorded outcome or the next prayer.
- Post-prayer adhkar reminders begin only after the user records the prayer, default to 30 minutes after that record, and stop when adhkar are completed or the next prayer begins.
- Initial domain contract and tests for the 15-minute default and 30/60/120-minute accountability offsets have been added. Android scheduling/UI integration and post-prayer adhkar event timing remain open.
- No production activation, migration, APK, or merge.


## Prayer Axis — compatibility and approved defaults (2026-12-17)

Detailed user-approved contract: [PRAYER_AXIS_SPEC.md](PRAYER_AXIS_SPEC.md). V1 inventory and mapping: [PRAYER_V1_COMPATIBILITY_MATRIX.md](PRAYER_V1_COMPATIBILITY_MATRIX.md).

- The V1 task model has nine prayer kinds; V2's compatibility payload retains the legacy kind, prayer name/subtask, title/detail, target, schedule, reminder, benefit/source and other metadata.
- The V1 prayer-accountability record separately owns prayer outcome, Rawatib counts, additional Nawafil rakaat, adhan response, dua after adhan, first-Jamaah, post-prayer adhkar, and NightPrayerRecord Qiyam/Shaf-Witr counts.
- Duha is not a V1 DailyTaskKind and therefore must be introduced as a V2-native default/custom action, not fabricated during migration.
- The first V2 domain slice defines 28 stable default routine entries, preserving existing Rawatib targets, plus independent category/prayer visibility and enablement policy. It is not yet persisted or projected.
- New-install pre-prayer reminder default is 15 minutes; existing explicit values are preserved. Pure accountability timing contract covers +30/+60/+120 minutes and next-prayer/outcome suppression.
- Runtime alarm wiring, persisted settings, Prayer editor/View/Achievement, and post-prayer adhkar event timestamp remain open.
