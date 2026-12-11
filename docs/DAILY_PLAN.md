# خطة اليوم — المحرك الذكي للخطة اليومية والمحاسبة

**المشروع:** Azkar  
**اسم المبادرة:** خطة اليوم (Daily Plan & Smart Self-Accountability)  
**تاريخ الإنشاء:** 2026-12-09  
**الحالة الحالية:** نواة Daily Plan والتقويم الهجري والتنقل الموحد مدمجة في main؛ ما زالت بوابات التذكيرات والقبول على الأجهزة وبعض أدوات الإدارة مفتوحة.

## الحالة الحالية المعتمدة — 2026-12-11

هذه الفقرة هي ملخص التنفيذ الحالي. الملاحظات المؤرخة بعد هذا القسم تسجل تاريخ الفروع والدفعات السابقة، ولا تعني أن PR #43 أو PR #73 ما زال هو المسار النشط.

- PR #73 و#89 مدمجان في `main`، وكذلك توحيد جلسة الأذكار والتنقل عبر PR #78.
- `DailyPlanDashboardScreen` و`DailyPlanStore` والتقويم الهجري ومفاتيح الربط الأساسية موجودة في المصدر الحالي.
- تحسين فهارس مهام الأذكار لتقليل العمل المتكرر موجود في PR #122؛ رأسه السابق اجتاز CI، لكن أحدث تعديل API لمنع تصفير ترتيب المجموعات ينتظر إعادة CI.
- فساد خطة اليوم أصبح يفشل بأمان: رسالة خطأ قابلة للاسترداد، تصدير للبيانات الخام، منع الحفظ، وإعادة ضبط مشروطة بتطابق النسخة الاحتياطية. اختبارات instrumentation مكتوبة لكنها لا تُنفذ في CI الحالي؛ issue #11 مفتوح للتنفيذ والتحقق.
- المناسبات الهجرية تعرض الأذكار المرتبطة بها في الشاشة الجديدة في PR #122، لكن الأتمتة الكاملة لإضافة المهام للمستقبل/الخطة اليومية لا تُعد مكتملة بعد.
- المتبقي: قواعد التذكير والتسليم على الأجهزة، تدوير Tomorrow إلى Today، اختيار مجموعات/أذكار الخطة، اختبارات الإغلاق والتواريخ والمنطقة الزمنية، وتحسين واجهة البطاقات وقبول الهاتف والتابلت.
- لا APK أو قبول جهاز مثبت في هذا التحديث. لا تغيير للبيانات أو أرقام الإصدارات.

---

## 1. الهدف والحدود

بناء منظومة Offline-First تربط الصلاة والأذكار والمصحف في خطة يومية واحدة، مع تخطيط مسبق، تخصيص حسب التاريخ، سجل تاريخي ثابت، متابعة قابلة للتدارك، وتحليلات تربوية غير قاسية.

هذه المبادرة توسّع محرك Daily Plan الموجود بالفعل؛ لا تنشئ نظاماً موازياً ولا تستبدل عدادات الأذكار أو سجل محاسبة الصلاة أو محرك الورد القرآني الحالي.

### ثوابت غير قابلة للتفاوض
- عدم المساس بالفقاعة والستارة الجانبية؛ هذه المساحة مملوكة لمسار عمل مستقل.
- لا تغيير في applicationId أو VERSION أو BUILD_NUMBER أو إعدادات التوقيع.
- لا Release APK؛ التحقق المستهدف Debug فقط.
- لا Google Services أو اعتماد إلزامي على الشبكة.
- لا تعديل رجعي لسجل يوم مغلق بسبب تغيير القالب الافتراضي.
- عدم اعتبار عدم التسجيل دليلاً على عدم أداء العبادة.
- لا نصوص فضائل أو أحاديث إلا مع مصدر ودرجة موثقين؛ المحتوى غير المتحقق يظهر بوسم واضح.
- احترام مصادر البيانات الحالية: PrayerAccountabilityRepository، DailyPlanStore، عدادات الأذكار، QuranWirdEngine وقارئ المصحف.

