package ai.bfb.azkar.domain.content

import ai.bfb.azkar.domain.export.DhikrExportFormat
import ai.bfb.azkar.domain.export.DhikrExportRecord
import ai.bfb.azkar.domain.export.DhikrExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdhkarCsvImporterTest {
    @Test fun preservesAmbiguousArabicRepetitionForEditorialReviewInsteadOfGuessingOne() {
        val imported = AdhkarCsvImporter.importDraft(
            "titleAr,bodyAr,count\nذكر,نص,ثلاث مرات",
            "ambiguous-count"
        )
        val repetition = imported.placements.single().repetition
        assertNull(repetition.defaultCount)
        assertEquals(CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED, repetition.selectionPolicy)
        assertEquals("ثلاث مرات", repetition.sourceTextAr)
        assertEquals("ثلاث مرات", repetition.noteAr)
    }

    @Test fun parsesArabicIndicRepetitionDigitsWithoutChangingTheOriginalText() {
        val imported = AdhkarCsvImporter.importDraft(
            "titleAr,bodyAr,count\nذكر,نص,٣٣",
            "arabic-count"
        )
        val repetition = imported.placements.single().repetition
        assertEquals(33, repetition.defaultCount)
        assertEquals(CountSelectionPolicy.FIXED, repetition.selectionPolicy)
        assertEquals("٣٣", repetition.sourceTextAr)
    }

    @Test fun parsesEasternArabicIndicRepetitionDigitsWithoutChangingTheOriginalText() {
        val imported = AdhkarCsvImporter.importDraft(
            "titleAr,bodyAr,count\nذكر,نص,۳۳",
            "eastern-arabic-count"
        )
        val repetition = imported.placements.single().repetition
        assertEquals(33, repetition.defaultCount)
        assertEquals(CountSelectionPolicy.FIXED, repetition.selectionPolicy)
        assertEquals("۳۳", repetition.sourceTextAr)
    }

    @Test fun explicitSelectableOptionsDoNotDiscardAmbiguousSourceWording() {
        val imported = AdhkarCsvImporter.importDraft(
            "titleAr,bodyAr,count,options\nذكر,نص,ثلاث مرات,3;5;7",
            "ambiguous-selectable-count"
        )
        val repetition = imported.placements.single().repetition
        assertEquals(3, repetition.defaultCount)
        assertEquals(listOf(3, 5, 7), repetition.options)
        assertEquals(CountSelectionPolicy.USER_SELECTABLE, repetition.selectionPolicy)
        assertEquals("ثلاث مرات", repetition.sourceTextAr)
        assertEquals("ثلاث مرات", repetition.noteAr)
    }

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

    @Test fun exportedCsvCanBeImportedAgainWithoutLosingCanonicalArabicFields() {
        val csv = DhikrExporter.export(
            listOf(DhikrExportRecord(
                id = "morning-roundtrip",
                groupName = "أذكار الصباح",
                title = "ذكر الصباح",
                text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
                reference = "مرجع",
                virtue = "فضل",
                target = 33,
                note = "ملاحظة خاصة"
            )),
            DhikrExportFormat.CSV
        )
        val imported = AdhkarCsvImporter.importDraft(csv, "roundtrip-batch")
        assertEquals("ذكر الصباح", imported.dhikr.single().titleAr)
        assertEquals("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", imported.dhikr.single().bodyAr)
        assertEquals("مرجع", imported.dhikr.single().referenceText)
        assertEquals(33, imported.placements.single().repetition.defaultCount)
        assertEquals(DhikrCollection.MORNING, imported.placements.single().collection)
    }

    @Test fun importsGroupNameHeaderUsedByAzkarExporter() {
        val csv = "id,groupName,title,text,target\nitem-1,أذكار الصباح,ذكر الصباح,نص الذكر,3"
        val imported = AdhkarCsvImporter.importDraft(csv, "group-name-roundtrip")
        assertEquals(DhikrCollection.MORNING, imported.placements.single().collection)
    }

    @Test fun preservesExactBodyWhitespaceAndDiacritics() {
        val csv = "titleAr,bodyAr\nذكر,\"  سُبْحَانَ اللَّهِ  \""
        val imported = AdhkarCsvImporter.importDraft(csv, "exact-body")
        assertEquals("  سُبْحَانَ اللَّهِ  ", imported.dhikr.single().bodyAr)
    }

    @Test fun rejectsMissingColumnsAndUnclosedQuotes() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            AdhkarCsvImporter.importDraft("id,title\n1,ذكر", "batch-csv-3")
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            AdhkarCsvImporter.importDraft("titleAr,bodyAr\n\"bad,body", "batch-csv-4")
        }
    }

    @Test fun rejectsQuotesInsideUnquotedFieldsAndCharactersAfterClosingQuote() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            AdhkarCsvImporter.importDraft("titleAr,bodyAr\\nذِكر,نص \\"غير مكتمل", "quote-in-unquoted-field")
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            AdhkarCsvImporter.importDraft("titleAr,bodyAr\\nذِكر,\\\"نص\\\"زيادة", "characters-after-quote")
        }
    }

    @Test fun preservesNewlinesInsideQuotedDhikrText() {
        val imported = AdhkarCsvImporter.importDraft(
            "titleAr,bodyAr\\nذكر,\\\"السطر الأول\\nالسطر الثاني\\\"",
            "multiline-dhikr"
        )
        assertEquals("السطر الأول\\nالسطر الثاني", imported.dhikr.single().bodyAr)
    }

    @Test fun acceptsOnlyUsableRowsAndCreatesStableUniqueIds() {
        val result = AdhkarCsvImporter.importDraft("titleAr,bodyAr\nذكر,نص\nذكر آخر,نص آخر", "batch-csv-5")
        assertEquals(2, result.dhikr.size)
        assertEquals(2, result.dhikr.map { it.id }.distinct().size)
        assertTrue(result.placements.all { it.position > 0 })
    }
}
