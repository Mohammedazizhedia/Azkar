# خطة إدارة موسوعة الأذكار والقواعد الاجتهادية — 2026-12-10

## الحالة والحوكمة

- المسار: `feature/dhikr-encyclopedia-management-2026-12-10`
- نقطة الأساس: `189c471dcf6932bc8c57a896dddc6657093b8651`
- المصدر المرجعي: `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`؛ لا يُعدّل أو يُعاد تطبيعه بصمت.
- هذه الخطة توثق قرارات المستخدم المؤكدة. التنفيذ على دفعات صغيرة مع اختبارات؛ لا دمج دون موافقة المستخدم.
- ممنوع APK/Release أو أي تغيير للحزمة/الإصدار/التوقيع دون موافقة صريحة. لا ادعاء باختبار جهاز قبل تنفيذه.

## القرارات الوظيفية المعتمدة

### أ. سجل الذكر والمواضع

1. سجل قانوني واحد لكل ذكر يحفظ النص والمصدر والفائدة والدرجة/الحالة التحريرية والعدد الأصلي كما ورد.
2. يمكن للسجل الواحد أن يظهر في مجموعات رئيسية وفرعية متعددة عبر مواضع مستقلة؛ لا تكرار للنص أو المصدر.
3. إضافة حقل اسم معتمد للذكر. الاسم هو المعروض افتراضيًا في البطاقات والبحث والتقارير. عند غياب الاسم يظهر رقم محلي داخل القائمة فقط، ولا يظهر ID قاعدة البيانات.
4. إضافة «متى يقال الذكر؟ / المناسبة» كبيانات مستقلة عن الفائدة.
5. ربط المناسبات بأحداث منظمة: وقت يومي/صلاة، تاريخ هجري، دخول شهر، رؤية هلال، يوم محدد، أو مناسبة يدوية. يجب الفصل بين دخول الشهر حسابيًا وثبوت الرؤية الفعلية؛ لا ادعاء شرعي بلا مصدر موثق.
6. عضوية المجموعات قابلة للاختيار المتعدد من شاشة موسوعة مركزية مع شجرة مجموعات رئيسية وفرعية.

### ب. الأعداد

1. العدد الأصلي/عبارة المصدر محفوظة حرفيًا، بما فيها الصيغ المركبة والاختيارات والعبارات المفتوحة.
2. لا يفرض التطبيق عددًا اجتهاديًا تلقائيًا، ولا قيمة 33 أو 7 أو غيرهما كافتراضي عام.
3. القاعدة الاجتهادية تقارن دائمًا بالعدد الأصلي، لا بنتيجة قاعدة أخرى؛ لا chaining.
4. يمكن إنشاء قواعد متعددة: شرط (العدد الأصلي) ← نتيجة اجتهادية، مع نطاق «كل المجموعات» أو مجموعات مختارة.
5. القواعد المتعارضة لنفس العدد والنطاق تمنع مع رسالة توضح التعارض. القاعدة الأكثر تخصيصًا لمجموعة تتغلب على القاعدة العامة. لا تتراكم النتائج.
6. أولوية العدد المعروض: تجاوز خاص بموضع الذكر في المجموعة > قاعدة اجتهادية مطابقة على العدد الأصلي > العدد الاجتهادي الصريح القديم القادم من ملف المصدر > العدد الأصلي. القواعد الجديدة تتغلب على القيمة الاجتهادية القديمة عند تطابق شرطها؛ وعند عدم وجود قاعدة تُحفظ قيمة الملف كما أدخلها المستخدم.
7. يجب تمييز العدد الاجتهادي بصريًا ونصيًا بأنه اختيار المستخدم وليس العدد المنقول عن المصدر.
8. لكل موضع إعداد عدد مستقل؛ تغيير موضع لا يغير موضعًا آخر.

### ج. النقل والنسخ والترقيم

1. الرقم محلي لكل قائمة/مجموعة؛ إضافة ذكر بعد 9 عناصر تجعله رقم 10 حتى لو كان رقمه السابق 7.
2. النقل يزيل موضع المصدر ويضيف موضعًا جديدًا إلى الوجهة، مع الاحتفاظ بالعدد الفعلي المستخدم في موضع المصدر.
3. النسخ يبقي موضع المصدر ويضيف موضعًا مستقلًا للوجهة، ويبدأ بالعدد الفعلي لموضع المصدر.
4. إذا أضيف الذكر من المكتبة المجمعة دون تخصيص موضع سابق، يبدأ بالعدد الأصلي؛ ثم تطبق القواعد أو التجاوز المحلي.
5. تعديل العدد في الموضع الجديد لا يغيّر الموضع الأصلي.
6. لا يتكرر النص/المصدر القانوني؛ تتكرر مراجع المواضع فقط.

