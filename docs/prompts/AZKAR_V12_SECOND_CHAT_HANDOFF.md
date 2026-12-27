## آخر نقطة تسليم — 27 ديسمبر 2026، V12 revision 7

- Canonical JSON blob SHA: `43af6a365513d27a1f353cccdc67b608685bd0e1`.
- `schema_version=3`, `release_version=12.0.1`, `revision=7`.
- الأعداد المحسوبة: 388 source rows، 422 master rows، 412 canonical items، 10 aliases محفوظة، 28 مجموعة / 623 runtime references، 110 فروع / 699 references (42 مصدرية / 424 إحالة، و68 curated / 275 إحالة)، وفهرس أدعية الأنبياء 48 موضعًا، أعلى ID هو 445.
- سجل 262: صُححت الفائدة لتصف رقية المريض وطلب الشفاء دون تخصيص غير مسند للسحر أو المس؛ الفائدة السابقة محفوظة حرفيًا في `source_benefit_original`.
- اختبارات الاستيراد الأربعة التي فشلت على snapshot أقدم تم إصلاحها: علامات ترقيم السجل 198، فائدة 262، مراجعة 198/342 المعلقة، واختبار العدد الإجمالي الديناميكي.
- فحص V12 semantic validator نجح على revision 7 في run `52121309690`.
- آخر SHA على `main` وقت كتابة هذا التسليم: `75cf44ce1e5f2854a4ca2f2d1b18142e77813839`. بوابة Android verification + signed APK على هذا SHA قيد الانتظار في GitHub Actions run `52121644253`.
- `VERSION=0.3.0-dev`, `BUILD_NUMBER=40`. التوقيع يجب أن يطابق الشهادة المثبتة الحالية. لا emulator.
- يوجد V13 workspace مستقل على `main` بحالة `draft-not-merged` ومبني على V12 revision 7؛ V12 يظل المصدر الوحيد النشط للتطبيق. لا تدمج V13 ولا تغيّر مسار التطبيق دون موافقة صريحة منفصلة. راجع `docs/content/AZKAR_V13_WORKSPACE.md`.
- تحديث JSON عن بُعد (manifest/download/staging/diff/approval/atomic activation/rollback) موثق لكنه غير منفذ بعد؛ تغييرات asset المضمّن تحتاج APK حاليًا.

## سجل تاريخي — المراجعة الخامسة (لا تمثل الحالة الحالية)

- JSON blob SHA: c902e086992671bb0a50023ed55dd20ad43bd4f2.
- revision: 5؛ schema_version: 3؛ release_version: 12.0.1.
- الأعداد: 388 source rows، 422 master rows، 411 unique items، 28 groups / 622 runtime references، 110 subgroups / 698 references، و48 موضعًا في فهرس أدعية الأنبياء.
- صُحح فقط subgroup_catalog_summary.curated_runtime_subgroup_memberships من 279 إلى 274 بعد إعادة حساب الإحالات داخل الفروع الموسومة curated_runtime. لا نصوص أو عضويات أو تصنيفات تغيرت.
- يجب تنفيذ V12 validator واختبارات Android على SHA النهائي وعدم اعتماد هذه المراجعة قبل نجاحهما.

# برومبت تسليم موسوعة الأذكار V12 إلى محادثة العمل الثانية

أنت الآن مسؤول عن استكمال موسوعة الأذكار V12 داخل مستودع GitHub التالي:

- Repository: `Mohammedazizhedia/Azkar`
- Branch: `main` فقط.
- الملف المرجعي الوحيد: `androidApp/src/main/assets/content/azkar-encyclopedia-v12.source.json`
- بروتوكول التحديث الملزم: `docs/ADHKAR_V12_UPDATE_PROTOCOL.md`
- JSON Schema: `docs/schemas/azkar-encyclopedia-v12.schema.json`

## أول إجراء إلزامي

