package org.openfocus.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openfocus.app.ui.AppPreferencesStore

@Composable
fun ThemeMotionPrefsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { AppPreferencesStore(context) }

    var selectedTheme by remember { mutableStateOf(store.theme()) }
    var reducedMotion by remember { mutableStateOf(store.reducedMotion()) }
    var dailyGoal by remember { mutableStateOf(store.dailyGoalMinutes().toFloat()) }

    val themes = listOf("system" to "Follow system", "dark" to "Dark", "light" to "Light")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Appearance & Accessibility", fontSize = 22.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground)

        // Theme selector
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Theme", fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(10.dp))
                themes.forEach { (value, label) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedTheme == value,
                            onClick = {
                                selectedTheme = value
                                store.setTheme(value)
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(label, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Reduced motion toggle
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reduce Motion", fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text("Minimise animations and transitions",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = reducedMotion,
                    onCheckedChange = {
                        reducedMotion = it
                        store.setReducedMotion(it)
                    }
                )
            }
        }

        // Daily study goal slider
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()) {
                    Text("Daily Study Goal", fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text("${dailyGoal.toInt()} min",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold)
                }
                Slider(
                    value = dailyGoal,
                    onValueChange = { dailyGoal = it },
                    onValueChangeFinished = { store.setDailyGoalMinutes(dailyGoal.toInt()) },
                    valueRange = 15f..480f,
                    steps = 30,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("15 min", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("8 hrs", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Text(
            "Theme changes apply on next app launch. Reduced motion respects system-level " +
            "accessibility settings where Android provides them.",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 17.sp
        )
    }
}
