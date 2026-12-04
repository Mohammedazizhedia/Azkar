# موسوعة الأذكار — الدفعة 1

**Source:** النص الكامل الذي أرسله المستخدم في محادثة مشروع Azkar بتاريخ 2026-12-04.  
**Structured package:** `docs/content/seed-batch-01.v1.json`  
**Batch:** `seed-batch-01`, revision 1, status `draft`, schema v1.  
**Counts:** 24 morning placements + 22 evening placements = 46 placements; 47 canonical records because morning/evening wordings and editorial metadata are kept separate where they differ.  
**Editorial status:** All records are `user_submitted_unverified`. The submitted virtues, hadith attributions, grades, and Quran/hadith wording have not been independently verified.

## Morning (24 placements)

| Position | Placement ID | Initial target | Timing |
|---:|---|---:|---|
| 1 | morning-01 | 1 | |
| 2 | morning-02 | 3 | |
| 3 | morning-03 | 3 | |
| 4 | morning-04 | 3 | |
| 5 | morning-05 | 1 | |
| 6 | morning-06 | 1 | |
| 7 | morning-07 | 1 | |
| 8 | morning-08 | 1 | |
| 9 | morning-09 | 3 | |
| 10 | morning-10 | 4 | |
| 11 | morning-11 | 1 | |
| 12 | morning-12 | 1 | After Fajr prayer |
| 13 | morning-13 | 3 | |
| 14 | morning-14 | selectable: 1 / 10 / 100 | User supplied all three alternatives |
| 15 | morning-15 | 100 | |
| 16 | morning-16 | 100 | Daily |
| 17 | morning-17 | 10 | |
| 18 | morning-18 | 3 | |
| 19 | morning-19 | 3 | |
| 20 | morning-20 | 1 | |
| 21 | morning-21 | 3 | |
| 22 | morning-22 | 1 | |
| 23 | morning-23 | 7 | |
| 24 | morning-24 | 1 | |

## Evening (22 placements)

| Position | Placement ID | Initial target |
|---:|---|---:|
| 1 | evening-01 | 1 |
| 2 | evening-02 | 1 |
| 3 | evening-03 | 3 |
| 4 | evening-04 | 3 |
| 5 | evening-05 | 3 |
| 6 | evening-06 | 1 |
| 7 | evening-07 | 1 |
| 8 | evening-08 | 1 |
| 9 | evening-09 | 1 |
| 10 | evening-10 | 3 |
| 11 | evening-11 | 4 |
| 12 | evening-12 | 1 |
| 13 | evening-13 | selectable: 10 / 100 |
| 14 | evening-14 | 100 |
| 15 | evening-15 | 10 |
| 16 | evening-16 | 3 |
| 17 | evening-17 | 3 |
| 18 | evening-18 | 1 |
| 19 | evening-19 | 3 |
| 20 | evening-20 | 1 |
| 21 | evening-21 | 7 |
| 22 | evening-22 | 1 |

## Data handling

- The JSON package stores Arabic title, body, submitted virtue, reference text, provenance, editorial status, collection placement, repetition choices, and timing notes.
- The package is a `DRAFT`; it is not approved or automatically loaded into the home screen.
- Every record is marked `user_submitted_unverified`; do not display its religious claims as independently authenticated.
- Morning and evening are separate placements. Separate canonical records are used where wording, virtue, or references differ.
- User counters, progress, overrides, favorites, notes, sessions, and custom ordering remain outside the seed package.
- Do not silently normalize or edit submitted text. Corrections must be proposed as a new revision and reviewed through the content diff workflow.
- No Android build or tests have been run for this content-ingestion commit.
