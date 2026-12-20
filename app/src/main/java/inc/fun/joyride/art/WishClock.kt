package inc.`fun`.joyride.art

/** The lamp's rules, kept apart from drawing: rub to fill it, then play the genie's entrance. */
internal class WishClock(private val rubDistance: Float) {
    private var rubbed = 0f

    /** Milliseconds since the genie was called, or a negative number while the lamp is closed. */
    var ms = -1f
        private set
    val opened get() = ms >= 0
    val charge get() = if (opened) 1f else (rubbed / rubDistance).coerceIn(0f, 1f)
    val finished get() = ms >= BUTTON + REVEAL

    /** Add rubbing travel. Returns true once, when the genie comes out. */
    fun rub(distance: Float): Boolean {
        if (opened || distance <= 0f) return false
        rubbed += distance
        if (rubbed < rubDistance) return false
        open()
        return true
    }

    fun open() { if (!opened) ms = 0f }
    fun rest() { ms = BUTTON + REVEAL }
    fun advance(delta: Float) { if (opened && !finished) ms += delta }

    /** A tap skips to the next line instead of making the user wait. */
    fun skip() {
        if (opened) ms = maxOf(ms, CUES.firstOrNull { it > ms } ?: return)
    }

    companion object {
        const val APPEAR = 1200f
        const val HI = 1150f
        const val DESCRIPTION = 2300f
        const val BUTTON = 3500f
        const val REVEAL = 420f
        private val CUES = floatArrayOf(HI, DESCRIPTION, BUTTON)

        fun ease(from: Float, to: Float, at: Float): Float {
            val t = ((at - from) / (to - from)).coerceIn(0f, 1f)
            return t * t * (3 - 2 * t)
        }

        /** Rise slightly past the resting size, then settle. */
        fun spring(from: Float, to: Float, at: Float): Float {
            val t = ((at - from) / (to - from)).coerceIn(0f, 1f) - 1
            return 1 + 2.2f * t * t * t + 1.2f * t * t
        }
    }
}
