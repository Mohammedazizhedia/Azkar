package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdhkarCsvImporterTest {
    @Test fun importsAzkarCsvExportAsUnverifiedDraftAndPreservesArabic() {
        val csv = "\uFEFFid,group,title,text,reference,virtue,target,note\n" +
            "morning-one,أذكار الصباح,ذكر الصباح,\"سُبْحَانَ اللَّهِ, وَبِحَمْدِهِ\",مرجع,فضل,33,ملاحظة\n"
        val result = AdhkarCsvImporter.importDraft(csv, "batch-csv-1")
        assertEquals(BatchStatus.DRAFT, result.batch.status)
        assertEquals(EditorialStatus.USER_SUBMITTED_UNVERIFIED, result.dhikr.single().editorialStatus)
        assertEquals("سُبْحَانَ اللَّهِ, وَبِحَمْدِهِ", result.dhikr.single().bodyAr)
        assertEquals(DhikrCollection.MORNING, result.placements.single().collection)
        assertEquals(33, result.placements.single().repetition.defaultCount)
    }

    @Test fun supportsSelectableRepetitionOptionsAndEscapedQuotes() {
        val csv = "titleAr,bodyAr,group,target,options\n" +
            "\"ذكر \"\"مهم\"\"\",\"نص\",evening,3,\"3;5;7\"\n"
        val result = AdhkarCsvImporter.importDraft(csv, "batch-csv-2")
        assertEquals("ذكر \"مهم\"", result.dhikr.single().titleAr)
        assertEquals(listOf(3, 5, 7), result.placements.single().repetition.options)
        assertEquals(CountSelectionPolicy.USER_SELECTABLE, result.placements.single().repetition.selectionPolicy)
    }

    @Test fun rejectsMissingColumnsAndUnclosedQuotes() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            AdhkarCsvImporter.importDraft("id,title\n1,ذكر", "batch-csv-3")
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            AdhkarCsvImporter.importDraft("titleAr,bodyAr\n\"bad,body", "batch-csv-4")
        }
    }

    @Test fun acceptsOnlyUsableRowsAndCreatesStableUniqueIds() {
        val result = AdhkarCsvImporter.importDraft("titleAr,bodyAr\nذكر,نص\nذكر آخر,نص آخر", "batch-csv-5")
        assertEquals(2, result.dhikr.size)
        assertEquals(2, result.dhikr.map { it.id }.distinct().size)
        assertTrue(result.placements.all { it.position > 0 })
    }
}
