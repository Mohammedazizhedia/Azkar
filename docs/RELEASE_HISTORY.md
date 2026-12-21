## 0.3.0-dev — Build 15 candidate (2026-12-21; not yet a release)

- Main source commit: `1f4a7b9ffc0762ac784622385c2c74f556af45e6` (PR #209 integration and PR #210 duplicate-handler cleanup).
- Build 15 APK-only workflow [#50813271412](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50813271412) completed successfully.
- Artifact: `azkar-build15-debug-apk`, ID `17442938905`.
- APK: `Azkar_v0.3.0-dev_build15_debug.apk`.
- Application ID: `ai.bfb.azkar.debug`; version name `0.3.0-dev`; build number `15`.
- Signing certificate SHA-256: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- APK SHA-256: `d4697d41fe7ba32dea37f57e82268da792ab4ad26e11493f5b6c15f8eb1a5aa6`.
- Build verification passed for compilation, package/version/build identity and signature. No tests, emulator or physical-device validation ran. Device acceptance is pending; this is a build candidate, not a release claim.

---

## 0.3.0-dev — Build 14 candidate (2026-12-21; not yet a release)

- Main commit: `c4743af4e0b1d1f7303d64a0c1f0ad66c236c930`; repair PR #206 merged.
- Build 14 APK-only workflow #50810190902 succeeded. Package ID `ai.bfb.azkar.debug`, version code 14, version name `0.3.0-dev-debug`, and the existing stable Debug signing certificate were verified before upload. Artifact ID `17442310639`; APK SHA-256 `72eed2d68283d8e2a6e97fff1d48e935fac4c16762885ec5b9e56169556d11e0`.
- No automated tests or emulator tasks are run. Device acceptance is pending; this entry is a build candidate, not a release claim.

---

## 2026-12-15 — User acceptance repair (not a release)

- Commit `dc50a3799225293f2ed50d3957259cce61ab091f` fixes Daily Plan task-list state invalidation by keying rendered tasks on both selected date and plan reload token.
- Exact-head Actions run #3097 is pending; no APK or release is claimed from this repair commit.
- Quran audit found tafsir/tajweed categories were not installable and the default signed catalog path is absent. Frame implementation rejected by user; replacement and device acceptance pending.
- No merge; `main` unchanged; VERSION/BUILD_NUMBER unchanged.

---

## 2026-12-14 — Daily Plan migration coordinator verification (not a release)

- Source head `522ca16e525ed1a237f4c8dbec8e3738cde69ed7`; exact-head Actions [#49374103802](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49374103802) **SUCCESS**.
- Verified migration staging/readback fingerprints, journal VERIFIED state, duplicate Quran-page rejection, Kotlin/tests/Android test compilation/Lint, stable Debug signing certificate, and Quran/QVP/Tanzil source checks.
- Debug APK job skipped; no APK or Release artifact. No V1 mutation, V2 live switch, device acceptance, or merge. Version remains 0.3.0-dev; build number remains 10.
- Next: read-only V2 projection bridge and recurrence/progress parity tests. This is a source-validation milestone, not a release.

---

# Release History

## 0.2.0-dev (build 5) — 2026-12-04
- Current development metadata is build 5.
- Counter progress protection and persisted global repetition default committed in `e47bfe05931a6f8d0e534e679313c58d6f5f3fbf`.
- Added counter/repetition inheritance domain rules and JUnit tests; tests are not yet executed.
- Added sample category/item override behavior and manual-only build workflow.
- Earlier build #9 success is historical evidence for commit `2385bbe3b8b5361cef79218bdcf324c9e8bece49`, not validation of current HEAD.
- Product version remains 0.2.0-dev; build number remains 5.

## 2026-12-04 — content intake milestone (not a release)
- Added the first adhkar batch manifest: 24 morning and 22 evening placements.
- Full structured transcription, content verification, app integration, and runtime validation remain pending.
- No APK was produced for this milestone.

## 2026-12-04 — content lifecycle/domain foundation (not a release)
- Added JSON Schema v1 for versioned content packages and canonical dhikr/collection placements.
- Added policy for revision history, diff classification, editorial review, rollback, and preservation of user-owned data.
- Added typed Kotlin content models and JUnit model tests.
- Runtime serialization, repository persistence, import preview/diff/approval, rollback, and UI integration remain pending.
- No build or tests were run; version and build number unchanged.

## 2026-12-04 — local content repository milestone (not a release)
- Added schema-v1 JSON codec and atomic local package storage.
- Added staged revision storage, explicit draft-to-review transition, stable-ID diff preview, review-fingerprint approval, retained approved snapshots, and rollback.
- Added pure domain diff tests; tests were authored but not executed.
- Compose UI integration, full JSON Schema validation, and codec/store test coverage remain pending.
- No build was run; version/build unchanged.


## 2026-12-04 — batch-1 home-screen connection (not a release)
- Bundled the first-batch JSON asset and connected morning/evening home cards to the 46 placements.
- Added DRAFT preview warning and first-launch local staging; approved local content takes precedence.
- This is an unbuilt development change, not a release. No APK/build/test result is claimed; version/build remain 0.2.0-dev / 5.


## 2026-12-06 — Development source checkpoint (not a release)
- App version: 0.3.0-dev.
- Last recorded app build number: 7. No build-number increment for this source-only maintenance batch.
- UX source work: status-bar insets, temporary hidden-adhkar restoration on Home, home-card opacity binding, daily-plan row navigation, target-aware percentage, and local-midnight date refresh.
- No APK is declared or delivered by this checkpoint. The user explicitly requested no builds; Actions #1295 predates that instruction and is not a release.

## 2026-12-06 — Source-only Home Studio implementation checkpoint (not a release)
- Added image focal-point controls and consistent crop alignment in preview/live Home; protective overlay is enforced at 25–85%.
- Connected the five icon artwork treatments across main Home dashboard icon placements.
- Expanded per-card appearance overrides to include text and icon scale, with global fallback and per-card reset.
- Completed Home-only theme rendering, typography controls/preview, and Apply/Cancel draft behavior.
- Added source-level tests but did not run them. No build, APK, CI, or device acceptance.
- App version remains 0.3.0-dev; build number remains 7.


## 2026-12-06 — 0.3.0-dev build 10 (Debug evaluation)
- CI run #1325 succeeded for source commit `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`.
- 151 JVM tests passed; instrumentation source compile passed; emulator execution skipped in fast push run; lint 0 errors / 33 warnings.
- APK: `Azkar_v0.3.0-dev_build10_debug.apk`; package ZIP: `Azkar_v0.3.0-dev_build10_debug.zip`.
- This is not a production release; Debug certificate differs from build 8 and requires stable signing-key planning before update continuity can be promised.


## 2026-12-15 — Verification checkpoint
- CI #3051 failed Kotlin compilation because the live achievement bridge exposed internal parameter types. Visibility repair is pending exact-head CI. No APK or release artifact was produced; no version/build-number change.


## 2026-12-15 — CI #3052
- Kotlin production compile and Quran package validation completed; Android instrumentation-test compilation failed on duplicate imports in `DailyPlanAchievementRepositoryTest`. No APK was produced. Repair is pending verification; version/build number unchanged.


## 2026-12-15 — Grouped Dhikr achievement scoring
- Grouped task closure scoring now uses unique canonical member items and per-content repetition targets rather than a synthetic target of 1000. Unequal-target fixture expects 4/7. CI pending; no APK, release, or version/build-number change.



## 2026-12-15 — Date-scoped achievement integrity (not a release)

- Exact-head CI [#3057](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49513531399) passed on `e393eff99f977cf7256265e8f3a22481d5010a2c`; Kotlin/unit tests, Android test-source compilation, Lint, Quran source validation and stable Debug-keystore verification succeeded.
- APK job skipped; no APK or Release artifact. Newly authored grouped-scoring regression tests are awaiting a new exact-head run.
- Version remains 0.3.0-dev; build number remains 10. No V2 activation or merge.


## 2026-12-15 — Month calendar foundation (not a release)
- Added core-domain calendar projection and JVM tests for Gregorian/Hijri date labels and strict historical/today/future evidence boundaries.
- Exact-head CI pending. No APK, Release artifact, device acceptance, version/build-number change, V2 activation or merge.


## 2026-12-15 — Calendar source adapter (not a release)
- Added a date-source adapter for immutable historical closures, explicit current-day live facts, and V1 future schedule counts. V2 rule storage remains excluded.
- Calendar metric naming aligned to recorded-item counts.
- Exact-head CI pending. No APK/Release artifact, device acceptance, version/build-number change, V2 activation or merge.


## 2026-12-15 — Calendar adapter source tests (not a release)
- Added Android instrumentation tests for closure precedence, unavailable history, current/future provider routing, and corrupt-archive preservation.
- CI pending. No APK/Release artifact, device acceptance, version/build-number change, V2 activation or merge.


## 2026-12-15 — CI #3061 (verification only, not a release)
- Exact-head CI [#3061](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49548801007) passed on `75380e4d9e4cb49814b10c1c94786fc8a3ab2690`.
- Stable Debug-keystore verification, Kotlin/unit tests, Android instrumentation-test compilation, Kotlin production compilation and Lint succeeded; Quran offline source package validation also succeeded.
- APK job skipped. No APK/Release artifact, version/build-number change, V2 activation or merge.

## 2026-12-15 — Concrete V1 calendar providers (not a release)
- Added the read-only live-today and future-planned V1 provider bridge. New commit awaits exact-head CI and dedicated integration tests.
- No APK/Release artifact, device acceptance, version/build-number change, V2 activation or merge.


## 2026-12-15 — Calendar dashboard integration (not a release)
- Provider commit `b8d83d73b73c4787d14638998dd49151796fc23b` passed exact-head CI [49553884307](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49553884307); APK job skipped.
- Month calendar UI, future-count correction, focused tests, and active-session progress bridge are in subsequent commits. Exact-head CI for `fc24d500981809de35585928b390d4c1dd6a926d` is pending as run [49564849951](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49564849951).
- No APK/Release artifact, device acceptance, version/build change, V2 activation or merge.


## 2026-12-15 — دمج الإطار الزخرفي في قارئ المصحف

- أُضيف `QuranOrnamentalFrame.kt` كطبقة Compose مستقلة ترسم الإطار والزخارف هندسيًا، دون تعديل صورة صفحة المصحف أو نصها.
- دُمجت الطبقة حول صفحات المدينة المثبتة مع إزاحة مساحة الصفحة للداخل لحماية النص من التغطية.
- أُضيفت أربعة طرز (أندلسي، عثماني، مملوكي، مشربية) وخمس لوحات ألوان (زمردي/ذهبي، ذهبي، فيروزي، أزرق ملكي، عنابي).
- أُضيف التحكم في إظهار الإطار، والسُمك، وكثافة الزخارف، مع معاينة مؤقتة وتطبيق/إلغاء وحفظ محلي للإعدادات.
- ملفات التنفيذ: `androidApp/src/main/java/ai/bfb/azkar/QuranOrnamentalFrame.kt` و`QuranReaderScreen.kt`.
- commit التنفيذ: `046b2c81dfbc24bbc7e11030de0f0a6afd8c4602`.
- الحالة: الدمج البرمجي الأولي تم؛ التحقق الدقيق على CI وفحص العرض على الجهاز لم يكتمل بعد. لا APK ولا دمج PR ولا تغيير لـ`main` في هذه الدفعة.


## 2026-12-15 — استكمال زخارف أرقام الآيات والتحكم في الشفافية

- أُضيفت ميدالية زخرفية لرقم الآية في عرض بطاقات الآيات النصي، باستخدام نفس طراز الإطار ولوحة ألوانه وشفافيته.
- أُضيف تحكم الشفافية من 20% إلى 100% وحفظه محليًا مع بقية إعدادات الإطار.
- أرقام الآيات داخل صفحات مصحف المدينة المصوّرة تظل جزءًا من الصفحة الأصلية المعتمدة؛ لم نغطّها أو نعدّلها أو نولّد بديلًا لها.
- فحوص المصدر البنيوية أكدت وجود ربط الإطار، إعدادات الحفظ، معاينة التطبيق/الإلغاء، وميدالية الآية. لم يتوفر تشغيل CI أو بناء Android في هذه الجلسة؛ قبول العرض على الجهاز ما زال مطلوبًا.
- آخر كود قارئ: `5f2f66518aac8fdb3aac6925687b1911f0782194`؛ ملف الرسم: `18a2be6455b3758d6ab70146328be948523bf2c2`.
- لا APK، لا دمج PR، ولا تعديل لـ`main`.


## 2026-12-15 — إغلاق دفعة إصلاحات واجهة قارئ المصحف

- الوضع الافتراضي عند فتح القارئ أصبح وضع القراءة المركّزة، وتُرسل حالة immersive إلى التطبيق لإخفاء شريط التنقل السفلي الخاص بالتطبيق أثناء القراءة.
- اختُصر الرأس إلى شريط أدوات صغير يعرض رقم الصفحة، مع السابق/التالي وقائمة أدوات. يمكن إخفاء الشريط وإظهاره بالنقر على المساحة الفارغة في صفحة المصحف.
- مساحة صفحة المصحف أصبحت تأخذ المساحة المتبقية من الشاشة؛ أزيل الحشو السفلي القديم 112dp الذي كان يترك فراغًا كبيرًا ويحجز مساحة شريط التنقل رغم إخفائه.
- تقليب الصفحات موصول بواجهة QVP الأصلية عبر `onSwipe`. توثيق QVP 0.11.0 يحدد الإشارة +1 للصفحة التالية في ترتيب المصحف و-1 للسابقة؛ المحرك يحدد اتجاه السحب الفيزيائي بنفسه. أضيفت أيضًا أزرار السابق/التالي كبديل.
- أضيفت واجهة مظهر القراءة للتحكم في حجم الخط وتباعد السطور وحفظهما محليًا. هذه الخيارات تخص عرض الآيات النصي ولوحة الدراسة؛ صفحة المدينة المصوّرة تحتفظ بخطها وأبعادها الأصلية.
- ألوان الكلمات الصعبة أصبحت قابلة للفتح حتى قبل تثبيت حزمة المعاني، مع توضيح أن التمييز الفعلي يحتاج حزمة موثقة. التفسير والتلاوة يعرضان حالة عدم التثبيت صراحة ولا يعرضان محتوى مختلقًا.
- رُبطت زخارف الإطار وميداليات أرقام الآيات بلون الإطار وشفافيته.
- فحوص المصدر البنيوية لهذه الدفعة: موجودة (callbacks السحب/النقر، أزرار الصفحة، إخفاء الشريط، تفضيلات الخط، وقائمة الأدوات). فحص CI على أحدث رأس بعد الدفعة لم يُحسم بعد.
- ما زال مطلوبًا قبل إغلاق العيوب بالكامل: توفير حزمة معاني كلمات عربية موثقة ومرخصة، حزم تفسير وتلاوة ذات حقوق توزيع مثبتة، ثم اختبار فعلي على الهاتف والتابلت للتحقق من المساحات والسحب في الاتجاهين.
- لا APK في هذه الدفعة، ولا دمج PR، ولا تعديل لـ`main`.
