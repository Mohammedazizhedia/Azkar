package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Test

class ContentIntegrityReportTest {
    @Test fun countsUnverifiedMissingMetadataAndDuplicateBodies() {
        val content = AdhkarCsvImporter.importDraft(
            "titleAr,bodyAr,reference,virtue\nذكر 1,نص مكرر,,\nذكر 2,\" نص   مكرر \",مرجع,فضل",
            "integrity-test"
        )
        val report = ContentIntegrityReport.from(content)
        assertEquals(2, report.totalRecords)
        assertEquals(2, report.unverifiedRecords)
        assertEquals(1, report.missingReferences)
        assertEquals(1, report.missingVirtues)
        assertEquals(1, report.duplicateBodyGroups)
        assertEquals(2, report.placements)
        assertEquals(0, report.unlinkedPlacements)
        assertEquals(BatchStatus.DRAFT, report.packageStatus)
    }
}
