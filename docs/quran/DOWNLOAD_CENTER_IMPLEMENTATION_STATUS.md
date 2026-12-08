# حالة تنفيذ مركز تنزيلات المصحف

**التاريخ:** 2026-12-08  
**الفرع:** `work/complete-mushaf-download-center-2026-12-08`  
**الحالة:** تنفيذ أساسي قيد المراجعة؛ لم يُبنَ APK من هذا الفرع.

## ما أُنجز في هذه الدفعة

- تحويل تبويب «المتاح» من قائمة ثابتة إلى واجهة تقرأ كتالوجًا فعليًا بعد التحقق من توقيع Ed25519 على بايتات الكتالوج نفسها.
- حفظ رابط الكتالوج الذي يحدده المستخدم وإعادة تحميله عند فتح المركز أو طلب التحديث.
- التحقق الصارم من schema ومعرّفات الحزم الفريدة والأنواع المعروفة وروابط HTTPS والأحجام والبصمات وبيانات المصدر والترخيص.
- عرض بيانات الحزمة المنشورة: النوع والإصدار والرواية واللغة والطبعة والمصدر والترخيص والحجم والتحديث والوصف.
- ربط بطاقات الحزم بـ WorkManager لعرض الحالة والتقدم وإيقاف التنزيل وإعادة المحاولة/الاستكمال.
- جعل التنزيل عبر الشبكات غير المحدودة هو الافتراضي، وعدم السماح ببيانات الهاتف إلا باختيار صريح.
- فحص المساحة المتاحة قبل بدء التنزيل، والتحقق من Content-Range والحجم النهائي والبصمة SHA-256.
- الاحتفاظ بالجزء المكتمل جزئيًا عند الإيقاف، وإعادة استخدامه فقط إذا سمح الخادم بالاستكمال.
- التحقق من أن packageId داخل ملف ZIP يطابق معرّف الحزمة الموقّع في الكتالوج قبل التثبيت.
- إضافة حذف واضح للحزمة الأساسية المثبتة مع تأكيد المستخدم، دون حذف العلامات المرجعية أو سجل القراءة.
- إضافة اختبارات لوحدة تحليل الكتالوج للحزم المكررة وروابط HTTP والأنواع غير المعروفة وبيانات الترخيص والبصمات.

## حدود مقصودة لحماية المحتوى

- محرك التثبيت الحالي يفعّل `quran_text` فقط لأنه يملك مخزن النص القرآني الأساسي.
- أنواع `madinah_pages` و`tafsir` و`translation` و`tajweed_word_meanings` و`recitation` تظهر في الكتالوج، لكنها لا تُنزّل قبل بناء مخازن ومثبتات ومشغلات مستقلة لها ومراجعة ترخيص كل إصدار.
- لا توجد حتى الآن حزمة صفحات مصحف المدينة الأصلية المعتمدة ذات 604 صفحة، ولا حزم تفسير أو ترجمة أو صوت معتمدة قابلة لإعادة التوزيع.
- لا يوجد عنوان كتالوج إنتاجي منشور وموقّع تم التحقق منه في هذه الدفعة. واجهة المركز تقبل عنوان الكتالوج، لكنها لا تفترض رابطًا أو مصدرًا غير موجود.
- حزمة Tanzil التي اجتازت CI سابقًا كانت Artifact مؤقتًا من GitHub Actions، وليست رابط تنزيل دائمًا داخل التطبيق.

## ما يجب اجتيازه قبل APK التجربة

1. إكمال مراجعة الكود واختبارات parser وworker والتثبيت الذري والاستكمال والإلغاء والمساحة غير الكافية وفشل التحقق.
2. توفير كتالوج HTTPS موقّع بمفتاح النشر العام المثبّت داخل التطبيق، مع رابط تنزيل دائم وبصمة وحجم مطابقين.
3. نشر حزمة نص قرآني مرخصة والتحقق من أن manifest داخلها يطابق catalog packageId والإصدار والمصدر والترخيص.
4. بناء واختبار APK بعد اكتمال هذه المتطلبات، مع استخدام مفتاح توقيع التطبيق الحالي نفسه، وعدم تغيير `applicationId` أو `VERSION` أو `BUILD_NUMBER`.
5. اختبار التثبيت والتحديث فوق النسخة الموجودة على الجهاز، ثم اختبار القراءة دون اتصال.

**لا يُعد نجاح تجميع Kotlin وحده اكتمالًا لمركز التنزيل ولا إثباتًا لتوفر محتوى إنتاجي.**


## Combined integration branch update — 2026-12-08

The signed catalog and download lifecycle work has been carried into `work/prayer-mushaf-download-center-integration`. Prayer Daily Plan integration and saved prayer locations are also included in that combined branch. The combined branch has not yet run CI, produced an APK, or been device-tested. The production catalog URL, durable package hosting, and optional content licenses remain outstanding; therefore the center must not be described as fully live or content-complete yet.


## Legal and source-integrity hardening — 2026-12-08

- The standalone quran_text catalog category is now allowlisted to the exact verified Tanzil provenance: source name "Tanzil Project", source URL https://tanzil.net, license "Creative Commons Attribution 3.0", license URL https://creativecommons.org/licenses/by/3.0/, and riwaya HAFS_AN_ASIM.
- The worker and installer compare the signed catalog provenance/version/license/riwaya with the package's embedded manifest before atomic installation.
- Catalog cards expose source and license links.
- Quran Foundation content is not eligible for standalone catalog ZIPs. Use authenticated Content Sync for resources covered by that program; refresh at least every seven days.
- KFGQPC's official 1441 Hafs vector archive is approved for software use according to the official rights page. Source archive SHA-256: C2FA8D93A7C4F689B58EB32756E1AE56CD1B7CE4826F63E09723BE8B092224FB. Rendering all 604 page images and verifying page dimensions/order remains open.
- No production catalog URL or durable signed package hosting has been verified. No APK has been built from the combined branch.


## 2026-12-08 — Merged and CI-verified

- The consolidated implementation is on main at commit 245a46be2cf02c3f65757f02bd633170554bc382.
- CI #1853 passed all verification steps and uploaded only quality reports plus the Tanzil offline source package. No APK was generated.
- The catalog/worker/installer now enforce exact Tanzil source, source URL, CC BY 3.0 license, license URL, version, and Hafs an Asim riwaya agreement between the signed catalog and embedded package manifest.
- Production publishing is still not live: a durable HTTPS catalog/package host and the matching Ed25519 private signing key must be configured. This catalog key is separate from the Android APK signing keystore.
- KFGQPC page-image conversion/QA, Quran Foundation Content Sync backend credentials, and exact optional-content rights remain open gates.


## 2026-12-08 — Signed catalog publishing pipeline prepared (not yet published)

- Added a manual-only GitHub Actions workflow to rebuild the Tanzil package, create the catalog, sign the exact catalog bytes with Ed25519, verify the derived public key against the app's pinned X.509 public key, and publish static files to the dedicated quran-content branch.
- Added unit tests for package provenance, package-byte hash/size binding, Ed25519 signature verification, public-key pin extraction, and mismatch rejection.
- The workflow is gated by an explicit publish_catalog=true input and never builds an Android APK.
- Publishing requires the repository secret AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64 containing Base64-encoded PKCS#8 DER for the Ed25519 private key that matches QURAN_CATALOG_PUBLIC_KEY_X509. This catalog key is separate from the Android app-signing keystore.
- No catalog has been published yet and no quran-content branch has been created. Do not set the app's default catalog URL until the first successful signed publication.
