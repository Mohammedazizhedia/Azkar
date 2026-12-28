# Mushaf and Quran-wird integration — 2026-12-07

## Dropbox source audit

Reviewed the exact files in `/AZKAR/Elmoshaf`:

- User prompt and requirements: https://www.dropbox.com/scl/fi/4jus3w8j135tsogvh6naz
- Consolidated Kotlin reference code: https://www.dropbox.com/scl/fi/74lu4zwzxls9gyqpw66g8
- Adhkar JSON source: https://www.dropbox.com/scl/fi/artwqhx2aupx9axl6f8be

The Elmoshaf folder contains the prompt and the consolidated code document, but **no Quran text package, Madinah page images, font files, tajweed dataset, tafsir files, word-glossary files, translation package, or recitation audio**. The only JSON found at the Azkar root is the adhkar encyclopedia, not Quran text.

The only active adhkar source in the application is now `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`, copied from the user's `موسوعة_الأذكار_الشاملة_V11.json`. It declares 291 unique master records. The importer uses `master_items` and its group-membership matrix as the source of truth; no older JSON, imported legacy package, or seed batch is merged into it.

Older adhkar JSON assets and duplicate source copies were removed from the branch. On first launch after this migration, the local content store replaces old content-package revisions with this single DRAFT source. Counter progress, favorites, notes, and personalization remain in their separate stores. Later user revisions for this same source batch are preserved.

### Reader settings and tajweed package support
- Added independent persisted Mushaf paper themes: app theme, cream, white, sepia, and night.
- Added persisted controls for tajweed display, difficult-word highlighting, and highlight color.
- Extended the offline Quran package schema to accept optional `tajweed-ranges.json` only when the manifest declares it and its SHA-256 matches. Ranges are validated against exact UTF-16 positions in the unchanged ayah text. No tajweed rules are inferred.
- The settings screen records the chosen tafsir edition, but the tafsir files are not included or presented as installed. The app explicitly says so.
- Surah-virtue cards remain deferred until a source-attributed, licensed data package is supplied.

### Daily Quran wird and plan
- Added a persistent daily schedule model supporting pages, hizb, juz, and surah units.
- Added fixed schedule rules: Al-Mulk daily, Al-Waqiah daily, Al-Kahf on Friday, and Al-Baqarah on Saturday/Tuesday. These are editable/enablable in settings and do not claim special virtues.
- Today/tomorrow plan generation adds missing Quran tasks only, retains existing tasks and progress, and uses the existing reminder scheduler.
- Quran page visits continue to feed the existing per-task progress store. When all variable-wird tasks for the day are fully read, the next cursor advances once if automatic advancement is enabled.
- The app can deep-link generated tasks through the existing surah/juz/hizb/page resolver.

## Still blocked on source assets

These requirements are **not complete** until their exact source files are supplied/downloaded, license-reviewed, checksum-pinned, and tested:

1. Complete 6236-ayah Hafs/Uthmani offline Quran ZIP.
2. Official page-faithful Madinah Mushaf page artwork and the permitted font/layout assets.
3. Licensed tajweed range dataset (the importer/renderer contract is now supported, but no dataset is bundled).
4. Arabic word-meaning glossary with exact ayah offsets and source/licensing.
5. Complete licensed tafsir packages: Ibn Kathir, al-Tabari, al-Sa'di, and al-Muyassar.
6. Licensed translation package, if selected.
7. Offline recitation audio packages and download manager.
8. Quran widget integration using the selected ayah/reading state.
9. Tablet/phone visual acceptance for page rendering, font sizing, RTL, themes, and reading gestures.

The existing official source references are recorded in `docs/QURAN_TAFSIR_SOURCES.md`; they identify possible sources but do not mean their binaries are present in Dropbox or in the APK.

## Validation state

- Target remains `0.3.0-dev`, build 10, Debug only.
- Previous current-main build run `47803574031` failed: 203 tests executed, 6 failed. The Arabic hundred-count normalization and XLSX taxonomy/unverified-count defects have been corrected on this feature branch.
- New tests and this integration still require CI verification.
- No APK is claimed for this branch until its own workflow completes and artifacts are checked.


