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
    FeedControl("instagram_reels", "Instagram Reels", "📸", "Leave the full-screen Reels viewer"),
    FeedControl("youtube_shorts", "YouTube Shorts", "▶️", "Leave the Shorts player without blocking regular videos")
)

@Composable
fun ReelsShortsBlockScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("feed_controls_v2", Context.MODE_PRIVATE) }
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
        modifier = modifier.fillMaxWidth()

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
            "While enabled, Open Focus checks visible control IDs and selected tabs in the chosen apps and presses Back when it recognises a short video player. It does not save screen contents. " +
            "Enable Accessibility under Apps. These rules apply all day and may miss some versions. Whole-app limits still apply.",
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
