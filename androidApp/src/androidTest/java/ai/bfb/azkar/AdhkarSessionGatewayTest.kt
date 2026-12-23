package ai.bfb.azkar

import ai.bfb.azkar.data.counter.SharedPreferencesCounterProgressRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore
import ai.bfb.azkar.domain.navigation.AdhkarCounterMode
import ai.bfb.azkar.domain.navigation.AdhkarLaunchOrigin
import ai.bfb.azkar.domain.navigation.AdhkarLaunchRequest
import ai.bfb.azkar.domain.navigation.AdhkarReturnDestination
import ai.bfb.azkar.domain.navigation.AdhkarReturnToken
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class AdhkarSessionGatewayTest {
    private val date = LocalDate.of(2099, 11, 12)

    private fun request(contextId: String = "daily-context") = AdhkarLaunchRequest(
        origin = AdhkarLaunchOrigin.DAILY_PLAN_TASK,
        orderedPlacementIds = listOf("placement-a", "placement-b"),
        canonicalDhikrIdsByPlacementId = mapOf(
            "placement-a" to "canonical-dhikr",
            "placement-b" to "canonical-dhikr"
        ),
        groupId = contextId,
        progressContextId = contextId,
        targetOverrides = mapOf("placement-a" to 3),
        planDate = date,
        taskId = "daily-task",
        counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
        returnToken = AdhkarReturnToken(
            destination = AdhkarReturnDestination.DAILY_PLAN,
            planDate = date,
            taskId = "daily-task",
            groupId = contextId
        )
    )

    @Test
    fun globalGatewayWritesOnlyTheExistingPlacementCounterRepository() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("adhkar_gateway_global_test", Context.MODE_PRIVATE)
        val old = prefs.getInt("progress-placement-a", -1)
        prefs.edit().remove("progress-placement-a").commit()
        try {
            val repository = SharedPreferencesCounterProgressRepository(context, prefs)
            val gateway = GlobalPlacementAdhkarSessionGateway(repository)

            assertEquals(0, gateway.count("placement-a"))
            assertEquals(1, gateway.apply("placement-a", "global-event-1", AdhkarCounterAction.INCREMENT))
            assertEquals(1, repository.load("placement-a"))
            assertEquals(0, repository.load("placement-b"))
            assertEquals(0, prefs.getInt("progress-canonical-dhikr", 0))
        } finally {
            if (old < 0) prefs.edit().remove("progress-placement-a").commit()
            else prefs.edit().putInt("progress-placement-a", old).commit()
        }
    }

    @Test
    fun globalGatewaySetAndResetKeepTheLegacyPlacementKey() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("adhkar_gateway_global_mutations_test", Context.MODE_PRIVATE)
        val old = prefs.getInt("progress-placement-a", -1)
        try {
            prefs.edit().remove("progress-placement-a").commit()
            val repository = SharedPreferencesCounterProgressRepository(context, prefs)
            val gateway = GlobalPlacementAdhkarSessionGateway(repository)

            assertEquals(4, gateway.apply(
                placementId = "placement-a",
                eventId = "global-set",
                action = AdhkarCounterAction.SET,
                requestedCount = 4
            ))
            assertEquals(3, gateway.apply("placement-a", "global-decrement", AdhkarCounterAction.DECREMENT))
            assertEquals(0, gateway.apply("placement-a", "global-reset", AdhkarCounterAction.RESET))
            assertEquals(0, prefs.getInt("progress-placement-a", -1))
            assertFalse(prefs.contains("progress-canonical-dhikr"))
        } finally {
            if (old < 0) prefs.edit().remove("progress-placement-a").commit()
            else prefs.edit().putInt("progress-placement-a", old).commit()
        }
    }

    @Test
    fun dailyPlanGatewayUsesCapturedDateCanonicalIdentityAndContextOnly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val globalPrefs = context.getSharedPreferences("adhkar_gateway_global_test", Context.MODE_PRIVATE)
        val dailyPrefs = context.getSharedPreferences("adhkar_gateway_daily_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_gateway_closure_test", Context.MODE_PRIVATE)
        val key = "day_$date"
        val oldDaily = dailyPrefs.getString(key, null)
        val oldGlobal = globalPrefs.getInt("progress-placement-a", -1)
        try {
            val repository = SharedPreferencesCounterProgressRepository(context, globalPrefs)
            val store = DailyPlanDhikrProgressStore(context, dailyPrefs, DailyPlanClosureStore(context, closurePrefs))
            val gateway = DailyPlanAdhkarSessionGateway(request(), store)

            assertEquals(0, gateway.count("placement-a"))
            assertEquals(1, gateway.apply("placement-a", "plan-event-1", AdhkarCounterAction.INCREMENT))
            assertEquals(1, gateway.count("placement-b"))
            assertEquals(1, store.load(date).totalCount("canonical-dhikr", "daily-context"))
            assertEquals(if (oldGlobal < 0) 0 else oldGlobal, repository.load("placement-a"))
        } finally {
            restore(dailyPrefs, key, oldDaily)
            if (oldGlobal < 0) globalPrefs.edit().remove("progress-placement-a").commit()
            else globalPrefs.edit().putInt("progress-placement-a", oldGlobal).commit()
        }
    }

    @Test
    fun dailyPlanGatewayCanResetPresentationCountWithoutReducingCumulativeTotal() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dailyPrefs = context.getSharedPreferences("adhkar_gateway_reset_total_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_gateway_reset_total_closure_test", Context.MODE_PRIVATE)
        val key = "day_$date"
        val old = dailyPrefs.getString(key, null)
        try {
            val store = DailyPlanDhikrProgressStore(context, dailyPrefs, DailyPlanClosureStore(context, closurePrefs))
            val gateway = DailyPlanAdhkarSessionGateway(request(), store)
            gateway.apply("placement-a", "before-reset", AdhkarCounterAction.INCREMENT)

            assertEquals(0, gateway.apply(
                placementId = "placement-a",
                eventId = "presentation-reset",
                action = AdhkarCounterAction.SET,
                requestedCount = 0,
                adjustTotal = false
            ))
            assertEquals(0, gateway.count("placement-a"))
            assertEquals(1, store.load(date).totalCount("canonical-dhikr", "daily-context"))
        } finally {
            restore(dailyPrefs, key, old)
        }
    }

    @Test
    fun dailyPlanContextsRemainIndependentForTheSameCanonicalDhikr() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dailyPrefs = context.getSharedPreferences("adhkar_gateway_context_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_gateway_context_closure_test", Context.MODE_PRIVATE)
        val key = "day_$date"
        val old = dailyPrefs.getString(key, null)
        try {
            val store = DailyPlanDhikrProgressStore(context, dailyPrefs, DailyPlanClosureStore(context, closurePrefs))
            val first = DailyPlanAdhkarSessionGateway(request("group-one"), store)
            val second = DailyPlanAdhkarSessionGateway(request("group-two"), store)

            first.apply("placement-a", "group-one-event", AdhkarCounterAction.INCREMENT)
            assertEquals(1, first.count("placement-a"))
            assertEquals(0, second.count("placement-a"))
            second.apply("placement-a", "group-two-event", AdhkarCounterAction.INCREMENT)
            assertEquals(1, first.count("placement-a"))
            assertEquals(1, second.count("placement-a"))
        } finally {
            restore(dailyPrefs, key, old)
        }
    }

    @Test
    fun dailyPlanGatewayPreservesLegacyDateWideCounterContext() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dailyPrefs = context.getSharedPreferences("adhkar_gateway_date_wide_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_gateway_date_wide_closure_test", Context.MODE_PRIVATE)
        val dateWide = date.plusDays(2)
        val key = "day_$dateWide"
        val old = dailyPrefs.getString(key, null)
        try {
            val base = request()
            val launch = base.copy(
                planDate = dateWide,
                groupId = null,
                progressContextId = null,
                returnToken = base.returnToken.copy(planDate = dateWide, groupId = null)
            )
            val store = DailyPlanDhikrProgressStore(context, dailyPrefs, DailyPlanClosureStore(context, closurePrefs))
            val gateway = DailyPlanAdhkarSessionGateway(launch, store)

            assertEquals(1, gateway.apply("placement-a", "date-wide-event", AdhkarCounterAction.INCREMENT))
            assertEquals(1, gateway.count("placement-b"))
            assertEquals(1, store.load(dateWide).count("canonical-dhikr"))
        } finally {
            restore(dailyPrefs, key, old)
        }
    }

    @Test
    fun dailyPlanGatewayRejectsMutationAfterDateClosure() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dailyPrefs = context.getSharedPreferences("adhkar_gateway_closed_test", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("adhkar_gateway_closed_closure_test", Context.MODE_PRIVATE)
        val key = "day_$date"
        val closureKey = "closed_$date"
        val oldDaily = dailyPrefs.getString(key, null)
        val oldClosure = closurePrefs.getString(closureKey, null)
        try {
            val closureStore = DailyPlanClosureStore(context, closurePrefs)
            val store = DailyPlanDhikrProgressStore(context, dailyPrefs, closureStore)
            val gateway = DailyPlanAdhkarSessionGateway(request(), store)
            closureStore.close(
                DailyPlanClosureSnapshot(
                    date = date,
                    timezoneId = "Africa/Cairo",
                    closedAtEpochMillis = 1_800_000_000_000,
                    planJson = "[]",
                    axisScores = emptyList(),
                    overallScore = 0.0,
                    recordedItemCount = 0,
                    totalItemCount = 0
                )
            )

            assertFalse(runCatching {
                gateway.apply("placement-a", "after-close", AdhkarCounterAction.INCREMENT)
            }.isSuccess)
        } finally {
            restore(dailyPrefs, key, oldDaily)
            restore(closurePrefs, closureKey, oldClosure)
        }
    }

    private fun restore(
        preferences: android.content.SharedPreferences,
        key: String,
        value: String?
    ) {
        if (value == null) preferences.edit().remove(key).commit()
        else preferences.edit().putString(key, value).commit()
    }
}
