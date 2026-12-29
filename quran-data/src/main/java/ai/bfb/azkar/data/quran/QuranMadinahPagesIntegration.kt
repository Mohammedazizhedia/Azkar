package ai.bfb.azkar.data.quran

import android.content.Context
import androidx.work.Constraints

/**
 * Host-owned bridge for the Quran.ws Madinah QVP/QVL package.
 * The reusable download repository depends on this contract, not on a specific renderer/store.
 */
interface QuranMadinahPagesIntegration {
    fun validate(item: QuranDownloadCatalogItem)

    fun enqueue(
        context: Context,
        uniqueWorkName: String,
        catalogUrl: String,
        item: QuranDownloadCatalogItem,
        constraints: Constraints,
        restartWaitingWork: Boolean
    )

    fun isInstalled(context: Context): Boolean
}
