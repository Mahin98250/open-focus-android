package org.openfocus.app.ui.screens

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openfocus.app.blocking.AppBlockStore
import org.openfocus.app.focus.FocusTimerStore
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class WelcomePage(
    val eyebrow: String,
    val title: String,
    val body: String,
    val symbol: String,
    val action: String
)

private data class ScannedApp(
    val packageName: String,
    val label: String,
    val suggested: Boolean
)

private val welcomePages = listOf(
    WelcomePage("MEET PIP", "What will you do with a little more time?", "I’ll keep you company through one study session at a time.", "", "Get started"),
    WelcomePage("YOUR FOCUS ROOM", "Give one task your full attention.", "Choose a timer, put on gentle rain and watch the sky change as you study.", "", "Continue"),
    WelcomePage("YOUR PAUSE LIST", "Make scrolling a choice.", "Pick the apps you want to pause. Open Focus checks their names on this phone. You decide which permissions to allow later.", "", "Choose apps")
)

private val suggestedPackages = setOf(
    "com.instagram.android",
    "com.snapchat.android",
    "com.google.android.youtube",
    "com.zhiliaoapp.musically",
    "com.facebook.katana",
    "com.twitter.android",
    "com.reddit.frontpage",
    "com.pinterest",
    "com.discord",
    "com.facebook.orca",
    "com.netflix.mediaclient",
    "com.amazon.avod.thirdpartyclient",
    "com.google.android.apps.youtube.music"
)

private val distractionWords = listOf(
    "instagram", "snapchat", "youtube", "tiktok", "facebook", "threads",
    "reddit", "pinterest", "discord", "netflix", "prime video", "hotstar",
    "shorts", "games", "gaming", "twitch", "spotify"
)