## 2. أمر التنفيذ الرئيسي (Prompt)

أنت مهندس Kotlin/Android Senior ومهندس حلول Offline-First. نفّذ «خطة اليوم» داخل مستودع Azkar القائم، بعد فحص كل واجهة ومستودع ونموذج مرتبط. وسّع الموجود بأقل تغيير ممكن، ولا تنشئ تكراراً للوظائف.

قبل كل دفعة:
1. افحص main والفرع النشط وHEAD وملفات الملكية.
2. اقرأ PROJECT_STATE.md وROADMAP.md وdocs/HANDOVER.md وأحدث تقارير PR/CI.
3. حدد الملفات المشتركة مع مسارات الصلاة/الأذكار/المصحف والملفات المحجوزة للفقاعة والستارة.
4. اكتب خطة صغيرة للدفعة، ثم نفذ أصغر تغيير قابل للاختبار.
5. أضف اختبارات للحالات الطبيعية والحدية والتلف/الاستعادة والتواريخ والمنطقة الزمنية.
6. شغّل الاختبارات والبناء المتاحين على نفس HEAD، ولا تصف الاختبارات بأنها ناجحة دون سجل فعلي.
7. حدّث PROJECT_STATE وROADMAP وCHANGELOG وHANDOVER بعد كل دفعة، مع SHA/PR/Workflow/Artifact حيثما توفرت.
8. لا تدمج أو تعِد تأسيس فرع عمل آخر دون تنسيق صريح ومقارنة ثلاثية.

## 3. نطاق المنتج

### A. دورة حياة الخطة
- قالب افتراضي متجدد، مع نسخ يومية مستقلة عند التخصيص.
- التخطيط للغد وتعديل أيام سابقة وفق سياسة واضحة.
- أولوية النسخة المخصصة على القالب الافتراضي.
- إغلاق اليوم يحفظ Snapshot + Summary غير قابلين للتغيير الصامت.
- ترحيل المهام غير المنجزة اختياري وبموافقة المستخدم؛ لا ينسخ الإنجاز أو يضاعف المهام تلقائياً.
- يوم عادي/جمعة/عيد الفطر/عيد الأضحى، مع مصدر لتقويم الأعياد قابل للتصحيح اليدوي والمنطقة المحلية.

### B. الصلاة
- الفروض الخمسة، إجابة الأذان ودعاء الوسيلة، السنن القبلية/البعدية، الجماعة، الحضور/التأخير/القضاء.
- لا تُفرض أحكام أو أوزان فقهية جامدة؛ المستخدم يختار ما يتتبعه، وتُعرض الحالة كما سجلها.
- نافذة ما بعد الأذان قابلة للضبط، مع تذكير واحد هادئ وإجراءات سريعة.
- الجمعة: آداب الجمعة والذهاب المبكر وقراءة الكهف والصلاة على النبي؛ العيد: التكبير وصلاة العيد وصلة الرحم.
- مدرب الصلاة التالية يقدم اقتراحاً واحداً عملياً، دون توبيخ.

### C. الأذكار
- دمج مجموعات الصباح والمساء والأوراد المختارة في جلسة واحدة.
- إزالة التكرار بواسطة canonicalContentId فقط؛ لا ندمج نصوصاً متشابهة تلقائياً.
- استخدام عدادات الأذكار الحالية كمصدر الحقيقة للتقدم.
- حفظ provenance لكل موضع اختيار حتى يظهر للمستخدم مصدر الذكر في المجموعات الأصلية.

