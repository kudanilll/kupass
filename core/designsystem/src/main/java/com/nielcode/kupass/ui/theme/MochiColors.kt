package com.nielcode.kupass.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import ui.feice.mochi.theme.MochiColorScheme
import ui.feice.mochi.theme.MochiTextStyles
import ui.feice.mochi.theme.defaultTextStyles

/**
 * The Kupass colors for mochi-compose components, so they share its palette. Light grouped cards
 * take [ColorScheme.surfaceContainerLowest]; `kupassLightColorScheme` softens it from white and
 * sets a darker page as the background.
 */
internal fun ColorScheme.toMochi(): MochiColorScheme {
    val isDark = background.luminance() < 0.5f
    return MochiColorScheme(
        isDark = isDark,
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = surfaceTint,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = scrim,
        shadow = Color.Black,
        surfaceBright = surfaceBright,
        surfaceDim = surfaceDim,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
    )
}

/**
 * Mochi's text styles in the Kupass fonts: Heming for section headers and large titles, Google Sans
 * Flex for row text (Heming is too wide for one-line row titles), and the Kupass type scale.
 */
internal fun kupassMochiTextStyles(): MochiTextStyles {
    val mochi = defaultTextStyles()
    return mochi.copy(
        displayLarge = Typography.displayLarge,
        displayMedium = Typography.displayMedium,
        displaySmall = Typography.displaySmall,
        headlineLarge = Typography.headlineLarge,
        headlineMedium = Typography.headlineMedium,
        headlineSmall = Typography.headlineSmall,
        titleLarge = Typography.titleLarge,
        titleMedium = Typography.titleMedium,
        titleSmall = Typography.titleSmall,
        bodyLarge = Typography.bodyLarge,
        bodyMedium = Typography.bodyMedium,
        bodySmall = Typography.bodySmall,
        labelLarge = Typography.labelLarge,
        labelMedium = Typography.labelMedium,
        labelSmall = Typography.labelSmall,
        largeTitle = mochi.largeTitle.copy(fontFamily = hemingFontFamily),
        navTitle = mochi.navTitle.copy(fontFamily = hemingFontFamily),
        body = mochi.body.copy(fontFamily = googleSansFlexFontFamily),
        subhead = mochi.subhead.copy(fontFamily = googleSansFlexFontFamily),
        footnote = mochi.footnote.copy(fontFamily = googleSansFlexFontFamily),
    )
}
