package inc.`fun`.joyride.skydive

import android.content.Context
import android.graphics.*
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import inc.`fun`.joyride.R
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * The genie's round portrait above his name. On the home screen it ignores touches.
 * During a session, the first tap turns his name into a stop button for a few seconds.
 * A second tap calls [stop].
 */
internal class GenieBadge(context: Context, private val stop: (() -> Unit)? = null) : View(context) {
    private val d = resources.displayMetrics.density
    private val name = context.getString(R.string.app_name)
    private val end = context.getString(R.string.badge_stop)
    private val face = BitmapFactory.decodeResource(resources, R.drawable.genie_face)
    private val circle = RectF()
    private val clip = Path()
    private val tag = RectF()
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        setShadowLayer(3 * d, 0f, d, 0x59000000)
    }
    private val tagFill = Paint(ring)
    private val words = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        // Keep the tag compact at every font size so that it covers as little of the app as possible.
        textSize = 13 * d
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, 700, false)
    }
    private val cross = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2 * d
        strokeCap = Paint.Cap.ROUND
    }
    private val nameWidth = maxOf(FACE * d, words.measureText(name) + 18 * d)
    private val endWidth = maxOf(nameWidth, words.measureText(end) + (CROSS + 18) * d)
    /** True while the tag shows the stop button. */
    var armed = false
        private set
    private val disarm = Runnable { arm(false) }

    init {
        if (stop == null) importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        else {
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
            accessibilityLiveRegion = ACCESSIBILITY_LIVE_REGION_POLITE
            contentDescription = context.getString(R.string.show_stop)
            setOnClickListener {
                performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                if (armed) stop.invoke() else arm(true)
            }
        }
    }

    private fun arm(on: Boolean) {
        removeCallbacks(disarm)
        armed = on
        contentDescription = context.getString(if (on) R.string.stop_session else R.string.show_stop)
        // Android lengthens the wait for people who need more time to react.
        if (on) postDelayed(disarm, context.getSystemService(AccessibilityManager::class.java)!!
            .getRecommendedTimeoutMillis(ARMED_MS, AccessibilityManager.FLAG_CONTENT_CONTROLS).toLong())
        invalidate()
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(disarm)
        super.onDetachedFromWindow()
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        if (stop != null) info.className = Button::class.java.name
    }

    override fun drawableStateChanged() {
        super.drawableStateChanged()
        if (stop != null) invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) =
        setMeasuredDimension(ceil((if (stop == null) nameWidth else endWidth) + 2 * PAD * d).toInt(), (HEIGHT * d).roundToInt())

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val cx = w / 2f
        circle.set(cx - FACE * d / 2, PAD * d, cx + FACE * d / 2, (PAD + FACE) * d)
        clip.reset()
        clip.addCircle(cx, circle.centerY(), (FACE / 2 - 2) * d, Path.Direction.CW)
        fill.shader = RadialGradient(circle.left + 16 * d, circle.top + 12 * d, 44 * d,
            0xff7a5cf0.toInt(), 0xff24126b.toInt(), Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        val half = (if (armed) endWidth else nameWidth) / 2
        tag.set(circle.centerX() - half, (PAD + FACE - 6) * d, circle.centerX() + half, (PAD + FACE + TAG - 6) * d)
        tagFill.color = when {
            armed -> if (isPressed) STOP_PRESSED else STOP
            isPressed -> NAME_PRESSED
            else -> Color.WHITE
        }
        words.color = if (armed) Color.WHITE else INK
        canvas.drawRoundRect(tag, tag.height() / 2, tag.height() / 2, tagFill)
        canvas.drawCircle(circle.centerX(), circle.centerY(), FACE * d / 2, ring)
        canvas.save()
        canvas.clipPath(clip)
        canvas.drawRect(circle, fill)
        canvas.drawBitmap(face, null, circle, fill)
        canvas.restore()
        val middle = tag.centerY() + 2 * d - (words.ascent() + words.descent()) / 2
        if (!armed) {
            canvas.drawText(name, tag.centerX(), middle, words)
            return
        }
        canvas.drawText(end, tag.centerX() + CROSS * d / 2, middle, words)
        val x = tag.centerX() - words.measureText(end) / 2 - 2 * d
        val y = tag.centerY() + 2 * d
        val arm = 3.5f * d
        canvas.drawLine(x - arm, y - arm, x + arm, y + arm, cross)
        canvas.drawLine(x - arm, y + arm, x + arm, y - arm, cross)
    }

    companion object {
        private const val FACE = 50f
        private const val TAG = 24f
        private const val PAD = 4f
        /** Space in dp for the cross and its gap. */
        private const val CROSS = 13f
        private const val ARMED_MS = 4_000
        private const val INK = 0xff1b1036.toInt()
        private const val NAME_PRESSED = 0xffddd3ff.toInt()
        private const val STOP = 0xffd92d3a.toInt()
        private const val STOP_PRESSED = 0xff9f1822.toInt()
        /** Total height in dp, including room for the shadow. */
        const val HEIGHT = 76f
    }
}