## Build validation

- Android PR verification is triggered by pull-request synchronization. Final merge and APK packaging remain pending a successful test, lint, and debug-build run.


## Content source alignment

The bundled Azkar encyclopedia source is now V11 (`azkar-encyclopedia-v11.source.json`), taken from the user's latest Dropbox upload on 2026-12-07. Quran/Mushaf implementation status above remains unchanged; this source update does not imply Quran text, page images, tafsir, tajweed data, or recitation audio have been bundled.


## Master prompt and roadmap consolidation — 2026-12-08

Authoritative execution documents:
- [Master execution prompt — المصحف](../المصحف.md)
- [Dedicated phased roadmap](../MUSHAF_ROADMAP.md)

### Review findings and current baseline
- Reviewed prior conversation requirements, all four Markdown files currently listed in Dropbox `/AZKAR/Elmoshaf`, current GitHub main tree, Quran package format, reader interaction/search/tafsir specifications, PROJECT_STATE, and Issue #5 with its comments.
- The supplied Dropbox material contributes product requirements and prototype concepts only. The older complete-code file contains incompatible legacy namespace/application/version assumptions; do not merge it wholesale.
- Current reader remains a LazyColumn ayah-card experience, not a true page-faithful 604-page Madinah Mushaf.
- Existing source has the ZIP importer and integrity checks, last-page persistence, offline search, bookmarks, paper themes, optional tajweed-range validation, local ayah reflections, sequential wird engine, full target-range resolver, Daily Plan navigation, and per-task/date page-open progress.
- No complete licensed corpus, official Madinah page assets, installed tajweed/word-meaning/tafsir/asbab/translation/audio packages were verified in the Dropbox folder or app state.
- Reflection storage is currently unencrypted SharedPreferences. Do not sync or back it up until an encryption/privacy design is approved.
- Page-open tracking is not evidence of actual reading or tadabbur.
- Issue #5 remains open. Existing test source is not proof of execution; run focused Quran tests and current-HEAD CI before marking gates complete.

No app source, Quran corpus, user data, version/build, or APK was changed in this documentation update.


## 2026-12-08 — تحديث الرؤية والدفعة البرمجية الأولى
- أُضيفت مقارنة ميزات رسمية: Quran for Android (الصفحات/التابلت/الإشارات/الصوت)، Quran.com Study Mode (دراسة الآية مع حفظ السياق)، Ayat (التنقل والتكرار والتفاسير)، Tarteel (اختبار الحفظ وإخفاء الآيات)، ومنظومة Quran.com (التدبر والملاحظات والتعلم).
- أُضيفت نقاط تميز أذكار: Quran-to-Life Loop، One Daily Journey، Context-preserving Study، Reflection Workspace، Adaptive Session Coach، Tablet Companion Layout، Trust Center.
- بدأ تنفيذ وضع القراءة المركّزة في `QuranReaderScreen.kt`، مع إخفاء أدوات الرأس المعتادة وتوفير خروج واضح وتقليل الحشو حول قائمة الآيات.
- حالة الكود: committed on feature branch؛ compile/CI والاختبارات البصرية لم تُشغّل/تُقبل بعد.
- Commit: `dc0b16b363ca9a10475757ce31f6fe2ebda70ccd`.
- لم يتم إنشاء APK أو تغيير version/build أو تعديل corpus أو دمج إلى main.

## 2026-12-08 — Study Lens implementation and CI
- Added a context-preserving ayah study dialog in `QuranReaderScreen.kt`: exact displayed ayah text, surah/ayah/page context, available word-meaning entries with source/edition labels, and a shortcut to the existing local reflection editor.
- Missing word-meaning packages are explicitly disclosed; the UI does not synthesize tafsir or word meanings.
- Code commit: `ebef5ff50796c5d0b238ecf5e6172707db27cedd`.
- PR workflow #1818 completed successfully: verification/build step, Debug APK/version metadata verification, packaging, and artifact uploads all succeeded.
- Run: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47999570000.
- Artifacts uploaded: `azkar-v0.3.0-dev-build10-debug-apk`, `azkar-v0.3.0-dev-build10-debug-package`, quality reports, and build metadata.
- CI success is not device acceptance. Phone/tablet visual validation remains pending.
- No Quran corpus/text or user data changed; version/build remain 0.3.0-dev / 10; no merge to main.

