## 2026-12-19 — Live ayah content is now connected in the reader

- Added the official Quranpedia embed (`type=meanings` / `type=tafsir`) to the in-app ayah study pane/dialog. The app passes exact surah/ayah numbers and selected book ID; the source retains control of the content and ongoing corrections.
- Mushaf word taps open the related ayah meanings view and QVP highlights the tapped word. This is a selected-word interaction, **not** automatic difficult-word classification or whole-page pre-highlighting.
- The embed requires an internet connection. Existing `.json.gz` links still open provider downloads externally; no offline installer is claimed.
- Official documentation: https://api.quranpedia.net/embed-docs and https://quranpedia.net/api-docs.
- Next: verify word-ID mapping before automatic highlights, implement offline package installation if required, then exact-head CI and pinned-key APK.

## 2026-12-19 — Official Quranpedia download entry points added

- The reader now exposes a direct download link to the official meanings.json.gz file for Gharib al-Quran / word meanings and direct links to the official per-book dumps for Al-Baghawi (book 2), Al-Sa'di (book 3), Al-Tabari (book 4), and one identified Muyassar edition (book 2012), as well as the official Arabic catalogue page.
- Provider's current dump page identifies version 2026-12-16, gives each file's SHA-256/license metadata, and requires Quranpedia attribution/version when republishing downloadable datasets. Links open the provider's own files; Azkar does not mirror or republish them.
- NOT COMPLETE: opening a .gz download in the browser does not install it in Azkar. TafsirOfflinePackageDecoder remains disconnected from catalog/worker/installer/UI. Difficult-word highlights still need a verified dataset-to-canonical-ayah span mapper and local package store. Do not claim either feature is activated by these links.
- Official source: https://api.quranpedia.net/dumps?lang=ar ; API usage and download policy: https://api.quranpedia.net/.

## 2026-12-16 — Tafsir payload verification

- Added `TafsirOfflinePackageDecoder`: decodes the manifest and `entries.json` bytes, verifies SHA-256 over the exact content bytes before parsing, and validates each surah/ayah entry through the domain model.
- Added tests for valid decoding, tampered bytes, and invalid ayah references.
- Expected archive members are documented in the decoder KDoc; this is not yet connected to a downloader, signed catalog category, local installer, or UI.
- No tafsir edition is available until source, redistribution rights, and a publisher-signed catalog package are verified.

## 2026-12-16 — Tafsir domain contract groundwork

- Added a platform-neutral `TafsirOfflinePackage` model in `:core-domain`, keyed by exact surah/ayah references and retaining the source commentary string independently from Quran text.
- Added validation for valid surah/ayah bounds, non-empty content, non-empty editions, and duplicate ayah references, plus lookup and coverage-count APIs.
- Added unit tests for lookup, missing entries, invalid verse references, blank commentary, and duplicate keys.
- This is a domain contract only: no tafsir corpus, downloader, catalog publisher, UI download action, or redistribution permission is claimed. The app must not offer an edition until its exact publisher/source/license and signed package are verified.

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


## Clean current-main catalog publisher PR

- Restores the manual-only signed Tanzil catalog publisher and its Ed25519/provenance unit tests on a branch based on the latest main.
- Android verification CI now runs the publisher unit tests before validating the offline source package.
- Publication requires the matching dedicated Ed25519 secret and explicit authorization. No signing secret was accessed and no catalog was published.
- APK job remains skipped; this is not an APK or release change.


## 2026-12-09 — Tanzil Hafs/Uthmani source and reproducible package

- Adopted Tanzil Uthmani v1.1 as the Quran text source for the reader. The builder downloads XML from the official Tanzil form with Uthmani, pause marks, sajdah signs, and tatweel enabled, and copies each ayah string verbatim.
- Verified prior CI output: Actions run #1911, artifact `azkar-quran-offline-package-tanzil-v1.1`, ID 16217764820, reported size 308,457 bytes (about 301 KiB / 0.29 MiB for the artifact archive, not APK or installed-data size). Download via https://github.com/Mohammedazizhedia/Azkar/actions/runs/48167204272; expiry 2026-12-22 21:37 UTC.
- Structural metadata is fetched separately from Tanzil metadata v1.0 and guarded by its pinned SHA-256. The metadata's page mapping is not yet approved as exact KFGQPC page equivalence; the provenance audit records 56 ayah/page and 25 page-start mismatches against the KFGQPC-derived comparator.
- The app's importer/reader package path exists, but the CI artifact is temporary and is not a permanent production catalog URL. Permanent publication still requires the matching separate Ed25519 secret and successful manual publisher workflow.
- No APK build, catalog publication, app default URL change, version/build/package identity change, or device acceptance is claimed.
- Full details: `TANZIL_HAFS_TEXT_ADOPTION_2026-12-09.md`.


