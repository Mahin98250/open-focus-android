package org.openfocus.app.ui.screens

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.openfocus.app.blocking.DailyAppLimitStore
import org.openfocus.app.blocking.ScreenTimeline

private data class TimeReport(val timeline: ScreenTimeline, val apps: List<Pair<String, Long>>)

private fun readReport(context: Context, yesterday: Boolean): TimeReport {
    val zone = ZoneId.systemDefault()
    val date = LocalDate.now(zone).minusDays(if (yesterday) 1L else 0L)
    val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
    val end = minOf(System.currentTimeMillis(), date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli())
    val manager = checkNotNull(context.getSystemService(UsageStatsManager::class.java))
    val timeline = ScreenTimeline(start)
    if (Build.VERSION.SDK_INT >= 28) {
        val events = checkNotNull(manager.queryEvents(start - 86400000L, end))
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            if (!events.getNextEvent(event)) break
            when (event.eventType) {
                UsageEvents.Event.SCREEN_INTERACTIVE -> timeline.advance(event.timeStamp, interactive = true)
                UsageEvents.Event.SCREEN_NON_INTERACTIVE -> timeline.advance(event.timeStamp, interactive = false)
                UsageEvents.Event.KEYGUARD_SHOWN -> timeline.advance(event.timeStamp, keyguard = true)
                UsageEvents.Event.KEYGUARD_HIDDEN -> timeline.advance(event.timeStamp, keyguard = false)
                26 -> /* DEVICE_SHUTDOWN on API 29+ */ timeline.advance(event.timeStamp, interactive = false)
            }
        }
        timeline.advance(end)
    }
    val pm = context.packageManager
    val apps = manager.queryAndAggregateUsageStats(start, end).values
        .filter { it.totalTimeInForeground > 0L }
        .sortedByDescending { it.totalTimeInForeground }.take(30).map { stat ->
            val label = runCatching { pm.getApplicationLabel(pm.getApplicationInfo(stat.packageName, 0)).toString() }
                .getOrDefault(stat.packageName)
            label to stat.totalTimeInForeground
        }
    return TimeReport(timeline, apps)
}

private fun timeLabel(ms: Long): String = when {
    ms == 0L -> "0 min"
    ms < 60000L -> "<1 min"
    else -> "${ms / 3600000} h ${ms / 60000 % 60} min"
}

@Composable
fun DeviceTimeScreen(modifier: Modifier = Modifier, back: () -> Unit) {
    val context = LocalContext.current
    val access = remember(context) { DailyAppLimitStore(context) }
    var visible by remember { mutableStateOf(false) }
    var allowed by remember { mutableStateOf(false) }
    var yesterday by remember { mutableStateOf(false) }
    var report by remember { mutableStateOf<TimeReport?>(null) }
    var failed by remember { mutableStateOf(false) }
    BackHandler { back() }
    LifecycleResumeEffect(Unit) {
        visible = true
        onPauseOrDispose { visible = false }
    }
    LaunchedEffect(visible, yesterday) {
        report = null
        failed = false
        if (!visible) return@LaunchedEffect
        while (true) {
            allowed = access.hasUsageAccess()
            if (!allowed) break
            report = withContext(Dispatchers.IO) { runCatching { readReport(context, yesterday) }.getOrNull() }
            failed = report == null
            delay(30000L)
        }
    }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TextButton(onClick = back) { Text("← Home") }
        Text("Phone screen time", style = MaterialTheme.typography.headlineMedium)
        Text("Android usage events and foreground app estimates stay on this phone.")
        OutlinedButton(onClick = {
            runCatching { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
                .onFailure { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
        }) { Text(if (allowed) "Review usage access" else "Grant usage access") }
        if (!allowed) {
            Text("Choose Open Focus in Android settings, allow usage access and return here.")
            return@Column
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(!yesterday, { yesterday = false }, { Text("Today") })
            FilterChip(yesterday, { yesterday = true }, { Text("Yesterday") })
        }
        val result = report
        if (result == null) {
            Text(if (failed) "Android usage data is unavailable. Retrying shortly." else "Reading usage…")
            return@Column
        }
        if (Build.VERSION.SDK_INT >= 28) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text("Unlocked screen time · estimate")
                    Text(timeLabel(result.timeline.unlockedMillis), style = MaterialTheme.typography.headlineLarge)
                    Text("${result.timeline.unlocks} observed unlocks")
                }
            }
        } else Text("Unlocked screen events require Android 9 or newer.")
        Text("App foreground time", style = MaterialTheme.typography.titleLarge)
        Text("Android rounds usage into reporting periods. App totals may overlap or include time outside the selected day.")
        if (result.apps.isEmpty()) Text("No app usage reported for this period.")
        result.apps.forEach { (name, duration) ->
            Row(Modifier.fillMaxWidth()) {
                Text(name, Modifier.weight(1f))
                Text(timeLabel(duration))
            }
        }
    }
}
