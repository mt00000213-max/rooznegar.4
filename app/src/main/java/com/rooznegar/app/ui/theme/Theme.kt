package com.rooznegar.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.Dp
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooznegar.app.R
import com.rooznegar.app.model.AppFontStyle
import com.rooznegar.app.model.AppThemePalette
import com.rooznegar.app.model.CardVisualStyle
import com.rooznegar.app.model.LayoutDensity
import com.rooznegar.app.model.SurfaceWarmth

val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

val NotoNaskhFamily = FontFamily(
    Font(R.font.noto_naskh_regular, FontWeight.Normal),
    Font(R.font.noto_naskh_regular, FontWeight.Medium),
    Font(R.font.noto_naskh_bold, FontWeight.SemiBold),
    Font(R.font.noto_naskh_bold, FontWeight.Bold)
)

val NotoKufiFamily = FontFamily(
    Font(R.font.noto_kufi_regular, FontWeight.Normal),
    Font(R.font.noto_kufi_regular, FontWeight.Medium),
    Font(R.font.noto_kufi_bold, FontWeight.SemiBold),
    Font(R.font.noto_kufi_bold, FontWeight.Bold)
)

val NotoSansArabicFamily = FontFamily(
    Font(R.font.noto_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.noto_sans_arabic_regular, FontWeight.Medium),
    Font(R.font.noto_sans_arabic_bold, FontWeight.SemiBold),
    Font(R.font.noto_sans_arabic_bold, FontWeight.Bold)
)

val EstedadFamily = FontFamily(
    Font(R.font.estedad_regular, FontWeight.Normal),
    Font(R.font.estedad_regular, FontWeight.Medium),
    Font(R.font.estedad_bold, FontWeight.SemiBold),
    Font(R.font.estedad_bold, FontWeight.Bold)
)

val SahelFamily = FontFamily(
    Font(R.font.sahel_regular, FontWeight.Normal),
    Font(R.font.sahel_regular, FontWeight.Medium),
    Font(R.font.sahel_bold, FontWeight.SemiBold),
    Font(R.font.sahel_bold, FontWeight.Bold)
)

val SamimFamily = FontFamily(
    Font(R.font.samim_regular, FontWeight.Normal),
    Font(R.font.samim_regular, FontWeight.Medium),
    Font(R.font.samim_bold, FontWeight.SemiBold),
    Font(R.font.samim_bold, FontWeight.Bold)
)

val ShabnamFamily = FontFamily(
    Font(R.font.shabnam_regular, FontWeight.Normal),
    Font(R.font.shabnam_regular, FontWeight.Medium),
    Font(R.font.shabnam_bold, FontWeight.SemiBold),
    Font(R.font.shabnam_bold, FontWeight.Bold)
)

val LalezarFamily = FontFamily(
    Font(R.font.lalezar_regular, FontWeight.Normal),
    Font(R.font.lalezar_regular, FontWeight.Medium),
    Font(R.font.lalezar_regular, FontWeight.SemiBold),
    Font(R.font.lalezar_regular, FontWeight.Bold)
)

val AmiriFamily = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_regular, FontWeight.Medium),
    Font(R.font.amiri_bold, FontWeight.SemiBold),
    Font(R.font.amiri_bold, FontWeight.Bold)
)

val NotoNastaliqFamily = FontFamily(
    Font(R.font.noto_nastaliq_regular, FontWeight.Normal),
    Font(R.font.noto_nastaliq_regular, FontWeight.Medium),
    Font(R.font.noto_nastaliq_bold, FontWeight.SemiBold),
    Font(R.font.noto_nastaliq_bold, FontWeight.Bold)
)


val TanhaFamily = FontFamily(
    Font(R.font.tanha_regular, FontWeight.Normal),
    Font(R.font.tanha_regular, FontWeight.Medium),
    Font(R.font.tanha_regular, FontWeight.SemiBold),
    Font(R.font.tanha_regular, FontWeight.Bold)
)

val GandomFamily = FontFamily(
    Font(R.font.gandom_regular, FontWeight.Normal),
    Font(R.font.gandom_regular, FontWeight.Medium),
    Font(R.font.gandom_regular, FontWeight.SemiBold),
    Font(R.font.gandom_regular, FontWeight.Bold)
)

