package ai.bfb.azkar.data.dailyplan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class DailyPlanMutationLockTest {
    @Test fun closureAndRuleStoreMutationsShareOneProcessWideLock() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val closurePrefs = context.getSharedPreferences("test_daily_plan_shared_lock_closure", Context.MODE_PRIVATE)
        val rulePrefs = context.getSharedPreferences("test_daily_plan_shared_lock_rules", Context.MODE_PRIVATE)
        val date = LocalDate.of(2026, 12, 23)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val mutationFinished = CountDownLatch(1)

        val closureStore = DailyPlanClosureStore(context, closurePrefs)
        val ruleStore = DailyPlanRuleStore(context, rulePrefs)

        val closureThread = Thread {
            closureStore.withOpenDate(date) {
                entered.countDown()
                check(release.await(3, TimeUnit.SECONDS))
            }
        }
        val ruleMutationThread = Thread {
            ruleStore.save(DailyPlanRuleBundle())
            mutationFinished.countDown()
        }

        try {
            closureThread.start()
            assertTrue("Closure lock was not acquired", entered.await(2, TimeUnit.SECONDS))
            ruleMutationThread.start()
            assertFalse(
                "Rule mutation bypassed the shared closure lock",
                mutationFinished.await(150, TimeUnit.MILLISECONDS)
            )
            release.countDown()
            assertTrue("Rule mutation did not resume after lock release", mutationFinished.await(2, TimeUnit.SECONDS))
            closureThread.join(2_000)
            ruleMutationThread.join(2_000)
            assertFalse(closureThread.isAlive)
            assertFalse(ruleMutationThread.isAlive)
        } finally {
            release.countDown()
            closureThread.join(2_000)
            ruleMutationThread.join(2_000)
            closurePrefs.edit().clear().commit()
            rulePrefs.edit().clear().commit()
        }
    }
}
