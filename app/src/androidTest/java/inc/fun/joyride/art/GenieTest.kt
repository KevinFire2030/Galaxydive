package inc.`fun`.joyride.art

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.View.MeasureSpec
import androidx.test.platform.app.InstrumentationRegistry
import inc.`fun`.joyride.skydive.GenieBadge
import org.junit.Assert.*
import org.junit.Test

class GenieTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun lamp(progress: (Float) -> Unit) =
        GenieView(context, GenieView.Scene.WELCOME, progress).apply { layout(0, 0, context.dp(400), context.dp(600)) }

    private fun View.touch(action: Int, x: Float, y: Float): Boolean {
        val now = SystemClock.uptimeMillis()
        val event = MotionEvent.obtain(now, now, action, x, y, 0)
        return onTouchEvent(event).also { event.recycle() }
    }

    @Test fun onlyRubbingTheLampCallsTheGenie() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            var called = 0
            val view = lamp { called++ }
            val x = view.width / 2f
            val y = view.height / 2f
            val reach = context.dp(80).toFloat()
            assertFalse("The empty area belongs to the page", view.touch(MotionEvent.ACTION_DOWN, x, 2f))
            // A tap and a single stroke are not enough.
            assertTrue(view.touch(MotionEvent.ACTION_DOWN, x, y))
            view.touch(MotionEvent.ACTION_UP, x, y)
            view.touch(MotionEvent.ACTION_DOWN, x - reach, y)
            view.touch(MotionEvent.ACTION_MOVE, x + reach, y)
            view.touch(MotionEvent.ACTION_UP, x + reach, y)
            assertFalse(view.opened)
            view.touch(MotionEvent.ACTION_DOWN, x - reach, y)
            for (i in 0 until 8) view.touch(MotionEvent.ACTION_MOVE, if (i % 2 == 0) x + reach else x - reach, y)
            assertTrue(view.opened)
            assertTrue(called > 0)
            assertFalse("The genie must not block the page", view.touch(MotionEvent.ACTION_DOWN, x, y))
        }
    }

    @Test fun badgeShowsTheGenieAboveHisNameAndIgnoresTouches() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val badge = GenieBadge(context)
            badge.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED)
            badge.layout(0, 0, badge.measuredWidth, badge.measuredHeight)
            val image = Bitmap.createBitmap(badge.width, badge.height, Bitmap.Config.ARGB_8888)
            badge.draw(Canvas(image))
            assertEquals(0, Color.alpha(image.getPixel(0, 0)))
            assertEquals(255, Color.alpha(image.getPixel(badge.width / 2, context.dp(28))))
            assertEquals(Color.WHITE, image.getPixel(context.dp(12), context.dp(62)))
            assertTrue(badge.width < context.dp(80))
            assertFalse(badge.isClickable)
            image.recycle()
        }
    }
}
