package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentGroupDefinitionTest {
    @Test
    fun emptySectionAndSubgroupAreValidDefinitions() {
        val groups = listOf(
            section(id = "morning", title = "أذكار الصباح", order = 0),
            subgroup(id = "morning-extra", parentId = "morning", title = "أذكار إضافية", order = 0)
        )

        ContentGroupTreeValidator.validate(groups)

        assertEquals(groups, ContentGroupTreeValidator.ordered(groups))
    }

    @Test
    fun orderedGroupsKeepEachSubgroupUnderItsSection() {
        val groups = listOf(
            section(id = "evening", title = "أذكار المساء", order = 1),
            subgroup(id = "evening-late", parentId = "evening", title = "المساء المتأخر", order = 1),
            section(id = "morning", title = "أذكار الصباح", order = 0),
            subgroup(id = "morning-second", parentId = "morning", title = "القسم الثاني", order = 1),
            subgroup(id = "morning-first", parentId = "morning", title = "القسم الأول", order = 0)
        )

        assertEquals(
            listOf("morning", "morning-first", "morning-second", "evening", "evening-late"),
            ContentGroupTreeValidator.ordered(groups).map { it.id }
        )
    }

    @Test
    fun validationDoesNotRequireAnyPlacementMembership() {
        val emptyGroup = section(id = "empty", title = "مجموعة فارغة", order = 0)

        ContentGroupTreeValidator.validate(listOf(emptyGroup))

        assertTrue(ContentGroupTreeValidator.ordered(listOf(emptyGroup)).contains(emptyGroup))
    }

    @Test
    fun rejectsDuplicateGroupIds() {
        val groups = listOf(
            section(id = "same", title = "الأول", order = 0),
            section(id = "same", title = "الثاني", order = 1)
        )

        assertInvalid { ContentGroupTreeValidator.validate(groups) }
    }

    @Test
    fun rejectsSubgroupWithMissingParent() {
        val groups = listOf(
            subgroup(id = "child", parentId = "missing", title = "فرعي", order = 0)
        )

        assertInvalid { ContentGroupTreeValidator.validate(groups) }
    }

    @Test
    fun rejectsSubgroupWhoseParentIsAnotherSubgroup() {
        val groups = listOf(
            section(id = "root", title = "رئيسي", order = 0),
            subgroup(id = "child", parentId = "root", title = "فرعي", order = 0),
            subgroup(id = "grandchild", parentId = "child", title = "فرعي متداخل", order = 0)
        )

        assertInvalid { ContentGroupTreeValidator.validate(groups) }
    }

    @Test
    fun rejectsDuplicateSiblingOrderValues() {
        val groups = listOf(
            section(id = "root", title = "رئيسي", order = 0),
            subgroup(id = "first", parentId = "root", title = "الأول", order = 0),
            subgroup(id = "second", parentId = "root", title = "الثاني", order = 0)
        )

        assertInvalid { ContentGroupTreeValidator.validate(groups) }
    }

    @Test
    fun rejectsSectionWithParent() {
        val invalid = runCatching {
            ContentGroupDefinition(
                id = "nested-section",
                kind = ContentGroupKind.SECTION,
                titleAr = "قسم",
                order = 0,
                origin = ContentGroupOrigin.USER_DEFINED,
                parentId = "parent"
            )
        }

        assertTrue(invalid.isFailure)
    }

    private fun section(id: String, title: String, order: Int) =
        ContentGroupDefinition(
            id = id,
            kind = ContentGroupKind.SECTION,
            titleAr = title,
            order = order,
            origin = ContentGroupOrigin.USER_DEFINED
        )

    private fun subgroup(id: String, parentId: String, title: String, order: Int) =
        ContentGroupDefinition(
            id = id,
            kind = ContentGroupKind.SUBGROUP,
            titleAr = title,
            order = order,
            origin = ContentGroupOrigin.USER_DEFINED,
            parentId = parentId
        )

    private fun assertInvalid(block: () -> Unit) {
        assertTrue(runCatching(block).isFailure)
    }
}
