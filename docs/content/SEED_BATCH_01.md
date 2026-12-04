# موسوعة الأذكار — الدفعة 1 (Seed Manifest)

**Source:** User-provided message in the Azkar project conversation, 2026-12-04.  
**Status:** Intake manifest captured; this is not yet a verified hadith edition or production database. Preserve the user's Arabic wording, virtues, and attributions as submitted until editorial verification.  
**Batch counts:** Morning 24; Evening 22; 46 session entries total. Shared adhkar remain separate session entries but should reference a shared canonical content record where text is identical.

## Morning (24)
| No. | Stable seed ID | Title | Initial target | Notes |
|---:|---|---|---:|---|
| 1 | morning-01 | آية الكرسي | 1 | |
| 2 | morning-02 | سورة الإخلاص | 3 | |
| 3 | morning-03 | سورة الفلق | 3 | |
| 4 | morning-04 | سورة الناس | 3 | |
| 5 | morning-05 | سيد الاستغفار | 1 | |
| 6 | morning-06 | أصبحنا وأصبح الملك لله | 1 | |
| 7 | morning-07 | اللهم بك أصبحنا | 1 | |
| 8 | morning-08 | اللهم ما أصبح بي من نعمة | 1 | |
| 9 | morning-09 | رضيت بالله رباً | 3 | |
| 10 | morning-10 | اللهم إني أصبحت أشهدك | 4 | |
| 11 | morning-11 | يا حي يا قيوم برحمتك أستغيث | 1 | |
| 12 | morning-12 | اللهم إني أسألك علماً نافعاً | 1 | After Fajr prayer |
| 13 | morning-13 | سبحان الله وبحمده عدد خلقه | 3 | |
| 14 | morning-14 | لا إله إلا الله وحده لا شريك له | 10 or 100 | Preserve selectable variant; source also mentions once when unable |
| 15 | morning-15 | سبحان الله وبحمده | 100 | |
| 16 | morning-16 | أستغفر الله وأتوب إليه | 100 | Daily |
| 17 | morning-17 | اللهم صل وسلم على نبينا محمد | 10 | |
| 18 | morning-18 | بسم الله الذي لا يضر مع اسمه شيء | 3 | |
| 19 | morning-19 | أعوذ بكلمات الله التامات من شر ما خلق | 3 | |
| 20 | morning-20 | اللهم إني أسألك العفو والعافية | 1 | |
| 21 | morning-21 | اللهم عافني في بدني | 3 | |
| 22 | morning-22 | اللهم عالم الغيب والشهادة | 1 | |
| 23 | morning-23 | حسبي الله لا إله إلا هو | 7 | |
| 24 | morning-24 | أصبحنا على فطرة الإسلام | 1 | |

## Evening (22)
| No. | Stable seed ID | Title | Initial target | Notes |
|---:|---|---|---:|---|
| 1 | evening-01 | آية الكرسي | 1 | |
| 2 | evening-02 | خواتيم سورة البقرة | 1 | |
| 3 | evening-03 | سورة الإخلاص | 3 | |
| 4 | evening-04 | سورة الفلق | 3 | |
| 5 | evening-05 | سورة الناس | 3 | |
| 6 | evening-06 | سيد الاستغفار | 1 | |
| 7 | evening-07 | أمسينا وأمسى الملك لله | 1 | |
| 8 | evening-08 | اللهم بك أمسينا | 1 | |
| 9 | evening-09 | اللهم ما أمسى بي من نعمة | 1 | |
| 10 | evening-10 | رضيت بالله رباً | 3 | |
| 11 | evening-11 | اللهم إني أمسيت أشهدك | 4 | |
| 12 | evening-12 | يا حي يا قيوم برحمتك أستغيث | 1 | |
| 13 | evening-13 | لا إله إلا الله وحده لا شريك له | 10 or 100 | Preserve selectable variant |
| 14 | evening-14 | سبحان الله وبحمده | 100 | |
| 15 | evening-15 | اللهم صل وسلم على نبينا محمد | 10 | |
| 16 | evening-16 | بسم الله الذي لا يضر مع اسمه شيء | 3 | |
| 17 | evening-17 | أعوذ بكلمات الله التامات من شر ما خلق | 3 | |
| 18 | evening-18 | اللهم إني أسألك العفو والعافية | 1 | |
| 19 | evening-19 | اللهم عافني في بدني | 3 | |
| 20 | evening-20 | اللهم عالم الغيب والشهادة | 1 | |
| 21 | evening-21 | حسبي الله لا إله إلا هو | 7 | |
| 22 | evening-22 | أمسينا على فطرة الإسلام | 1 | |

## Data model requirements for this batch
- Keep separate fields for Arabic title, Arabic body, target variants, timing/instructions, virtue, source/reference, narrator/source collection, grading, and editorial verification status.
- Do not flatten the count variants into a single arbitrary number.
- Store morning and evening usage separately, while allowing shared canonical text IDs for identical adhkar.
- Preserve exact submitted text as source material; do not silently normalize Quranic text, punctuation, tashkeel, hadith wording, virtue claims, or references.
- Mark user-submitted virtues and hadith attributions as **unverified submission** until independently checked. Do not present the app's editorial verification as complete.
- Later batches must append through stable IDs and must not overwrite user edits or repetition overrides.
- This manifest records the batch structure and initial targets only. Full text/virtue/source transcription into structured records remains the next content-ingestion task.
