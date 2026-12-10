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
import android.util.TypedValue
import android.provider.Settings
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import android.text.method.ScrollingMovementMethod
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import ai.bfb.azkar.data.experience.SharedPreferencesAdhkarExperiencePreferencesRepository
import ai.bfb.azkar.domain.experience.BubblePalette
import ai.bfb.azkar.domain.experience.BubbleOverlayGestureSession
import ai.bfb.azkar.domain.experience.DhikrBubblePreferences
import ai.bfb.azkar.domain.experience.OutsideAppBubbleActivationPolicy
import kotlin.math.abs

/**
 * User-started Android-only overlay. It is deliberately separate from the in-app Compose bubble.
 * The ongoing notification is the persistent stop/restore control for this service.
 */
internal class OutsideAppDhikrBubbleService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubbleRoot: FrameLayout? = null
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
        // A visible compress -> pop -> fade sequence, rather than a plain hide.
        bubbleRoot?.animate()?.cancel()
        bubbleRoot?.animate()
            ?.scaleX(0.72f)?.scaleY(0.72f)?.setDuration(90)
            ?.withEndAction {
                bubbleRoot?.animate()
                    ?.scaleX(1.42f)?.scaleY(1.42f)?.alpha(0f)?.setDuration(190)
                    ?.withEndAction {
                        removeBubble()
                        updateNotification("تم تفجير الفقاعة — يمكنك إظهار فقاعة جديدة من الإشعار")
                    }?.start()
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

        dhikrText = intent?.getStringExtra(EXTRA_DHIKR_TEXT) ?: dhikrText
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

        val diameter = dp(preferences.sizeDp)
        val root = FrameLayout(this).apply {
            contentDescription = "فقاعة ذكر عائمة. اضغط لتكبير الذكر، اسحب لتحريكها أو اسحب جانبياً لإخفائها، واضغط مطولاً لتفجيرها."
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            clipChildren = false
            clipToPadding = false
        }
        val orb = TextView(this).apply {
            text = dhikrText
            setAutoSizeTextTypeUniformWithConfiguration(4, 10, 1, TypedValue.COMPLEX_UNIT_SP)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(0xFF173B3A.toInt())
            gravity = Gravity.CENTER
            textAlignment = View.TEXT_ALIGNMENT_CENTER
            textDirection = View.TEXT_DIRECTION_RTL
            isFocusable = true
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            setPadding(dp(10), dp(10), dp(10), dp(10))
            includeFontPadding = true
            clipToOutline = true
            // Keep the exact source string as the accessibility label in both preview and reading modes.
            contentDescription = dhikrText
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, paletteColors()).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), 0xCCFFFFFF.toInt())
                alpha = preferences.opacityPercent * 255 / 100
            }
            elevation = dp(10).toFloat()
        }
        root.addView(orb, FrameLayout.LayoutParams(diameter, diameter, Gravity.CENTER))

        // A small specular highlight gives the orb depth without any rectangular backing.
        val highlight = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(android.graphics.Color.argb(0x66 * preferences.opacityPercent / 100, 255, 255, 255))
            }
            isClickable = false
        }
        root.addView(highlight, android.widget.FrameLayout.LayoutParams(dp(18), dp(9), Gravity.TOP or Gravity.LEFT).apply {
            leftMargin = (diameter * .27f).toInt()
            topMargin = (diameter * .19f).toInt()
        })
        // ScrollingMovementMethod consumes touch events in long-text mode. Keep an
        // explicit accessible collapse/burst affordance so reading does not trap the user.
        val collapseButton = TextView(this).apply {
            text = "⌄"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(0xFF173B3A.toInt())
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0xCCFFFFFF.toInt())
                setStroke(dp(1), 0xAAFFFFFF.toInt())
            }
            contentDescription = "طي فقاعة الذكر"
            visibility = View.GONE
            setOnClickListener { root.performClick() }
            setOnLongClickListener {
                longPress.run()
                true
            }
        }
        root.addView(collapseButton, FrameLayout.LayoutParams(dp(38), dp(38), Gravity.TOP or Gravity.END).apply {
            topMargin = dp(22)
            marginEnd = dp(24)
        })

        root.setOnClickListener {
            if (preferences.hapticsEnabled) root.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            expanded = !expanded
            if (expanded && preferences.longTextDisplayEnabled) {
                // Keep the complete source string at a readable size and let the user
                // scroll inside the circular outline instead of shrinking long adhkar.
                orb.setAutoSizeTextTypeWithDefaults(TextView.AUTO_SIZE_TEXT_TYPE_NONE)
                orb.textSize = 17f
                orb.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                orb.movementMethod = ScrollingMovementMethod.getInstance()
                orb.isVerticalScrollBarEnabled = true
                orb.scrollTo(0, 0)
            } else {
                orb.movementMethod = null
                orb.isVerticalScrollBarEnabled = false
                orb.gravity = Gravity.CENTER
                orb.setAutoSizeTextTypeUniformWithConfiguration(
                    if (expanded) 7 else 4,
                    if (expanded) 18 else 10,
                    1,
                    TypedValue.COMPLEX_UNIT_SP
                )
            }
            val target = if (expanded) dp(276) else diameter
            val lp = orb.layoutParams as android.widget.FrameLayout.LayoutParams
            android.animation.ValueAnimator.ofInt(lp.width, target).apply {
                duration = 300L
                addUpdateListener { animator ->
                    val value = animator.animatedValue as Int
                    lp.width = value
                    lp.height = value
                    orb.layoutParams = lp
                    bubbleParams?.let { windowLayoutParams ->
                        windowLayoutParams.width = value
                        windowLayoutParams.height = value
                        val screenWidth = resources.displayMetrics.widthPixels
                        val screenHeight = resources.displayMetrics.heightPixels
                        windowLayoutParams.x = windowLayoutParams.x.coerceIn(0, (screenWidth - value).coerceAtLeast(0))
                        windowLayoutParams.y = windowLayoutParams.y.coerceIn(
                            dp(16),
                            (screenHeight - value).coerceAtLeast(dp(16))
                        )
                        runCatching { windowManager.updateViewLayout(root, windowLayoutParams) }
                    }
        
                    if (expanded && preferences.longTextDisplayEnabled) {
                        orb.setPadding(dp(28), dp(34), dp(28), dp(28))
                    } else {
                        orb.setPadding(dp(if (expanded) 24 else 10), dp(10), dp(if (expanded) 24 else 10), dp(10))
                    }
                }
                start()
            }
            orb.text = dhikrText
            // Do not replace the source text with a generic hint: screen readers must expose the full dhikr.
            orb.contentDescription = dhikrText
            highlight.visibility = if (expanded) View.GONE else View.VISIBLE
            collapseButton.visibility = if (expanded && preferences.longTextDisplayEnabled) View.VISIBLE else View.GONE
            collapseButton.contentDescription = if (expanded) "طي فقاعة الذكر" else "فتح خيارات الفقاعة"
        }

        val prefs = getSharedPreferences(POSITION_PREFS, MODE_PRIVATE)
        val width = resources.displayMetrics.widthPixels
        val height = resources.displayMetrics.heightPixels
        val x = prefs.getInt(KEY_X, width - dp(88)).coerceIn(0, (width - diameter).coerceAtLeast(0))
        val y = prefs.getInt(KEY_Y, height / 2).coerceIn(dp(24), (height - diameter - dp(24)).coerceAtLeast(dp(24)))
        val params = WindowManager.LayoutParams(
            diameter,
            diameter,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
        }
        // Capture the complete pointer stream on the orb, then explicitly forward
        // vertical gestures to TextView so ScrollingMovementMethod keeps working.
        // Returning false on ACTION_DOWN would lose the listener's later MOVE events.
        // Lock the first decisive axis for the whole pointer stream. Without a vertical
        // lock, a reader who slightly changes finger direction mid-scroll can accidentally
        // turn a reading gesture into a window drag.
        var orbGestureMode = 0 // 0 = undecided, 1 = horizontal drag, 2 = vertical text scroll
        val orbTouchSlop = android.view.ViewConfiguration.get(this).scaledTouchSlop
        val orbGestureSession = BubbleOverlayGestureSession(orbTouchSlop)
        var orbDownRawX = 0f
        var orbDownRawY = 0f
        var orbStartX = 0
        var orbStartY = 0
        var orbMoved = false
        orb.setOnTouchListener { _, event ->
            if (!expanded || !preferences.longTextDisplayEnabled) {
                false
            } else {
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        orbGestureMode = 0
                        orbGestureSession.reset()
                        orbMoved = false
                        orbDownRawX = event.rawX
                        orbDownRawY = event.rawY
                        orbStartX = params.x
                        orbStartY = params.y
                        handler.removeCallbacks(longPress)
                        longPressTriggered = false
                        handler.postDelayed(longPress, LONG_PRESS_MS)
                        orb.onTouchEvent(event)
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - orbDownRawX).toInt()
                        val dy = (event.rawY - orbDownRawY).toInt()
                        if (abs(dx) > dp(8) || abs(dy) > dp(8)) {
                            orbMoved = true
                            handler.removeCallbacks(longPress)
                        }
                        if (orbGestureMode == 0) {
                            when (orbGestureSession.update(dx, dy)) {
                                ai.bfb.azkar.domain.experience.BubbleOverlayGestureAxis.HORIZONTAL_DRAG -> {
                                    // Cancel the TextView's pending scroll gesture before taking over.
                                    val cancelEvent = MotionEvent.obtain(event)
                                    cancelEvent.action = MotionEvent.ACTION_CANCEL
                                    orb.onTouchEvent(cancelEvent)
                                    cancelEvent.recycle()
                                    orbGestureMode = 1
                                }
                                ai.bfb.azkar.domain.experience.BubbleOverlayGestureAxis.VERTICAL_SCROLL -> {
                                    // Once reading wins, keep the gesture vertical until it ends.
                                    orbGestureMode = 2
                                }
                                ai.bfb.azkar.domain.experience.BubbleOverlayGestureAxis.UNDECIDED -> Unit
                            }
                        }
                        if (orbGestureMode == 1) {
                            params.x = (orbStartX + dx).coerceIn(
                                0, (resources.displayMetrics.widthPixels - root.width).coerceAtLeast(0)
                            )
                            params.y = (orbStartY + dy).coerceIn(
                                dp(16), (resources.displayMetrics.heightPixels - root.height).coerceAtLeast(dp(16))
                            )
                            runCatching { windowManager.updateViewLayout(root, params) }
                        } else {
                            // Vertical and still-undecided motion belongs to text reading.
                            orb.onTouchEvent(event)
                        }
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        handler.removeCallbacks(longPress)
                        if (orbGestureMode == 1) {
                            val dx = (event.rawX - orbDownRawX).toInt()
                            if (abs(dx) >= dp(72)) {
                                val exit = if (dx < 0) -resources.displayMetrics.widthPixels
                                    else resources.displayMetrics.widthPixels
                                dismissed = true
                                root.animate().translationX(exit.toFloat()).alpha(0f).setDuration(230L)
                                    .withEndAction {
                                        removeBubble()
                                        updateNotification("تم إخفاء الفقاعة بالسحب — يمكنك إظهارها من الإشعار")
                                    }.start()
                            } else {
                                prefs.edit().putInt(KEY_X, params.x).putInt(KEY_Y, params.y).apply()
                            }
                        } else {
                            orb.onTouchEvent(event)
                            if (!orbMoved && !longPressTriggered) {
                                root.performClick()
                            }
                        }
                        // End axis arbitration with this pointer stream.
                        orbGestureSession.reset()
                        orbGestureMode = 0
                        true
                    }
                    MotionEvent.ACTION_CANCEL -> {
                        handler.removeCallbacks(longPress)
                        orb.onTouchEvent(event)
                        orbGestureSession.reset()
                        orbGestureMode = 0
                        orbMoved = false
                        true
                    }
                    else -> {
                        if (orbGestureMode == 1) true else {
                            orb.onTouchEvent(event)
                            true
                        }
                    }
                }
            }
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
                    if (abs(dx) > dp(8) || abs(dy) > dp(8)) handler.removeCallbacks(longPress)
                    if (!longPressTriggered && (abs(dx) > dp(8) || abs(dy) > dp(8))) {
                        params.x = (startX + dx).coerceIn(0, (resources.displayMetrics.widthPixels - view.width).coerceAtLeast(0))
                        params.y = (startY + dy).coerceIn(dp(16), (resources.displayMetrics.heightPixels - view.height).coerceAtLeast(dp(16)))
                        runCatching { windowManager.updateViewLayout(view, params) }
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    handler.removeCallbacks(longPress)
                    if (!longPressTriggered && event.actionMasked == MotionEvent.ACTION_UP) {
                        val dx = (event.rawX - downRawX).toInt()
                        val dy = (event.rawY - downRawY).toInt()
                        val moved = abs(dx) > dp(8) || abs(dy) > dp(8)
                        if (moved && abs(dx) >= dp(72)) {
                            // Side swipe dismisses; it must not merely dock the bubble at an edge.
                            val exit = if (dx < 0) -resources.displayMetrics.widthPixels else resources.displayMetrics.widthPixels
                            dismissed = true
                            view.animate().translationX(exit.toFloat()).alpha(0f).setDuration(230L)
                                .withEndAction {
                                    removeBubble()
                                    updateNotification("تم إخفاء الفقاعة بالسحب — يمكنك إظهارها من الإشعار")
                                }.start()
                        } else if (moved) {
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
            // An empty candidate list can occur while content is loading or when the
            // current filter excludes every long dhikr. It must not disable the external
            // overlay: omit the text extra so a running service keeps its last text, or a
            // fresh service uses DEFAULT_DHIKR. Feature shutdown is controlled only by the
            // persisted switches and the system overlay permission.
            val safeDhikrText = dhikrText?.takeIf { it.isNotBlank() }
            if (persisted == null || !persisted.enabled || !persisted.showOutsideApp ||
                !Settings.canDrawOverlays(context)
            ) {
                context.stopService(Intent(context, OutsideAppDhikrBubbleService::class.java))
                return
            }
            val intent = Intent(context, OutsideAppDhikrBubbleService::class.java)
                .putExtra(EXTRA_APP_FOREGROUND, appForeground)
            if (safeDhikrText != null) intent.putExtra(EXTRA_DHIKR_TEXT, safeDhikrText)
            ContextCompat.startForegroundService(context, intent)
        }

        fun setAppForeground(context: Context, foreground: Boolean) {
            if (!isRunning) return
            val action = if (foreground) ACTION_FOREGROUND else ACTION_BACKGROUND
            context.startService(Intent(context, OutsideAppDhikrBubbleService::class.java).setAction(action))
        }
    }
}
