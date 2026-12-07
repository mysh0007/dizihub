package com.mysh.dizihub.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mysh.dizihub.R

/* ===== لوحة الهوية السينمائية DiziHub ===== */

val BackgroundDeep = Color(0xFF090D16)
val Background = Color(0xFF0F172A)
val SurfaceBase = Color(0xFF131C2E)
val CardBg = SurfaceBase
val CardBgAlt = Color(0xFF1B2436)

val GlassFill = Color(0x1AFFFFFF)
val GlassStroke = Color(0x26FFFFFF)

val Brand = Color(0xFFF97316)
val BrandLight = Color(0xFFFB923C)
val BrandDeep = Color(0xFFEA580C)
val OnBrand = Color(0xFFFFFFFF)

val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

val FocusRing = BrandLight
val Danger = Color(0xFFEF4444)
val Success = Color(0xFF22C55E)

val BrandBrush = Brush.linearGradient(listOf(BrandDeep, Brand, BrandLight))
val AppBgBrush = Brush.verticalGradient(
    listOf(BackgroundDeep, Background, BackgroundDeep, BackgroundDeep)
)
val CardGlassBrush = Brush.verticalGradient(listOf(Color(0x1FFFFFFF), Color(0x0AFFFFFF)))

fun posterScrim(): Brush = Brush.verticalGradient(
    listOf(Color(0x00000000), Color(0x66000000), Color(0xE6000000))
)

/**
 * تعتيم أفقي للبانر الرئيسي. الواجهة عربية (RTL) والنص يقع يمين الشاشة،
 * لذلك يكون التعتيم أقوى على اليمين ويتلاشى باتجاه اليسار.
 */
fun heroScrim(): Brush = Brush.horizontalGradient(
    0f to Color.Transparent,
    0.25f to BackgroundDeep.copy(alpha = 0.25f),
    0.55f to BackgroundDeep.copy(alpha = 0.70f),
    1f to BackgroundDeep.copy(alpha = 0.96f)
)

private val Cairo = FontFamily(Font(R.font.cairo, FontWeight.Normal))

private val DiziTypography = Typography(
    displayLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 44.sp, letterSpacing = (-1).sp),
    displaySmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 34.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 26.sp),
    headlineSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 15.sp),
    labelMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Medium, fontSize = 11.sp)
)

private val DiziScheme = darkColorScheme(
    primary = Brand,
    onPrimary = OnBrand,
    primaryContainer = BrandDeep,
    background = BackgroundDeep,
    onBackground = TextPrimary,
    surface = SurfaceBase,
    onSurface = TextPrimary,
    surfaceVariant = CardBgAlt,
    onSurfaceVariant = TextSecondary,
    secondary = BrandLight,
    onSecondary = OnBrand,
    error = Danger
)

/** خلفية سينمائية: تدرّج داكن عميق + هالات ضوئية ناعمة (Radial Glow). */
@Composable
fun CinematicBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBgBrush)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(Brand.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.80f, -size.height * 0.15f),
                        radius = size.minDimension * 1.05f
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF1D4ED8).copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.05f, size.height * 1.05f),
                        radius = size.minDimension * 1.15f
                    )
                )
            },
        content = content
    )
}

@Composable
fun DiziHubTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DiziScheme,
        typography = DiziTypography,
        content = content
    )
}
