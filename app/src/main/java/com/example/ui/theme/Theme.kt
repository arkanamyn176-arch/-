package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

enum class AppLanguage(val code: String, val label: String) {
    AR("ar", "العربية"),
    EN("en", "English"),
}

private val ArkanDarkColorScheme = darkColorScheme(
    primary = ArkanCyan,
    onPrimary = ArkanCyanDark,
    primaryContainer = ArkanCyanContainer,
    onPrimaryContainer = ArkanCyanGlow,
    secondary = ArkanBlue,
    onSecondary = ArkanTextPrimary,
    secondaryContainer = ArkanBlueContainer,
    onSecondaryContainer = ArkanTextPrimary,
    tertiary = ArkanAmber,
    onTertiary = ArkanBg,
    tertiaryContainer = ArkanAmberContainer,
    onTertiaryContainer = ArkanAmber,
    error = ArkanRose,
    onError = ArkanTextPrimary,
    errorContainer = ArkanRoseContainer,
    onErrorContainer = ArkanRose,
    background = ArkanBg,
    onBackground = ArkanTextPrimary,
    surface = ArkanSurface,
    onSurface = ArkanTextPrimary,
    surfaceVariant = ArkanSurfaceElevated,
    onSurfaceVariant = ArkanTextSecondary,
    surfaceContainerLow = ArkanSurface,
    surfaceContainer = ArkanSurfaceCard,
    surfaceContainerHigh = ArkanSurfaceElevated,
    outline = ArkanBorder,
    outlineVariant = ArkanBorderSubtle,
)

private val ArkanShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ArkanTimeTheme(
    language: AppLanguage = AppLanguage.AR,
    content: @Composable () -> Unit,
) {
    val direction = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = ArkanDarkColorScheme,
            typography = AppTypography,
            shapes = ArkanShapes,
            content = content,
        )
    }
}
