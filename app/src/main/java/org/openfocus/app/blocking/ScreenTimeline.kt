package org.openfocus.app.blocking

/** Union of observed interactive, unlocked intervals clipped to a local day. */
internal class ScreenTimeline(private val start: Long) {
    private var last = start
    private var screen = false
    private var locked = false
    var unlockedMillis = 0L
        private set
    var unlocks = 0
        private set

    fun advance(time: Long, interactive: Boolean? = null, keyguard: Boolean? = null) {
        if (screen && !locked && time > last) unlockedMillis += time - last
        if (keyguard == false && locked && time >= start) unlocks++
        last = maxOf(last, time)
        if (interactive != null) screen = interactive
        if (keyguard != null) locked = keyguard
    }
}
