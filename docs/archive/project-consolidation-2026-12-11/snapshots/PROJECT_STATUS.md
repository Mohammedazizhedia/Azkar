# Verification and audit checkpoints

## Latest repository hygiene and group-safety audit — 2026-12-05

- Removed 24 obsolete tracked files: the nested 0.1.0 source snapshot and stale 0.2.0-dev ZIP archive. The root Gradle project remains the single build source.
- Exact blob audit found no duplicated current Kotlin source files. Intentional duplicates retained: documentation/runtime copies of the seed JSON and separate Android launcher resource names for square/round variants.
- Group repository now preserves a group's position when editing it. UI surfaces storage read errors and does not silently present unreadable storage as an empty collection. Color choices use 44dp hit targets.
- Added instrumentation tests for edit-order preservation, appearance metadata persistence, and legacy records without optional appearance fields.
- CI run `47486463943` for source checkpoint `b281d891`: JVM unit tests passed; emulator instrumentation was still running at the last check. It predates the latest group-safety changes and repository cleanup.
- No current-HEAD APK, lint, instrumentation, or signed-release result is claimed yet.

## Earlier verified checkpoints (historical)

- Source commit built: `791bb47127cb8e915cfe5850e0f847c36843083a`.
- JVM unit tests: **104 passed, 0 failed** (from uploaded report).
- Android lint: **0 errors, 10 warnings**. Warnings include missing explicit launcher icon, target/API/dependency update notices. The selected bilingual icon file has not been provided as a usable repository asset; do not silently replace it with unrelated artwork.
- Debug and signed Release APK builds: **passed**.
- Release signature and package metadata verification: **passed in GitHub Actions**.
- Release artifact: `azkar-release-apk`, artifact ID `15905725729`; Debug artifact ID `15905551152`; checksums artifact ID `15905386384`; quality reports artifact ID `15905366480`.
- Release APK: `Azkar_v0.3.0-dev_build6_release.apk`; SHA-256 `09d184acd3749223b0e98a321613baf504d10ae5f695a8809a4be6d64efa55cf`.
- APK ZIP integrity and embedded encyclopedia asset were independently checked after artifact download.
- Android instrumentation on emulator **failed** on run #661 attempt 1. The job log download returned a missing log blob, and the diagnostic logcat artifact was not present, so the exact failure cause is not established. The failed job was re-run; attempt 2 is currently in progress. Do not report the workflow as fully green.
- The encyclopedia source-to-app comparison has zero field mismatches across all 235 records; the content remains DRAFT / unverified.
- Outstanding release blockers remain: emulator instrumentation, real-device regression checks, exact user-approved launcher icon asset, full 16-theme implementation/contrast audit, licensed Quran datasets and page-faithful assets, source-by-source religious review, backup/encryption/sync, and native HarmonyOS implementation.
- Do not call the application complete or error-free based only on successful APK assembly.

---

# Current execution checkpoint — 2026-12-05 00:46 UTC

> This checkpoint supersedes any older status statements below when they conflict.