### D. القرآن
- مسارات متتابعة: سور مختارة بترتيب المستخدم، أجزاء، أحزاب، أرباع، أو صفحات.
- جداول يومية/أسبوعية لسور محددة.
- Deep link داخلي إلى معرف السورة/الآية/الصفحة/الجزء الموجود فعلياً في القارئ.
- استخدام QuranWirdEngine وQuranWirdTargetResolver، وعدم إنشاء عداد صفحات موازٍ.
- احترام تراخيص النصوص/الخطوط/الصور والمحتوى غير المتاح Offline.

### E. المحاسبة والتحفيز
- أوزان افتراضية قابلة للتعديل: الصلاة 45%، الأذكار 30%، القرآن 25%.
- عند غياب محور من الخطة يعاد تطبيع الأوزان على المحاور النشطة فقط.
- النسبة = الإنجاز المحدود بالمستهدف / مجموع المستهدف.
- مؤشر الاستمرارية يحسب الأيام المغلقة التي تجاوزت عتبة يختارها المستخدم؛ لا يكافئ كثرة المهام على حساب الاتزان.
- اقتراح تدارك خفيف، ولا يعاد احتساب يوم مغلق دون إجراء صريح وسجل تدقيق.

### F. تجربة الاستخدام
- شاشة يومية: اختيار التاريخ، تقدم اليوم، ثلاث بطاقات للمحاور، المهام القادمة، زر تنفيذ مباشر.
- شاشة المحاسبة: اليوم/الأسبوع/الشهر/السنة، المحاور، الاتجاه، الاستمرارية، وسجل الأيام.
- شاشة إعدادات: القالب، الترحيل، نافذة ما بعد الأذان، الأوزان، التنبيهات، الجمعة والأعياد، الخصوصية.
- RTL كامل، تكيف هاتف/لوحي، دعم TalkBack، تكبير الخط، Reduced Motion، ألوان قابلة للتمييز، ووضوح الأرقام.
- لا تكدس البطاقات ولا تعرض بيانات كثيرة في مساحة صغيرة؛ التفاصيل المتقدمة قابلة للطي.

## 4. نماذج البيانات المطلوبة

- DailyPlan: date, dayKind, items, customized, templateRevision, closedAt, timezoneId.
- PlanItem: id, axis, type, title, canonicalContentId, target, completed, schedule, reminder, provenance, sourceReference.
- PrayerLog: date, prayer, adhanResponse, wasilaDua, rawatibBefore, rawatibAfter, outcome, congregation, timing, recordedAt.
- AdhkarSession: sessionId, date, selectedSources, deduplicatedContentIds, progressReference, startedAt, completedAt.
- QuranWirdConfig: mode, orderedTargets, scheduleRules, startCursor, nextCursor, repetitionPolicy.
- AccountabilitySummary: axisScores, weightedOverall, consistencyStreak, closedAt, algorithmVersion.

يجب أن تكون النماذج قابلة للترحيل ومتحققة الحدود، ولا تخزن النص القرآني أو الذكر الموثوق كمصدر مكرر إذا كان له معرف مرجعي.

## 5. المعادلات

لكل محور:
score(axis) = min(sum(completed), sum(target)) / sum(target)

المجموع:
overall = sum(score(axis) * normalizedWeight(axis)) للمحاور ذات المستهدف النشط فقط.

الاستمرارية:
عدد الأيام المغلقة المتتابعة التي حققت عتبة المستخدم. اليوم المفتوح لا يدخل في السلسلة حتى يغلق.

Dedup:
احتفظ بأول ظهور لكل canonicalContentId ثابت. العناصر بلا معرف موثوق لا تُدمج.

## 6. خارطة الطريق والبوابات

