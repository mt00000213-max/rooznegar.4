package com.rooznegar.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.rooznegar.app.R
import com.rooznegar.app.model.AppThemePalette
import com.rooznegar.app.model.CardVisualStyle

val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

val LocalCardCornerDp = compositionLocalOf { 18 }
val LocalCardStyle = compositionLocalOf { CardVisualStyle.BORDERED }
val LocalCompactMode = compositionLocalOf { false }

private fun scaledTypography(scale: Float) = Typography(
    headlineMedium = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Bold, fontSize = (22f * scale).sp, lineHeight = (30f * scale).sp),
    titleLarge = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Bold, fontSize = (18f * scale).sp, lineHeight = (26f * scale).sp),
    titleMedium = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Medium, fontSize = (15f * scale).sp, lineHeight = (22f * scale).sp),
    bodyLarge = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Normal, fontSize = (15f * scale).sp, lineHeight = (22f * scale).sp),
    bodyMedium = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Normal, fontSize = (13f * scale).sp, lineHeight = (20f * scale).sp),
    bodySmall = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Normal, fontSize = (11f * scale).sp, lineHeight = (16f * scale).sp),
    labelLarge = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Medium, fontSize = (13f * scale).sp),
    labelMedium = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Medium, fontSize = (11f * scale).sp),
    labelSmall = TextStyle(fontFamily = VazirmatnFamily, fontWeight = FontWeight.Normal, fontSize = (10f * scale).sp)
)

@Composable
fun RoozNegarTheme(
    palette: AppThemePalette = AppThemePalette.EMERALD,
    darkMode: Boolean = false,
    fontScale: Float = 1.0f,
    cardCornerDp: Int = 18,
    cardStyle: CardVisualStyle = CardVisualStyle.BORDERED,
    compactMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val primaryColor = Color(palette.primaryHex)
    val accentColor = Color(palette.accentHex)

    val colors = if (darkMode) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            primaryContainer = primaryColor.copy(alpha = 0.24f),
            onPrimaryContainer = accentColor,
            secondary = accentColor,
            background = Color(0xFF0A0F1C),
            surface = Color(0xFF141C2F),
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = Color(0xFF232E47),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF26334D)
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = primaryColor.copy(alpha = 0.11f),
            onPrimaryContainer = primaryColor,
            secondary = accentColor,
            background = Color(0xFFF7F8FA),
            surface = Color.White,
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFEEF2F6),
            onSurfaceVariant = Color(0xFF64748B),
            outline = Color(0xFFE6EAF0)
        )
    }

    CompositionLocalProvider(
        LocalCardCornerDp provides cardCornerDp,
        LocalCardStyle provides cardStyle,
        LocalCompactMode provides compactMode
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = scaledTypography(fontScale.coerceIn(0.85f, 1.2f)),
            content = content
        )
    }
}
