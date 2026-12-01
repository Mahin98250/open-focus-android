package org.openfocus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openfocus.app.ui.AppPreferencesStore
import org.openfocus.app.ui.AppTheme
import org.openfocus.app.ui.ProStore

data class ThemeCard(
    val theme: AppTheme,
    val gradient: List<Color>,
    val accentColor: Color,
    val description: String
)

val themeCards = listOf(
    ThemeCard(AppTheme.AURORA_GREEN,
        listOf(Color(0xFF080D12), Color(0xFF0A1A14)), Color(0xFFC3F36B),
        "Deep green aurora — the classic Regain look"),
    ThemeCard(AppTheme.OCEAN_BLUE,
        listOf(Color(0xFF07101A), Color(0xFF0E1D2E)), Color(0xFF7DD3FC),
        "Deep ocean blue for calm night sessions"),
    ThemeCard(AppTheme.PURPLE_DUSK,
        listOf(Color(0xFF0C0710), Color(0xFF160D22)), Color(0xFFD8B4FE),
        "Rich purple dusk for creative flow"),
    ThemeCard(AppTheme.SUNSET_WARM,
        listOf(Color(0xFF110A02), Color(0xFF1C1004)), Color(0xFFFBBF24),
        "Warm amber sunset for energised study"),
    ThemeCard(AppTheme.LIGHT,
        listOf(Color(0xFFF6FAF6), Color(0xFFE8F5E9)), Color(0xFF2E7D32),
        "Clean light mode for daytime use"),
)

@Composable
fun ThemePickerScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { AppPreferencesStore(context) }
    val proStore = remember { ProStore(context) }
    var selectedTheme by remember { mutableStateOf(
        try { AppTheme.valueOf(store.theme().uppercase()) }
        catch (e: Exception) { AppTheme.AURORA_GREEN }
    ) }
    var showPaywall by remember { mutableStateOf(false) }

    if (showPaywall) {
        ProPaywallScreen(
            featureName = "Premium themes",
            onUnlocked = { showPaywall = false },
            onDismiss = { showPaywall = false }
        )
        return
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Palette, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Text("Choose Theme", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(4.dp))
        Text("Pro themes unlock richer colour palettes across the whole app.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(themeCards) { card ->
                val isSelected = selectedTheme == card.theme
                val isPro = card.theme.isPro
                val hasAccess = !isPro || proStore.isPro()

                Box(
                    modifier = Modifier
                        .aspectRatio(0.85f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(card.gradient))
                        .then(
                            if (isSelected) Modifier.border(
                                2.dp, card.accentColor, RoundedCornerShape(16.dp)) else Modifier
                        )
                        .clickable {
                            if (hasAccess) {
                                selectedTheme = card.theme
                                store.setTheme(card.theme.name.lowercase())
                            } else {
                                showPaywall = true
                            }
                        }
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            if (isSelected) {
                                Box(
                                    Modifier.size(22.dp).clip(RoundedCornerShape(50))
                                        .background(card.accentColor),
                                    contentAlignment = Alignment.Center
                                ) { Text("✓", color = Color(0xFF0A0A0A), fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold) }
                            } else { Spacer(Modifier.size(22.dp)) }
                            if (isPro && !proStore.isPro()) {
                                Icon(Icons.Outlined.Lock, contentDescription = "Pro",
                                    tint = card.accentColor.copy(alpha = 0.8f),
                                    modifier = Modifier.size(18.dp))
                            }
                        }
                        Column {
                            Box(Modifier.size(32.dp).clip(RoundedCornerShape(10.dp))
                                .background(card.accentColor))
                            Spacer(Modifier.height(8.dp))
                            Text(card.theme.displayName, fontWeight = FontWeight.SemiBold,
                                color = card.accentColor, fontSize = 14.sp)
                            Text(card.description, fontSize = 10.sp,
                                color = card.accentColor.copy(alpha = 0.6f), lineHeight = 14.sp)
                            if (isPro) {
                                Spacer(Modifier.height(4.dp))
                                Text("PRO", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
                                    color = card.accentColor,
                                    letterSpacing = 1.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
