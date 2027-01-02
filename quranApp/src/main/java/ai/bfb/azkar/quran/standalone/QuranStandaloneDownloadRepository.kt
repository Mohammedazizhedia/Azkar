package ai.bfb.azkar.quran.standalone

import android.content.Context
import android.os.StatFs
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import ai.bfb.azkar.data.quran.QuranCatalogTrust
import ai.bfb.azkar.data.quran.QuranEncTranslationCatalogClient
import ai.bfb.azkar.data.quran.QuranEncTranslationDownloadWorker
import ai.bfb.azkar.data.quran.QuranEncTranslationPackageStore
import ai.bfb.azkar.data.quran.QuranDownloadCatalogContract
import ai.bfb.azkar.data.quran.QuranDownloadCatalogItem
import ai.bfb.azkar.data.quran.QuranOfflinePackageRepository
import ai.bfb.azkar.data.quran.QuranPinnedContentPackage
import ai.bfb.azkar.data.quran.QuranPinnedContentPackages
import ai.bfb.azkar.data.quran.QuranPackageDownloadWorker
import ai.bfb.azkar.data.quran.QuranSignedCatalogClient
import ai.bfb.azkar.data.quran.QuranicsWordMeaningPackageDownloadWorker
import ai.bfb.azkar.data.quran.QuranpediaTafsirPackageDownloadWorker
import ai.bfb.azkar.data.quran.TafsirOfflinePackageDownloadWorker
import ai.bfb.azkar.data.quran.TafsirOfflinePackageStore
import ai.bfb.azkar.data.quran.isSupportedQuranpediaTafsirPackage
import ai.bfb.azkar.data.quranws.QuranWsMadinahPackageContract
import ai.bfb.azkar.data.quranws.QuranWsMadinahPagesDownloadWorker
import ai.bfb.azkar.data.quranws.QuranWsPageStore
import java.io.File
import java.net.URL
import java.util.concurrent.TimeUnit

