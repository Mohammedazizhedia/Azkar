package ai.bfb.azkar

/** Normalizes Arabic/Persian digits and accepts both HH:mm and compact HHmm entry. */
internal fun normalizeDailyPlanTimeInput(value: String): String {
    val normalized = value.map { char ->
        when (char) {
            in '٠'..'٩' -> ('0'.code + (char - '٠')).toChar()
            in '۰'..'۹' -> ('0'.code + (char - '۰')).toChar()
            else -> char
        }
    }.joinToString("")
    if (':' in normalized) {
        val hour = normalized.substringBefore(':').filter(Char::isDigit).take(2)
        val minute = normalized.substringAfter(':').filter(Char::isDigit).take(2)
        if (hour.isEmpty()) return ""
        return hour.padStart(2, '0') + ":" + minute
    }
    val digits = normalized.filter(Char::isDigit).take(4)
    return if (digits.length > 2) "${digits.take(2)}:${digits.drop(2)}" else digits
}

/** Keeps the plan's persisted date format stable while accepting Arabic/Persian keyboard digits. */
internal fun normalizeDailyPlanDateInput(value: String): String =
    value.map { char ->
        when (char) {
            in '٠'..'٩' -> ('0'.code + (char - '٠')).toChar()
            in '۰'..'۹' -> ('0'.code + (char - '۰')).toChar()
            else -> char
        }
    }.joinToString("").filter { it.isDigit() || it == '-' }.take(10)
