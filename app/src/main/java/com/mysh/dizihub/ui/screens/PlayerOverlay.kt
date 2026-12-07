package com.mysh.dizihub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mysh.dizihub.data.Episode
import com.mysh.dizihub.ui.components.formatClock
import com.mysh.dizihub.ui.theme.Brand
import com.mysh.dizihub.ui.theme.BrandDeep
import com.mysh.dizihub.ui.theme.GlassStroke
import com.mysh.dizihub.ui.theme.OnBrand
import com.mysh.dizihub.ui.theme.TextMuted
import com.mysh.dizihub.ui.theme.TextSecondary

@Composable
fun PlayerOverlay(
    seriesTitle: String,
    episode: Episode?,
    episodeIndex: Int,
    totalEpisodes: Int,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    showOverlay: Boolean,
    showServers: Boolean,
    serverFocus: Int,
    servers: List<String>,
    serverIndex: Int,
    loading: Boolean,
    errorText: String?
) {
    Box(Modifier.fillMaxSize()) {
        if (loading) {
            Column(
                Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Brand, strokeWidth = 3.dp)
                Text(
                    "جارٍ تجهيز السيرفرات…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
        }

        errorText?.let { text ->
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 26.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xE6B91C1C), Color(0xE6991B1B))))
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            ) {
                Text(text, color = Color.White, style = MaterialTheme.typography.bodyMedium)
            }
        }

        if (showOverlay && !showServers) {
            // الشريط العلوي
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color(0xD9000000), Color(0x66000000), Color.Transparent))
                    )
                    .padding(start = 34.dp, end = 34.dp, top = 24.dp, bottom = 42.dp)
            ) {
                Text(
                    episode?.seriesTitle?.ifBlank { seriesTitle } ?: seriesTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Row(
                    Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(BrandDeep, Brand)))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "الحلقة ${episodeIndex + 1} من $totalEpisodes",
                            style = MaterialTheme.typography.labelMedium,
                            color = OnBrand
                        )
                    }
                    Text(
                        episode?.title ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // الشريط السفلي
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000), Color(0xF2000000)))
                    )
                    .padding(start = 34.dp, end = 34.dp, top = 60.dp, bottom = 26.dp)
            ) {
                val fraction = if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x33FFFFFF))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(BrandDeep, Brand)))
                    )
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${formatClock(positionMs)} / ${formatClock(durationMs)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isPlaying) "▶ قيد التشغيل" else "⏸ متوقّف",
                            style = MaterialTheme.typography.labelMedium,
                            color = Brand
                        )
                        if (servers.isNotEmpty()) {
                            Text(
                                "• ${servers.getOrNull(serverIndex).orEmpty()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
                Text(
                    "OK تشغيل/إيقاف   •   ◀ ▶ تقديم 10 ثوانٍ   •   ▲ السيرفرات   •   رجوع للخروج",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }

        if (showServers) {
            Box(
                Modifier.fillMaxSize().background(Color(0xC7000000)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    Modifier
                        .widthIn(min = 420.dp, max = 560.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xF20C1220))
                        .padding(26.dp)
                ) {
                    Text(
                        "السيرفرات المتاحة",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        "اختر سيرفراً بديلاً إذا توقّف التشغيل",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                    )
                    servers.forEachIndexed { i, name ->
                        val focused = i == serverFocus
                        val active = i == serverIndex
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (focused) Brush.horizontalGradient(listOf(BrandDeep, Brand)) else Brush.horizontalGradient(listOf(Color(0x14FFFFFF), Color(0x14FFFFFF))))
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${i + 1}. $name",
                                color = if (focused) OnBrand else Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (active) {
                                Text(
                                    "الحالي",
                                    color = if (focused) OnBrand else Brand,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                    if (servers.isEmpty()) {
                        Text(
                            "لا توجد سيرفرات لهذه الحلقة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Box(Modifier.fillMaxWidth().padding(top = 14.dp).height(1.dp).background(GlassStroke))
                    Text(
                        "OK للاختيار   •   رجوع للإلغاء",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }
}
