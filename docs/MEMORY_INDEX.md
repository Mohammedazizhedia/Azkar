# Azkar — Project Memory Index

**Checkpoint:** 2026-12-09 20:19 Egypt time  
**Canonical repository:** https://github.com/Mohammedazizhedia/Azkar  
**Observed default branch:** `main`  
**Observed main HEAD:** `0f7b233469531e9efc3b3b563917e5e1680bb72d`  
**Product identity:** `ai.bfb.azkar` · `VERSION=0.3.0-dev` · `BUILD_NUMBER=10`  
**Memory status:** consolidated repository/Dropbox inventory; source archive added on branch `docs/project-memory-keeper-2026-12-09`, tracked by Draft PR [#74](https://github.com/Mohammedazizhedia/Azkar/pull/74). This is a documentation preservation branch, not a product merge.

## 1. Memory ownership and source-of-truth rules

GitHub is the canonical engineering and continuity record. Dropbox remains the original source location for user-uploaded workbooks, reference images, and source documents until a verified copy is present in GitHub.

- Root project status and cross-domain routing: `PROJECT_STATE.md`.
- Requirements baseline: `docs/MASTER_REQUIREMENTS.md`.
- Active workstream map: this file, reconciled against live PRs/issues and exact main HEAD.
- Execution board: `AGENT_TASKS.md` and GitHub Issue #1.
- Architecture and persistence boundaries: `docs/ARCHITECTURE.md`.
- Verification plan: `docs/TEST_PLAN.md`.
- Decisions: `docs/DECISIONS.md`.
- Release/signing history: `docs/RELEASE_HISTORY.md`, `docs/RELEASE_SIGNING_CONTINUITY.md`, `VERSION`, `BUILD_NUMBER`.
- Detailed domain owners are linked below. Do not duplicate their implementation details here; update the nearest owner and then update this routing/status page when parent-level state changes.

### Non-negotiable continuity constraints

1. Never change application ID, signing key/certificate, keystore aliases/secrets, `VERSION`, or `BUILD_NUMBER` without explicit user approval.
2. No APK/build dispatch unless the user explicitly asks for an evaluation build. Debug-only remains the working policy; do not produce Release output.
3. Never claim tests, CI, APK, install, device acceptance, merge, publication, or upload unless verified against the exact commit/artifact/device.
4. Do not merge or close PRs without explicit approval. Draft PRs stay Draft unless asked otherwise.
5. Preserve user data: counters, progress, favorites, notes, custom groups, ordering, trash, plan history, settings, bookmarks and installed content.
6. Imported religious content remains DRAFT/unverified until a documented human review. Source labels are not independent authentication.
7. Never rewrite Quranic/prophetic text, diacritics, references, counts, benefits, or attributions silently. Keep provenance and immutable source identity.
8. Android is Kotlin/Jetpack Compose first. Native HarmonyOS/ArkTS is a separate platform deliverable; do not claim it exists.
9. Protect offline-first/no-Google-services mode, RTL, tablet layout, accessibility, and Android/HarmonyOS distinctions.
10. Use exact-head CI plus real-device acceptance as separate gates.

## 2. Current repository state observed

- `main` HEAD at audit: `0f7b233469531e9efc3b3b563917e5e1680bb72d`.
- Repository tree: 412 entries, recursive tree response not truncated.
- Branch inventory: 59 branches observed; names are recorded in Section 7.
- Current app identifiers remain `ai.bfb.azkar`, `0.3.0-dev`, build 10.
- The root docs and several handover/status documents contain older dated checkpoints. Treat the live branch/PR/CI state in this index as newer where dates conflict; do not erase history without reconciling it.
- `README.md` documents the Android capabilities and explicitly notes pending validation, content review, HarmonyOS, backup/security and device acceptance.

## 3. Workstream routing and canonical files

### Adhkar encyclopedia, content provenance and verification
- Runtime source in main: `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`.
- V11 file-level handover: `docs/content/V11_PR55_HANDOVER_2026-12-09.md`.
- Import review: `docs/content/ENCYCLOPEDIA_IMPORT_REVIEW.md`.
- Content lifecycle and import contract: `docs/content/CONTENT_LIFECYCLE.md`, `docs/content/IMPORT_STANDARD.md`, `docs/ADHKAR_CONTENT_INTEGRATION.md`.
- V11 PR #55 is **merged** (2026-12-09 10:34 UTC). Its documented baseline is 288 adhkar records / 347 placements / 25 sections / 0 unclassified placements; exclude source IDs 69 and 196 (Al-Mulk) from adhkar placements and technical ID 260. Preserve the original V11 source rows. Proposed labels, blank benefits, repetition alternatives, and source metadata are not editorial approval.
- V11 verification documentation remains separate: PR #60 ledger, PR #62 hadith review queue, PR #63 Quran-text/virtues review. These PRs are open and not merged at this checkpoint; their initial source-level review is not religious certification.
- Open issue routes: #8 editorial review; #14 stable placement identity across content revisions.

### Import / workbook compatibility
- Runtime: `androidApp/src/main/java/ai/bfb/azkar/domain/content/` including JSON, CSV, XLSX importers, validation, package store, diff, merger and integrity report.
- Tests: `androidApp/src/test/java/ai/bfb/azkar/domain/content/` and `androidApp/src/androidTest/java/ai/bfb/azkar/domain/content/`.
- Import standard: `docs/content/IMPORT_STANDARD.md`; user-facing import issue #4.
- Source support does not prove the exact workbook successfully imports through Android SAF on Huawei/Samsung. Test the exact multi-sheet workbook and preserve ambiguous counts as review-required.

### Quran / Mushaf / Quran.ws
- Core Quran documentation: `docs/MUSHAF_ROADMAP.md`, `docs/quran/QURAN_DOWNLOAD_CENTER_SPEC.md`, `docs/quran/DOWNLOAD_CENTER_IMPLEMENTATION_STATUS.md`, `docs/quran/MUSHAF_INTEGRATION_STATUS.md`, `docs/quran/MADINAH_PAGES_INSTALLER.md`, `docs/quran/QURAN_WS_INTEGRATION.md`, `docs/quran/CONTENT_SOURCES_AND_LICENSES.md`, `docs/quran/QURAN_METADATA_PROVENANCE_AUDIT.md`, `docs/quran/QURAN_METADATA_VALIDATION.md`, `docs/quran/TANZIL_HAFS_TEXT_ADOPTION_2026-12-09.md`, `docs/quran/CATALOG_PUBLISHING.md`.
- Runtime routes: `QuranReaderScreen.kt`, `QuranDownloadCenterDialog.kt`, `data/quran/`, `data/quranws/`, `quranws/`, `domain/quran/`.
- PR #72 is open, non-Draft, unmerged, and covers the signed Quran.ws Madinah page download worker. It is not reader routing or page-renderer acceptance.
- PR #69 (secure installer) is referenced as merged in #72; verify the exact merged commit before relying on it.
- Open issue #5 remains the integrity/offline-reader acceptance owner. Official edition page mapping, licensing, all-page package validation, offline install, and physical device review remain distinct gates. Tafsir/recitation remain unavailable until licensed assets are supplied and verified.
- Do not silently replace the Tanzil source with Quran.ws or mix edition-specific page/word metadata.

### Prayer / Adhan / Qibla
- Canonical specs: `docs/PRAYER_MASTER_EXECUTION_PROMPT.md`, `docs/PRAYER_EXPERIENCE_MASTER_SPEC.md`, `docs/PRAYER_ENGINE.md`, `docs/PRAYER_TIMING_ACCURACY.md`, `docs/PRAYER_ACCOUNTABILITY_SPEC.md`, `docs/ADHAN_AUDIO_SPEC.md`.
- Runtime routes: `PrayerDashboardScreen.kt`, `PrayerAutomation.kt`, `AdhanPlaybackService.kt`, `domain/prayer/`, `domain/widget/PrayerTimeCalculator.kt`.
- Prayer implementation/integration code is present in main through earlier merged PRs #28/#30 per existing handover; issues #10 and #27 remain open for calculation, scheduler, audio, location, restoration and device acceptance.
- Treat calculated prayer times as estimates until compared against authoritative local timetables. Android and HarmonyOS scheduling/playback are separate.

### Daily Plan / calendar / Quran wird
- Canonical mainline integration PR: #73, Draft/open/unmerged; branch `integration/daily-plan-mainline-2026-12-09`. It was created from current main and ports the daily plan/calendar closure/archive work without replacing current MainActivity or Quran routing.
- Older source PR #43 remains Draft/open/unmerged and reports mergeable=false; do not merge its divergent branch wholesale. PR #73 is the current-main integration path.
- Related issue owners: #23, #24, #25; main roadmap issue #1.
- PR #73 files include `DailyPlanDashboardScreen.kt`, `DailyPlanClosureCoordinator.kt`, `DailyPlanClosureStore.kt`, `DailyPlanSpecialDateStore.kt`, `IslamicCalendarDialog.kt`, `IslamicCalendarEngine.kt`, related tests and `docs/DAILY_PLAN.md`.
- Preserve date-specific task IDs, progress, source navigation, undo and archive immutability. Daily Plan tasks must open the selected Dhikr session or correct Quran location, not reopen the editor.

### Bubble / side curtain / Adhkar experience
- Older broad redesign: PR #31, Draft/open/unmerged, currently mergeable=false; it includes bubble, curtain, personalization and recovery changes and overlaps shared UI files. Do not treat it as the implementation authority for the new 3D bubble specification.
- Separate outside-app overlay tracking: issue #48.
- New user-approved 3D Bubble Experience System v1.0: issue #70 and PR #71. Canonical spec on feature branch: `docs/UX/BUBBLE_STUDIO_SPEC_AR.md`. PR #71 is Draft/open/unmerged. It owns in-app orb, Android outside-app bubble, Chain of Bubbles, Bubble Studio and tests; side curtain is explicitly out of scope.
- Text invariant: full original dhikr text is always retained; Preview changes font size only. No summary, shortening, truncation or detached text card.
- PR #71 current recorded CI run #2240 on SHA `457520b1af4e6ea7f020ae456a72933c493a6c18` completed with **failure** in the combined unit-test/Android-test-compilation/Kotlin-compilation/lint step. The stable signing check and Quran source package checks passed; APK job was skipped. Failure details need log inspection before coding a fix. Do not claim device acceptance.
- Source changes documented in PR #71: in-app orb text remains within the orb; configured size and expanded bounds; outside-app text inside orb and resize behavior; swipe exit; long-press burst animation; staged Apply/Cancel settings.
- Still open in #71: next-dhikr no-repeat selection with stable IDs; long-text readability in closed external orb; realistic 3D/iridescent lighting; full Bubble Studio controls/live preview; Chain scheduling/count/concurrency/distinct dhikr/audio; tests, green exact-head CI and device QA.
- Side curtain requirements remain routed to PR #31 and related integration branches; do not merge its implementation through PR #71.

### Visual system / Settings Studio / Home / Widgets
- Specs: `docs/DESIGN_SYSTEM.md`, `docs/BRAND_IDENTITY_PROPOSAL.md`, `docs/DESIGN_RECOVERY_AND_EXPERIENCE_OVERHAUL.md`, `docs/HOME_STUDIO_SPEC.md`, `docs/WIDGET_STUDIO_SPEC.md`.
- Tokens/fonts: `AzkarDesignTokens.kt`, `AzkarVisualTokens.kt`, `AzkarFonts.kt`.
- Open issue #2 UX redesign, #6 Settings Studio, #7 visual-system audit, #15 Widget Studio. Keep design and home studio controls in their domain; don't introduce hardcoded colors or bypass accessibility/RTL.

### Build, signing, release, and platform
- `VERSION`, `BUILD_NUMBER`, `docs/RELEASE_SIGNING_CONTINUITY.md`, `docs/RELEASE_HISTORY.md`, `docs/BUILD_AND_UPLOAD.md`.
- Do not rotate signing identity or change app identity/version without approval. No build is requested by this memory task.
- Native HarmonyOS source is not present in this Android repository baseline; it remains a separate deliverable.

## 4. Current open pull requests observed (2026-12-09)

| PR | Branch / purpose | State | Important boundary |
|---|---|---|---|
| #74 | `docs/project-memory-keeper-2026-12-09` Project-wide memory, source prompts and Dropbox inventory | Draft, open, unmerged, mergeable=false at creation | Documentation-only preservation PR; review shared-doc conflicts before merge |
| #73 | `integration/daily-plan-mainline-2026-12-09` Daily Plan + Hijri calendar on current main | Draft, open, unmerged, mergeable=true | Current-main integration path; exact-head CI still required |
| #72 | `feature/quran-ws-madinah-download-worker-2026-12-09` Quran.ws signed page download worker | Open, non-Draft, unmerged, mergeable=true | No page-reader integration/device acceptance |
| #71 | `feature/3d-dhikr-bubble-studio-2026-12-09` 3D Bubble Experience | Draft, open, unmerged, mergeable=true | Exact-head run #2240 failed; see Issue #70 |
| #63 | V11 Quran text/virtues source audit | Open, non-Draft, unmerged, mergeable=false | Preliminary review only |
| #62 | V11 hadith authenticity review queue | Open, non-Draft, unmerged, mergeable=false | Not authentication/certification |
| #60 | V11 verification ledger | Open, non-Draft, unmerged, mergeable=false | Ledger only; not religious certification |
| #43 | Original Daily Plan & Smart Accountability foundation | Draft, open, unmerged, mergeable=false | Divergent predecessor; do not wholesale merge |
| #31 | Older Adhkar UX redesign: bubble/curtain/recovery | Draft, open, unmerged, mergeable=false | Shared-file overlap; separate from #71 |

PR #55 is merged (2026-12-09 10:34 UTC) and is the V11 import/routing checkpoint. Do not confuse it with the still-open review-only PRs #60/#62/#63.

## 5. Current open issue map observed

- #1 single master execution roadmap.
- #2 whole-app UX/UI redesign.
- #4 multi-sheet XLSX import verification.
- #5 Quran/Mushaf integrity and offline reader audit.
- #6 Settings Studio persistence/RTL audit.
- #7 cross-app visual system/accessibility audit.
- #8 editorial verification of adhkar encyclopedia.
- #9 Dropbox settings/theme/bubble reference review.
- #10 prayer times/Adhan scheduling and playback validation.
- #11 malformed Daily Plan JSON preservation.
- #13 corrupt staged/current content package preservation.
- #14 stable user-state mapping across content placement revisions.
- #15 Widget Studio/Glance and Quran wird integration.
- #23–25 Daily Plan/Dhikr navigation, undo, visibility and reminders.
- #27 Prayer UX redesign and integration.
- #48 real outside-app Android overlay.
- #70 3D Bubble Experience v1.0.

Issue #1 is the user-designated single roadmap board; keep it synchronized when project execution changes. Its latest observed update at audit time was 2026-12-09 05:27 UTC, so it is older than the current PR #71/#72/#73 changes.

## 6. Dropbox original inventory — /AZKAR

Recursive listing of `/AZKAR` returned 20 entries, 15 files and 5 folders, with no further page. The originals remain in Dropbox. Text files below were copied into this repository archive with a provenance header; source content follows verbatim. Binary/workbook originals remain at their Dropbox paths unless a future verified binary transfer is performed.

| Dropbox original | Type / status | GitHub archive or current canonical route |
|---|---|---|
| `/AZKAR/Settings/المطلوب - البرومت المنظم لتطبيق أذكار.md` | Prompt, modified 2026-12-06 | `docs/archive/dropbox/AZKAR/Settings/المطلوب - البرومت المنظم لتطبيق أذكار.md` |
| `/AZKAR/Settings/جميع الأكواد والتعديلات المجمعة - تطبيق أذكار.md` | Historical code bundle, modified 2026-12-06 | `docs/archive/dropbox/AZKAR/Settings/جميع الأكواد والتعديلات المجمعة - تطبيق أذكار.md` |
| `/AZKAR/Elmoshaf/البرومبت وآلية العمل مع ChatGPT.md` | Quran/Mushaf workflow prompt, modified 2026-12-07 | `docs/archive/dropbox/AZKAR/Elmoshaf/البرومبت وآلية العمل مع ChatGPT.md` |
| `/AZKAR/Elmoshaf/برومبت دمج تجربة المصحف والورد اليومي في تطبيق أذكار.md` | Quran + daily wird prompt, modified 2026-12-06 | `docs/archive/dropbox/AZKAR/Elmoshaf/برومبت دمج تجربة المصحف والورد اليومي في تطبيق أذكار.md` |
| `/AZKAR/Elmoshaf/الكود الكامل المجمع بصيغة Markdown.md` | Historical Quran code bundle, modified 2026-12-06 | `docs/archive/dropbox/AZKAR/Elmoshaf/الكود الكامل المجمع بصيغة Markdown.md` |
| `/AZKAR/Elmoshaf/الملف الكامل للأكواد وتعليمات العمل.md` | Quran code + work instructions, modified 2026-12-07 | `docs/archive/dropbox/AZKAR/Elmoshaf/الملف الكامل للأكواد وتعليمات العمل.md` |
| `/AZKAR/azan/البرومت الموحّد لتطبيق الأذان ومواقيت الصلاة والمحاسبة والتحليلات.md` | Prayer/Adhan master prompt, modified 2026-12-06 | `docs/archive/dropbox/AZKAR/azan/البرومت الموحّد لتطبيق الأذان ومواقيت الصلاة والمحاسبة والتحليلات.md` |
| `/AZKAR/azan/الملف الشامل لأكواد مراحل التطبيق الثلاثة.md` | Historical Prayer/Adhan code bundle, modified 2026-12-06 | `docs/archive/dropbox/AZKAR/azan/الملف الشامل لأكواد مراحل التطبيق الثلاثة.md` |
| `/AZKAR/Alzekr Encyclopedia/موسوعة_الأذكار_الشاملة_V11.json` | Original V11 source, 1,042,560 bytes, modified 2026-12-07 | Runtime copy: `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`; preserve Dropbox original |
| `/AZKAR/Alzekr Encyclopedia/موسوعة_الأذكار_الشاملة_V10_محدث.xlsx` | Original 12-sheet workbook, 129,039 bytes, modified 2026-12-07 | Dropbox remains original; issue #4 owns exact-workbook import validation |
| `/AZKAR/azkar_encyclopedia.json` | Older legacy encyclopedia JSON, 212,703 bytes | Historical input only; not the current bundled source |
| `/AZKAR/NEW PHOTO DESIGHN/1796833762543.png` | Design reference image, 1,436,751 bytes | Retained in Dropbox; no verified GitHub binary copy |
| `/AZKAR/NEW PHOTO DESIGHN/1796833744477.png` | Design reference image, 1,257,087 bytes | Retained in Dropbox; no verified GitHub binary copy |
| `/AZKAR/NEW PHOTO DESIGHN/1796833753332.png` | Design reference image, 1,375,465 bytes | Retained in Dropbox; no verified GitHub binary copy |
| `/AZKAR/file_00000000d218820aac6fbf79fcfcc029.png` | Design/reference image, 1,794,122 bytes | Retained in Dropbox; no verified GitHub binary copy |

Folders observed: `/AZKAR`, `/AZKAR/Settings`, `/AZKAR/Elmoshaf`, `/AZKAR/azan`, `/AZKAR/Alzekr Encyclopedia`, `/AZKAR/NEW PHOTO DESIGHN`.

## 7. Branch inventory observed

The repository branch search returned 59 branches total (one page plus an exhausted cursor). This is a discovery snapshot, not a statement that every branch is active or safe to merge.

```text
audit/v11-hadith-authenticity-2026-12-09
audit/v11-quran-text-and-virtues-2026-12-09
docs/mushaf-master-prompt-roadmap-2026-12-08
docs/quran-kfgqpc-page-reference-audit-2026-12-09
docs/quran-page-metadata-audit-2026-12-09
docs/v11-adhkar-verification-ledger-2026-12-09
docs/v11-adhkar-verification-ledger-main-2026-12-09
docs/workstream-status-and-roadmap-2026-12-09
feature/adhkar-experience-redesign-2026-12-08-clean
feature/adhkar-experience-redesign-2026-12-08
feature/azkar-v11-mushaf-integration-2026-12-07
feature/daily-plan-accountability-2026-12-09
feature/daily-plan-dhikr-experience-2026-12-07
feature/daily-plan-dhikr-session-2026-12-07
feature/mushaf-json-merge-2026-12-07
feature/mushaf-reader-redesign-2026-12-07
feature/outside-app-dhikr-bubble-2026-12-09
feature/prayer-experience-implementation
feature/quran-wird-widget-2026-12-08
feature/quran-wird-widget-clean-after-catalog-2026-12-08
feature/quran-wird-widget-clean-current-main-2026-12-08
feature/quran-ws-madinah-download-worker-2026-12-09
feature/quran-ws-madinah-pages-installer-2026-12-09
feature/quran-ws-mushaf-engine-final-2026-12-09
feature/quran-ws-mushaf-engine-integration-2026-12-09
feature/3d-dhikr-bubble-studio-2026-12-09
fix/adhkar-file-import
fix/apk-importer-tests-2026-12-07
fix/curtain-disabled-entrypoints-2026-12-09
fix/import-contracts-and-arabic-counts-20261207
fix/importer-matrix-regression-20261207
fix/importer-matrix-regression-v2-20261207
fix/matrix-import-projection-audit-2026-12-09
fix/pin-tanzil-metadata-sha-2026-12-09
fix/prayer-scheduler-window-doc-2026-12-09
fix/quran-ayah-card-format-no-wrapper-braces-2026-12-09
fix/quran-metadata-integrity-2026-12-09
fix/quran-package-load-bounded-read-2026-12-08
fix/quran-word-tap-meaning-2026-12-08
fix/quran-ws-installer-pr68-clean-base-2026-12-09
fix/stable-debug-signing-continuity-2026-12-09
fix/unified-quran-ayah-brackets-v11-2026-12-09
fix/v11-quran-surah-al-mulk-routing-2026-12-09
fix/xlsx-import-fail-closed-2026-12-08
integration/adhkar-experience-main-sync-2026-12-08
integration/bubble-curtain-coordination-2026-12-09
integration/bubble-curtain-coordination-main-2026-12-09
integration/curtain-and-outside-bubble-2026-12-09
integration/curtain-and-outside-bubble-mainline-2026-12-09
integration/daily-plan-mainline-2026-12-09
integration/quran-provenance-mainline-2026-12-09
main
test/prayer-iqama-time-boundaries-2026-12-09
work/complete-mushaf-download-center-2026-12-08
work/mushaf-download-center-integrity
work/prayer-mushaf-download-center-integration
work/quran-catalog-clean-current-main-2026-12-08
work/quran-catalog-main-sync-2026-12-08
work/quran-content-publishing-2026-12-08
```

## 8. Remaining work and immediate next actions

1. Inspect logs for PR #71 run #2240 and fix only the demonstrated failure on its feature branch; do not claim CI success.
2. Review PR #73 exact-head checks and changed-file ownership before any integration. Keep PR #43 as a predecessor/reference unless individual commits are proven safe.
3. Review PR #72 exact-head CI and verify its pinned package contract; do not claim 604-page install or reader integration from the worker alone.
4. Reconcile the current issue #1 roadmap with the newer PR #71/#72/#73 work and this memory index.
5. Verify Dropbox V10 workbook import through Android SAF on Huawei/Samsung; retain V11 as sole active source.
6. Continue Quran/Mushaf provenance, licensing and page-level validation without mixing source editions.
7. Continue prayer scheduler/audio/location validation and actual device acceptance.
8. Finish Settings Studio, visual system, Widget Studio, home/dashboard and RTL/accessibility audits.
9. Maintain domain ownership: update the domain's detailed canonical doc first, then `PROJECT_STATE.md` and Issue #1 when cross-domain status changes.
10. After every future work batch, update the nearest owner and this memory routing only when status/routes/constraints change; verify GitHub reads after writes.

## 9. Evidence and limitations

- GitHub main tree: recursive tree returned 412 entries, `truncated=false`.
- Dropbox `/AZKAR`: recursive listing returned 20 entries, `has_more=false`.
- Dropbox text originals listed above were fetched successfully and archived in the memory branch. Binary images and XLSX remain in Dropbox and are referenced by exact paths; they were not copied to GitHub.
- This is a documentation/memory operation only. No application source code, app version, build number, package ID, signing material, APK, or device state was changed.
- This branch is not merged. The repository's canonical main branch is unchanged by this operation.
