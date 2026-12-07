package com.mysh.dizihub.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File

/** حاوية اعتماديات بسيطة (Manual DI) تُنشأ مرة واحدة في التطبيق. */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    init {
        SiteConfig.init(appContext)
    }

    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val identity = DeviceIdentityProvider(appContext)
    val backend = Backend(identity, appContext)
    val reporter = Reporter(appContext, backend, scope)
    val favorites = FavoritesStore(appContext, scope)
    val progress = WatchProgressStore(appContext, scope)
    val content: ContentRepository = RemoteContentRepository(appContext, reporter)
    val ota = OtaUpdater(appContext)

    /** يمسح الكاش والصور المؤقتة ويعيد الحجم المحرَّر بالبايت. */
    fun clearCache(): Long {
        val cacheDir = appContext.cacheDir
        val size = dirSize(cacheDir)
        cacheDir.listFiles()?.forEach { runCatching { it.deleteRecursively() } }
        return size
    }

    private fun dirSize(dir: File): Long =
        runCatching {
            dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }.getOrDefault(0L)
}