package com.kettlemax.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

val AmberPrimary = Color(0xFFF59E0B)
val AmberBright = Color(0xFFFBBF24)
val AmberDeep = Color(0xFFD97706)
val SteelDarkBg = Color(0xFF0D0F12)
val SteelSurface = Color(0xFF13161B)
val SteelContainer = Color(0xFF1B2028)
val SteelContainerHigh = Color(0xFF232A35)
val SteelBorder = Color(0xFF303947)
val TextLight = Color(0xFFF1F5F9)
val TextMuted = Color(0xFF94A3B8)
val ScienceEmerald = Color(0xFF10B981)
val DangerRed = Color(0xFFEF4444)

private val DarkAthleticColors = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = Color(0xFF111418),
    primaryContainer = Color(0xFF3A2806),
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = Color(0xFF94A3B8),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF263040),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = ScienceEmerald,
    onTertiary = Color(0xFF052E1E),
    tertiaryContainer = Color(0xFF0D3326),
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = SteelDarkBg,
    onBackground = TextLight,
    surface = SteelSurface,
    onSurface = TextLight,
    surfaceVariant = SteelContainer,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = SteelDarkBg,
    surfaceContainerLow = SteelSurface,
    surfaceContainer = SteelContainer,
    surfaceContainerHigh = SteelContainerHigh,
    surfaceContainerHighest = Color(0xFF2B3442),
    outline = SteelBorder,
    outlineVariant = Color(0xFF252C37),
    error = DangerRed,
    onError = Color.White
)

private val LightAthleticColors = lightColorScheme(
    primary = AmberDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF451A03),
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0),
    onSecondaryContainer = Color(0xFF0F172A),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFF1F5F9),
    surfaceContainerHigh = Color(0xFFE2E8F0),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White
)

val KettleMaxTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 56.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-1.5).sp,
        fontFeatureSettings = "tnum"
    ),
    displayMedium = TextStyle(
        fontSize = 40.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun KettleMaxTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkAthleticColors else LightAthleticColors,
        typography = KettleMaxTypography,
        content = content
    )
}