| المرحلة | النطاق | بوابة القبول |
|---|---|---|
| P0 | تدقيق الموجود والملكية والتداخل | خريطة ملفات/مصادر حقيقة معتمدة |
| P1 | عقود Domain والمعادلات | اختبارات JVM/Android للحالات الأساسية والحدية |
| P2 | دورة الخطة والقوالب والتواريخ | اختبار snapshot/default/close/restore |
| P3 | الصلاة والنافذة اللاحقة للأذان | اختبار توقيت/منطقة زمنية/إذن/تكرار |
| P4 | دمج الأذكار والجلسات | اختبار dedup والربط بالعداد الحالي |
| P5 | الورد القرآني والروابط | اختبار كل نوع هدف وفتح المصحف على الهدف |
| P6 | UI/UX والإعدادات | RTL/Tablet/TalkBack/Contrast/Reduced Motion |
| P7 | Analytics والتعويض | صحة الأوزان والسجل والاستمرارية |
| P8 | تكامل شامل | exact-head CI + Debug APK |
| P9 | قبول المستخدم | MatePad 2023 + هاتف Android؛ لا Release |

### تعريف الإنجاز
- لا أخطاء Compile/Test/Lint في HEAD نفسه.
- لا تغيير غير مصرح به للملفات المشتركة.
- بيانات المستخدم القديمة محفوظة وقابلة للقراءة.
- الروابط الداخلية والعدادات تعمل على مصادر الحقيقة الحالية.
- لا ادعاء بناء أو اختبار أو تثبيت بلا دليل.
- تحديث سجل الحالة والتسليم بعد كل دفعة.

## 7. مخاطر يجب إدارتها
- ازدواجية سجلات الصلاة/الأذكار/القرآن.
- اختلاف المنطقة الزمنية وتغير التاريخ أثناء اليوم.
- إعادة ضبط التقدم عند تعديل الأهداف.
- تكرار التنبيهات بعد إعادة تشغيل الجهاز.
- التقويم الهجري/الأعياد وتباين الرؤية المحلية.
- تعطل التخزين أو تلف JSON؛ يجب الفشل الآمن وعدم الكتابة فوق البيانات التالفة.
- الأذونات والقيود الخاصة بإصدارات Android/HarmonyOS.
- إدراج فضل غير موثق أو نسبة حديث خطأ.
- تعارض تعديلات المحادثة الأخرى؛ لا تُعدّل الفقاعة/الستارة في هذا الفرع.

## 8. حالة التنفيذ الحالية — 2026-12-09
- فحص المستودع: main هو الأساس عند SHA `9dda899b7c9fd0fa46b07caf7d7048a84dfb1187`.
- فرع هذه المبادرة: `feature/daily-plan-accountability-2026-12-09`.
- اكتُشف أن Daily Plan ومتابعة الصلاة وQuran Wird Engine موجودة بالفعل جزئياً؛ العمل هو توسعة وتوحيد وليس إنشاء شاشة موازية.
- أضيفت نواة Domain مستقلة للخطط اليومية: نوع اليوم، القالب المتجدد، إزالة التكرار بالمعرف المرجعي، احتساب المحاور والأوزان، مدرب الصلاة التالية، وسلسلة الاستمرارية.
- لم يتم بعد ربط النواة بواجهة Compose أو مخزن DailyPlanStore.
- لا يوجد حتى الآن build/test/CI/APK أو قبول جهاز على هذا الفرع.


## 9. تنفيذ فعلي — الدفعة الثانية (2026-12-09)
- تقوية محرك Domain والتحقق من الأوزان والمعرفات ومنع إزالة عناصر غير الأذكار أثناء Dedup.
- إنشاء أرشيف إغلاق يومي مستقل بإصدار مخطط، مع الاحتفاظ ببيانات الخطة الأصلية كما هي وعدم تعديلها عند الإغلاق.
- بناء `DailyPlanClosureCoordinator` لاحتساب المحاور من مصادر الحقيقة الحالية، بما فيها أهداف الذكر الحالية وصفحات القرآن وسجل الصلاة، مع احترام إنجاز الأذكار المحفوظ للتواريخ السابقة.
- إضافة زر إغلاق صريح في شاشة الخطة، ومنع الحفظ المعتاد وتوليد مهام الورد القرآني على اليوم المغلق.
- أضيفت اختبارات للتخزين الثابت والتكرار الآمن وحماية البيانات التالفة ومصدر التقدم؛ لم تُشغّل بعد.
- لا توجد نتيجة CI/Compile/Test/APK مؤكدة حتى الآن. يجب إكمال تدقيق مسارات التعديل الأخرى قبل اعتماد الأرشفة نهائياً.


