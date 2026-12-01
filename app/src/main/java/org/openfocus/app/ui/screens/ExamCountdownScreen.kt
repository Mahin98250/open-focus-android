package org.openfocus.app.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class ExamEntry(val name: String, val dateIso: String) {
    fun daysLeft(): Long {
        val today = LocalDate.now()
        val examDate = LocalDate.parse(dateIso)
        return ChronoUnit.DAYS.between(today, examDate).coerceAtLeast(0)
    }
}

@Composable
fun ExamCountdownScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("exam_countdowns", Context.MODE_PRIVATE) }
    var exams by remember {
        mutableStateOf(
            (prefs.getString("list", "") ?: "")
                .split("|").filter { it.contains(":") }
                .map { it.split(":").let { p -> ExamEntry(p[0], p[1]) } }
        )
    }
    var showAdd by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newDate by remember { mutableStateOf(LocalDate.now().plusDays(30).toString()) }

    fun save(list: List<ExamEntry>) {
        prefs.edit().putString("list", list.joinToString("|") { "${it.name}:${it.dateIso}" }).apply()
        exams = list
    }

    // Preset exams (Regain shows JEE, NEET, Boards, UPSC, CA, CAT, GATE)
    val presets = listOf("JEE","NEET","Class 12 Boards","UPSC","CA Final","CAT","GATE")

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.EmojiEvents, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Text("Exam Countdown", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(4.dp))
        Text("Track days left to your most important exams.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(16.dp))

        // Quick presets
        Text("Quick Add", fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            presets.take(4).forEach { p ->
                FilterChip(
                    selected = exams.any { it.name == p },
                    onClick = {
                        if (exams.none { it.name == p }) {
                            save(exams + ExamEntry(p, LocalDate.now().plusDays(90).toString()))
                        }
                    },
                    label = { Text(p, fontSize = 11.sp) }
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            presets.drop(4).forEach { p ->
                FilterChip(
                    selected = exams.any { it.name == p },
                    onClick = {
                        if (exams.none { it.name == p }) {
                            save(exams + ExamEntry(p, LocalDate.now().plusDays(90).toString()))
                        }
                    },
                    label = { Text(p, fontSize = 11.sp) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("Your Exams", fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground)
            IconButton(onClick = { showAdd = true }) {
                Icon(Icons.Outlined.Add, contentDescription = "Add exam",
                    tint = MaterialTheme.colorScheme.primary)
            }
        }

        if (exams.isEmpty()) {
            Spacer(Modifier.height(24.dp))
            Text("No exams added yet. Use quick-add or tap + to add a custom exam.",
                fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(exams) { exam ->
                    val days = exam.daysLeft()
                    val gradientColors = when {
                        days <= 7 -> listOf(Color(0xFF3B1A1A), Color(0xFF2A1010))
                        days <= 30 -> listOf(Color(0xFF2B2200), Color(0xFF1A1500))
                        else -> listOf(Color(0xFF1A2A1E), Color(0xFF111A14))
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .background(Brush.horizontalGradient(gradientColors), RoundedCornerShape(14.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(exam.name, fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
                                Text(exam.dateIso, fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$days", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary)
                                    Text("days left", fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { save(exams.filter { it != exam }) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Remove",
                                        tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Exam") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = newName, onValueChange = { newName = it },
                        label = { Text("Exam name") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newDate, onValueChange = { newDate = it },
                        label = { Text("Date (YYYY-MM-DD)") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank()) {
                        save(exams + ExamEntry(newName, newDate))
                    }
                    showAdd = false; newName = ""
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
