# V13 status update — official active dataset (2026-12-27)

- Status: `official-active`; release `13.0.0`; content revision 15.
- The user approved promotion of the existing V13 content. No new content was added during promotion.
- Android now loads `androidApp/src/main/assets/content/azkar-encyclopedia-v13.source.json`.
- V12 remains unchanged as the previous-release reference and rollback source.
- The importer preserves V12-lineage IDs for legacy records so existing user progress remains addressable.
- The historical draft/merge-gate notes below describe the state before this approval and are retained as provenance, not current instructions.

## 2026-12-27 — V13 revision 4: Quranic prophetic supplication coverage

- Added three independently verified Quranic entries: Musa's context-specific request at Al-A'raf 7:143 (446), the joint plea of Musa and Harun at Taha 20:45 (447), and Sulayman's supplication at An-Naml 27:19 (448).
- Reconfirmed existing Musa records 108 and 109 (Al-Qasas 28:21 and 28:24); reused them without duplicating their text. Record 109 is now also present in the Mushaf-order subgroup; record 108 is included in the existing hardship/relief subgroup.
- Prophet-dua index: 51 positions. V13 totals: 425 master records, 414 canonical items, 28 parent groups / 625 runtime references, 110 subgroups / 707 references.
- All three new entries carry contextual notes and no fixed devotional count or special virtue. Source matrix memberships and V12 remain unchanged.
- V13 remains `draft-not-merged`; run the dedicated V13 validator on this exact revision before marking CI complete.

## 2026-12-27 — V13 revision 3: 316/412 reviewed and retained separately

- Reviewed the wording and contexts against Abu Dawud 3767, Tirmidhi 1858, Bukhari 5376, and Muslim 2022.
- Decision: retain 316 and 412 as separate canonical records. Record 316 focuses on the formula said after forgetting the initial basmala; record 412 combines the initial basmala with the forgetfulness instruction. The transmitted wording also differs.
- No text, source citation, count, ID, group/subgroup membership, alias, or taxonomy changed. All V13 totals remain unchanged.
- V13 is still `draft-not-merged`; V12 remains unchanged and canonical for the app. No APK or emulator.

## 2026-12-27 — V13 revision 2

- V13 draft version: `13.0.0-draft.2`, revision 2.
- Resolved the exact duplicate pair `198/342` after checking the source evidence: the matching Musnad Ahmad number is `20430`, not `20428`; Sunan Abi Dawud 5090 also carries the morning/evening repetition context.
- Kept record 342 in `master_items` with its full original text, blank name, count variant, source row, and source membership evidence. Its original citation string is preserved in `source_citation_original`; the corrected citation is recorded, and 342 now aliases canonical record 198.
- Removed only the duplicate runtime placement for the alias; source matrix rows were not deleted or reclassified.
- New computed totals: 411 canonical items, 622 runtime group references, 110 subgroups / 698 references, 274 curated subgroup references, 6 explicit aliases.
- V13 semantic parity checks were run against the fetched GitHub files and passed for IDs, alias resolution, group parity, subgroup coverage, icons, counters, and V13 schema identity. GitHub Actions workflow is active; no V13 workflow run result has yet been observed.
- The 316/412 food wording pair remains separate because the transmitted wordings and contexts differ; no merge was attempted.
- V12 asset remains unchanged at blob SHA `43af6a365513d27a1f353cccdc67b608685bd0e1`.

# مساحة عمل موسوعة الأذكار V13 — مسودة غير مدمجة

## الحالة

- الحالة: `draft-not-merged`
- المستودع: `Mohammedazizhedia/Azkar`
- الفرع: `main`
- ملف V13 المستقل: `androidApp/src/main/assets/content/azkar-encyclopedia-v13.source.json`
- Schema: `docs/schemas/azkar-encyclopedia-v13.schema.json`
- Validator: `scripts/validate_azkar_encyclopedia_v13.py`
- Workflow: `.github/workflows/validate-azkar-encyclopedia-v13.yml`
- هدف الدمج المستقبلي: `androidApp/src/main/assets/content/azkar-encyclopedia-v12.source.json`
- أساس V13: V12 release `12.0.1`, revision `7`
- V12 source blob SHA: `43af6a365513d27a1f353cccdc67b608685bd0e1`

## قواعد الفصل والدمج

1. V12 يظل المصدر الوحيد المعتمد داخل التطبيق.
2. V13 ملف مستقل؛ لا تعدّل V12 عند تنفيذ أي تحديث خاص بـ V13.
3. V13 بدأ بنسخة مطابقة من أحدث V12، دون حذف أو إعادة تصنيف أو تعديل نص أو عدد أو عضوية.
4. أي تعديل لاحق في V13 يسجل في `v13_workspace.change_ledger` و`dataset_changelog`.
5. لا تستبدل V12 بملف V13 كاملًا عند الدمج. الدمج المستقبلي يكون على هيئة deltas فقط بعد المقارنة مع base SHA.
6. IDs الحالية ثابتة. السجلات الجديدة تستخدم IDs أعلى من أعلى ID في V13، مع فحص التصادم قبل الدمج.
7. لا تُدمج aliases أو اختلافات الروايات/الأعداد آليًا. تُراجع كل حالة منفردة.
8. لا تغيّر تصنيف المصدر أو أسماء المجموعات وترتيبها دون موافقة صريحة.
9. لا تحذف أي ذكر أو مصدر أو سجل بسبب ضعف التوثيق؛ غيّر حالة التوثيق مع سببها فقط.
10. لا تعتبر نجاح validator اعتمادًا شرعيًا للمحتوى.