val ParastooFamily = FontFamily(
    Font(R.font.parastoo_regular, FontWeight.Normal),
    Font(R.font.parastoo_regular, FontWeight.Medium),
    Font(R.font.parastoo_bold, FontWeight.SemiBold),
    Font(R.font.parastoo_bold, FontWeight.Bold)
)

val NahidFamily = FontFamily(
    Font(R.font.nahid_regular, FontWeight.Normal),
    Font(R.font.nahid_regular, FontWeight.Medium),
    Font(R.font.nahid_regular, FontWeight.SemiBold),
    Font(R.font.nahid_regular, FontWeight.Bold)
)

val LateefFamily = FontFamily(
    Font(R.font.lateef_regular, FontWeight.Normal),
    Font(R.font.lateef_regular, FontWeight.Medium),
    Font(R.font.lateef_bold, FontWeight.SemiBold),
    Font(R.font.lateef_bold, FontWeight.Bold)
)

val ScheherazadeFamily = FontFamily(
    Font(R.font.scheherazade_regular, FontWeight.Normal),
    Font(R.font.scheherazade_regular, FontWeight.Medium),
    Font(R.font.scheherazade_bold, FontWeight.SemiBold),
    Font(R.font.scheherazade_bold, FontWeight.Bold)
)

val MarkaziFamily = FontFamily(
    Font(R.font.markazi_regular, FontWeight.Normal),
    Font(R.font.markazi_regular, FontWeight.Medium),
    Font(R.font.markazi_bold, FontWeight.SemiBold),
    Font(R.font.markazi_bold, FontWeight.Bold)
)

val ReemKufiFamily = FontFamily(
    Font(R.font.reem_kufi_regular, FontWeight.Normal),
    Font(R.font.reem_kufi_regular, FontWeight.Medium),
    Font(R.font.reem_kufi_bold, FontWeight.SemiBold),
    Font(R.font.reem_kufi_bold, FontWeight.Bold)
)

val HarmattanFamily = FontFamily(
    Font(R.font.harmattan_regular, FontWeight.Normal),
    Font(R.font.harmattan_regular, FontWeight.Medium),
    Font(R.font.harmattan_bold, FontWeight.SemiBold),
    Font(R.font.harmattan_bold, FontWeight.Bold)
)

val GulzarFamily = FontFamily(
    Font(R.font.gulzar_regular, FontWeight.Normal),
    Font(R.font.gulzar_regular, FontWeight.Medium),
    Font(R.font.gulzar_regular, FontWeight.SemiBold),
    Font(R.font.gulzar_regular, FontWeight.Bold)
)


val DoranFamily = FontFamily(
    Font(R.font.doran_regular, FontWeight.Normal),
    Font(R.font.doran_regular, FontWeight.Medium),
    Font(R.font.doran_regular, FontWeight.SemiBold),
    Font(R.font.doran_regular, FontWeight.Bold)
)

val HastiFamily = FontFamily(
    Font(R.font.hasti_heavy, FontWeight.Normal),
    Font(R.font.hasti_heavy, FontWeight.Medium),
    Font(R.font.hasti_heavy, FontWeight.SemiBold),
    Font(R.font.hasti_heavy, FontWeight.Bold)
)

val IbmPlexFamily = FontFamily(
    Font(R.font.ibm_plex_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_regular, FontWeight.Medium),
    Font(R.font.ibm_plex_regular, FontWeight.SemiBold),
    Font(R.font.ibm_plex_regular, FontWeight.Bold)
)


val IrNazliFamily = FontFamily(
    Font(R.font.irnazli_regular, FontWeight.Normal),
    Font(R.font.irnazli_regular, FontWeight.Medium),
    Font(R.font.irnazli_regular, FontWeight.SemiBold),
    Font(R.font.irnazli_regular, FontWeight.Bold)
)

val BNazliFamily = FontFamily(
    Font(R.font.bnazli_regular, FontWeight.Normal),
    Font(R.font.bnazli_regular, FontWeight.Medium),
    Font(R.font.bnazli_regular, FontWeight.SemiBold),
    Font(R.font.bnazli_regular, FontWeight.Bold)
)