## 2026-12-08 — Study Lens accessibility
- Added a TalkBack custom accessibility action, «دراسة الآية», while retaining the existing share action and word-level interaction.
- Updated the on-screen hint to explain the ayah-surface study action.
- Source commit: `8a72635ae792f671760ea733a52ab665884b736c`.
- PR Workflow #1821 completed successfully, including verification, Debug APK build, metadata verification, ZIP packaging, test/lint reports, and artifact uploads: https://github.com/Mohammedazizhedia/Azkar/actions/runs/48000286754.
- This is CI evidence only. TalkBack behavior and visual/responsive acceptance on physical phone/tablet remain pending. Version/build unchanged: `0.3.0-dev` / `10`.


## 2026-12-08 — Tablet Companion Study Lens / CI #1830
- Added an adaptive side Study Lens pane for wide layouts (>=840dp) while preserving the phone dialog path.
- Pane shows the exact displayed ayah and surah/ayah/page context, sourced word meanings only, and entry to the existing local reflection editor. No unsourced Quran content is synthesized.
- Structural brace correction was committed before final validation. Final head: `ae3ccc9df47f6eeda54aa805340e2800b28cff82`.
- PR Workflow #1830 succeeded end-to-end: verification/tests/lint, Debug APK build, metadata verification, ZIP packaging, and artifact uploads.
- Run: https://github.com/Mohammedazizhedia/Azkar/actions/runs/48002550175.
- Confirmed artifacts: Debug APK, versioned ZIP package, quality reports, and build metadata/checksums. Available until 2026-12-22. Version/build remain `0.3.0-dev` / `10`.
- CI is not physical-device acceptance. Verify tablet/phone resizing, RTL pane order, visual spacing, and TalkBack on actual devices. No device test is claimed.
- No Quran corpus/text or user data changed; PR #29 remains open and unmerged.


## 2026-12-08 — مواصفات مركز تنزيلات المصحف
- Added `docs/quran/QURAN_DOWNLOAD_CENTER_SPEC.md` covering catalog, package categories, signature/hash trust model, resumable downloads, atomic installation, storage controls, privacy, and acceptance tests.
- Tanzil official terms reviewed: verbatim redistribution is allowed with attribution/link and preserved notice; changing the Quran text is prohibited. KFGQPC page assets remain a candidate source pending verification of the exact official release and its terms.
- This is a specification/decision batch only. No live catalog, hosted package asset, downloader code, or new APK has been created yet. Existing ZIP import remains the only confirmed package-install path.
- Next implementation must deliver a real HTTPS catalog and actual downloadable package before claiming in-app downloads are available. Version/build unchanged; no merge to main.


## 2026-12-08 — Download worker safety increment (separate work branch)
- Inspected the existing signed-catalog repository, WorkManager worker, primary ZIP installer, pinned Ed25519 public key, and Tanzil package-builder workflow.
- Found that the worker previously ignored the signed catalog's declared `sizeBytes` and did not verify the total size in a resumed `Content-Range` response. It also routed every catalog category into the single primary Quran-text installer.
- Hardened the worker to validate the declared package size, require the resumed range's total to match that signed size, verify final downloaded byte count before SHA-256, and reject non-`quran_text` categories until separate stores exist.
- Code commits: `219cbf330565a7574767e0c66204ee2c7b17f9b4` and `2513e058a0d74ca39bb0f668e74d59a9d8c3d131` on `work/mushaf-download-center-integrity`.
- **Not yet validated:** no CI run or APK has been produced for this separate branch. The active PR #29 build #1848 targets its own head and must not be confused with this work.
- Still missing: Download Center UI, live signed catalog endpoint and hosted package release asset, catalog-signing pipeline, installed-package manager, and separate storage/validators for optional packages. No download feature is claimed as available in the app.
- No merge to `main`; version/build unchanged (`0.3.0-dev` / `10`).