ابدأ من آخر commit على `main`، ولا تعتمد على أي نسخة JSON محفوظة في محادثة سابقة أو جهاز محلي. اقرأ الملف الحالي والبروتوكول والـ schema واختبارات الاستيراد، وسجّل SHA الذي بدأت منه.

الحالة المرجعية في آخر تحديث:
- release_version: `12.0.1`
- revision: `7`
- schema_version: `3`
- total_source_records: `388`
- total_master_records: `422`
- total_unique_items: `412`
- آخر ID: `445`
- المجموعات الرئيسية: `28`
- runtime group memberships: `623`
- الفروع: `110`
- subgroup memberships: `699`
- فهرس أدعية الأنبياء: `48` موضعًا.
هذه الأعداد لقطة revision 7 فقط؛ أعد حسابها من أحدث ملف على main قبل كل تعديل ولا تكتبها كأرقام ثابتة في الكود.

## الهدف المغلق

استكمال المحتوى والتوثيق، ثم جعل دورة تحديث JSON قابلة للتكرار دون إعادة بناء التطبيق عند كل إضافة محتوى. لا تفتح مشروعًا بديلًا، ولا تنشئ ملف JSON آخر، ولا تكرر العمل القديم.

## قواعد البيانات غير القابلة للتجاوز

1. `master_items[]` هو السجل canonical الوحيد لكل ذكر. لا تكرر المتن في المجموعات أو الفروع.
2. كل ذكر له ID عالمي ثابت. لا تعِد ترقيم IDs القديمة ولا تستعملها مجددًا. أضف الجديد بعد أعلى ID مستخدم.
3. كل ذكر له اسم إذا كان الاسم موجودًا في المصدر؛ إذا لم يوجد فاتركه فارغًا، ولا تخترع اسمًا.
4. احفظ المتن والفائدة والمصدر والسند/درجة الرواية وحالة التوثيق والعدد وكل بيانات المصدر. لا تحذف أي ذكر أو نص أو مجموعة أو سجل إحالة.
5. المجموعة الواحدة قد تشير إلى الذكر نفسه الموجود في مجموعة أخرى؛ استخدم canonical record واحدًا وعضويات متعددة.
6. `master_items[].groups` هي عضوية المجموعة الرئيسية. يجب أن تتطابق `group_catalog[].item_ids` مع مصفوفة العضوية بعد حل `duplicateOf`.
7. `subgroup_catalog[].subgroups[].item_ids` روابط إلى IDs موجودة، وليست نسخًا للنصوص. يسمح بوجود الذكر في أكثر من فرع مناسب.
8. لا تنقل سجلًا أو تعِد تصنيفه عن مجموعة المصدر الأصلية دون موافقة صريحة منفصلة.
9. حافظ على الفصل بين عضويات المصدر `source_matrix_groups` والإضافات التشغيلية `curated_runtime`. لا تعدّل مصفوفة المصدر لتجميل الإحصاءات.
10. كل مجموعة رئيسية وكل فرع يجب أن يحتوي أيقونة `icon` معبرة غير فارغة.
11. العدد الافتراضي 1 عند عدم وجود عدد ثابت هو قيمة تشغيلية فقط؛ لا تحوّله إلى ادعاء أن السنة خصصت العدد 1. اكتب العدد المفتوح بوضوح.
12. احتفظ بالأعداد الاجتهادية منفصلة عن العدد الثابت، ولا تنقلها إلى `achieved_count` أو تخلطها مع الثابت.
13. لا تخترع حديثًا أو نسبة أو سندًا أو فضيلة أو توقيتًا أو عددًا. غيّر حالة التوثيق وسببها فقط عند الحكم، ولا تحذف المحتوى.
14. في أدعية القرآن: راجع النص حرفيًا من مصدر قرآني موثوق، وحدد السورة والآية، وافصل لفظ الدعاء عن السرد القرآني. إذا كان الدعاء مرتبطًا بحادثة خاصة فاحفظ السياق ولا تعممه.
15. إذا ورد اللفظ نفسه في موضعين، لا تنشئ متنًا ثانيًا؛ اجمع المرجعين في سجل واحد مع حفظ الموضعين، كما في السجل 445.

