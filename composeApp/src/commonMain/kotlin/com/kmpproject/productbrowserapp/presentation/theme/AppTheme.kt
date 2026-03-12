package com.kmpproject.productbrowserapp.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Purple80 = Color(0xFF7F52FF)
val PurpleGrey80 = Color(0xFF9381FF)
val Pink80 = Color(0xFF5383EC)
val BlueGradientStart = Color(0xFF5383EC)
val BlueGradientEnd = Color(0xFF7F52FF)
val CyanAccent = Color(0xFF33C3FF)

val Purple40 = Color(0xFF5E35B1)
val PurpleGrey40 = Color(0xFF6B57FF)
val Pink40 = Color(0xFF3949AB)

val White = Color(0xFFFFFFFF)
val SurfaceWhite = Color(0xFFFAFAFA)
val CardWhite = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1A1A1A)
val TextSecondary = Color(0xFF666666)
val SearchBarBg = Color(0xFF4A5568)

private val LightColorScheme = lightColorScheme(
    primary = Purple80,
    onPrimary = White,
    primaryContainer = PurpleGrey80,
    secondary = Pink80,
    onSecondary = White,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = CardWhite,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFFE0E0E0),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

private val AppTypography = Typography(
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
)

@Composable
fun AppTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        shapes = AppShapes,
        typography = AppTypography,
        content = content,
    )
}