/** Signed-catalog downloader with a private standalone preferences namespace and WorkManager queue. */
class QuranStandaloneDownloadRepository(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
    private val workManager = WorkManager.getInstance(appContext)
    private val catalogClient = QuranSignedCatalogClient(QuranCatalogTrust)

    fun catalogUrl(): String = preferences.getString(KEY_CATALOG_URL, DEFAULT_CATALOG_URL).orEmpty()

    fun loadCatalog(): List<QuranDownloadCatalogItem> = catalogClient.load(catalogUrl())

    fun loadTranslationCatalog() = QuranEncTranslationCatalogClient.loadCatalog()

    fun installedTranslations() = QuranEncTranslationPackageStore(appContext).listInstalled()

    fun translationWorkInfos(): Map<String, WorkInfo> =
        workManager.getWorkInfosByTag(QuranEncTranslationDownloadWorker.TAG).get().mapNotNull { work ->
            val keyTag = work.tags.firstOrNull { it.startsWith(TRANSLATION_KEY_TAG_PREFIX) }
            keyTag?.removePrefix(TRANSLATION_KEY_TAG_PREFIX)?.let { it to work }
        }.toMap()

    fun enqueueTranslation(packageKey: String) {
        require(packageKey.matches(Regex("^[a-z0-9_]{2,80}$")))
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.UNMETERED).build()
        val request = OneTimeWorkRequestBuilder<QuranEncTranslationDownloadWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf(QuranEncTranslationDownloadWorker.KEY_TRANSLATION_KEY to packageKey))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag(TAG_TRANSLATIONS)
            .addTag(TRANSLATION_KEY_TAG_PREFIX + packageKey)
            .build()
        enqueueUnique(QuranEncTranslationDownloadWorker.uniqueWorkName(packageKey), request)
    }

    fun cancelTranslation(packageKey: String) {
        require(packageKey.matches(Regex("^[a-z0-9_]{2,80}$")))
        workManager.cancelUniqueWork(QuranEncTranslationDownloadWorker.uniqueWorkName(packageKey))
    }

    fun removeTranslation(packageKey: String) {
        QuranEncTranslationPackageStore(appContext).remove(packageKey)
    }

    fun selectedTranslationKey(): String =
        preferences.getString(KEY_SELECTED_TRANSLATION_KEY, "").orEmpty()

    fun selectTranslation(packageKey: String) {
        require(packageKey.matches(Regex("^[a-z0-9_]{2,80}$")))
        preferences.edit().putString(KEY_SELECTED_TRANSLATION_KEY, packageKey).apply()
    }

    fun pinnedContentPackages(): List<QuranPinnedContentPackage> =
        QuranPinnedContentPackages.tafsir + QuranPinnedContentPackages.wordMeanings

    fun isTasmeeAsrInstalled(): Boolean =
        QuranTasmeeAsrPackageStore(appContext).isInstalled()

    fun tasmeeAsrWorkInfo(): WorkInfo? =
        workManager.getWorkInfosForUniqueWork(QuranTasmeeAsrPackageContract.UNIQUE_WORK_NAME)
            .get().firstOrNull()

    fun enqueueTasmeeAsr() {
        val packageSize = QuranTasmeeAsrPackageContract.EXPECTED_SIZE_BYTES
        require(
            packageSize in 1..QuranTasmeeAsrPackageContract.MAX_PACKAGE_BYTES &&
                QuranTasmeeAsrPackageContract.SHA256.matches(Regex("^[a-fA-F0-9]{64}$"))
        ) {
            "حزمة التسميع لم تُنشر أو لم يُعتمد حجمها وبصمتها بعد."
        }
        require(!isTasmeeAsrInstalled()) { "حزمة التسميع مثبتة بالفعل." }
        val available = StatFs(appContext.filesDir.absolutePath).availableBytes
        require(available >= packageSize * 2 + QuranTasmeeAsrPackageContract.STORAGE_RESERVE_BYTES) {
            "المساحة المتاحة لا تكفي لتنزيل الحزمة وفكها بأمان."
        }
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .build()
        val request = OneTimeWorkRequestBuilder<QuranTasmeeAsrPackageDownloadWorker>()
            .setConstraints(constraints)
            .addTag(QuranTasmeeAsrPackageContract.TAG)
            .addTag(QuranTasmeeAsrPackageContract.UNIQUE_WORK_NAME)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        enqueueUnique(QuranTasmeeAsrPackageContract.UNIQUE_WORK_NAME, request)
    }

    fun cancelTasmeeAsr() {
        workManager.cancelUniqueWork(QuranTasmeeAsrPackageContract.UNIQUE_WORK_NAME)
    }

    fun removeTasmeeAsr() {
        cancelTasmeeAsr()
        QuranTasmeeAsrPackageStore(appContext).remove()
    }

    fun isPinnedContentInstalled(packageId: String): Boolean = when (packageId) {
        QuranPinnedContentPackages.wordMeanings.packageId ->
            runCatching {
                val packageData = QuranOfflinePackageRepository(appContext).load()
                packageData?.let {
                    it.manifest.packageId == packageId &&
                        it.manifest.includesWordMeanings &&
                        it.wordMeanings.isNotEmpty()
                } == true
            }.getOrDefault(false)
        else -> runCatching { TafsirOfflinePackageStore(appContext).isInstalled(packageId) }.getOrDefault(false)
    }

    fun pinnedContentWorkInfo(packageId: String): WorkInfo? =
        workManager.getWorkInfosForUniqueWork(pinnedContentWorkName(packageId)).get().firstOrNull()

    fun enqueuePinnedContent(packageId: String) {
        val packageInfo = pinnedContentPackages().firstOrNull { it.packageId == packageId }
            ?: error("الحزمة غير موجودة ضمن القائمة المثبتة المعتمدة.")
        val available = StatFs(appContext.filesDir.absolutePath).availableBytes
        require(available >= packageInfo.sizeBytes + STORAGE_RESERVE_BYTES) {
            "المساحة المتاحة لا تكفي لتنزيل الحزمة مع الاحتفاظ بمساحة تشغيل آمنة."
        }
        // The Quranics word-meaning archive is under 1 MB and is downloaded only
        // after an explicit tap, so do not leave it queued behind an unmetered-only constraint.
        val networkType = if (packageId == QuranPinnedContentPackages.wordMeanings.packageId) {
            NetworkType.CONNECTED
        } else {
            NetworkType.UNMETERED
        }
        val constraints = Constraints.Builder().setRequiredNetworkType(networkType).build()
        val name = pinnedContentWorkName(packageId)
        val request = when {
            packageId == QuranPinnedContentPackages.wordMeanings.packageId ->
                OneTimeWorkRequestBuilder<QuranicsWordMeaningPackageDownloadWorker>()
                    .setConstraints(constraints).addTag(TAG).addTag(name).build()
            packageId == TafsirOfflinePackageStore.AL_MUYASSAR_PACKAGE_ID ->
                OneTimeWorkRequestBuilder<TafsirOfflinePackageDownloadWorker>()
                    .setConstraints(constraints).addTag(TAG).addTag(name).build()
            isSupportedQuranpediaTafsirPackage(packageId) ->
                OneTimeWorkRequestBuilder<QuranpediaTafsirPackageDownloadWorker>()
                    .setConstraints(constraints)
                    .setInputData(workDataOf(QuranpediaTafsirPackageDownloadWorker.KEY_PACKAGE_ID to packageId))
                    .addTag(TAG).addTag(name).build()
            else -> error("الحزمة المثبتة مسبقًا غير معروفة.")
        }
        enqueueUnique(name, request)
    }

    fun cancelPinnedContent(packageId: String) {
        workManager.cancelUniqueWork(pinnedContentWorkName(packageId))
    }

    fun removePinnedTafsir(packageId: String) {
        require(packageId in QuranPinnedContentPackages.tafsir.map { it.packageId })
        TafsirOfflinePackageStore(appContext).remove(packageId)
    }

    private fun pinnedContentWorkName(packageId: String): String = when (packageId) {
        QuranPinnedContentPackages.wordMeanings.packageId -> QuranicsWordMeaningPackageDownloadWorker.UNIQUE_WORK_NAME
        TafsirOfflinePackageStore.AL_MUYASSAR_PACKAGE_ID -> TafsirOfflinePackageDownloadWorker.UNIQUE_WORK_NAME
        else -> "quran-tafsir-$packageId"
    }

    fun enqueue(item: QuranDownloadCatalogItem, allowMetered: Boolean = false) {
        val url = catalogUrl()
        require(isTrustedHttpsUrl(url)) { "رابط الكتالوج يجب أن يستخدم HTTPS." }
        val available = StatFs(appContext.filesDir.absolutePath).availableBytes
        // The small Uthmani corpus (308 KB) is user-requested, so allow any connected
        // network; large page/ASR downloads remain unmetered unless explicitly overridden.
        val allowConnected = allowMetered || item.category == QuranDownloadCatalogContract.CATEGORY_QURAN_TEXT
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(if (allowConnected) NetworkType.CONNECTED else NetworkType.UNMETERED)
            .build()
        val uniqueName = uniqueWorkName(item)

        val request = when (item.category) {
            QuranDownloadCatalogContract.CATEGORY_QURAN_TEXT -> {
                require(item.sourceName == QuranDownloadCatalogContract.TANZIL_SOURCE_NAME &&
                    item.sourceUrl == QuranDownloadCatalogContract.TANZIL_SOURCE_URL &&
                    item.licenseName == QuranDownloadCatalogContract.TANZIL_LICENSE_NAME &&
                    item.licenseUrl == QuranDownloadCatalogContract.TANZIL_LICENSE_URL
                ) { "مصدر نص القرآن أو ترخيصه لا يطابق المصدر المعتمد." }
                require(item.riwaya == "HAFS_AN_ASIM" && item.sizeBytes in 1..MAX_QURAN_TEXT_BYTES)
                require(available >= item.sizeBytes + STORAGE_RESERVE_BYTES) { "المساحة المتاحة لا تكفي لتنزيل حزمة النص." }
                OneTimeWorkRequestBuilder<QuranPackageDownloadWorker>()
                    .setConstraints(constraints)
                    .setInputData(workDataOf(
                        QuranPackageDownloadWorker.KEY_CATALOG_URL to url,
                        QuranPackageDownloadWorker.KEY_PACKAGE_ID to item.packageId,
                        QuranPackageDownloadWorker.KEY_EXPECTED_SIZE to item.sizeBytes
                    ))
                    .addTag(TAG).addTag(uniqueName).build()
            }
            QuranWsMadinahPackageContract.CATEGORY -> {
                QuranWsMadinahPackageContract.validate(item)
                require(available >= item.sizeBytes + MADINAH_EXPANSION_RESERVE_BYTES) {
                    "تحتاج صفحات المصحف مساحة إضافية لاستخراج الحزمة والتحقق منها."
                }
                OneTimeWorkRequestBuilder<QuranWsMadinahPagesDownloadWorker>()
                    .setConstraints(constraints)
                    .setInputData(workDataOf(
                        QuranWsMadinahPagesDownloadWorker.KEY_CATALOG_URL to url,
                        QuranWsMadinahPagesDownloadWorker.KEY_PACKAGE_ID to item.packageId,
                        QuranWsMadinahPagesDownloadWorker.KEY_EXPECTED_SIZE to item.sizeBytes
                    ))
                    .addTag(TAG).addTag(uniqueName).build()
            }
            "tafsir" -> {
                require(item.sizeBytes in 1..MAX_TAFSIR_ARCHIVE_BYTES)
                if (item.packageId == TafsirOfflinePackageStore.AL_MUYASSAR_PACKAGE_ID) {
                    OneTimeWorkRequestBuilder<TafsirOfflinePackageDownloadWorker>()
                        .setConstraints(constraints).addTag(TAG).addTag(uniqueName).build()
                } else {
                    require(isSupportedQuranpediaTafsirPackage(item.packageId)) {
                        "معرّف حزمة التفسير غير موجود في قائمة الإصدارات المثبتة."
                    }
                    OneTimeWorkRequestBuilder<QuranpediaTafsirPackageDownloadWorker>()
                        .setConstraints(constraints)
                        .setInputData(workDataOf(QuranpediaTafsirPackageDownloadWorker.KEY_PACKAGE_ID to item.packageId))
                        .addTag(TAG).addTag(uniqueName).build()
                }
            }
            QuranDownloadCatalogContract.CATEGORY_TAJWEED_WORD_MEANINGS -> {
                require(item.packageId == WORD_MEANINGS_PACKAGE_ID)
                require(item.sourceName == QuranDownloadCatalogContract.TANZIL_SOURCE_NAME &&
                    item.sourceUrl == QuranDownloadCatalogContract.TANZIL_SOURCE_URL &&
                    item.licenseName == QuranDownloadCatalogContract.TANZIL_LICENSE_NAME &&
                    item.licenseUrl == QuranDownloadCatalogContract.TANZIL_LICENSE_URL
                ) { "مصدر معاني الكلمات أو ترخيصها غير معتمد." }
                OneTimeWorkRequestBuilder<QuranicsWordMeaningPackageDownloadWorker>()
                    .setConstraints(constraints).addTag(TAG).addTag(uniqueName).build()
            }
            else -> error("هذه الحزمة تحتاج مخزنًا ومثبتًا مستقلين قبل السماح بتنزيلها.")
        }
        enqueueUnique(uniqueName, request)
    }

    fun restart(item: QuranDownloadCatalogItem) {
        cancel(item)
        enqueue(item, allowMetered = false)
    }

    fun cancel(item: QuranDownloadCatalogItem) {
        workManager.cancelUniqueWork(uniqueWorkName(item))
    }

    /** Legacy package-id cancellation for the original Quran text package queue. */
    fun cancel(packageId: String) {
        require(packageId.matches(PACKAGE_ID))
        workManager.cancelUniqueWork("quran-package-$packageId")
    }

    fun workInfo(item: QuranDownloadCatalogItem): WorkInfo? =
        workManager.getWorkInfosForUniqueWork(uniqueWorkName(item)).get().firstOrNull()

    fun isInstalled(item: QuranDownloadCatalogItem): Boolean = when (item.category) {
        QuranDownloadCatalogContract.CATEGORY_QURAN_TEXT ->
            runCatching { QuranOfflinePackageRepository(appContext).load()?.manifest?.packageId == item.packageId }.getOrDefault(false)
        QuranWsMadinahPackageContract.CATEGORY ->
            runCatching {
                val store = QuranWsPageStore(File(appContext.filesDir, "quran-ws/madinah-pages-${item.version}"))
                store.readPageBytes(1).isNotEmpty() && store.readLetterLayerBytes(604).isNotEmpty()
            }.getOrDefault(false)
        "tafsir" -> runCatching { TafsirOfflinePackageStore(appContext).isInstalled(item.packageId) }.getOrDefault(false)
        QuranDownloadCatalogContract.CATEGORY_TAJWEED_WORD_MEANINGS ->
            runCatching {
                val packageData = QuranOfflinePackageRepository(appContext).load()
                packageData?.let {
                    it.manifest.packageId == item.packageId &&
                        it.manifest.includesWordMeanings &&
                        it.wordMeanings.isNotEmpty()
                } == true
            }.getOrDefault(false)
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

    private fun enqueueUnique(name: String, request: OneTimeWorkRequest) {
        val previous = workManager.getWorkInfosForUniqueWork(name).get().firstOrNull()?.state
        val policy = if (previous == WorkInfo.State.FAILED || previous == WorkInfo.State.CANCELLED || previous == WorkInfo.State.SUCCEEDED) {
            ExistingWorkPolicy.REPLACE
        } else ExistingWorkPolicy.KEEP
        workManager.enqueueUniqueWork(name, policy, request)
    }

    private fun uniqueWorkName(item: QuranDownloadCatalogItem): String = when (item.category) {
        "tafsir" -> "quran-tafsir-${item.packageId}"
        QuranDownloadCatalogContract.CATEGORY_TAJWEED_WORD_MEANINGS -> QuranicsWordMeaningPackageDownloadWorker.UNIQUE_WORK_NAME
        else -> "quran-package-${item.packageId}"
    }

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
        private const val TAG_TRANSLATIONS = QuranEncTranslationDownloadWorker.TAG
        private const val TRANSLATION_KEY_TAG_PREFIX = "quran-enc-translation-key:"
        private const val KEY_SELECTED_TRANSLATION_KEY = "selected_translation_key"
        const val MAX_QURAN_TEXT_BYTES = 20L * 1024L * 1024L
        const val MAX_TAFSIR_ARCHIVE_BYTES = 24L * 1024L * 1024L
        const val STORAGE_RESERVE_BYTES = 10L * 1024L * 1024L
        const val MADINAH_EXPANSION_RESERVE_BYTES = 560L * 1024L * 1024L
        const val WORD_MEANINGS_PACKAGE_ID = "tanzil-hafs-uthmani-v1_1"
        val PACKAGE_ID = Regex("^[a-zA-Z0-9][a-zA-Z0-9._-]{0,95}$")
    }
}