## 2026-12-08 — Workflow #1848 diagnosis and compile fix
- Workflow #1848 (48017062876) completed with failure at :androidApp:compileDebugKotlin; the exact compiler errors were unresolved BuildConfig references in QuranDownloadCenterRepository.kt:122 and QuranPackageDownloadWorker.kt:136.
- The Python Tanzil package build/validation step succeeded and the package artifact azkar-quran-offline-package-tanzil-v1.1 was uploaded (308,457 bytes; SHA-256 49d9f9d148789ee888ddeb1b23aad57849f45459e4d4eb72b31784ed63b732df; expires 2026-12-22). This is a CI artifact, not a durable production download URL.
- Added explicit import ai.bfb.azkar.BuildConfig to both downloader classes on work/mushaf-download-center-integrity (commits 5cdcd86c1c1843c087f0e3b791541a1b8bdffd17 and 9e5cc1ff3bd70d2436d17cc72fe2e195e1c42010).
- The fix is committed but not yet CI-verified. No APK was produced by #1848 because compilation failed before APK verification/package upload.


## 2026-12-08 — Ed25519 Android API compatibility
- Official Android API documentation lists the built-in Ed25519 Signature algorithm from API 33; the app minSdk is 26. The previous JCA implementation would therefore fail on supported pre-Android-13 devices when loading/verifying a catalog.
- Added Bouncy Castle 1.87 lightweight Ed25519 verification in QuranCatalogSignatureVerifier.kt and routed both catalog loading and worker revalidation through it. The pinned X.509 public key and detached signature protocol remain unchanged.
- Added RFC 8032 known-answer tests for a valid empty-message signature and rejection of changed catalog bytes.
- Changes are on work/mushaf-download-center-integrity only; not yet CI-tested or device-tested. Do not merge or claim Android 12/HarmonyOS compatibility until CI and physical-device verification pass.


## 2026-12-08 — Download Center UI first slice (separate work branch)
- Added QuranDownloadCenterDialog.kt and an entry point from the Quran reader toolbar.
- The UI has tabs for available downloads, installed packages, and local ZIP import. The installed tab shows the current package provenance/version/counts/hash; import reuses the existing validated ZIP picker.
- The available tab explicitly states that no live signed catalog or durable hosted package URL is published yet. It contains no fake download actions and does not claim optional packages are available.
- The UI is a first interface slice only. It is not yet connected to live catalog loading, WorkManager progress/cancel/resume controls, storage management, or optional-package stores.
- Code is on work/mushaf-download-center-integrity only and has not been compiled, CI-tested, or device-tested. Do not include it in an APK claim until a new successful run.


## 2026-12-08 — PR #29 build recovery verified
- PR #29 Workflow #1850 (`48018232715`) completed successfully on PR head `a895d879e70994227bf458d17047ac63ee420d66` after the BuildConfig import fix was added to that PR branch.
- Confirmed uploaded artifacts: Debug APK, Debug ZIP package, build metadata, quality reports, and Tanzil Quran offline package artifact. Artifact expiry: 2026-12-22.
- This validates the PR #29 code at that exact head, including the BuildConfig compile fix. It does not validate the separate `work/mushaf-download-center-integrity` changes added afterward (Bouncy Castle Ed25519 compatibility, RFC 8032 tests, download-center dialog), which still need their own CI run.
- No physical-device test, no durable catalog/package hosting, no production in-app download, no merge to main. Version/build remain 0.3.0-dev / 10.


## 2026-12-08 combined integration update

- Combined branch: work/prayer-mushaf-download-center-integration.
- Download Center is wired to a signed catalog and WorkManager, with strict Tanzil-only standalone Quran-text provenance, signed size/SHA-256 checks, package-manifest provenance matching, cancellation/resume, storage checks, and installed-package management.
- KFGQPC official vector-source rights are verified for software use; 604 rendered page images and reader integration remain incomplete.
- Quran Foundation content must use Content Sync rather than standalone packages. The app/backend integration and developer credentials remain prerequisites.
- CI #1852 passed the combined PR tree without producing an APK. No APK/device test/main merge has occurred.


## 2026-12-08 — Merged integration status