@Composable
fun OnboardingScreen(replay: Boolean = false, onComplete: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val appBlockStore = remember(context) { AppBlockStore(context) }
    val preferences = remember(context) { context.getSharedPreferences("app_onboarding", Context.MODE_PRIVATE) }

    var page by rememberSaveable { mutableIntStateOf(0) }
    var studyHours by rememberSaveable { mutableFloatStateOf(4f) }
    var focusMinutes by rememberSaveable { mutableIntStateOf(25) }
    var currentScreenTime by rememberSaveable { mutableIntStateOf(5) }
    var selectedApps by rememberSaveable { mutableStateOf<Set<String>>(emptySet()) }
    var focusPriorities by rememberSaveable { mutableStateOf(setOf("Study & exams")) }
    var scanComplete by rememberSaveable { mutableStateOf(false) }

    var scannedApps by remember(context) { mutableStateOf<List<ScannedApp>>(emptyList()) }
    var isScanningApps by remember(context) { mutableStateOf(true) }
    val scroll = rememberScrollState()
    var exam by rememberSaveable { mutableStateOf(preferences.getString("study_target","").orEmpty()) }
    var cues by rememberSaveable { mutableStateOf(preferences.getBoolean("chimes",true)) }
    var query by rememberSaveable { mutableStateOf("") }
    androidx.activity.compose.BackHandler(enabled=page>0) { page-- }
    LaunchedEffect(page) { scroll.scrollTo(0) }
    LaunchedEffect(page == 3) {
        if(page!=3) return@LaunchedEffect
        isScanningApps = true
        scannedApps = withContext(Dispatchers.IO) {
            runCatching {
                val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                @Suppress("DEPRECATION")
                context.packageManager.queryIntentActivities(launchIntent, 0)
                    .mapNotNull { result ->
                        val packageName = result.activityInfo?.packageName ?: return@mapNotNull null
                        if (packageName == context.packageName) return@mapNotNull null
                        val label = result.loadLabel(context.packageManager).toString()
                        val normalized = (label + " " + packageName).lowercase(Locale.ROOT)
                        val suggested = packageName in suggestedPackages ||
                            distractionWords.any { word -> normalized.contains(word) }
                        ScannedApp(packageName, label, suggested)
                    }
                    .distinctBy { it.packageName }
                    .sortedWith(compareByDescending<ScannedApp> { it.suggested }.thenBy { it.label.lowercase(Locale.ROOT) })
            }.getOrDefault(emptyList())
        }
        isScanningApps = false
    }

    val suggested = scannedApps.filter { it.suggested }
    val visibleApps = scannedApps.filter { it.label.contains(query.trim(),ignoreCase=true) }.take(12)
    val progress = (page + 1).toFloat() / 8f
    fun finishSetup() {
        appBlockStore.replaceBlockedPackages(selectedApps)
        preferences.edit()
            .putBoolean("completed", true)
            .putString("study_target",exam.trim())
            .putFloat("daily_study_goal_hours", studyHours)
            .putInt("preferred_focus_minutes", focusMinutes)
            .putInt("reported_daily_screen_hours", currentScreenTime)
            .putStringSet("focus_priorities", focusPriorities)
            .putBoolean("distraction_scan_completed", scanComplete)
            .apply()
        FocusTimerStore(context).reset(focusMinutes * 60_000L)
        onComplete()
    }

    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding()
                .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.background)))
                .verticalScroll(scroll)
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(17.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("◉", color = MaterialTheme.colorScheme.primary, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text("Open Focus", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.8).sp, style = MaterialTheme.typography.titleLarge)
                    }
                    TextButton(onClick={
                        cues=!cues
                        preferences.edit().putBoolean("chimes",cues).apply()
                        if(cues) chime(context)
                    }) { Text(if(cues) "Sound on" else "Muted") }
                }
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if(replay) "INTRODUCTION" else "YOUR SETUP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${page + 1} OF ${if(replay) 3 else 8}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(
                        Modifier.fillMaxWidth().height(6.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    ) {
                        Box(
                            Modifier.fillMaxWidth(progress).height(5.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                                    ),
                                    CircleShape
                                )
                        )
                    }
                }

                AnimatedContent(
                    targetState = page,
                    transitionSpec = {
                        val dir=if(targetState>initialState) 1 else -1
                        (fadeIn()+slideInHorizontally { dir*it/6 }) togetherWith
                            (fadeOut()+slideOutHorizontally { -dir*it/6 })
                    },
                    label = "onboarding-step"
                ) { currentPage ->
                    when (currentPage) {
                        0,1,2 -> {
                            val intro=welcomePages[currentPage]
                            Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,
                                verticalArrangement=Arrangement.spacedBy(14.dp)) {
                                NightLake(Modifier.fillMaxWidth().height(238.dp).clip(RoundedCornerShape(32.dp)),currentPage)
                                Text(intro.eyebrow, color=MaterialTheme.colorScheme.primary,
                                    style=MaterialTheme.typography.labelSmall,letterSpacing=1.6.sp)
                                Text(intro.title,fontSize=31.sp,lineHeight=35.sp,letterSpacing=(-1).sp,
                                    fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
                                Text(intro.body,color=MaterialTheme.colorScheme.onSurfaceVariant,textAlign=TextAlign.Center)
                            }
                        }
                        3 -> {
                            Column(Modifier.fillMaxWidth().padding(top = 22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("YOUR PHONE, UNDER YOUR CONTROL", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.4.sp)
                                Text("Let's find your distractions.", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    "Select whole apps to pause during focus sessions. You can change this list later.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text("✦  DISTRACTION SCAN", color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            when {
                                                isScanningApps -> "Checking installed apps in the background…"
                                                scannedApps.isEmpty() -> "No launchable apps were found on this device."
                                                else -> "${scannedApps.size} apps found · ${suggested.size} suggestions"
                                            },
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text("This scan reads app names and package identifiers only. It does not inspect messages, screen content or browsing activity.", color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                if (suggested.isNotEmpty()) {
                                    Text("SUGGESTED DISTRACTIONS", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(onClick = { selectedApps = suggested.map { it.packageName }.toSet() }) {
                                            Text("Select suggestions")
                                        }
                                        TextButton(onClick = { selectedApps = emptySet() }) {
                                            Text("Clear selection")
                                        }
                                    }
                                }
                                androidx.compose.material3.OutlinedTextField(query,{query=it},modifier=Modifier.fillMaxWidth(),
                                    label={Text("Find an app")},singleLine=true)
                                visibleApps.forEach { app ->
                                    val checked = app.packageName in selectedApps
                                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                        Row(
                                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            InstalledAppIcon(app.packageName, app.label)
                                            Checkbox(
                                                checked = checked,
                                                onCheckedChange = { selected ->
                                                    selectedApps = if (selected) selectedApps + app.packageName else selectedApps - app.packageName
                                                }
                                            )
                                            Column(Modifier.weight(1f).padding(start = 5.dp)) {
                                                Text(app.label, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    if (app.suggested) "Suggested for your pause list" else "Installed app",
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                            if (app.suggested) {
                                                Text("✦", color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                                if (visibleApps.size == 12) {
                                    Text("Search by name to see more apps.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                }
                                if (suggested.isEmpty()) {
                                    Text("No familiar social or entertainment apps were recognised. You can select apps later from Apps.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        4 -> {
                            Column(Modifier.fillMaxWidth().padding(top = 22.dp), verticalArrangement = Arrangement.spacedBy(19.dp)) {
                                Text("LET'S SET A REALISTIC GOAL", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
                                Text("How much would you like to study each day?", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                                androidx.compose.material3.OutlinedTextField(exam,{exam=it.take(45)},modifier=Modifier.fillMaxWidth(),
                                    label={Text("Exam or goal (optional)")},placeholder={Text("Class 10 boards · 2027")},singleLine=true)
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("YOUR DAILY STUDY GOAL", color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelSmall)
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(String.format(Locale.ROOT, "%.1f", studyHours), fontSize = 54.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                            Spacer(Modifier.width(8.dp))
                                            Text("hours / day", modifier = Modifier.padding(bottom = 10.dp), color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        }
                                        Slider(
                                            value = studyHours,
                                            onValueChange = { studyHours = it },
                                            valueRange = 1f..12f,
                                            steps = 21
                                        )
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("1 hour", color = MaterialTheme.colorScheme.onPrimaryContainer)
                                            Text("12 hours", color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        }
                                    }
                                }
                                Text("We'll use this goal to shape your daily progress, not to judge you.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        5 -> {
                            Column(Modifier.fillMaxWidth().padding(top = 22.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
                                Text("YOUR CURRENT ROUTINE", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
                                Text("Roughly how much time do you spend on your phone each day?", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                                Text("An estimate is perfectly fine. This helps us show a useful starting point.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                listOf(2, 4, 5, 7, 9).forEach { hours ->
                                    val label = when (hours) {
                                        2 -> "Under 3 hours"
                                        4 -> "3–4 hours"
                                        5 -> "4–6 hours"
                                        7 -> "6–8 hours"
                                        else -> "More than 8 hours"
                                    }
                                    FilterChip(
                                        selected = currentScreenTime == hours,
                                        onClick = { currentScreenTime = hours },
                                        label = { Text(label) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                Text("What focus session feels comfortable?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(25, 45, 60).forEach { minutes ->
                                        FilterChip(
                                            selected = focusMinutes == minutes,
                                            onClick = { focusMinutes = minutes },
                                            label = { Text("$minutes min") }
                                        )
                                    }
                                }
                            }
                        }
                        6 -> {
                            val choices = listOf("Study & exams", "Less scrolling", "Better sleep", "Healthier routine", "More time for hobbies")
                            Column(Modifier.fillMaxWidth().padding(top = 22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("WHAT MATTERS MOST TO YOU?", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.4.sp)
                                Text("What would you most like to improve?", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                                Text("Choose as many as you like. We'll use these to shape your focus space.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                choices.forEach { choice ->
                                    FilterChip(
                                        selected = choice in focusPriorities,
                                        onClick = { focusPriorities = if (choice in focusPriorities) focusPriorities - choice else focusPriorities + choice },
                                        label = { Text(choice) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                        else -> {
                            Column(
                                Modifier.fillMaxWidth().padding(top = 30.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                NightLake(Modifier.fillMaxWidth().height(166.dp).clip(RoundedCornerShape(28.dp)),1)
                                Text("YOUR FOCUS PLAN IS READY", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
                                Text("Ready for your first session?", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                Text(
                                    "Your starting plan is ready. You can change every choice later.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                    Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        if(exam.isNotBlank()) Text(exam.trim(),fontWeight=FontWeight.Bold)
                                        SummaryLine("Daily study goal", String.format(Locale.ROOT, "%.1f hours", studyHours))
                                        SummaryLine("Focus session", "$focusMinutes minutes")
                                        SummaryLine("Daily phone use (estimate)", "$currentScreenTime hours")
                                        SummaryLine("Apps on pause list", selectedApps.size.toString())
                                        SummaryLine("Main priorities", focusPriorities.size.toString() + " selected")
                                    }
                                }
                                Text("Your choices are stored on this device. App blocking needs your explicit permission; it is never switched on silently.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }

            Column(Modifier.fillMaxWidth().padding(top = 22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = page != 3 || !isScanningApps,
                    onClick = {
                        if(page<3 || page==7) chime(context)
                        if (page == 3) scanComplete = true
                        if(replay && page==2) onComplete() else if (page == 7) finishSetup() else page += 1
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Text(
                        when (page) {
                            in 0..2 -> if(replay && page==2) "Back to home" else welcomePages[page].action
                            3 -> "Continue with selected apps"
                            4 -> "Set my goals"
                            5 -> "Continue"
                            6 -> "Create my focus plan"
                            else -> "Enter my focus space"
                        },
                        Modifier.padding(vertical = 5.dp)
                    )
                }
                if (page in 3..6) {
                    TextButton(
                        onClick = {
                            if (page == 3) { scanComplete = false; selectedApps=emptySet() }
                            page += 1
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (page == 3) "I'll choose apps later" else "Skip this question") }
                }
                if (page > 0) {
                    TextButton(onClick = { page -= 1 }, modifier = Modifier.fillMaxWidth()) { Text("Back") }
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(value, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun InstalledAppIcon(packageName: String, label: String) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var icon by remember(context, packageName) {
        mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null)
    }
    LaunchedEffect(context, packageName) {
        icon = withContext(Dispatchers.IO) {
            runCatching {
                val drawable = context.packageManager.getApplicationIcon(packageName)
                val bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bitmap.asImageBitmap()
            }.getOrNull()
        }
    }
    val loadedIcon = icon
    if (loadedIcon != null) {
        Image(
            bitmap = loadedIcon,
            contentDescription = "$label app icon",
            modifier = Modifier.size(42.dp).padding(end = 8.dp),
            contentScale = ContentScale.Fit
        )
    } else {
        Text(label.take(1).uppercase(), modifier = Modifier.padding(horizontal = 12.dp), fontWeight = FontWeight.Bold)
    }
}

