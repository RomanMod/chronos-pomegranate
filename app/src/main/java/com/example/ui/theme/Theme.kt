package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = MetallicSilver,
    onPrimary = MetallicSilverOn,
    primaryContainer = MetallicSilverContainer,
    secondary = NeonBlueAccent,
    onSecondary = NeonBlueOn,
    secondaryContainer = NeonBlueContainer,
    background = SpaceDarkBg,
    onBackground = TextWhite,
    surface = SpaceDarkBg,
    onSurface = TextWhite,
    surfaceVariant = SpaceSurfaceContainerHighest,
    onSurfaceVariant = TextGray,
    outline = OutlineGray,
    outlineVariant = OutlineVariantDark,
    error = ErrorRed,
    onError = ErrorRedOn
)

private val LightColorScheme = darkColorScheme(
    primary = MetallicSilver,
    onPrimary = MetallicSilverOn,
    primaryContainer = MetallicSilverContainer,
    secondary = NeonBlueAccent,
    onSecondary = NeonBlueOn,
    secondaryContainer = NeonBlueContainer,
    background = SpaceDarkBg,
    onBackground = TextWhite,
    surface = SpaceDarkBg,
    onSurface = TextWhite,
    surfaceVariant = SpaceSurfaceContainerHighest,
    onSurfaceVariant = TextGray,
    outline = OutlineGray,
    outlineVariant = OutlineVariantDark,
    error = ErrorRed,
    onError = ErrorRedOn
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // We default to true for the futuristic luxury dark theme Look
    dynamicColor: Boolean = false, // Disable dynamic content colors to retain the signature metallic look
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ChronosTypography,
        content = content
    )
}