### د. اليوم والجلسات

- خيارات بداية اليوم: منتصف الليل، الفجر، المغرب. عند اعتماد المغرب، الفترة من مغرب الخميس إلى مغرب الجمعة تُنسب إلى يوم الجمعة.
- لا يعاد ضبط إجمالي العمر التراكمي مع حدود اليوم.
- حالة جلسة الذكر منفصلة عن إجمالي العدادات الدائم وسجل النشاط والأهداف.
- الجلسة المكتملة تُفتح لاحقًا كجلسة جديدة؛ الجلسة غير المكتملة تسمح بالاستئناف أو بدء جلسة جديدة دون مضاعفة أحداث العد.

## خارطة التنفيذ المرحلية

### المرحلة 0 — تثبيت المتطلبات ومراجعة المصدر (بدأت)
- [x] حفظ المواصفات في ذاكرة Azkar Project.
- [x] التحقق من وجود أساس V11 ومصفوفة عضويات متعددة للمجموعات.
- [x] توثيق تصحيح المستخدم: الأعداد الاجتهادية الموجودة في ملف Excel الأصلي (مثل 7) أرقام أدخلها المستخدم عمدًا قبل الاستيراد، وليست اقتراحات يجوز حذفها أو اعتبارها افتراضية آلية.
- [ ] مقارنة ملف Excel الأصلي بملف JSON V11 ومسار الاستيراد لتحديد أين حُفظت/فُقدت قيم العمود الاجتهادي؛ نسخة JSON التي فُحصت حاليًا تعرض `custom_count` فارغًا في `master_items` و`by_sheet`، ولذلك لا تكفي وحدها لإثبات انتقال قيم Excel.
- [x] فتح فرع عمل مستقل من main دون لمس PRs القائمة.
- [ ] توثيق بصمة المصدر وعدد سجلات/مواضع V11 في تقرير التنفيذ الحالي.

### المرحلة 1 — محرك قواعد الأعداد (التنفيذ الأول)
- [x] نماذج قواعد مستقلة عن بيانات المصدر.
- [x] تقييم القاعدة على العدد الأصلي فقط.
- [x] نطاقات المجموعات، أولوية التخصيص، ومنع التعارض.
- [x] اختبارات وحدات مضافة: القاعدة العامة، النطاق الخاص، عدم التراكم، التعارض، عدم وجود قاعدة، العدد الأصلي غير المحدد. **لم تُشغّل بعد؛ انتظار CI.**
- [x] مسار الاستيراد يحفظ ويستخدم العدد الاجتهادي الصريح القادم من `custom_count`/`ijtihadiCount` مع نصه الأصلي؛ لا يحوله إلى اقتراح آلي ولا يمحوه. (مطابقة ملف Excel V11 نفسه ما زالت معلقة لغياب الملف.)
- [x] إضافة محرك القواعد كطبقة إضافية متوافقة مع العدد الاجتهادي الصريح القديم؛ أولوية موضع > قاعدة مطابقة > قيمة الملف القديمة > العدد الأصلي، مع اختبارات.

### المرحلة 2 — نموذج مواضع العرض وإدارة المجموعات
- [ ] مراجعة schema الحالي ومواضع V11 قبل أي ترحيل.
- [x] نموذج موضع مستقل بمعرف ثابت وروابط `sectionId` و`subgroupId`؛ توحيد شجرة المجموعات العامة والمخصصة ما زال لاحقًا.
- [x] منطق domain أولي للنقل/النسخ مع append numbering محلي؛ لم يُربط بعد بمخزن دائم أو UI.
- [x] الحفاظ على هوية placement عند النقل وإنشاء ID مستقل عند النسخ.
- [x] helper لحفظ العدد الفعلي الحالي في نسخة الموضع كـoverride مستقل.
- [ ] ربط helper بمسار النسخ الفعلي في الخدمة/الواجهة.
- [x] اختبارات مضافة لمنع التكرار والترقيم 10 بعد 9؛ **لم تُشغّل بعد؛ انتظار CI.**

### المرحلة 3 — بيانات الاسم والمناسبة والتقويم
- [ ] إضافة اسم معتمد ووقت القول/المناسبة دون المساس بالنص الأصلي.
- [x] تعريف نموذج مناسبات منظم (حدث إسلامي/شهر هجري/تاريخ/مدى أيام/يوم أسبوع) مع مرجع مصدر اختياري.
- [x] إضافة مطابقة صريحة بين قواعد المناسبة ويوم التقويم؛ لا يتم استنتاج قواعد من النص الحر.
- [ ] ربط المطابقة بواجهة العرض والخطة اليومية والتنبيهات مع تفعيل اختياري.
- [ ] ربط آمن بالتقويم الهجري وبأوقات الصلاة؛ التمييز بين الحساب ورؤية الهلال.
- [ ] اختبارات المناطق الزمنية وتغير التاريخ الهجري وسياسة تأكيد الرؤية.

