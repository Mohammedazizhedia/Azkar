package ai.bfb.azkar

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.data.widget.PrayerDashboardPreferencesRepository
import ai.bfb.azkar.domain.widget.PrayerDashboardPreferences
import ai.bfb.azkar.domain.widget.PrayerTimesDay
import ai.bfb.azkar.domain.widget.prayerTimesFor
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId

/**
 * Owns the settings preview state for the Prayer section.
 *
 * Persistence remains in the Android repository; timetable calculation remains
 * in the shared domain resolver. This holder only coordinates refresh, clock
 * ticks, and user-visible load errors for the Settings UI.
 */
internal class PrayerSettingsUiState(
    private val repository: PrayerDashboardPreferencesRepository
) {
    private val initialLoad = runCatching { repository.load() }

    var settings by mutableStateOf(initialLoad.getOrNull())
        private set

    var error by mutableStateOf(initialLoad.exceptionOrNull()?.message)
        private set

    private var clockMillis by mutableLongStateOf(System.currentTimeMillis())

    val today: Result<PrayerTimesDay>
        get() = runCatching {
            val config = requireNotNull(settings) { "لم يتم إعداد مواقيت الصلاة بعد." }
            val date = Instant.ofEpochMilli(clockMillis)
                .atZone(ZoneId.of(config.timeZoneId))
                .toLocalDate()
            prayerTimesFor(config, date)
        }

    fun refresh() {
        runCatching { repository.load() }
            .onSuccess {
                settings = it
                error = null
                clockMillis = System.currentTimeMillis()
            }
            .onFailure {
                error = it.message ?: "تعذر قراءة إعدادات الصلاة."
            }
    }

    fun refreshClock() {
        clockMillis = System.currentTimeMillis()
    }
}

@Composable
internal fun rememberPrayerSettingsUiState(context: Context): PrayerSettingsUiState {
    val appContext = context.applicationContext
    val repository = remember(appContext) {
        SharedPreferencesPrayerDashboardRepository(appContext)
    }
    val state = remember(repository) { PrayerSettingsUiState(repository) }
    LaunchedEffect(state) {
        while (true) {
            delay(60_000)
            state.refreshClock()
        }
    }
    return state
}
