package ai.bfb.azkar.data.quran

/** Built-in packages whose exact URLs, archive sizes and SHA-256 values are pinned in workers. */
data class QuranPinnedContentPackage(
    val packageId: String,
    val category: String,
    val title: String,
    val sourceEdition: String,
    val coverageLabel: String,
    val sizeBytes: Long,
    val version: String
)

object QuranPinnedContentPackages {
    val tafsir: List<QuranPinnedContentPackage> = listOf(
        QuranPinnedContentPackage(
            TafsirOfflinePackageStore.AL_MUYASSAR_PACKAGE_ID, "tafsir",
            "التفسير الميسر", "QuranEnc • الإصدار 1.0.1",
            "6236 آية • تغطية كاملة", 582_039L, "1.0.1"
        ),
        QuranPinnedContentPackage(
            TafsirOfflinePackageStore.QURANPEDIA_BAGHAWI_PACKAGE_ID, "tafsir",
            "معالم التنزيل — البغوي", "Quranpedia • طبعة دار طيبة • إصدار 2026-12-22",
            "6236 آية • تغطية كاملة", 4_432_901L, "2026-12-22"
        ),
        QuranPinnedContentPackage(
            TafsirOfflinePackageStore.QURANPEDIA_SAADI_PACKAGE_ID, "tafsir",
            "تيسير الكريم الرحمن — السعدي", "Quranpedia • مؤسسة الرسالة • إصدار 2026-12-22",
            "6236 آية • تغطية كاملة", 3_681_092L, "2026-12-22"
        ),
        QuranPinnedContentPackage(
            TafsirOfflinePackageStore.QURANPEDIA_TABARI_PACKAGE_ID, "tafsir",
            "جامع البيان — الطبري", "Quranpedia • مؤسسة الرسالة • إصدار 2026-12-22",
            "6236 آية • تغطية كاملة", 9_724_577L, "2026-12-22"
        ),
        QuranPinnedContentPackage(
            TafsirOfflinePackageStore.QURANPEDIA_IBN_KATHIR_PACKAGE_ID, "tafsir",
            "تفسير القرآن العظيم — ابن كثير", "Quranpedia • دار الكتب العلمية • إصدار 2026-08-10",
            "6236 آية • تغطية كاملة", 11_238_810L, "2026-08-10"
        )
    )

    val wordMeanings = QuranPinnedContentPackage(
        QuranicsWordMeaningPackageDownloadWorker.EXPECTED_PACKAGE_ID,
        QuranDownloadCatalogContract.CATEGORY_TAJWEED_WORD_MEANINGS,
        "معاني الكلمات القرآنية — Quranics v5",
        "Quranics • الإصدار 1.1+quranics-v5-20261125",
        "معاني كلمات مرتبطة بالنص العثماني المعتمد",
        889_638L,
        "v5"
    )
}