### المرحلة 4 — مركز إدارة الموسوعة
- [ ] شاشة بحث وتصفية تعرض الاسم، النص، المصدر، العدد الأصلي، الحالة التحريرية، المجموعات.
- [ ] شجرة مجموعات قابلة للفتح/الطي وتحديد متعدد.
- [ ] تحرير عدد مستقل لكل موضع مع بيان أصله/اجتهاديته.
- [ ] نقل/نسخ وإظهار الترقيم المحلي.
- [ ] معاينة قبل الحفظ وتراجع/استعادة آمن.

### المرحلة 5 — ترحيل التوافق والتكامل
- [ ] مطابقة عمود العدد الاجتهادي في ملف Excel الأصلي مع حقول JSON و`DhikrPlacement.repetition` وقيم التخزين القديمة.
- [ ] اعتبار قيم Excel التي أكد المستخدم أنه أدخلها يدويًا بيانات مستخدم مقصودة؛ عدم حذف أي قيمة 33 أو 7 أو غيرها.
- [ ] مطابقة ملف Excel الأصلي الفعلي (نسخة Dropbox المتاحة حاليًا V10 فقط) مع JSON V11؛ لا نملك حتى الآن ملف Excel موسومًا V11 في مجلد Dropbox الذي فُحص.
- [ ] التحقق مما إذا كانت أعداد Excel اليدوية قد سقطت عند توليد JSON V11، واستعادتها من مصدرها الصحيح دون الاعتماد على V10 بدل V11.
- [ ] ترحيل محافظ مع نسخة احتياطية واختبارات round-trip والتوافق مع الحزم القديمة.
- [ ] ربط المركز بالقوائم اليومية والستارة والفقاعة والودجات والخطة اليومية دون ازدواج مصدر الحقيقة.

### المرحلة 6 — التحقق والتسليم
- [ ] اختبارات Kotlin والوحدات وAndroid-test compilation وlint.
- [ ] مراجعة diff وCI على الرأس الدقيق.
- [ ] لا APK ولا اختبار جهاز إلا بعد إذن المستخدم.
- [ ] تقرير تسليم يذكر الملفات، التغييرات، الاختبارات، القيود، وروابط PR/CI.

## نتائج الفحص الأولي

- `AzkarEncyclopediaJsonImporter` يقرأ مصفوفة عضويات V11 ويولد مواضع مستقلة بالفعل.
- `DhikrContent` و`DhikrPlacement` منفصلان في حزمة المحتوى، وهذا أساس جيد للبنية المطلوبة.
- `DhikrPlacement.repetition` يحمل default/options/ijtihadiCount وعبارة المصدر، لكنه لا يمثل قواعد متعددة أو نطاقات قواعد.
- المستخدم أكد أن أعدادًا اجتهادية مثل 7 كانت موجودة عمدًا في ملف Excel الأصلي قبل إدخالها إلى التطبيق. لا يصح وصفها بأنها قيم اخترعها المستورد. نسخة JSON V11 المفحوصة تعرض `custom_count` فارغًا في كل من `master_items` و`by_sheet`؛ لذلك يلزم فحص ملف Excel الأصلي ومسار التحويل لتحديد أين توجد القيم وكيف تنتقل. كان parser بالفعل يضع fallback 7 عند غياب قيمة، لكنه أيضًا كان يتجاهل القيمة الصريحة كعدد فعلي. تم إصلاح المسار البرمجي الآن؛ تبقى مطابقة ملف Excel الأصلي مع JSON V11 مهمة لتحديد ما إذا كانت قيم المستخدم موجودة في ملف JSON.
- `SharedPreferencesDhikrPersonalizationRepository` يحفظ ترتيبًا وتحريرًا على مستوى dhikr ID، لا إعدادات عدّ مستقلة لكل placement.
- `CustomDhikrGroup` حاليًا يخزن قائمة IDs ولا يمثل شجرة مجموعات رئيسية/فرعية عامة؛ يجب ألا نخلط المجموعات المخصصة بتصنيف V11 دون تصميم موحد.

## المخاطر والضوابط

