package ai.bfb.azkar.data.weather

import android.content.Context
import android.util.Log
import ai.bfb.azkar.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.zip.GZIPInputStream
import kotlin.math.abs

data class MetNoWeatherPoint(
    val epochMillis: Long,
    val temperatureC: Double,
    val symbolCode: String,
    val humidityPercent: Double?,
    val windSpeedMps: Double?,
    val precipitationMm: Double?
)

data class MetNoDailyForecast(
    val date: String,
    val minimumC: Double,
    val maximumC: Double,
    val symbolCode: String
)

data class MetNoWeatherSnapshot(
    val locationLabel: String,
    val fetchedAtEpochMillis: Long,
    val current: MetNoWeatherPoint,
    val nextHours: List<MetNoWeatherPoint>,
    val nextDays: List<MetNoDailyForecast>
)

/**
 * MET Norway Locationforecast/2.0 adapter.
 *
 * The selected prayer-dashboard coordinates are reused only after the user has
 * explicitly configured that location. No location permission or GPS polling
 * is initiated by the weather feature.
 */
object MetNoWeatherRepository {
    private const val PREFS = "azkar_metno_weather_v1"
    private const val BASE_URL = "https://api.met.no/weatherapi/locationforecast/2.0/compact"
    private const val REFRESH_INTERVAL_MS = 6 * 60 * 60 * 1000L
    private const val FAILURE_BACKOFF_MS = 30 * 60 * 1000L
    private const val MAX_RESPONSE_BYTES = 1_500_000
    private const val USER_AGENT = "Azkar Android app (${BuildConfig.APP_VERSION}; https://github.com/Mohammedazizhedia/Azkar)"

    fun load(context: Context, latitude: Double, longitude: Double): MetNoWeatherSnapshot? {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(snapshotKey(latitude, longitude), null) ?: return null
        return runCatching {
            val envelope = JSONObject(raw)
            parseForecast(
                envelope.getJSONObject("payload"),
                envelope.getString("locationLabel"),
                envelope.getLong("fetchedAt"),
                System.currentTimeMillis()
            )
        }.getOrNull()
    }

    suspend fun refreshIfStale(
        context: Context,
        latitude: Double,
        longitude: Double,
        locationLabel: String
    ): Boolean = withContext(Dispatchers.IO) {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = snapshotKey(latitude, longitude)
        val now = System.currentTimeMillis()
        val previous = prefs.getLong("attempt_$key", 0L)
        val fetched = load(appContext, latitude, longitude)?.fetchedAtEpochMillis ?: 0L
        if (now - fetched < REFRESH_INTERVAL_MS || now - previous < FAILURE_BACKOFF_MS) {
            return@withContext false
        }

        prefs.edit().putLong("attempt_$key", now).apply()
        val lat = String.format(Locale.US, "%.4f", latitude)
        val lon = String.format(Locale.US, "%.4f", longitude)
        val connection = (URL("$BASE_URL?lat=$lat&lon=$lon").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Accept-Encoding", "gzip")
        }
        try {
            val status = connection.responseCode
            if (status !in 200..299) {
                Log.w("MetNoWeather", "Weather request returned HTTP $status")
                return@withContext false
            }
            val stream = if (connection.contentEncoding.equals("gzip", ignoreCase = true)) {
                GZIPInputStream(connection.inputStream)
            } else connection.inputStream
            val body = stream.use { readBounded(it, MAX_RESPONSE_BYTES) }
            val payload = JSONObject(body)
            parseForecast(payload, locationLabel, now, now)
            val envelope = JSONObject()
                .put("payload", payload)
                .put("locationLabel", locationLabel)
                .put("fetchedAt", now)
            check(prefs.edit().putString(key, envelope.toString()).commit()) {
                "Unable to cache MET Norway forecast"
            }
            true
        } catch (error: Exception) {
            Log.w("MetNoWeather", "Weather refresh failed; keeping the last cached forecast", error)
            false
        } finally {
            connection.disconnect()
        }
    }

