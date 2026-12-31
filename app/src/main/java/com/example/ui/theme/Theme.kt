package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val ReachMeDarkColorScheme = darkColorScheme(
    primary = MintBeacon,
    onPrimary = TealDeep,
    primaryContainer = MintDarkContainer,
    onPrimaryContainer = MintSoftContainer,
    secondary = AmberDark,
    onSecondary = Color(0xFF2E1B00),
    secondaryContainer = AmberDarkContainer,
    onSecondaryContainer = AmberContainer,
    tertiary = TealSurfaceVariantDark,
    onTertiary = InkOnDark,
    background = TealNightBg,
    onBackground = InkOnDark,
    surface = TealSurfaceDark,
    onSurface = InkOnDark,
    surfaceVariant = TealSurfaceVariantDark,
    onSurfaceVariant = InkMutedDark,
    outline = MistOutlineDark,
    outlineVariant = Color(0xFF1F3B42),
    error = CrimsonDark,
    onError = Color(0xFF410002),
    errorContainer = CrimsonDarkContainer,
    onErrorContainer = CrimsonContainer
)

private val ReachMeLightColorScheme = lightColorScheme(
    primary = TealAbyss,
    onPrimary = Color.White,
    primaryContainer = MintSoftContainer,
    onPrimaryContainer = TealDeep,
    secondary = MintPrimary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2EE),
    onSecondaryContainer = TealAbyss,
    tertiary = AmberCaution,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = Color(0xFF451A03),
    background = MistBg,
    onBackground = InkPrimary,
    surface = MistSurface,
    onSurface = InkPrimary,
    surfaceVariant = MistSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = MistOutline,
    outlineVariant = Color(0xFFD5E0DF),
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFF410002)
)

val ReachMeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ReachMeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ReachMeDarkColorScheme
        else -> ReachMeLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ReachMeShapes,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    ReachMeTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