## نقطة الاستكمال الحالية للمحتوى

- فهرس أدعية الأنبياء هو الفرع `group_002_sub_07` داخل «أدعية القرآن»، وأيقونته 🕊️.
- الفهرس يربط 48 موضعًا عبر الأنبياء، ويضم أدعية النبي ﷺ المأمور بها مع تمييز نوعها في `item_notes`.
- السجلات 430–445 هي إضافات تغطية حديثة، لا تعِد إضافتها.
- السجل 83 توسع ليشمل دعاء موسى كاملًا من طه 25–35 داخل السجل الموجود، مع الحفاظ على العدد الاجتهادي 3 منفصلًا.
- السجلات 441–445:
  - 441 نوح، هود 45 (سياق الابن، ليس دعاءً عامًا لكل قريب).
  - 442 موسى، المائدة 25.
  - 443 موسى، الأعراف 155–156.
  - 444 موسى، يونس 88 (سياق فرعون وملئه، لا يعمم).
  - 445 زكريا، آل عمران 41 ومريم 10، متن واحد بمرجعين.
- الفرع الجديد `group_002_sub_08` لطلب الآية وتثبيت اليقين.
- استكمل فحص أدعية الأنبياء آيةً آية. لا تعتبر أي قائمة على الإنترنت شاملة أو مصدرًا نهائيًا. اعمل جدول فجوات داخلي: النبي، المرجع، هل هو دعاء مباشر أم حوار/سرد، هل المتن موجود، هل هو مكرر، الإجراء، المصدر. لا تضف إلا بعد تحقق النص والسياق.
- انتبه إلى المواضع التي قد تكون مناجاة أو شكوى وليست دعاءً مباشرًا؛ سجّلها كمرشحات للمراجعة ولا تخلطها تلقائيًا في الفهرس.
- لا تغيّر التصنيف الأصلي للمجموعات عند استكمال الفهرس.

## جاهزية التحديثات القادمة

JSON الآن يحتوي على:
- `update_metadata`
- `update_contract`
- `dataset_changelog`
- سياسة IDs ثابتة، ونسخ محتوى منفصلة عن schema version، وقواعد التحقق والتوافق.
كما يوجد schema في `docs/schemas/azkar-encyclopedia-v12.schema.json` وبروتوكول في `docs/ADHKAR_V12_UPDATE_PROTOCOL.md`.

لا تدّعِ أن التطبيق ينزّل التحديثات عبر الإنترنت تلقائيًا؛ لم يُنفذ عميل التحديث البعيد أو manifest منشور بعد. المطلوب برمجيًا هو تنفيذ ذلك على البنية الحالية لا إنشاء بنية موازية:

- افحص أولًا `AzkarEncyclopediaJsonImporter` (اسم `importV11Draft` تاريخي ويستوعب V12 أيضًا).
- افحص `ContentRepository` و`LocalContentPackageStore` و`ContentPackageJsonCodec` واختبارات `AzkarEncyclopediaV12AssetImportTest`.
- الاستيراد الحالي ينتج `DRAFT`; نجاح الاستيراد ليس اعتمادًا شرعيًا تلقائيًا.
- صمم manifest منشورًا لكل إصدار يحوي dataset_id، release_version، revision، schema_version، minimum_app_content_schema_version، رابطًا immutable، SHA-256، وحجم الملف.
- أنشئ/وسّع UpdateClient وUpdateRepository وValidator وDiffPlanner وWorker وStagingStore بعد فحص الموجود. استخدم HTTPS، تحقق SHA-256، افحص schema والروابط والعدادات، ثم اعرض diff.
- نزّل إلى staging، ولا تستبدل النسخة النشطة قبل التحقق والقبول. اجعل التفعيل ذريًا مع rollback إلى آخر نسخة صالحة.
- حافظ على counters والمفضلة والملاحظات والمجموعات الشخصية والخطة اليومية والتقدم والإعدادات. لا تجعلها جزءًا من حزمة المحتوى.
- أبقِ التشغيل offline على آخر نسخة سليمة، ولا تعتمد على Google Play Services.
- الحقول الاختيارية الجديدة يجب أن يتجاهلها القارئ القديم. لا ترفع schema_version إلا عند تغيير بنيوي كاسر مع migration صريح.
- لا تنشئ manifest قابلًا للاستهلاك قبل توليد SHA-256 الحقيقي؛ لا تستخدم رابط `main` متحرك في إصدار منشور.

