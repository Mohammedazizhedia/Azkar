# خارطة طريق المصحف — Mushaf Product & Engineering Roadmap
**آخر تحديث:** 2026-12-08  
**المرجع التنفيذي:** [البرومبت الرئيسي — المصحف](المصحف.md)  
**حالة التنفيذ الفنية:** [MUSHAF_INTEGRATION_STATUS.md](quran/MUSHAF_INTEGRATION_STATUS.md)  
**المستودع:** https://github.com/Mohammedazizhedia/Azkar  
**المتابعة الأساسية:** [Issue #5 — Quran / Mushaf integrity and offline reader audit](https://github.com/Mohammedazizhedia/Azkar/issues/5)

> هذه خارطة عمل حية. علامات الإنجاز لا تعني الشيء نفسه: «مصدر موجود» غير «اختبار ناجح»، وغير «تم التحقق على جهاز»، وغير «اعتماد المستخدم».

## مقياس الحالة

- [x] موجود في المصدر الحالي بحسب مراجعة المستودع.
- [~] موجود جزئيًا أو توجد اختبارات مصدرية لم يثبت تشغيلها بعد.
- [ ] غير منفذ أو غير متحقق.
- [!] محجوب بمصدر/ترخيص/قرار/اختبار خارجي.
- **لا تُحوّل [~] أو [!] إلى [x] إلا بعد تسجيل الدليل.**

## ملخص خط الأساس — 2026-12-08

### موجود في المصدر (لا يعني قبولًا نهائيًا)
- قارئ آيات قائم على `LazyColumn` مع استيراد حزمة ZIP يختارها المستخدم عبر Android Document Picker.
- تحقق من بيانات المصدر والترخيص والملفات المطلوبة والبصمات SHA-256 وأعداد السور والآيات والصفحات، مع backup/rollback أثناء استبدال الحزمة.
- عقود لحفص/الرسم العثماني، وفهرسة 114 سورة و6,236 آية و604 صفحات و30 جزءًا وفق بيانات الحزمة.
- حفظ آخر صفحة، بحث أوفلاين، سجل بحث محدود، وعلامات مرجعية محلية.
- ثيمات الورق: متوافق مع التطبيق، كريمي، أبيض، سيبيا، ليلي؛ ومفاتيح التجويد والكلمات الصعبة.
- دعم اختياري لنطاقات التجويد الموثقة والتحقق من مواضع UTF-16 الدقيقة.
- عقود معاني الكلمات والتفسير والترجمة، لكن لا يعني وجودها أن الحزم مثبتة.
- محرك ورد متتابع، محلل أهداف السور/الأجزاء/الأحزاب/نطاق الصفحات، وربط مهمة القرآن بالخطة اليومية والقارئ.
- حفظ تقدم صفحات مفتوحة لكل مهمة/تاريخ، والعودة إلى الخطة الأصلية بعد إغلاق القارئ.
- مستودع خواطر محلي وواجهة إنشاء/تعديل/حذف، لكنه غير مشفر حاليًا.

### غير متوفر أو غير مثبت حتى الآن
- [!] لا توجد حزمة قرآن كاملة موثقة ومقبولة ومثبتة في التطبيق وفق الأدلة الحالية.
- [!] لا توجد أصول صفحات مصحف المدينة الرسمية/المطابقة المرخصة ضمن ملفات Dropbox التي تمت مراجعتها.
- [!] لا توجد حزمة تجويد أو معاني كلمات أو تفسير أو أسباب نزول أو ترجمة أو تسجيلات تلاوة مثبتة وموثقة.
- [ ] وضع الصفحة التقليدية المطابق لمصحف المدينة؛ القارئ الحالي يعرض بطاقات آيات وليس محرك صفحات مصورة/مصفوفة حقيقية.
- [ ] واجهة كاملة لإدارة وتنزيل الحزم الجزئية.
- [ ] ربط ورد القرآن بويدجت Glance.
- [ ] تشفير الخواطر قبل أي نسخ احتياطي أو مزامنة.
- [ ] تشغيل اختبارات المصحف على أحدث HEAD وقبول فعلي على الهاتف والتابلت.
- [ ] التحقق البصري من تشكيل النص وبطاقات المشاركة والخطوط على أجهزة فعلية.

## المرحلة 0 — خط الأساس والتدقيق
- [x] مراجعة المحادثات السابقة والمتطلبات المعروفة.
- [x] مراجعة ملفات Dropbox الأربعة في `/AZKAR/Elmoshaf` ومقارنة الفكرة بالكود الحالي.
- [x] مراجعة مستودع GitHub وIssue #5 وتعليقاتها ومواصفات الحزمة والتفاعل والبحث والتفسير.
- [x] إنشاء البرومبت التنفيذي الرئيسي وخارطة الطريق المستقلة.
- [ ] إكمال مصفوفة فجوات على مستوى كل شاشة وعقد ومستودع واختبار.
- [ ] تثبيت SHA مرجعي لكل دفعة تنفيذ لاحقة.

**بوابة الخروج:** تقرير يحدد الموجود والناقص والمتعارض والمقيد بالترخيص، مع خطة تغييرات دقيقة دون استبدال غير مبرر.

## المرحلة 1 — حوكمة النص القرآني والحزم
- [x] تعريف تنسيق ZIP v1 وحقول manifest والمصادر والترخيص والبصمات.
- [x] تحقق بنيوي من أسماء الملفات والحجم والعدد والترتيب والتكرار والصفحات.
- [x] آلية حماية الحزمة السابقة عند فشل التثبيت.
- [ ] اختيار مصدر corpus محدد وإصدار محدد، مع حفظ نسخة الترخيص كاملة.
- [ ] الحصول على checksum مرجعي موثوق خارج الحزمة.
- [ ] تدقيق 6,236 آية و114 سورة وقواعد البسملة وحدود السور والتسلسل دون تعديل.
- [ ] تدقيق mapping الصفحات 1–604 والأجزاء والأحزاب والأرباع على المصدر المعتمد.
- [ ] إضافة اختبارات corpus كاملة وfixtures معروفة البصمة.
- [ ] اختبار فشل الحزمة وrollback على Android حقيقي.

**بوابة الخروج:** تقرير سلامة corpus يثبت المصدر والرواية والرسم والترخيص والاكتمال، دون أي تصحيح آلي للنص.

## المرحلة 2 — تجربة القارئ التقليدي والآيات التحليلية
- [~] قارئ الآيات الحالي وحالة العرض والإعدادات موجودة.
- [ ] تصميم واعتماد خريطة الشاشة وأدوات التحكم المختصرة.
- [ ] بناء Classic Page Mode باستخدام صفحات/خط/تخطيط مرخص ومطابق.
- [ ] بناء Analytical Ayah Mode بصياغة بصرية واضحة.
- [ ] تبديل سلس يحافظ على موضع السورة والآية.
- [ ] الانتقال بالسحب والأزرار والصفحة/السورة/الآية.
- [ ] حفظ واستعادة آخر موضع قراءة بعد process death.
- [ ] اختبار العرض على هاتف وتابلت ووضع أفقي/رأسي.

**بوابة الخروج:** وضعان حقيقيان، دون توليد تخطيط مصحف زائف من التفاف النص.

## المرحلة 3 — الفهرس والبحث والمكتبة الشخصية
- [x] بحث نصي أوفلاين في الحزمة المثبتة مع تطبيع بحث منفصل.
- [x] سجل بحث محلي وعلامات مرجعية محلية.
- [~] فلاتر البحث موجودة في domain لكن واجهة الفلاتر الكاملة غير مثبتة.
- [ ] إظهار نتائج بحث مع موضع الآية الدقيق وتحديد الكلمة المطابقة.
- [ ] إكمال فلاتر السورة/الصفحة/الجزء.
- [ ] تسميات العلامات والمجلدات والملاحظات وسجل القراءة.
- [ ] بحث جذور/صرف عند توفر مصدر مرخص فقط.
- [ ] اختبارات عدم تغيير النص الأصلي عند البحث أو العرض أو المشاركة.

**بوابة الخروج:** وصول سريع ودقيق، وحفظ مستمر دون تغيير النص.

## المرحلة 4 — التجويد ومعاني الكلمات والتفسير
- [x] دعم schema لنطاقات التجويد الموثقة ومفتاح الإظهار/الإخفاء.
- [x] عقود معاني الكلمات وبيانات المصدر والترخيص.
- [x] إعدادات اختيار التفسير.
- [!] لا توجد حزم مثبتة للبيانات الداعمة حتى الآن.
- [ ] توفير حزمة تجويد مرخصة والتحقق من كل موضع.
- [ ] توفير قاموس غريب القرآن مع spans مطابقة للنص.
- [ ] توفير تفاسير ابن كثير والطبري والسعدي والميسر بطبعات محددة مرخصة.
- [ ] تنفيذ Bottom Sheet للتفسير مع اسم الطبعة والمصدر.
- [ ] إضافة أسباب النزول والقراءات والترجمة عند تحقق المصدر والترخيص.
- [ ] فصل كل حزمة وإتاحتها للتنزيل الاختياري.

**بوابة الخروج:** لا يظهر أي معنى أو تفسير أو لون تجويد كمتاح إلا إذا ثبت مصدره وحزمته.

## المرحلة 5 — التفاعل والمشاركة والخواطر
- [~] مشاركة آية وبنية بطاقة مشاركة أولية موجودة.
- [~] خواطر شخصية محفوظة محليًا بمستودع SharedPreferences غير مشفر.
- [ ] ضبط الإيماءات الثلاث المنفصلة: نقرة الكلمة، ضغط الكلمة، ضغط الآية.
- [ ] قوالب مشاركة متعددة مع معاينة قبل Android Sharesheet.
- [ ] ضمان Arabic shaping والتشكيل وعدم قص أو تغيير النص.
- [ ] إضافة آية لمجموعة أذكار موجودة مع المرجع الثابت.
- [ ] تحديد متعدد للآيات والإجراءات الجماعية.
- [ ] تشفير الخواطر وحمايتها قبل السماح بالنسخ الاحتياطي أو المزامنة.
- [ ] اختبارات بصرية على أجهزة فعلية وخط مرخص.

**بوابة الخروج:** تفاعل مفهوم وآمن، مع بقاء نص الآية ومرجعها دون تغيير.

## المرحلة 6 — محرك الورد والختمة
- [x] محرك ورد متتابع مع الالتفاف الصريح والتحقق من ترتيب corpus.
- [x] محلل نطاقات السورة والجزء والحزب والصفحات.
- [x] نماذج جدول متغير وثابت وأيام أسبوع.
- [~] توجد قوالب أولية للملك والواقعة يوميًا، الكهف الجمعة، والبقرة السبت والثلاثاء.
- [ ] دعم نطاقات آيات مخصصة وقوالب ورد مختلطة.
- [ ] إدارة الختمة بالتاريخ والوتيرة والتعديل الآمن.
- [ ] اختبار التقدم عبر نهاية المصحف وحدود السور والصفحات.
- [ ] منع تقدم المؤشر عند مجرد فتح الورد.
- [ ] معالجة التأخر والتوقف وإعادة الجدولة دون فقد السجل.

**بوابة الخروج:** محرك موثوق، قابل للتخصيص، لا يخترع موضعًا ولا يحتسب فتح الصفحة قراءة مؤكدة.

## المرحلة 7 — Daily Plan والتنبيهات والويدجت
- [x] فتح مهمة القرآن من Daily Plan إلى القارئ مع نطاقها.
- [x] حفظ صفحات مفتوحة فريدة لكل مهمة وتاريخ.
- [x] العودة إلى خطة المصدر بعد الخروج من القارئ.
- [~] التقدم الحالي يعكس الصفحات المفتوحة فقط، وليس إثبات القراءة.
- [ ] تسمية التقدم بوضوح وإضافة خيارات إقرار/جلسة قراءة إن اعتمدت.
- [ ] منع تكرار مهام القرآن عند توليد خطة اليوم والغد.
- [ ] مزامنة تغيير جدول الورد مع التنبيهات الموجودة دون Scheduler موازٍ.
- [ ] إضافة مهام القرآن إلى Widget Studio / Glance مع عزل إعدادات كل Widget.
- [ ] اختبار deep links والتاريخ والمهمة وإعادة التشغيل على launcher فعلي.
- [ ] توثيق خطة ويدجت HarmonyOS native منفصلة.

**بوابة الخروج:** تكامل دقيق مع الخطة والويدجت دون ازدواجية أو ادعاء إنجاز غير صحيح.

## المرحلة 8 — مدير الحزم والأوفلاين والأداء
- [~] استيراد ZIP يدوي للحزمة الأساسية.
- [ ] مدير موحد للحزم الاختيارية والجزئية.
- [ ] تنزيل واستكمال وإيقاف وإعادة محاولة مع توضيح المساحة.
- [ ] فحص الترخيص والبصمات قبل التفعيل.
- [ ] rollback آمن عند فشل التحديث.
- [ ] حالة واضحة لكل حزمة.
- [ ] اختبار استخدام المصحف بعد قطع الإنترنت.
- [ ] قياس الذاكرة وزمن فتح الصفحة والبحث وحجم التخزين.

**بوابة الخروج:** استخدام مستقر دون إنترنت، مع إدارة واضحة للمحتوى.

## المرحلة 9 — الخصوصية والأمان واستمرارية البيانات
- [~] الخواطر محفوظة محليًا، لكنها غير مشفرة.
- [ ] تصميم نموذج بيانات/تشفير للخواطر وسجل القراءة.
- [ ] تشفير قبل backup/sync.
- [ ] اختبارات ترقية وإعادة تشغيل واستعادة وفشل ترحيل.
- [ ] تدقيق صلاحيات التطبيق ومصادر الملفات.
- [ ] منع فقد العلامات والخواطر والورد وآخر موضع عند تحديث الحزم.
- [ ] اختبار عدم المساس بعدادات الأذكار ومفضلاتها وملاحظاتها ومجموعاتها.

**بوابة الخروج:** تحديثات آمنة، وبيانات المستخدم محفوظة ومحمية.

## المرحلة 10 — الجودة والقبول والتسليم
- [ ] تشغيل اختبارات وحدة المصحف على أحدث HEAD.
- [ ] تشغيل lint وcompile والتحقق الآلي.
- [ ] تنفيذ اختبارات instrumentation المتاحة.
- [ ] مراجعة RTL وLight/Dark وتكبير الخط وTalkBack.
- [ ] قبول فعلي على Huawei MatePad 2023 وهاتف Android متاح.
- [ ] اختبار offline بعد تثبيت الحزم.
- [ ] إرفاق الأدلة والنتائج لكل بند.
- [ ] اعتماد المستخدم للشاشات والتجربة النهائية.
- [ ] بعد تفويض مستقل: بناء Debug APK/ZIP والتحقق من التوقيع والبصمة والنسخة.

**بوابة الخروج:** قبول تقني وشرعي ومصدري وتجريبي، وليس مجرد نجاح Gradle.

---

## قرارات ثابتة لا تُكسر

1. لا تغيير للنص العثماني ولا توليد نص قرآني.
2. لا مصادر أو تراخيص مفترضة.
3. لا نسخ للكود القديم من Dropbox بالجملة.
4. لا مخازن أو إعدادات أو قواعد بيانات مكررة.
5. لا فقد لبيانات الأذكار أو المستخدم.
6. لا ادعاء اكتمال لمادة غير مثبتة.
7. لا اعتبار فتح الصفحة قراءة.
8. لا بناء APK أو تغيير إصدار دون تفويض مستقل.
9. Android Glance ليس HarmonyOS native.
10. تحديث هذه الخارطة بعد كل دفعة مع commit ونتيجة تحقق حقيقية.

## سجل الإنجاز

| التاريخ | الإنجاز | الدليل | الحالة |
|---|---|---|---|
| 2026-12-08 | مراجعة المحادثات وDropbox وGitHub وتجميع خط الأساس | Dropbox `/AZKAR/Elmoshaf`، Issue #5، وثائق Quran | تمت المراجعة |
| 2026-12-08 | إعداد البرومبت التنفيذي وخارطة الطريق | هذا الملف و`المصحف.md` | بانتظار مراجعة PR |

---

## استراتيجية التميز وتجربة المنافسة — تحديث 2026-12-08

### ما الذي نقتبسه من السوق؟
- من Quran for Android: صفحات مدنية واضحة، انتقال صفحات، دعم التابلت والأفقي، bookmarks/tags، بحث، تلاوة مع إبراز الآيات.
- من Quran.com Study Mode: دراسة آية في لوحة مركزة مع معنى الكلمات والتفسير والتأملات والعودة لنفس موضع القراءة.
- من Ayat: تعدد الروايات/أنماط المصحف عند توافر مصادر موثقة، تكرار الآيات، تنقل بالسورة والآية والجزء والصفحة، التفاسير والإعراب.
- من Tarteel: إخفاء الآيات، اختبارات الحفظ، أهداف المراجعة وتحليل التقدم؛ قدرات الصوت والذكاء الاصطناعي تبقى اختيارية ومشروطة بإثبات الدقة والخصوصية.
- من منظومة Quran.com: تدوين غني، تدبر مرتبط بالآيات، حفظ موجّه، تعلم جماعي؛ نستفيد من قيمة التعلم دون إضافة تشتيت اجتماعي إلى شاشة المصحف.

**مصادر المنتج الرسمية:**  
- https://android.quran.com/  
- https://quran.com/en/product-updates/new-study-mode-on-quran-com  
- https://play.google.com/store/apps/details?id=sa.edu.ksu.Ayat  
- https://support.tarteel.ai/en/articles/12267535-can-i-use-tarteel-for-free  
- https://support.tarteel.ai/en/articles/12414460-what-features-do-i-unlock-with-tarteel-premium  
- https://quran.com/ar/apps

### القيمة المضافة المستهدفة في أذكار
1. **Quran-to-Life Loop:** تحويل آية أو نطاق إلى عنصر في المكتبة الشخصية أو مهمة/تذكير في Daily Plan، مع المرجع الثابت ومنع التكرار وإمكانية التراجع.
2. **One Daily Journey:** تكامل ورد القرآن والأذكار والمهام اليومية في مسار واحد، وإعادة فتح المهمة في موضعها الصحيح.
3. **Context-preserving Study:** فتح التفسير والمعاني والخواطر في لوحة فوق القارئ والعودة إلى نفس الموضع دون فقد السياق.
4. **Reflection Workspace:** ملاحظات خاصة ووسوم ومجلدات مرتبطة بالآيات، محلية أولًا ومحمية، دون عرضها كتفسير.
5. **Adaptive Session Coach:** اقتراح جلسة قصيرة وفق الوقت المتاح والورد المتبقي، دون ضغط نفسي أو gamification مبالغ.
6. **Tablet Companion Layout:** قارئ رئيسي ولوحة دراسة جانبية على التابلت، وقارئ أحادي العمود على الهاتف.
7. **Trust Center:** شفافية المصدر والإصدار والرواية والترخيص والبصمات والحزم المتاحة والمساحة.

### معايير قبول القيمة
- كل ميزة تحل حاجة محددة وتعمل دون اتصال متى كانت بياناتها مثبتة محليًا.
- لا إعلان أو نافذة تشتيت داخل وضع القراءة.
- لا إجابات AI غير موثقة في التفسير أو الأحكام أو أسباب النزول.
- لا ادعاء تصحيح التجويد أو التعرف على أخطاء الحفظ قبل إثبات نموذج وقياس دقته.
- لا احتساب فتح الصفحة قراءة مكتملة.
- لا حساب أو مزامنة إجبارية للقراءة الأساسية.
- لا صفحات مصطنعة عبر التفاف نص Compose.
- لا تكرار لمحركات التخزين أو الجدولة أو تقدم القراءة الموجودة.

### إعادة ترتيب الأولويات
- **P0:** سلامة النص والحزم، تجربة القارئ، حفظ الموضع، التنقل، RTL والوصول والأداء.
- **P1:** Study Lens، البحث والمكتبة، الخواطر، الصوت والتكرار، ورد القرآن والخطة اليومية.
- **P2:** الحفظ والمراجعة، الربط الموضوعي، مدير الحزم، تجربة التابلت المتقدمة.
- **P3:** اقتراح الجلسات والبحث الصوتي المحلي وتحليلات الحفظ الذكية بعد إثبات الدقة والخصوصية.

## بدء التنفيذ — أول دفعة بعد توثيق الرؤية
- [~] مراجعة أولية للشجرة الفعلية ومسارات القارئ والحزم والورد والاختبارات؛ تُستكمل مصفوفة الفجوات للعناصر التي ستتأثر بكل دفعة بالتوازي مع التنفيذ، ولا تُعد شرطًا لتعطيل إصلاحات P0 الآمنة.
- [x] حصر أول تحسين P0 لا يحتاج مصدرًا قرآنيًا جديدًا: وضع القراءة المركّزة.
- [~] تنفيذ وضع قراءة مركّزة أولي في شاشة القارئ: إخفاء أدوات البحث/المكتبة/التخصيص ورسالة الحزم، مع شريط خروج مختصر وتقليل المساحة السفلية. يحتاج تشغيل compile/CI واختبار واجهة قبل اعتباره مكتملًا.
- [ ] لا يُبنى APK ولا يتغير رقم الإصدار في هذه الدفعة دون تفويض منفصل.


## سجل دفعات التنفيذ

### 2026-12-08 — الدفعة 1: Competitive benchmark + Focus Mode
- [x] تحديث البرومبت وخارطة الطريق بنتائج مقارنة رسمية لميزات Quran for Android وQuran.com Study Mode وAyat وTarteel ومنظومة Quran.com.
- [x] إضافة قيمة أذكار الخاصة: Quran-to-Life Loop، Study Lens، Reflection Workspace، Adaptive Session Coach، Tablet Companion Layout، Trust Center.
- [~] تنفيذ وضع القراءة المركّزة في QuranReaderScreen.kt على فرع العمل: يخفي الشريط الكامل ويعرض أدوات خروج مختصرة، ويزيل رسائل/مساحات غير لازمة أثناء القراءة.
- [ ] تشغيل compile وUnit/Instrumentation tests وقراءة CI على commit الدفعة.
- [ ] فحص بصري على هاتف وتابلت؛ لم يحدث بعد.
- **Commit الكود:** `dc0b16b363ca9a10475757ce31f6fe2ebda70ccd`.
- **مهم:** لا APK، لا تغيير إصدار/build، لا دمج إلى main.

### توجيه صلاحية القرار — 2026-12-08
Dropbox ليس شرطًا ولا مصدرًا ملزمًا؛ يُستفاد منه عند وجود قيمة، ويُتخذ القرار وفق جودة المنتج وسلامة المصدر والبنية الحالية والبحث التنافسي. لا تنتظر اكتمال جرد شامل قبل تنفيذ فجوة واضحة وآمنة.


### 2026-12-08 — الدفعة 2: Study Lens
- [x] ربط النقر على الآية بنافذة دراسة تحفظ مرجع السورة/الآية والصفحة وسياق النص.
- [x] عرض النص الموجود كما هو، مع بيانات معاني الكلمات المتاحة ومصدرها/طبعتها عند وجودها.
- [x] إظهار رسالة صريحة عند غياب حزمة المعاني؛ لا توليد لمعنى أو تفسير غير موثق.
- [x] ربط نافذة الدراسة بمحرر الخواطر المحلي الموجود، دون إنشاء مخزن موازٍ.
- [x] اجتاز PR Workflow #1818 الاختبارات والتحقق وlint وبناء Debug APK وفحص بيانات النسخة ورفع الـArtifacts.
- **Commit:** `ebef5ff50796c5d0b238ecf5e6172707db27cedd`.
- **Workflow:** https://github.com/Mohammedazizhedia/Azkar/actions/runs/47999570000 — conclusion: success.
- **Artifacts:** Debug APK وZIP وتقارير الجودة وبيانات البناء؛ النسخة `0.3.0-dev` / build `10`.
- [ ] فحص بصري فعلي على الهاتف وHuawei MatePad؛ نجاح CI لا يثبت تجربة الجهاز.
- [ ] استكمال العرض الجانبي المتكيف للتابلت بعد قياس/اختبار أحجام النوافذ.
- لا تعديل للنص القرآني أو بيانات المستخدم، ولا تغيير للإصدار/رقم البناء، ولا دمج إلى main.

### دفعة التنفيذ الثالثة — إتاحة Study Lens لقارئ الشاشة (2026-12-08)
- [x] إضافة إجراء وصول مخصص «دراسة الآية» إلى إجراءات TalkBack مع الحفاظ على إجراء المشاركة.
- [x] تحديث التلميح النصي لشرح النقر على مساحة الآية ودراسة الكلمة/المشاركة.
- Commit: `8a72635ae792f671760ea733a52ab665884b736c`.
- PR Workflow #1821: نجاح كامل؛ اكتملت خطوات التحقق والبناء وفحص metadata وتجهيز APK/ZIP ورفع التقارير والـArtifacts.
- Run: https://github.com/Mohammedazizhedia/Azkar/actions/runs/48000286754.
- الإصدار `0.3.0-dev` / build `10` دون تغيير. نجاح CI لا يثبت قبول TalkBack أو العرض على جهاز فعلي؛ اختبار الهاتف والتابلت ما زال مطلوبًا.


### 2026-12-08 — الدفعة الرابعة: Tablet Companion Study Lens ونجاح CI
- [x] إضافة لوحة دراسة جانبية متكيفة عند عرض واسع (عتبة 840dp)، مع إبقاء تجربة الهاتف في نافذة الحوار.
- [x] اللوحة تعرض نص الآية المعروض ومرجع السورة/الآية/الصفحة، والمعاني المتاحة فقط مع مصدرها، وتوفر مدخلًا لمحرر الخواطر المحلي.
- [x] إصلاح قوس إغلاق عمود القارئ قبل تركيب اللوحة الجانبية.
- Commits: `22bc716` (المحاولة الأولى)، `a5860c6` (تصحيح interpolation)، `ae3ccc9` (تصحيح بنية الأقواس). مرجع الرأس النهائي: `ae3ccc9df47f6eeda54aa805340e2800b28cff82`.
- [x] PR Workflow #1830 نجح بالكامل: verification/tests/lint، بناء Debug APK، فحص metadata، تجهيز ZIP، ورفع APK/ZIP/تقارير الجودة/بيانات البناء والبصمات.
- Run: https://github.com/Mohammedazizhedia/Azkar/actions/runs/48002550175.
- Artifacts: `azkar-v0.3.0-dev-build10-debug-apk`, `azkar-v0.3.0-dev-build10-debug-package`, `azkar-quality-reports`, `azkar-build-metadata`؛ متاحة حتى 2026-12-22.
- الإصدار `0.3.0-dev` / build `10` دون تغيير. نجاح CI لا يثبت العرض RTL أو تغيير الحجم أو TalkBack على جهاز فعلي؛ يلزم اختبار الهاتف والتابلت.
- لا تعديل للنص القرآني أو بيانات المستخدم، ولا دمج إلى `main`.


### الدفعة الخامسة — مركز تنزيلات المصحف وملحقاته (2026-12-08)
- [x] اعتماد نطاق مركز التنزيلات: النص الأساسي، صفحات مصحف المدينة، التفسير، الترجمات، التجويد/معاني الكلمات، والتلاوات الصوتية كحزم مستقلة.
- [x] توثيق مواصفات الكتالوج الموقّع، SHA-256، التنزيل القابل للاستكمال، staging والتثبيت الذري وrollback، إدارة المساحة والخصوصية: `docs/quran/QURAN_DOWNLOAD_CENTER_SPEC.md`.
- [x] مراجعة شروط Tanzil الرسمية: النسخ الحرفي مسموح مع النسبة والرابط وإشعار الحقوق، والتعديل ممنوع. صفحات المجمع تُعامل كمصدر مرشح فقط حتى تثبيت ملف رسمي محدد وشروطه.
- [ ] لم يُنشأ بعد كتالوج تنزيل حي أو حزمة إصدار منشورة؛ لا يوجد حتى الآن رابط حزمة فعلي يمكن للتطبيق تنزيله. لذلك لا تُعتبر الميزة متاحة في APK الحالي.
- [ ] الدفعة البرمجية التالية: محرك الكتالوج والتنزيل وإدارة الحزم، ثم نشر أول حزمة نص موثقة بتوقيع وبصمة خارجية، وبعدها اختبار التثبيت والعمل دون إنترنت.
- لا تغيير للإصدار/build ولا دمج إلى main. لا يُعلن تنزيل صفحات المدينة حتى نشر صفحات 1–604 نفسها والتحقق منها.


### متابعة الدفعة الخامسة — سلامة محرك التنزيل (2026-12-08)
- [x] مراجعة الكود الموجود: `QuranDownloadCenterRepository` و`QuranPackageDownloadWorker` و`QuranOfflinePackageRepository`، مع التحقق من مفتاح Ed25519 المثبت في التطبيق.
- [x] إصلاح التحقق من `sizeBytes` الموقّع، وحجم الملف الفعلي، وإجمالي `Content-Range` عند الاستكمال قبل التحقق من SHA-256 والتثبيت.
- [x] منع عامل التنزيل الحالي من تمرير أنواع التفسير/الترجمة/الصوت/الصفحات إلى مخزن النص القرآني الأساسي؛ يقبل حاليًا `quran_text` فقط.
- Commitان على فرع عمل منفصل: `219cbf330565a7574767e0c66204ee2c7b17f9b4` و`2513e058a0d74ca39bb0f668e74d59a9d8c3d131`.
- [ ] تشغيل اختبارات وCI على فرع السلامة بعد انتهاء البناء الجاري على PR #29؛ لم يُنتج APK لهذا الفرع.
- [ ] بناء شاشة المركز وربط حالات WorkManager (تنزيل/تقدم/إيقاف/إلغاء/إعادة المحاولة) وإظهار المثبتة والاستيراد.
- [ ] نشر كتالوج HTTPS موقّع وحزمة نص فعلية على عنوان دائم؛ Artifact الـCI المؤقت ليس عنوان تنزيل إنتاجيًا.
- [ ] إنشاء مدير تخزين منفصل للحزم الاختيارية قبل إتاحتها.
- الحالة الحالية: كود جزئي قيد المراجعة، لا توجد ميزة تنزيل مكتملة داخل APK. لا دمج ولا تغيير للإصدار/build.


### تشخيص Workflow #1848 وإصلاح الاستيراد — 2026-12-08
- [x] نجح بناء حزمة Tanzil والتحقق منها ورفع Artifact باسم azkar-quran-offline-package-tanzil-v1.1 (308,457 بايت؛ SHA-256: 49d9f9d148789ee888ddeb1b23aad57849f45459e4d4eb72b31784ed63b732df؛ تنتهي 2026-12-22).
- [x] فشل تجميع Kotlin بسبب مرجع BuildConfig غير مستورد في QuranDownloadCenterRepository.kt وQuranPackageDownloadWorker.kt؛ لا علاقة للفشل بخطوة بناء حزمة Tanzil.
- [x] أُضيف الاستيراد الصريح ai.bfb.azkar.BuildConfig في الملفين على فرع العمل؛ commits 5cdcd86c1c1843c087f0e3b791541a1b8bdffd17 و9e5cc1ff3bd70d2436d17cc72fe2e195e1c42010.
- [ ] إعادة تشغيل CI على الرأس المصحح؛ لم يتم إنتاج APK من #1848.
- لا دمج إلى main، والإصدار/build ثابتان 0.3.0-dev / 10.


### توافق توقيع الكتالوج مع Android 8+ — 2026-12-08
- [x] رصد أن Ed25519 في مزوّد Android الأصلي متاح ابتداءً من API 33، بينما minSdk للتطبيق 26.
- [x] إضافة Bouncy Castle 1.87 lightweight verifier مع الحفاظ على مفتاح X.509 المثبت وتوقيع Ed25519 المنفصل.
- [x] إضافة اختبارات RFC 8032: قبول توقيع صحيح ورفض تغيير بايتات الكتالوج.
- [ ] تشغيل CI والتحقق من توافق التنفيذ على جهاز Android 12/Huawei فعلي.
- التغييرات على فرع العمل المنفصل فقط، ولم تُدمج بعد.


### واجهة مركز التنزيلات — الشريحة الأولى — 2026-12-08
- [x] إضافة شاشة مركز مستقلة داخل قارئ المصحف بثلاثة تبويبات: المتاح للتنزيل، المثبتة، والاستيراد من ملف.
- [x] عرض مصدر الحزمة المثبتة وإصدارها وترخيصها وعدد السور/الآيات وبصمة SHA-256.
- [x] إعادة استخدام مستورد ZIP الحالي بدل إنشاء مسار استيراد مكرر.
- [x] توضيح عدم نشر كتالوج حي ورابط تنزيل دائم، دون أزرار تنزيل شكلية.
- [ ] ربط الكتالوج الموقّع، حالات WorkManager، progress/cancel/resume، وإدارة المساحة.
- [ ] إضافة مخازن مستقلة للحزم الاختيارية قبل عرضها كقابلة للتنزيل.
- [ ] CI واختبار بصري فعلي؛ هذه الشريحة لم تُبنَ أو تُختبر بعد.


### واجهة مركز التنزيلات — أول شريحة UI (2026-12-08)
- [x] إنشاء شاشة أولية بثلاثة تبويبات: المتاح للتنزيل، الحزم المثبتة، والاستيراد من ملف.
- [x] عرض حالة صريحة بأن الكتالوج الحي لم يُنشر بعد، وعدم إظهار زر تنزيل غير حقيقي.
- [x] عرض بيانات مصدر وترخيص وإصدار وبصمة الحزمة المثبتة، وربط الاستيراد بمحدد ملفات ZIP الموجود.
- [ ] ربط الشاشة بمستودع الكتالوج وحالات WorkManager الحقيقية (التقدم/الإيقاف/الاستكمال/الإلغاء/إعادة المحاولة).
- [ ] التحقق من تجميع الواجهة والـEd25519 verifier واختباراتهما على فرع العمل؛ ليست ضمن Workflow #1850 الناجح.


## 2026-12-08 source compliance and remaining work

- [x] Restrict standalone Quran-text packages to the verified Tanzil CC BY 3.0 provenance and Hafs an Asim riwaya.
- [x] Compare signed catalog provenance with the embedded package manifest before installation.
- [x] Verify KFGQPC official vector-source software-use permission.
- [ ] Render and validate all 604 KFGQPC page images and integrate page-mode reading.
- [ ] Implement Quran Foundation authenticated Content Sync through a backend relay; keep client secrets off-device and enforce the 7-day refresh policy.
- [ ] Add QuranEnc translation packages one edition at a time with full license/transcript/version/attribution compliance.
- [ ] Select and verify a redistributable tafsir edition; until then keep tafsir disabled.
- [ ] Publish a durable signed catalog and package host using the pinned Ed25519 publisher key.


## 2026-12-09 — تدقيق مصدر بيانات الصفحات والحدود البنيوية
- أُضيف `docs/quran/QURAN_METADATA_PROVENANCE_AUDIT.md` لتوثيق أن نص القرآن يأتي من Tanzil، بينما حدود الصفحات/الأجزاء/الأرباع تأتي من ملف Tanzil metadata v1.0 المنفصل.
- تأكدنا أن اختبارات الاكتمال والترتيب لا تكفي وحدها لإثبات التطابق صفحة بصفحة مع إصدار محدد من مصحف المدينة.
- بوابة المطابقة المستقلة ما زالت مفتوحة: نحتاج فهرسًا رسميًا خاصًا بالإصدار، checksum خارجيًا، مقارنة 6,236 موضعًا، fixtures واختبارات، ثم قبولًا بصريًا على الأجهزة.
- لم يتغير الكود أو النص القرآني أو الإصدار/رقم البناء، ولم يُنشأ APK.

- **2026-12-09 follow-up:** identified quran-ws/quran-text as a stronger KFGQPC-derived Hafs comparator. Its page layer is read from 603 explicit page breaks in the KFGQPC v3.0 Word source; its provenance and known limitations are documented in `docs/quran/QURAN_METADATA_PROVENANCE_AUDIT.md`. Its 2022 CSV juz column has two documented disagreements with printed Hafs divisions, so page and juz comparisons must remain separate. No source data has been imported or substituted.


## 2026-12-09 — نتيجة المقارنة الفعلية لبيانات صفحات حفص

- [x] إجراء مقارنة أولية كاملة على 6,236 آية بين quran-ws Hafs v3.0-derived page layer وTanzil metadata v1.0 mirror.
- [x] تسجيل 56 اختلافًا في إسناد رقم الصفحة إلى الآيات، و25 اختلافًا في مفاتيح بدايات الصفحات من أصل 604.
- [x] فصل مقارنة الأجزاء: ملف CSV القديم يختلف في موضعين، بينما شبكة الأرباع المطبوعة (كل ثامن ربع) تطابقت مع بدايات الأجزاء في Tanzil في هذه المقارنة.
- [x] تسجيل اختلاف واحد في 240 ربع حزب: 15:49 مقابل 15:50.
- [ ] تثبيت SHA-256 لنسخة Tanzil الحية ومقارنتها بالنسخة المرآتية المثبتة.
- [ ] إنتاج mismatch report كامل قابل لإعادة التشغيل ومراجعة كل اختلاف مع صفحات المصحف المطبوع.
- [ ] إنهاء مراجعة الترخيص، ثم إضافة fixtures واختبارات regression وقبول بصري على Huawei MatePad 2023 وهاتف Android.
- **قرار مؤقت:** لا تغيير لبيانات التطبيق أو نص القرآن، ولا اعتماد مصدر بديل، حتى إغلاق بوابات المصدر/الطباعة/الترخيص/الاختبارات.

- [x] حفظ تقرير فروق كامل قابل للقراءة الآلية في `docs/quran/fixtures/HAFS_TANZIL_VS_KFGQPC_COMPARISON_2026-12-09.json` (56 فروق آية/صفحة، 25 مفتاح بداية صفحة، فروق الأجزاء والأرباع).


## بوابة تثبيت مصدر بيانات Tanzil — 9 ديسمبر 2026
- [x] فحص سكربت البناء الفعلي: `scripts/build-quran-offline-package.py` يجلب metadata مباشرة من رابط Tanzil الحي ولا يثبت SHA-256 حاليًا.
- [x] العثور على سجل تنزيل مستقل بتاريخ 2026-11-03 يسجل SHA-256 `8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a` وحجم 77,234 بايت.
- [x] حساب بصمة نسخة المرآة المثبتة في التدقيق: SHA-256 `423afa57b81ccee79a4f15a2df1b8aa6a6c06498cfe8ce12e627adc41512c4a9` وحجم 77,211 بايت؛ لا تطابق سجل التنزيل المستقل.
- [ ] تنزيل bytes من endpoint الرسمي داخل بيئة قابلة لإعادة الإنتاج، وتثبيت بصمتها، ثم إعادة المقارنة على نفس bytes التي يستهلكها builder.
- **قرار:** لا نعتمد مقارنة المرآتين كحكم نهائي على live build input؛ لا تغيير في البيانات الحالية.


## تحديث بوابة مصدر Tanzil — 9 ديسمبر 2026 (استكمال)
- [x] استرجاع نسخة XML خام من مستودع عام يوثق تنزيلها من رابط Tanzil الرسمي: mahmoud-khaled23/quran_reel_maker، commit 62ebef7b51b4d4124cdaeda62d5ea1d13f7d6fa0.
- [x] حساب SHA-256 للبايتات المسترجعة: 8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a، والحجم 77,234 بايت؛ تطابق تام مع سجل التنزيل المستقل بتاريخ 2026-11-03.
- [x] إعادة مقارنة 6,236 آية على هذه النسخة المحددة: 56 اختلاف إسناد صفحة، و25 اختلاف مفتاح بداية صفحة، و2 اختلاف بداية جزء، واختلاف واحد في 240 ربع حزب.
- [ ] لا يزال يلزم إثبات استجابة Tanzil الحية التي سيستهلكها كل بناء، أو تثبيت SHA-256 داخل builder مع فشل مغلق واختبار/إجراء تحديث مقصود.
- **توضيح:** أصبح لدينا snapshot موثّق ومطابق للبصمة المنشورة، لكننا لم ننفذ GET مباشرًا إلى endpoint الرسمي في هذه الجولة. لا نرفع حالة التحقق إلى «live endpoint pinned» قبل ذلك أو قبل تثبيت البصمة في builder.


## Current implementation follow-up — 2026-12-09

- PR #42 and PR #49 have since been merged into main. Structural Juz/Hizb validation is present, and Tanzil metadata SHA-256 pinning is now enforced by the offline package builder.
- The source comparison remains evidence and not a replacement for the runtime page mapping. Official-edition acceptance and physical-device reader QA remain open.

## 2026-12-09 — public KFGQPC Hafs v3.0 page/line data candidate

- Identified the official KFGQPC Hafs v3.0 font/source page and a public quran-ws/quran-text derivative whose Hafs provenance names the KFGQPC Word source and exposes ayah, page, and printed-line offsets.
- This gives the Mushaf workstream a concrete candidate for independently rebuilding a 604-page text-mode layout; it does not yet validate all boundaries or grant redistribution rights for the underlying text/font.
- No data or font was downloaded/imported, no runtime code was changed, and no APK was built in this batch.
- Next gate: obtain and SHA-256-verify the exact official source ZIP; independently extract/compare all page and line boundaries; visually verify representative and boundary pages; settle redistribution terms; then implement madinah_pages and page-mode separately from quran_text.
- Full evidence and caveats: [Quran metadata provenance audit](quran/QURAN_METADATA_PROVENANCE_AUDIT.md).

## 2026-12-09 — quran-ws integrated into the Android reader (pending PR checks)

- [x] Add `ws.quran:quran-text:0.1.0` to the Android app and align the Kotlin Gradle plugin to 2.1.20.
- [x] Add `QuranWsMushafDataSource` adapter for bundled Hafs page rendering and font SHA-256 verification.
- [x] Use quran-ws as an offline reader fallback when no user-installed Azkar Quran package is active; keep installed Azkar packages higher priority and preserve the Tanzil catalog/package path.
- [x] Add unit tests for 77,432 words, 6,236 ayahs, 604 pages, first/last page rendering, and invalid page rejection.
- [x] Add an in-app source/licensing notice.
- [!] quran-ws page boundaries are attributed to the KFGQPC v3.0 Hafs Word source; its line breaks are reconstructed and checked against a 2022 KFGQPC layout CSV. They are not raw v3.0 printed-line offsets.
- [!] quran-ws reports two differences between layout-derived juz starts and printed divisions (juz 4 and 11). Keep page, line, juz-layout, and printed-division provenance separate.
- [!] The dependency bundles Quran text and the KFGQPC font. CC BY 4.0 applies to quran-ws project work, not the underlying Quran text/font; confirm the exact redistribution scope before production release.
- [ ] CI compile/tests/lint on PR #65 and review the complete diff.
- [ ] Visual QA of page rendering/font/RTL on Huawei MatePad 2023 and Android phone; compare representative and edge pages with official references.
- [ ] Decide merge only after CI, visual QA, and licensing gate. No APK has been built in this batch.


## 2026-12-09 — Quran.ws integration code slice

- Added the Quran.ws Hafs text library and QVP Android renderer dependencies on an isolated branch.
- Added a Kotlin source adapter for Hafs page/ayah text and a Compose host that draws QVP page bytes while leaving package loading and integrity checks to the caller.
- Added boundary tests and documented provenance/licence/version caveats in `docs/quran/QURAN_WS_INTEGRATION.md`.
- This does not yet provide the 604-page data bundle, a signed `madinah_pages` installer, or a wired reader route. Existing Tanzil package remains separate and unchanged.
- Next: exact-head CI, immutable QVP data manifest/hash pin, separate page-package store/installer, all-604 validation, reader wiring and physical-device acceptance.

- Upstream QVP data candidate is now pinned to release tag `data-v0.7.0`, archive `quran-engine-pages-hafs-kfgqpc.tar.gz`, 51,834,293 bytes, published SHA-256 `ea87660242ebdbffa9aad5014d3b055536df60f4472f9630dd196bc5cd9e0a04`. This is release metadata only; the archive has not been downloaded/extracted in this run. See `docs/quran/QURAN_WS_INTEGRATION.md`.


## 2026-12-09 — Quran.ws page store and archive verification

- Added `QuranWsPageStore` for verified installed QVP pages, with QVP1 magic/version and page-number validation. The store is read-only; package integrity remains the installer's responsibility.
- Added tests covering all 604 Hafs text pages and all 114 surah counts, plus QVP page-store boundary/header tests.
- Added CI verification of Quran.ws `data-v0.7.0`: outer archive checksum/size, internal VERSION.json checksums, 604 QVP1 page headers, 604 word sidecars, atlas and surah-name assets.
- Remaining: exact-head CI, separate signed `madinah_pages` installer, reader wiring, and physical-device acceptance.



## 2026-12-18 — دفعة التصميم المتكاملة للمصحف

- [x] اعتماد هوية أندلسية خفيفة متوافقة مع Emerald Sanctuary: زمردي `#123D32` وذهبي مطفي `#B99A5B`.
- [x] تطوير الإطار الأصلي كرسوم Canvas متجهية: حدّان رفيعان، تفاصيل هندسية متناثرة، ووريدات زاوية؛ دون أصول خارجية أو تعديل صورة/نص صفحة المصحف.
- [x] استكمال لوحة تخصيص الإطار: معاينة حية، 4 طرز، 5 لوحات ألوان، شفافية/سُمك/كثافة، إيقاف الزخرفة، حفظ/استعادة الافتراضي/إلغاء.
- [x] إصلاح وضع القراءة الغامر لإخفاء شريط التنقل ورقم الصفحة مع أدوات الرأس، وإظهارهما معًا عند كشف أدوات القراءة.
- [x] تحديث نموذج RTL المتجاوب لعرض الهاتف والتابلت والوضعين الفاتح والداكن ولوحات الفهرس والبحث والعلامات والتفسير والصوت والحفظ والمظهر.
- [~] تحقق التوازن البنيوي للملفات المعدلة؛ تشغيل Android Verification على PR #134 قيد التنفيذ، ولا يُعد نجاحًا حتى اكتماله على أحدث SHA.
- [ ] فحص TalkBack والأحجام المختلفة والاتجاهين على جهاز فعلي، وبالأخص Huawei MatePad.
- [!] تحرير صفحات Figma ومكوناته ما زال محجوبًا بحصة Figma MCP Starter؛ لا يُدّعى اكتمال ملف Figma حتى إدخال الطبقات القابلة للتحرير وفحصها.

**الفرع:** `design/mushaf-visual-system-2026-12-18`  
**PR:** https://github.com/Mohammedazizhedia/Azkar/pull/134  
**حدود الدفعة:** لا تغيير في corpus القرآن أو مصدر الصفحات أو package ID أو التوقيع أو version/build، ولا إنشاء APK.


## 2026-12-21 — Reader navigation, zoom, ayah markers and tafsir metadata fix

- [x] Add pinch zoom to text and image-page reading; support zoom out to 75%, zoom in to 200%, persist zoom, and restore page fit.
- [x] Make the image-page number open the page-jump dialog and the printed surah title open the surah index; show the start page beside each surah.
- [x] Expand each Juz into its two Hizbs; resolve each Hizb start page from the installed verified Quran text metadata rather than guessed page offsets.
- [x] Show the current Hizb label on the rendered page and beside the Juz when verified text metadata is installed.
- [x] Add six high-contrast ayah-number/medallion colors in the existing reader appearance settings; apply the selection to both image-page markers and text-reader medallions.
- [x] Correct all four Quranpedia tafsir archive sizes and SHA-256 pins from the published `quran-content/tafsir-catalog.json`; strict size and digest checks remain enabled.
- PR #218 merged to `main` at `ebfa19479b6048e7b445dd06855d94e436c138e1`.
- No new source files, duplicate settings screens, Quran corpus changes, APK build, emulator run, or test run in this batch. Compile/CI and physical-device interaction acceptance remain open.


## 2026-12-21 — Reader follow-up: word zoom, navigation, highlights and tafsir validation

- [x] Replace whole-page scaling with Quran.ws continuous reflow zoom so words enlarge/reflow within the page; text-reader pinch zoom adjusts the Arabic word font size and persists it.
- [x] Make tapping a Juz row navigate to its first page; keep a separate expand control for the two Hizb entries.
- [x] Present the Surah index as a designed three-column table: Surah number, Surah name and start page.
- [x] Persist the difficult-word highlight color locally and apply a short 260 ms transition when verified word highlights are attached to a newly opened/navigated page.
- [x] Align Quranpedia tafsir package version pin to the 2026-12-19 published data and correct Ibn Kathir coverage from 6,228 to 6,236 ayahs; replace generic failed-requirement output with specific validation messages.
- [ ] Physical-device confirmation of pinch reflow, Juz navigation, Surah table layout, highlight persistence and all four tafsir installs remains open.
- No APK build requested or produced in this batch.
