package ai.bfb.azkar.data.experience

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.experience.*

/** Additive preferences store; it never edits existing counter/content preference keys. */
class SharedPreferencesAdhkarExperiencePreferencesRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : AdhkarExperiencePreferencesRepository {

    override fun loadBubble(): DhikrBubblePreferences = read(KEY_BUBBLE) { json ->
        DhikrBubblePreferences(
            enabled = json.optBoolean("enabled", false),
            showInApp = json.optBoolean("showInApp", true),
            showOutsideApp = json.optBoolean("showOutsideApp", true),
            requestLockScreenVisibility = json.optBoolean("requestLockScreenVisibility", true),
            opacityPercent = json.optInt("opacityPercent", 82),
            sizeDp = json.optInt("sizeDp", 64),
            palette = enumValue(json.optString("palette"), BubblePalette.AURORA),
            motion = enumValue(json.optString("motion"), BubbleMotion.GENTLE_DRIFT),
            motionEnabled = json.optBoolean("motionEnabled", true),
            hapticsEnabled = json.optBoolean("hapticsEnabled", true),
            soundEnabled = json.optBoolean("soundEnabled", false),
            durationMinutes = json.optInt("durationMinutes", 5),
            morningTriggerEnabled = json.optBoolean("morningTriggerEnabled", false),
            eveningTriggerEnabled = json.optBoolean("eveningTriggerEnabled", false),
            prayerTriggerEnabled = json.optBoolean("prayerTriggerEnabled", false),
            morningTimeMinuteOfDay = json.optInt("morningTimeMinuteOfDay", 360),
            eveningTimeMinuteOfDay = json.optInt("eveningTimeMinuteOfDay", 960),
            quietHoursEnabled = json.optBoolean("quietHoursEnabled", false),
            quietStartMinuteOfDay = json.optInt("quietStartMinuteOfDay", 1320),
            quietEndMinuteOfDay = json.optInt("quietEndMinuteOfDay", 360),
            chainEnabled = json.optBoolean("chainEnabled", false),
            chainIntervalSeconds = json.optInt("chainIntervalSeconds", 45),
            bubblesPerChain = json.optInt("bubblesPerChain", 5),
            maxConcurrentBubbles = json.optInt("maxConcurrentBubbles", 3),
            chainCount = json.optInt("chainCount", 1),
            chainBubbleSizeDp = json.optInt("chainBubbleSizeDp", 52),
            chainRiseDurationSeconds = json.optInt("chainRiseDurationSeconds", 45).coerceIn(15, 180),
            longTextDisplayEnabled = json.optBoolean("longTextDisplayEnabled", true)
        )
    }

    override fun saveBubble(value: DhikrBubblePreferences) = write(KEY_BUBBLE,
        org.json.JSONObject()
            .put("enabled", value.enabled)
            .put("showInApp", value.showInApp)
            .put("showOutsideApp", value.showOutsideApp)
            .put("requestLockScreenVisibility", value.requestLockScreenVisibility)
            .put("opacityPercent", value.opacityPercent)
            .put("sizeDp", value.sizeDp)
            .put("palette", value.palette.name)
            .put("motion", value.motion.name)
            .put("motionEnabled", value.motionEnabled)
            .put("hapticsEnabled", value.hapticsEnabled)
            .put("soundEnabled", value.soundEnabled)
            .put("durationMinutes", value.durationMinutes)
            .put("morningTriggerEnabled", value.morningTriggerEnabled)
            .put("eveningTriggerEnabled", value.eveningTriggerEnabled)
            .put("prayerTriggerEnabled", value.prayerTriggerEnabled)
            .put("morningTimeMinuteOfDay", value.morningTimeMinuteOfDay)
            .put("eveningTimeMinuteOfDay", value.eveningTimeMinuteOfDay)
            .put("quietHoursEnabled", value.quietHoursEnabled)
            .put("quietStartMinuteOfDay", value.quietStartMinuteOfDay)
            .put("quietEndMinuteOfDay", value.quietEndMinuteOfDay)
            .put("chainEnabled", value.chainEnabled)
            .put("chainIntervalSeconds", value.chainIntervalSeconds)
            .put("bubblesPerChain", value.bubblesPerChain)
            .put("maxConcurrentBubbles", value.maxConcurrentBubbles)
            .put("chainCount", value.chainCount)
            .put("chainBubbleSizeDp", value.chainBubbleSizeDp)
            .put("chainRiseDurationSeconds", value.chainRiseDurationSeconds)
            .put("longTextDisplayEnabled", value.longTextDisplayEnabled)
    )

