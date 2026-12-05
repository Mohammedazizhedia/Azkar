package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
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
    fun encyclopediaDraftAssetPreservesAllSectionsAndRecords() {
        val asset = java.io.File("src/main/assets/content/azkar-encyclopedia-draft.v1.json")
        assertEquals(true, asset.isFile)
        val decoded = ContentPackageJsonCodec.decode(asset.readText(Charsets.UTF_8))
        assertEquals(235, decoded.dhikr.size)
        assertEquals(235, decoded.placements.size)
        assertEquals(
            setOf("morning", "evening", "after_prayer", "sleep", "occasions", "ruqyah", "daily_awrad", "hijab_verses"),
            decoded.placements.mapNotNull { it.sectionId }.toSet()
        )
        assertEquals(9, decoded.placements.filter { it.sectionId == "daily_awrad" }.mapNotNull { it.subgroupId }.distinct().size)
        assertEquals(4, decoded.placements.filter { it.sectionId == "hijab_verses" }.mapNotNull { it.subgroupId }.distinct().size)
        assertEquals(5, decoded.placements.filter { it.sectionId == "ruqyah" }.mapNotNull { it.subgroupId }.distinct().size)
        assertEquals(235, decoded.dhikr.count { it.editorialStatus == EditorialStatus.USER_SUBMITTED_UNVERIFIED })
        assertEquals("مَرَّةً وَاحِدَةً", decoded.placements.first().repetition.sourceTextAr)
        assertEquals(40, decoded.placements.count { it.repetition.selectionPolicy == CountSelectionPolicy.USER_SELECTABLE })
        assertEquals(35, decoded.placements.count { it.repetition.selectionPolicy == CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED })
        val threeWay = decoded.placements.first { it.id == "encyclopedia-ruqyah-001" }.repetition
        assertEquals(listOf(1, 3, 7), threeWay.options)
        assertEquals(1, threeWay.defaultCount)
        val mixed = decoded.placements.first { it.id == "encyclopedia-after_prayer-003" }.repetition
        assertEquals(null, mixed.defaultCount)
        assertEquals(CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED, mixed.selectionPolicy)
        assertEquals(3, decoded.placements.count { it.repetition.selectionPolicy == CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED && it.repetition.sourceTextAr?.contains("يُكَرِّرُهَا") == true })
    }

    @Test
    fun legacySeedPackageStillDecodesWithoutNewOptionalFields() {
        val asset = java.io.File("src/main/assets/content/seed-batch-01.v1.json")
        val decoded = ContentPackageJsonCodec.decode(asset.readText(Charsets.UTF_8))
        assertEquals(47, decoded.dhikr.size)
        assertEquals(null, decoded.placements.first().sectionId)
        assertEquals(null, decoded.placements.first().repetition.sourceTextAr)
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