### 9.1. تثبيت تفاصيل المحاسبة التاريخية
- تطور مخطط أرشيف الإغلاق إلى v2 لحفظ تفاصيل تقدم العناصر، أرقام الأذكار وأهدافها، صفحات القرآن، سجلات الفروض والليل، والتقدم الضمني للصلاة.
- شاشة الخطة والتحليلات تقرأ الأرقام المؤرشفة عند عرض يوم مغلق، وتمنع الانتقال إلى مسارات قد تغيّر التقدم. فشل قراءة الأرشيف يوقف التعديل بدلاً من افتراض أن اليوم مفتوح.

- مخطط الإغلاق v3 يحفظ نوع اليوم، ويقبل محرك الإغلاق تواريخ العيد صراحةً؛ لم يتم بعد ربط ذلك بمصدر تقويم أو إعداد يدوي للمستخدم.

- اختبارات المحرك والـ Coordinator نُقلت إلى JVM unit tests لتعمل ضمن اختبار Gradle المعتاد. اختبار مخزن SharedPreferences ما زال Android instrumentation؛ الـ CI الحالي يترجمه ولا يشغله لعدم وجود تشغيل Emulator في المسار الحالي.


## Latest verification
- GitHub Actions run 1963 failed in Kotlin compilation because the Elvis fallback comparison in `DailyPlanClosureCoordinator.kt` was parsed with the wrong precedence.
- Corrected the expression by parenthesizing the fallback progress comparison. Fix commit: `0b620af341d6ec603bfed5e86bc0eccc462b56a3`.
- A fresh CI run is required; no passing result is claimed yet. Debug APK and release APK jobs were skipped in run 1963; no APK was produced by that run.


## Daily Plan — persistence-level closed-day protection (2026-12-09)
- GitHub Actions run **1964** (`48230571856`) passed: JVM unit tests, Android instrumentation-source compilation, Kotlin compilation and lint, plus Quran source package validation. Debug/Release APK jobs were skipped; this run produced no APK.
- Added a storage-layer guard to `DailyPlanStore`: `save`, `recordQuranPage`, `setDhikrCompleted`, and `resetCorruptPlanAfterBackup` now reject writes when the date is archived as closed.
- Closure lookup errors fail closed: unreadable/corrupt closure metadata blocks mutation instead of assuming the day is open.
- Added an Android instrumentation regression test covering all four write paths and confirming the archived plan/Quran progress remain unchanged. The workflow compiles instrumentation sources but does not execute this test on an emulator/device.
- Source commit: `949d8c4ab0bbd82187c1128d7f3b350580c89f11`; instrumentation test commit: `cbbbaaa3c32ac8cddc390e8f9eaef0b8d294eca9`.
- Exact-head validation for these latest commits is pending. No APK or device acceptance is claimed. PR #43 remains draft and unmerged; bubble/curtain files remain out of scope.


## Daily Plan — follow-up validation note (2026-12-09)
- Added the missing explicit import for `DailyPlanClosureStore` in the new Android instrumentation regression test. No product behavior changed in this correction.
- The persistence guard and its regression test are committed on this feature branch; the exact latest HEAD still requires a fresh CI result. Instrumentation tests are compiled by the current workflow, not executed on an emulator.
- PR #43 remains draft/unmerged. No APK or device acceptance is claimed.


> Exact-head verification trigger: persistence guard, instrumentation test, and all documentation updates are now in the same feature-branch history; verify the workflow for the resulting branch head before treating this batch as validated.


