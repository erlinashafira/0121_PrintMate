package com.example.printmate.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.printmate.R

val Poster = FontFamily(Font(R.font.anton))

private val AppColors = lightColorScheme(
    primary = Ink,
    onPrimary = Color.White,
    primaryContainer = Yellow,
    onPrimaryContainer = Ink,
    secondary = Magenta,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFC2DF),
    onSecondaryContainer = Ink,
    tertiary = Ink,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFB5EBD3),
    onTertiaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE2E6EE),
    onSurfaceVariant = Color(0xFF4A5270),
    outline = Ink,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color.White
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(2.dp),
    extraLarge = RoundedCornerShape(4.dp)
)

private val AppType = Typography.copy(
    displayLarge = Typography.displayLarge.copy(fontFamily = Poster, fontSize = 76.sp, lineHeight = 84.sp),
    displaySmall = Typography.displaySmall.copy(fontFamily = Poster, fontSize = 40.sp, lineHeight = 48.sp),
    headlineMedium = Typography.headlineMedium.copy(fontFamily = Poster),
    headlineSmall = Typography.headlineSmall.copy(fontFamily = Poster),
    titleLarge = Typography.titleLarge.copy(fontFamily = Poster, fontSize = 24.sp)
)

@Composable
fun PrintMateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        typography = AppType,
        shapes = AppShapes,
        content = content
    )
}