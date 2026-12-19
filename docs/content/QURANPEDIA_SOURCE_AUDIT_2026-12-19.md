# Quranpedia and MP3Quran source audit — 2026-12-19

## Collection result

- First collector run: GitHub Actions run [50451944077](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50451944077).
- Uploaded artifact: `Azkar-V2-External-Sources`, 22,585,128 bytes; artifact expires 2027-01-18.
- Downloaded and inspected the nested ZIP. It contains three Quranpedia tafsir GZIP files, one meanings GZIP file, the Quranpedia license, and the MP3Quran reciter/recitation catalogues.
- The initial collector incorrectly rejected `openapi-v4.json` because it expected every JSON file to contain a `data` property. The file was removed and recorded in `MISSING_FILES.txt`. The workflow validator has now been corrected to accept OpenAPI/Swagger documents separately; a fresh exact-head collector run is required to confirm the schema is retained.

## Quranpedia coverage and schemas

- Dataset/license version in the dump: `2026-12-12`; license document version: `2026-12-16`.
- Tafsir book #3 — تيسير الكريم الرحمن (Al-Sa'di): 6,236 unique ayah records.
- Tafsir book #4 — جامع البيان في تأويل آي القرآن (Al-Tabari): 6,236 unique ayah records.
- Tafsir book #136 — تفسير القرآن العظيم (Ibn Kathir): 6,057 unique ayah records, 179 fewer than the 6,236-ayah corpus. Do not label this dump a complete full-Quran edition until the missing references are identified and filled from an authorized source.
- Tafsir rows use `ayahs[]` records with `surah`, `ayah`, and HTML-bearing `content`. The HTML must be sanitized/handled safely and source text preserved.
- Meanings dump: 4,799 ayah records and 20,244 word-meaning entries across four books: #491 السراج في بيان غريب القرآن (6,104 word entries), #1424 كلمات القرآن (5,903), #208 تذكرة الأريب في تفسير الغريب (5,491), and #327 التبيان في تفسير غريب القرآن (2,746).
- Meaning entries expose word text and meaning but do not provide a canonical QVP word index/offset. Do not use them to color Mushaf words by fuzzy text matching; repeated words and orthographic differences require exact Hafs/QVP alignment and explicit coverage tests.

## License and integration boundary

- Quranpedia states that in-app use is free. Redistributing these dumps as a downloadable dataset requires attribution to Quranpedia.net and the dump version. The source states that data is continuously corrected and points to `/api/v1/changes?since=2026-12-12` for updates.
- The collector does not download recitation audio. MP3Quran reciter and recitation catalogues are not a private offline audio library.
- Downloaded source files are not yet installed into Azkar. Offline Al-Sa'di/Al-Tabari/Ibn Kathir reader integration, package signing/versioning, source attribution in-app, HTML sanitization, missing-Ibn-Kathir coverage recovery, and device acceptance remain open.