## لقطة الأساس المحسوبة

- schema_version: `3`
- V13 draft release: `13.0.0-draft.1`
- revision: `1`
- source records: `388`
- master records: `422`
- unique canonical items: `412`
- parent groups: `28`
- group references: `623`
- subgroups: `110`
- subgroup references: `699`
- highest allocated ID: `445`
- Prophet dua index: `48`

## خطة تحديث V13

### أولوية المحتوى
- مراجعة الفجوات القرآنية وأدعية الأنبياء من المصحف كاملًا، مع التحقق من اللفظ والسياق وعدم اقتطاع السرد.
- متابعة المراجعة الحديثية للأذكار اليومية والأدعية، مع الفصل بين صحة النص والنسبة والعدد والفضل.
- حسم الحالات المفتوحة الموروثة من V12 بالتحقيق، لا بمجرد التشابه النصي.
- تدقيق التكرار اللفظي والسياقي، مع الحفاظ على اختلاف الروايات والأعداد.
- مراجعة المجموعات والفروع والأيقونات؛ لا تنشئ فرعًا إلا عند وجود معنى مستقل، ولا تغيّر taxonomy دون موافقة.

### أولوية البنية
- الحفاظ على canonical record واحد لكل متن، مع many-to-many references.
- تحديث العدادات والفهارس والتدقيقات وسجل التغيير في نفس دفعة JSON.
- إبقاء schema_version كما هو عند الإضافات المتوافقة.
- تشغيل schema + semantic validator على كل تحديث.
- لا تربط V13 بملف Android asset النشط ولا تغيّر اختبارات V12 حتى يصدر قرار دمج مستقل.

### بوابة الدمج المستقبلية
- مقارنة V13 مع base SHA المسجل.
- إنشاء تقرير delta: سجلات جديدة، تعديلات نص/مصدر/عدد، تغييرات العضويات، الفروع والأيقونات.
- حل أي تعارض ID أو alias أو count أو taxonomy يدويًا.
- تشغيل validator V12 بعد تطبيق deltas على نسخة الدمج المرشحة.
- موافقة المستخدم على القرارات التصنيفية/الشرعية المختلف عليها.
- لا دمج ولا استبدال ولا APK قبل موافقة صريحة.

## حدود التنفيذ

- لا APK ولا Emulator دون طلب صريح.
- لا ترفع محتوى غير محقق على أنه موثق.
- لا تستخدم Git branch منفصل؛ V13 dataset منفصل داخل المسار المخصص على main.
- لا تطلب من المستخدم تنزيل الملفات أو تشغيل أوامر محلية.


## 2026-12-27 — V13 revision 10: Hadith Qudsi batch 5

- Added record 468: Abu Hurayrah's narration «كذبني ابن آدم ولم يكن له ذلك» from Sahih al-Bukhari 4974. The parallel wording at Bukhari 4975 is documented as a wording variant, not duplicated or blended into the chosen text.
- Added record 469: «أنا مع عبدي إذا هو ذكرني وتحركت بي شفتاه» from Ibn Majah 3792, Ahmad 10968, and Ibn Hibban 815; graded sahih by al-Albani in Sahih Ibn Majah 3074.
- Record 469 is distinct from record 451 («أنا عند ظن عبدي بي») and has its own wording and takhrij.
- New V13 totals: 446 master records, 435 unique items, 29 parent groups, and 20 Hadith Qudsi texts in group_029. Runtime group placements: 647. Source-matrix memberships unchanged.
- Both records are study/reading texts only; no devotional repetition count or timing is assigned.
- Exact JSON revision: `13.0.0-draft.10`; V13 remains `draft-not-merged`. V12 remains the sole active Android content asset.
- Sources: https://dorar.net/h/JtAUaZjP/osoul ; https://dorar.net/h/oAlKYHuP/osoul ; https://dorar.net/h/9LNy0hWF/osoul


## 2026-12-27 — V13 revision 11: Hadith Qudsi batch 6

