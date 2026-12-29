package ai.bfb.azkar.quran.standalone

import android.content.Context
import ai.bfb.azkar.quran.ui.QuranReaderAppearance

/** Preferences are isolated from Azkar and persist only standalone reader presentation choices. */
class QuranStandaloneReaderSettingsStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun lastPage(): Int = preferences.getInt(KEY_LAST_PAGE, 1).coerceIn(1, 604)

    fun saveLastPage(page: Int) {
        require(page in 1..604)
        check(preferences.edit().putInt(KEY_LAST_PAGE, page).commit()) { "تعذر حفظ موضع القراءة." }
    }

    fun load(): QuranReaderAppearance = QuranReaderAppearance(
        presentationStage = preferences.getInt(KEY_STAGE, 0).coerceIn(0, 2),
        zoomStep = preferences.getInt(KEY_ZOOM, 0).coerceIn(0, 4),
        tajweedEnabled = preferences.getBoolean(KEY_TAJWEED, false),
        marker3dEnabled = preferences.getBoolean(KEY_MARKER_3D, true),
        marker3dDepth = preferences.getFloat(KEY_MARKER_DEPTH, 1f).coerceIn(0.5f, 1.8f),
        surahFramesEnabled = preferences.getBoolean(KEY_FRAMES, true),
        surahHeader3dEnabled = preferences.getBoolean(KEY_HEADER_3D, true),
        ornamentsEnabled = preferences.getBoolean(KEY_ORNAMENTS, true),
        paperColorArgb = preferences.getInt(KEY_PAPER, -1),
        ornamentStyle = preferences.getString(KEY_ORNAMENT_STYLE, "mushaf-hafs-madinah-kabir").orEmpty()
    )

    fun save(value: QuranReaderAppearance) {
        preferences.edit()
            .putInt(KEY_STAGE, value.presentationStage)
            .putInt(KEY_ZOOM, value.zoomStep)
            .putBoolean(KEY_TAJWEED, value.tajweedEnabled)
            .putBoolean(KEY_MARKER_3D, value.marker3dEnabled)
            .putFloat(KEY_MARKER_DEPTH, value.marker3dDepth)
            .putBoolean(KEY_FRAMES, value.surahFramesEnabled)
            .putBoolean(KEY_HEADER_3D, value.surahHeader3dEnabled)
            .putBoolean(KEY_ORNAMENTS, value.ornamentsEnabled)
            .putInt(KEY_PAPER, value.paperColorArgb)
            .putString(KEY_ORNAMENT_STYLE, value.ornamentStyle)
            .apply()
    }

    private companion object {
        const val PREFERENCES = "quran_standalone_reader_settings_v1"
        const val KEY_LAST_PAGE = "last_page"
        const val KEY_STAGE = "presentation_stage"
        const val KEY_ZOOM = "zoom_step"
        const val KEY_TAJWEED = "tajweed_enabled"
        const val KEY_MARKER_3D = "marker_3d_enabled"
        const val KEY_MARKER_DEPTH = "marker_3d_depth"
        const val KEY_FRAMES = "surah_frames_enabled"
        const val KEY_HEADER_3D = "surah_header_3d_enabled"
        const val KEY_ORNAMENTS = "ornaments_enabled"
        const val KEY_PAPER = "paper_color_argb"
        const val KEY_ORNAMENT_STYLE = "ornament_style"
    }
}
