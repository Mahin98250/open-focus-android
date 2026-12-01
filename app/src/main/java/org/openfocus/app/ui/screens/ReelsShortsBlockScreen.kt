package org.openfocus.app.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FeedControl(
    val key: String,
    val appName: String,
    val emoji: String,
    val description: String
)

val FEED_CONTROLS = listOf(
    FeedControl("instagram_reels", "Instagram Reels", "📸", "Block the Reels tab while keeping DMs and posts"),
    FeedControl("youtube_shorts", "YouTube Shorts", "▶️", "Block the Shorts shelf and feed, allow long-form videos"),
    FeedControl("tiktok_feed", "TikTok For You", "🎵", "Block the For You feed — requires TikTok installed"),
    FeedControl("snapchat_spotlight", "Snapchat Spotlight", "👻", "Block Spotlight while allowing Stories and Chat"),
    FeedControl("facebook_reels", "Facebook Reels", "📘", "Block Facebook Reels in the main feed"),
    FeedControl("twitter_explore", "Twitter/X Explore", "🐦", "Block the Explore trending tab"),
)

@Composable
fun ReelsShortsBlockScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("reels_block", Context.MODE_PRIVATE) }
    val states = remember {
        mutableStateMapOf<String, Boolean>().apply {
            FEED_CONTROLS.forEach { ctrl ->
                put(ctrl.key, prefs.getBoolean(ctrl.key, false))
            }
        }
    }

    fun toggle(key: String, value: Boolean) {
        states[key] = value
        prefs.edit().putBoolean(key, value).apply()
    }

    Column(
        modifier = modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Block, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Text("Reels & Feed Controls", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Block infinite-scroll feeds while leaving the rest of each app usable. " +
            "Requires Accessibility Service permission.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp
        )
        Spacer(Modifier.height(16.dp))

        FEED_CONTROLS.forEach { ctrl ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(ctrl.emoji, fontSize = 24.sp)
                        Column {
                            Text(ctrl.appName, fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface)
                            Text(ctrl.description, fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 15.sp)
                        }
                    }
                    Switch(
                        checked = states[ctrl.key] ?: false,
                        onCheckedChange = { toggle(ctrl.key, it) }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "These controls work via the Accessibility Service. " +
                "Granular in-app feed blocking is not guaranteed across all app versions. " +
                "No data about your usage is sent anywhere — blocking is fully local.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}
