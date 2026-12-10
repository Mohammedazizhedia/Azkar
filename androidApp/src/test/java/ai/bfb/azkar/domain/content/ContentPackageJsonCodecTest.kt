package ai.bfb.azkar.domain.content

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
                occasionTriggers = listOf(HijriOccasionTrigger(
                    id = "ramadan-trigger", type = HijriOccasionTriggerType.HIJRI_MONTH,
                    hijriMonth = 9, labelAr = "رمضان", sourceReference = "مرجع للمراجعة"
                )),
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
        ),
        groupOrder = listOf("section:morning", "subgroup:morning:after-fajr", "collection:general")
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
    fun legacyPackageWithoutGroupOrderDecodesWithSourceDefault() {
        val root = org.json.JSONObject(ContentPackageJsonCodec.encode(packageFixture()))
        root.remove("groupOrder")
        val decoded = ContentPackageJsonCodec.decode(root.toString())
        assertEquals(emptyList<String>(), decoded.groupOrder)
    }

    @Test
    fun groupOrderRejectsDuplicateKeys() {
        val root = org.json.JSONObject(ContentPackageJsonCodec.encode(packageFixture()))
        root.put("groupOrder", org.json.JSONArray(listOf("section:morning", "section:morning")))
        assertThrows(IllegalArgumentException::class.java) {
            ContentPackageJsonCodec.decode(root.toString())
        }
    }

    @Test
    fun v11SourceImportsAsTheOnlyCurrentEncyclopedia() {
        val source = java.io.File("src/main/assets/content/azkar-encyclopedia-v11.source.json")
            .readText(Charsets.UTF_8)
        val imported = AzkarEncyclopediaJsonImporter.importDraft(source, "codec-v11-source-test")
        assertEquals(288, imported.dhikr.size)
        assertEquals(347, imported.placements.size)
        assertEquals(0, imported.placements.count { it.sectionId == null })
        assertTrue(imported.placements.all { it.occasionTriggers.isEmpty() })
        assertEquals(false, imported.dhikr.any { it.bodyAr.contains("حقل نوع المادة") })
        assertEquals(false, imported.placements.any { it.sectionTitleAr.orEmpty().contains("خصائص التطبيق") })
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