val ManshoorFamily = FontFamily(
    Font(R.font.manshoor_regular, FontWeight.Normal),
    Font(R.font.manshoor_regular, FontWeight.Medium),
    Font(R.font.manshoor_regular, FontWeight.SemiBold),
    Font(R.font.manshoor_regular, FontWeight.Bold)
)

val MiremadFamily = FontFamily(
    Font(R.font.miremad_regular, FontWeight.Normal),
    Font(R.font.miremad_regular, FontWeight.Medium),
    Font(R.font.miremad_regular, FontWeight.SemiBold),
    Font(R.font.miremad_regular, FontWeight.Bold)
)


val NianFamily = FontFamily(
    Font(R.font.nian_regular, FontWeight.Normal),
    Font(R.font.nian_regular, FontWeight.Medium),
    Font(R.font.nian_regular, FontWeight.SemiBold),
    Font(R.font.nian_regular, FontWeight.Bold)
)

val NoorNazliFamily = FontFamily(
    Font(R.font.noor_nazli_regular, FontWeight.Normal),
    Font(R.font.noor_nazli_regular, FontWeight.Medium),
    Font(R.font.noor_nazli_regular, FontWeight.SemiBold),
    Font(R.font.noor_nazli_regular, FontWeight.Bold)
)

val OnFamily = FontFamily(
    Font(R.font.on_regular, FontWeight.Normal),
    Font(R.font.on_regular, FontWeight.Medium),
    Font(R.font.on_regular, FontWeight.SemiBold),
    Font(R.font.on_regular, FontWeight.Bold)
)

val ParsaFamily = FontFamily(
    Font(R.font.parsa_regular, FontWeight.Normal),
    Font(R.font.parsa_regular, FontWeight.Medium),
    Font(R.font.parsa_regular, FontWeight.SemiBold),
    Font(R.font.parsa_regular, FontWeight.Bold)
)

val RayFamily = FontFamily(
    Font(R.font.ray_regular, FontWeight.Normal),
    Font(R.font.ray_regular, FontWeight.Medium),
    Font(R.font.ray_regular, FontWeight.SemiBold),
    Font(R.font.ray_regular, FontWeight.Bold)
)

val KaraFamily = FontFamily(
    Font(R.font.kara_regular, FontWeight.Normal),
    Font(R.font.kara_regular, FontWeight.Medium),
    Font(R.font.kara_regular, FontWeight.SemiBold),
    Font(R.font.kara_regular, FontWeight.Bold)
)

val ToodehFamily = FontFamily(
    Font(R.font.toodeh_regular, FontWeight.Normal),
    Font(R.font.toodeh_regular, FontWeight.Medium),
    Font(R.font.toodeh_regular, FontWeight.SemiBold),
    Font(R.font.toodeh_regular, FontWeight.Bold)
)

val AbarFamily = FontFamily(
    Font(R.font.abar_regular, FontWeight.Normal),
    Font(R.font.abar_regular, FontWeight.Medium),
    Font(R.font.abar_regular, FontWeight.SemiBold),
    Font(R.font.abar_regular, FontWeight.Bold)
)