## Closed-day write serialization hardening — 2026-12-09
- Strengthened the persistence guard from a check-then-write sequence to a shared process-wide lock. `close()` uses the same lock, making closure and all guarded writes mutually exclusive within the app process. `DailyPlanClosureStore.withOpenDate` serializes plan/Quran/dhikr writes against day closure, preventing an in-process write from racing the close operation.
- All four `DailyPlanStore` mutation paths now execute inside that shared guard; unreadable closure records still fail closed. Nested writes use the same re-entrant JVM monitor.
- The Android instrumentation regression test exercises save, Quran-page recording, dhikr completion, and corrupt-plan recovery after closure. It remains pending execution on an Android emulator/device; CI compiles instrumentation sources only.
- Exact-head workflow must pass before this batch is considered validated. PR #43 remains draft/unmerged; no APK/device acceptance is claimed.


## Eid date configuration — 2026-12-09
- Added a local, user-managed Eid date store for Eid al-Fitr and Eid al-Adha, with validation of date keys and event types; corrupt settings block day closure rather than silently classifying a day incorrectly.
- Added a date-picker entry point in the Daily Plan screen and a type-selection dialog, plus removal of a previously assigned Eid date.
- The selected Eid-date map is passed to the closure coordinator. The resulting archive stores its day kind, so later edits to the Eid calendar do not mutate closed history.
- Added Android instrumentation coverage for persistence, reload, and removal of Eid dates. CI compiles these instrumentation sources but does not execute them on an emulator/device.
- Exact-head CI is pending; PR #43 remains draft/unmerged. No APK or device acceptance is claimed.


## Islamic calendar integration — 2026-12-09
- Added an offline Hijri calendar based on Android's HijrahChronology (Umm al-Qura implementation), with Arabic month names, Gregorian equivalents, month navigation, and a user-controlled local adjustment from -2 to +2 days for local moon-sighting differences.
- The calendar marks Eid al-Fitr (1 Shawwal), Eid al-Adha (10 Dhul Hijjah), the days of Tashreeq (11–13 Dhul Hijjah), Arafah, the first ten days of Dhul Hijjah, Ramadan, and Ashura. It separately highlights Fridays and Mondays/Thursdays.
- Selecting a date displays the five prayer times plus sunrise using the existing PrayerTimeCalculator and the user's existing prayer location, timezone, calculation method, Asr rule, high-latitude rule, and minute adjustments. The existing manual timetable is shown only for its matching current local date; the app does not misrepresent one manual day's times as historical/future times.
- The selected date can be applied directly to Daily Plan. Automatically detected Eid dates are passed to the existing day-classification/closure flow, while explicit user Eid overrides remain higher priority. Closed-day archive snapshots remain immutable.
- Added JVM tests for Hijri month construction, Eid/Arafah markers, weekday markers, date adjustment, month rollover, and invalid adjustment values.
- Calendar dates are estimates from the device's Umm al-Qura chronology, not a declaration of local moon sighting. The adjustment exists so the user can align the display with their local authority. Exact-head CI and device verification are still pending.

- Integration review found and corrected a wiring omission: the first UI implementation built the inferred Eid map but the close action passed only the manually entered map. The current implementation passes the merged map to `DailyPlanClosureCoordinator.closeDay`; explicit manual dates win over inferred dates.

- Calendar day cells use explicit compact labels for major Hijri occasions and distinct highlighting; selected-day details retain the full Arabic occasion name.


