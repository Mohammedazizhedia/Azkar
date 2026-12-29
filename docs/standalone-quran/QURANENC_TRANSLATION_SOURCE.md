# QuranEnc translation source and redistribution conditions

Date: 2026-12-29

## Selected source
- Publisher: QuranEnc.com
- Developer API: https://quranenc.com/en/home/api
- Terms shown by the publisher: https://quranenc.com/en/home/api/terms
- Catalogue endpoint: https://quranenc.com/api/v1/translations/list/?localization=ar
- Surah endpoint: https://quranenc.com/api/v1/translation/sura/{translation_key}/{surah_number}
- The API documentation states that no sign-up or API key is required.

## Publisher conditions
QuranEnc states that translation content may be downloaded and republished under these conditions:
1. Do not modify, add to, or delete content.
2. Clearly credit the publisher and source, QuranEnc.com.
3. Include the translation edition/version when republishing.
4. Preserve the source-provided Arabic text, translation and footnotes without modification.
5. Send the publisher any notes or corrections about a translation.
6. Update to the latest version issued by QuranEnc.
7. Do not display inappropriate advertisements alongside translations of Quranic meanings.

These are publisher reuse conditions, not a blanket CC licence. The app therefore retains the original source response and its footnotes, records publisher/edition/version metadata, and rechecks the source version before installation.

## Offline package format
- Each installed translation contains the unmodified JSON response for each surah, stored as 001.json through 114.json.
- package.json records the translation key, language, direction, title, description, source version, source update timestamp, publisher, source URL, terms URL, installation timestamp and coverage totals.
- Installation is accepted only after all 114 surahs are present and the Hafs/Kufi ayah order and counts match 6,236 ayahs.
- A new version is staged separately and atomically replaces the previous version only after full validation.
- Transient network failures retain completed surah files for WorkManager retry. An invalid response is not installed.
- Source text, translation strings and footnotes are not normalized, rewritten, merged or edited.

## Remaining acceptance
- Exact-head Kotlin/unit/Android-test compilation/lint for the installer.
- One complete live download and offline lookup in the running app.
- No APK or emulator is created unless explicitly requested.
