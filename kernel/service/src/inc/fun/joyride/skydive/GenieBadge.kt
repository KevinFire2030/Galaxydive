package inc.`fun`.joyride.skydive

import android.content.Context
import android.graphics.*
import android.view.View
import inc.`fun`.joyride.R
import kotlin.math.ceil
import kotlin.math.roundToInt

/** The genie's round portrait with a name tag. It shows that the genie is at work and never takes touches. */
internal class GenieBadge(context: Context) : View(context) {
    private val d = resources.displayMetrics.density
    private val name = context.getString(R.string.app_name)
    private val face = BitmapFactory.decodeResource(resources, R.drawable.genie_face)
    private val circle = RectF()
    private val clip = Path()
    private val tag = RectF()
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        setShadowLayer(3 * d, 0f, d, 0x59000000)
    }
    private val words = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xff1b1036.toInt()
        // Keep the tag compact at every font size so that it covers as little of the app as possible.
        textSize = 13 * d
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, 700, false)
    }
    private val tagWidth = maxOf(FACE * d, words.measureText(name) + 18 * d)

    init { importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) =
        setMeasuredDimension(ceil(tagWidth + 2 * PAD * d).toInt(), (HEIGHT * d).roundToInt())

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val cx = w / 2f
        circle.set(cx - FACE * d / 2, PAD * d, cx + FACE * d / 2, (PAD + FACE) * d)
        tag.set(cx - tagWidth / 2, (PAD + FACE - 6) * d, cx + tagWidth / 2, (PAD + FACE + TAG - 6) * d)
        clip.reset()
        clip.addCircle(cx, circle.centerY(), (FACE / 2 - 2) * d, Path.Direction.CW)
        fill.shader = RadialGradient(circle.left + 16 * d, circle.top + 12 * d, 44 * d,
            0xff7a5cf0.toInt(), 0xff24126b.toInt(), Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawRoundRect(tag, tag.height() / 2, tag.height() / 2, ring)
        canvas.drawCircle(circle.centerX(), circle.centerY(), FACE * d / 2, ring)
        canvas.save()
        canvas.clipPath(clip)
        canvas.drawRect(circle, fill)
        canvas.drawBitmap(face, null, circle, fill)
        canvas.restore()
        val middle = tag.centerY() + 2 * d - (words.ascent() + words.descent()) / 2
        canvas.drawText(name, tag.centerX(), middle, words)
    }

    companion object {
        private const val FACE = 50f
        private const val TAG = 24f
        private const val PAD = 4f
        /** Total height in dp, including room for the shadow. */
        const val HEIGHT = 76f
    }
}
