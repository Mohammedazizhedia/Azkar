package ai.bfb.azkar

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.view.animation.AccelerateDecelerateInterpolator
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import ai.bfb.azkar.data.experience.SharedPreferencesAdhkarExperiencePreferencesRepository
import ai.bfb.azkar.domain.experience.BubblePalette
import ai.bfb.azkar.domain.experience.DhikrBubblePreferences
import ai.bfb.azkar.domain.experience.OutsideAppBubbleActivationPolicy
import kotlin.math.abs

/**
 * User-started Android-only overlay. It is deliberately separate from the in-app Compose bubble.
 * The ongoing notification is the persistent stop/restore control for this service.
 */
internal class OutsideAppDhikrBubbleService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubbleRoot: LinearLayout? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var motionAnimator: ObjectAnimator? = null
    private var expanded = false
    // A freshly recreated service has no live Activity unless a start intent explicitly says otherwise.
    private var appForeground = false
    private var dismissed = false
    private var dhikrText = DEFAULT_DHIKR
    private var preferences = DhikrBubblePreferences()
    private val handler = Handler(Looper.getMainLooper())
    private var longPressTriggered = false
    private var downRawX = 0f
    private var downRawY = 0f
    private var startX = 0
    private var startY = 0
    private val longPress = Runnable {
        longPressTriggered = true
        if (preferences.hapticsEnabled) bubbleRoot?.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        dismissed = true
        bubbleRoot?.animate()?.scaleX(1.35f)?.scaleY(1.35f)?.alpha(0f)?.setDuration(220)?.withEndAction {
            removeBubble()
            updateNotification("تم إخفاء الفقاعة — يمكنك إظهارها من الإشعار")
        }?.start()
    }
    private val expiry = Runnable { stopOverlay() }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        isRunning = true
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Load persisted switches before handling notification actions. Stop is durable: it
        // disables the outside-app feature instead of allowing the next lifecycle sync to restart it.
        val repository = SharedPreferencesAdhkarExperiencePreferencesRepository(applicationContext)
        preferences = runCatching { repository.loadBubble() }.getOrDefault(DhikrBubblePreferences())
        if (intent?.action == ACTION_STOP) {
            runCatching { repository.saveBubble(preferences.copy(showOutsideApp = false)) }
            stopOverlay()
            return START_NOT_STICKY
        }

        // Re-check the master/outside-app switches and system permission for every command,
        // including notification Restore and lifecycle signals. This prevents a stale service
        // notification from keeping the foreground service alive after permission revocation.
        if (!OutsideAppBubbleActivationPolicy.shouldRun(
                preferences.enabled, preferences.showOutsideApp, Settings.canDrawOverlays(this)
            )) {
            stopOverlay()
            return START_NOT_STICKY
        }

        // A notification action can recreate this service after the process was reclaimed.
        // Promote it before handling Restore/lifecycle commands so no recreated service
        // briefly runs as an ordinary background service without its persistent notification.
        try {
            startForegroundCompat()
        } catch (_: RuntimeException) {
            stopOverlay()
            return START_NOT_STICKY
        }

        when (intent?.action) {
            ACTION_FOREGROUND -> {
                appForeground = true
                handler.removeCallbacks(expiry)
                removeBubble()
                return START_NOT_STICKY
            }
            ACTION_BACKGROUND -> {
                appForeground = false
                renderBubble()
                restartVisibilityWindow()
                return START_NOT_STICKY
            }
            ACTION_RESTORE -> {
                dismissed = false
                renderBubble()
                if (!appForeground) restartVisibilityWindow()
                return START_NOT_STICKY
            }
        }

        dhikrText = intent?.getStringExtra(EXTRA_DHIKR_TEXT)?.take(500) ?: dhikrText
        try {
            if (intent?.getBooleanExtra(EXTRA_APP_FOREGROUND, false) == true) {
                appForeground = true
                handler.removeCallbacks(expiry)
                removeBubble()
            } else {
                appForeground = false
                renderBubble()
                restartVisibilityWindow()
            }
        } catch (_: RuntimeException) {
            stopOverlay()
        }
        return START_NOT_STICKY
    }

    /**
     * The configured duration is the time the external bubble may be visible, not the time
     * the user may keep Azkar open. Starting the service while Azkar is foreground must not
     * consume that duration before the bubble has appeared.
     */
    private fun restartVisibilityWindow() {
        handler.removeCallbacks(expiry)
        if (!appForeground && !dismissed && preferences.enabled && preferences.showOutsideApp) {
            handler.postDelayed(expiry, preferences.durationMinutes.coerceIn(1, 240) * 60_000L)
        }
    }

    private fun startForegroundCompat() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "فقاعة الذكر خارج التطبيق", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "تحكم مستمر في فقاعة الذكر العائمة"
                    setSound(null, null)
                    enableVibration(false)
                }
            )
        }
        val stop = PendingIntent.getService(
            this, 8802, Intent(this, OutsideAppDhikrBubbleService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val restore = PendingIntent.getService(
            this, 8803, Intent(this, OutsideAppDhikrBubbleService::class.java).setAction(ACTION_RESTORE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_prayer)
            .setContentTitle("فقاعة الذكر مفعّلة")
            .setContentText("تظهر خارج التطبيق عند مغادرة Azkar")
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(0, "إظهار الفقاعة", restore)
            .addAction(0, "إيقاف", stop)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification(message: String) {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val stop = PendingIntent.getService(
            this, 8802, Intent(this, OutsideAppDhikrBubbleService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val restore = PendingIntent.getService(
            this, 8803, Intent(this, OutsideAppDhikrBubbleService::class.java).setAction(ACTION_RESTORE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.notify(NOTIFICATION_ID, NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_prayer)
            .setContentTitle("فقاعة الذكر")
            .setContentText(message)
            .setOngoing(true)
            .addAction(0, "إظهار", restore)
            .addAction(0, "إيقاف", stop)
            .build())
    }

    private fun renderBubble() {
        if (appForeground || dismissed || !preferences.enabled || !preferences.showOutsideApp ||
            !Settings.canDrawOverlays(this) || bubbleRoot != null) return

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))
            contentDescription = "فقاعة ذكر عائمة. اضغط لعرض الذكر، اسحب لتغيير المكان، واضغط مطولاً لإخفائها."
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        }
        val details = TextView(this).apply {
            text = dhikrText
            textSize = 15f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(0xFF17252B.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(10), dp(14), dp(10))
            val opacityAlpha = preferences.opacityPercent.coerceIn(0, 100) * 255 / 100
            background = rounded((opacityAlpha shl 24) or 0x00FFFFFF, dp(16))
            visibility = View.GONE
        }
        val orb = TextView(this).apply {
            text = "ذِكر"
            textSize = 13f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(0xFF173B3A.toInt())
            gravity = Gravity.CENTER
            contentDescription = "افتح الذكر"
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, paletteColors()).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), 0xCCFFFFFF.toInt())
                alpha = preferences.opacityPercent * 255 / 100
            }
            elevation = dp(8).toFloat()
        }
        root.addView(details, LinearLayout.LayoutParams(dp(244), LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(8)
        })
        root.addView(orb, LinearLayout.LayoutParams(dp(preferences.sizeDp), dp(preferences.sizeDp)))
        root.tag = details
        root.isClickable = true
        root.setOnClickListener {
            if (preferences.hapticsEnabled) root.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            expanded = !expanded
            details.visibility = if (expanded) View.VISIBLE else View.GONE
            orb.contentDescription = if (expanded) "إغلاق نص الذكر" else "افتح الذكر"
        }
        val prefs = getSharedPreferences(POSITION_PREFS, MODE_PRIVATE)
        val width = resources.displayMetrics.widthPixels
        val height = resources.displayMetrics.heightPixels
        val x = prefs.getInt(KEY_X, width - dp(88)).coerceIn(0, (width - dp(preferences.sizeDp + 16)).coerceAtLeast(0))
        val y = prefs.getInt(KEY_Y, height / 2).coerceIn(dp(24), (height - dp(preferences.sizeDp + 48)).coerceAtLeast(dp(24)))
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
        }
        root.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    handler.removeCallbacks(longPress)
                    longPressTriggered = false
                    downRawX = event.rawX
                    downRawY = event.rawY
                    startX = params.x
                    startY = params.y
                    handler.postDelayed(longPress, LONG_PRESS_MS)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downRawX).toInt()
                    val dy = (event.rawY - downRawY).toInt()
                    if (abs(dx) > dp(6) || abs(dy) > dp(6)) handler.removeCallbacks(longPress)
                    if (!longPressTriggered && (abs(dx) > dp(6) || abs(dy) > dp(6))) {
                        val viewWidth = view.width.takeIf { it > 0 } ?: dp(preferences.sizeDp + 16)
                        val viewHeight = view.height.takeIf { it > 0 } ?: dp(preferences.sizeDp + 48)
                        params.x = (startX + dx).coerceIn(0, (resources.displayMetrics.widthPixels - viewWidth).coerceAtLeast(0))
                        params.y = (startY + dy).coerceIn(dp(16), (resources.displayMetrics.heightPixels - viewHeight).coerceAtLeast(dp(16)))
                        runCatching { windowManager.updateViewLayout(view, params) }
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    handler.removeCallbacks(longPress)
                    if (!longPressTriggered && event.actionMasked == MotionEvent.ACTION_UP) {
                        val moved = abs(event.rawX - downRawX) > dp(6) || abs(event.rawY - downRawY) > dp(6)
                        if (moved) {
                            val screenWidth = resources.displayMetrics.widthPixels
                            val viewWidth = view.width.takeIf { it > 0 } ?: dp(preferences.sizeDp + 16)
                            val viewHeight = view.height.takeIf { it > 0 } ?: dp(preferences.sizeDp + 48)
                            params.x = if (params.x + viewWidth / 2 < screenWidth / 2) 0
                                else (screenWidth - viewWidth).coerceAtLeast(0)
                            params.y = params.y.coerceIn(dp(16), (resources.displayMetrics.heightPixels - viewHeight).coerceAtLeast(dp(16)))
                            runCatching { windowManager.updateViewLayout(view, params) }
                            getSharedPreferences(POSITION_PREFS, MODE_PRIVATE).edit()
                                .putInt(KEY_X, params.x).putInt(KEY_Y, params.y).apply()
                        } else {
                            if (preferences.soundEnabled) view.playSoundEffect(SoundEffectConstants.CLICK)
                            view.performClick()
                        }
                    }
                    true
                }
                else -> true
            }
        }
        bubbleRoot = root
        bubbleParams = params
        runCatching {
            windowManager.addView(root, params)
            if (preferences.motionEnabled && preferences.motion != ai.bfb.azkar.domain.experience.BubbleMotion.STILL) {
                val amplitude = if (preferences.motion == ai.bfb.azkar.domain.experience.BubbleMotion.WIND_FLOAT) dp(7).toFloat() else dp(3).toFloat()
                motionAnimator = ObjectAnimator.ofFloat(root, View.TRANSLATION_Y, -amplitude, amplitude).apply {
                    duration = if (preferences.motion == ai.bfb.azkar.domain.experience.BubbleMotion.WIND_FLOAT) 1800L else 3200L
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.REVERSE
                    interpolator = AccelerateDecelerateInterpolator()
                    start()
                }
            }
        }.onFailure {
            motionAnimator?.cancel()
            motionAnimator = null
            bubbleRoot = null
            bubbleParams = null
        }
    }

    private fun paletteColors(): IntArray = when (preferences.palette) {
        BubblePalette.PEARL -> intArrayOf(0xFFF5F8FB.toInt(), 0xFFBFD9E7.toInt())
        BubblePalette.OCEAN -> intArrayOf(0xFF7AD4E8.toInt(), 0xFF779FE1.toInt())
        BubblePalette.LAVENDER -> intArrayOf(0xFFE0C9F5.toInt(), 0xFFAEB9F4.toInt())
        else -> intArrayOf(0xFF91E6D1.toInt(), 0xFFA8A7F0.toInt())
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
        setStroke(dp(1), 0x88FFFFFF.toInt())
    }

    private fun removeBubble() {
        motionAnimator?.cancel()
        motionAnimator = null
        bubbleRoot?.let { runCatching { windowManager.removeView(it) } }
        bubbleRoot = null
        bubbleParams = null
        expanded = false
    }

    private fun stopOverlay() {
        handler.removeCallbacks(longPress)
        handler.removeCallbacks(expiry)
        removeBubble()
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        removeBubble()
        isRunning = false
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val CHANNEL_ID = "azkar_outside_bubble"
        private const val NOTIFICATION_ID = 8801
        private const val POSITION_PREFS = "azkar_outside_bubble_position"
        private const val KEY_X = "x"
        private const val KEY_Y = "y"
        private const val EXTRA_DHIKR_TEXT = "dhikr_text"
        private const val EXTRA_APP_FOREGROUND = "app_foreground"
        private const val ACTION_STOP = "ai.bfb.azkar.OUTSIDE_BUBBLE_STOP"
        private const val ACTION_FOREGROUND = "ai.bfb.azkar.OUTSIDE_BUBBLE_APP_FOREGROUND"
        private const val ACTION_BACKGROUND = "ai.bfb.azkar.OUTSIDE_BUBBLE_APP_BACKGROUND"
        private const val ACTION_RESTORE = "ai.bfb.azkar.OUTSIDE_BUBBLE_RESTORE"
        private const val LONG_PRESS_MS = 520L
        private const val DEFAULT_DHIKR = "سبحان الله وبحمده"
        @Volatile var isRunning: Boolean = false
            private set

        fun sync(
            context: Context,
            @Suppress("UNUSED_PARAMETER") preferences: DhikrBubblePreferences,
            dhikrText: String?,
            appForeground: Boolean
        ) {
            // Always consult durable preferences: callers may still hold an older Compose
            // snapshot after the user presses Stop in the persistent notification.
            val persisted = runCatching {
                SharedPreferencesAdhkarExperiencePreferencesRepository(context.applicationContext).loadBubble()
            }.getOrNull()
            if (persisted == null || !persisted.enabled || !persisted.showOutsideApp ||
                !Settings.canDrawOverlays(context)
            ) {
                context.stopService(Intent(context, OutsideAppDhikrBubbleService::class.java))
                return
            }
            val intent = Intent(context, OutsideAppDhikrBubbleService::class.java)
                .putExtra(EXTRA_APP_FOREGROUND, appForeground)
            if (dhikrText != null) intent.putExtra(EXTRA_DHIKR_TEXT, dhikrText)
            ContextCompat.startForegroundService(context, intent)
        }

        fun setAppForeground(context: Context, foreground: Boolean) {
            if (!isRunning) return
            val action = if (foreground) ACTION_FOREGROUND else ACTION_BACKGROUND
            context.startService(Intent(context, OutsideAppDhikrBubbleService::class.java).setAction(action))
        }
    }
}
