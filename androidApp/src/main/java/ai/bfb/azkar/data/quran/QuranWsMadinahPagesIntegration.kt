package ai.bfb.azkar.data.quran

import ai.bfb.azkar.data.quranws.QuranWsMadinahPackageContract
import ai.bfb.azkar.data.quranws.QuranWsMadinahPagesDownloadWorker
import ai.bfb.azkar.data.quranws.QuranWsPageStore
import android.content.Context
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.io.File

/** Azkar host adapter for the Quran.ws Madinah QVP/QVL renderer and package worker. */
internal class QuranWsMadinahPagesIntegration : QuranMadinahPagesIntegration {
    override fun validate(item: QuranDownloadCatalogItem) {
        QuranWsMadinahPackageContract.validate(item)
    }

    override fun enqueue(
        context: Context,
        uniqueWorkName: String,
        catalogUrl: String,
        item: QuranDownloadCatalogItem,
        constraints: Constraints,
        restartWaitingWork: Boolean
    ) {
        val request = OneTimeWorkRequestBuilder<QuranWsMadinahPagesDownloadWorker>()
            .setConstraints(constraints)
            .setInputData(
                Data.Builder()
                    .putString(QuranWsMadinahPagesDownloadWorker.KEY_CATALOG_URL, catalogUrl)
                    .putString(QuranWsMadinahPagesDownloadWorker.KEY_PACKAGE_ID, item.packageId)
                    .putLong(QuranWsMadinahPagesDownloadWorker.KEY_EXPECTED_SIZE, item.sizeBytes)
                    .build()
            )
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            uniqueWorkName,
            if (restartWaitingWork) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            request
        )
    }

    override fun isInstalled(context: Context): Boolean {
        val directory = File(context.filesDir, "quran-ws/madinah-pages-${QuranWsMadinahPackageContract.VERSION}")
        return runCatching {
            val store = QuranWsPageStore(directory)
            // Both QVP image and QVL letter layers are required for full page interaction.
            val firstPage = store.readPageAndLetterLayerBytes(1)
            val lastPage = store.readPageAndLetterLayerBytes(604)
            firstPage.first.isNotEmpty() && firstPage.second.isNotEmpty() &&
                lastPage.first.isNotEmpty() && lastPage.second.isNotEmpty()
        }.getOrDefault(false)
    }
}
