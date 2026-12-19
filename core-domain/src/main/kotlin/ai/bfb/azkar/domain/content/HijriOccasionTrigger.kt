package ai.bfb.azkar.domain.content

import org.json.JSONArray
import org.json.JSONObject

enum class HijriOccasionTriggerType {
    ISLAMIC_EVENT, HIJRI_MONTH, HIJRI_DATE, HIJRI_DAY_RANGE, WEEKDAY
}

/** Structured source-backed rule. Legacy timingNoteAr remains display-only. */
data class HijriOccasionTrigger(
    val id: String,
    val type: HijriOccasionTriggerType,
    val eventKey: String? = null,
    val hijriMonth: Int? = null,
    val hijriDay: Int? = null,
    val startHijriDay: Int? = null,
    val endHijriDay: Int? = null,
    val weekdayIso: Int? = null,
    val labelAr: String? = null,
    val sourceReference: String? = null
) {
    init {
        require(id.isNotBlank())
        require(labelAr == null || labelAr.isNotBlank())
        require(sourceReference == null || sourceReference.isNotBlank())
        when (type) {
            HijriOccasionTriggerType.ISLAMIC_EVENT ->
                require(!eventKey.isNullOrBlank()) { "An Islamic event trigger requires eventKey." }
            HijriOccasionTriggerType.HIJRI_MONTH ->
                require(hijriMonth != null && hijriMonth in 1..12) { "A Hijri month trigger requires hijriMonth 1..12." }
            HijriOccasionTriggerType.HIJRI_DATE ->
                require(hijriMonth != null && hijriMonth in 1..12 && hijriDay != null && hijriDay in 1..30) {
                    "A Hijri date trigger requires hijriMonth 1..12 and hijriDay 1..30."
                }
            HijriOccasionTriggerType.HIJRI_DAY_RANGE ->
                require(hijriMonth != null && hijriMonth in 1..12 && startHijriDay != null && startHijriDay in 1..30 &&
                    endHijriDay != null && endHijriDay in 1..30 && startHijriDay <= endHijriDay) {
                    "A Hijri day-range trigger requires a valid month and inclusive day range."
                }
            HijriOccasionTriggerType.WEEKDAY ->
                require(weekdayIso != null && weekdayIso in 1..7) { "weekdayIso must use ISO weekday numbering 1..7." }
        }
    }

    companion object {
        fun fromJsonArray(array: JSONArray?, path: String): List<HijriOccasionTrigger> {
            if (array == null) return emptyList()
            val allowed = setOf(
                "id", "type", "eventKey", "hijriMonth", "hijriDay",
                "startHijriDay", "endHijriDay", "weekdayIso", "labelAr", "sourceReference"
            )
            return buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    val itemPath = "$path[$index]"
                    val unknown = item.keys().asSequence().filterNot { it in allowed }.toList()
                    require(unknown.isEmpty()) { "$itemPath contains unsupported fields: $unknown" }
                    add(
                        HijriOccasionTrigger(
                            id = item.getString("id"),
                            type = when (item.getString("type")) {
                                "islamic_event" -> HijriOccasionTriggerType.ISLAMIC_EVENT
                                "hijri_month" -> HijriOccasionTriggerType.HIJRI_MONTH
                                "hijri_date" -> HijriOccasionTriggerType.HIJRI_DATE
                                "hijri_day_range" -> HijriOccasionTriggerType.HIJRI_DAY_RANGE
                                "weekday" -> HijriOccasionTriggerType.WEEKDAY
                                else -> error("$itemPath.type is not supported.")
                            },
                            eventKey = item.nullableString("eventKey"),
                            hijriMonth = item.nullableInt("hijriMonth"),
                            hijriDay = item.nullableInt("hijriDay"),
                            startHijriDay = item.nullableInt("startHijriDay"),
                            endHijriDay = item.nullableInt("endHijriDay"),
                            weekdayIso = item.nullableInt("weekdayIso"),
                            labelAr = item.nullableString("labelAr"),
                            sourceReference = item.nullableString("sourceReference")
                        )
                    )
                }
            }.also { triggers ->
                require(triggers.map { it.id }.distinct().size == triggers.size) {
                    "$path contains duplicate trigger IDs."
                }
            }
        }

        fun toJsonArray(triggers: List<HijriOccasionTrigger>): JSONArray {
            require(triggers.map { it.id }.distinct().size == triggers.size) {
                "Occasion trigger IDs must be unique within a placement."
            }
            return JSONArray().apply {
                triggers.forEach { trigger ->
                    put(
                        JSONObject()
                            .put("id", trigger.id)
                            .put("type", when (trigger.type) {
                                HijriOccasionTriggerType.ISLAMIC_EVENT -> "islamic_event"
                                HijriOccasionTriggerType.HIJRI_MONTH -> "hijri_month"
                                HijriOccasionTriggerType.HIJRI_DATE -> "hijri_date"
                                HijriOccasionTriggerType.HIJRI_DAY_RANGE -> "hijri_day_range"
                                HijriOccasionTriggerType.WEEKDAY -> "weekday"
                            })
                            .putNullable("eventKey", trigger.eventKey)
                            .putNullable("hijriMonth", trigger.hijriMonth)
                            .putNullable("hijriDay", trigger.hijriDay)
                            .putNullable("startHijriDay", trigger.startHijriDay)
                            .putNullable("endHijriDay", trigger.endHijriDay)
                            .putNullable("weekdayIso", trigger.weekdayIso)
                            .putNullable("labelAr", trigger.labelAr)
                            .putNullable("sourceReference", trigger.sourceReference)
                    )
                }
            }
        }

        private fun JSONObject.nullableString(key: String): String? =
            if (!has(key) || isNull(key)) null else getString(key)
        private fun JSONObject.nullableInt(key: String): Int? =
            if (!has(key) || isNull(key)) null else getInt(key)
        private fun JSONObject.putNullable(key: String, value: Any?): JSONObject =
            put(key, value ?: JSONObject.NULL)
    }
}
