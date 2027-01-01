package org.openfocus.app.blocking

import org.junit.Assert.*
import org.junit.Test

class NativeRulesTest {
    @Test fun viewerIdsAreScopedAndVisible() {
        val yt = "com.google.android.youtube"
        val ig = "com.instagram.android"
        assertTrue(FeedRules.matches(yt, "$yt:id/reel_watch_fragment_container", true, false))
        assertTrue(FeedRules.matches(ig, "$ig:id/clips_viewer_view_pager", true, false))
        assertFalse(FeedRules.matches(yt, "$yt:id/shorts_tab", true, false))
        assertFalse(FeedRules.matches(yt, "$yt:id/reel_watch_fragment_container", false, true))
        assertFalse(FeedRules.matches(ig, "$yt:id/reel_watch_fragment_container", true, true))
        assertFalse(FeedRules.matches(yt, "$yt:id/player_view", true, true))
    }

    @Test fun clipsToMidnightAndExcludesLockedIntervals() {
        val day = ScreenTimeline(1000L)
        day.advance(700L, interactive = true)
        day.advance(1200L, keyguard = true)
        day.advance(1300L, interactive = false)
        day.advance(1600L, interactive = true)
        day.advance(1800L, keyguard = false)
        day.advance(1900L, interactive = true)
        day.advance(2100L)
        assertEquals(500L, day.unlockedMillis)
        assertEquals(1, day.unlocks)
    }
}