fun fontFamilyForStyle(fontStyle: AppFontStyle): FontFamily = when (fontStyle) {
    AppFontStyle.VAZIRMATN -> VazirmatnFamily
    AppFontStyle.ESTEDAD -> EstedadFamily
    AppFontStyle.SAHEL -> SahelFamily
    AppFontStyle.SAMIM -> SamimFamily
    AppFontStyle.AMIRI -> AmiriFamily
    AppFontStyle.SHABNAM -> ShabnamFamily
    AppFontStyle.LALEZAR -> LalezarFamily
    AppFontStyle.NOTO_SANS -> NotoSansArabicFamily
    AppFontStyle.KUFI -> NotoKufiFamily
    AppFontStyle.NASKH -> NotoNaskhFamily
    AppFontStyle.NASTALIQ -> NotoNastaliqFamily
    AppFontStyle.LITERARY_SERIF -> NotoNaskhFamily
    AppFontStyle.AIRY_WIDE -> VazirmatnFamily
    AppFontStyle.CLEAN_SANS -> FontFamily.SansSerif
    AppFontStyle.TANHA -> TanhaFamily
    AppFontStyle.GANDOM -> GandomFamily
    AppFontStyle.PARASTOO -> ParastooFamily
    AppFontStyle.NAHID -> NahidFamily
    AppFontStyle.LATEEF -> LateefFamily
    AppFontStyle.SCHEHERAZADE -> ScheherazadeFamily
    AppFontStyle.MARKAZI -> MarkaziFamily
    AppFontStyle.REEM_KUFI -> ReemKufiFamily
    AppFontStyle.HARMATTAN -> HarmattanFamily
    AppFontStyle.GULZAR -> GulzarFamily
    AppFontStyle.DORAN -> DoranFamily
    AppFontStyle.HASTI -> HastiFamily
    AppFontStyle.IBM_PLEX -> IbmPlexFamily
    AppFontStyle.IRNAZLI -> IrNazliFamily
    AppFontStyle.B_NAZLI -> BNazliFamily
    AppFontStyle.MANSHOOR -> ManshoorFamily
    AppFontStyle.MIREMAD -> MiremadFamily
    AppFontStyle.NIAN -> NianFamily
    AppFontStyle.NOOR_NAZLI -> NoorNazliFamily
    AppFontStyle.ON -> OnFamily
    AppFontStyle.PARSA -> ParsaFamily
    AppFontStyle.RAY -> RayFamily
    AppFontStyle.KARA -> KaraFamily
    AppFontStyle.TOODEH -> ToodehFamily
    AppFontStyle.ABAR -> AbarFamily
}

@Composable
fun cardContainerColor(defaultColor: Color = MaterialTheme.colorScheme.surface): Color {
    return when (LocalCardStyle.current) {
        CardVisualStyle.TINTED -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.44f)
        CardVisualStyle.BORDERED -> defaultColor
        CardVisualStyle.ELEVATED -> defaultColor
    }
}

@Composable
fun cardBorderStroke(): BorderStroke? {
    return when (LocalCardStyle.current) {
        CardVisualStyle.BORDERED -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
        CardVisualStyle.TINTED -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
        CardVisualStyle.ELEVATED -> null
    }
}

@Composable
fun cardShadowElevation(): Dp {
    return if (LocalCardStyle.current == CardVisualStyle.ELEVATED) 5.dp else 0.dp
}

val LocalCardCornerDp = compositionLocalOf { 20 }
val LocalCardStyle = compositionLocalOf { CardVisualStyle.ELEVATED }
val LocalCompactMode = compositionLocalOf { false }
val LocalLayoutDensity = compositionLocalOf { LayoutDensity.BALANCED }
val LocalSectionGapDp = compositionLocalOf { 12.dp }
val LocalCardPadDp = compositionLocalOf { 14.dp }
val LocalIsDarkTheme = compositionLocalOf { false }

private fun opticalFontSizeMultiplier(fontStyle: AppFontStyle): Float = when (fontStyle) {
    // Fonts with noticeably smaller Persian x-height/cap-height or taller vertical bounds
    AppFontStyle.PARSA -> 1.18f
    AppFontStyle.ON -> 1.16f
    AppFontStyle.NOOR_NAZLI -> 1.14f
    AppFontStyle.MIREMAD -> 1.14f
    AppFontStyle.NASTALIQ, AppFontStyle.GULZAR -> 1.14f
    AppFontStyle.IRNAZLI, AppFontStyle.B_NAZLI -> 1.10f
    AppFontStyle.LATEEF, AppFontStyle.SCHEHERAZADE -> 1.12f
    AppFontStyle.NOTO_SANS, AppFontStyle.NASKH, AppFontStyle.LITERARY_SERIF, AppFontStyle.AMIRI -> 1.08f
    AppFontStyle.DORAN, AppFontStyle.NIAN, AppFontStyle.KARA, AppFontStyle.TOODEH -> 1.08f
    AppFontStyle.MANSHOOR, AppFontStyle.RAY, AppFontStyle.ABAR -> 1.06f
    AppFontStyle.HASTI -> 1.04f
    AppFontStyle.IBM_PLEX, AppFontStyle.TANHA, AppFontStyle.GANDOM, AppFontStyle.PARASTOO, AppFontStyle.NAHID -> 1.05f
    AppFontStyle.MARKAZI, AppFontStyle.REEM_KUFI, AppFontStyle.HARMATTAN -> 1.08f
    else -> 1.0f
}

