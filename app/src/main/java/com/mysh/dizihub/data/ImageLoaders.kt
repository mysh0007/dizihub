package com.mysh.dizihub.data

import android.content.Context
import coil.ImageLoader
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * إعداد محمّل الصور (Coil): عميل OkHttp موحّد يضيف User-Agent و Referer
 * لكل طلب صورة، وهو ما تحتاجه معظم مواقع المحتوى لمنع حجب البوسترات.
 */
object ImageLoaders {

    @Volatile
    private var sharedClient: OkHttpClient? = null

    fun client(): OkHttpClient = sharedClient ?: synchronized(this) {
        sharedClient ?: OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", Backend.UA)
                    .header("Referer", SiteConfig.baseUrl.trimEnd('/') + "/")
                    .header("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
                    .header("Accept-Language", "ar,en-US;q=0.9,en;q=0.8")
                    .build()
                chain.proceed(request)
            }
            .build()
            .also { sharedClient = it }
    }

    fun create(context: Context): ImageLoader = ImageLoader.Builder(context)
        .callFactory(client())
        .crossfade(250)
        .build()
}
