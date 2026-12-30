package ai.bfb.azkar.data.weather

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

class MetNoWeatherRepositoryTest {
    @Test
    fun parsesCurrentHourlyAndDailyForecasts() {
        val now = Instant.now().truncatedTo(ChronoUnit.HOURS)
        val rows = (0..30).joinToString(",") { hour ->
            val time = now.plus(hour.toLong(), ChronoUnit.HOURS).toString()
            """{"time":"$time","data":{"instant":{"details":{"air_temperature":${20 + hour / 2.0},"relative_humidity":55,"wind_speed":3.0}},"next_1_hours":{"summary":{"symbol_code":"partlycloudy_day"},"details":{"precipitation_amount":0.1}}}}"""
        }
        val payload = JSONObject("""{"properties":{"timeseries":[$rows]}}""")

        val result = MetNoWeatherRepository.parseForecast(payload, "الزقازيق", now.toEpochMilli(), now.toEpochMilli())

        assertEquals("الزقازيق", result.locationLabel)
        assertEquals(20.0, result.current.temperatureC, 0.01)
        assertEquals(5, result.nextHours.size)
        assertTrue(result.nextDays.size >= 2)
        assertEquals("partlycloudy_day", result.current.symbolCode)
        assertEquals(55.0, result.current.humidityPercent!!, 0.01)
    }

    @Test
    fun mapsProviderWeatherCodesToArabic() {
        assertEquals("سماء صافية", MetNoWeatherRepository.conditionArabic("clearsky_day"))
        assertEquals("أمطار", MetNoWeatherRepository.conditionArabic("lightrain"))
        assertEquals("عواصف رعدية", MetNoWeatherRepository.conditionArabic("thunderstorm"))
    }
}