- لا تُفسر عبارة المصدر المركبة على أنها عدد واحد قسري.
- لا يُعد «موثوق» في ملف المستخدم تحققًا علميًا مستقلًا.
- لا تستخدم global IDs كترقيم ظاهر.
- لا تجعل نقل/نسخ موضع يكرر سجل الذكر القانوني.
- لا تصنّف الأعداد الاجتهادية التي أدخلها المستخدم في Excel على أنها اقتراحات آلية؛ حافظ على provenance، وافصلها عن أي fallback تقني يثبت وجوده بالدليل.
- لا تغيّر سلوك العدادات والجلسات أو التقويم ضمن PR واحد واسع؛ فصلها إلى دفعات مستقلة.

## سجل التقدم

- 2026-12-10: حفظ المواصفات في MemoryPlugin bucket «Azkar Project»، وفتح فرع مستقل. تمت مراجعة importer وcontent codec وcustom groups وpersonalization order. بدأ التنفيذ بمحرك قواعد الأعداد وعمليات المواضع.
- 2026-12-10: بعد توضيح المستخدم لمصدر الأعداد الاجتهادية، تم تعديل importer ليستخدم القيمة الصريحة من المصدر بدل تخزينها كنص فقط، وإلغاء fallback 7، وتعديل شاشة الذكر لتتعامل مع غياب العدد الاجتهادي دون اختراعه. أضيفت اختبارات regression.
- 2026-12-10: أضيف `SharedPreferencesIjtihadiCountRulesRepository` لتخزين القواعد والتجاوزات المستقلة لكل موضع، مع اختبارات Android للتخزين والاستعادة والتعارض وسلامة البيانات التالفة. لم يُربط بعد بواجهة المستخدم، وCI على الرأس النهائي لم يُحسم.


## تصحيح مصدر الأعداد الاجتهادية — 2026-12-10

أكد المستخدم أن أعدادًا اجتهادية مثل 7 أُدخلت يدويًا في ملف Excel الأصلي قبل استيراد V11. هذه قيم مقصودة ويجب الحفاظ عليها، وليست قيمًا افتراضية يجوز حذفها. الفحص الحالي لنسخة JSON يبين أن `custom_count` فارغ في سجلات `master_items` و`by_sheet`؛ لذلك لا يحسم وحده ما إذا كانت قيم Excel انتقلت إلى حقل آخر أو سقطت أثناء التحويل. الخطوة المطلوبة هي مقارنة ملف Excel الأصلي مع JSON ومسار importer ثم بناء ترحيل يحفظ القيم القديمة ويضيف محرك القواعد الجديد دون استبدالها.


## تحديث تكامل الأعداد — 2026-12-10

- تم ربط مصدر العدد الاجتهادي القديم مع المحرك الجديد على مستوى domain: عند غياب قاعدة مطابقة، تبقى القيمة الصريحة التي أدخلها المستخدم في ملف المصدر فعالة؛ وعند وجود قاعدة مطابقة تطبق القاعدة، وعند وجود تجاوز موضع يطبق التجاوز أولًا.
- تمت إضافة اختبارات للقيمة القديمة، ولتغلب القاعدة عليها، ولحالة عدم وجود عدد أصلي مع وجود قيمة اجتهادية صريحة.
- لا تزال القيم التي لا تظهر في JSON V11 بحاجة إلى مطابقة مع ملف Excel الصحيح؛ المتاح حاليًا في Dropbox ملف XLSX V10 وJSON V11 فقط.

## طبقة التخزين الدائمة — 2026-12-10

أضيف مخزن مستقل للقواعد الاجتهادية وتجاوزات كل موضع. القواعد تُحفظ بعد التحقق من عدم التعارض، وتُقرأ بعد التحقق من سلامة JSON. تجاوزات المواضع تُعدّل بعملية read-modify-write متزامنة عبر مثيلات repository، ويؤدي payload تالف إلى خطأ واضح مع الحفاظ على النص الخام بدل استبداله بقائمة فارغة. هذه الطبقة لم تُربط بعد بواجهة المستخدم أو بمسارات العد الفعلية.

## نطاق قواعد المجموعات الهرمية — 2026-12-10

تستقبل عملية التقييم معرفات موضع العرض للمجموعة الأم والمجموعة الفرعية معًا. قاعدة المجموعة الأم تنطبق على العناصر داخل فروعها، ويمكن لقاعدة أكثر تخصيصًا على subgroup أن تتغلب عليها. أضيفت اختبارات وحدات واختبارات تخزين لهذه الأولوية.

- [x] إضافة helper في repository لنسخ العدد الفعلي الحالي إلى موضع جديد كـoverride مستقل، بحيث لا يتغير بتعديل الموضع الأصلي. ما زال استدعاؤه من مسار النسخ الفعلي pending.


## تدقيق المصدر الأصلي — توضيح 2026-12-10

