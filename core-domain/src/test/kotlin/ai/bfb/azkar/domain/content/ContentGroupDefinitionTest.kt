package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ContentGroupDefinitionTest {
    private fun section(id: String, order: Int = 0) =
        ContentGroupDefinition(id, ContentGroupKind.SECTION, "قسم $id", order)

    private fun subgroup(id: String, parent: String, order: Int = 0) =
        ContentGroupDefinition(id, ContentGroupKind.SUBGROUP, "فرع $id", order, parentId = parent)

    @Test
    fun acceptsEmptySectionsAndSubgroupsAndOrdersHierarchyDeterministically() {
        val groups = listOf(subgroup("b", "s1", 1), section("s2", 1), section("s1"), subgroup("a", "s1"))
        assertEquals(listOf("s1", "a", "b", "s2"), ContentGroupTreeValidator.ordered(groups).map { it.id })
    }

    @Test
    fun rejectsDuplicateIds() {
        assertThrows(IllegalArgumentException::class.java) {
            ContentGroupTreeValidator.validate(listOf(section("same"), section("same", 1)))
        }
    }

    @Test
    fun rejectsMissingParent() {
        assertThrows(IllegalArgumentException::class.java) {
            ContentGroupTreeValidator.validate(listOf(subgroup("sub", "missing")))
        }
    }

    @Test
    fun rejectsSubgroupParentThatIsAnotherSubgroup() {
        assertThrows(IllegalArgumentException::class.java) {
            ContentGroupTreeValidator.validate(listOf(section("s"), subgroup("sub", "s"), subgroup("nested", "sub")))
        }
    }

    @Test
    fun rejectsDuplicateSiblingOrderButAllowsSameOrderInDifferentParents() {
        assertThrows(IllegalArgumentException::class.java) {
            ContentGroupTreeValidator.validate(listOf(section("s"), subgroup("a", "s"), subgroup("b", "s")))
        }
        ContentGroupTreeValidator.validate(listOf(section("s1"), section("s2"), subgroup("a", "s1"), subgroup("b", "s2")))
    }
}
