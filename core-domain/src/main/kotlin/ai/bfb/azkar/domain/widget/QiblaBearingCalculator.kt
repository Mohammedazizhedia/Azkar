package ai.bfb.azkar.domain.widget

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

object QiblaBearingCalculator {
    private const val KAABA_LATITUDE = 21.422487
    private const val KAABA_LONGITUDE = 39.826206

    /** Returns initial bearing clockwise from true north, in degrees [0, 360). */
    fun bearingFrom(coordinates: PrayerCoordinates): Double {
        val latitude = Math.toRadians(coordinates.latitude)
        val kaabaLatitude = Math.toRadians(KAABA_LATITUDE)
        val deltaLongitude = Math.toRadians(KAABA_LONGITUDE - coordinates.longitude)
        val y = sin(deltaLongitude)
        val x = cos(latitude) * kotlin.math.tan(kaabaLatitude) -
            sin(latitude) * cos(deltaLongitude)
        val degrees = Math.toDegrees(atan2(y, x))
        return (degrees + 360.0) % 360.0
    }
}