## مسارات العمل المتوازية

المسار A — المحتوى:
1. استكمال فهرس الأدعية والتغطية القرآنية.
2. مراجعة التكرارات الجزئية والكاملة.
3. تدقيق النصوص والمصادر والأعداد والفوائد.
4. تحديث JSON والفهارس والعدادات وسجل التغيير.

المسار B — التوافق البرمجي:
1. تدقيق importer وschema والاختبارات.
2. إكمال validator واختبارات الإضافات المتوافقة.
3. تصميم/تنفيذ تنزيل manifest والتحديث المرحلي والـ diff والـ rollback.
4. اختبارات عدم فقدان بيانات المستخدم وoffline.

لا تخلط المسارين في تعديل واحد ضخم. نسّق الملفات والاعتماديات، واجعل كل مسار يثبت نواتجه قبل دمج المسارين.

## البيئة وقواعد GitHub

- اعمل على `main` كما هو معتمد، ولا تفتح branch جديدًا إلا إذا ظهر عائق تقني حقيقي واذكره.
- لا تنشئ ملفات JSON بديلة أو مسارات V1 أو نسخ احتياطية مكررة داخل assets.
- لا تحذف الملفات القديمة؛ اعزلها فقط إذا ثبت أنها ما زالت تؤثر على التطبيق، مع إثبات عدم الاعتماد عليها.
- حدّث `docs/ADHKAR_V12_UPDATE_PROTOCOL.md` و`dataset_changelog` عند تغيير قواعد العمل.
- حدّث اختبار الاستيراد ليقرأ الأعداد من JSON، ولا تربطه بأرقام ثابتة تتغير مع كل دفعة.
- شغّل الاختبارات المناسبة وسجّل نتيجتها بصدق. إذا لم تُشغّل فلا تقل إنها نجحت.
- لا تبنِ APK ولا تشغّل emulator إلا إذا طلب المستخدم ذلك صراحة.
- لا تكتفِ بعبارة «تم». أعطِ commit SHA ورابط الملف وملخصًا للأعداد والاختبارات وما بقي.

## معيار الإغلاق

لا تغلق المهمة إلا بعد:
1. اكتمال دفعة المحتوى المراجعة مع منع التكرار.
2. صحة كل العدادات والفهارس والروابط.
3. نجاح JSON/schema/import validation.
4. ثبوت أن البيانات الشخصية لا تتغير عند تحديث المحتوى.
5. وجود خطة تنفيذ واضحة أو تنفيذ فعلي لمسار التحديث البعيد، مع توضيح ما تم وما لم يتم.
6. تحديث الحالة وسجل التغييرات على GitHub `main`.

ابدأ الآن من أحدث commit على `main`، ولا تطلب من المستخدم إعادة شرح هذه التفاصيل.

## Phase 0 execution record — 2026-12-27 (main audit)