- ملف GitHub `azkar-encyclopedia-v11.source.json` يعلن داخليًا V11 ويحتوي 291 سجلًا، لكن كل قيم `custom_count` المفحوصة فارغة.
- ملف Dropbox المسمى V11 JSON عنوانه الداخلي V10، ويحتوي أيضًا 291 سجلًا و`custom_count` فارغًا.
- ملف Excel المتاح في Dropbox هو V10 فقط؛ لم يظهر ملف V11 XLSX في Dropbox أو Library.
- المستخدم أكد أن أعدادًا مثل 7 كانت مدخلة يدويًا في ملف Excel الأصلي قبل إدخال التطبيق. هذه القيم لا تُستنتج من JSON الفارغ ولا يجوز استبدالها بقيم مولدة. لا نستخدم V10 بدل V11؛ نطلب ملف V11 الأصلي عند مرحلة المطابقة/الترحيل فقط.


## تحديث التنفيذ — ربط واجهة الأعداد — 2026-12-10

- [x] إضافة محرر قواعد شرطية في إعدادات المجموعات، مع نطاق عام أو مجموعات/مجموعات فرعية محددة وحفظ دائم.
- [x] ربط تقييم الأعداد الاجتهادية في MainActivity بالمحرك الجديد مع الحفاظ على التخصيصات القديمة للمجموعات.
- [x] إضافة واجهة بحث وتخصيص عدد مستقل لكل موضع من مواضع الذكر، مع حفظ/إزالة override وتحديث هدف العد والخطة اليومية دون تغيير التقدم.
- [x] إظهار العدد الأصلي وعبارة التكرار الواردة في المصدر على بطاقة الذكر، مع توضيح صريح عندما يكون الهدف الحالي اجتهاديًا.
- [ ] ربط عملية نسخ الموضع الفعلية بمساعد snapshot العدد الفعلي؛ لم يُنفذ مسار النقل/النسخ في الواجهة بعد.
- [ ] اختبار CI على الرأس الحالي؛ لا تُعتبر النتائج السابقة صالحة للرأس الجديد.


## Latest implementation status — 2026-12-10

### Completed in PR #98 (not merged)
- [x] Settings UI for global and scoped conditional ijtihadi rules, persistent storage and conflict validation.
- [x] Searchable per-placement override editor; active target and linked Daily Plan target refresh without resetting progress.
- [x] V11 membership matrix includes parent sections, existing subgroups and general collection; supports adding new parent groups and subgroups.
- [x] Checkbox semantics: keep source + select destination to copy; remove source + select destination to move.
- [x] Per-row source placement selection; show and snapshot the actual active source target when available, otherwise use the persistent resolver. Each destination placement receives an independent override snapshot.
- [x] Local destination numbering; additions ordered by selected source placement's local position.
- [x] XLSX and JSON import of `timingNoteAr`; display on cards/Focus Mode; device-only personal editing and persistence.
- [x] Explicit source titles preserved; unnamed records use `ذكر رقم N` based on placement position rather than global source ID.
- [x] Regression tests for XLSX/JSON occasion metadata and local numbering, plus Android persistence/backward compatibility test for personal timing edits.

### Structured occasion trigger foundation — 2026-12-10
- [x] Added typed trigger rules for named Islamic events, Hijri months, exact Hijri dates, inclusive Hijri day ranges and ISO weekdays.
- [x] Added a pure matcher that selects only placements carrying an explicit structured trigger.
- [x] Added backward-compatible content-package JSON encode/decode and source importer support; free-text timing notes remain unchanged and are never heuristically converted.
- [x] Added unit coverage for event/date/month/range/weekday matching, validation and JSON round-trip/import.
- [ ] Add reviewed trigger mappings to source content; none are auto-inferred from legacy prose.
- [ ] Connect matching results to the optional occasion center, upcoming-event preview, Daily Plan suggestions and reminders.

### Still pending
- [ ] Structured Hijri date/month/event trigger model and automatic surfacing of occasion adhkar.
- [ ] Explicit moon-sighting confirmation; calculated calendar dates must not be described as verified physical sightings.
- [ ] Exact V11 workbook-to-JSON reconciliation; do not substitute V10 or infer missing user-authored counts.
- [ ] Integrate confirmed day-boundary choices (midnight/Fajr/Maghrib) into one canonical day ID used by plans, stats, sessions and reminders.
- [ ] Exact-head CI completion for latest source; no APK/Release, device acceptance or merge.


## 2026-12-10 — Exact-head CI and screen audit checkpoint

