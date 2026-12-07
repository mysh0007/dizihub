package com.mysh.dizihub.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

/** تخزين محلي للمفضلة على شكل ملف JSON مع تدفّق حالة متفاعل. */
class FavoritesStore(context: Context, private val scope: CoroutineScope) {

    private val file = File(context.filesDir, "favorites.json")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val serializer = ListSerializer(FavoriteItem.serializer())

    private val _items = MutableStateFlow(load())
    val items: StateFlow<List<FavoriteItem>> = _items.asStateFlow()

    private fun load(): List<FavoriteItem> = runCatching {
        if (file.exists()) json.decodeFromString(serializer, file.readText()) else emptyList()
    }.getOrDefault(emptyList())

    private fun persist(list: List<FavoriteItem>) {
        runCatching { file.writeText(json.encodeToString(serializer, list)) }
    }

    fun isFavorite(seriesId: String): Boolean = _items.value.any { it.seriesId == seriesId }

    fun toggle(series: Series) {
        val current = _items.value
        val updated = if (current.any { it.seriesId == series.id }) {
            current.filterNot { it.seriesId == series.id }
        } else {
            current + FavoriteItem(series.id, series.title, series.poster, System.currentTimeMillis())
        }
        _items.value = updated
        scope.launch(Dispatchers.IO) { persist(updated) }
    }

    fun remove(seriesId: String) {
        val updated = _items.value.filterNot { it.seriesId == seriesId }
        _items.value = updated
        scope.launch(Dispatchers.IO) { persist(updated) }
    }

    fun clear() {
        _items.value = emptyList()
        scope.launch(Dispatchers.IO) { persist(emptyList()) }
    }
}

/** تخزين محلي لتقدّم المشاهدة لكل حلقة على شكل ملف JSON مع تدفّق حالة متفاعل. */
class WatchProgressStore(context: Context, private val scope: CoroutineScope) {

    private val file = File(context.filesDir, "watch_progress.json")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val serializer = ListSerializer(WatchProgress.serializer())

    private val _items = MutableStateFlow(load())
    val items: StateFlow<List<WatchProgress>> = _items.asStateFlow()

    private fun load(): List<WatchProgress> = runCatching {
        if (file.exists()) json.decodeFromString(serializer, file.readText()) else emptyList()
    }.getOrDefault(emptyList()).sortedByDescending { it.updatedAt }

    private fun persist(list: List<WatchProgress>) {
        runCatching { file.writeText(json.encodeToString(serializer, list)) }
    }

    fun progressFor(episodeId: String): WatchProgress? =
        _items.value.firstOrNull { it.episodeId == episodeId }

    fun update(item: WatchProgress) {
        // الحلقات المكتملة (٩٦٪ أو أكثر) تُزال من سجل المتابعة حتى لا تظهر كحلقات ناقصة.
        val finished = item.durationMs > 0L && item.lastPositionMs >= (item.durationMs * 0.96).toLong()
        val base = _items.value.filterNot { it.episodeId == item.episodeId }
        val updated = (if (finished) base else base + item).sortedByDescending { it.updatedAt }
        _items.value = updated
        scope.launch(Dispatchers.IO) { persist(updated) }
    }

    fun clearAll() {
        _items.value = emptyList()
        scope.launch(Dispatchers.IO) { persist(emptyList()) }
    }
}