- Added record 470: the narration «يا ابن آدم مرضت فلم تعدني» in Sahih Muslim 2569, narrated by Abu Hurayrah رضي الله عنه. The text includes the three connected contexts: visiting the sick, feeding the hungry, and giving water.
- Added record 471: the narration «من ذا الذي يتألى علي أن لا أغفر لفلان» in Sahih Muslim 2621, narrated by Jundub ibn Abdullah رضي الله عنه. The wording «أو كما قال» is retained as it appears in Muslim's report.
- New V13 totals: 448 master records, 437 unique items, 29 parent groups, 22 Hadith Qudsi texts in group_029, and 649 runtime group placements. Source-matrix memberships remain unchanged.
- Both records are for reading/study only; no devotional repetition count or timing is assigned. V13 remains `draft-not-merged`; V12 remains the sole active Android dataset.
- Sources: https://dorar.net/h/RjoWce91/osoul ; https://dorar.net/h/UljE4D0I ; https://hadeethenc.com/ar/browse/hadith/3415


## 2026-12-27 — V13 revision 12: Hadith Qudsi batch 7

- Added record 472: Abu Hurayrah's narration «أعددت لعبادي الصالحين ما لا عين رأت» using the wording of Sahih al-Bukhari 4779, also narrated in Sahih Muslim 2824.
- Added record 473: «إذا أحب عبدي لقائي أحببت لقاءه» using the explicit divine-speech wording in Sahih al-Bukhari 7504. Muslim 2685 is documented as a parallel explanatory wording, not an identical text and not blended into the Bukhari matn.
- New V13 totals: 450 master records, 439 canonical items, 29 parent groups, 24 Hadith Qudsi texts in group_029, and 651 runtime group placements. Source-matrix memberships remain unchanged; 26 parent items remain unassigned to a subgroup without forced classification.
- Both records are for reading/study only; no devotional repetition count or timing is assigned. V13 remains `draft-not-merged`; V12 remains the sole active Android dataset.
- Sources: https://dorar.net/h/GXxGniFg/osoul ; https://dorar.net/h/lHDjA8sO?osoul=1 ; https://dorar.net/hadith/sharh/13938


## 2026-12-27 — V13 revision 12 validation result

- V13 schema/semantic validation: PASS for exact JSON commit `238e2425df854eb25fb8b223c1b139476d66fc57` ([run 52148393195](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52148393195)).
- The initial run exposed missing explicit unassigned-subgroup references for records 472–473; both were added to the existing group_029 unassigned list, with no artificial subgroup created. The rerun passed.


## 2026-12-27 — V13 revision 13 duplicate reconciliation

- A full-text audit found that record 472 repeats the narration already represented by canonical record 457 («أعددت لعبادي الصالحين ما لا عين رأت»), and record 473 repeats canonical record 459 («إذا أحب عبدي لقائي أحببت لقاءه»).
- Both 472 and 473 remain intact in `master_items` with their independent source references and review notes; they are now explicit aliases to 457 and 459. Only their duplicate runtime placements were removed.
- Corrected totals: 450 master records, 437 canonical unique items, 22 distinct Hadith Qudsi texts, 649 runtime group placements. V12 and source-matrix membership are unchanged.

## 2026-12-27 — V13 revision 14: Hadith Qudsi batch 8

- Added record 474: Abu Mas'ud Uqbah ibn Amr al-Ansari's narration «حوسب رجل ممن كان قبلكم... قال الله عز وجل: نحن أحق بذلك منك، تجاوزوا عنه».
- Source: Sahih Muslim 1561; graded sahih in the hadith encyclopedia. This is a distinct report and was not found among existing V13 texts.
- Record 474 is a reading/study text only; no devotional repetition count or timing is assigned.
- Totals: 451 master records, 438 canonical unique items, 23 distinct Hadith Qudsi texts in group_029, and 650 runtime placements. V13 remains unmerged; V12 remains unchanged.
- References: https://dorar.net/hadith/sharh/215201 ; https://sunnah.com/qudsi40:12


## 2026-12-27 — V13 revision 15: Hadith Qudsi batch 9

- Added record 475: Abu Hurayrah's narration «إن الله تبارك وتعالى إذا أحب عبدا نادى جبريل» using Sahih al-Bukhari 7485. Sahih Muslim 2637 contains a longer related wording that adds the contrast of love and hatred; it is documented as a parallel variant and not blended into the adopted Bukhari text.
- No existing V13 item matched the key wording «أحب فلانا فأحبه» / «دعا جبريل» / «نادى جبريل».
- New totals: 452 master records, 439 canonical unique items, 24 distinct Hadith Qudsi texts in group_029, 651 runtime placements, and 26 parent items without a source subgroup.
- No devotional count or timing is assigned. V13 remains unmerged; V12 remains unchanged.
- References: https://dorar.net/h/5PspVFtN?osoul=1 ; https://dorar.net/h/e1WhzEvn/osoul


## 2026-12-27 — V13 revision 15 validation result

- V13 schema/semantic validation: PASS for exact JSON commit `0c7d36c815b6cc3221113c280395a44eca5baa62` ([run 52150856455](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52150856455)).
- Android verification was cancelled by the repository's workflow concurrency behavior; the APK workflow was skipped. No APK was built and no emulator was run.
