package ai.bfb.azkar

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.GeomagneticField
import android.view.Surface
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.bfb.azkar.domain.widget.PrayerCoordinates
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/** Live rotation-vector compass corrected to true north using local geomagnetic declination. */
@Composable
internal fun QiblaCompass(
    qiblaBearing: Double,
    coordinates: PrayerCoordinates,
    accent: Color,
    text: Color,
    muted: Color
) {
    val context = LocalContext.current
    var trueHeading by remember { mutableFloatStateOf(Float.NaN) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_UNRELIABLE) }
    var sensorAvailable by remember { mutableIntStateOf(0) }

    DisposableEffect(context, coordinates.latitude, coordinates.longitude) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        sensorAvailable = if (rotationSensor == null) 0 else 1
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val matrix = FloatArray(9)
                val remappedMatrix = FloatArray(9)
                val orientation = FloatArray(3)
                SensorManager.getRotationMatrixFromVector(matrix, event.values)
                val displayRotation = (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager)
                    .defaultDisplay.rotation
                val axes = when (displayRotation) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                val orientationMatrix = if (SensorManager.remapCoordinateSystem(matrix, axes.first, axes.second, remappedMatrix)) {
                    remappedMatrix
                } else matrix
                SensorManager.getOrientation(orientationMatrix, orientation)
                val magneticAzimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
                val field = GeomagneticField(coordinates.latitude.toFloat(), coordinates.longitude.toFloat(), 0f, System.currentTimeMillis())
                trueHeading = (magneticAzimuth + field.declination + 360f) % 360f
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { sensorAccuracy = accuracy }
        }
        if (rotationSensor != null) manager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { manager.unregisterListener(listener) }
    }

    val hasHeading = trueHeading.isFinite()
    val relativeBearing = if (hasHeading) (qiblaBearing.toFloat() - trueHeading + 360f) % 360f else 0f
    Column(Modifier.widthIn(max = 320.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (sensorAvailable == 1) {
            Canvas(Modifier.widthIn(max = 216.dp).fillMaxWidth().aspectRatio(1f)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f - 8.dp.toPx()
                drawCircle(muted.copy(alpha = .24f), radius, center, style = Stroke(width = 2.dp.toPx()))
                for (tick in 0 until 36) {
                    val angle = Math.toRadians((tick * 10 - 90).toDouble())
                    val outer = Offset(center.x + cos(angle).toFloat() * radius, center.y + sin(angle).toFloat() * radius)
                    val length = if (tick % 3 == 0) 12.dp.toPx() else 6.dp.toPx()
                    val inner = Offset(center.x + cos(angle).toFloat() * (radius - length), center.y + sin(angle).toFloat() * (radius - length))
                    drawLine(muted.copy(alpha = if (tick % 3 == 0) .8f else .38f), inner, outer, strokeWidth = if (tick % 3 == 0) 2.dp.toPx() else 1.dp.toPx())
                }
                rotate(relativeBearing, pivot = center) {
                    drawLine(accent, center, Offset(center.x, center.y - radius * .72f), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(accent, 7.dp.toPx(), center)
                    drawCircle(accent.copy(alpha = .18f), 15.dp.toPx(), center)
                }
            }
            Text(if (hasHeading) "اتجاه الجهاز ${String.format(Locale.US, "%.0f", trueHeading)}° • القبلة ${String.format(Locale.US, "%.0f", qiblaBearing)}°" else "جارٍ قراءة حساس الاتجاه…", color = text, fontSize = 13.sp)
            Text(when {
                !hasHeading -> "ضع الجهاز أفقيًا وحرّكه ببطء حتى يستقر المؤشر"
                sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "دقة الحساس جيدة"
                sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "دقة متوسطة؛ حرّك الجهاز بشكل رقم 8 للمعايرة"
                else -> "عاير البوصلة بتحريك الجهاز بشكل رقم 8 بعيدًا عن المعادن"
            }, color = muted, fontSize = 11.sp)
        } else {
            Text("هذا الجهاز لا يوفر حساس اتجاه مناسبًا؛ استخدم زاوية القبلة الرقمية ${String.format(Locale.US, "%.1f", qiblaBearing)}° من الشمال الحقيقي.", color = muted, fontSize = 12.sp)
        }
    }
}
