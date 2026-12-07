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
    fun bundledVersionThreeSourceImportsAll254ItemsAcrossEightSections() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val json = context.assets.open("content/azkar-encyclopedia-source.v3.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }

        val imported = AzkarEncyclopediaJsonImporter.importDraft(json, "asset-v3-test")

        assertEquals(254, imported.dhikr.size)
        assertEquals(254, imported.placements.size)
        assertEquals(8, imported.dhikr.mapNotNull { it.provenance.sourceLocator?.substringBefore(" / ") }.distinct().size)
        assertTrue(imported.dhikr.filter { it.id != "encyclopedia-after_prayer-015" }.all { it.editorialStatus == EditorialStatus.USER_SUBMITTED_UNVERIFIED })
        val maddad = imported.dhikr.single { it.id == "encyclopedia-after_prayer-015" }
        assertEquals(EditorialStatus.IJTIHAD, maddad.editorialStatus)
        assertTrue(imported.placements.single { it.dhikrId == maddad.id }.subgroupTitleAr == "الصلاة على النبي")
        assertEquals(CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED, imported.placements.single { it.dhikrId == maddad.id }.repetition.selectionPolicy)
        assertEquals(null, imported.placements.single { it.dhikrId == maddad.id }.repetition.defaultCount)
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
    }
}
