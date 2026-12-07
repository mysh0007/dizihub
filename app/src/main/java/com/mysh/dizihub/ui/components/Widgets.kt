package com.mysh.dizihub.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mysh.dizihub.ui.theme.Brand
import com.mysh.dizihub.ui.theme.BrandDeep
import com.mysh.dizihub.ui.theme.BrandLight
import com.mysh.dizihub.ui.theme.CardBg
import com.mysh.dizihub.ui.theme.GlassStroke
import com.mysh.dizihub.ui.theme.OnBrand
import com.mysh.dizihub.ui.theme.TextMuted
import com.mysh.dizihub.ui.theme.TextPrimary
import com.mysh.dizihub.ui.theme.TextSecondary

/** عنصر تنقّل بشريط جانبي: أيقونة + عنوان + مؤشّر نشِط برتقالي. */
@Composable
fun NavItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: AppIcon? = null,
    showLabel: Boolean = true
) {
    var focused by remember { mutableStateOf(false) }
    val background = when {
        focused -> Brand.copy(alpha = 0.24f)
        selected -> Brand.copy(alpha = 0.14f)
        else -> Color.Transparent
    }
    val foreground by animateColorAsState(
        targetValue = if (focused || selected) BrandLight else TextSecondary,
        label = "navColor"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .then(if (focused) Modifier.border(1.5.dp, BrandLight, RoundedCornerShape(12.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = if (showLabel) 12.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (showLabel) Arrangement.Start else Arrangement.Center
    ) {
        if (icon != null) {
            Box(Modifier.width(28.dp), contentAlignment = Alignment.Center) {
                AppGlyph(icon, tint = foreground, dimension = 21.dp)
            }
        }
        if (showLabel) {
            Text(
                label,
                color = foreground,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 10.dp)
            )
        }
    }
}

@Composable
fun ActionRow(
    title: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(14.dp))
            .background(if (focused) Brand.copy(alpha = 0.16f) else Color(0x14FFFFFF))
            .then(if (focused) Modifier.border(1.5.dp, BrandLight, RoundedCornerShape(14.dp)) else Modifier.border(1.dp, GlassStroke, RoundedCornerShape(14.dp)))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            color = if (accent) BrandLight else TextPrimary
        )
        if (value != null) {
            Text(value, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

/** الزر الأساسي: تدرّج برتقالي + هالة عند التركيز. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: AppIcon? = null
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(BrandLight, BrandDeep)))
            .then(if (focused) Modifier.border(2.dp, Color.White, RoundedCornerShape(12.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 26.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            AppGlyph(icon, tint = OnBrand, dimension = 18.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, color = OnBrand)
    }
}

/** الزر الثانوي: زجاجي شفّاف بحدود بيضاء. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: AppIcon? = null
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(12.dp))
            .background(if (focused) Color(0x33FFFFFF) else Color(0x1AFFFFFF))
            .border(1.5.dp, if (focused) BrandLight else GlassStroke, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            AppGlyph(icon, tint = TextPrimary, dimension = 17.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
    }
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String? = null,
    onRetry: (() -> Unit)? = null,
    icon: AppIcon = AppIcon.TV
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .width(78.dp)
                .height(78.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0x14FFFFFF))
                .border(1.dp, GlassStroke, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            AppGlyph(icon, tint = BrandLight, dimension = 34.dp)
        }
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            modifier = Modifier.padding(top = 18.dp)
        )
        if (subtitle != null) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        if (onRetry != null) {
            PrimaryButton("إعادة المحاولة", onClick = onRetry, modifier = Modifier.padding(top = 22.dp))
        }
    }
}

/** حالة تحميل بهيكل عظمي (Shimmer) بدل نص عادي. */
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 20.dp)) {
        ShimmerBox(Modifier.width(180.dp).height(26.dp), RoundedCornerShape(8.dp))
        Row(
            Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            repeat(6) {
                ShimmerBox(Modifier.width(140.dp).aspectRatio(0.68f))
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 26.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            repeat(6) {
                ShimmerBox(Modifier.width(200.dp).aspectRatio(1.7f))
            }
        }
    }
}

/** صف أفقي قابل للتمرير مع حشوة جانبية موحّدة. */
@Composable
fun RowScaffold(content: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().fillMaxHeight(0.42f), content = { content() })
}

@Composable
fun Dot(active: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .width(if (active) 20.dp else 7.dp)
            .height(7.dp)
            .clip(RoundedCornerShape(50))
            .background(if (active) BrandLight else Color(0x4DFFFFFF))
    )
}

@Composable
fun DividerLine(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(Color(0x14FFFFFF)))
}

@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted, modifier = Modifier.width(140.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