- Consolidated PR #30 merged to main at 245a46be2cf02c3f65757f02bd633170554bc382.
- CI #1853 succeeded on the merged PR head. It ran tests, Kotlin compilation, Android test-source compilation, lint, and Tanzil package validation; it did not assemble or upload an APK.
- Standalone Quran text is restricted to the verified Tanzil Project / CC BY 3.0 / Hafs an Asim provenance, with signed catalog metadata checked against the embedded package manifest.
- KFGQPC official vector source rights are verified for software use; the 604-page image package and reader integration remain incomplete.
- Quran Foundation content requires authenticated Content Sync via a backend relay; no client secret is embedded in the app.
- No live catalog URL/durable signed package host has been published. No APK/device update test has been performed. Version/build remain 0.3.0-dev / 10.



## 2026-12-18 — Mushaf visual design implementation

- Selected and applied an Azkar-native Andalusian ornament direction: deep emerald `#123D32`, matte gold `#B99A5B`, restrained opacity and fine line work.
- Reworked `QuranOrnamentalFrame.kt` as native Canvas vectors with a double-line page frame, sparse geometric diamonds, and corner rosettes. The Quran page renderer, page bytes, text, and page geometry remain unchanged.
- Updated `QuranReaderScreen.kt`: immersive mode now hides the page navigation/counter strip together with the compact toolbar; the ornament settings panel includes a live preview, style and palette selection, opacity/stroke/density controls, disable, save, reset, and cancel.
- Rebuilt `docs/design/mushaf-visual-preview.html` as a responsive RTL visual companion for phone/tablet and light/dark, with navigation, index/search/bookmark, tafsir/audio/memorization, and appearance panels. Its page uses neutral placeholders, not Quran text.
- Design implementation commits are tracked on `design/mushaf-visual-system-2026-12-18` and PR #134.
- Figma file `j4FpTuPmO2bWd3CTVxRyKE` exists as a destination only. Figma MCP Starter call quota blocked canvas authoring; no completed Figma screens are claimed.
- Android Verification workflow run `50293353061` was observed as pending at the time of this note. Do not mark CI green until the run completes on the exact head.
- Still required: inspect workflow result, fix any compile/test failures, TalkBack/accessibility review, physical phone and Huawei MatePad checks in portrait/landscape. No APK or device acceptance is claimed.
- No Quran corpus, source text, source page assets, package ID, signing configuration, version/build, or user data was changed.


## Current main release candidate — 2026-12-28

This section supersedes earlier implementation snapshots in this document.

### Native page display
- The persisted reader choice is Pages by default, with Text as an explicit alternative.
- Presentation stage 0 is the default Normal Hafs page fit.
- Stage 1 is Expand: QVP native magnification, reduced reader chrome, and expanded line leading.
- Stage 2 is Focus: keeps the native magnification and removes the page frame and remaining visual distractions.
- Quran text, glyph geometry, and page aspect ratio are not reflowed or stretched.
- On page turns, the last complete page remains visible until the destination page bytes and sidecar are ready; failed reads do not blank the reader.
- CI passed on the current V13/Mushaf code: workflow run https://github.com/Mohammedazizhedia/Azkar/actions/runs/52277090700.

### Signed offline page package
- Stable catalog: https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json
- The catalog signature was verified with the Ed25519 public key pinned in Android.
- The catalog lists the standalone Hafs Quran text package and the official 604-page Madinah package, pinned to Quran.ws `data-v0.7.0`.
- The Madinah archive is approximately 51.8 MB and is downloaded once through the in-app Download Center; after installation, native page reading is offline.

### Build 41 review package
- Version 13.0.0, build 41, application ID `ai.bfb.azkar.debug`.
- Signed Debug APK package/version/signature verification passed: https://github.com/Mohammedazizhedia/Azkar/actions/runs/52278536291.
- APK SHA-256: `a62e4c5ab461cf2a1f0ed9fa1d57915fa2b292cda44a4655459894af1776a066`.
- No emulator was run. Physical acceptance is pending: measure actual page-area utilization and test page turns, gestures, word interactions, ornaments, and portrait/landscape on phone and tablet.
