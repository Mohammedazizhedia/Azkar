package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ContentModelsTest {
    private fun canonical(id: String = "dhikr-1") = DhikrContent(
        id = id,
        titleAr = "ذكر تجريبي",
        bodyAr = "نص تجريبي محفوظ كما ورد",
        provenance = ContentProvenance(ProvenanceKind.USER_MESSAGE, "batch-1")
    )

    private fun placement(
        id: String = "morning-1",
        dhikrId: String = "dhikr-1",
        count: Int? = 1,
        options: List<Int> = emptyList(),
        policy: CountSelectionPolicy = CountSelectionPolicy.FIXED
    ) = DhikrPlacement(
        id = id,
        dhikrId = dhikrId,
        collection = DhikrCollection.MORNING,
        position = 1,
        repetition = RepetitionDefinition(count, options, policy)
    )

    private fun batch() = ContentBatch(
        id = "batch-1",
        revision = 1,
        status = BatchStatus.DRAFT,
        sourceDescription = "User-submitted seed batch"
    )

    @Test
    fun sharedCanonicalRecordCanHaveMorningAndEveningPlacements() {
        val pkg = ContentPackage(
            1, "1.0.0", batch(), listOf(canonical()),
            listOf(
                placement("morning-1"),
                placement("evening-1").copy(collection = DhikrCollection.EVENING)
            )
        )

        assertEquals(1, pkg.dhikr.size)
        assertEquals(2, pkg.placements.size)
    }

    @Test
    fun selectableCountAlternativesArePreserved() {
        val repetition = RepetitionDefinition(
            defaultCount = 10,
            options = listOf(10, 100),
            selectionPolicy = CountSelectionPolicy.USER_SELECTABLE
        )

        assertEquals(listOf(10, 100), repetition.options)
    }

    @Test
    fun packageRejectsPlacementWithUnknownCanonicalId() {
        assertThrows(IllegalArgumentException::class.java) {
            ContentPackage(1, "1.0.0", batch(), listOf(canonical()), listOf(placement(dhikrId = "missing")))
        }
    }

    @Test
    fun packageRejectsDuplicatePlacementIds() {
        assertThrows(IllegalArgumentException::class.java) {
            ContentPackage(
                1, "1.0.0", batch(), listOf(canonical()),
                listOf(placement("same"), placement("same", policy = CountSelectionPolicy.FIXED))
            )
        }
    }

    @Test
    fun packageRejectsDuplicateGroupOrderKeys() {
        assertThrows(IllegalArgumentException::class.java) {
            ContentPackage(
                1, "1.0.0", batch(), listOf(canonical()), listOf(placement()),
                groupOrder = listOf("section:morning", "section:morning")
            )
        }
    }

    @Test
    fun fixedCountRequiresOneDefaultAndNoAlternatives() {
        assertThrows(IllegalArgumentException::class.java) {
            RepetitionDefinition(10, listOf(10, 100), CountSelectionPolicy.FIXED)
        }
    }
}