    internal fun parseForecast(
        payload: JSONObject,
        locationLabel: String,
        fetchedAt: Long,
        forecastAtEpochMillis: Long = System.currentTimeMillis()
    ): MetNoWeatherSnapshot {
        val series = payload.getJSONObject("properties").getJSONArray("timeseries")
        require(series.length() > 0) { "MET Norway returned an empty forecast" }
        val points = buildList {
            for (index in 0 until series.length()) {
                val row = series.getJSONObject(index)
                val data = row.getJSONObject("data")
                val details = data.getJSONObject("instant").getJSONObject("details")
                val temperature = details.optDouble("air_temperature", Double.NaN)
                if (!temperature.isFinite()) continue
                val symbol = data.optJSONObject("next_1_hours")
                    ?.optJSONObject("summary")?.optString("symbol_code")
                    ?.takeIf { !it.isNullOrBlank() }
                    ?: data.optJSONObject("next_6_hours")
                        ?.optJSONObject("summary")?.optString("symbol_code").orEmpty()
                val precipitation = data.optJSONObject("next_1_hours")
                    ?.optJSONObject("details")?.optDouble("precipitation_amount", Double.NaN)
                    ?.takeIf { it.isFinite() }
                add(
                    MetNoWeatherPoint(
                        epochMillis = OffsetDateTime.parse(row.getString("time")).toInstant().toEpochMilli(),
                        temperatureC = temperature,
                        symbolCode = symbol,
                        humidityPercent = details.optDouble("relative_humidity", Double.NaN).takeIf { it.isFinite() },
                        windSpeedMps = details.optDouble("wind_speed", Double.NaN).takeIf { it.isFinite() },
                        precipitationMm = precipitation
                    )
                )
            }
        }.sortedBy { it.epochMillis }
        require(points.isNotEmpty()) { "MET Norway forecast has no usable temperature values" }
        val currentIndex = points.indices.minByOrNull {
            abs(points[it].epochMillis - forecastAtEpochMillis)
        } ?: 0
        val current = points[currentIndex]
        val upcoming = points.drop(currentIndex + 1)
        val daily = points.groupBy {
            java.time.Instant.ofEpochMilli(it.epochMillis).atZone(java.time.ZoneId.systemDefault())
                .toLocalDate().toString()
        }.toSortedMap().entries.take(6).map { (date, values) ->
            MetNoDailyForecast(
                date = date,
                minimumC = values.minOf { it.temperatureC },
                maximumC = values.maxOf { it.temperatureC },
                symbolCode = values.firstOrNull { it.symbolCode.isNotBlank() }?.symbolCode.orEmpty()
            )
        }
        return MetNoWeatherSnapshot(
            locationLabel = locationLabel,
            fetchedAtEpochMillis = fetchedAt,
            current = current,
            nextHours = upcoming.take(5),
            nextDays = daily
        )
    }

    private fun snapshotKey(latitude: Double, longitude: Double): String =
        "snapshot_${String.format(Locale.US, "%.4f_%.4f", latitude, longitude).replace('.', '_')}"

    private fun readBounded(input: InputStream, limit: Int): String {
        val output = StringBuilder()
        BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
            val buffer = CharArray(8192)
            var total = 0
            while (true) {
                val count = reader.read(buffer)
                if (count < 0) break
                total += count
                require(total <= limit) { "Weather response exceeded the allowed size" }
                output.append(buffer, 0, count)
            }
        }
        return output.toString()
    }

    fun conditionArabic(symbolCode: String): String {
        val code = symbolCode.lowercase(Locale.ROOT)
        return when {
            "thunder" in code -> "عواصف رعدية"
            "sleet" in code -> "مطر ثلجي"
            "snow" in code -> "ثلوج"
            "rain" in code -> "أمطار"
            "fog" in code -> "شبورة أو ضباب"
            "cloudy" in code && "partly" !in code -> "غائم"
            "partlycloudy" in code -> "غائم جزئيًا"
            "clearsky" in code || "fair" in code -> "سماء صافية"
            "cloud" in code -> "سحب متفرقة"
            else -> "حالة جوية متغيرة"
        }
    }

    fun temperatureLabel(value: Double): String = "${value.toInt()}°"
    fun windKmhLabel(valueMps: Double?): String =
        valueMps?.let { "${(it * 3.6).toInt()} كم/س" } ?: "—"

    fun updatedLabel(epochMillis: Long): String =
        DateTimeFormatter.ofPattern("HH:mm", Locale("ar", "EG"))
            .withZone(java.time.ZoneId.systemDefault())
            .format(java.time.Instant.ofEpochMilli(epochMillis))
}
