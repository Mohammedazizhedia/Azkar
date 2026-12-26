package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Test

class ContentPackageJsonCodecTest {
    private fun packageWithTrigger() = ContentPackage(
        schemaVersion = 1,
        contentVersion = "1.0.0",
        batch = ContentBatch(
            id = "seed-1",
            revision = 1,
            status = BatchStatus.DRAFT,
            sourceDescription = "Codec round-trip fixture"
        ),
        dhikr = listOf(
            DhikrContent(
                id = "dhikr-1",
                titleAr = "",
                bodyAr = "النص كما ورد",
                provenance = ContentProvenance(
                    kind = ProvenanceKind.USER_MESSAGE,
                    batchId = "seed-1"
                )
            )
        ),
        placements = listOf(
            DhikrPlacement(
                id = "morning-1",
                dhikrId = "dhikr-1",
                collection = DhikrCollection.MORNING,
                position = 1,
                repetition = RepetitionDefinition(
                    defaultCount = 10,
                    options = listOf(10, 100),
                    selectionPolicy = CountSelectionPolicy.USER_SELECTABLE,
                    defaultComponents = listOf(
                        RepetitionComponent("part-a", "الجزء الأول", 3),
                        RepetitionComponent("part-b", "الجزء الثاني", 1)
                    ),
                    ijtihadiComponents = listOf(
                        RepetitionComponent("part-a", "الجزء الأول", 3),
                        RepetitionComponent("part-b", "الجزء الثاني", 1)
                    ),
                    requiresComponentCounts = true,
                    flexible = true
                ),
                sectionId = "group_001",
                sectionTitleAr = "الأوراد اليومية",
                subgroupId = "group_001_sub_01",
                subgroupTitleAr = "مجموعة فرعية أولى",
                subgroupIds = listOf("group_001_sub_01", "group_001_sub_02"),
                subgroupTitlesAr = listOf("مجموعة فرعية أولى", "مجموعة فرعية ثانية"),
                occasionTriggers = listOf(
                    HijriOccasionTrigger(
                        id = "friday",
                        type = HijriOccasionTriggerType.WEEKDAY,
                        weekdayIso = 5,
                        labelAr = "يوم الجمعة",
                        sourceReference = "fixture:friday"
                    )
                )
            )
        ),
        groupOrder = listOf("section:morning", "subgroup:morning:daily")
    )

    @Test
    fun preservesOccasionTriggersAcrossEncodeDecode() {
        val original = packageWithTrigger()
        assertEquals(original, ContentPackageJsonCodec.decode(ContentPackageJsonCodec.encode(original)))
    }

    @Test
    fun preservesBlankNamesOverlappingSubgroupsAndMultipartCounts() {
        val original = packageWithTrigger()
        val decoded = ContentPackageJsonCodec.decode(ContentPackageJsonCodec.encode(original))
        assertEquals("", decoded.dhikr.single().titleAr)
        val placement = decoded.placements.single()
        assertEquals(listOf("group_001_sub_01", "group_001_sub_02"), placement.subgroupIds)
        assertEquals(listOf(3, 1), placement.repetition.defaultComponents.map { it.value })
        assertEquals(true, placement.repetition.requiresComponentCounts)
        assertEquals(true, placement.repetition.flexible)
    }

    @Test
    fun acceptsLegacyPackageWithoutGroupOrder() {
        val encoded = ContentPackageJsonCodec.encode(packageWithTrigger())
        val legacy = encoded.replace(Regex(""",\s*"groupOrder"\s*:\s*\[[^]]*]"""), "")
        assertEquals(emptyList<String>(), ContentPackageJsonCodec.decode(legacy).groupOrder)
    }

    @Test
    fun treatsNullAndOmittedOccasionTriggersAsEmptyForV1Compatibility() {
        val encoded = ContentPackageJsonCodec.encode(packageWithTrigger())
        val withNull = encoded.replace(
            Regex(""""occasionTriggers": \[\s*\{.*?\}\s*\]""", RegexOption.DOT_MATCHES_ALL),
            """"occasionTriggers": null"""
        )
        assertEquals(
            emptyList<HijriOccasionTrigger>(),
            ContentPackageJsonCodec.decode(withNull).placements.single().occasionTriggers
        )

        val omitted = encoded.replace(
            Regex("""\s*"occasionTriggers": \[\s*\{.*?\}\s*\],?""", RegexOption.DOT_MATCHES_ALL),
            ""
        )
        assertEquals(
            emptyList<HijriOccasionTrigger>(),
            ContentPackageJsonCodec.decode(omitted).placements.single().occasionTriggers
        )
    }
}