## Exact-HEAD verification checkpoint — 2026-12-09 07:23 +02:00
- Rechecked PR #43: open, Draft, and not merged. Branch HEAD remains `e74992f11f4c0be923cd027d425d716e1ab8f159`.
- Queried Actions for this exact commit with the pull-request event: no workflow run is currently returned. Earlier successful runs are on older SHAs and do not validate this HEAD.
- The available GitHub integration in this session exposes run/job inspection but no workflow-dispatch action. To unblock exact-HEAD validation, run `.github/workflows/build-android.yml` manually from GitHub Actions on branch `feature/daily-plan-accountability-2026-12-09`; leave Debug APK and Release outputs disabled. Inspect JVM tests, Android instrumentation-source compilation, Kotlin compilation, and lint results before proceeding.
- No APK was built, no device test was performed, and no PR was merged. Version/build identity and signing remain unchanged. Bubble and side-curtain files remain out of scope.
- Next engineering gate: exact-HEAD CI first; then resolve any failures. Only after CI passes, continue the calendar/prayer-time acceptance and plan-template/Quran-wird work. Do not claim physical-device acceptance from CI.


## Cross-workstream and calendar audit — 2026-12-09
- Compared the feature branch with the reviewed main snapshot at `51a8fc703997eb6e8d99dbd8d717645255aac0e3`. Main had three incoming commits from merge-base `9dda899b7c9fd0fa46b07caf7d7048a84dfb1187`; all three are documentation-only changes to `PROJECT_STATE.md`, `ROADMAP.md`, and `docs/HANDOVER.md`. No incoming Kotlin/Manifest/overlay source change was found in those three commits. Their coordination facts are recorded here without merging main or changing branch ancestry.
- External workstream status rechecked: PR #50 (`feature/outside-app-dhikr-bubble-2026-12-09`, head `0612f606b9e657183aa389bcc01119e1486f7bc2`) has exact-head Actions run #1994 / `48232683722` completed successfully. Its Debug and Release APK jobs were skipped; no APK or device acceptance is implied. PR #47 remains separate; its PR description reports run #1969 passed, with physical-device acceptance still pending.
- PR #47 and PR #50 both touch `MainActivity.kt`; their combined lifecycle/curtain behavior must be reconciled by the main workstream in one reviewed diff. Protected files for this feature branch remain `MainActivity.kt`, `AndroidManifest.xml`, `AdhkarExperienceSettingsSection.kt`, `OutsideAppDhikrBubbleService.kt`, and `OutsideAppBubbleActivationPolicy.kt`. The PR #43 change list does not include these protected source files; no direct source-file overlap with the bubble/curtain work was found.
- Calendar review: Android minSdk is 26, matching the java.time/HijrahChronology API baseline. The dialog uses the existing prayer repository/calculator and configured location, timezone, calculation method, Asr rule, high-latitude rule, and minute adjustments; the single manual timetable is deliberately restricted to its configured local date. The Hijri correction is bounded to +/-2 days. Eid detection is merged with manual dates (manual wins) before closure, and archived days remain immutable.
- Remaining calendar test gap: current JVM tests cover Hijri month mapping, markers, weekday flags, offset limits, and manual Eid classification in the closure coordinator, but there is no isolated regression test for the automatic inferred-Eid-map-to-close wiring; that path was source-reviewed and fixed, not independently exercised by a focused test. Add such a test when the date-map builder is extracted into a pure function.
- Time-zone acceptance remains open: the calendar's Today button uses the prayer settings timezone, while Daily Plan rollover/eligibility currently uses the device system timezone. They normally agree for a local Egypt setup, but can disagree if the user configures a different prayer timezone. Do not silently change the app-wide day boundary; agree on the product's authoritative day timezone and add tests before changing it.
- No source behavior was changed in this audit. PR #43 remains Draft/unmerged. No APK was built, no physical device was tested, no package/version/build/signing change was made, and no bubble/curtain implementation file was touched.


## Automatic Eid classification regression coverage — 2026-12-09
- Extracted the automatic/manual Eid date merge into pure helper `mergeDailyPlanEidDates` in `DailyPlanDashboardScreen.kt`; the close flow continues to consume the same merged map. Manual classifications retain priority and the helper rejects unsupported Hijri offsets rather than silently classifying with an invalid setting.
- Added `androidApp/src/test/java/ai/bfb/azkar/DailyPlanEidDateMapTest.kt` covering both inferred Eids, manual override precedence, preservation of manual dates outside the inference window, and invalid offsets.
- Source commit: `76da8f1675399b7c314590e813f3b7a9de4b63f8`; test commit: `c9d03b2c448fa618f0b3e3b5fbae650768edff18`. These tests have been added but not executed in this session; exact-HEAD CI is still required. No APK built.


