package ai.bfb.azkar

import android.content.Context
import android.text.format.DateFormat
import ai.bfb.azkar.domain.settings.TimeFormatPreference
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

internal fun clockPattern(
    preference: TimeFormatPreference,
    systemUses24Hour: Boolean
): String = when (preference) {
    TimeFormatPreference.SYSTEM -> if (systemUses24Hour) "HH:mm" else "h:mm a"
    TimeFormatPreference.HOUR_12 -> "h:mm a"
    TimeFormatPreference.HOUR_24 -> "HH:mm"
}

internal fun clockFormatter(preference: TimeFormatPreference, context: Context): DateTimeFormatter =
    DateTimeFormatter.ofPattern(
        clockPattern(preference, DateFormat.is24HourFormat(context)),
        Locale("ar", "EG")
    )

internal fun formatClockTime(time: LocalTime, preference: TimeFormatPreference, context: Context): String =
    time.format(clockFormatter(preference, context))
