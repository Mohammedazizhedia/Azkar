# مركز تنزيلات المصحف وملحقاته — مواصفات التنفيذ

**الحالة:** معتمد للتنفيذ ضمن الدفعة التالية؛ لا يُعد متاحًا داخل التطبيق حتى اكتمال الكود والحزم الفعلية ونجاح CI واختبار الجهاز.

## الهدف

توفير مركز داخل قارئ المصحف يتيح اكتشاف الحزم المعتمدة وتنزيلها وإدارتها، ثم استخدامها دون اتصال. يجب أن يكون التنزيل حقيقيًا من مصدر HTTPS معروف، لا زرًا تجميليًا ولا رابطًا غير متحقق.

## أنواع الحزم

1. **النص القرآني الأساسي:** حفص عن عاصم، رسم عثماني، 6,236 آية، 114 سورة، خرائط صفحات المدينة 604، الأجزاء والأحزاب، وبيان المصدر والترخيص.
2. **صفحات مصحف المدينة:** صور/صفحات أصلية عالية الدقة كحزمة مستقلة عن النص، مع تحقق من تغطية الصفحات وترتيبها وحقوق إعادة التوزيع.
3. **التفسير:** كل طبعة حزمة مستقلة، مع اسم المحقق/الناشر والطبعة والمصدر والترخيص.
4. **الترجمات:** كل لغة ومترجم/طبعة حزمة مستقلة، ولا تُخلط بالنص العربي.
5. **التجويد ومعاني الكلمات:** بيانات موثقة منفصلة مع إسناد دقيق إلى مواضع النص الأصلي.
6. **التلاوات الصوتية:** القارئ والرواية والطبعة، مع تنزيل كامل أو انتقائي للسور، وحجم تقريبي واضح.

## واجهة المركز

- تبويب «المتاح للتنزيل» و«المثبتة» و«الاستيراد من ملف».
- بطاقة كل حزمة تعرض الاسم والنوع والرواية/اللغة/الطبعة والمصدر والترخيص والحجم والإصدار وتاريخ التحديث.
- أزرار تنزيل/إيقاف مؤقت/استكمال/إلغاء/حذف، مع نسبة تقدم وحالة واضحة.
- اختيار تنزيل الكل أو سور محددة في حزم الصوت.
- بيان مساحة التخزين المطلوبة والمتاحة قبل بدء التنزيل.
- عدم تشغيل تنزيل تلقائي أو عبر بيانات الهاتف دون اختيار المستخدم؛ إعداد مستقل للسماح بالتنزيل عبر الشبكة الخلوية.
- إبقاء القارئ قابلًا للاستخدام بالحزم المثبتة أثناء تنزيل حزمة أخرى.

## عقد الكتالوج والأمان

- كتالوج JSON بإصدار schema، منشور عبر HTTPS، يحتوي معرفًا ثابتًا، النوع، الإصدار، الحجم، URL، SHA-256، المصدر، الترخيص، الرواية/اللغة/الطبعة، وتبعيات الحزمة.
- توقيع منفصل للكتالوج/بيانات الإصدار بمفتاح نشر Ed25519 مثبت داخل التطبيق؛ لا يكفي SHA-256 الموجود داخل ZIP نفسه لإثبات الناشر لأن المهاجم يستطيع استبدال الملف والـmanifest معًا.
- رفض HTTP غير المشفر، الروابط غير المسموح بها، التحويل إلى نطاق غير موثوق، الحجم الفعلي المختلف، البصمة غير المطابقة، الحزمة غير المتوافقة أو بيانات المصدر/الترخيص الناقصة.
- التنزيل إلى staging، ثم فحص التوقيع والبصمة والمحتوى والبنية والتغطية، ثم التثبيت الذري. لا تستبدل النسخة الحالية إلا بعد نجاح كل الفحوصات؛ rollback عند الفشل.
- تنزيل قابل للاستكمال باستخدام WorkManager/نقل يدعم Range عندما يتيحه الخادم؛ لا تُعلن الاستكمال إذا لم يدعمه المصدر.
- عدم إرسال سجل القراءة أو الخواطر أو أي بيانات شخصية إلى خادم الكتالوج.
- الحزم الصوتية الكبيرة تدعم تنزيلًا انتقائيًا ومسحًا آمنًا للملفات الجزئية عند الإلغاء.

## مصادر أولية مرشحة — يلزم تثبيت رابط الإصدار والبصمة قبل النشر

- **نص القرآن:** Tanzil Project، النص العثماني إصدار 1.1. شروط الاستخدام تسمح بنسخ وتوزيع النص حرفيًا فقط، وتمنع تغييره، وتشترط نسبة المصدر ورابط tanzil.net وإبقاء إشعار الحقوق. المصدر الرسمي: https://tanzil.net/pub/download/index.php و https://tanzil.net/docs/Text_License. لا يجوز تطبيع النص أو إعادة تشكيله أو تعديل علاماته أثناء إنشاء الحزمة.
- **صفحات مصحف المدينة:** King Fahd Glorious Quran Printing Complex (KFGQPC) هو المصدر المؤسسي المرشح. يجب استخدام نسخة رقمية أصلية منشورة من المجمع والتحقق من شروط النسخة المحددة وإشعارها قبل تضمينها أو إعادة توزيعها؛ لا تعتمد ملفات طرف ثالث لمجرد أنها تحمل اسم المجمع. البوابة الرسمية: https://qurancomplex.gov.sa/، والمنصة الرقمية: https://dm.qurancomplex.gov.sa/.
- **التفسير والترجمات والصوت والتجويد:** لا توجد حزمة معتمدة حاليًا. لا تُدرج أي مادة حتى مراجعة حقوقها وإصدارها ومصدرها وبصمتها. لا تستخدم روابط API مجهولة أو محتوى غير قابل لإعادة التوزيع.