## 2026-12-09 — Quran.ws page renderer integration foundation

- Added the Quran.ws Hafs text adapter and QVP Compose renderer host on an isolated feature branch; details are in `QURAN_WS_INTEGRATION.md`.
- The current installer remains restricted to `quran_text`. No `madinah_pages` catalog package, page store, installer, or immutable QVP release manifest has been integrated yet.
- Do not show QVP pages as downloadable/installed or switch the live reader until a signed `madinah_pages` package and 604-page integrity validation are complete.
- Exact-head CI and device acceptance are pending; no APK or catalog publication is claimed.


## 2026-12-09 — Quran.ws page package path remains gated

- Quran.ws foundation PR #67 is merged to main. The exact-head verification run passed source/package validation, Kotlin/unit tests, Android test-source compilation and lint; no APK was built.
- Dedicated secure TAR.GZ installer work is in clean-base PR #69. It remains separate from the existing Tanzil `quran_text` ZIP installer. The previous stacked PR #68 is closed as superseded.
- The current installer does not publish a signed catalog item, schedule downloads, or expose page data in the UI. All 604 real word sidecars still require exact identity-set reconciliation before word taps are enabled.


## 2026-12-09 — Quran.ws page installer merged; catalog/download path still pending

- Secure Quran.ws Madinah TAR.GZ installer merged in PR #69 (commit `3f6eed072a3b8d550313da894328013fe778315b`). It is separate from the existing Tanzil `quran_text` ZIP installer.
- Exact-head CI #48324057139 passed; the CI report confirms the real upstream sidecar identity test passed for all 604 pages.
- This does not mean page downloads are live: there is still no published signed `madinah_pages` catalog entry and no dedicated TAR.GZ worker/UI connected to the installer.
- Keep the current worker allowlist for `quran_text`; implement a separate HTTPS-restricted TAR.GZ path with signed-catalog validation before enabling the page package in the Download Center.
- No APK or device acceptance is claimed from this merge.

## 2026-12-10 — Madinah pages reader and signed-catalog publishing (PR #83 pending)

- Reader wiring is proposed in PR #83: it discovers the separately installed Quran.ws page package, reads the selected verified QVP page off the UI thread, and renders it through `QuranWsPageSurface`. It preserves the existing Tanzil text package/store and Daily Plan page routing. This PR is Draft; exact-head CI and device acceptance are pending.
- The signed catalog publisher and reader wiring are consolidated in one clean PR #83 branch. It adds the Quran.ws `madinah_pages` entry only after the pinned 51,834,293-byte archive matches SHA-256 `ea87660242ebdbffa9aad5014d3b055536df60f4472f9630dd196bc5cd9e0a04` and the upstream 604-page/internal-manifest verifier succeeds.
- The page archive remains hosted by the immutable upstream Quran.ws release; Azkar publishes only its signed catalog metadata and does not re-host the archive.
- Publication still requires the repository secret `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64` matching the public key pinned in Android and a manual `publish_catalog=true` workflow dispatch. No secret has been accessed and no catalog has been published.
- After both PRs are merged and the catalog is published, paste `https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json` into the Download Center's signed-catalog URL field, press Update, then download the Madinah pages package.
- No APK, Release output, or physical-device acceptance is claimed by these source/documentation changes.

## 2026-12-10 — default catalog URL wired into the app (PR #83)

- The Download Center now pre-fills and uses this stable catalog URL by default, while keeping the field editable:
  `https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json`
- The default is supplied by `QuranDownloadCenterRepository.DEFAULT_SIGNED_CATALOG_URL`; a previously saved user URL still takes precedence.
- The UI explains that downloads are shown only after signature verification and that the default catalog must first be published.
- The URL was checked against GitHub and currently returns 404 because the `quran-content` branch has not yet been created/published. Do not tell users the catalog is live until the signed publication workflow succeeds.
- Exact-head CI for the URL-prefill change is pending at Actions run `48423012468`; the earlier base implementation passed its Android verification run, but that does not replace exact-head validation.



## 2026-12-10 — Signed production catalog published

