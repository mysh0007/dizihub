package com.mysh.dizihub.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * نظام تقارير وتشخيص صامت تماماً: لا يعرض أي رسائل للمستخدم.
 * يحدّ من تكرار كل نوع تقرير (تقرير واحد كل 3 دقائق كحد أقصى)،
 * ويحفظ الأعطال محلياً لرفعها لاحقاً عند توفّر نقطة نهاية.
 */
class Reporter(
    context: Context,
    private val backend: Backend,
    private val scope: CoroutineScope
) {

    private val file = File(context.filesDir, "reports.json")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val serializer = ListSerializer(ReportEntry.serializer())
    private val lastSent = ConcurrentHashMap<String, Long>()
    private val throttleMs = 3 * 60 * 1000L
    private val client = OkHttpClient()
    private val jsonMedia = "application/json".toMediaType()

    fun report(type: String, message: String = "") {
        val now = System.currentTimeMillis()
        val prev = lastSent[type] ?: 0L
        if (now - prev < throttleMs) return
        lastSent[type] = now
        scope.launch(Dispatchers.IO) {
            runCatching {
                val entry = ReportEntry(type, message.take(600), now, backend.deviceFields)
                val list = (load() + entry).takeLast(100)
                file.writeText(json.encodeToString(serializer, list))
            }
        }
    }

    fun reportCrash(t: Throwable) = report("app_crash", t.stackTraceToString())
    fun reportParseError(detail: String) = report("parse_error", detail)
    fun reportPlayerError(detail: String) = report("player_error", detail)
    fun reportServerError(detail: String) = report("server_capture_failed", detail)

    /** يُستدعى عند الإقلاع لرفع التقارير المحفوظة بصمت إلى report.php (إن ضُبط BASE_URL). */
    fun flushOnStart() {
        scope.launch(Dispatchers.IO) {
            runCatching {
                val pending = load()
                if (pending.isNotEmpty() && Backend.BASE_URL.isNotBlank()) {
                    val remaining = pending.filterNot { post(it) }
                    file.writeText(json.encodeToString(serializer, remaining))
                }
            }
        }
    }

    /** إرسال صامت لتقرير واحد عبر report.php. يعيد true عند النجاح. */
    private fun post(entry: ReportEntry): Boolean {
        val url = (Backend.BASE_URL.trimEnd('/') + "/report.php").toHttpUrlOrNull() ?: return false
        return runCatching {
            val payload = buildJsonObject {
                put("type", entry.type)
                put("message", entry.message)
                put("ts", entry.ts)
                entry.fields.forEach { (key, value) -> put(key, value) }
            }.toString()
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", Backend.UA)
                .post(payload.toRequestBody(jsonMedia))
                .build()
            client.newCall(request).execute().use { it.isSuccessful }
        }.getOrDefault(false)
    }

    private fun load(): List<ReportEntry> = runCatching {
        if (file.exists()) json.decodeFromString(serializer, file.readText()) else emptyList()
    }.getOrDefault(emptyList())
}
