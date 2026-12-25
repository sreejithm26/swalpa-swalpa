package com.sarvam.prototype.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val MinimalLightColors = lightColorScheme(
    primary = SwalpaColors.Violet,
    onPrimary = Color.White,
    primaryContainer = SwalpaColors.VioletLight,
    onPrimaryContainer = SwalpaColors.Ink,
    secondary = SwalpaColors.Jade,
    onSecondary = Color.White,
    secondaryContainer = SwalpaColors.JadeLight,
    onSecondaryContainer = SwalpaColors.Ink,
    background = SwalpaColors.Background,
    onBackground = SwalpaColors.Ink,
    surface = SwalpaColors.Surface,
    onSurface = SwalpaColors.Ink,
    surfaceVariant = SwalpaColors.SurfaceMuted,
    onSurfaceVariant = SwalpaColors.SecondaryInk,
    outline = SwalpaColors.Border
)

private val SwalpaTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        color = SwalpaColors.Ink
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        color = SwalpaColors.Ink
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = SwalpaColors.Ink
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = SwalpaColors.Ink
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = SwalpaColors.Ink
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = SwalpaColors.SecondaryInk
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.6.sp
    )
)

@Composable
fun SarvamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MinimalLightColors,
        typography = SwalpaTypography,
        content = content
    )
}
