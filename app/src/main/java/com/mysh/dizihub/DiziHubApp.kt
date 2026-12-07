package com.mysh.dizihub

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.mysh.dizihub.data.AppContainer
import com.mysh.dizihub.data.ImageLoaders

class DiziHubApp : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.reporter.flushOnStart()

        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { container.reporter.reportCrash(error) }
            previous?.uncaughtException(thread, error)
        }
    }

    /** محمّل صور موحّد يضيف Referer و User-Agent لكل صورة (Coil Singleton). */
    override fun newImageLoader(): ImageLoader = ImageLoaders.create(this)
}