private fun scaledTypography(scale: Float, fontStyle: AppFontStyle): Typography {
    val family = fontFamilyForStyle(fontStyle)
    val opt = opticalFontSizeMultiplier(fontStyle)
    val s = (scale * opt).coerceIn(0.85f, 1.38f)
    val ls = if (fontStyle == AppFontStyle.AIRY_WIDE) 0.45.sp else 0.sp
    val lhMul = when (fontStyle) {
        AppFontStyle.NASTALIQ, AppFontStyle.GULZAR -> 1.42f
        AppFontStyle.MIREMAD -> 1.28f
        AppFontStyle.AIRY_WIDE, AppFontStyle.LITERARY_SERIF, AppFontStyle.NASKH, AppFontStyle.AMIRI, AppFontStyle.SAMIM, AppFontStyle.LATEEF, AppFontStyle.SCHEHERAZADE -> 1.16f
        else -> 1.04f
    }

    return Typography(
        headlineMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = (22f * s).sp, lineHeight = (30f * s * lhMul).sp, letterSpacing = ls),
        titleLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = (18.5f * s).sp, lineHeight = (26.5f * s * lhMul).sp, letterSpacing = ls),
        titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = (15.5f * s).sp, lineHeight = (22.5f * s * lhMul).sp, letterSpacing = ls),
        titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = (14f * s).sp, lineHeight = (20f * s * lhMul).sp, letterSpacing = ls),
        bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = (15.5f * s).sp, lineHeight = (24f * s * lhMul).sp, letterSpacing = ls),
        bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = (14f * s).sp, lineHeight = (21f * s * lhMul).sp, letterSpacing = ls),
        bodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = (12f * s).sp, lineHeight = (18f * s * lhMul).sp, letterSpacing = ls),
        labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = (13.5f * s).sp, letterSpacing = ls),
        labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = (11.5f * s).sp, letterSpacing = ls),
        labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = (10.5f * s).sp, letterSpacing = ls)
    )
}

