package ai.bfb.azkar.domain.content

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentPackageJsonCodecTest {
    private fun packageFixture() = ContentPackage(
        schemaVersion = 1,
        contentVersion = "1.0.0",
        batch = ContentBatch(
            id = "seed-1",
            revision = 2,
            status = BatchStatus.REVIEW,
            sourceDescription = "Codec round-trip fixture",
            submittedAt = "2026-12-04T12:00:00Z",
            supersedesRevision = 1,
            changeSummary = "Preserve selectable repetition values"
        ),
        dhikr = listOf(
            DhikrContent(
                id = "shared-dhikr",
                titleAr = "ذكر مشترك",
                bodyAr = "النص العربي كما ورد",
                virtueAr = "فضل تجريبي",
                referenceText = "مرجع للمراجعة",
                narrator = "راوٍ",
                hadithGrade = "غير محقق",
                editorialStatus = EditorialStatus.USER_SUBMITTED_UNVERIFIED,
                provenance = ContentProvenance(
                    kind = ProvenanceKind.USER_MESSAGE,
                    batchId = "seed-1",
                    sourceLocator = "conversation batch 1",
                    submittedAt = "2026-12-04T12:00:00Z"
                ),
                revision = 2,
                supersedesId = "shared-dhikr-v1"
            )
        ),
        placements = listOf(
            DhikrPlacement(
                id = "morning-placement",
                dhikrId = "shared-dhikr",
                collection = DhikrCollection.MORNING,
                position = 1,
                repetition = RepetitionDefinition(
                    defaultCount = 10,
                    options = listOf(10, 100),
                    selectionPolicy = CountSelectionPolicy.USER_SELECTABLE,
                    noteAr = "اختيار العدد حسب المصدر",
                    sourceTextAr = "عَشْرَ مَرَّاتٍ أَوْ مِائَةَ مَرَّةٍ"
                ),
                timingNoteAr = "بعد الفجر",
                sectionId = "morning",
                sectionTitleAr = "أذكار الصباح",
                subgroupId = null,
                subgroupTitleAr = null,
                sourceItemId = 1
            ),
            DhikrPlacement(
                id = "evening-placement",
                dhikrId = "shared-dhikr",
                collection = DhikrCollection.EVENING,
                position = 1,
                repetition = RepetitionDefinition(
                    defaultCount = 3,
                    selectionPolicy = CountSelectionPolicy.FIXED
                )
            )
        )
    )

    @Test
    fun encodeThenDecodePreservesEveryPackageField() {
        val original = packageFixture()
        val decoded = ContentPackageJsonCodec.decode(ContentPackageJsonCodec.encode(original))
        assertEquals(original, decoded)
    }

    @Test
    fun decodeRejectsUnknownFieldsBeforeCreatingModels() {
        val valid = ContentPackageJsonCodec.encode(packageFixture())
        val invalid = valid.replace(
            "\"contentVersion\": \"1.0.0\",",
            "\"contentVersion\": \"1.0.0\",\n  \"untrustedExtra\": true,"
        )
        assertThrows(IllegalArgumentException::class.java) {
            ContentPackageJsonCodec.decode(invalid)
        }
    }

    @Test
    fun bundledV13SourceIsCurrentAndV12SourceRemainsHistoricalArchive() {
        val v13Source = java.io.File("src/main/assets/content/azkar-encyclopedia-v13.source.json")
            .readText(Charsets.UTF_8)
        val v13Root = JSONObject(v13Source)
        val active = AzkarEncyclopediaJsonImporter.importDraft(v13Source, "codec-v13-current-test")
        assertEquals("encyclopedia-v13", active.contentVersion)
        assertEquals(439, active.dhikr.size)
        assertEquals(v13Root.getInt("total_unique_items"), active.dhikr.size)

        val v12Archive = java.io.File("src/main/assets/content/azkar-encyclopedia-v12.source.json")
            .readText(Charsets.UTF_8)
        val archiveRoot = JSONObject(v12Archive)
        assertTrue(archiveRoot.getString("title").contains("V12"))
        assertEquals(412, archiveRoot.getInt("total_unique_items"))
        assertEquals(412, archiveRoot.getJSONArray("master_items").length())
    }

    @Test
    fun sharedCanonicalDhikrCanBePlacedInMultipleCollections() {
        val decoded = ContentPackageJsonCodec.decode(ContentPackageJsonCodec.encode(packageFixture()))
        assertEquals(1, decoded.dhikr.size)
        assertEquals(2, decoded.placements.size)
        assertEquals(
            listOf(DhikrCollection.MORNING, DhikrCollection.EVENING),
            decoded.placements.map { it.collection }
        )
    }
}