- Verified PR #98 head `94f11b92e50fff04b5f99354cf891991c77d9310` on `feature/dhikr-encyclopedia-management-2026-12-10`; PR remains Draft/open/unmerged.
- Exact-head Actions run #48610934682 completed successfully. The stable Debug keystore verification job and the Kotlin/unit tests/Android-test compilation/Kotlin compilation/lint/Quran-source validation job both passed. The Debug APK job was **skipped** by workflow configuration; this is not an APK build or device test.
- UI audit: the content-draft workflow contains a working V11 membership matrix for parent groups/subgroups, multi-membership, add-group/subgroup, move/copy, local numbering and active-count snapshots. It is not yet a unified day-to-day encyclopedia management screen.
- Settings > الأذكار والعداد has persisted global count/completion/card metadata and counter-feedback controls. Settings > المجموعات includes group targets/rules and custom-group controls; Settings > كل ذكر currently provides search and per-item count customization, not full canonical text/name editing or full placement-level edit/reorder management.
- The current MainActivity has no call to `HijriOccasionMatcher` and no `occasionTriggers` UI binding. Structured trigger model/matcher/codec/importer/tests exist, but the standalone current/upcoming occasion screen and opt-in Daily Plan suggestions remain unimplemented.
- Next implementation order: (1) finish a unified encyclopedia management surface with safe canonical text/title edits and placement-level operations, preserving IDs/progress/provenance; (2) build the occasion center using the existing calendar-day provider/model after locating the authoritative calendar integration; (3) add opt-in Daily Plan suggestions only after explicit user confirmation. No free-text timing heuristics, silent plan edits, APK/Release, device test, merge, or identity/signing changes.


## 2026-12-10 — Safe staged record editor (first management-screen slice)

- Added an edit action to each canonical record in Content Management > record review.
- The editor allows changes to Arabic title, body, virtue and reference, validates non-empty title/body, and saves through `LocalContentRepository.reviseStaged` as a new draft revision.
- It preserves the canonical record ID, provenance, editorial status, repetition data, all placements, placement counts and device-local counter progress. It increments the record's own revision and does not edit the bundled V11 source asset or auto-approve content.
- After saving, the UI returns to record review and refreshes the draft revision pointer; cancel leaves the draft unchanged.
- Commit: `f534c4c480d7d9a13649efaa32f390bb034a94f3`. Exact-head CI run #48619494812 was created and is pending at this checkpoint; no test/build success is claimed yet. No APK, device test, release, or merge.
- Remaining work: unify daily management (search/filter and hierarchy/placement editing outside the content-draft workflow), then implement the standalone Hijri occasions screen and explicit Daily Plan opt-in integration.


## 2026-12-10 — Editor error feedback and verification state

- Follow-up code commit `7c0d7758e76aab1d877280cd18f366b743bf438f` displays save/validation failures inside the staged record editor instead of leaving the user without visible feedback.
- The PR head now points to this commit. A workflow lookup for this exact head returned no run; the earlier run #48619494812 for commit `f534c4c480d7d9a13649efaa32f390bb034a94f3` was cancelled and returned no jobs. Therefore this implementation is committed but **not yet CI-verified**.
- No build, APK, device test, release, or merge is claimed.


## 2026-12-10 — Upcoming Hijri occasion resolution foundation

- Added `IslamicCalendarEngine.dayFor(date, offsetDays)` to provide a single calendar-day value containing the Gregorian date/weekday, adjusted Hijri date, and computed named-event marker.
- Added `HijriOccasionOccurrenceResolver.upcoming(...)` to scan a bounded 1–366 day window and return only dates with placements matched by explicit structured `occasionTriggers`.
- Free-text `timingNoteAr` remains display-only and is not parsed or used to infer occasions.
- Added unit tests for adjusted day resolution, explicit month/date matching, free-text exclusion and window validation.
- Code commit: `98322b81bcbd072fd2cb19f29f7334208e4b9382`. Exact-head CI was not yet available at documentation time.
- This is domain groundwork only: the standalone occasions screen, reviewed V11 trigger mappings, moon-sighting confirmation, and opt-in Daily Plan suggestions remain pending. No APK, device test, Release or merge.


## 2026-12-10 — First Hijri occasions screen slice

- Added a standalone Hijri occasions screen reachable from Settings > الأذكار والعداد.
- The screen displays today's adjusted Hijri date, upcoming named calendar markers and explicitly trigger-linked adhkar within a 90-day window.
- Added a persisted user-adjustable calendar offset from -2 to +2 days. The UI clearly states that the calculated date is not physical moon-sighting confirmation.
- Carried each placement's structured `occasionTriggers` into the display model; legacy `timingNoteAr` remains display-only.
- Files: `MainActivity.kt`, new `HijriOccasionsScreen.kt`; domain resolver and tests are in the preceding commit.
- Commit: `4c10d77b92a1302e360fe311a7e9265288ce8551`. Exact-head workflow run #48622135087 was pending at this checkpoint; no successful build/test is claimed.
- Still pending: reviewed source-backed occasion mappings, explicit moon-sighting confirmation/provider choice, event-level details/content references, and opt-in Daily Plan suggestions/reminders. No APK/Release, device test or merge.


