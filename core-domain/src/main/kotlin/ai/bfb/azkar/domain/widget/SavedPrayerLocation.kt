package ai.bfb.azkar.domain.widget

import java.time.ZoneId

data class SavedPrayerLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
) {
    init {
        require(name.isNotBlank())
        require(latitude.isFinite() && latitude in -90.0..90.0)
        require(longitude.isFinite() && longitude in -180.0..180.0)
        require(runCatching { ZoneId.of(timeZoneId) }.isSuccess)
    }
}
