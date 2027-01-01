package org.openfocus.app.blocking

internal object FeedRules {
    private val markers = mapOf(
        "com.google.android.youtube" to ("youtube_shorts" to setOf(
            "reel_watch_fragment_container", "reel_player_page_container",
            "reel_player_page", "reel_watch_player", "reel_watch_view_pager"
        )),
        "com.instagram.android" to ("instagram_reels" to setOf(
            "clips_viewer_view_pager", "clips_viewer_video_container",
            "clips_viewer_view_pager_container", "clips_viewer_root", "clips_viewer_container"
        ))
    )

    fun key(pkg: String) = markers[pkg]?.first

    fun matches(pkg: String, id: String?, visible: Boolean, selected: Boolean): Boolean {
        val rule = markers[pkg] ?: return false
        if (!visible || id == null || !id.startsWith("$pkg:id/")) return false
        val name = id.substringAfter(":id/")
        return name in rule.second || (selected && when (rule.first) {
            "instagram_reels" -> name == "clips_tab"
            "youtube_shorts" -> name == "shorts_tab"
            else -> false
        })
    }
}
