package org.openfocus.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Full-screen overlay shown when the user attempts to quit during a strict-mode session.
 * Matches Regain's mascot-and-lock UI.
 */
@Composable
fun StrictModeGuardScreen(
    remainingSeconds: Int,
    onForceQuit: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeString = "%02d:%02d".format(minutes, seconds)

    // Shake animation on the lock
    val infiniteTransition = rememberInfiniteTransition(label = "shake")
    val offsetX by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(120, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "offsetX"
    )

    Box(
        modifier = modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF080D12), Color(0xFF0A1A14)))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text("🔒", fontSize = 72.sp,
                modifier = Modifier.offset(x = offsetX.dp))

            Text(
                "Strict Mode Active",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFF3F6F2),
                textAlign = TextAlign.Center,
                letterSpacing = (-0.8).sp
            )

            Text(
                "You committed to focus. No quitting early.",
                fontSize = 15.sp,
                color = Color(0xFFA9B6B4),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            // Remaining time card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111A21)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Time remaining", fontSize = 12.sp,
                        color = Color(0xFFA9B6B4), letterSpacing = 0.5.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(timeString, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFC3F36B), letterSpacing = (-2).sp)
                }
            }

            Text(
                ""The secret of getting ahead is getting started." — Mark Twain",
                fontSize = 12.sp,
                color = Color(0xFF40504F),
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // Emergency exit (penalised in Regain — here we just warn)
            var showConfirm by remember { mutableStateOf(false) }
            OutlinedButton(
                onClick = { showConfirm = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF9C91)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B1A1A)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Emergency exit (this session won't count)", fontSize = 12.sp)
            }

            if (showConfirm) {
                AlertDialog(
                    onDismissRequest = { showConfirm = false },
                    title = { Text("End session early?") },
                    text = { Text("Your focus streak will be broken and this session won't be saved.") },
                    confirmButton = {
                        TextButton(onClick = { showConfirm = false; onForceQuit() }) {
                            Text("End session", color = Color(0xFFFF9C91))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showConfirm = false }) { Text("Stay focused") }
                    }
                )
            }
        }
    }
}
