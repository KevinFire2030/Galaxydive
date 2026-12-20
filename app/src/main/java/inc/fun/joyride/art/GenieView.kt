package inc.`fun`.joyride.art

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.os.Build
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.ImageView
import inc.`fun`.joyride.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * The genie and the lamp. Only the WELCOME scene reacts to touch: rubbing the lamp calls the genie.
 * [progress] receives the milliseconds since the genie was called.
 */
internal class GenieView(context: Context, private val scene: Scene, private val progress: (Float) -> Unit = {}) :
    View(context) {
    enum class Scene { WELCOME, SIGN_IN, ACCESS, HOME }

    private val d = resources.displayMetrics.density
    private val genie = BitmapFactory.decodeResource(resources, R.drawable.genie)
    private val lamp = if (scene == Scene.WELCOME || scene == Scene.SIGN_IN)
        BitmapFactory.decodeResource(resources, R.drawable.lamp) else null
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val clock = WishClock(RUB_DP * d)
    // Unit radial gradients are scaled into place so that frames allocate nothing.
    private fun glow(color: Int) = RadialGradient(0f, 0f, 1f, color, color and 0xffffff, Shader.TileMode.CLAMP)
    private val violet = glow(0xffa97bff.toInt())
    private val cyan = glow(0xff45c8f0.toInt())
    private val amber = glow(0xffffc94a.toInt())
    private val disc = RadialGradient(-.3f, -.45f, 1.5f, intArrayOf(0xff8a63f2.toInt(), 0xff4a2db5.toInt(), 0xff150a45.toInt()),
        floatArrayOf(0f, .5f, 1f), Shader.TileMode.CLAMP)
    private val star = Path().apply {
        moveTo(0f, -1f); cubicTo(.12f, -.3f, .3f, -.12f, 1f, 0f); cubicTo(.3f, .12f, .12f, .3f, 0f, 1f)
        cubicTo(-.12f, .3f, -.3f, .12f, -1f, 0f); cubicTo(-.3f, -.12f, -.12f, -.3f, 0f, -1f); close()
    }
    private val tiles = intArrayOf(0xff34c759.toInt(), 0xffff9f0a.toInt(), 0xffff5c8a.toInt(), 0xff3d8bff.toInt(),
        0xff22c7c0.toInt(), 0xfff2c94c.toInt())
    private val box = RectF()
    private val lampBox = RectF()
    private val restLamp = RectF()
    private var landingCenter = 0f
    private var landingSize = 0f
    private var time = 0f
    private var last = 0L
    private var touching = false
    private var touchX = 0f
    private var touchY = 0f
    private var shake = 0f
    private val animate get() = ValueAnimator.areAnimatorsEnabled()

    var live = false
        set(value) { field = value; invalidate() }
    val opened get() = clock.opened

    init {
        if (scene == Scene.WELCOME) {
            isFocusable = true
            contentDescription = context.getString(R.string.meet_genie)
            // Screen readers and the hint below the lamp call the genie with a click.
            setOnClickListener { call() }
        } else importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    /** Where the genie floats once it is out. */
    fun position(centerY: Float, size: Float) {
        landingCenter = centerY
        landingSize = size
        invalidate()
    }

    fun rest() {
        clock.rest()
        settle()
        progress(clock.ms)
        invalidate()
    }

    fun advanceIntro() = clock.skip()

    private fun settle() {
        isClickable = false
        isFocusable = false
        contentDescription = null
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    private fun call() {
        clock.open()
        began()
    }

    private fun began() {
        touching = false
        parent?.requestDisallowInterceptTouchEvent(false)
        settle()
        performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        if (animate) progress(clock.ms) else rest()
        invalidate()
    }

    override fun getAccessibilityClassName(): CharSequence =
        (if (isClickable) Button::class.java else ImageView::class.java).name

    // A plain tap only nudges the lamp. Accessibility clicks go through performClick instead.
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (scene != Scene.WELCOME || clock.opened) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (!onLamp(event.x, event.y)) return false
                parent?.requestDisallowInterceptTouchEvent(true)
                touching = true
                touchX = event.x
                touchY = event.y
                shake = maxOf(shake, .5f)
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            }
            MotionEvent.ACTION_MOVE -> if (touching) {
                val travel = if (onLamp(event.x, event.y)) hypot(event.x - touchX, event.y - touchY) else 0f
                touchX = event.x
                touchY = event.y
                val before = (clock.charge * TICKS).toInt()
                shake = minOf(1f, shake + travel / (90 * d))
                if (clock.rub(travel)) began()
                else if ((clock.charge * TICKS).toInt() != before) performHapticFeedback(
                    if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
                    else HapticFeedbackConstants.CLOCK_TICK)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> touching = false
        }
        invalidate()
        return true
    }

    private fun onLamp(x: Float, y: Float): Boolean {
        val slack = 24 * d
        return x in lampBox.left - slack..lampBox.right + slack && y in lampBox.top - slack..lampBox.bottom + slack
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val lampWidth = minOf(w * .72f, 290 * d, h * 1.1f)
        val lampHeight = lampWidth * LAMP_RATIO
        lampBox.set((w - lampWidth) / 2, (h - lampHeight) / 2, (w + lampWidth) / 2, (h + lampHeight) / 2)
        restLamp.set(lampBox)
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        last = 0
        if (isVisible) invalidate()
    }

    private fun tick() {
        val now = SystemClock.uptimeMillis()
        val delta = if (last == 0L) 0f else minOf(64, now - last).toFloat()
        last = now
        time += delta / 1000
        shake = maxOf(0f, shake - delta / 450)
        if (scene == Scene.WELCOME && clock.opened && !clock.finished) {
            clock.advance(delta)
            progress(clock.ms)
        }
    }

    override fun onDraw(canvas: Canvas) {
        if (animate) tick()
        when (scene) {
            Scene.WELCOME -> welcome(canvas)
            Scene.SIGN_IN -> {
                val size = minOf(width, height) * .82f
                summoned(canvas, width / 2f, (height - size) / 2, size, WishClock.BUTTON)
            }
            Scene.ACCESS -> orbit(canvas)
            Scene.HOME -> home(canvas)
        }
        if (animate && isShown) postInvalidateOnAnimation()
    }

    private fun blob(c: Canvas, x: Float, y: Float, radius: Float, shader: Shader, alpha: Float) {
        if (alpha <= 0 || radius <= 0) return
        c.save()
        c.translate(x, y)
        c.scale(radius, radius)
        pen.shader = shader
        pen.alpha = (alpha * 255).toInt().coerceIn(0, 255)
        c.drawCircle(0f, 0f, 1f, pen)
        pen.shader = null
        pen.alpha = 255
        c.restore()
    }

    private fun sparkle(c: Canvas, x: Float, y: Float, radius: Float, alpha: Float) {
        if (alpha <= 0 || radius <= 0) return
        c.save()
        c.translate(x, y)
        c.scale(radius, radius)
        pen.color = 0xfffff3c4.toInt()
        pen.alpha = (alpha * 255).toInt().coerceIn(0, 255)
        c.drawPath(star, pen)
        pen.color = Color.BLACK
        c.restore()
    }

    private fun picture(c: Canvas, image: Bitmap, left: Float, top: Float, w: Float, h: Float, alpha: Float = 1f) {
        box.set(left, top, left + w, top + h)
        pen.alpha = (alpha * 255).toInt().coerceIn(0, 255)
        c.drawBitmap(image, null, box, pen)
        pen.alpha = 255
    }

    private fun welcome(c: Canvas) {
        if (clock.opened) {
            summoned(c, width / 2f, landingCenter - landingSize / 2, landingSize, clock.ms)
            return
        }
        val charge = clock.charge
        val b = restLamp
        blob(c, b.centerX(), b.centerY(), b.width() * (.62f + .12f * charge), amber,
            .16f + .34f * charge + .05f * sin(time * 2.4f))
        // Smoke gathers at the spout as the lamp warms up.
        val smoke = maxOf(charge, shake * .4f)
        for (i in 0 until 7) {
            val life = (time * .55f + i / 7f) % 1f
            blob(c, b.left + b.width() * SPOUT_X + sin(time * 1.7f + i) * 9 * d * life - 8 * d * life,
                b.top + b.height() * SPOUT_Y - life * (50 + 90 * charge) * d, (9 + 26 * life) * d,
                if (i % 2 == 0) violet else cyan, smoke * .7f * (1 - life) * minOf(1f, life * 6))
        }
        c.save()
        c.translate(0f, sin(time * 1.6f) * 3 * d)
        c.rotate(sin(time * 34) * 3.4f * shake, b.centerX(), b.bottom)
        picture(c, lamp!!, b.left, b.top, b.width(), b.height())
        c.restore()
        for (i in 0 until 6) {
            val on = sin(time * 2.1f + i * 1.9f)
            sparkle(c, b.left + b.width() * (.2f + .13f * i), b.top + b.height() * (.2f + .55f * ((i * 37) % 10) / 10f),
                (5 + 8 * charge) * d * maxOf(0f, on), .35f + .65f * charge)
        }
        if (touching) {
            blob(c, touchX, touchY, 46 * d, amber, .55f)
            for (i in 0 until 5) {
                val a = time * 5 + i * 2 * PI.toFloat() / 5
                sparkle(c, touchX + cos(a) * 34 * d, touchY + sin(a) * 34 * d, 6 * d, .9f)
            }
        } else if (charge < .05f) {
            // Show the gesture until the first rub.
            val x = b.centerX() + sin(time * 2.6f) * b.width() * .2f
            val y = b.centerY() + b.height() * .12f
            pen.color = 0x40ffffff
            c.drawCircle(x, y, 20 * d, pen)
            pen.style = Paint.Style.STROKE
            pen.strokeWidth = 2 * d
            pen.color = 0xccffffff.toInt()
            c.drawCircle(x, y, 20 * d, pen)
            pen.style = Paint.Style.FILL
            pen.color = Color.BLACK
        }
    }

    /** The genie above a small lamp, inside a square. The entrance ends at [WishClock.APPEAR]. */
    private fun summoned(c: Canvas, cx: Float, top: Float, size: Float, ms: Float) {
        if (size <= 0) return
        val move = WishClock.ease(120f, 900f, ms)
        val lw = size * .42f
        val lh = lw * LAMP_RATIO
        val from = if (scene == Scene.WELCOME) restLamp else null
        fun mix(a: Float?, b: Float) = if (a == null) b else a + (b - a) * move
        val lampW = mix(from?.width(), lw)
        val lampH = lampW * LAMP_RATIO
        val lampX = mix(from?.left, cx - lw / 2)
        val lampY = mix(from?.top, top + size - lh)
        val spoutX = lampX + lampW * SPOUT_X
        val spoutY = lampY + lampH * SPOUT_Y
        val rise = WishClock.ease(180f, 900f, ms)
        val bob = sin(time * 1.9f) * size * .014f * rise
        val side = size * .78f
        val grow = WishClock.spring(180f, WishClock.APPEAR, ms).coerceAtLeast(0f)
        val gx = spoutX + (cx - spoutX) * rise
        val gy = spoutY + (top + side / 2 - spoutY) * rise + bob

        // Stay inside the view so that the glow never ends in a straight edge.
        blob(c, gx, gy, minOf(size * .62f, gy, cx) * rise, violet, .34f * rise)
        // A flash and a burst of smoke hide the first moment of the entrance.
        val flash = 1 - WishClock.ease(0f, 520f, ms)
        blob(c, spoutX, spoutY, size * (.3f + .9f * (1 - flash)), amber, flash * .9f)
        for (i in 0 until 22) {
            val life = ((ms - i * 14) / 1050f)
            if (life !in 0f..1f) continue
            val a = i * 2.4f
            blob(c, spoutX + (gx - spoutX) * life + cos(a) * size * .42f * life,
                spoutY + (gy - spoutY) * life + sin(a) * size * .34f * life, size * (.08f + .2f * life),
                if (i % 3 == 0) cyan else violet, .75f * (1 - life))
        }
        // The wisp that still ties the genie to the lamp.
        val tailX = gx + side * .01f
        val tailY = gy + side * .43f
        for (i in 0..8) {
            val t = i / 8f
            blob(c, spoutX + (tailX - spoutX) * t + sin(time * 2 + t * 5) * size * .012f,
                spoutY + (tailY - spoutY) * t, size * (.018f + .035f * t), if (t < .5f) cyan else violet, .6f * rise)
        }
        picture(c, lamp!!, lampX, lampY, lampW, lampH)
        c.save()
        c.translate(gx, gy)
        c.rotate(sin(time * 1.3f) * 2f * rise)
        c.scale(grow, grow)
        picture(c, genie, -side / 2, -side / 2, side, side, WishClock.ease(140f, 420f, ms))
        c.restore()
        for (i in 0 until 7) {
            val a = i * .9f + .4f
            sparkle(c, gx + cos(a) * size * .5f, gy + sin(a) * size * .42f,
                size * .022f * maxOf(0f, sin(time * 2.3f + i * 2.1f)), .9f * rise)
        }
    }

    private fun orbit(c: Canvas) {
        val size = minOf(width, height).toFloat()
        val cx = width / 2f
        val cy = height / 2f
        val side = size * .62f
        blob(c, cx, cy, size * .5f, violet, .34f)
        for (front in booleanArrayOf(false, true)) {
            for (i in tiles.indices) {
                val a = time * .55f + i * 2 * PI.toFloat() / tiles.size
                val depth = sin(a)
                if ((depth > 0) != front) continue
                val half = size * (.052f + .016f * depth)
                val x = cx + cos(a) * size * .41f
                val y = cy + depth * size * .15f - cos(a) * size * .05f
                box.set(x - half, y - half, x + half, y + half)
                pen.color = tiles[i]
                pen.alpha = (190 + 65 * depth).toInt()
                c.drawRoundRect(box, half * .55f, half * .55f, pen)
                pen.color = Color.WHITE
                if (i % 2 == 0) c.drawCircle(x, y, half * .42f, pen)
                else {
                    box.inset(half * .55f, half * .55f)
                    c.drawRoundRect(box, half * .2f, half * .2f, pen)
                }
                pen.color = Color.BLACK
            }
            if (!front) picture(c, genie, cx - side / 2, cy - side / 2 + sin(time * 1.9f) * size * .014f, side, side)
        }
    }

    /** The round Start button. The label is a separate view on top of it. */
    private fun home(c: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val r = minOf(width, height) / 2f
        if (live) for (i in 0..1) {
            val life = (time * .5f + i * .5f) % 1f
            blob(c, cx, cy, r * (.8f + .2f * life), amber, .7f * (1 - life))
        }
        c.save()
        c.translate(cx, cy)
        c.scale(r * .92f, r * .92f)
        pen.shader = disc
        c.drawCircle(0f, 0f, 1f, pen)
        pen.shader = null
        c.restore()
        for (i in 0 until 6) {
            // Keep the stars away from the label at the bottom.
            val a = (i - 2.5f) * .8f - PI.toFloat() / 2
            sparkle(c, cx + cos(a) * r * .72f, cy + sin(a) * r * .66f,
                r * .05f * (.4f + .6f * maxOf(0f, sin(time * 1.7f + i * 1.9f))), .75f)
        }
        val side = r * 1.2f
        picture(c, genie, cx - side / 2, cy - r * .86f + sin(time * 1.9f) * r * .03f, side, side)
    }

    private companion object {
        const val RUB_DP = 900f
        const val TICKS = 12
        const val LAMP_RATIO = .625f
        // The mouth of the spout inside the lamp picture.
        const val SPOUT_X = .095f
        const val SPOUT_Y = .25f
    }
}
