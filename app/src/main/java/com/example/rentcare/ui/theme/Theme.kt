package com.example.rentcare

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val AccentTeal = Color(0xFF0D9488)
val AccentCoral = Color(0xFFF97316)
val AccentAmber = Color(0xFFF59E0B)
val AccentPink = Color(0xFFEC4899)
val AccentSky = Color(0xFF0EA5E9)
val AccentGreen = Color(0xFF16A34A)
val AccentViolet = Color(0xFF7C3AED)

val BrandGradient = Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF9333EA)))
val GreenGradient = Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF14B8A6)))
val SunsetGradient = Brush.linearGradient(listOf(Color(0xFFF97316), Color(0xFFEC4899)))
val OceanGradient = Brush.linearGradient(listOf(Color(0xFF0EA5E9), Color(0xFF4F46E5)))

private val Colors = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = AccentTeal,
    secondaryContainer = Color(0xFFCCFBF1),
    tertiary = AccentCoral,
    background = Color(0xFFF3F4FF),
    surface = Color.White,
    surfaceVariant = Color(0xFFE8EAFB),
    onSurfaceVariant = Color(0xFF5B6075),
    outline = Color(0xFFC7CBE6),
    outlineVariant = Color(0xFFE3E5F5),
    error = Color(0xFFDC2626)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 14.sp),
    bodySmall = TextStyle(fontSize = 12.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun RentCareTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
        typography = AppTypography,
        shapes = Shapes(
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(24.dp)
        ),
        content = content
    )
}