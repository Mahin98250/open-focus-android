package org.openfocus.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openfocus.app.ui.ProStore

@Composable
fun ProPaywallScreen(
    featureName: String = "this feature",
    onUnlocked: () -> Unit = {},
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = remember { ProStore(context) }

    // Pulsing star animation
    val infiniteTransition = rememberInfiniteTransition(label = "star_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1A2A), Color(0xFF0D2B1A), Color(0xFF080D12))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                Icons.Outlined.Star,
                contentDescription = null,
                tint = Color(0xFFC3F36B),
                modifier = Modifier.size(64.dp).scale(scale)
            )

            Text(
                "Unlock Open Focus Pro",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFF3F6F2),
                textAlign = TextAlign.Center,
                letterSpacing = (-0.8).sp
            )

            Text(
                "$featureName is a Pro feature.",
                fontSize = 15.sp,
                color = Color(0xFFA9B6B4),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            // Pro feature list
            val proFeatures = listOf(
                "Pomodoro with auto break cycling",
                "Strict Mode — no early exit",
                "Premium aurora & mood themes",
                "Science-backed focus sounds",
                "Exam countdown & study groups",
                "Reels, Shorts & feed blocking",
                "Uninstall prevention",
                "Website domain filter (VPN)",
                "Advanced analytics",
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111A21)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    proFeatures.forEach { feat ->
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("✦", color = Color(0xFFC3F36B), fontSize = 12.sp)
                            Text(feat, color = Color(0xFFF3F6F2), fontSize = 13.sp)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    // In production: launch Google Play Billing flow here.
                    // For open-source / test builds, grant immediately.
                    store.grantProForTesting()
                    onUnlocked()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC3F36B)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Get Pro — Free for open-source builds",
                    color = Color(0xFF17220B),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp)
            }

            TextButton(onClick = onDismiss) {
                Text("Not now", color = Color(0xFFA9B6B4))
            }
        }
    }
}
