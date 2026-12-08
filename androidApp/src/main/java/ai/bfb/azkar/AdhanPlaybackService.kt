package ai.bfb.azkar

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

/**
 * Plays a user-selected local audio file for the adhan.
 * The service never downloads audio and never changes the device alarm/media volume.
 */
@Suppress("DEPRECATION")
internal class AdhanPlaybackService : Service() {
    private var player: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var pausedForFocus = false
    private var volume = 0.85f
    private var activePrayer: ai.bfb.azkar.domain.widget.PrayerName? = null

    private val audioAttributes: AudioAttributes
        get() = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> stopPlayback()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                if (player?.isPlaying == true) {
                    runCatching { player?.pause() }
                    pausedForFocus = true
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                if (player?.isPlaying == true) {
                    runCatching { player?.setVolume(volume * 0.25f, volume * 0.25f) }
                }
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                runCatching { player?.setVolume(volume, volume) }
                if (pausedForFocus) {
                    pausedForFocus = false
                    runCatching { player?.start() }
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlayback()
            return START_NOT_STICKY
        }
        val rawUri = intent?.getStringExtra(EXTRA_AUDIO_URI)
        val prayerName = intent?.getStringExtra(EXTRA_PRAYER_NAME)
        val prayer = runCatching { ai.bfb.azkar.domain.widget.PrayerName.valueOf(prayerName.orEmpty()) }.getOrNull()
        if (rawUri.isNullOrBlank() || prayer == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        volume = ((intent?.getIntExtra(EXTRA_VOLUME, 85) ?: 85).coerceIn(0, 100) / 100f)
        activePrayer = prayer
        try {
            startForegroundCompat(prayer)
            prepareAndPlay(Uri.parse(rawUri))
        } catch (error: Exception) {
            Log.e(TAG, "Unable to initialize adhan foreground playback for $prayer", error)
            stopPlayback()
        }
        return START_NOT_STICKY
    }

    private fun startForegroundCompat(prayer: ai.bfb.azkar.domain.widget.PrayerName) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "تشغيل الأذان", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "إشعار مستمر أثناء تشغيل ملف الأذان المحلي"
                    setSound(null, null)
                    enableVibration(false)
                }
            )
        }
        val stopIntent = Intent(this, AdhanPlaybackService::class.java).setAction(ACTION_STOP)
        val stopPending = PendingIntent.getService(
            this, 7711, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_prayer)
            .setContentTitle("الأذان • ${prayer.arabicLabel}")
            .setContentText("يُشغّل الآن من ملف محفوظ على الجهاز")
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(0, "إيقاف الأذان", stopPending)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun prepareAndPlay(uri: Uri) {
        // A second test/play request may replace an adhan that is already active.
        // Release the previous focus request as well as the MediaPlayer before
        // acquiring focus again, otherwise focus can remain held by an old request.
        releasePlayer()
        val previousAudioManager = audioManager
        if (previousAudioManager != null) abandonAudioFocus(previousAudioManager)
        audioManager = null
        focusRequest = null
        pausedForFocus = false

        val manager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager = manager
        val request = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(audioAttributes)
                .setOnAudioFocusChangeListener(focusListener)
                .setWillPauseWhenDucked(true)
                .build().also { focusRequest = it }
        } else null
        val focus = requestAudioFocus(manager, request)
        if (focus != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            Log.w(TAG, "Audio focus was not granted for $activePrayer")
            stopPlayback()
            return
        }
        runCatching {
            MediaPlayer().also { media ->
                player = media
                media.setAudioAttributes(audioAttributes)
                media.setDataSource(this, uri)
                media.setOnPreparedListener { prepared ->
                    runCatching {
                        prepared.setVolume(volume, volume)
                        prepared.start()
                    }.onFailure {
                        Log.e(TAG, "Adhan playback failed after preparation for $activePrayer", it)
                        stopPlayback()
                    }
                }
                media.setOnCompletionListener { stopPlayback() }
                media.setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error for $activePrayer (what=$what, extra=$extra)")
                    stopPlayback()
                    true
                }
                media.prepareAsync()
            }
        }.onFailure {
            Log.e(TAG, "Unable to prepare local adhan audio for $activePrayer", it)
            stopPlayback()
        }
    }

    private fun requestAudioFocus(manager: AudioManager, request: AudioFocusRequest?): Int =
        if (request != null) manager.requestAudioFocus(request)
        else manager.requestAudioFocus(focusListener, AudioManager.STREAM_ALARM, AudioManager.AUDIOFOCUS_GAIN)

    private fun abandonAudioFocus(manager: AudioManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { runCatching { manager.abandonAudioFocusRequest(it) } }
        } else {
            runCatching { manager.abandonAudioFocus(focusListener) }
        }
    }

    private fun releasePlayer() {
        runCatching { player?.reset() }
        runCatching { player?.release() }
        player = null
    }

    private fun stopPlayback() {
        releasePlayer()
        val manager = audioManager
        if (manager != null) {
            abandonAudioFocus(manager)
        }
        focusRequest = null
        pausedForFocus = false
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    override fun onDestroy() {
        releasePlayer()
        val manager = audioManager
        if (manager != null) {
            abandonAudioFocus(manager)
        }
        focusRequest = null
        super.onDestroy()
    }

    companion object {
        private const val TAG = "AzkarAdhanPlayback"
        private const val CHANNEL_ID = "azkar_adhan_playback"
        private const val NOTIFICATION_ID = 7710
        private const val ACTION_STOP = "ai.bfb.azkar.STOP_ADHAN_PLAYBACK"
        private const val EXTRA_AUDIO_URI = "audio_uri"
        private const val EXTRA_PRAYER_NAME = "prayer_name"
        private const val EXTRA_VOLUME = "volume_percent"

        fun start(context: Context, prayer: ai.bfb.azkar.domain.widget.PrayerName, audioUri: String, volumePercent: Int) {
            val intent = Intent(context, AdhanPlaybackService::class.java)
                .putExtra(EXTRA_AUDIO_URI, audioUri)
                .putExtra(EXTRA_PRAYER_NAME, prayer.name)
                .putExtra(EXTRA_VOLUME, volumePercent.coerceIn(0, 100))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ContextCompat.startForegroundService(context, intent)
            else context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, AdhanPlaybackService::class.java).setAction(ACTION_STOP)
            context.startService(intent)
        }
    }
}