- Starting commit: `af77e14579ff8ff05ca4c7c7563db6c195b59e64`.
- Canonical V12 asset blob: `e3e0cef86ac73d00df54e4dc335af88edc48b44c` (unchanged at audit time).
- Recalculated from the asset: schema 3; release 12.0.1; revision 4; source rows 388; master rows 422; canonical unique records 411; IDs 1–445; 28 parent groups; 622 runtime group references; 110 subgroups; 698 subgroup references; prophet-dua index 48 positions.
- All 422 master IDs are unique; duplicateOf resolves to 411 canonical records; group and subgroup references resolve; all 28 parent groups and all 110 subgroups have non-empty icons.
- The V12 validator workflow completed successfully on commit `ddcccca689ef0aee196a10f18dadb7491f336f5e` (run 52106480704). This is not an exact-main validation for the newer starting commit.
- Android workflow run 52108091681 on the starting commit was skipped in every job. It is not evidence of Kotlin/test/lint success or an APK.
- MainActivity routes the daily-plan screen through `DailyPlanDashboardV2Screen`. LegacyDailyPlanTaskMapper and DailyPlanLegacyPresentationAdapter are not directly called from MainActivity; the remaining LegacyFallback type is a fail-closed unavailable/error result, not a second dashboard route. Keep lossless migration compatibility code until migration and preservation tests prove it safe to retire.
- Full V1 separation is NOT certified: `ThemeId.EMERALD_SANCTUARY` remains the default in `AppSettings`, the Emerald background source file remains in the tree, and legacy theme/index compatibility code remains. Do not claim 100% isolation or delete migration/archive code. A dedicated theme and old-code reachability pass remains required.
- Build metadata at audit time: VERSION 0.3.0-dev, BUILD_NUMBER 39. No APK was produced by the skipped workflow.
- Next gate: exact-main verification, then stable-certificate Debug APK build. Emulator execution remains disabled unless separately requested. APK signing/build failure must be reported honestly; never substitute an ephemeral key.

## Phase 1 — safe visual-default correction (2026-12-27)

- Changed the default theme for a genuinely new install to `OBSIDIAN_HALO` and updated that existing palette slot to Deep Obsidian Matte: near-black charcoal, ivory text, and restrained matte gold.
- Existing explicit `theme_id` values and saved legacy palette indices are preserved. The old Emerald palette remains available for compatibility; this change does not rewrite user-selected themes.
- Added an instrumentation regression test for the new-install default and preservation of an explicitly saved legacy palette.
- The V1 Daily Plan dashboard is not routed from MainActivity; V2 is the active dashboard. Legacy migration payload/mappers remain intentionally because removing them before migration proof would risk historical user data. The fail-closed LegacyFallback is an unavailable-state result, not a V1 screen.
- Full removal/isolation of every legacy visual token is not yet certified; this milestone isolates the default and keeps user settings intact.

## Release gate — V12 revision 7 / build 40

- V12 semantic validator passed on revision 7 JSON blob `43af6a365513d27a1f353cccdc67b608685bd0e1` (run 52121309690).
- Importer regressions now compare source punctuation exactly, preserve the pending 198/342 reference discrepancy, and mutate the declared total dynamically rather than assuming a fixed item count.
- Record 262 benefit was aligned with its cited patient-ruqya context; the original benefit remains preserved in `source_benefit_original`.
- Current app build target: VERSION `0.3.0-dev`, BUILD_NUMBER `40`, stable pinned Debug signing certificate. Build only after exact-HEAD tests, Kotlin compilation, Android test compilation, lint, and certificate verification succeed; emulator remains off.
- Do not hand off an APK until package/applicationId, version/build, signing certificate, artifact provenance, and SHA-256 are verified.
- V13 is an isolated draft only; V12 remains the active app source. No V13 merge without explicit approval.


## Prompt safety and source-of-truth update — 2026-12-27

- This file is the handoff prompt; `docs/ADHKAR_V12_UPDATE_PROTOCOL.md` remains the detailed update contract.
- Current canonical V12 is revision 7, JSON blob SHA `43af6a365513d27a1f353cccdc67b608685bd0e1`. Re-fetch `main` before every operation.
- V13 exists as an independent `draft-not-merged` workspace. Do not redirect the app to V13 or merge any V13 delta without separate explicit approval; V12 remains active.
- Keep remote update delivery marked as not implemented until the manifest/download/staging/diff/approval/atomic activation/rollback path and data-preservation tests actually pass.
- User explicitly authorized one review APK for this milestone. Build only after exact-main verification succeeds; preserve the pinned signing certificate; do not run an emulator.
