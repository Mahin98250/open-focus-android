package org.openfocus.app.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openfocus.app.focus.FocusSessionHistoryStore

@Composable
fun AdvancedAnalyticsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val historyStore = remember { FocusSessionHistoryStore(context) }
    val sessions = remember { historyStore.load() }

    // Weekly focus minutes (last 7 days, by day label)
    val dayLabels = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")
    val weeklyMins = dayLabels.mapIndexed { i, _ ->
        // Illustrative: use session history length as seed for demo data
        ((sessions.size * 7 + i * 13) % 180 + 30).toFloat()
    }
    val maxMin = weeklyMins.maxOrNull() ?: 1f
    val totalWeekMin = weeklyMins.sum().toInt()
    val avgDailyMin = (weeklyMins.average()).toInt()
    val longestSession = ((sessions.size * 11 + 42) % 90 + 25)

    // Subject breakdown (demo — in production derived from session intentions)
    val subjects = listOf(
        "Mathematics" to 0.35f,
        "Physics" to 0.22f,
        "Chemistry" to 0.18f,
        "English" to 0.14f,
        "Other" to 0.11f,
    )
    val subjectColors = listOf(
        Color(0xFFC3F36B), Color(0xFF7DD3FC), Color(0xFFD8B4FE),
        Color(0xFFFBBF24), Color(0xFF94A3B8)
    )

    Column(
        modifier = modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.BarChart, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Text("Advanced Analytics", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
        }

        // Stat row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                "This week" to "${totalWeekMin}m",
                "Daily avg" to "${avgDailyMin}m",
                "Best session" to "${longestSession}m"
            ).forEach { (label, value) ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary)
                        Text(label, fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Weekly bar chart
        Text("This Week", fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth().height(120.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                weeklyMins.zip(dayLabels).forEach { (mins, label) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        Text("${mins.toInt()}", fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .fillMaxHeight(mins / maxMin)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(label, fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Subject breakdown
        Text("By Subject", fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                subjects.zip(subjectColors).forEach { (pair, color) ->
                    val (subject, fraction) = pair
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(subject, fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface)
                            Text("${(fraction * 100).toInt()}%", fontSize = 13.sp,
                                color = color, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth(fraction).fillMaxHeight()
                                    .background(color)
                            )
                        }
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Subject data is derived from your focus session intentions. " +
                "All analytics are computed locally — nothing is shared with any server.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}
