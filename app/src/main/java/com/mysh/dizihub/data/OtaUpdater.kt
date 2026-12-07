package com.mysh.dizihub.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

/**
 * تحديثات هوائية (OTA): تنزيل ملف APK مع تتبّع التقدّم ثم تثبيته عبر FileProvider.
 * يُستخدم فقط عند توفّر تحديث حقيقي من خدمتك.
 */
class OtaUpdater(private val context: Context) {

    private val client = OkHttpClient()

    fun installApk(file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    suspend fun download(url: String, onProgress: (Float) -> Unit): File? = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val total = resp.body?.contentLength() ?: -1L
                val out = File(context.cacheDir, "update.apk")
                resp.body?.byteStream()?.use { input ->
                    out.outputStream().use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var written = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            written += read
                            if (total > 0) onProgress(written.toFloat() / total.toFloat())
                        }
                    }
                }
                out
            }
        }.getOrNull()
    }
}
