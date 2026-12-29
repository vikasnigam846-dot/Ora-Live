package com.oralive.ora_live.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oralive.ora_live.data.AppLanguage
import com.oralive.ora_live.data.AppLanguageHolder
import com.oralive.ora_live.data.AppThemeMode
import com.oralive.ora_live.data.LocalAppLanguage

@Immutable
data class AuraColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val cardBackground: Color,
    val cardBorder: Color,
    val cardShadowElevation: Dp,
    val inputBackground: Color,
    val statContainerBackground: Color,
    val navBarBackground: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val onGradient: Color,
    val onGold: Color,
    val error: Color,
    val accentPurple: Color,
    val accentPink: Color,
    val accentOrange: Color,
    val accentCyan: Color,
    val accentGold: Color,
    val divider: Color,
    val orbAlphaScale: Float,
    val logoInnerSurface: Color,
    val googleBadgeBackground: Color,
    val googleBadgeText: Color
)

val DarkColors = AuraColors(
    isDark = true,
    background = AuraDarkBackground,
    surface = AuraDarkSurface,
    surfaceElevated = AuraDarkElevated,
    cardBackground = AuraDarkCard,
    cardBorder = AuraDarkCardBorder,
    cardShadowElevation = 0.dp,
    inputBackground = AuraDarkElevated,
    statContainerBackground = AuraDarkElevated,
    navBarBackground = Color(0xF517171F),
    textPrimary = AuraDarkTextPrimary,
    textSecondary = AuraDarkTextSecondary,
    textMuted = AuraDarkTextMuted,
    onGradient = Color(0xFFFFFFFF),
    onGold = OraOnGold,
    error = AuraDarkError,
    accentPurple = OraGoldPrimary,
    accentPink = OraGoldLight,
    accentOrange = OraGoldDark,
    accentCyan = OraGoldLight,
    accentGold = OraGoldPrimary,
    divider = AuraDarkCardBorder,
    orbAlphaScale = 0.45f,
    logoInnerSurface = AuraDarkSurface,
    googleBadgeBackground = Color(0xFFFFFFFF),
    googleBadgeText = Color(0xFFDB4437)
)

val LightColors = AuraColors(
    isDark = false,
    background = AuraLightBackground,
    surface = AuraLightSurface,
    surfaceElevated = AuraLightElevated,
    cardBackground = AuraLightCard,
    cardBorder = AuraLightCardBorder,
    cardShadowElevation = 8.dp,
    inputBackground = Color(0xFFFDFBF7),
    statContainerBackground = AuraLightElevated,
    navBarBackground = Color(0xFAFFFFFF),
    textPrimary = AuraLightTextPrimary,
    textSecondary = AuraLightTextSecondary,
    textMuted = AuraLightTextMuted,
    onGradient = Color(0xFFFFFFFF),
    onGold = OraOnGold,
    error = AuraLightError,
    accentPurple = OraGoldDark,
    accentPink = OraGoldPrimary,
    accentOrange = OraGoldDark,
    accentCyan = OraGoldPrimary,
    accentGold = OraGoldPrimary,
    divider = AuraLightCardBorder,
    orbAlphaScale = 0.30f,
    logoInnerSurface = AuraDarkSurface,
    googleBadgeBackground = AuraLightElevated,
    googleBadgeText = Color(0xFFDB4437)
)

val LocalAuraColors = staticCompositionLocalOf { DarkColors }

object AuraTheme {
    val colors: AuraColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAuraColors.current
}

private val MaterialDarkScheme = darkColorScheme(
    primary = OraGoldPrimary,
    onPrimary = OraOnGold,
    secondary = OraGoldLight,
    onSecondary = OraOnGold,
    tertiary = OraGoldDark,
    background = DarkColors.background,
    onBackground = DarkColors.textPrimary,
    surface = DarkColors.surface,
    onSurface = DarkColors.textPrimary,
    surfaceVariant = DarkColors.surfaceElevated,
    onSurfaceVariant = DarkColors.textSecondary,
    outline = DarkColors.cardBorder,
    error = DarkColors.error,
    onError = DarkColors.onGradient
)

private val MaterialLightScheme = lightColorScheme(
    primary = OraGoldPrimary,
    onPrimary = OraOnGold,
    secondary = OraGoldDark,
    onSecondary = Color.White,
    tertiary = OraGoldLight,
    background = LightColors.background,
    onBackground = LightColors.textPrimary,
    surface = LightColors.surface,
    onSurface = LightColors.textPrimary,
    surfaceVariant = LightColors.surfaceElevated,
    onSurfaceVariant = LightColors.textSecondary,
    outline = LightColors.cardBorder,
    error = LightColors.error,
    onError = Color.White
)

@Composable
fun isThemeDark(themeMode: AppThemeMode): Boolean {
    return when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }
}

@Composable
fun OraLiveTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val useDark = isThemeDark(themeMode)
    val auraColors = if (useDark) DarkColors else LightColors
    val materialScheme = if (useDark) MaterialDarkScheme else MaterialLightScheme
    AppLanguageHolder.current = language

    CompositionLocalProvider(
        LocalAuraColors provides auraColors,
        LocalAppLanguage provides language
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = AuraTypography,
            content = content
        )
    }
}