@Composable
fun RoozNegarTheme(
    palette: AppThemePalette = AppThemePalette.TERRACOTTA,
    darkMode: Boolean = false,
    fontScale: Float = 1.0f,
    fontStyle: AppFontStyle = AppFontStyle.VAZIRMATN,
    cardCornerDp: Int = 20,
    cardStyle: CardVisualStyle = CardVisualStyle.ELEVATED,
    compactMode: Boolean = false,
    layoutDensity: LayoutDensity = LayoutDensity.BALANCED,
    surfaceWarmth: SurfaceWarmth = SurfaceWarmth.WARM,
    content: @Composable () -> Unit
) {
    val primaryColor = Color(palette.primaryHex)
    val accentColor = Color(palette.accentHex)
    val isCharcoal = palette == AppThemePalette.CHARCOAL

    val colors = if (darkMode) {
        val bg = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFF151210)
            SurfaceWarmth.NEUTRAL -> Color(0xFF121315)
            SurfaceWarmth.COOL -> Color(0xFF0C0F14)
        }
        val surf = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFF211C18)
            SurfaceWarmth.NEUTRAL -> Color(0xFF1C1E22)
            SurfaceWarmth.COOL -> Color(0xFF151A22)
        }
        val surfVar = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFF2D2620)
            SurfaceWarmth.NEUTRAL -> Color(0xFF262930)
            SurfaceWarmth.COOL -> Color(0xFF1E2530)
        }
        val onSurf = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFFF5EFE8)
            else -> Color(0xFFF3F4F6)
        }
        val outlineCol = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFF3A312A)
            SurfaceWarmth.NEUTRAL -> Color(0xFF30343C)
            SurfaceWarmth.COOL -> Color(0xFF27303D)
        }
        val darkPrimaryContainer = Color(
            red = surf.red * 0.78f + primaryColor.red * 0.22f,
            green = surf.green * 0.78f + primaryColor.green * 0.22f,
            blue = surf.blue * 0.78f + primaryColor.blue * 0.22f,
            alpha = 1f
        )
        val darkOnSurfVar = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFFBEB2A6)
            SurfaceWarmth.NEUTRAL -> Color(0xFFB5B9C0)
            SurfaceWarmth.COOL -> Color(0xFFABB7C6)
        }
        darkColorScheme(
            primary = if (isCharcoal) Color(0xFFEBE4DC) else accentColor,
            onPrimary = if (isCharcoal) Color(0xFF1A1613) else Color(0xFF12100E),
            primaryContainer = if (isCharcoal) surfVar else darkPrimaryContainer,
            onPrimaryContainer = if (isCharcoal) onSurf else accentColor,
            secondary = if (isCharcoal) Color(0xFFB5ABA1) else accentColor,
            onSecondary = Color(0xFF12100E),
            background = bg,
            onBackground = onSurf,
            surface = surf,
            onSurface = onSurf,
            surfaceVariant = surfVar,
            onSurfaceVariant = darkOnSurfVar,
            surfaceContainerLowest = bg,
            surfaceContainerLow = bg,
            surfaceContainer = surf,
            surfaceContainerHigh = surfVar,
            surfaceContainerHighest = surfVar,
            outline = outlineCol,
            outlineVariant = outlineCol.copy(alpha = 0.65f)
        )
    } else {
        val bg = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFFFAF6F0)
            SurfaceWarmth.NEUTRAL -> Color(0xFFF6F5F2)
            SurfaceWarmth.COOL -> Color(0xFFF4F6F8)
        }
        val surf = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFFFFFDF9)
            SurfaceWarmth.NEUTRAL -> Color(0xFFFFFFFF)
            SurfaceWarmth.COOL -> Color(0xFFFFFFFF)
        }
        val surfVar = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFFF1EAE0)
            SurfaceWarmth.NEUTRAL -> Color(0xFFECEAE6)
            SurfaceWarmth.COOL -> Color(0xFFE9EDF2)
        }
        val onSurf = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFF221C17)
            else -> Color(0xFF18181B)
        }
        val onSurfVar = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFF72655A)
            else -> Color(0xFF6B7280)
        }
        val outlineCol = when (surfaceWarmth) {
            SurfaceWarmth.WARM -> Color(0xFFE6DDD1)
            SurfaceWarmth.NEUTRAL -> Color(0xFFE2DFDA)
            SurfaceWarmth.COOL -> Color(0xFFDDE3EA)
        }
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = if (isCharcoal) surfVar else primaryColor.copy(alpha = 0.12f),
            onPrimaryContainer = primaryColor,
            secondary = accentColor,
            background = bg,
            surface = surf,
            onSurface = onSurf,
            surfaceVariant = surfVar,
            onSurfaceVariant = onSurfVar,
            outline = outlineCol
        )
    }

    val sectionGap = when (layoutDensity) {
        LayoutDensity.COZY -> 15.dp
        LayoutDensity.BALANCED -> 11.dp
        LayoutDensity.COMPACT -> 8.dp
    }
    val cardPad = when (layoutDensity) {
        LayoutDensity.COZY -> 16.dp
        LayoutDensity.BALANCED -> 14.dp
        LayoutDensity.COMPACT -> 10.dp
    }

    CompositionLocalProvider(
        LocalCardCornerDp provides cardCornerDp,
        LocalCardStyle provides cardStyle,
        LocalCompactMode provides (compactMode || layoutDensity == LayoutDensity.COMPACT),
        LocalLayoutDensity provides layoutDensity,
        LocalSectionGapDp provides sectionGap,
        LocalCardPadDp provides cardPad,
        LocalIsDarkTheme provides darkMode
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = scaledTypography(fontScale.coerceIn(0.85f, 1.2f), fontStyle),
            content = content
        )
    }
}
