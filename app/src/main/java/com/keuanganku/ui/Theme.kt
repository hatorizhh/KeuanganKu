package com.keuanganku.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AppColors {
    val Primary = Color(0xFF9E2A2B)      // Wangsheng crimson accent
    val PlumDark = Color(0xFF3A232B)     // Supporting dark plum
    val GoldAccent = Color(0xFFC89B3C)   // Soft gold/amber accent
    val Background = Color(0xFFFFF9F5)   // Warm cream canvas for readability
    val SurfaceField = Color(0xFFF5ECE6) // Soft warm surface
    val Border = Color(0xFFE6D8D0)       // Warm hairline border
    val TextPrimary = Color(0xFF24161A)  // High-contrast dark espresso-plum
    val TextSecondary = Color(0xFF6B5359)
    val IncomeGreen = Color(0xFF12B76A)
    val ExpenseRed = Color(0xFFD92D20)
    val WarningAmber = Color(0xFFD98A1C)
    val CriticalRed = Color(0xFFB42318)
}

val HairlineBorder = BorderStroke(1.dp, AppColors.Border)
val CardShape = RoundedCornerShape(12.dp)
val ChipShape = RoundedCornerShape(8.dp)

val TabularNumberStyle = TextStyle(
    fontFeatureSettings = "tnum"
)

private val LightColors = lightColorScheme(
    primary = AppColors.Primary,
    onPrimary = Color.White,
    secondary = AppColors.PlumDark,
    onSecondary = Color.White,
    tertiary = AppColors.GoldAccent,
    onTertiary = AppColors.TextPrimary,
    background = AppColors.Background,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.Background,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.SurfaceField,
    onSurfaceVariant = AppColors.TextSecondary,
    outline = AppColors.Border,
    error = AppColors.ExpenseRed
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = AppColors.TextPrimary,
        fontFeatureSettings = "tnum"
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = AppColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        color = AppColors.TextPrimary
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        color = AppColors.TextSecondary
    )
)

@Composable
fun KeuanganKuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content
    )
}
