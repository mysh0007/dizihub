package com.mysh.dizihub.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.mysh.dizihub.data.AppContainer
import com.mysh.dizihub.data.Backend
import com.mysh.dizihub.data.Episode
import com.mysh.dizihub.data.ImageLoaders
import com.mysh.dizihub.data.Series
import com.mysh.dizihub.data.ServerStream
import com.mysh.dizihub.data.SiteConfig
import com.mysh.dizihub.data.WatchProgress
import kotlinx.coroutines.delay

data class PlayerRequest(
    val series: Series,
    val episodes: List<Episode>,
    val startIndex: Int,
    val startPositionMs: Long = 0L
)

@Composable
fun PlayerScreen(container: AppContainer, request: PlayerRequest, onBack: () -> Unit) {
    val context = LocalContext.current

    // نفس عميل OkHttp المستخدم للصور: يضيف User-Agent و Referer المطلوبين من سيرفرات المشاهدة.
    val dataSourceFactory = remember(context) {
        DefaultDataSource.Factory(
            context,
            OkHttpDataSource.Factory(ImageLoaders.client())
                .setUserAgent(Backend.UA)
                .setDefaultRequestProperties(
                    mapOf(
                        "Referer" to SiteConfig.baseUrl.trimEnd('/') + "/",
                        "Accept-Language" to "ar,en-US;q=0.9,en;q=0.8"
                    )
                )
        )
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .apply { playWhenReady = true }
    }

    var episodeIndex by remember {
        mutableIntStateOf(request.startIndex.coerceIn(0, (request.episodes.size - 1).coerceAtLeast(0)))
    }
    var streams by remember { mutableStateOf<List<ServerStream>>(emptyList()) }
    var loadingStreams by remember { mutableStateOf(true) }
    var serverIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var showOverlay by remember { mutableStateOf(true) }
    var showServers by remember { mutableStateOf(false) }
    var serverFocus by remember { mutableIntStateOf(0) }
    var positionMs by remember { mutableLongStateOf(request.startPositionMs) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var seekOnLoad by remember { mutableLongStateOf(request.startPositionMs) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val currentEpisode = request.episodes.getOrNull(episodeIndex)

    val saveProgress: () -> Unit = {
        val ep = request.episodes.getOrNull(episodeIndex)
        if (ep != null) {
            val pos = runCatching { exoPlayer.currentPosition }.getOrDefault(0L)
            val dur = runCatching { exoPlayer.duration }.getOrDefault(0L)
            if (pos > 0L) {
                container.progress.update(
                    WatchProgress(
                        episodeId = ep.id,
                        seriesId = ep.seriesId,
                        seriesTitle = ep.seriesTitle,
                        poster = ep.poster,
                        episodeNumber = ep.number,
                        episodeTitle = ep.title,
                        lastPositionMs = pos,
                        durationMs = dur,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    // 1) جلب سيرفرات الحلقة (الاستخراج من صفحة الحلقة يتم داخل المستودع).
    LaunchedEffect(episodeIndex) {
        val ep = request.episodes.getOrNull(episodeIndex) ?: return@LaunchedEffect
        loadingStreams = true
        streams = emptyList()
        serverIndex = 0
        serverFocus = 0
        errorText = null
        streams = runCatching { container.content.episodeServers(ep) }.getOrDefault(emptyList())
        loadingStreams = false
        if (streams.isEmpty()) {
            errorText = "لا توجد سيرفرات متاحة لهذه الحلقة"
            container.reporter.report("no_servers", "episode=${ep.id}")
        }
    }

    // 2) تشغيل السيرفر المحدَّد مع الهيدرز + دعم HLS.
    LaunchedEffect(episodeIndex, serverIndex, streams) {
        val ep = request.episodes.getOrNull(episodeIndex) ?: return@LaunchedEffect
        val server = streams.getOrNull(serverIndex) ?: return@LaunchedEffect
        errorText = null
        val url = runCatching { container.content.resolveStream(ep, server) }.getOrDefault(server.url)
        val item = if (url.contains(".m3u8", ignoreCase = true)) {
            MediaItem.Builder().setUri(url).setMimeType(MimeTypes.APPLICATION_M3U8).build()
        } else {
            MediaItem.fromUri(url)
        }
        exoPlayer.setMediaItem(item)
        exoPlayer.prepare()
        if (seekOnLoad > 0L) {
            exoPlayer.seekTo(seekOnLoad)
            seekOnLoad = 0L
        }
        exoPlayer.playWhenReady = true
        showOverlay = true
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    durationMs = runCatching { exoPlayer.duration }.getOrDefault(0L)
                    errorText = null
                }
                if (playbackState == Player.STATE_ENDED && episodeIndex < request.episodes.lastIndex) {
                    saveProgress()
                    episodeIndex++
                    seekOnLoad = 0L
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                container.reporter.reportPlayerError(error.message ?: "player error")
                // تبديل تلقائي إلى السيرفر التالي عند فشل التشغيل
                if (serverIndex + 1 < streams.size) {
                    errorText = "هذا السيرفر لا يعمل، جارٍ التحويل للسيرفر التالي…"
                    serverIndex += 1
                } else {
                    errorText = "تعذّر تشغيل الحلقة على كل السيرفرات المتاحة"
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            saveProgress()
            runCatching { exoPlayer.release() }
        }
    }

    LaunchedEffect(Unit) {
        var tick = 0
        while (true) {
            positionMs = runCatching { exoPlayer.currentPosition }.getOrDefault(0L)
            durationMs = runCatching { exoPlayer.duration }.getOrDefault(0L)
            tick++
            if (tick % 5 == 0) saveProgress()
            delay(1000)
        }
    }

    LaunchedEffect(showOverlay) {
        if (showOverlay) {
            delay(4500)
            showOverlay = false
        }
    }

    fun goNext() {
        if (episodeIndex < request.episodes.lastIndex) {
            saveProgress(); episodeIndex++; seekOnLoad = 0L
        }
    }

    fun goPrev() {
        if (episodeIndex > 0) {
            saveProgress(); episodeIndex--; seekOnLoad = 0L
        }
    }

    fun handleKey(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        if (showServers) {
            val max = streams.size - 1
            return when (event.key) {
                Key.DirectionUp -> { if (serverFocus > 0) serverFocus -= 1; true }
                Key.DirectionDown -> { if (serverFocus < max) serverFocus += 1; true }
                Key.DirectionCenter, Key.Enter -> {
                    if (serverFocus in streams.indices) serverIndex = serverFocus
                    showServers = false
                    true
                }
                Key.Back, Key.Escape -> { showServers = false; true }
                else -> false
            }
        }
        return when (event.key) {
            Key.DirectionCenter, Key.Enter -> {
                if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                showOverlay = true; true
            }
            Key.DirectionLeft -> {
                exoPlayer.seekTo((exoPlayer.currentPosition - 10_000).coerceAtLeast(0L))
                showOverlay = true; true
            }
            Key.DirectionRight -> {
                exoPlayer.seekTo(exoPlayer.currentPosition + 10_000)
                showOverlay = true; true
            }
            Key.DirectionUp -> {
                serverFocus = serverIndex
                showServers = true; true
            }
            Key.DirectionDown -> { showOverlay = true; true }
            Key.MediaPlayPause, Key.MediaPlay -> { exoPlayer.play(); true }
            Key.MediaPause -> { exoPlayer.pause(); true }
            Key.MediaNext -> { goNext(); true }
            Key.MediaPrevious -> { goPrev(); true }
            else -> false
        }
    }

    BackHandler {
        if (showServers) {
            showServers = false
        } else {
            saveProgress()
            onBack()
        }
    }

    // إبقاء الشاشة مضاءة طوال المشاهدة.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    // التركيز على الجذر حتى تصل أحداث الريموت إلى onPreviewKeyEvent.
    val rootFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { rootFocus.requestFocus() } }

    Box(
        Modifier
            .fillMaxSize()
            .focusRequester(rootFocus)
            .onPreviewKeyEvent { handleKey(it) }
            .focusable()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exoPlayer
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        PlayerOverlay(
            seriesTitle = request.series.title,
            episode = currentEpisode,
            episodeIndex = episodeIndex,
            totalEpisodes = request.episodes.size,
            isPlaying = isPlaying,
            positionMs = positionMs,
            durationMs = durationMs,
            showOverlay = showOverlay,
            showServers = showServers,
            serverFocus = serverFocus,
            servers = streams.map { it.name },
            serverIndex = serverIndex,
            loading = loadingStreams,
            errorText = errorText
        )
    }
}
