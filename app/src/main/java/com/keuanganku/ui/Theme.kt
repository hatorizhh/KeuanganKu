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
    val PrimaryBlue = Color(0xFF1E88E5)
    val Background = Color(0xFFFFFFFF)
    val SurfaceField = Color(0xFFF2F4F7)
    val Border = Color(0xFFE4E7EC)
    val TextPrimary = Color(0xFF101828)
    val TextSecondary = Color(0xFF667085)
    val IncomeGreen = Color(0xFF12B76A)
    val ExpenseRed = Color(0xFFF04438)
    val WarningAmber = Color(0xFFF79009)
    val CriticalRed = Color(0xFFD92D20)
}

val HairlineBorder = BorderStroke(1.dp, AppColors.Border)
val CardShape = RoundedCornerShape(12.dp)
val ChipShape = RoundedCornerShape(8.dp)

val TabularNumberStyle = TextStyle(
    fontFeatureSettings = "tnum"
)

private val LightColors = lightColorScheme(
    primary = AppColors.PrimaryBlue,
    onPrimary = Color.White,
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
