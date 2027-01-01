package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.AppThemeId

val AlMuazzinShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AlMuazzinTheme(
    themeId: AppThemeId = AppThemeId.ISLAMIC_GREEN,
    appFontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeId) {
        AppThemeId.ISLAMIC_GREEN -> IslamicGreenColorScheme
        AppThemeId.CALM_DAY -> CalmDayColorScheme
        AppThemeId.MIDNIGHT_DARK -> MidnightDarkColorScheme
        AppThemeId.WARM_SAND -> WarmSandColorScheme
    }

    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = (baseDensity.fontScale * appFontScale).coerceIn(0.85f, 1.85f)
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AlMuazzinTypography,
            shapes = AlMuazzinShapes,
            content = content
        )
    }
}
