package inc.`fun`.joyride.skydive

import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.view.WindowManager.LayoutParams.*
import android.widget.*
import inc.`fun`.joyride.R
import org.json.JSONObject
import kotlin.math.roundToInt

/** Only the badge takes touches, so that the user can end the session from any app. */
internal class SkydiveOverlays(private val ax: SkydiveWindows, announcementMs: Long, stop: () -> Unit) : AutoCloseable {
    private val wm = ax.getSystemService(WindowManager::class.java)!!
    private fun dp(v: Int) = (v * ax.resources.displayMetrics.density).roundToInt()
    private fun layout(w: Int, h: Int, flags: Int) = WindowManager.LayoutParams(w, h, TYPE_ACCESSIBILITY_OVERLAY,
        FLAG_NOT_FOCUSABLE or FLAG_LAYOUT_IN_SCREEN or flags, PixelFormat.TRANSLUCENT).apply {
        gravity = Gravity.TOP or Gravity.START
        setFitInsetsTypes(0)
        layoutInDisplayCutoutMode = LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
    }
    private val topInset = wm.maximumWindowMetrics.windowInsets.getInsetsIgnoringVisibility(
        WindowInsets.Type.statusBars() or WindowInsets.Type.displayCutout()).top
    private val banner = SkydiveAnnouncement(ax, announcementMs)
    private val ink = SkydiveInk(ax)
    private val pointer = SkydivePointer(ax)
    private val badge = GenieBadge(ax, stop)
    // Stays at the top center for the whole session, in every app.
    private val badgeLayout = layout(WRAP_CONTENT, WRAP_CONTENT, 0).apply {
        gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        y = topInset
        title = "Genie stop button"
    }
    private var passing = 0
    private val layer = FrameLayout(ax).apply {
        clipChildren = false
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        addView(ink, MATCH_PARENT, MATCH_PARENT)
        addView(pointer, MATCH_PARENT, MATCH_PARENT)
        addView(banner, FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT, Gravity.TOP or Gravity.CENTER_HORIZONTAL)
            .apply { setMargins(dp(16), topInset + dp(GenieBadge.HEIGHT.toInt() + 4), dp(16), dp(48)) })
    }
    init {
        pointer.connecting()
        wm.addView(layer, layout(MATCH_PARENT, MATCH_PARENT, FLAG_NOT_TOUCHABLE or FLAG_KEEP_SCREEN_ON))
        wm.addView(badge, badgeLayout)
    }

    /**
     * Runs a touch that the genie starts at ([x], [y]). His own touches must reach the app
     * under the badge and never press the stop button. [touch] calls its argument when it ends.
     */
    fun beneathBadge(x: Float, y: Float, touch: (finished: () -> Unit) -> Unit) {
        if (!badge.isAttachedToWindow) return touch {}
        val at = IntArray(2).also(badge::getLocationOnScreen)
        if (x < at[0] || x >= at[0] + badge.width || y < at[1] || y >= at[1] + badge.height) return touch {}
        if (passing++ == 0) setBadgeTouchable(false)
        // The input system sees the new flag a few frames after the window manager accepts it.
        badge.postDelayed({
            // The session can end while the touch waits.
            if (badge.isAttachedToWindow) touch { if (--passing == 0) setBadgeTouchable(true) }
        }, PASS_MS)
    }

    private fun setBadgeTouchable(touchable: Boolean) {
        if (!badge.isAttachedToWindow) return
        badgeLayout.flags = if (touchable) badgeLayout.flags and FLAG_NOT_TOUCHABLE.inv()
            else badgeLayout.flags or FLAG_NOT_TOUCHABLE
        wm.updateViewLayout(badge, badgeLayout)
    }

    fun connected(voice: Boolean) {
        if (voice) pointer.greet() else pointer.finishConnecting()
    }

    fun dismissGreeting() = pointer.dismissGreeting()

    fun announce(value: String) = banner.show(value).also { if (it) pointer.dismissGreeting() }

    fun draw(params: JSONObject, width: Int, height: Int): Boolean {
        if (!layer.isAttachedToWindow) return false
        if (params.optBoolean("clear")) {
            ink.clear()
            banner.dismiss()
            return true
        }
        return ink.add(params, width, height).also { if (it) pointer.dismissGreeting() }
    }

    fun point(x: Float, y: Float, press: Boolean, travelMs: Long = 100) {
        pointer.point(x, y, press, travelMs)
    }

    fun targetChanged(available: Boolean) {
        ink.clear()
        pointer.targetChanged(available)
        banner.dismiss()
    }

    fun showEndPill(message: String): Boolean {
        if (SkydiveWindows.instance !== ax || layer.parent == null ||
            ax.getSystemService(android.app.KeyguardManager::class.java)!!.isKeyguardLocked ||
            !ax.getSystemService(android.os.PowerManager::class.java)!!.isInteractive) return false
        close()
        val icon = ax.getDrawable(R.drawable.genie_face)!!.apply { setBounds(0, 0, dp(18), dp(18)) }
        val notice = TextView(ax).apply {
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable().apply {
                setColor(0xff101014.toInt())
                cornerRadius = dp(32).toFloat()
                setStroke(maxOf(1, dp(1) - 1), 0x55ffffff)
            }
            text = message
            textSize = 14f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.WHITE)
            includeFontPadding = false
            gravity = Gravity.CENTER
            setCompoundDrawables(icon, null, null, null)
            compoundDrawablePadding = dp(7)
            setPadding(dp(17), dp(8), dp(17), dp(8))
            minimumHeight = dp(36)
        }
        wm.addView(notice, layout(WRAP_CONTENT, WRAP_CONTENT, FLAG_NOT_TOUCHABLE).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = topInset + dp(6)
            title = "Genie session end"
        })
        ax.keepEndPill(notice, 5_000L)
        return true
    }

    override fun close() {
        targetChanged(false)
        if (layer.parent != null) wm.removeViewImmediate(layer)
        if (badge.parent != null) wm.removeViewImmediate(badge)
    }

    private companion object { const val PASS_MS = 100L }
}