## حدود التنفيذ

- صيغة ZIP الحالية في `docs/QURAN_OFFLINE_PACKAGE_FORMAT.md` هي أساس حزمة النص/البيانات الحالية، لكنها لا توفر وحدها كتالوج تنزيل أو توقيع ناشر منفصل أو تنزيلًا خلفيًا أو إدارة عدة حزم.
- لا نعتبر النص العثماني بديلًا عن صفحات المصحف المصورة. يجب أن يظهر للمستخدم بوضوح ما إذا كان ينزل «نصًا قابلًا للعرض» أو «صفحات مصحف المدينة الأصلية».
- لا نعرض التفسير أو الترجمة أو التلاوة كمتاحة قبل وجود ملف حقيقي منشور ومرخص ومتحقق.
- لا تُرفع ملفات ضخمة إلى Git كملفات مصدر عادية؛ تستضاف كـRelease assets أو مخزن ملفات ثابت موثوق مع pin للبصمة والتوقيع.
- لا تغيير للإصدار أو BUILD_NUMBER أو دمج إلى main دون موافقة منفصلة.

## معايير القبول قبل إدراجها في APK تقييم

- كتالوج إنتاج فعلي يحتوي حزمة نص أساسية منشورة ومثبتة البصمة والتوقيع.
- تنزيل حقيقي من داخل التطبيق، progress/cancel/resume حسب دعم الخادم، مع معالجة انقطاع الشبكة والمساحة غير الكافية.
- نجاح اختبارات تنزيل ملف صحيح، hash خاطئ، توقيع خاطئ، ZIP تالف، ملف ناقص، URL غير موثوق، مساحة غير كافية، إلغاء/استكمال، وفشل تثبيت مع بقاء النسخة السابقة.
- بعد التثبيت: إغلاق التطبيق وفتحه في وضع الطيران، والتأكد من استمرار القراءة والبحث والتنقل.
- اختبار على هاتف وHuawei MatePad، والتحقق من RTL وTalkBack وإدارة المساحة.
- لا يُعلن اكتمال «تنزيل صفحات المصحف» حتى تكون صفحات 1–604 نفسها ضمن الحزمة المثبتة وتُعرض فعليًا.


## Stable machine identifiers for catalog categories

Use these exact `category` values in signed catalog entries:
- `quran_text` — primary Arabic Quran text package.
- `madinah_pages` — original Madinah Mushaf page artwork.
- `tafsir` — one licensed tafsir edition.
- `translation` — one licensed translation edition/language.
- `tajweed_word_meanings` — sourced tajweed/word-meaning dataset.
- `recitation` — one reciter/riwaya audio package.

The current Android installer is intentionally restricted to `quran_text`. Other categories must not pass through `QuranOfflinePackageRepository` because that repository owns the single primary Quran-text slot. Each optional category needs its own validated manifest, storage namespace, install/replace/delete behavior, and rollback path before it can be enabled.


## Android compatibility for catalog signatures
- The Android platform Ed25519 JCA Signature algorithm is documented as available from API 33. Because Azkar supports minSdk 26, the catalog verifier must not depend on the platform provider.
- The implementation uses Bouncy Castle's lightweight Ed25519 verifier while preserving the pinned X.509 SubjectPublicKeyInfo public key and detached signature format. It verifies the exact catalog bytes; it does not weaken or replace the signature requirement.
- RFC 8032 positive and tampered-message test vectors are added. CI and device verification remain required before enabling catalog downloads.


## Content delivery and license enforcement

The center supports two distinct delivery modes and must not mix their legal requirements:

1. **Standalone signed packages** — only sources whose exact edition permits redistribution. The currently enabled quran_text package is allowlisted to Tanzil Project / CC BY 3.0 / Hafs an Asim. The catalog, package manifest, source URL, license URL, version, and riwaya must match before installation.
2. **Publisher Content Sync** — Quran Foundation resources available through Content Sync (including applicable tafsir, translations, word-by-word data, and recitations) are not to be re-hosted as independent ZIP packages. Sync through the authenticated API, refresh at least every seven days, keep OAuth client secrets on a backend, and store audio only in private app storage without export.

QuranEnc translations may be packaged only edition-by-edition and only when the exact translation satisfies QuranEnc's conditions: no modification, source attribution, version/transcript metadata, corrections reporting, and updates to the latest version. No blanket permission is assumed for tafsir.

The official KFGQPC 1441 Hafs vector source is permitted for software use; a separate 604-page image package must still be rendered, validated, attributed, and tested before it is offered.
