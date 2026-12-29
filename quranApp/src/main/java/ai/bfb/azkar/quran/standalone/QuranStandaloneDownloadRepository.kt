package ai.bfb.azkar.quran.standalone

import android.content.Context
import android.os.StatFs
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import ai.bfb.azkar.data.quran.QuranCatalogTrust
import ai.bfb.azkar.data.quran.QuranDownloadCatalogContract
import ai.bfb.azkar.data.quran.QuranDownloadCatalogItem
import ai.bfb.azkar.data.quran.QuranPackageDownloadWorker
import ai.bfb.azkar.data.quran.TafsirOfflinePackageStore
import ai.bfb.azkar.data.quran.TafsirOfflinePackageDownloadWorker
import ai.bfb.azkar.data.quran.QuranpediaTafsirPackageDownloadWorker
import ai.bfb.azkar.data.quran.QuranicsWordMeaningPackageDownloadWorker
import ai.bfb.azkar.data.quran.isSupportedQuranpediaTafsirPackage
import ai.bfb.azkar.data.quran.QuranOfflinePackageRepository
import ai.bfb.azkar.data.quranws.QuranWsPageStore
import java.io.File
import ai.bfb.azkar.data.quran.QuranSignedCatalogClient
import ai.bfb.azkar.data.quran.QuranpediaTafsirPackageDownloadWorker
import ai.bfb.azkar.data.quran.QuranicsWordMeaningPackageDownloadWorker
import ai.bfb.azkar.data.quran.TafsirOfflinePackageStore
import ai.bfb.azkar.data.quranws.QuranWsMadinahPackageContract
import ai.bfb.azkar.data.quranws.QuranWsMadinahPagesDownloadWorker
import java.net.URL