    override fun loadCurtain(): AdhkarCurtainPreferences = read(KEY_CURTAIN) { json ->
        AdhkarCurtainPreferences(
            enabled = json.optBoolean("enabled", true),
            openFromRightEdge = json.optBoolean("openFromRightEdge", true),
            openFromLeftEdge = json.optBoolean("openFromLeftEdge", true),
            showHamburgerTrigger = json.optBoolean("showHamburgerTrigger", false),
            presentation = enumValue(json.optString("presentation"), DrawerPresentation.LIST),
            showIcons = json.optBoolean("showIcons", true),
            showLabels = json.optBoolean("showLabels", true),
            iconSizeDp = json.optInt("iconSizeDp", 18),
            widthPercent = json.optInt("widthPercent", 72),
            reduceMotion = json.optBoolean("reduceMotion", false)
        )
    }

    override fun saveCurtain(value: AdhkarCurtainPreferences) = write(KEY_CURTAIN,
        org.json.JSONObject()
            .put("enabled", value.enabled)
            .put("openFromRightEdge", value.openFromRightEdge)
            .put("openFromLeftEdge", value.openFromLeftEdge)
            .put("showHamburgerTrigger", value.showHamburgerTrigger)
            .put("presentation", value.presentation.name)
            .put("showIcons", value.showIcons)
            .put("showLabels", value.showLabels)
            .put("iconSizeDp", value.iconSizeDp)
            .put("widthPercent", value.widthPercent)
            .put("reduceMotion", value.reduceMotion)
    )

    override fun loadRestoration(): HiddenAdhkarRestorationPreferences = read(KEY_RESTORATION) { json ->
        HiddenAdhkarRestorationPreferences(
            restoreWhenLeavingIncompleteCategory = json.optBoolean("restoreWhenLeavingIncompleteCategory", false),
            restoreWhenLeavingAndReturning = json.optBoolean("restoreWhenLeavingAndReturning", false),
            resetCompletedListOnReentry = json.optBoolean("resetCompletedListOnReentry", true),
            resetScope = enumValue(
                json.optString("resetScope"),
                AdhkarCompletedListResetScope.ALL_COLLECTIONS
            )
        )
    }

    override fun saveRestoration(value: HiddenAdhkarRestorationPreferences) = write(KEY_RESTORATION,
        org.json.JSONObject()
            .put("restoreWhenLeavingIncompleteCategory", value.restoreWhenLeavingIncompleteCategory)
            .put("restoreWhenLeavingAndReturning", value.restoreWhenLeavingAndReturning)
            .put("resetCompletedListOnReentry", value.resetCompletedListOnReentry)
            .put("resetScope", value.resetScope.name)
    )

    private fun <T> read(key: String, decode: (org.json.JSONObject) -> T): T {
        val raw = preferences.getString(key, null) ?: return when (key) {
            KEY_BUBBLE -> DhikrBubblePreferences() as T
            KEY_CURTAIN -> AdhkarCurtainPreferences() as T
            else -> HiddenAdhkarRestorationPreferences() as T
        }
        return runCatching { decode(org.json.JSONObject(raw)) }
            .getOrElse { throw IllegalStateException("Adhkar experience preferences are unreadable ($key)", it) }
    }

    private fun write(key: String, value: org.json.JSONObject) {
        check(preferences.edit().putString(key, value.toString()).commit()) {
            "Unable to persist Adhkar experience preferences ($key)"
        }
    }

    private inline fun <reified T : Enum<T>> enumValue(raw: String, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == raw } ?: fallback

    companion object {
        const val PREFERENCES_NAME = "azkar_adhkar_experience_preferences"
        private const val KEY_BUBBLE = "bubble_v1"
        private const val KEY_CURTAIN = "curtain_v1"
        private const val KEY_RESTORATION = "restoration_v1"
    }
}
