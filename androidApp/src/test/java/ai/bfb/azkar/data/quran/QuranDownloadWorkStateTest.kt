package ai.bfb.azkar.data.quran

import androidx.work.WorkInfo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranDownloadWorkStateTest {
    @Test
    fun queuedAndBlockedWorkExposeExplicitRestartPath() {
        assertTrue(isDownloadWorkWaiting(WorkInfo.State.ENQUEUED))
        assertTrue(isDownloadWorkWaiting(WorkInfo.State.BLOCKED))
    }

    @Test
    fun activeAndTerminalWorkDoNotUseQueuedRestartPath() {
        assertFalse(isDownloadWorkWaiting(WorkInfo.State.RUNNING))
        assertFalse(isDownloadWorkWaiting(WorkInfo.State.SUCCEEDED))
        assertFalse(isDownloadWorkWaiting(WorkInfo.State.FAILED))
        assertFalse(isDownloadWorkWaiting(WorkInfo.State.CANCELLED))
        assertFalse(isDownloadWorkWaiting(null))
    }
}
