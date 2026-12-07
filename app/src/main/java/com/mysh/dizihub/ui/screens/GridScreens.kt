package com.mysh.dizihub.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mysh.dizihub.data.AppContainer
import com.mysh.dizihub.data.Episode
import com.mysh.dizihub.data.Series
import com.mysh.dizihub.ui.components.EpisodeCard
import com.mysh.dizihub.ui.components.EmptyState
import com.mysh.dizihub.ui.components.GlassPill
import com.mysh.dizihub.ui.components.LoadingState
import com.mysh.dizihub.ui.components.PosterCard
import com.mysh.dizihub.ui.components.SecondaryButton
import com.mysh.dizihub.ui.components.SectionHeader
import com.mysh.dizihub.ui.components.seriesSubtitle
import kotlinx.coroutines.launch

@Composable
fun <T> PaginatedGrid(
    title: String,
    loader: suspend (Int) -> List<T>,
    keyOf: (T) -> Any,
    emptyTitle: String,
    itemContent: @Composable (T) -> Unit
) {
    val scope = rememberCoroutineScope()
    var rows by remember { mutableStateOf<List<T>>(emptyList()) }
    var page by remember { mutableIntStateOf(1) }
    var loading by remember { mutableStateOf(false) }
    var endReached by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }

    suspend fun load() {
        if (loading || endReached) return
        loading = true
        val next = runCatching { loader(page) }.getOrElse { error = true; emptyList() }
        if (next.isEmpty()) endReached = true else {
            rows = rows + next
            page += 1
        }
        loading = false
    }

    LaunchedEffect(Unit) { load() }

    if (rows.isEmpty() && (loading || !endReached)) {
        LoadingState()
        return
    }

    if (rows.isEmpty() && endReached) {
        EmptyState(
            title = if (error) "تعذّر التحميل" else emptyTitle,
            subtitle = if (error) "يرجى المحاولة مرة أخرى" else null,
            onRetry = if (error) {
                {
                    error = false
                    endReached = false
                    scope.launch { load() }
                }
            } else null
        )
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(180.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(
                title = title,
                trailing = { GlassPill("${rows.size}") }
            )
        }
        items(rows, key = { keyOf(it) }) { row -> itemContent(row) }
        if (!endReached) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    SecondaryButton(
                        text = if (loading) "جارٍ التحميل…" else "تحميل المزيد",
                        onClick = { if (!loading) scope.launch { load() } }
                    )
                }
            }
        }
    }
}

@Composable
fun LatestEpisodesScreen(
    container: AppContainer,
    progressMap: Map<String, Float>,
    onOpenEpisode: (Episode) -> Unit
) {
    PaginatedGrid<Episode>(
        title = "أحدث الحلقات",
        loader = { page -> container.content.latestEpisodes(page) },
        keyOf = { it.id },
        emptyTitle = "لا توجد حلقات"
    ) { episode ->
        EpisodeCard(
            episode = episode,
            modifier = Modifier.fillMaxWidth().height(240.dp),
            progress = progressMap[episode.id],
            onClick = { onOpenEpisode(episode) }
        )
    }
}

@Composable
fun SeriesScreen(
    container: AppContainer,
    onOpenSeries: (Series) -> Unit
) {
    PaginatedGrid<Series>(
        title = "المسلسلات",
        loader = { page -> container.content.latestSeries(page) },
        keyOf = { it.id },
        emptyTitle = "لا توجد مسلسلات"
    ) { series ->
        PosterCard(
            title = series.title,
            poster = series.poster,
            subtitle = seriesSubtitle(series),
            modifier = Modifier.fillMaxWidth().height(285.dp),
            onClick = { onOpenSeries(series) }
        )
    }
}
