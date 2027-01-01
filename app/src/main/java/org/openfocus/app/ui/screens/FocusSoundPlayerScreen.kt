package org.openfocus.app.ui.screens

import android.content.Context
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openfocus.app.focus.FocusSoundStore
import org.openfocus.app.focus.FocusSound

data class SoundOption(val key: FocusSound, val label: String, val emoji: String, val description: String, val isPro: Boolean = false)

val FOCUS_SOUNDS = listOf(
    SoundOption(FocusSound.NONE,     "None",        "🔇", "Silent focus"),
    SoundOption(FocusSound.RAIN,     "Rain",        "🌧️", "Gentle rainfall"),
    SoundOption(FocusSound.LOFI,     "Lo-fi",       "🎵", "Chill beats"),
    SoundOption(FocusSound.WHITE_NOISE,"White Noise","〰️", "Steady static"),
    SoundOption(FocusSound.NATURE,   "Nature",      "🌿", "Birds & leaves"),
    SoundOption(FocusSound.SPACE,    "Space",       "🌌", "Cosmic ambience"),
    SoundOption(FocusSound.BINAURAL, "Binaural",    "🧠", "Focus frequencies"),
    SoundOption(FocusSound.CAFE,     "Café",        "☕", "Coffee shop hum"),
)

@Composable
fun FocusSoundPlayerScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { FocusSoundStore(context) }
    val proStore = remember { org.openfocus.app.ui.ProStore(context) }
    var selected by remember { mutableStateOf(store.load()) }
    var showPaywall by remember { mutableStateOf(false) }

    if (showPaywall) {
        ProPaywallScreen(
            featureName = "Pro focus sounds",
            onUnlocked = { showPaywall = false },
            onDismiss = { showPaywall = false }
        )
        return
    }

    // Waveform animation (only when a sound is selected)
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val bars = (1..7).map { i ->
        infiniteTransition.animateFloat(
            initialValue = 0.2f, targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(400 + i * 80, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ), label = "bar$i"
        ).value
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.MusicNote, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Text("Focus Sounds", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(4.dp))
        Text("Save your sound preference. Audio playback is not available in this build.",
            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        // Waveform visualiser (shown when a sound is active)
        if (selected != FocusSound.NONE) {
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(48.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                bars.forEach { h ->
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .fillMaxHeight(h)
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Selected: ${FOCUS_SOUNDS.find { it.key == selected }?.label ?: selected}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(FOCUS_SOUNDS) { sound ->
                val isSelected = selected == sound.key
                val hasAccess = !sound.isPro || proStore.isPro()
                Box(
                    modifier = Modifier
                        .aspectRatio(1.1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                        )
                        .then(if (isSelected) Modifier.border(
                            2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                        else Modifier)
                        .clickable {
                            if (hasAccess) {
                                selected = sound.key
                                store.save(sound.key)
                            } else {
                                showPaywall = true
                            }
                        }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(sound.emoji, fontSize = 32.sp)
                        Text(sound.label, fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface)
                        Text(sound.description, fontSize = 10.sp, textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 13.sp)
                        if (sound.isPro && !proStore.isPro()) {
                            Text("PRO", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary, letterSpacing = 1.sp)
                        }
                    }
                }
            }
        }
    }
}
