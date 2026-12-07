package com.mysh.dizihub.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.mysh.dizihub.data.Series
import com.mysh.dizihub.ui.theme.BackgroundDeep
import com.mysh.dizihub.ui.theme.Brand
import com.mysh.dizihub.ui.theme.BrandDeep
import com.mysh.dizihub.ui.theme.BrandLight
import com.mysh.dizihub.ui.theme.CardBg
import com.mysh.dizihub.ui.theme.CardBgAlt
import com.mysh.dizihub.ui.theme.FocusRing
import com.mysh.dizihub.ui.theme.GlassStroke
import com.mysh.dizihub.ui.theme.OnBrand
import com.mysh.dizihub.ui.theme.TextMuted
import com.mysh.dizihub.ui.theme.TextPrimary
import com.mysh.dizihub.ui.theme.TextSecondary
import com.mysh.dizihub.ui.theme.posterScrim

/** سطح تفاعلي: تكبير ناعم + هالة برتقالية + حدّ مضيء عند التركيز (D-Pad). */
@Composable
fun FocusableCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    onClick: () -> Unit,
    content: @Composable (focused: Boolean) -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMediumLow),
        label = "focusScale"
    )
    val borderWidth by animateDpAsState(if (focused) 2.dp else 1.dp, label = "focusBorder")
    val glow by animateDpAsState(if (focused) 24.dp else 0.dp, label = "focusGlow")
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(glow, shape, clip = false, ambientColor = BrandDeep, spotColor = BrandLight)
            .onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .background(CardBg)
            .border(borderWidth, if (focused) FocusRing else GlassStroke, shape)
            .clickable(onClick = onClick)
    ) {
        content(focused)
    }
}

/** صورة بوستر مع Shimmer أثناء التحميل وبديل أنيق عند الفشل. */
@Composable
fun PosterImage(
    url: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp)
) {
    if (url.isBlank()) {
        PosterPlaceholder(modifier.clip(shape))
        return
    }
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(url)
            .crossfade(240)
            .build(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(shape),
        loading = { ShimmerBox(Modifier.fillMaxSize(), shape) },
        error = { PosterPlaceholder(Modifier.fillMaxSize()) }
    )
}

@Composable
fun PosterPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier.background(Brush.verticalGradient(listOf(CardBgAlt, CardBg, BackgroundDeep))),
        contentAlignment = Alignment.Center
    ) {
        AppGlyph(AppIcon.TV, tint = TextMuted.copy(alpha = 0.55f), dimension = 32.dp)
    }
}

@Composable
fun PosterScrim(modifier: Modifier = Modifier) {
    Box(modifier.background(posterScrim()))
}

@Composable
fun Badge(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Brand)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = OnBrand)
    }
}

/** شريحة معلومات زجاجية (سنة • تصنيف • تقييم). */
@Composable
fun MetaChip(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x1FFFFFFF))
            .border(1.dp, GlassStroke, RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

/** عنوان قسم بشريط برتقالي رقيق + سطر فرعي اختياري. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 22.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(4.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.verticalGradient(listOf(BrandLight, BrandDeep)))
            )
            Box(Modifier.padding(start = 10.dp)) {
                androidx.compose.foundation.layout.Column {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    if (subtitle != null) {
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
        trailing?.invoke()
    }
}

fun formatClock(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSeconds = ms / 1000
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

fun seriesSubtitle(series: Series): String =
    series.info.ifBlank { series.genres.joinToString(" • ") }
