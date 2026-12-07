package com.mysh.dizihub.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mysh.dizihub.data.FavoriteItem
import com.mysh.dizihub.data.Series
import com.mysh.dizihub.data.WatchProgress
import com.mysh.dizihub.ui.components.AppIcon
import com.mysh.dizihub.ui.components.EpisodeCard
import com.mysh.dizihub.ui.components.EmptyState
import com.mysh.dizihub.ui.components.PosterCard
import com.mysh.dizihub.ui.components.SecondaryButton
import com.mysh.dizihub.ui.components.SectionHeader

/** شبكة المفضلة: بوسترات المسلسلات المحفوظة. */
@Composable
fun FavoritesScreen(
    favorites: List<FavoriteItem>,
    onOpenSeries: (Series) -> Unit,
    onClearAll: () -> Unit
) {
    if (favorites.isEmpty()) {
        EmptyState(
            title = "لا توجد مسلسلات في المفضلة",
            subtitle = "أضف مسلسلاتك المفضلة لتظهر هنا",
            icon = AppIcon.FAVORITE
        )
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(180.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 26.dp, end = 26.dp, top = 8.dp, bottom = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(
                title = "المفضلة",
                subtitle = "${favorites.size} مسلسل",
                trailing = { SecondaryButton("مسح الكل", onClick = onClearAll) }
            )
        }
        items(favorites, key = { it.seriesId }) { fav ->
            PosterCard(
                title = fav.title,
                poster = fav.poster,
                modifier = Modifier.fillMaxWidth().height(280.dp),
                badge = "مفضلة",
                onClick = {
                    onOpenSeries(Series(id = fav.seriesId, title = fav.title, poster = fav.poster))
                }
            )
        }
    }
}

/** شبكة متابعة المشاهدة: الحلقات التي لم تُكتمل. */
@Composable
fun ContinueScreen(
    progressItems: List<WatchProgress>,
    onResume: (WatchProgress) -> Unit,
    onClearAll: () -> Unit
) {
    if (progressItems.isEmpty()) {
        EmptyState(
            title = "لا يوجد سجل متابعة بعد",
            subtitle = "الحلقات التي تشاهدها ستظهر هنا",
            icon = AppIcon.HISTORY
        )
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(190.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 26.dp, end = 26.dp, top = 8.dp, bottom = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(
                title = "متابعة المشاهدة",
                subtitle = "${progressItems.size} حلقة",
                trailing = { SecondaryButton("مسح السجل", onClick = onClearAll) }
            )
        }
        items(progressItems, key = { it.episodeId }) { p ->
            EpisodeCard(
                episode = episodeFromProgress(p),
                modifier = Modifier.fillMaxWidth().height(230.dp),
                progress = p.fraction,
                onClick = { onResume(p) }
            )
        }
    }
}
