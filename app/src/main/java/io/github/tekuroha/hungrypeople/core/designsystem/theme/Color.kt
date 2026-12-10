package io.github.tekuroha.hungrypeople.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object BrandColors {
    val Obsidian = Color(0xFF141311)
    val WarmIvory = Color(0xFFF8F5EE)
    val SignatureGold = Color(0xFFE8BC32)
    val Charcoal = Color(0xFF24221F)
    val MutedStone = Color(0xFF938B80)
    val Paper = Color(0xFFFFFCF6)
    val Hairline = Color(0xFFE2DCD1)
    val DeepHairline = Color(0xFF3B3731)
    val MutedInk = Color(0xFF625C53)
    val Error = Color(0xFFB3261E)
    val OnDarkMuted = Color(0xFFD4CEC3)
    val GoldWash = Color(0x1FE8BC32)
}

internal val LightColors = lightColorScheme(
    primary = BrandColors.SignatureGold,
    onPrimary = BrandColors.Obsidian,
    primaryContainer = BrandColors.GoldWash,
    onPrimaryContainer = BrandColors.Obsidian,
    secondary = BrandColors.Charcoal,
    onSecondary = BrandColors.WarmIvory,
    background = BrandColors.WarmIvory,
    onBackground = BrandColors.Obsidian,
    surface = BrandColors.Paper,
    onSurface = BrandColors.Obsidian,
    surfaceVariant = Color(0xFFF0EBE2),
    onSurfaceVariant = BrandColors.MutedInk,
    outline = BrandColors.Hairline,
    error = BrandColors.Error,
    onError = Color.White
)

internal val DarkColors = darkColorScheme(
    primary = BrandColors.SignatureGold,
    onPrimary = BrandColors.Obsidian,
    primaryContainer = Color(0xFF4A3B09),
    onPrimaryContainer = BrandColors.WarmIvory,
    secondary = BrandColors.WarmIvory,
    onSecondary = BrandColors.Obsidian,
    background = BrandColors.Obsidian,
    onBackground = BrandColors.WarmIvory,
    surface = BrandColors.Charcoal,
    onSurface = BrandColors.WarmIvory,
    surfaceVariant = Color(0xFF1D1B18),
    onSurfaceVariant = Color(0xFFB9B0A2),
    outline = BrandColors.DeepHairline,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)