## تحديث التنفيذ — إتاحة الإدارة وإعادة تسمية المجموعات — 2026-12-10

- [x] إظهار مدخل مباشر من Settings > الأذكار والعداد إلى «إدارة موسوعة الأذكار ومراجعة السجلات».
- [x] إصلاح الرجوع من شاشة الإدارة إلى مركز إعدادات الأذكار بزر الشاشة وزر الرجوع الخاص بالنظام.
- [x] تحرير السجل القانوني داخل مسار مراجعة المسودة: الاسم/العنوان، النص، الفائدة، المصدر والتخريج؛ الحفظ ينشئ مراجعة جديدة ولا يعتمدها تلقائيًا.
- [x] إعادة تسمية المجموعة الرئيسية أو الفرعية من رأس عمودها في مصفوفة العضويات؛ الاسم الجديد يُحفظ عند تأكيد حفظ المصفوفة، مع الحفاظ على IDs والمواضع وأعدادها.
- [x] منع إعادة تسمية «المجموعة العامة» لأنها ليست قسمًا ذا sectionId مستقلًا.
- [ ] توفير واجهة موسوعة يومية مستقلة عن استيراد ومراجعة المسودات، تشمل البحث والتصفية وشجرة المجموعات.
- [ ] إضافة إعادة ترتيب مواضع الذكر داخل كل مجموعة بترقيم محلي مستقر.
- [ ] إضافة ترتيب دائم للمجموعات الرئيسية والفرعية؛ لا يوجد حقل ترتيب مستقل للمجموعات في النموذج الحالي، فلا نستخدم ترتيبًا شكليًا غير محفوظ.
- [ ] استكمال محرر العدد لكل موضع مع عرض مصدر العدد الأصلي/الاجتهادي ضمن شاشة الإدارة الموحدة.
- [ ] مراجعة تغييرات الأسماء/العضويات في preview قبل اعتماد الحزمة، واختبار round-trip وحفظ IDs/التقدم.

