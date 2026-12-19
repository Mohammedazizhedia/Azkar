# External source collection for Azkar V2

This workflow collects source data for later inspection and app integration. It does not commit downloaded datasets to the repository and does not download audio files.

## Run

After this workflow is merged into `main`:

1. Open the repository's **Actions** tab.
2. Select **Collect external Quran sources**.
3. Choose **Run workflow** on `main`.
4. Download the `Azkar-V2-External-Sources` artifact from the completed run.

## Contents

- `Tafsir/tafsir-book-3.json.gz`: Quranpedia book 3 (Al-Saadi).
- `Tafsir/tafsir-book-4.json.gz`: Quranpedia book 4 (Al-Tabari).
- `Tafsir/tafsir-book-136.json.gz`: Quranpedia book 136 (Ibn Kathir).
- `Tafsir/meanings.json.gz`: Quranpedia meanings dataset, if available.
- `Licenses/QURANPEDIA-LICENSE.md`: source license.
- `Reciters/reciters.json` and `Reciters/recitations.json`: MP3Quran API v4 catalogue responses.
- `Reciters/openapi-v4.json`: API schema.
- `SHA256SUMS.txt`: checksums for collected files.
- `MISSING_FILES.txt`: downloads or validations that failed.

## Sources

- Quranpedia dumps: https://quranpedia.net/dumps
- MP3Quran API documentation: https://docs.mp3quran.net/
- MP3Quran API v4: https://api.mp3quran.net/v4

The workflow preserves source downloads unchanged. It validates gzip and JSON containers but does not rewrite their contents. A failed download is logged rather than silently ignored. Audio is intentionally excluded; the app should fetch audio files on demand from the source URLs after coverage and metadata are checked.
