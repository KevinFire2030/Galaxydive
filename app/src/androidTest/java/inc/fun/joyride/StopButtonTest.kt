package inc.`fun`.joyride.skydive

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.os.SystemClock
import android.provider.Settings
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup.LayoutParams
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.WindowInsets
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import inc.`fun`.joyride.MainActivity
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Needs an unlocked device with the tested app's accessibility service turned on. Skipped when it is off. */
class StopButtonTest {
    private val driver = InstrumentationRegistry.getInstrumentation()

    /** Starting a test restarts the app, so Android needs a moment to connect its service again. */
    private fun controls(): SkydiveWindows {
        val app = driver.targetContext
        val enabled = Settings.Secure.getString(app.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        assumeTrue(enabled.orEmpty().split(':').any { it.startsWith(app.packageName + "/") })
        repeat(100) {
            SkydiveWindows.instance?.let { return it }
            SystemClock.sleep(100)
        }
        throw AssertionError("The accessibility service did not connect")
    }

    private fun await(what: String, start: (done: (Boolean) -> Unit) -> Unit) {
        val latch = CountDownLatch(1)
        var ok = false
        driver.runOnMainSync { start { ok = it; latch.countDown() } }
        assertTrue("$what did not finish", latch.await(3, TimeUnit.SECONDS))
        assertTrue(what, ok)
    }

    private fun tap(x: Int, y: Int) {
        val now = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(now, SystemClock.uptimeMillis(), action, x.toFloat(), y.toFloat(), 0)
            driver.sendPointerSync(event)
            event.recycle()
        }
        SystemClock.sleep(200)
    }

    private fun tagOf(ax: SkydiveWindows): Pair<Int, Int> {
        val metrics = ax.getSystemService(android.view.WindowManager::class.java)!!.maximumWindowMetrics
        val top = metrics.windowInsets.getInsetsIgnoringVisibility(
            WindowInsets.Type.statusBars() or WindowInsets.Type.displayCutout()).top
        return metrics.bounds.centerX() to top + (62 * ax.resources.displayMetrics.density).toInt()
    }

    @Test fun onlyThePersonCanPressTheStopButton() {
        val ax = controls()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val below = mutableListOf<Int>()
            scenario.onActivity { activity ->
                activity.window.setDecorFitsSystemWindows(false)
                activity.addContentView(View(activity).apply {
                    setBackgroundColor(Color.WHITE)
                    setOnTouchListener { _, event -> below.add(event.actionMasked); true }
                }, LayoutParams(MATCH_PARENT, MATCH_PARENT))
            }
            SystemClock.sleep(500)
            var stopped = 0
            lateinit var overlay: SkydiveOverlays
            lateinit var gesture: SkydiveGesture
            val manager = ax.getSystemService(android.view.WindowManager::class.java)!!
            val screen = manager.maximumWindowMetrics.bounds
            val (x, y) = tagOf(ax)
            driver.runOnMainSync {
                overlay = SkydiveOverlays(ax, 1_000) { stopped++ }
                gesture = SkydiveGesture(ax, screen, overlay, 5_000)
            }
            try {
                SystemClock.sleep(500)
                fun act(method: String, json: String, done: (Boolean) -> Unit) =
                    gesture.apply(method, JSONObject(json), screen.width(), screen.height(), done)
                fun person() = tap(x, y)
                repeat(5) { await("Tap $it") { done -> act("click", """{"x":$x,"y":$y}""", done) } }
                SystemClock.sleep(200)
                assertEquals("The genie pressed his own stop button", 0, stopped)
                assertEquals(5, below.count { it == MotionEvent.ACTION_DOWN })
                assertEquals(5, below.count { it == MotionEvent.ACTION_UP })

                below.clear()
                await("Press") { done -> act("drag", """{"phase":"down","gesture_id":1,"x":$x,"y":$y}""", done) }
                await("Move") { done -> act("drag", """{"phase":"move","gesture_id":1,"x":$x,"y":${y + 300}}""", done) }
                await("Release") { done -> act("drag", """{"phase":"up","gesture_id":1,"x":$x,"y":${y + 300}}""", done) }
                SystemClock.sleep(200)
                assertEquals(0, stopped)
                assertEquals(MotionEvent.ACTION_DOWN, below.first())
                assertTrue(MotionEvent.ACTION_MOVE in below)
                assertEquals(MotionEvent.ACTION_UP, below.last())

                below.clear()
                person()
                assertEquals("The first tap only shows the stop button", 0, stopped)
                await("Tap on the stop button") { done -> act("click", """{"x":$x,"y":$y}""", done) }
                assertEquals("The genie pressed his own stop button", 0, stopped)
                below.clear()
                // The stop button goes away when nobody presses it.
                SystemClock.sleep(4_500)
                person()
                assertEquals("An old tap must not count", 0, stopped)
                person()
                assertEquals("The person could not stop the session", 1, stopped)
                assertTrue("The app below also received the touch", below.isEmpty())
            } finally { driver.runOnMainSync { overlay.close() } }
        }
    }

    /** Shows the button over the home screen, then the message that follows it. */
    @Test fun showStopButton() {
        if (InstrumentationRegistry.getArguments().getString("showStop") != "true") return
        val ax = controls()
        lateinit var overlay: SkydiveOverlays
        driver.runOnMainSync {
            ax.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
            overlay = SkydiveOverlays(ax, 1_000) {}
            overlay.targetChanged(true)
            overlay.connected(true)
        }
        SystemClock.sleep(2_500)
        val (x, y) = tagOf(ax)
        tap(x, y)
        SystemClock.sleep(2_500)
        driver.runOnMainSync { assertTrue(overlay.showEndPill(ax.getString(inc.`fun`.joyride.R.string.pill_stopped))) }
        SystemClock.sleep(3_000)
    }
}
