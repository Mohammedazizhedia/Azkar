package ai.bfb.azkar.domain.content

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AzkarEncyclopediaAssetImportTest {
    @Test
    fun bundledVersionTwoSourceImportsAll253ItemsAcrossEightSections() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val json = context.assets.open("content/azkar-encyclopedia-source.v2.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }

        val imported = AzkarEncyclopediaJsonImporter.importDraft(json, "asset-v2-test")

        assertEquals(253, imported.dhikr.size)
        assertEquals(253, imported.placements.size)
        assertEquals(8, imported.dhikr.mapNotNull { it.provenance.sourceLocator?.substringBefore(" / ") }.distinct().size)
        assertTrue(imported.dhikr.all { it.editorialStatus == EditorialStatus.USER_SUBMITTED_UNVERIFIED })
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
    }
}