- Publisher Actions run [#48434660875](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48434660875) completed successfully, including official Tanzil package validation, pinned Quran.ws 604-page archive verification, Ed25519 signing and branch publication.
- The `quran-content` branch is live and contains `catalog.json`, `catalog.json.sig`, `catalog.json.sha256` and `tanzil-hafs-uthmani-v1_1.zip`. Both the catalog and detached signature were fetched successfully.
- Stable catalog URL: https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json
- Catalog version 1.2 contains Tanzil Uthmani v1.1 Hafs text and Quran.ws Madinah Hafs pages `data-v0.7.0` (604 pages). The Madinah archive remains hosted by the pinned upstream Quran.ws release.
- **Remaining:** app-side catalog retrieval/signature acceptance, download/install behavior, update/retry/offline checks and real-device reading on Huawei MatePad 2023 and an Android phone. Publication success alone does not prove those app/device paths.
- No APK was built by the publisher workflow; Debug build and physical-device acceptance remain separate.


## 2026-12-10 — App-side review after signed catalog publication

- Reviewed current `main` implementation for `QuranDownloadCenterRepository`, `QuranCatalogSignatureVerifier`, `QuranDownloadCatalogParser`, both package download workers, the Tanzil ZIP repository/installer, the Quran.ws TAR.GZ installer, page store, Download Center UI, and reader wiring.
- Independently checked the published catalog bytes against `catalog.json.sha256` and verified the detached Ed25519 signature using the same pinned public key recorded in `CATALOG_PUBLISHING.md`. The checksum and signature both validate. The catalog contains the Tanzil Hafs/Uthmani text package and the pinned Quran.ws `data-v0.7.0` 604-page package.
- Static path review confirms that the app fetches the catalog and detached signature, verifies the exact catalog bytes before parsing, and re-verifies the signed entry in the relevant worker. `quran_text` uses its own ZIP installer; `madinah_pages` uses a separate TAR.GZ worker/installer with pinned URL, size, digest, redirect-host allowlist, archive inventory and internal hashes. Reader state refreshes the page-package presence when the Download Center closes.
- Exact-head CI for the code changes passed on PR #83 run [#48423136455](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48423136455) and PR #85 run [#48431109062](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48431109062). Both ran Kotlin/unit tests, Android test-source compilation, lint and Quran package validation; the APK job was skipped. Current main HEAD `4d27a89e5ef9c878367212a221f2d588e8aafa49` is a documentation-only checkpoint; its push workflow #48438903676 was skipped by the workflow's path/message gate, not failed.
- Review findings still open: (1) the Download Center's **Installed** tab displays only the primary `quran_text` package; the installed Madinah pages package is recognized on its catalog card but is not represented in that tab, and there is no page-package removal control there; (2) repository tests do not yet exercise either download worker's HTTP lifecycle (redirects, Range resume, interruption, disk-space and cleanup paths). Existing parser/signature/contract/installer/page-store tests do not replace those worker tests.
- No app runtime test, physical-device test, APK build, or offline reading acceptance is claimed. A Debug smoke-test APK remains appropriate after user-triggered workflow dispatch with `build_debug_apk=true`; do not build Release or change app identity/version/signing.


## 2026-12-16 — Rebuild implementation checkpoint: frame and download truthfulness

- Replaced the stretched full-page raster frame overlay with a resolution-independent Compose Canvas renderer. The approved emerald/gold visual direction and four selectable styles/five palettes are retained; thickness, ornament density and opacity now affect vector geometry/strokes.
- Added a proportional safe inset based on the shorter available page dimension, with bounded dp margins for portrait/landscape layouts. The verified Madinah page remains a separate untouched content layer; no Quran glyphs or page pixels are edited.
- The matching ayah medallion remains vector-drawn. The old approved raster resource is retained in the repository for provenance but is no longer used by the frame composable.
- Download Center source already exposes a full-screen dialog from the reader toolbar and the empty-reader action; its catalog currently supports the signed Tanzil text and Quran.ws 604-page package. The Installed tab lists both page and text packages.
- Clarified the catalog content list: Madinah pages are available in the current signed catalog; tafsir is explicitly unavailable until a publisher-signed, licensed package exists. The decoder/domain contract is not a downloadable tafsir edition.
- **Not yet verified:** Android compilation/CI for this new head, page rendering on phone/tablet, visual QA on first and dense Quran pages, and actual in-app catalog download/install on device. No APK was built and no release/merge was performed.
- Next closed gate: exact-head CI, then screenshot/device acceptance at page 1, dense text pages, portrait and landscape. Worker HTTP lifecycle tests and a licensed tafsir publisher package remain separate open tasks.


## 2026-12-21 — Quranpedia tafsir download size mismatch fixed (PR #218)

- Compared the four published archive sizes and SHA-256 digests against `quran-content/tafsir-catalog.json`.
- Updated the stale pinned values in `QuranpediaTafsirPackageDownloadWorker`: Al-Baghawi 4,432,847 bytes; Al-Saadi 3,681,049 bytes; Al-Tabari 9,724,530 bytes; Ibn Kathir 11,238,724 bytes. SHA-256 values now match the published catalog.
- Root cause of “حجم حزمة التفسير تجاوز الحد المسموح”: the worker rejected bytes as soon as the download exceeded its stale per-package expected size, even though the actual published archive was valid and below the global 24 MiB safety ceiling.
- Strict exact-size and SHA-256 verification are retained; this is not a relaxation of download security.
- PR #218 merged to `main` at `ebfa19479b6048e7b445dd06855d94e436c138e1`. No Android compile, download-on-device, or APK validation was run in this batch.
