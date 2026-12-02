package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class BookExtendedColors(
    val cartoonBorder: Color,
    val cartoonShadow: Color,
    val theorySurface: Color,
    val theoryInk: Color,
    val theoryBadge: Color,
    val mcqSurface: Color,
    val mcqInk: Color,
    val mcqBadge: Color,
    val writtenSurface: Color,
    val writtenInk: Color,
    val writtenBadge: Color,
    val correctInk: Color,
    val correctBg: Color,
    val wrongInk: Color,
    val wrongBg: Color,
    val softHighlight: Color,
    val isDark: Boolean
)

val LightExtendedColors = BookExtendedColors(
    cartoonBorder = CartoonBorderLight,
    cartoonShadow = CartoonShadowLight,
    theorySurface = TheorySurfaceTint,
    theoryInk = TheoryInk,
    theoryBadge = TheoryBadgeBg,
    mcqSurface = McqSurfaceTint,
    mcqInk = McqInk,
    mcqBadge = McqBadgeBg,
    writtenSurface = WrittenSurfaceTint,
    writtenInk = WrittenInk,
    writtenBadge = WrittenBadgeBg,
    correctInk = CorrectInk,
    correctBg = CorrectContainer,
    wrongInk = WrongInk,
    wrongBg = WrongContainer,
    softHighlight = InkIndigoSoftTint,
    isDark = false
)

val DarkExtendedColors = BookExtendedColors(
    cartoonBorder = DarkBorder,
    cartoonShadow = DarkShadow,
    theorySurface = Color(0xFF132622),
    theoryInk = Color(0xFF6EE7B7),
    theoryBadge = Color(0xFF183A32),
    mcqSurface = Color(0xFF162340),
    mcqInk = Color(0xFF93C5FD),
    mcqBadge = Color(0xFF1F3461),
    writtenSurface = Color(0xFF282012),
    writtenInk = Color(0xFFFCD34D),
    writtenBadge = Color(0xFF3E2F16),
    correctInk = Color(0xFF6EE7B7),
    correctBg = Color(0xFF113327),
    wrongInk = Color(0xFFFCA5A5),
    wrongBg = Color(0xFF3B151A),
    softHighlight = DarkSurfaceVariant,
    isDark = true
)

val LocalBookColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = InkIndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = InkIndigoHighlight,
    onPrimaryContainer = InkIndigoDeep,
    secondary = InkIndigoMuted,
    onSecondary = Color.White,
    secondaryContainer = PaperSurfaceVariant,
    onSecondaryContainer = InkIndigoDeep,
    tertiary = InkIndigoSubtle,
    onTertiary = Color.White,
    background = PaperBackground,
    onBackground = InkIndigoDeep,
    surface = PaperSurface,
    onSurface = InkIndigoDeep,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = InkIndigoMuted,
    outline = CartoonBorderLight,
    outlineVariant = SubtleDividerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkBorder,
    outlineVariant = Color(0xFF253558)
)

@Composable
fun DuMasterBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalBookColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
