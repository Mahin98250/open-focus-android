package org.openfocus.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LeaderboardEntry(val rank: Int, val name: String, val minutesToday: Int, val streak: Int)

@Composable
fun FocusGroupsLeaderboardScreen(modifier: Modifier = Modifier) {
    // Demo leaderboard data matching Regain's "520,203 students focusing" style
    val entries = listOf(
        LeaderboardEntry(1, "Arjun S.", 312, 47),
        LeaderboardEntry(2, "Priya K.", 290, 38),
        LeaderboardEntry(3, "Rohan M.", 275, 55),
        LeaderboardEntry(4, "Sneha R.", 251, 29),
        LeaderboardEntry(5, "Vikram T.", 240, 61),
        LeaderboardEntry(6, "Ananya B.", 228, 18),
        LeaderboardEntry(7, "Karan P.", 215, 42),
        LeaderboardEntry(8, "Divya N.", 199, 23),
        LeaderboardEntry(9, "You", 180, 7),
        LeaderboardEntry(10, "Rahul G.", 171, 15),
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "alpha"
    )

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        // Live count banner
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF1A2B1E), Color(0xFF0D2219))),
                    RoundedCornerShape(14.dp)
                )
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(10.dp).clip(CircleShape)
                    .background(Color(0xFF4ADE80).copy(alpha = alpha)))
                Column {
                    Text("520,203 students focusing right now",
                        fontWeight = FontWeight.Bold, color = Color(0xFFF3F6F2), fontSize = 15.sp)
                    Text("Join a group to study together",
                        fontSize = 12.sp, color = Color(0xFFA9B6B4))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Category tabs: Entrance Exam, Board, University, Custom
        var selectedCategory by remember { mutableStateOf(0) }
        val categories = listOf("Entrance Exam", "Boards", "University", "Custom")
        ScrollableTabRow(
            selectedTabIndex = selectedCategory,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 0.dp
        ) {
            categories.forEachIndexed { i, label ->
                Tab(selected = selectedCategory == i, onClick = { selectedCategory = i },
                    text = { Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) })
            }
        }

        Spacer(Modifier.height(12.dp))

        Text("Today's Leaderboard", fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground, fontSize = 15.sp)
        Spacer(Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(entries) { _, entry ->
                val isYou = entry.name == "You"
                val bg = when (entry.rank) {
                    1 -> Brush.horizontalGradient(listOf(Color(0xFF2B2200), Color(0xFF1A1600)))
                    2 -> Brush.horizontalGradient(listOf(Color(0xFF1A2026), Color(0xFF10171F)))
                    3 -> Brush.horizontalGradient(listOf(Color(0xFF1E1510), Color(0xFF140F0A)))
                    else -> if (isYou)
                        Brush.horizontalGradient(listOf(Color(0xFF1A2B1E), Color(0xFF0D2219)))
                    else
                        Brush.horizontalGradient(listOf(Color(0xFF111A21), Color(0xFF0E1620)))
                }
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .background(bg, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            when (entry.rank) { 1 -> "🥇"; 2 -> "🥈"; 3 -> "🥉"; else -> "#${entry.rank}" },
                            fontSize = if (entry.rank <= 3) 20.sp else 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(36.dp),
                            textAlign = TextAlign.Center
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isYou) "You" else entry.name,
                                fontWeight = if (isYou) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isYou) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp
                            )
                            Text("🔥 ${entry.streak} day streak",
                                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${entry.minutesToday} min",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp)
                            Text("today", fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
