package ai.bfb.azkar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import org.junit.Assert.assertSame
import org.junit.Test

class AdhkarCategoryIconMapperTest {
    @Test
    fun mapsEveryKnownCategoryToItsExistingIcon() {
        assertSame(Icons.Default.WbSunny, adhkarCategoryIcon("morning"))
        assertSame(Icons.Default.Nightlight, adhkarCategoryIcon("evening"))
        assertSame(Icons.Default.Mosque, adhkarCategoryIcon("after_prayer"))
        assertSame(Icons.Default.Bedtime, adhkarCategoryIcon("sleep"))
        assertSame(Icons.Default.Event, adhkarCategoryIcon("occasions"))
        assertSame(Icons.Default.Shield, adhkarCategoryIcon("ruqyah"))
        assertSame(Icons.Default.AutoAwesome, adhkarCategoryIcon("daily_awrad"))
        assertSame(Icons.Default.Book, adhkarCategoryIcon("hijab_verses"))
        assertSame(Icons.Default.Favorite, adhkarCategoryIcon("favorites"))
    }

    @Test
    fun unknownCategoryKeepsLibraryBooksFallback() {
        assertSame(Icons.Default.LibraryBooks, adhkarCategoryIcon("unknown"))
    }
}
