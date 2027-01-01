package org.openfocus.app.ui

import androidx.compose.animation.togetherWith
import android.content.Context
import androidx.compose.foundation.layout.statusBarsPadding
import org.openfocus.app.ui.screens.NightLake
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openfocus.app.ui.screens.AdvancedAnalyticsScreen
import org.openfocus.app.ui.screens.AppGardenScreen
import org.openfocus.app.ui.screens.ExamCountdownScreen
import org.openfocus.app.ui.screens.FocusGroupsLeaderboardScreen
import org.openfocus.app.ui.screens.FocusRoomScreen
import org.openfocus.app.ui.screens.FocusSoundPlayerScreen
import org.openfocus.app.ui.screens.FocusTogetherScreen
import org.openfocus.app.ui.screens.GrowthScreen
import org.openfocus.app.ui.screens.InsightsScreen
import org.openfocus.app.ui.screens.OnboardingScreen
import org.openfocus.app.ui.screens.OverviewScreen
import org.openfocus.app.ui.screens.PermissionSetupScreen
import org.openfocus.app.ui.screens.PlannerScreen
import org.openfocus.app.ui.screens.DeviceTimeScreen
import org.openfocus.app.ui.screens.ReelsShortsBlockScreen
import org.openfocus.app.ui.screens.ScheduleScreen
import org.openfocus.app.ui.screens.SettingsScreen
import org.openfocus.app.ui.screens.ThemeMotionPrefsScreen
import org.openfocus.app.ui.screens.ThemePickerScreen
import org.openfocus.app.ui.screens.WebsiteFilterScreen

private data class MainDestination(val route: String, val label: String, val icon: ImageVector)

private val mainDestinations = listOf(
    MainDestination("home", "Home", Icons.Outlined.Home),
    MainDestination("focus", "Focus", Icons.Outlined.Timer),
    MainDestination("apps", "Block", Icons.Outlined.Apps),
    MainDestination("insights", "Insights", Icons.Outlined.Insights),
    MainDestination("planner", "Plan", Icons.Outlined.CalendarMonth)
)

@Composable
fun FocusGardenApp() {
    val context = LocalContext.current
    val preferences = context.getSharedPreferences("app_onboarding", Context.MODE_PRIVATE)
    val appPrefs = remember { AppPreferencesStore(context) }
    var onboarded by rememberSaveable { mutableStateOf(preferences.getBoolean("completed", false)) }
    var currentRoute by rememberSaveable { mutableStateOf("home") }

    androidx.activity.compose.BackHandler(enabled = onboarded && currentRoute !in listOf("home", "permissions")) {
        currentRoute = "home"
    }
    // Resolve active theme
    val activeTheme = try {
        AppTheme.valueOf(appPrefs.theme().uppercase())
    } catch (e: Exception) { AppTheme.AURORA_GREEN }

    FocusGardenTheme(theme = activeTheme) {
        if (!onboarded) {
            OnboardingScreen {
                preferences.edit().putBoolean("completed", true).apply()
                onboarded = true
                currentRoute = "permissions"
            }
            return@FocusGardenTheme
        }

        if(currentRoute=="intro") {
            OnboardingScreen(replay=true) { currentRoute="home" }
            return@FocusGardenTheme
        }
        if (currentRoute == "permissions") {
            PermissionSetupScreen {
                preferences.edit().putBoolean("permissions_setup_seen", true).apply()
                currentRoute = "home"
            }
            return@FocusGardenTheme
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Surface(color = MaterialTheme.colorScheme.background, tonalElevation = 0.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 18.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            androidx.compose.foundation.Image(
                                painter=androidx.compose.ui.res.painterResource(org.openfocus.app.R.drawable.pip),
                                contentDescription=null,modifier=Modifier.size(40.dp).clip(RoundedCornerShape(15.dp)))
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text("Open Focus",
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.6).sp,
                                    style = MaterialTheme.typography.titleLarge)
                                Text("STUDY  /  REST  /  REPEAT",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 8.sp, letterSpacing = 1.15.sp,
                                    fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { currentRoute = "leaderboard" }) {
                                Icon(Icons.Outlined.Groups, contentDescription = "Leaderboard",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { currentRoute = "settings" }) {
                                Icon(Icons.Outlined.Settings, contentDescription = "Settings",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 10.dp) {
                    mainDestinations.forEach { destination ->
                        val selected = currentRoute == destination.route ||
                            (destination.route == "apps" && currentRoute in listOf("schedules","reels","website_filter")) ||
                            (destination.route == "insights" && currentRoute in listOf("growth","analytics","device_time"))
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentRoute = destination.route },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = {
                                Text(destination.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp)
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            androidx.compose.animation.AnimatedContent(targetState=currentRoute,
                transitionSpec={ androidx.compose.animation.fadeIn() togetherWith androidx.compose.animation.fadeOut() },
                label="destination") { route ->
            when (route) {
                "home"             -> OverviewScreen(Modifier.padding(innerPadding)) { currentRoute = it }
                "focus"            -> FocusRoomScreen(Modifier.padding(innerPadding))
                "apps"             -> AppGardenScreen(Modifier.padding(innerPadding)) { currentRoute = "schedules" }
                "planner"          -> PlannerScreen(Modifier.padding(innerPadding))
                "schedules"        -> ScheduleScreen(Modifier.padding(innerPadding)) { currentRoute = "apps" }
                "reels"            -> AppGardenScreen(Modifier.padding(innerPadding)) { currentRoute = "schedules" }
                "website_filter"   -> WebsiteFilterScreen(Modifier.padding(innerPadding))
                "insights"         -> InsightsScreen(Modifier.padding(innerPadding)) { currentRoute = "home" }
                "growth"           -> GrowthScreen(Modifier.padding(innerPadding)) { currentRoute = "home" }
                "analytics"        -> AdvancedAnalyticsScreen(Modifier.padding(innerPadding))
                "leaderboard"      -> FocusGroupsLeaderboardScreen(Modifier.padding(innerPadding))
                "groups"           -> FocusTogetherScreen(Modifier.padding(innerPadding)) { intention ->
                    context.getSharedPreferences("focus_ui_settings", Context.MODE_PRIVATE)
                        .edit().putString("next_focus_intention", intention).apply()
                    currentRoute = "focus"
                }
                "exam_countdown"   -> ExamCountdownScreen(Modifier.padding(innerPadding))
                "focus_sounds"     -> FocusSoundPlayerScreen(Modifier.padding(innerPadding))
                "theme_picker"     -> ThemePickerScreen(Modifier.padding(innerPadding))
                "settings"         -> SettingsScreen(Modifier.padding(innerPadding))
                "appearance"       -> ThemeMotionPrefsScreen(Modifier.padding(innerPadding))
                "device_time" -> DeviceTimeScreen(Modifier.padding(innerPadding)) { currentRoute = "home" }
                else               -> OverviewScreen(Modifier.padding(innerPadding)) { currentRoute = it }
            }
            }
        }
    }
}

