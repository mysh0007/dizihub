package com.mysh.dizihub.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.mysh.dizihub.BuildConfig
import com.mysh.dizihub.DiziHubApp
import com.mysh.dizihub.data.AppNotification
import com.mysh.dizihub.data.AppStatus
import com.mysh.dizihub.data.Episode
import com.mysh.dizihub.data.Series
import com.mysh.dizihub.data.WatchProgress
import com.mysh.dizihub.ui.components.SplashScreen
import com.mysh.dizihub.ui.components.formatClock
import com.mysh.dizihub.ui.dialogs.BanScreen
import com.mysh.dizihub.ui.dialogs.MaintenanceScreen
import com.mysh.dizihub.ui.dialogs.NotificationDialog
import com.mysh.dizihub.ui.dialogs.ResumeDialog
import com.mysh.dizihub.ui.dialogs.UpdateDialog
import com.mysh.dizihub.ui.screens.ContinueScreen
import com.mysh.dizihub.ui.screens.DetailScreen
import com.mysh.dizihub.ui.screens.FavoritesScreen
import com.mysh.dizihub.ui.screens.HomeScreen
import com.mysh.dizihub.ui.screens.LatestEpisodesScreen
import com.mysh.dizihub.ui.screens.PlayerRequest
import com.mysh.dizihub.ui.screens.PlayerScreen
import com.mysh.dizihub.ui.screens.SearchScreen
import com.mysh.dizihub.ui.screens.SeriesScreen
import com.mysh.dizihub.ui.screens.SettingsScreen
import com.mysh.dizihub.ui.theme.CinematicBackground
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val app = context.applicationContext as DiziHubApp
    val container = app.container
    val scope = rememberCoroutineScope()

    val favorites by container.favorites.items.collectAsState()
    val progressItems by container.progress.items.collectAsState()

    var destination by remember { mutableStateOf(Destination.HOME) }
    var screen by remember { mutableStateOf<Screen>(Screen.Main) }
    var previousScreen by remember { mutableStateOf<Screen>(Screen.Main) }
    var pendingResume by remember { mutableStateOf<PendingResume?>(null) }
    var railCollapsed by remember { mutableStateOf(false) }

    var status by remember { mutableStateOf<AppStatus?>(null) }
    var updateDismissed by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var notification by remember { mutableStateOf<AppNotification?>(null) }
    var splashDone by remember { mutableStateOf(false) }

    // إقلاع: نجلب حالة السيرفر (الحظر/الصيانة/التحديث/الإشعارات) ثم نُخفي شاشة البداية.
    LaunchedEffect(Unit) {
        val started = System.currentTimeMillis()
        status = runCatching { container.backend.fetchStatus() }.getOrDefault(AppStatus.OK)
        val elapsed = System.currentTimeMillis() - started
        delay((1100L - elapsed).coerceAtLeast(0L))
        splashDone = true
    }

    LaunchedEffect(status) {
        val s = status ?: return@LaunchedEffect
        val prefs = context.getSharedPreferences("dizihub_notif", android.content.Context.MODE_PRIVATE)
        notification = s.notifications.firstOrNull { !it.showOnce || !prefs.getBoolean("seen_${it.id}", false) }
    }

    fun startPlayer(series: Series, episodes: List<Episode>, index: Int, positionMs: Long) {
        previousScreen = screen
        screen = Screen.Player(PlayerRequest(series, episodes, index, positionMs))
    }

    fun openWithResume(series: Series, episodes: List<Episode>, index: Int) {
        val ep = episodes.getOrNull(index) ?: return
        val saved = container.progress.progressFor(ep.id)
        if (saved != null && saved.lastPositionMs > 15_000L && saved.durationMs > 0L && (saved.durationMs - saved.lastPositionMs) > 30_000L) {
            pendingResume = PendingResume(series, episodes, index, saved.lastPositionMs)
        } else {
            startPlayer(series, episodes, index, 0L)
        }
    }

    fun openEpisodeResolved(episode: Episode) {
        scope.launch {
            val series = runCatching { container.content.seriesDetail(episode.seriesId) }
                .getOrDefault(Series(episode.seriesId, episode.seriesTitle, episode.poster))
            val eps = runCatching { container.content.seriesEpisodes(episode.seriesId) }
                .getOrDefault(listOf(episode))
            val list = if (eps.isEmpty()) listOf(episode) else eps
            val idx = list.indexOfFirst { it.id == episode.id }.coerceAtLeast(0)
            openWithResume(series, list, idx)
        }
    }

    fun openResumeProgress(p: WatchProgress) {
        scope.launch {
            val series = runCatching { container.content.seriesDetail(p.seriesId) }
                .getOrDefault(Series(p.seriesId, p.seriesTitle, p.poster))
            val eps = runCatching { container.content.seriesEpisodes(p.seriesId) }.getOrDefault(emptyList())
            val idx = eps.indexOfFirst { it.id == p.episodeId }
            if (idx >= 0) openWithResume(series, eps, idx)
        }
    }

    val loadedStatus = status
    if (loadedStatus == null || !splashDone) {
        SplashScreen()
        return
    }
    if (loadedStatus.banned) {
        BanScreen(loadedStatus.banReason, loadedStatus.bannedUntil)
        return
    }
    if (loadedStatus.maintenance) {
        MaintenanceScreen(loadedStatus.maintenanceMessage)
        return
    }

    val progressMap = progressItems.associate { it.episodeId to it.fraction }

    when (val sc = screen) {
        is Screen.Player -> PlayerScreen(container, sc.request, onBack = { screen = previousScreen })
        is Screen.Detail -> DetailScreen(
            container = container,
            initial = sc.series,
            isFavorite = favorites.any { it.seriesId == sc.series.id },
            onToggleFavorite = { container.favorites.toggle(it) },
            onPlayEpisode = { s, eps, idx -> openWithResume(s, eps, idx) },
            onBack = { screen = Screen.Main }
        )
        Screen.Main -> CinematicBackground {
            Row(Modifier.fillMaxSize()) {
                Sidebar(
                    selected = destination,
                    onSelect = { destination = it },
                    collapsed = railCollapsed,
                    onToggle = { railCollapsed = !railCollapsed }
                )
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    when (destination) {
                        Destination.HOME -> HomeScreen(
                            container = container,
                            progressItems = progressItems,
                            onOpenSeries = { screen = Screen.Detail(it) },
                            onOpenEpisode = { openEpisodeResolved(it) },
                            onResumeProgress = { openResumeProgress(it) }
                        )
                        Destination.LATEST -> LatestEpisodesScreen(container, progressMap) { openEpisodeResolved(it) }
                        Destination.SERIES -> SeriesScreen(container) { screen = Screen.Detail(it) }
                        Destination.FAVORITES -> FavoritesScreen(
                            favorites = favorites,
                            onOpenSeries = { screen = Screen.Detail(it) },
                            onClearAll = { container.favorites.clear() }
                        )
                        Destination.CONTINUE -> ContinueScreen(
                            progressItems = progressItems,
                            onResume = { openResumeProgress(it) },
                            onClearAll = { container.progress.clearAll() }
                        )
                        Destination.SEARCH -> SearchScreen(container) { screen = Screen.Detail(it) }
                        Destination.SETTINGS -> SettingsScreen(container, loadedStatus.shortId)
                    }
                }
            }
        }
    }

    pendingResume?.let { pr ->
        ResumeDialog(
            positionText = formatClock(pr.positionMs),
            onResume = {
                pendingResume = null
                startPlayer(pr.series, pr.episodes, pr.index, pr.positionMs)
            },
            onRestart = {
                pendingResume = null
                startPlayer(pr.series, pr.episodes, pr.index, 0L)
            }
        )
    }

    val updateAvailable = loadedStatus.latestVersionCode > BuildConfig.VERSION_CODE
    if (updateAvailable && (!updateDismissed || loadedStatus.isMandatory)) {
        UpdateDialog(
            latestVersion = loadedStatus.latestVersionName.ifBlank { "أحدث إصدار" },
            mandatory = loadedStatus.isMandatory,
            downloading = downloading,
            progress = downloadProgress,
            onUpdate = {
                if (!downloading) {
                    scope.launch {
                        downloading = true
                        downloadProgress = 0f
                        val file = container.ota.download(loadedStatus.updateUrl) { downloadProgress = it }
                        downloading = false
                        if (file != null) container.ota.installApk(file)
                    }
                }
            },
            onLater = { if (!loadedStatus.isMandatory) updateDismissed = true }
        )
    }

    notification?.let { n ->
        NotificationDialog(
            title = n.title,
            message = n.message,
            onClose = {
                if (n.showOnce) {
                    context.getSharedPreferences("dizihub_notif", android.content.Context.MODE_PRIVATE)
                        .edit().putBoolean("seen_${n.id}", true).apply()
                }
                notification = null
            }
        )
    }
}
