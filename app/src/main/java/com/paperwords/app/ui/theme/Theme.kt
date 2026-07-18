package com.paperwords.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PaperWordsColorScheme = lightColorScheme(
    primary = Accent,
    onPrimary = SurfaceColor,
    background = Bg,
    onBackground = Ink,
    surface = SurfaceColor,
    onSurface = Ink,
    surfaceVariant = Bg,
    onSurfaceVariant = InkMuted,
    outline = BorderColor,
)

private val DefaultTypography = Typography()

private val PaperWordsTypography = Typography(
    displayLarge = DefaultTypography.displayLarge.copy(fontFamily = DMSansFont),
    displayMedium = DefaultTypography.displayMedium.copy(fontFamily = DMSansFont),
    displaySmall = DefaultTypography.displaySmall.copy(fontFamily = DMSansFont),
    headlineLarge = DefaultTypography.headlineLarge.copy(fontFamily = DMSansFont),
    headlineMedium = DefaultTypography.headlineMedium.copy(fontFamily = DMSansFont),
    headlineSmall = DefaultTypography.headlineSmall.copy(fontFamily = DMSansFont),
    titleLarge = DefaultTypography.titleLarge.copy(fontFamily = DMSansFont),
    titleMedium = DefaultTypography.titleMedium.copy(fontFamily = DMSansFont),
    titleSmall = DefaultTypography.titleSmall.copy(fontFamily = DMSansFont),
    bodyLarge = DefaultTypography.bodyLarge.copy(fontFamily = DMSansFont),
    bodyMedium = DefaultTypography.bodyMedium.copy(fontFamily = DMSansFont),
    bodySmall = DefaultTypography.bodySmall.copy(fontFamily = DMSansFont),
    labelLarge = DefaultTypography.labelLarge.copy(fontFamily = DMSansFont),
    labelMedium = DefaultTypography.labelMedium.copy(fontFamily = DMSansFont),
    labelSmall = DefaultTypography.labelSmall.copy(fontFamily = DMSansFont),
)

@Composable
fun PaperWordsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PaperWordsColorScheme,
        typography = PaperWordsTypography,
        content = content
    )
}