## Daily Plan screen usability correction — 2026-12-09
- User acceptance feedback: the plan experience shown in the installed APK was not professional; calendar and actionable links were not discoverable. The feature branch contained newer work than the installed APK, so source presence was not treated as proof of delivery.
- Updated `DailyPlanDashboardScreen` so the entire page (date controls, prayer summary, weekly progress, adhkar groups, and task cards) participates in one vertical scroll. Previously, only the task list used a weighted LazyColumn while the preceding content remained in a non-scrolling parent, which could constrain or hide content on smaller viewports.
- Promoted the Hijri calendar entry from a small text button to a visibly styled tonal action with a calendar/today icon.
- Kept task behavior and persistence unchanged. Existing Quran task action resolves the configured surah/juz/hizb/page range against the installed offline Quran package and opens the reader at the first resolved page; adhkar task action opens the exact dhikr by stable ID; prayer action opens accountability. These are in-app navigation actions, not external web hyperlinks.
- Commit: `c309d89deaa6eecd26e69c63e13af2fe624737fc`.
- Exact-HEAD Actions is not yet available. No APK was generated and no device acceptance is claimed. This UI correction must pass compile/lint and be verified on Huawei MatePad 2023 and a phone before it is accepted.
- Remaining work: improve the visual hierarchy of the overview and task cards; add sequential Quran wird navigation/progression and explicit source/range presentation; verify the task-to-reader navigation end-to-end; provide screenshots from a real built APK. Do not merge or mark complete on source inspection alone.


## Main-vs-feature delivery diagnosis — 2026-12-09 19:xx +02:00
- Re-fetched the same Daily Plan source from `main` and the feature branch after the user reported the missing calendar. The current `main` version is an older 89,580-character implementation and contains no `IslamicCalendarDialog` or Hijri calendar entry. The feature branch version contains the calendar dialog, its entry point, and the single-scroll-page UI correction.
- This confirms the calendar work has not reached `main`; an APK built from current `main` would not show the new Hijri calendar. The installed APK's exact source commit/build provenance is still unknown, so do not assert which APK was installed without its build metadata.
- Latest compare currently reports PR branch 117 commits ahead and 145 behind `main`, status `diverged`, and PR #43 is not mergeable. Its base SHA is stale (`9dda899b7c9fd0fa46b07caf7d7048a84dfb1187`). Do not merge, force-push, or rebase blindly. First inspect the 145 incoming main commits and identify overlaps, especially shared app navigation and Quran reader changes; then prepare a coordinated integration branch/merge plan.
- Feature branch UI correction commit: `c309d89deaa6eecd26e69c63e13af2fe624737fc`; latest docs checkpoint at time of writing follows it. Exact-HEAD CI remains absent. No APK built, no device acceptance, no merge.


## Current clean-main integration checkpoint — 2026-12-09

- Source specification is now present on `integration/daily-plan-mainline-2026-12-09`, based on main `0f7b233469531e9efc3b3b563917e5e1680bb72d`.
- Implementation transfer commit: `b4aa2aae6becdae30f952cf0a6417ecf631a4473`; it contains the calendar, date stores, closure archive/coordinator, Daily Plan dashboard update and their tests.
- Draft review PR [#73](https://github.com/Mohammedazizhedia/Azkar/pull/73) is open; exact-head CI and device acceptance remain separate gates.
- PR #43 remains Draft/unmerged and is retained only as the historical source branch; its ancestry was not merged.
- Current-main navigation and Quran resolver were preserved. Exact-head CI and physical-device acceptance remain pending; no APK was built.