/** Signed-catalog downloader with private preferences and WorkManager DB in the standalone app. */
class QuranStandaloneDownloadRepository(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
    private val workManager = WorkManager.getInstance(appContext)
    private val catalogClient = QuranSignedCatalogClient(QuranCatalogTrust)

    fun catalogUrl(): String = preferences.getString(KEY_CATALOG_URL, DEFAULT_CATALOG_URL).orEmpty()

    fun loadCatalog(): List<QuranDownloadCatalogItem> = catalogClient.load(catalogUrl())

    fun enqueue(item: QuranDownloadCatalogItem, allowMetered: Boolean = false) {
        val url = catalogUrl()
        require(isTrustedHttpsUrl(url)) { "رابط الكتالوج يجب أن يستخدم HTTPS." }
        val available = StatFs(appContext.filesDir.absolutePath).availableBytes
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(if (allowMetered) NetworkType.CONNECTED else NetworkType.UNMETERED)
            .build()
        val uniqueName = "quran-package-${item.packageId}"

        when (item.category) {
            QuranDownloadCatalogContract.CATEGORY_QURAN_TEXT -> {
                require(item.sourceName == QuranDownloadCatalogContract.TANZIL_SOURCE_NAME &&
                    item.sourceUrl == QuranDownloadCatalogContract.TANZIL_SOURCE_URL &&
                    item.licenseName == QuranDownloadCatalogContract.TANZIL_LICENSE_NAME &&
                    item.licenseUrl == QuranDownloadCatalogContract.TANZIL_LICENSE_URL
                ) { "مصدر نص القرآن أو ترخيصه لا يطابق المصدر المعتمد." }
                require(item.riwaya == "HAFS_AN_ASIM" && item.sizeBytes in 1..MAX_QURAN_TEXT_BYTES)
                require(available >= item.sizeBytes + STORAGE_RESERVE_BYTES) { "المساحة المتاحة لا تكفي لتنزيل حزمة النص." }
                val request = OneTimeWorkRequestBuilder<QuranPackageDownloadWorker>()
                    .setConstraints(constraints)
                    .setInputData(workDataOf(
                        QuranPackageDownloadWorker.KEY_CATALOG_URL to url,
                        QuranPackageDownloadWorker.KEY_PACKAGE_ID to item.packageId,
                        QuranPackageDownloadWorker.KEY_EXPECTED_SIZE to item.sizeBytes
                    ))
                    .addTag(TAG)
                    .addTag(uniqueName)
                    .build()
                val previous = workInfo(item)?.state
        val policy = if (previous == WorkInfo.State.FAILED || previous == WorkInfo.State.CANCELLED) {
            ExistingWorkPolicy.REPLACE
        } else {
            ExistingWorkPolicy.KEEP
        }
        workManager.enqueueUniqueWork(uniqueName, policy, request)
            }
            QuranWsMadinahPackageContract.CATEGORY -> {
                QuranWsMadinahPackageContract.validate(item)
                require(available >= item.sizeBytes + MADINAH_EXPANSION_RESERVE_BYTES) {
                    "تحتاج صفحات المصحف مساحة إضافية لاستخراج الحزمة والتحقق منها."
                }
                val request = OneTimeWorkRequestBuilder<QuranWsMadinahPagesDownloadWorker>()
                    .setConstraints(constraints)
                    .setInputData(workDataOf(
                        QuranWsMadinahPagesDownloadWorker.KEY_CATALOG_URL to url,
                        QuranWsMadinahPagesDownloadWorker.KEY_PACKAGE_ID to item.packageId,
                        QuranWsMadinahPagesDownloadWorker.KEY_EXPECTED_SIZE to item.sizeBytes
                    ))
                    .addTag(TAG)
                    .addTag(uniqueName)
                    .build()
                enqueueUnique(uniqueName, request, item)
            }
            "tafsir" -> {
                val request = if (item.packageId == TafsirOfflinePackageStore.AL_MUYASSAR_PACKAGE_ID) {
                    OneTimeWorkRequestBuilder<TafsirOfflinePackageDownloadWorker>()
                        .setConstraints(constraints)
                        .addTag(TAG).addTag(uniqueName).build()
                } else {
                    require(isSupportedQuranpediaTafsirPackage(item.packageId)) {
                        "معرّف حزمة التفسير غير موجود في قائمة الإصدارات المثبتة."
                    }
                    OneTimeWorkRequestBuilder<QuranpediaTafsirPackageDownloadWorker>()
                        .setConstraints(constraints)
                        .setInputData(workDataOf(QuranpediaTafsirPackageDownloadWorker.KEY_PACKAGE_ID to item.packageId))
                        .addTag(TAG).addTag(uniqueName).build()
                }
                workManager.enqueueUniqueWork(uniqueName, policy, request)
            }
            QuranDownloadCatalogContract.CATEGORY_TAJWEED_WORD_MEANINGS -> {
                require(item.packageId == "tanzil-hafs-uthmani-v1_1") {
                    "معرّف حزمة معاني الكلمات غير معتمد."
                }
                val request = OneTimeWorkRequestBuilder<QuranicsWordMeaningPackageDownloadWorker>()
                    .setConstraints(constraints)
                    .addTag(TAG).addTag(uniqueName).build()
                workManager.enqueueUniqueWork(uniqueName, policy, request)
            }
            "tafsir" -> {
                val supportedTafsirIds = setOf(TafsirOfflinePackageStore.QURANPEDIA_BAGHAWI_PACKAGE_ID, TafsirOfflinePackageStore.QURANPEDIA_SAADI_PACKAGE_ID, TafsirOfflinePackageStore.QURANPEDIA_TABARI_PACKAGE_ID, TafsirOfflinePackageStore.QURANPEDIA_IBN_KATHIR_PACKAGE_ID)
                require(item.packageId in supportedTafsirIds) { "حزمة التفسير غير معتمدة." }
                require(item.sizeBytes in 1..(24L * 1024L * 1024L))
                val tafsirWork = "quran-tafsir-" + item.packageId
                val request = OneTimeWorkRequestBuilder<QuranpediaTafsirPackageDownloadWorker>()
                    .setConstraints(constraints)
                    .setInputData(workDataOf(QuranpediaTafsirPackageDownloadWorker.KEY_PACKAGE_ID to item.packageId))
                    .addTag(TAG).addTag(tafsirWork).build()
                enqueueUnique(tafsirWork, request, item)
            }
            QuranDownloadCatalogContract.CATEGORY_TAJWEED_WORD_MEANINGS -> {
                require(item.packageId == QuranicsWordMeaningPackageDownloadWorker.EXPECTED_PACKAGE_ID) { "حزمة معاني الكلمات غير معتمدة." }
                require(item.sourceName == QuranDownloadCatalogContract.TANZIL_SOURCE_NAME && item.sourceUrl == QuranDownloadCatalogContract.TANZIL_SOURCE_URL && item.licenseName == QuranDownloadCatalogContract.TANZIL_LICENSE_NAME && item.licenseUrl == QuranDownloadCatalogContract.TANZIL_LICENSE_URL) { "مصدر معاني الكلمات أو ترخيصها غير معتمد." }
                val unique = QuranicsWordMeaningPackageDownloadWorker.UNIQUE_WORK_NAME
                val request = OneTimeWorkRequestBuilder<QuranicsWordMeaningPackageDownloadWorker>()
                    .setConstraints(constraints).addTag(TAG).addTag(unique).build()
                enqueueUnique(unique, request, item)
            }
            else -> error("هذه الحزمة تحتاج مخزنًا ومثبتًا مستقلين قبل السماح بتنزيلها.")
        }
    }

    fun restart(item: QuranDownloadCatalogItem) {
        cancel(item.packageId)
        enqueue(item, allowMetered = false)
    }

    fun cancel(packageId: String) {
        require(packageId.matches(PACKAGE_ID))
        workManager.cancelUniqueWork("quran-package-$packageId")
    }

    fun workInfo(item: QuranDownloadCatalogItem): WorkInfo? = workManager.getWorkInfosForUniqueWork(uniqueWorkName(item)).get().firstOrNull()

    fun isInstalled(item: QuranDownloadCatalogItem): Boolean = when (item.category) {
        QuranDownloadCatalogContract.CATEGORY_QURAN_TEXT ->
            runCatching { QuranOfflinePackageRepository(appContext).load() != null }.getOrDefault(false)
        QuranWsMadinahPackageContract.CATEGORY ->
            runCatching {
                QuranWsPageStore(File(appContext.filesDir, "quran-ws/madinah-pages-" + item.version))
            }.isSuccess
        "tafsir" -> runCatching { TafsirOfflinePackageStore(appContext).isInstalled(item.packageId) }.getOrDefault(false)
        QuranDownloadCatalogContract.CATEGORY_TAJWEED_WORD_MEANINGS ->
            runCatching { QuranOfflinePackageRepository(appContext).load()?.manifest?.includesWordMeanings == true }.getOrDefault(false)
        else -> false
    }

    fun remove(item: QuranDownloadCatalogItem) {
        when (item.category) {
            QuranDownloadCatalogContract.CATEGORY_QURAN_TEXT -> QuranOfflinePackageRepository(appContext).removeInstalledPackage()
            "tafsir" -> TafsirOfflinePackageStore(appContext).remove(item.packageId)
            else -> error("إزالة هذه الحزمة غير متاحة حتى لا تُحذف بيانات أخرى معها.")
        }
    }

    fun availableStorageBytes(): Long = StatFs(appContext.filesDir.absolutePath).availableBytes

    private fun isTrustedHttpsUrl(value: String): Boolean = runCatching {
        val parsed = URL(value)
        parsed.protocol.equals("https", true) && parsed.host.isNotBlank() &&
            parsed.userInfo == null && parsed.port in listOf(-1, 443) &&
            parsed.query == null && parsed.ref == null
    }.getOrDefault(false)

    private companion object {
        const val PREFERENCES = "quran_standalone_download_center_v1"
        const val KEY_CATALOG_URL = "signed_catalog_url"
        const val DEFAULT_CATALOG_URL = "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json"
        const val TAG = "quran-standalone-package-download"
        const val MAX_QURAN_TEXT_BYTES = 20L * 1024L * 1024L
        const val STORAGE_RESERVE_BYTES = 10L * 1024L * 1024L
        const val MADINAH_EXPANSION_RESERVE_BYTES = 560L * 1024L * 1024L
        val PACKAGE_ID = Regex("^[a-zA-Z0-9][a-zA-Z0-9._-]{0,95}$")
    }
}
