package ai.bfb.azkar

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DhikrCollectionRoutingTest {
    private fun item(categoryId: String, collectionId: String) = Dhikr(
        id = "placement-1",
        title = "ذكر",
        text = "نص الذكر",
        virtue = "",
        source = "",
        initialTarget = 1,
        categoryId = categoryId,
        collectionId = collectionId
    )

    @Test
    fun v13MorningSectionRemainsReachableFromMorningHomeShortcut() {
        val sectionItem = item(categoryId = "morning_quranic_duas", collectionId = "morning")

        assertTrue(sectionItem.belongsToCollection("morning"))
        assertTrue(sectionItem.belongsToCollection("morning_quranic_duas"))
        assertFalse(sectionItem.belongsToCollection("evening"))
    }

    @Test
    fun v13EveningSectionRemainsReachableFromEveningHomeShortcut() {
        val sectionItem = item(categoryId = "evening_general", collectionId = "evening")

        assertTrue(sectionItem.belongsToCollection("evening"))
        assertTrue(sectionItem.belongsToCollection("evening_general"))
        assertFalse(sectionItem.belongsToCollection("after_prayer"))
    }
}