- Current branch: `main`; latest checked commit: `791bb47127cb8e915cfe5850e0f847c36843083a` (workflow run #661).
- Run #661: JVM unit-test step **passed**. Android instrumentation was still **in progress** at 00:46 UTC. No APK artifacts had been published for this run at that check; therefore no new installable build is being offered.
- Earlier run #617 did complete Debug and signed Release APK builds, signature verification, checksums, and artifact uploads, but its overall workflow **failed** because Android instrumentation failed. Those artifacts are from an older commit and are not evidence that the current HEAD is verified.
- The main screen source currently contains direct navigation labels for **الودجات، الصلاة والقبلة، المصحف، استيراد الملفات**. Their presence in source is not equivalent to end-to-end device verification.
- The original user encyclopedia is preserved at `docs/content/source/azkar_encyclopedia.source.v1.json`; the app DRAFT asset is `androidApp/src/main/assets/content/azkar-encyclopedia-draft.v1.json`. Automated importer coverage asserts all 235 records, 8 sections, 18 subgroups, original text/virtue/reference preservation, and count mapping (160 fixed, 40 selectable, 35 requiring editorial review). The JVM tests for this path passed in run #661.
- The encyclopedia is integrated as a **DRAFT**, not religiously verified or approved. No automatic approval is permitted. The 35 ambiguous/open repetition descriptions retain their original wording and must not be represented as a confirmed Sunnah count.
- Current blockers to calling the app release-ready: instrumentation/emulator validation; real-device verification of navigation, content-management/import flows and widgets; actual licensed Quran page/text/tajweed/tafsir/audio datasets; human source-by-source religious review; full theme/accessibility validation; and unresolved user-reported crash/import behavior until reproduced or disproved.
- Preserve existing release signing material and all configured GitHub secrets. Never rotate or replace the signing key as a troubleshooting shortcut.

---

# Azkar — Project Status

Last updated: 2026-12-04

## Repository
- Repository: `Mohammedazizhedia/Azkar`
- Default branch: `main`
- Android package: `ai.bfb.azkar`
- Signing: preserve the existing release JKS and the five configured GitHub secrets. Never generate or substitute a signing key.

## Latest fixes
- `9d3fc7563842e4f5367c4ca79d01aa60e04e9c86` — hardened local content-package reads. Missing files still return null; malformed/unreadable package files are logged and skipped without deleting or overwriting the source file, preventing one damaged revision from crashing content-history reads.
- `a77bb4208522133fcef38bc104266eb77570ac0b` — load the locally current package and the bundled first seed batch together. The bundled draft is staged best-effort and remains visible alongside existing content; it is not auto-approved. Duplicate batch revisions and duplicate placement IDs are filtered.

## User-reported issues under investigation
1. Tapping the top folder / Content Management icon closes the app. The user confirmed this is the affected icon. No Android stack trace has been supplied yet; the storage-read hardening is a defensive fix, not a confirmed root-cause diagnosis.
2. The first seed batch disappeared after an update. The previous loader selected either current local content OR the bundled asset. The loader now includes both sources without replacing the current approved package.
3. Completed counters remain visible. Existing counter domain logic preserves progress when the target changes, but the UI completion/next-item behavior still needs a deliberate product decision and implementation.
4. User reports no substantial improvement in core product functionality. The app remains an early implementation; do not describe it as production-complete.

## Content integrity rules
- Never delete or overwrite current/approved packages to make a seed batch visible.
- Never silently promote DRAFT or REVIEW content to APPROVED.
- The first seed batch is 47 canonical records / 46 placements (24 morning, 22 evening) and remains unreviewed. Do not represent it as religiously verified.
- Preserve counters, per-item overrides, category overrides, and user preferences across content changes.

## Validation status
- The prior release workflow succeeded on commit `913fb93e60c3a5e95e1b44c895533cf0b491c4aa` (run `47384940173`). This does not validate the current commits.
- The two fixes above have been committed to `main`; a new Android build/test run for these exact commits is still pending verification.
- Do not tell the user the fixes are build-verified until a workflow run for the latest commit succeeds.

## Next work
1. Verify current GitHub Actions run for the latest commit and inspect build/test logs.
2. Obtain the Android crash stack trace if the folder screen still crashes.
3. Add automated tests for damaged local package files and current+bundled package coexistence.
4. Implement content management and Excel import without data loss.
5. Complete persistent counter progress and explicit completion/next-item behavior.
6. Implement real widgets and meaningful home-screen functionality; improve UI only alongside working features.

## Brand identity phase
- Stage 2 is active as a design proposal/review phase. Draft: `docs/BRAND_IDENTITY_PROPOSAL.md` v0.1.
- Eight visual directions and provisional tokens are documented; none is approved and the app UI has not been changed.
- Next: user review, select/revise direction, create comparable screens, then accessibility and Arabic rendering validation.


## Quran reader interaction work — 2026-12-04
- Added a validated word-meaning model with source/edition/license provenance and exact UTF-16 span matching against the unchanged ayah string.
- Added interaction contracts for tap-to-meaning and long-press actions (tafsir, share ayah, copy, bookmark).
- Added an attributed ayah-share payload contract containing surah name/number, ayah number, exact Arabic text, and optional rights-attributed translation.
- Added unit test source for word-span integrity and share payload composition. Tests have not yet been run.
- Added `docs/QURAN_READER_INTERACTION_SPEC.md` for Madinah-style page fidelity, difficult-word interaction, tafsir, ayah image sharing, and group adhkar sharing.
- Not implemented yet: reader UI, official 604-page assets/font/layout, word-gloss corpus, verified translation/tafsir datasets, rendered share-image pipeline, and on-device validation. No claim of a finished Mushaf is made.


## Batch sharing correction — 2026-12-04
- Fixed a selection bug: custom groups could be checked in the multi-group picker but their dhikr IDs were not included in the resulting batch selection. The resolver now expands selected custom groups into stable dhikr IDs while preserving the app's current collection order.
- Added unit tests for one/multiple custom groups, overlapping IDs, and unknown selections. Tests have not yet been run.
- Existing in-app sharing remains Android Sharesheet with TXT, Markdown, JSON DRAFT, CSV, and HTML formats; this fix makes custom-group selections participate in that existing flow.


## Latest Quran reader scope update — 2026-12-04
- Added source-attributed word gloss records, exact-offset validation, and tap/long-press action contracts. Overlapping spans are rejected.
- Ayah-share payload now requires the Quran text source name and URL, and translation text requires publisher/edition/source attribution.
- Documented the official King Fahd Complex Madinah Mushaf digital asset route. The exact source package and notices must be checked before bundling; font files must remain unmodified where their EULA requires it.
- Latest Quran reader work is still domain/spec only; no full reader screen, data corpus, page assets, or image renderer is present. Tests remain unexecuted.


## Final code review correction — 2026-12-04
- Added the missing MainActivity import for the custom-group selection resolver.
- Corrected ayah-share caption construction to use the actual Quran package source name and URL rather than assuming Tanzil for every possible source.
- Static source review only; no Android build or tests have run for this checkpoint.


## User clarification — distinct Quran gestures and share-card designs (2026-12-04)
- Corrected the interaction contract to keep word and ayah gestures separate:
  - Single tap on a highlighted difficult word: show its meaning.
  - Long press on that highlighted word: show exactly two primary actions, Tafsir and Read Aloud.
  - Long press on the ayah itself: open the ayah image-sharing options.
- Added six share-card template identifiers: Madinah classic, ornate frame, minimal square, calm night, warm parchment, and vertical story. The share payload caption now includes surah Arabic name + surah number + ayah number, unchanged Arabic text, and translation/source/license attribution when a licensed translation is selected.
- Added tests for the action split, template variants, and caption metadata. Test source is authored only; no Android build/test has run for this change.
- Important implementation boundary: actual audio playback, licensed tafsir/translation packages, Quran reader gestures/UI, and image rendering/export remain to be implemented. The template list is a contract, not a claim that rendered templates are already available.


## Quran reader UI and ayah share renderer — 2026-12-04
- Added an Android Compose Quran-reader entry point from Settings, a dedicated reader shell, saved difficult-word highlight color choices, and a reusable ayah text renderer. The renderer uses validated word offsets: a tap on a highlighted word opens its meaning; a long press on a highlighted word opens Tafsir / Read Aloud options; a long press elsewhere on the ayah opens the ayah-share flow.
- Added six share-card templates with 1:1, 4:5, and 9:16 outputs, RTL-aware text layout, surah name/number and ayah number, optional attributed translation, and source/rights footer. Added preview generation and Android Sharesheet image sharing through a cache-only FileProvider.
- Added secure FileProvider path configuration and AndroidX Core dependency. The share renderer does not mutate Quran source text.
- Important limitations: the actual verified offline Quran text, Madinah 604-page assets/font, tajweed dataset, word-meaning corpus, licensed tafsir/translation packages, and recitation audio are not yet bundled. The reader therefore displays an explicit empty state rather than fabricated Quran content. Tafsir and Read Aloud are currently menu placeholders pending their licensed data/audio integrations. The share renderer currently uses Android system serif fallback; final Mushaf typography requires the verified licensed KFGQPC font and device validation.
- Build and tests have not yet run for this increment. Do not claim the UI or image export is compile/device verified until CI and device checks pass.

## CI checkpoint — Quran reader integration (2026-12-04)
- A full validation run is triggered for the first connected reader/share implementation. Review JVM tests, emulator instrumentation, lint, Debug APK, and signed Release APK before distributing any build.
- This checkpoint does not mean the Quran content packages or reader feature set are complete; see the limitations above.


## Official Madinah asset source confirmed — 2026-12-04
- The official KFGQPC digital Mushaf page confirms public digital-use permission for the Hafs Madinah edition across software, websites, media, and related digital uses, with restrictions focused on commercial physical Mushaf printing/import in Saudi Arabia. Official sources and exact hashes for the available Hafs Unicode font and digital packages are recorded in `docs/QURAN_TAFSIR_SOURCES.md`.
- Asset binaries have not yet been acquired or integrated. Keep the reader empty-state until page assets/font and Quran text package are present and verified.


## Offline Quran package import and page navigation — 2026-12-04
- Added a bounded ZIP package importer requiring manifest, exact ayah JSON, surah names, and the complete source/license notice. It verifies the ayah payload SHA-256 before parsing.
- Validation requires 114 surahs, 6,236 sequential ayahs, all 604 Madinah page numbers, valid page/juz/hizb ranges, complete surah-name coverage, and exact source/license attribution.
- The reader can now import a local package through Android's document picker, persist it privately, and navigate the 604 page-number groups while offline. The last-read page is stored locally.
- Existing installed package is preserved during failed replacement. No network download or external service is required for package import.
- The importer is ready for a correctly prepared licensed package, but no full Quran data archive has been installed or bundled yet. Page groups are rendered as verse text cards, not the final 15-line page image layout. Tajweed metadata, word glosses, tafsir, translations, audio, and official page assets remain separate.
- Added package format documentation and structural tests. Current source has not yet been re-run through CI after this increment.


## CI recheck — offline Quran importer and Android XML compatibility (2026-12-04)
- The previous CI attempt reached Kotlin compilation but failed on Android-incompatible XMLConstants constants in the XLSX importer. The parser now uses the standard property URI strings while retaining DOCTYPE/external-entity protections.
- A new full CI run is triggered to validate the reader, share renderer, offline package importer, and current unit tests. No success is assumed until the run finishes.


## Licensed difficult-word meanings package — 2026-12-04
- Extended the offline Quran package format with an optional word-meanings.json dataset and checksum. Each record requires exact UTF-16 offsets, exact word substring, Arabic meaning, edition, source URL, license name, and license URL.
- The importer rejects missing/extra datasets relative to the manifest, bad checksums, unknown ayah references, invalid offsets, overlaps, and missing provenance. The reader consumes these records to highlight only explicitly marked difficult words and route tap/long-press gestures.
- No word-meaning dataset has been bundled yet; no meanings are fabricated. The feature becomes active when a rights-verified dataset is supplied in the optional package.


## Attributed translation package support — 2026-12-04
- Extended the offline package with an optional complete translation edition, publisher/translator, exact edition, source URL, license name, license URL, and SHA-256. The importer requires all 6,236 ayah translations and rejects duplicate/missing IDs.
- Share payloads now carry Quran text source and license details plus optional translation source and license links. The image renderer prints these attributions; the share chooser explicitly tells the user when no translation is installed.
- No translation edition has been imported yet. The Arabic-only share card remains the honest fallback until a licensed translation package is present.


## Current-head validation — 2026-12-04
- Triggering a new full CI pass for the latest reader, word-meaning, translation, share attribution, and offline-package changes. The earlier checkpoint's JVM tests passed, but it predates these final additions. The latest run must pass before the current code can be described as validated.


## CI correction — 2026-12-04
- The current-head CI compiled all Android production Kotlin successfully, then failed while compiling one unit test because the translation licenseUrl argument had been duplicated in the test constructor.
- Removed the duplicate argument. This was a test-source issue, not an Android production-source compilation error. A fresh full validation run is triggered below.


## Quran reader/share implementation checkpoint — 2026-12-04
- `QuranReaderScreen` is integrated into the Android navigation. It loads only an imported offline Hafs/عثماني package, remembers the last-read page, supports 604-page navigation and surah selection, and keeps the user's difficult-word color preference across restarts.
- Tapping a verified difficult-word span opens its Arabic meaning. Long-pressing that span opens the word menu (Tafsir / Read Aloud); long-pressing outside a difficult-word span opens the ayah share menu. Accessibility custom actions expose the same actions.
- The word meaning sheet now displays edition, source URL, license name, and license URL. Tafsir/read-aloud screens retain the selected word, but actual tafsir editions and recitation audio are not bundled yet and must not be presented as available.
- Six framed share-card templates have rendered previews. The exported PNG includes surah name/number and ayah number; if an attributed translation is installed it also includes the translation and edition/source/license details. Android Sharesheet now receives both the image and a text caption carrying the exact ayah and source/license attributions.
- FileProvider is configured for the share-card cache directory. Ayah text is passed through unchanged.
- Reader cards now use the active theme surface instead of a hard-coded white overlay.
- The 2026-12-04 CI run `47423392875` passed production compilation and JVM unit tests, but instrumentation failed before test execution because Emulator 37.3.10 rejected software CPU emulation on the Ubuntu 26.04 runner. Workflow now sets `ANDROID_I_WANT_MY_TCG=yes`; run `47426305605` is checking that workaround. These CI results predate the most recent UI/share updates and do not validate the current HEAD.
- The official KFGQPC Hafs font page currently lists font version 3.0 (827.3 KB) with SHA-256 `DB6329E457B912E012160EC1EAA5CF15BD2116F47EA0F466A6C8951EA5F95C29`. Official digital vector listings have separate release fingerprints; no source binary has been downloaded or bundled yet. Exact 604-page visual fidelity, word-position overlays, Tajweed metadata, and official font redistribution verification remain open.


## Latest full-validation target — 2026-12-04
- Current code head includes the Quran reader theme, surah navigation, selected-word Tafsir/Read Aloud context, source/license disclosure, six image templates, image+caption sharing, and long-ayah font fitting.
- Important limitation: the current reader displays verified imported ayahs in a navigable page grouping; it is not yet a pixel-faithful 604-page Madinah facsimile. The official page-specific assets/font package and word hit-map are still pending acquisition and license verification.
- The selected-word actions are UI-ready but the tafsir corpora and recitation audio are not bundled. The share image includes a translation only if a complete licensed translation package is imported; none is bundled by default.
- Triggering a new full CI run against this latest code now. The previous run is still validating the emulator software-CPU workaround on an older commit and does not cover the current HEAD.


## Current execution checkpoint — 2026-12-04 21:42 UTC
- The latest full run for commit `f9cc069382f8ea2db13f4013bf75248ec220dad3` completed with failure. Production Kotlin compilation and Debug APK packaging completed; JVM unit-test reports were uploaded. Android instrumentation failed before executing any test: the emulator reported `Process crashed` and the XML report contains 0 tests. Therefore this is not a test assertion failure and no current Release APK was produced.
- The failed run is `47426942683`: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47426942683
- CI workflow was adjusted to use an API 34 emulator, explicit 4 GiB memory/no-snapshot options, and upload logcat if instrumentation fails. This is a diagnostic retry configuration, not yet validated.
- XLSX importer hardening: duplicate ZIP entry names, unsafe/blank archive paths, macro-enabled content types, external worksheet relationships, and worksheet path traversal are now rejected. Added unit-test cases for traversal and external worksheet targets. These changes are source-authored and await CI execution.
- Latest source commits include workflow diagnosis, XLSX importer hardening, and new regression tests. Do not claim current-head tests or signed APK build success until a fresh run passes.
- Remaining XLSX risks: compatibility against real Excel/LibreOffice workbooks and device-level import review remain open; importer currently reads the first worksheet only.


## CI retry initiated — 2026-12-04
- Full validation is triggered for the hardened XLSX importer, regression tests, and API 34 emulator diagnostics. Review the resulting run before treating any test or APK as verified.


## Prayer adjustment input safety — 2026-12-04
- The Widget Studio no longer silently converts blank or malformed per-prayer minute offsets to zero. Each offset is parsed explicitly and constrained to -30..+30 before saving; invalid input displays a clear validation error and prevents saving.
- Added JVM regression cases for -30, 0, +30, blank, malformed, and out-of-range values. These tests await the next CI run.
- XLSX ZIP path validation was corrected to allow standard directory entries used by ordinary Office ZIP archives while continuing to reject parent-directory traversal. Real-world workbook compatibility remains unverified.


## User-requested Quran experience reference and test-build delivery — 2026-12-04
- User selected the Google Play app `com.madarsoft.quran` as the primary experience reference for the Azkar Quran section. Treat it as a UX benchmark only; do not copy its assets or branding. Target a complete Mushaf-style reading experience: page-based navigation/turning, surah and juz navigation, saved reading position, bookmarks and khatma, offline reading, recitation controls, tafsir access, and reader appearance controls. Preserve Azkar-specific difficult-word color customization, tap-to-meaning, word long-press (Tafsir / Read Aloud), ayah long-press share cards, and source/license attribution.
- Current reader is still an imported-text/page-index foundation and is not yet equivalent to the reference app or a faithful 604-page Madinah facsimile. Actual official page assets/font, Quran package, Tajweed/word metadata, tafsir editions, and recitation audio remain uninstalled/unbundled.
- CI run `47435914628` completed with failure: JVM unit tests passed, Android instrumentation step failed; Debug/Release packaging and APK uploads were skipped. Only quality reports artifact `azkar-quality-reports` (ID `15893829159`) was produced.
- Workflow commit `b5830d4469e8f499c6297683d08039436af58e56` changes delivery behavior: after JVM tests, APK build/signature verification/package/upload will still run even if emulator instrumentation fails, while the overall run remains failed. This allows a clearly labelled installable test candidate for user feedback without misrepresenting failed instrumentation as a pass. Never call such an artifact a validated release.
- Next action: trigger a fresh `[build]` run on this workflow change, inspect test/build/signature results and artifacts, then provide the Debug APK first for tablet testing. Do not uninstall the currently installed signed app; verify signing compatibility before update install.


## 2026-12-04 — واجهة الوصول واستيراد الملفات
- أظهرنا في الشاشة الرئيسية اختصارات مباشرة إلى استوديو الودجات/إعدادات الصلاة والقبلة، وقارئ المصحف، وإدارة استيراد الملفات؛ كانت هذه الوظائف موجودة خلف الإعدادات فقط ولم تكن واضحة للمستخدم.
- أصلحنا اختيار الملفات باستخدام مرشح `*/*` وقراءة الاسم الحقيقي للملف من `OpenableColumns.DISPLAY_NAME` بدل الاعتماد على `uri.lastPathSegment`، لأن مزودي الملفات قد يعيدون URI لا يحتوي اسم الملف أو MIME دقيقًا.
- التغيير في `MainActivity.kt` على commit `02a1474c90a3870e2c72c6d291a963beaaa99783`، وGitHub Actions run `47443700082` قيد التنفيذ عند التوثيق.
- حدود مهمة لم تُحل بعد: إعدادات الصلاة داخل استوديو الودجات وليست شاشة مواقيت مستقلة كاملة؛ الويدجت لا يُضاف تلقائيًا إلى الشاشة الرئيسية ويجب إضافته من مشغّل الجهاز؛ قارئ المصحف لا يعرض نصًا قبل استيراد حزمة قرآن مرخصة، والحزمة غير مرفقة حاليًا. لا تُقدّم هذه العناصر على أنها مكتملة.


## Prayer dashboard and CI emulator correction — 2026-12-05
- Added a standalone home entry and screen for prayer times and Qibla; it is no longer routed to Widget Studio.
- The dashboard reads the existing local prayer preferences, displays Arabic weekday/Gregorian/Hijri date, the six configured times, next obligatory prayer countdown, and Qibla true bearing when coordinates exist.
- Supports the existing offline calculator or explicitly entered manual timetable. Calculated times are clearly labelled estimates and require comparison with the local authority. No location permission or inferred coordinates are used.
- The setup/edit action currently opens Widget Studio's existing prayer settings section; a dedicated settings form and compass sensor UI remain open.
- Latest CI run #565 failed only because the hosted emulator could not allocate its default 7.37 GB userdata partition when only 6.94 GB was free. JVM unit tests, Debug/Release APK builds, signing verification, and artifact uploads succeeded.
- Updated the emulator pre-launch configuration to cap the AVD data partition at 2 GB. This CI fix is committed but has not yet been run.
- New standalone dashboard and navigation changes are committed but not yet compile-verified. Do not distribute a new APK until the next build confirms compilation and signing.
- Next validation: rerun CI, verify the emulator boots and instrumentation tests execute; then test the dashboard on a physical tablet with manually configured coordinates/times and exercise JSON/CSV/XLSX import with real files.

- CI validation trigger: this checkpoint commit includes `[build]` to compile the new dashboard and confirm the reduced emulator userdata partition allows instrumentation to start.


## 2026-12-05 — إصلاح مسار المحاكي والتحقق من استيراد الملفات
- فشل تشغيل المحاكي في Run #574 ليس بسبب مساحة القسم فقط: سجل التشغيل أثبت أن سكربت ما قبل التشغيل لم يجد ملف AVD لأن ANDROID_AVD_HOME لم يكن مضبوطًا في ذلك السياق، ففشل test -f ولم يُطبّق إعداد 2GB. بعد ذلك حاول المحاكي إنشاء قسم بيانات افتراضي بحجم 7.37GB بينما المتاح 6.94GB.
- تم إصلاح السكربت ليحل مسار AVD من ANDROID_AVD_HOME أو من $HOME/.android/avd، ويتحقق من تطبيق disk.dataPartition.size=2G قبل تشغيل المحاكي. لم يتم التحقق من هذا الإصلاح بعد؛ يحتاج Run جديدًا.
- تم تحسين استيراد الملفات: رفض الملف الفارغ، ورسالة صريحة لملفات Excel القديمة .xls غير المدعومة، وقبول XLSX/CSV/JSON فقط مع رسالة واضحة للصيغ الأخرى. الحد الحالي 10MB، وحزمة JSON الناتجة تخضع أيضًا لحد التحقق الداخلي 5MB.
- لم يتم اختبار الاستيراد على ملف فعلي من جهاز المستخدم بعد. XLSX يقرأ ورقة العمل الأولى فقط، ويجب التحقق من عناوين الأعمدة/البيانات قبل اعتماد أي محتوى.
- التغييرات البرمجية في هذا checkpoint: workflow commit 2d0429bdde3f68f5400502689ecf4fe75d3595fe، واستيراد الملفات commit 7047fca4a4218a851bbf53726ee3ec725ce86a7d. البناء والاختبارات لم تُشغّل بعد على هذين التعديلين.


## CI validation checkpoint — 2026-12-05
- Trigger a fresh Android CI run for the corrected AVD config path and stricter import-format validation. This run is a verification attempt, not a release approval.


## Encyclopedia source intake — 2026-12-05
- Retrieved the user's Dropbox file `azkar_encyclopedia.json` and preserved the exact original JSON at `docs/content/source/azkar_encyclopedia.source.v1.json`.
- Structural inspection: declared 235 and actual 235 records across 8 sections; every record has non-empty text/count/benefit/source; no exact duplicate text within an individual section. Repeated texts across different sections/placements are retained as potentially intentional.
- The source defines 9 subgroups in Daily Awrad and 4 in Hijab Verses; the other six sections have `group: null` in the source. Do not invent missing subgroup assignments.
- Full intake report: `docs/content/ENCYCLOPEDIA_IMPORT_REVIEW.md`.
- Taxonomy map: `docs/content/ENCYCLOPEDIA_TAXONOMY_MAP.v1.json`; it records all 8 section IDs, the 9 + 4 source-defined subgroups, and the 5 previously specified Raqyah subgroups mapped by the user's existing item-ID ranges. No subgroup guesses are added to other sections.
- Converted the 235 source items into `androidApp/src/main/assets/content/azkar-encyclopedia-draft.v1.json` as a separate DRAFT package. Added `AzkarEncyclopediaJsonImporter` so the original Dropbox JSON format is accepted both through the Android file picker and the paste flow; validation checks all 8 known sections, declared totals, required item fields, and duplicate IDs. Re-importing the same source uses the same immutable batch ID, so it will not create a duplicate draft. The app model and strict codec now preserve section/subgroup IDs and titles, source item IDs, and exact repetition wording. Home filters show all eight sections; the content-management store stages the draft without replacing any approved package. Existing seed batch remains separate.
- Count parsing is explicitly provisional: 160 fixed, 40 selectable alternatives, 35 complex/open/ambiguous cases requiring review. The mapped taxonomy has 18 subgroups total: 5 Raqyah groups from the user's prior taxonomy, 9 Daily Awrad groups, and 4 Hijab groups. Exact source count wording remains on each placement; unresolved values use a clearly labelled personal counter default of 1.
- Added codec and importer tests that compare conversion of the preserved original source against the bundled DRAFT package, including all 235 records, taxonomy, source repetition wording, count options/order, and legacy seed compatibility. Added instrumentation coverage that approval is rejected if even one record is not `VERIFIED`; existing approval fixtures now explicitly mark records verified.
- Approval and rollback now signal the parent screen to reload the active content package immediately, so the home screen reflects the newly approved/restored version without requiring an app restart.
- Added subgroup-level filters for all 18 subgroups, direct subgroup selection for batch sharing/export, and subgroup labels in exports. The home screen displays only the encyclopedia draft when no approved package exists (the older seed remains staged separately) to avoid showing the same morning/evening records twice.
- The 235 items remain `USER_SUBMITTED_UNVERIFIED`; the app integration is not religious approval. A safety guard blocks package approval unless every record is explicitly `VERIFIED`. A record-by-record review dialog now shows the exact text, source, virtue, section/subgroup, and repetition; checking records creates a new immutable draft revision that changes only editorial status, then requires a fresh review/diff before approval. Qur'anic text, hadith wording, benefits, and citations still require independent review.
- CI emulator failure root cause: the prior workflow passed a multi-line block to `pre-emulator-launch-script`, but `reactivecircus/android-emulator-runner` expects a script path. Added `scripts/configure-android-avd.sh`, passed its path, set its Git file mode to executable (`100755`), configured a 2G userdata partition and 2048M RAM, and selected SwiftShader software graphics. Runs #617, #635, and #656 have passed JVM unit tests and are still in Android instrumentation. Run #658 is testing the latest Prayer Dashboard optimization; its JVM unit-test step passed and Android instrumentation is in progress. APK build/signature/artifact steps have not yet completed in these runs. Added a 25-minute timeout and plain/stacktrace Gradle output to the build step so a stalled build cannot remain unbounded and the next run exposes useful diagnostics.
- Next: complete Android instrumentation and Debug/signed Release build, verify signature/artifacts/checksums, then continue fixing any failures. Separately, conduct source-by-source Qur'anic and hadith review; no submitted item may be considered religiously verified solely because it passed structural tests.


## User device acceptance feedback — 2026-12-05 (release blockers)
- User reports the launcher icon remains the old one; the selected bilingual Arabic/English image from Google Drive (file ID `1etRbqG3IFllQd7PW4q8LuzUkJuEElLk3`) has not been integrated because its bytes are not available in the repository. Do not substitute another icon; obtain the original image attachment.
- User reports the home layout gives secondary controls most of the screen and leaves the adhkar reading area too small. Source inspection confirms the home column stacks greeting, four large navigation buttons, filters, selection/export rows, Focus Mode button, then the LazyColumn. A reading-first redesign is required.
- User reports group management is missing. Source inspection confirms the current custom-group picker has delete but lacks rename/reorder and item ordering/membership management. Selection currently uses checkboxes and a select-current-group action; tap-to-select and explicit select-all/clear-all are missing.
- User reports settings are inadequate. Source inspection confirms the current settings UI is a single dense AlertDialog, not categorized settings screens with the promised appearance, reading, accessibility, widget, prayer, and data controls.
- User reports analytics is inadequate. Current statistics are an AlertDialog with totals and simple progress bars; no daily plan builder, tomorrow plan, reusable templates, Quran range plan items, or planned-vs-completed dashboard exists.
- User reports prayer setup and automatic timings/location are not working. Current calculator supports offline methods but PrayerDashboardScreen relies on manually configured coordinates; opt-in Android location resolution is not implemented and local timetable cross-check is open.
- User reports no launcher widget is visible. Glance widget source/configuration exists, but launcher discovery, add flow, multi-instance behavior, and physical tablet validation remain unproven. Treat as unavailable until verified on device.
- User reports freezes and unexpected app exits. This is the highest-priority release blocker; no root cause is confirmed yet. Do not assume it is resolved by successful APK packaging.
- Created detailed acceptance gates in `docs/USER_ACCEPTANCE_REWORK_2026-12-05.md` and updated `ROADMAP.md` to mark these gaps explicitly.
- CI run #661 attempt 2 completed with overall failure: JVM unit tests passed; Android instrumentation failed; Debug and signed Release APK packaging, signature/metadata verification, checksums, and artifact uploads succeeded. This is not a green CI run and does not prove physical-device stability.


# Icon and theme follow-up — 2026-12-05 03:34 UTC

- The newly supplied Dropbox link was resolved through the connected Dropbox account. It points to a public PNG named `file_00000000d218820aac6fbf79fcfcc029.png`, size 1,794,122 bytes, Dropbox file ID `id:3q6G_lvfCUwAAAAAAAABMw`, with view access and downloads enabled.
- Dropbox preview metadata was returned. The connector preview provides a thumbnail URL but not the original PNG bytes; its temporary download URL is single-use and the available runtime download path rejected it before retrieving bytes. Therefore the original artwork has **not yet been added** to Android resources and the launcher icon must not be reported as changed. The exact user-selected bilingual artwork remains the only approved icon.
- Theme code review confirms `ThemeId` declares all 16 identifiers, while the main screen still contains a four-palette legacy list. The settings repository persists the selected ID, but non-legacy themes do not yet have complete palettes or a gallery. This is not a delivered 16-theme implementation.
- Next implementation gate: obtain the exact PNG bytes (attach the image directly in chat or upload it as a conversation attachment), then build the 16 paired Light/Dark palette definitions and a real gallery/customization screen, persist user overrides, and validate contrast before triggering a release build.


# Original icon recovered from prior conversation — 2026-12-05 06:40 UTC

- The user clarified that the selected icon was already present in prior ChatGPT conversation “محادثه 9”. A Library search located the exact original native image file: `Ornate Emerald Azkar App Icon.png`, file ID `file_00000000d218820aac6fbf79fcfcc029`, PNG, 1,794,122 bytes.
- The file was materialized from the user's Library into the working container and visually inspected. It is the approved bilingual icon: Arabic `أذكار` and English `Azkar`, emerald/gold Islamic arch, crescent, mosque silhouette, and open-book motif. This supersedes the earlier assumption that the icon bytes were unavailable.
- The source image is now available for implementation. It has **not yet** been committed into the GitHub repository or wired into Android launcher resources; do not report the launcher icon as updated until that is done and a new APK is verified.


# Launcher icon implementation attempt — 2026-12-05 06:45 UTC

- Recovered the exact approved original icon from the Library and visually verified it. The materialized file is available in the working container; the canonical Library asset is the PNG named `Ornate Emerald Azkar App Icon.png` (1,794,122 bytes).
- Added `scripts/prepare-launcher-icon.py` to fetch the exact Dropbox PNG, validate its PNG signature, preserve the original in `brand/icon/azkar-launcher-original.png`, and generate legacy density and Android adaptive launcher resources.
- Added launcher icon references to `AndroidManifest.xml` and updated the workflow to run the asset generator and commit generated binary resources to `main` before testing/building. This requires the hosted runner to retrieve the shared Dropbox file successfully.
- This is an implementation path committed to source, **not yet a verified launcher update**. The next build workflow must prove download, resource generation, compilation, APK signature verification, and artifact upload.


# CI checkpoint — 2026-12-05 04:57 UTC

- Latest workflow run: #677, run ID `47479807059`, source commit `59382ac4b718fbc065401f6cc0620e7e09db67d8`.
- Approved bilingual emerald/gold launcher icon: download from the user's supplied Dropbox share, PNG validation, original asset commit, adaptive/legacy resource generation, and manifest wiring all completed successfully before the build.
- JVM unit tests: **passed**.
- Android instrumentation: **failed before tests could execute**. The Android 34 x86_64 AVD was created, but the emulator did not finish booting within the configured 600-second timeout on a Linux hosted runner without hardware acceleration. This is an emulator infrastructure/boot failure, not an assertion failure from the app's instrumentation tests.
- Debug APK build: **passed**. Signed Release APK build: **passed**. APK signature and package/version metadata verification: **passed**. Versioned APKs, checksums, and quality reports were uploaded.
- Artifacts for this exact source commit: `azkar-debug-apk` ID `15916451117`; `azkar-release-apk` ID `15915374908`; `azkar-build-checksums` ID `15916570817`; `azkar-quality-reports` ID `15915896878`. They expire 2026-12-19.
- Overall workflow conclusion remains **failure** because instrumentation did not run to completion. Do not describe CI as green or claim device stability from APK packaging.
- Run page: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47479807059
- Next validation: improve the emulator boot strategy or move instrumentation to a runner with supported acceleration; independently install and test the signed APK on the user's tablet. Continue Theme Studio implementation separately; 16 palette IDs are not equivalent to a finished gallery/customization experience.


# UI correction sprint — 2026-12-05 05:00 UTC

The user's direct tablet feedback is now treated as the controlling acceptance report. The earlier source-presence check was not a usability pass.

## Changes committed after workflow #677

- `dc7c1f6`: fixed the Android launcher manifest. The current `AndroidManifest.xml` previously had **no** `android:icon` or `android:roundIcon` attributes, which explains why the generated artwork resources were not actually selected by Android. It now points to `@mipmap/ic_launcher` and `@mipmap/ic_launcher_round`. The exact approved bilingual artwork recovered from Dropbox is in `brand/icon/azkar-launcher-original.png` and generated density resources are present. Still needs a fresh signed APK install to verify the icon on the tablet. The earlier Google Drive asset ID recorded in acceptance notes is `1etRbqG3IFllQd7PW4q8LuzUkJuEElLk3`; direct Drive retrieval is unavailable through the currently connected tools, so do not claim byte-for-byte comparison against that Drive file.
- `1818c86`: removed the oversized greeting and two rows of large navigation buttons from the home screen; replaced them with compact navigation links to reclaim vertical space for the adhkar list.
- `ee3f570`: added tap-on-card selection and explicit select-all / clear-current-filter actions.
- `7950bbc`, `f3aa60f`, `8c22342`: added a persistent custom-group ordering contract, stopped alphabetically sorting groups on every save, and added a repository ordering test.
- `f5b027c`: added group rename and up/down ordering controls to the group picker; save updates the existing group ID rather than creating a duplicate.
- `69f95d9`: added UI controls to reorder/remove members in an existing custom group. Adding brand-new members during editing still needs a proper searchable membership picker and is not yet accepted as complete.
- `73fb5d4`: replaced the generic Android simple-list initial layout in the Glance widget provider with the Glance loading layout. The widget still requires fresh APK build and physical launcher verification.

## Still not implemented / not verified

- The dashboard remains an AlertDialog; daily plan creation, tomorrow planning, Quran range targets, reminders, and planned-vs-completed charts are not implemented.
- Settings remain a dense dialog; a categorized settings hub, full theme gallery/custom colors, font family, layout density and reset controls remain outstanding.
- Automatic location permission/resolution and automatic local prayer times remain outstanding; current prayer configuration is manual/calculated from manually entered coordinates.
- Crash/freezing reports have not been reproduced or fixed. No physical 30-minute stability run has passed.
- Widget source/receiver/provider exist, but visibility, adding, resizing, updates, and multiple instances are not yet verified on the tablet.
- Emulator boot failed in workflow #677 before instrumentation tests could run. The above commits require a new build and test run before distribution.


# User feedback implementation pass — 2026-12-05 05:10 UTC

## Additional source changes now on main

- `f0f60d1`: the existing custom-group editor now includes membership toggles for adding/removing adhkar as well as ordering controls. The full list is scrollable; a searchable picker is still a usability improvement to make.
- `f71f1c9`: changed the 16-theme selector from a horizontal strip to a scrollable two-column gallery. Each tile previews the light and dark accent colors. Manual custom color editing and font-family controls are not implemented yet.
- `e8a9af6`, `fca757c`, `f79c292`: added a persistent daily plan dashboard in place of the statistics popup. It supports today's plan and tomorrow's independent plan, copying today's tasks to tomorrow, morning/evening adhkar, adhkar collections, free dhikr, Quran surah/juz/hizb/page-range task labels, per-task completion, plan percentage, and a seven-day planned-completion chart. Quran ranges are user-entered labels; this does not claim verified Quran page mapping or bundled Quran data. Reminders and partial numeric progress are not implemented.
- `442cc6b`, `ac7a7f0`: declared coarse/fine Android location permissions and added an opt-in device-location action in prayer setup. It requests permission, obtains a device location, fills coordinates, switches to calculated timings, and asks the user to save. Local timetable accuracy still needs comparison with trusted Egyptian schedules.
- `40511fd`: moved decoding/staging of the bundled adhkar JSON packages off the Compose main thread to reduce startup blocking risk. This is a mitigation, not proof that all freezes/crashes are fixed.
- `27df152`: made the long settings dialog vertically scrollable so its existing controls are no longer clipped. A proper categorized settings hub and full personalization remain incomplete.

## Current limits / honest acceptance state

- The approved bilingual icon is now actually referenced by the launcher manifest; the exact icon still needs to be verified after installing a newly built signed APK on the tablet.
- Home layout is more compact, but tablet visual acceptance remains pending.
- Group name, group order, member order, membership add/remove, tap selection, select all and clear-current-filter are implemented in source; persistence and interaction still require tests.
- Daily plan is a first functional version, not the full requested planner: no reminder scheduling, no automatic Quran package/page-map validation, and completion is task-level.
- Prayer location is now permission-gated and opt-in; verify grant/denial and actual local times on-device.
- Widget receiver/provider and Glance loading layout exist, but actual widget discovery, pinning, resize, update and multiple instances still need physical verification.
- Crash/freezing reports are not yet reproduced; moving JSON parsing off the main thread only addresses one identified startup risk.
- Do not distribute any APK until the newest source commit passes build/signature verification and the target tablet is checked.


- `c7f5d5d`: selected adhkar cards now receive a visible accent outline while selection mode is used, so tap-to-select has visual feedback.
- Latest validation trigger: commit `b7ca53e` queued workflow #698 before the final selection-outline refinement. A final build is triggered after this refinement; no APK from these latest changes is approved until its build and signature checks pass.

- `cf112a9`: the clear-selection action now clears the entire selection across all filters, not only the visible category.


# Home reading-space refinement — 2026-12-05 05:16 UTC

- `48fb003`: compacted the dhikr card's outer padding and vertical gaps, increased the Arabic body text slightly, and moved virtue/source/repetition notes behind an explicit expand/collapse control. The reading text and counter remain immediately available; secondary reference details are still accessible on demand.
- `dbeb2ec`: reduced the focus-session action from a full-width outlined button to a compact text action, reclaiming another vertical band for the adhkar list.
- The list's inter-card spacing is reduced and the home title is smaller. This is source-level work only; tablet visual acceptance and CI compilation are still pending.
- Acceptance check after installing a fresh APK: verify Arabic text wrapping and readability at the user's display/font scale, card height with long adhkar, counter tap targets, and the number of visible adhkar without scrolling.


# Settings redesign — 2026-12-05

- `f38da79`: redesigned the settings dialog into three focused sections: General, Groups, and Individual Dhikr.
- General groups app tools, default repetition count, focus screen behavior, and completion behavior into distinct visual cards.
- Group repetition settings remain available under their own section.
- Individual dhikr repetition is now search-first and displays at most 60 matching results instead of eagerly composing the entire encyclopedia inside the settings dialog. This also reduces the risk of UI stalls when the content library is large.
- The dialog preserves the existing callbacks and persistence paths. Build validation and visual verification on the tablet are pending.


# Reading-first home and swipe navigation — 2026-12-05

- `b13e604`: moved section navigation, subcategory filters, favorites, selection, group management, statistics, appearance, settings, prayer/widgets, Quran, content management, trash, and focus-session entry into a vertically scrollable Material 3 modal navigation drawer. The drawer opens from the hamburger and supports edge-swipe gestures.
- The home reading screen now shows a compact title/count row, the necessary unapproved-content notice, optional selection controls only while selection mode is active, and the adhkar list. Removed the stacked navigation links, inline category/subcategory chip rows, smart-suggestion panel, focus CTA, bottom navigation bar, and build footer from the reading surface.
- Tap-to-select is now gated behind explicit selection mode, so ordinary card interaction is reserved for reading and counting. Selection, select-all, clear, save group, export, and share remain available from the drawer while selection mode is active.
- `edf3e6d`: added a direct appearance/theme/font shortcut within General settings and corrected the per-item reset inheritance to use the category target or the current global default, rather than the item's bundled initial count.
- This is source-level implementation. The latest drawer and settings changes still require CI compilation, APK signature verification, and visual/gesture testing on the Android tablet. Existing settings sections remain General, Groups, and Individual Dhikr; appearance controls are provided by the linked Appearance Studio. Do not claim that every device-specific option or prayer/widget behavior has been physically validated.

- `5583bb7`: split prayer-times navigation from widget setup in the drawer so both destinations are directly accessible.

- Additional hardening: obsolete bootstrap-signing and ZIP-extraction workflows removed; Android build workflow reduced to read-only permissions and no longer downloads or commits generated launcher artwork. Build outputs are ignored by Git.
- Custom-group persistence serialization consolidated into one helper; duplicate stored group IDs are rejected without clearing preferences.


## Current-HEAD validation — 2026-12-05
- Run `47488459882` targets `ece61ff76a1b4772039bfc820b428aa158ae865f` and is in progress.
- The workflow now compiles Android instrumentation sources before starting the emulator. The current run must still complete JVM tests, instrumentation compilation, emulator tests, lint, Debug/Release packaging, and signature verification.
- No APK from an earlier commit should be described as the current audited build.
