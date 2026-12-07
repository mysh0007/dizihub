package com.mysh.dizihub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mysh.dizihub.data.AppContainer
import com.mysh.dizihub.data.Episode
import com.mysh.dizihub.data.Series
import com.mysh.dizihub.data.WatchProgress
import com.mysh.dizihub.ui.components.AppIcon
import com.mysh.dizihub.ui.components.ContinueCard
import com.mysh.dizihub.ui.components.DiziLogo
import com.mysh.dizihub.ui.components.DiziWordmark
import com.mysh.dizihub.ui.components.EmptyState
import com.mysh.dizihub.ui.components.EpisodeCard
import com.mysh.dizihub.ui.components.GlassPill
import com.mysh.dizihub.ui.components.LoadingState
import com.mysh.dizihub.ui.components.MetaChip
import com.mysh.dizihub.ui.components.PosterCard
import com.mysh.dizihub.ui.components.PosterImage
import com.mysh.dizihub.ui.components.PrimaryButton
import com.mysh.dizihub.ui.components.SecondaryButton
import com.mysh.dizihub.ui.components.SectionHeader
import com.mysh.dizihub.ui.components.seriesSubtitle
import com.mysh.dizihub.ui.theme.BackgroundDeep
import com.mysh.dizihub.ui.theme.TextMuted
import com.mysh.dizihub.ui.theme.TextPrimary
import com.mysh.dizihub.ui.theme.TextSecondary
import com.mysh.dizihub.ui.theme.heroScrim

internal fun episodeFromProgress(p: WatchProgress): Episode = Episode(
    id = p.episodeId,
    seriesId = p.seriesId,
    seriesTitle = p.seriesTitle,
    poster = p.poster,
    number = p.episodeNumber,
    title = p.episodeTitle.ifBlank { "الحلقة ${p.episodeNumber}" },
    streams = emptyList()
)

@Composable
fun HomeScreen(
    container: AppContainer,
    progressItems: List<WatchProgress>,
    onOpenSeries: (Series) -> Unit,
    onOpenEpisode: (Episode) -> Unit,
    onResumeProgress: (WatchProgress) -> Unit
) {
    var latestEpisodes by remember { mutableStateOf<List<Episode>>(emptyList()) }
    var latestSeries by remember { mutableStateOf<List<Series>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadKey) {
        loading = true
        failed = false
        val eps = runCatching { container.content.latestEpisodes(1) }
        val srs = runCatching { container.content.latestSeries(1) }
        latestEpisodes = eps.getOrDefault(emptyList())
        latestSeries = srs.getOrDefault(emptyList())
        failed = eps.isFailure && srs.isFailure
        loading = false
    }

    val progressMap = progressItems.associate { it.episodeId to it.fraction }

    if (loading) {
        LoadingState()
        return
    }

    if (failed && latestEpisodes.isEmpty() && latestSeries.isEmpty()) {
        EmptyState(
            title = "تعذّر الوصول إلى المحتوى",
            subtitle = "تحقّق من اتصال الإنترنت ثم أعد المحاولة",
            onRetry = { reloadKey++ }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item { HeroBanner(series = latestSeries.firstOrNull(), onOpen = onOpenSeries) }

        if (progressItems.isNotEmpty()) {
            item { SectionHeader("متابعة المشاهدة", Modifier.padding(horizontal = 30.dp), subtitle = "أكمل من حيث توقّفت") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 30.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(progressItems, key = { it.episodeId }) { p ->
                        ContinueCard(
                            title = p.seriesTitle,
                            subtitle = "الحلقة ${p.episodeNumber} • ${p.episodeTitle}",
                            poster = p.poster,
                            progress = p.fraction,
                            modifier = Modifier.width(340.dp).height(150.dp),
                            onClick = { onResumeProgress(p) }
                        )
                    }
                }
            }
        }

        if (latestEpisodes.isNotEmpty()) {
            item { SectionHeader("أحدث الحلقات", Modifier.padding(horizontal = 30.dp), subtitle = "حلقات جديدة تُضاف يومياً") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 30.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(latestEpisodes, key = { it.id }) { ep ->
                        EpisodeCard(
                            episode = ep,
                            modifier = Modifier.width(280.dp).height(158.dp),
                            progress = progressMap[ep.id],
                            onClick = { onOpenEpisode(ep) }
                        )
                    }
                }
            }
        }

        if (latestSeries.isNotEmpty()) {
            item { SectionHeader("أحدث المسلسلات", Modifier.padding(horizontal = 30.dp), subtitle = "مختارات DiziHub") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 30.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(latestSeries, key = { it.id }) { s ->
                        PosterCard(
                            title = s.title,
                            poster = s.poster,
                            subtitle = seriesSubtitle(s),
                            modifier = Modifier.width(170.dp).height(250.dp),
                            onClick = { onOpenSeries(s) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(series: Series?, onOpen: (Series) -> Unit) {
    Box(Modifier.fillMaxWidth().height(430.dp)) {
        if (series != null) {
            // خلفية محيطية: نفس البوستر مكبّرًا ومموّهًا + تعتيم ثقيل.
            PosterImage(
                series.poster,
                Modifier
                    .fillMaxSize()
                    .blur(38.dp)
                    .alpha(0.55f),
                RectangleShape
            )
        } else {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF152036), BackgroundDeep))))
        }
        Box(Modifier.fillMaxSize().background(heroScrim()))
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x40000000), Color(0x99000000), BackgroundDeep)
                    )
                )
        )
        Row(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 34.dp, end = 34.dp, bottom = 26.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(Modifier.weight(1f).widthIn(max = 640.dp)) {
                if (series != null) {
                    GlassPill("حصري على DiziHub")
                    Text(
                        series.title,
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                    Row(
                        Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        series.info.split("•").map { it.trim() }.filter { it.isNotBlank() }.take(3).forEach {
                            MetaChip(it)
                        }
                        if (series.rating.isNotBlank()) MetaChip("⭐ ${series.rating}")
                    }
                    Text(
                        series.story.ifBlank { seriesSubtitle(series) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Row(
                        Modifier.padding(top = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PrimaryButton("مشاهدة الآن", onClick = { onOpen(series) }, icon = AppIcon.PLAY)
                        SecondaryButton("التفاصيل", onClick = { onOpen(series) }, icon = AppIcon.INFO)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DiziLogo(dimension = 48.dp)
                        Column(Modifier.padding(start = 12.dp)) {
                            DiziWordmark(fontSize = 26.sp)
                            Text(
                                "مشاهدة بلا حدود",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                    Text(
                        "مرحباً بك في DiziHub",
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                    Text(
                        "تصفّح أحدث المسلسلات والحلقات من القائمة الجانبية",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            if (series != null) {
                PosterImage(
                    series.poster,
                    Modifier
                        .padding(start = 26.dp)
                        .width(136.dp)
                        .height(204.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
        }
    }
}
