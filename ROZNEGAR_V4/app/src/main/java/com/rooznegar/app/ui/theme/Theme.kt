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
import com.rooznegar.app.model.AppFontStyle
import com.rooznegar.app.model.AppThemePalette
import com.rooznegar.app.model.CardVisualStyle

val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

val LocalCardCornerDp = compositionLocalOf { 18 }
val LocalCardStyle = compositionLocalOf { CardVisualStyle.ELEVATED }
val LocalCompactMode = compositionLocalOf { false }

private fun scaledTypography(scale: Float, fontStyle: AppFontStyle): Typography {
    val family = when (fontStyle) {
        AppFontStyle.VAZIRMATN -> VazirmatnFamily
        AppFontStyle.CLEAN_SANS -> FontFamily.SansSerif
        AppFontStyle.LITERARY_SERIF -> FontFamily.Serif
        AppFontStyle.AIRY_WIDE -> VazirmatnFamily
    }
    val ls = if (fontStyle == AppFontStyle.AIRY_WIDE) 0.45.sp else 0.sp
    val lhMul = if (fontStyle == AppFontStyle.AIRY_WIDE || fontStyle == AppFontStyle.LITERARY_SERIF) 1.12f else 1.0f

    return Typography(
        headlineMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = (22f * scale).sp, lineHeight = (30f * scale * lhMul).sp, letterSpacing = ls),
        titleLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = (18f * scale).sp, lineHeight = (26f * scale * lhMul).sp, letterSpacing = ls),
        titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = (15f * scale).sp, lineHeight = (22f * scale * lhMul).sp, letterSpacing = ls),
        titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = (13.5f * scale).sp, lineHeight = (19f * scale * lhMul).sp, letterSpacing = ls),
        bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = (15f * scale).sp, lineHeight = (23f * scale * lhMul).sp, letterSpacing = ls),
        bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = (13f * scale).sp, lineHeight = (20f * scale * lhMul).sp, letterSpacing = ls),
        bodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = (11f * scale).sp, lineHeight = (16f * scale * lhMul).sp, letterSpacing = ls),
        labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = (13f * scale).sp, letterSpacing = ls),
        labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = (11f * scale).sp, letterSpacing = ls),
        labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = (10f * scale).sp, letterSpacing = ls)
    )
}

@Composable
fun RoozNegarTheme(
    palette: AppThemePalette = AppThemePalette.EMERALD,
    darkMode: Boolean = false,
    fontScale: Float = 1.0f,
    fontStyle: AppFontStyle = AppFontStyle.VAZIRMATN,
    cardCornerDp: Int = 18,
    cardStyle: CardVisualStyle = CardVisualStyle.ELEVATED,
    compactMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val primaryColor = Color(palette.primaryHex)
    val accentColor = Color(palette.accentHex)

    val isCharcoal = palette == AppThemePalette.CHARCOAL
    val colors = if (darkMode) {
        darkColorScheme(
            primary = if (isCharcoal) Color(0xFFF4F4F5) else accentColor,
            onPrimary = if (isCharcoal) Color(0xFF18181B) else Color.White,
            primaryContainer = if (isCharcoal) Color(0xFF27272A) else primaryColor.copy(alpha = 0.24f),
            onPrimaryContainer = if (isCharcoal) Color(0xFFF4F4F5) else accentColor,
            secondary = if (isCharcoal) Color(0xFFA1A1AA) else accentColor,
            background = Color(0xFF090B0E),
            surface = Color(0xFF13161C),
            onSurface = Color(0xFFF4F4F5),
            surfaceVariant = Color(0xFF1E232C),
            onSurfaceVariant = Color(0xFF9CA3AF),
            outline = Color(0xFF262B35)
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = if (isCharcoal) Color(0xFFEAEDF1) else primaryColor.copy(alpha = 0.11f),
            onPrimaryContainer = primaryColor,
            secondary = accentColor,
            background = Color(0xFFF5F6F8),
            surface = Color.White,
            onSurface = Color(0xFF111827),
            surfaceVariant = Color(0xFFEAEDF1),
            onSurfaceVariant = Color(0xFF6B7280),
            outline = Color(0xFFE5E7EB)
        )
    }

    CompositionLocalProvider(
        LocalCardCornerDp provides cardCornerDp,
        LocalCardStyle provides cardStyle,
        LocalCompactMode provides compactMode
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = scaledTypography(fontScale.coerceIn(0.85f, 1.2f), fontStyle),
            content = content
        )
    }
}
