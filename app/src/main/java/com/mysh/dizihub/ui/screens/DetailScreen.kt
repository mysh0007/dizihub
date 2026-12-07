package com.mysh.dizihub.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mysh.dizihub.data.AppContainer
import com.mysh.dizihub.data.Episode
import com.mysh.dizihub.data.Series
import com.mysh.dizihub.ui.components.AppIcon
import com.mysh.dizihub.ui.components.AppGlyph
import com.mysh.dizihub.ui.components.FocusableCard
import com.mysh.dizihub.ui.components.LoadingState
import com.mysh.dizihub.ui.components.MetaChip
import com.mysh.dizihub.ui.components.PlayBubble
import com.mysh.dizihub.ui.components.PosterImage
import com.mysh.dizihub.ui.components.PosterScrim
import com.mysh.dizihub.ui.components.PrimaryButton
import com.mysh.dizihub.ui.components.ProgressLine
import com.mysh.dizihub.ui.components.SecondaryButton
import com.mysh.dizihub.ui.components.SectionHeader
import com.mysh.dizihub.ui.theme.BackgroundDeep
import com.mysh.dizihub.ui.theme.Brand
import com.mysh.dizihub.ui.theme.TextMuted
import com.mysh.dizihub.ui.theme.TextPrimary
import com.mysh.dizihub.ui.theme.TextSecondary

@Composable
fun DetailScreen(
    container: AppContainer,
    initial: Series,
    isFavorite: Boolean,
    onToggleFavorite: (Series) -> Unit,
    onPlayEpisode: (Series, List<Episode>, Int) -> Unit,
    onBack: () -> Unit,
    progressMap: Map<String, Float> = emptyMap()
) {
    BackHandler(onBack = onBack)

    var series by remember { mutableStateOf(initial) }
    var episodes by remember { mutableStateOf<List<Episode>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(initial.id) {
        series = runCatching { container.content.seriesDetail(initial.id) }.getOrDefault(initial)
        episodes = runCatching { container.content.seriesEpisodes(initial.id) }.getOrDefault(emptyList())
        loading = false
    }

    // أول حلقة بدأها المستخدم ولم يكملها — يتحوّل زر التشغيل إلى "متابعة".
    val resumeItem = episodes.withIndex().firstOrNull { (_, ep) ->
        val p = progressMap[ep.id] ?: 0f
        p > 0.02f && p < 0.96f
    }

    Box(Modifier.fillMaxSize()) {
        // خلفية سينمائية من البوستر نفسه
        PosterImage(series.poster, Modifier.fillMaxSize(), RectangleShape)
        Box(Modifier.fillMaxSize().background(Color(0xD9070B14)))
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    listOf(Color(0xF2070B14), Color(0xD9070B14), Color(0xB3070B14))
                )
            )
        )

        Row(Modifier.fillMaxSize().padding(28.dp)) {
            Column(Modifier.width(300.dp)) {
                PosterImage(
                    series.poster,
                    Modifier.fillMaxWidth().height(438.dp),
                    androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
                )
                PrimaryButton(
                    text = if (resumeItem != null) "متابعة الحلقة ${resumeItem.value.number.takeIf { it > 0 } ?: (resumeItem.index + 1)}" else "تشغيل الآن",
                    onClick = {
                        if (episodes.isNotEmpty()) {
                            onPlayEpisode(series, episodes, resumeItem?.index ?: 0)
                        }
                    },
                    icon = AppIcon.PLAY,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                )
                SecondaryButton(
                    text = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
                    onClick = { onToggleFavorite(series) },
                    icon = if (isFavorite) AppIcon.CHECK else AppIcon.PLUS,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                )
            }

            Spacer(Modifier.width(30.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    series.title.ifBlank { initial.title },
                    style = MaterialTheme.typography.displayLarge,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    Modifier.padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    series.info.split("•").map { it.trim() }.filter { it.isNotBlank() }.take(3).forEach {
                        MetaChip(it)
                    }
                    if (series.rating.isNotBlank()) MetaChip("⭐ ${series.rating}")
                    series.genres.take(2).forEach { MetaChip(it) }
                }
                if (series.story.isNotBlank()) {
                    Text(
                        series.story,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                }

                SectionHeader(
                    "الحلقات",
                    subtitle = if (episodes.isEmpty()) "جارٍ الجلب…" else "${episodes.size} حلقة"
                )

                if (loading) {
                    LoadingState()
                } else if (episodes.isEmpty()) {
                    Text(
                        "لا توجد حلقات متاحة لهذا المسلسل حالياً",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                } else {
                    Box(Modifier.fillMaxWidth().weight(1f)) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            itemsIndexed(episodes, key = { _, ep -> ep.id }) { index, ep ->
                                EpisodeTile(
                                    episode = ep,
                                    index = index,
                                    progress = progressMap[ep.id],
                                    onClick = { onPlayEpisode(series, episodes, index) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeTile(
    episode: Episode,
    index: Int,
    progress: Float?,
    onClick: () -> Unit
) {
    val number = episode.number.takeIf { it > 0 } ?: (index + 1)
    FocusableCard(
        modifier = Modifier.fillMaxWidth().height(92.dp),
        shape = RoundedCornerShape(14.dp),
        onClick = onClick
    ) { focused ->
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.width(142.dp).fillMaxHeight()) {
                PosterImage(episode.poster, Modifier.fillMaxSize(), RectangleShape)
                PosterScrim(Modifier.fillMaxSize())
                PlayBubble(Modifier.align(Alignment.Center))
                if (progress != null && progress > 0f) {
                    ProgressLine(progress, Modifier.align(Alignment.BottomCenter))
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "الحلقة $number",
                    style = MaterialTheme.typography.labelSmall,
                    color = Brand
                )
                Text(
                    episode.title.ifBlank { "الحلقة $number" },
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp)
                )
                val p = progress ?: 0f
                if (p > 0.02f) {
                    Text(
                        if (p >= 0.96f) "تمت المشاهدة" else "شوهد ${(p * 100).toInt()}٪",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            Text(
                if (focused) "تشغيل ▸" else "",
                style = MaterialTheme.typography.labelMedium,
                color = Brand,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(end = 18.dp)
            )
        }
    }
}