### التحقق على الرأس الحالي
- Commits واجهة الإدارة وإعادة التسمية: `e087f6ae0060ddcfb60a453d8615405343cfbf10`, `58df74234b10def8b3b650ae28f4b707f717d7e0`, `facb783637400b3e2e266af9b325aff955d1050b`, `6f75c70c38d54e7c44038164b39e174f264ba987`, `c551b3e7fe068ea1eb7ea572a01df05f35187f00`.
- PR #98 ما زال Draft ومفتوحًا.
- Actions run [#48628319264](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48628319264) قيد الانتظار؛ لم تُعلن نتيجة Kotlin أو الاختبارات أو lint بعد.
- لا APK ولا Release ولا اختبار جهاز ولا دمج.


## تحديث التنفيذ — إعادة ترتيب الأذكار داخل كل مجموعة — 2026-12-10

- [x] إضافة زري ↑/↓ لكل عضوية محددة في مصفوفة التوزيع؛ يمكن أن يكون للذكر ترتيب مختلف في كل مجموعة رئيسية أو فرعية.
- [x] حفظ الترتيب في `DhikrPlacement.position` المحلي للمجموعة عند تأكيد «حفظ التوزيع والأعداد».
- [x] الحفاظ على معرّف الموضع الحالي عند إعادة الترتيب، وعدم تغيير override العدد المرتبط به؛ المواضع المنسوخة تظل بمعرفات جديدة ولقطة عدد مستقلة.
- [ ] حفظ ترتيب أعمدة المجموعات الرئيسية والفرعية؛ يتطلب حقل ترتيب مستقلًا متوافقًا في schema وJSON codec والاستيراد.
- [ ] اختبار round-trip لترتيب مواضع كل مجموعة والتأكد من عدم تداخل ترتيب مجموعتين.
- Commit التنفيذ: `bb9f8127176abad89909babdbd07fbc3c20b87b5`؛ توضيح الإرشادات: `a24f9356baac48fc5e9b6091c77a623895547527`.
- PR #98 لا يزال Draft ومفتوحًا؛ Actions run [#48628898194](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48628898194) قيد الانتظار. لا APK ولا Release ولا اختبار جهاز ولا دمج.


## تحديث التنفيذ — السحب والإفلات لترتيب المجموعات والأذكار — 2026-12-10

- [x] استبدال أسهم ↑/↓ بمقبض سحب وإفلات للذكر داخل كل مجموعة؛ ترتيب الذكر مستقل بين المجموعات.
- [x] إضافة سحب وإفلات لأعمدة المجموعات؛ المجموعة الرئيسية تتحرك مع مجموعاتها الفرعية كوحدة واحدة، والمجموعة الفرعية لا تنتقل إلا بين أشقائها تحت الأب نفسه.
- [x] إضافة `groupOrder` الاختياري إلى نموذج الحزمة وSchema v1 والتحقق الصارم وJSON codec، مع دعم الحزم القديمة التي لا تحتوي الحقل.
- [x] حفظ ترتيب المجموعات وترتيب مواضع الأذكار معًا في مراجعة مسودة جديدة، مع الحفاظ على معرّفات المواضع وأعدادها وتقدم المستخدم.
- [ ] فحص CI على الرأس الحالي، ثم اختبار Round-trip لترتيب المجموعات والعضويات. فشل التشغيل السابق #48629076357 بسبب نطاق Dialog إعادة التسمية؛ تم إصلاح موضع الـ Dialog لكن لا تُعد النتيجة متحققة قبل تشغيل CI جديد.
- لا APK/Release ولا اختبار جهاز ولا دمج.



## تحديث متوازٍ — تثبيت وتحسين الأداء واستكمال المسارات — 2026-12-10

### التحسين والأداء
- [x] إزالة بحث `indexOf` المتكرر من مقارن ترتيب الأذكار الشخصية؛ أصبح الفرز مستقرًا باستخدام الفهرس الأصلي في O(n log n).
- [x] بناء فهارس مواضع الموسوعة حسب القسم، ونطاق المجموعة/المجموعة الفرعية، ومعرّف الذكر، ومعرّف الموضع؛ وإعادة استخدامها في مصفوفة التوزيع والنسخ والحفظ.
- [x] حفظ إسقاطات ترتيب المجموعات والبحث والاختيارات المرتبة للمصادر باستخدام `remember`.
- [x] تجميع الأذكار حسب القسم والفرع مرة واحدة في إعدادات المجموعات بدل عمليات المسح المتكررة.
- [x] تقليل نطاق فحص المناسبات إلى الأذكار ذات قواعد تقويمية صريحة قبل فحص نافذة 90 يومًا.
- [ ] إجراء مراجعة أداء أوسع على بقية MainActivity، ثم قياس فعلي على الهاتف والتابلت بعد توفر build صالح؛ لم يتم قياس زمن/ذاكرة على جهاز بعد.

### مركز إعدادات الأذكار
- [x] جرد الأقسام الحالية: العدد الافتراضي، الأعداد الاجتهادية، اكتمال الذكر وإظهاره، محتوى البطاقة، استجابة العداد، إعدادات المجموعات، إعدادات كل ذكر.
- [ ] تدقيق كل خيار حتى مصدره وحفظه وسلوكه الفعلي، وإكمال العناصر الناقصة دون تغيير سلوك العد أو تقدم الخطة.
- [ ] مراجعة تجربة الاستخدام على الهاتف والتابلت وRTL.

### إدارة الموسوعة اليومية
- [ ] إنشاء سطح مستقل للتصفح اليومي والبحث والتصفية وشجرة المجموعات.
- [ ] ربط تحرير النص/العنوان/الفائدة/المصدر بمراجعات آمنة تحفظ IDs والمواضع والأعداد والتقدم.
- [ ] إتاحة إدارة العضويات والترتيب والسحب والإفلات من سطح الإدارة اليومي، مع إبقاء اعتماد المحتوى منفصلًا.

### المناسبات والخطة اليومية
- [x] شاشة مناسبات تعرض التاريخ الهجري المحسوب والمناسبات القادمة والروابط الصريحة الموجودة فقط.
- [ ] إضافة واجهة ربط صريحة يراجعها المستخدم للمناسبات والذكور؛ لا استنتاج من `timingNoteAr` ولا تعديل V11 تلقائيًا.
- [ ] إضافة اقتراحات للخطة اليومية اختيارية وبموافقة المستخدم فقط؛ لا تعديل تلقائي للمهام الحالية أو تقدمها.

### التحقق
- فشل CI run #48634564610 في Android-test compilation بسبب عدم تمرير `groupOrder` في اختبار قديم؛ تم إصلاح توقيع المستودع افتراضيًا وإضافة assertion لحفظ الترتيب.
- [ ] انتظار CI جديد على الرأس الحالي قبل اعتبار أي من التغييرات الأخيرة متحققًا.
- لا APK/Release ولا اختبار جهاز ولا دمج.
