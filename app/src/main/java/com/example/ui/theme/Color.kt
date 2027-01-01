package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// 1. Islamic Green (Default signature theme)
val IslamicEmerald = Color(0xFF0B503B)
val IslamicEmeraldDark = Color(0xFF08392A)
val IslamicEmeraldContainer = Color(0xFFD5EBE2)
val IslamicGold = Color(0xFFC29547)
val IslamicGoldContainer = Color(0xFFF5E7C8)
val IslamicIvory = Color(0xFFF7F3EA)
val IslamicCardLight = Color(0xFFFFFDF9)
val IslamicSurfaceVar = Color(0xFFECE5D8)
val IslamicInk = Color(0xFF17221E)
val IslamicInkMuted = Color(0xFF53635C)

val IslamicGreenColorScheme = lightColorScheme(
    primary = IslamicEmerald,
    onPrimary = Color.White,
    primaryContainer = IslamicEmeraldContainer,
    onPrimaryContainer = IslamicEmeraldDark,
    secondary = IslamicGold,
    onSecondary = Color(0xFF2B1F09),
    secondaryContainer = IslamicGoldContainer,
    onSecondaryContainer = Color(0xFF473310),
    tertiary = Color(0xFF2A6F63),
    onTertiary = Color.White,
    background = IslamicIvory,
    onBackground = IslamicInk,
    surface = IslamicCardLight,
    onSurface = IslamicInk,
    surfaceVariant = IslamicSurfaceVar,
    onSurfaceVariant = IslamicInkMuted,
    outline = Color(0xFFC5BEB0),
    outlineVariant = Color(0xFFE3DCCD)
)

// 2. Calm Day (Serene daylight teal)
val CalmDayColorScheme = lightColorScheme(
    primary = Color(0xFF1B6573),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4ECF0),
    onPrimaryContainer = Color(0xFF0F3B43),
    secondary = Color(0xFF4D8A78),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDAEBE6),
    onSecondaryContainer = Color(0xFF1D4036),
    tertiary = Color(0xFFB58A4A),
    onTertiary = Color.White,
    background = Color(0xFFF2F7F8),
    onBackground = Color(0xFF142428),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF142428),
    surfaceVariant = Color(0xFFE3EDF0),
    onSurfaceVariant = Color(0xFF4F646B),
    outline = Color(0xFFB9C9CE),
    outlineVariant = Color(0xFFD7E3E7)
)

// 3. Midnight Dark (Velvet emerald-obsidian)
val MidnightDarkColorScheme = darkColorScheme(
    primary = Color(0xFF56CBA9),
    onPrimary = Color(0xFF042A1F),
    primaryContainer = Color(0xFF124536),
    onPrimaryContainer = Color(0xFFB4F0DB),
    secondary = Color(0xFFDFBD76),
    onSecondary = Color(0xFF2E2208),
    secondaryContainer = Color(0xFF453616),
    onSecondaryContainer = Color(0xFFF7E2B2),
    tertiary = Color(0xFF70B9C6),
    onTertiary = Color(0xFF082D34),
    background = Color(0xFF0C1513),
    onBackground = Color(0xFFEAF1EE),
    surface = Color(0xFF14201D),
    onSurface = Color(0xFFEAF1EE),
    surfaceVariant = Color(0xFF1E2D29),
    onSurfaceVariant = Color(0xFFA9BBB5),
    outline = Color(0xFF3E524C),
    outlineVariant = Color(0xFF24342F)
)

// 4. Warm Sand (Desert limestone & bronze)
val WarmSandColorScheme = lightColorScheme(
    primary = Color(0xFF8A4C2A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3DDD0),
    onPrimaryContainer = Color(0xFF4B240E),
    secondary = Color(0xFF3F5943),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDE8DE),
    onSecondaryContainer = Color(0xFF1F3122),
    tertiary = Color(0xFFB88B3D),
    onTertiary = Color.White,
    background = Color(0xFFF6EEE0),
    onBackground = Color(0xFF2A2018),
    surface = Color(0xFFFFFBF3),
    onSurface = Color(0xFF2A2018),
    surfaceVariant = Color(0xFFEBDFCD),
    onSurfaceVariant = Color(0xFF6B5A49),
    outline = Color(0xFFCBB9A1),
    outlineVariant = Color(0xFFE4D6C2)
)

// Shared semantic accents for gold prayer indicators & dark scrims
val AccentGoldBanner = Color(0xFFD9B36C)
val HeroDarkScrimTop = Color(0xAA072C21)
val HeroDarkScrimBottom = Color(0xCC06221A)
val QiblaAlignedGreen = Color(0xFF1F9D6B)
