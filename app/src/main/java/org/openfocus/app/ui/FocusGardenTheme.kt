package org.openfocus.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp

// ── Regain-matching color palettes ───────────────────────────────────────────

/** Default: Regain Aurora Green (matches Regain's primary dark theme) */
private val AuroraGreenDark = darkColorScheme(
    primary           = Color(0xFFC5F98C),
    onPrimary         = Color(0xFF17220B),
    primaryContainer  = Color(0xFF263B24),
    onPrimaryContainer= Color(0xFFE8F8DC),
    secondary         = Color(0xFF9DDCC6),
    onSecondary       = Color(0xFF10251E),
    secondaryContainer= Color(0xFF1D3931),
    onSecondaryContainer = Color(0xFFD9F5E9),
    tertiary          = Color(0xFFA8BFFF),
    onTertiary        = Color(0xFF152344),
    tertiaryContainer = Color(0xFF263653),
    onTertiaryContainer = Color(0xFFE1E9FF),
    background        = Color(0xFF071113),
    onBackground      = Color(0xFFF3F6F2),
    surface           = Color(0xFF122124),
    onSurface         = Color(0xFFF3F6F2),
    surfaceVariant    = Color(0xFF202C34),
    onSurfaceVariant  = Color(0xFFA9B6B4),
    outline           = Color(0xFF40504F),
    outlineVariant    = Color(0xFF29373D),
    error             = Color(0xFFFF9C91)
)

/** Premium: Regain Ocean Blue */
private val OceanBlueDark = darkColorScheme(
    primary           = Color(0xFF7DD3FC),
    onPrimary         = Color(0xFF0C1B2E),
    primaryContainer  = Color(0xFF162B3F),
    onPrimaryContainer= Color(0xFFDBEEFF),
    secondary         = Color(0xFF93C5FD),
    onSecondary       = Color(0xFF0A1929),
    secondaryContainer= Color(0xFF162233),
    background        = Color(0xFF07101A),
    onBackground      = Color(0xFFF0F6FF),
    surface           = Color(0xFF0E1D2E),
    onSurface         = Color(0xFFF0F6FF),
    surfaceVariant    = Color(0xFF182840),
    onSurfaceVariant  = Color(0xFF94A3B8),
    error             = Color(0xFFFF9C91)
)

/** Premium: Regain Purple Dusk */
private val PurpleDuskDark = darkColorScheme(
    primary           = Color(0xFFD8B4FE),
    onPrimary         = Color(0xFF1E0A3A),
    primaryContainer  = Color(0xFF2D1050),
    onPrimaryContainer= Color(0xFFF3E8FF),
    secondary         = Color(0xFFC4B5FD),
    onSecondary       = Color(0xFF160A30),
    secondaryContainer= Color(0xFF231040),
    background        = Color(0xFF0C0710),
    onBackground      = Color(0xFFF5F0FF),
    surface           = Color(0xFF160D22),
    onSurface         = Color(0xFFF5F0FF),
    surfaceVariant    = Color(0xFF221430),
    onSurfaceVariant  = Color(0xFFB39DDB),
    error             = Color(0xFFFF9C91)
)

/** Premium: Regain Sunset Warm */
private val SunsetWarmDark = darkColorScheme(
    primary           = Color(0xFFFBBF24),
    onPrimary         = Color(0xFF2A1A00),
    primaryContainer  = Color(0xFF3B2500),
    onPrimaryContainer= Color(0xFFFFF1CC),
    secondary         = Color(0xFFF97316),
    onSecondary       = Color(0xFF2A0D00),
    secondaryContainer= Color(0xFF3B1500),
    background        = Color(0xFF110A02),
    onBackground      = Color(0xFFFFF8EE),
    surface           = Color(0xFF1C1004),
    onSurface         = Color(0xFFFFF8EE),
    surfaceVariant    = Color(0xFF2A1A08),
    onSurfaceVariant  = Color(0xFFD4A97A),
    error             = Color(0xFFFF9C91)
)

/** Light theme for accessibility */
private val OpenFocusLight = lightColorScheme(
    primary           = Color(0xFF2E7D32),
    onPrimary         = Color(0xFFFFFFFF),
    background        = Color(0xFFF6FAF6),
    onBackground      = Color(0xFF101410),
    surface           = Color(0xFFFFFFFF),
    onSurface         = Color(0xFF101410),
    surfaceVariant    = Color(0xFFE8F5E9),
    onSurfaceVariant  = Color(0xFF3A4A3A),
)

enum class AppTheme(val displayName: String, val isPro: Boolean) {
    AURORA_GREEN("Aurora Green", false),
    OCEAN_BLUE("Ocean Blue", false),
    PURPLE_DUSK("Purple Dusk", false),
    SUNSET_WARM("Sunset Warm", false),
    LIGHT("Light Mode", false),
}

private val OpenFocusTypography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = (-2.0).sp, lineHeight = 58.sp),
        displayMedium = base.displayMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = (-1.6).sp, lineHeight = 48.sp),
        headlineLarge = base.headlineLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = (-1.1).sp, lineHeight = 38.sp),
        headlineMedium = base.headlineMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = (-0.7).sp, lineHeight = 32.sp),
        titleLarge = base.titleLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.35).sp),
        titleMedium = base.titleMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.15).sp),
        bodyLarge = base.bodyLarge.copy(fontFamily = FontFamily.SansSerif, lineHeight = 26.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = FontFamily.SansSerif, lineHeight = 23.sp),
        bodySmall = base.bodySmall.copy(fontFamily = FontFamily.SansSerif, lineHeight = 19.sp),
        labelLarge = base.labelLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold),
        labelSmall = base.labelSmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
    )
}

@Composable
fun FocusGardenTheme(theme: AppTheme = AppTheme.AURORA_GREEN, content: @Composable () -> Unit) {
    val colorScheme = when (theme) {
        AppTheme.AURORA_GREEN  -> AuroraGreenDark
        AppTheme.OCEAN_BLUE    -> OceanBlueDark
        AppTheme.PURPLE_DUSK   -> PurpleDuskDark
        AppTheme.SUNSET_WARM   -> SunsetWarmDark
        AppTheme.LIGHT         -> OpenFocusLight
    }
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = androidx.compose.material3.Shapes(
            small=androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
            medium=androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            large=androidx.compose.foundation.shape.RoundedCornerShape(26.dp)),
        typography = OpenFocusTypography,
        content = content
    )
}

