package com.mysh.dizihub.data

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

class RemoteContentRepository(
    private val context: Context,
    private val reporter: Reporter? = null
) : ContentRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val streamRegex = Regex(
        """https?://[^\s"'<>\\]+?\.(?:m3u8|mp4)(?:\?[^\s"'<>\\]*)?""",
        RegexOption.IGNORE_CASE
    )

    private fun fetchHtml(url: String, referer: String = "${SiteConfig.baseUrl}/"): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", Backend.UA)
            .header("Referer", referer)
            .header("Accept-Language", "ar,en-US;q=0.9,en;q=0.8")
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) error("HTTP ${res.code}")
            return res.body?.string().orEmpty()
        }
    }


    /** يحوّل الروابط النسبية إلى مطلقة ويُنظّف المسافات الزائدة. */
    private fun absolute(raw: String?): String {
        val v = raw?.trim()?.replace("&amp;", "&").orEmpty()
        if (v.isBlank()) return ""
        return when {
            v.startsWith("//") -> "https:$v"
            v.startsWith("http://") || v.startsWith("https://") -> v
            v.startsWith("/") -> SiteConfig.baseUrl + v
            else -> SiteConfig.baseUrl + "/" + v
        }
    }

    /** يستخرج رابط البوستر من كل الصيغ الشائعة (data-src / data-lazy-src / srcset / background-image). */
    private fun posterOf(el: Element?): String {
        if (el == null) return ""
        val candidates = listOf(
            el.attr("data-src"),
            el.attr("data-lazy-src"),
            el.attr("data-original"),
            el.attr("data-img"),
            el.attr("data-srcset").substringBefore(" "),
            el.attr("srcset").substringBefore(" "),
            el.attr("src")
        )
        candidates.firstOrNull { it.isNotBlank() && !it.startsWith("data:") }?.let { return absolute(it) }
        val bg = Regex("""url\((['"]?)(.*?)\1\)""").find(el.attr("style"))?.groupValues?.getOrNull(2)
        return absolute(bg)
    }

    private fun extractEpisodeNumber(text: String): Int {
        val match = Regex("""(?:الحلقة|حلقة|EP|Episode)\s*(\d+)""", RegexOption.IGNORE_CASE).find(text)
            ?: Regex("""\b(\d+)\b""").findAll(text).lastOrNull()
        return match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
    }

    private fun parseCard(box: Element): Triple<String, String, String>? {
        val linkEl = box.selectFirst("a[href]") ?: return null
        val href = linkEl.absUrl("href").ifBlank { linkEl.attr("href") }
        if (href.isBlank()) return null
        val title = box.selectFirst(".title, h2, h3, .name")?.text()?.trim()
            ?.ifBlank { linkEl.attr("title").trim() }
            ?.ifBlank { linkEl.text().trim() }
            .orEmpty()
        val poster = posterOf(box.selectFirst("img"))
        return Triple(href, title, poster)
    }

    override suspend fun latestSeries(page: Int): List<Series> = withContext(Dispatchers.IO) {
        val url = if (page <= 1) "${SiteConfig.baseUrl}/series/" else "${SiteConfig.baseUrl}/series/page/$page/"
        runCatching {
            val doc = Jsoup.parse(fetchHtml(url), SiteConfig.baseUrl)
            val items = doc.select(".type_item_box").mapNotNull { box ->
                val (href, title, poster) = parseCard(box) ?: return@mapNotNull null
                Series(id = href, title = title, poster = poster)
            }
            if (items.isEmpty() && page == 1) reporter?.report("parse_error", "Empty latestSeries")
            items
        }.onFailure {
            reporter?.report("parse_error", "latestSeries: ${it.message}")
        }.getOrDefault(emptyList())
    }

    override suspend fun latestEpisodes(page: Int): List<Episode> = withContext(Dispatchers.IO) {
        val url = if (page <= 1) "${SiteConfig.baseUrl}/episodes/" else "${SiteConfig.baseUrl}/episodes/page/$page/"
        runCatching {
            val doc = Jsoup.parse(fetchHtml(url), SiteConfig.baseUrl)
            val items = doc.select(".type_item_box").mapNotNull { box ->
                val (href, title, poster) = parseCard(box) ?: return@mapNotNull null
                val epNum = extractEpisodeNumber(box.text())
                Episode(
                    id = href,
                    seriesId = href,
                    seriesTitle = title,
                    poster = poster,
                    number = epNum,
                    title = if (epNum > 0) "الحلقة $epNum" else title
                )
            }
            if (items.isEmpty() && page == 1) reporter?.report("parse_error", "Empty latestEpisodes")
            items
        }.onFailure {
            reporter?.report("parse_error", "latestEpisodes: ${it.message}")
        }.getOrDefault(emptyList())
    }

    override suspend fun search(query: String, page: Int): List<Series> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val url = if (page <= 1) "${SiteConfig.baseUrl}/?s=$encoded" else "${SiteConfig.baseUrl}/page/$page/?s=$encoded"
        runCatching {
            val doc = Jsoup.parse(fetchHtml(url), SiteConfig.baseUrl)
            doc.select(".type_item_box").mapNotNull { box ->
                val (href, title, poster) = parseCard(box) ?: return@mapNotNull null
                Series(id = href, title = title, poster = poster)
            }
        }.onFailure {
            reporter?.report("parse_error", "search: ${it.message}")
        }.getOrDefault(emptyList())
    }

    override suspend fun seriesDetail(id: String): Series = withContext(Dispatchers.IO) {
        runCatching {
            val doc = Jsoup.parse(fetchHtml(id), SiteConfig.baseUrl)
            val title = doc.selectFirst("h1, .single-title, .title")?.text()?.trim().orEmpty()
            val poster = posterOf(
                doc.selectFirst(".poster img, .thumb img, .single_poster img, .wp-post-image, article img, img")
            )
            val story = doc.selectFirst(".story, .description, .entry-content p, .single-story")
                ?.text()?.trim().orEmpty()
            val genres = doc.select(".genres a, .cats a, .genres span a")
                .map { it.text().trim() }.filter { it.isNotBlank() }
            val rating = doc.selectFirst("span[itemprop=ratingValue], .rating, .imdb")
                ?.text()?.trim()?.take(4).orEmpty()
            val info = doc.selectFirst(".year, .date, .release-date")?.text()?.trim().orEmpty()
            Series(
                id = id,
                title = title,
                poster = poster,
                story = story,
                info = info,
                genres = genres,
                rating = rating
            )
        }.onFailure {
            reporter?.report("parse_error", "seriesDetail: ${it.message}")
        }.getOrDefault(Series(id = id, title = ""))
    }

    override suspend fun seriesEpisodes(seriesId: String): List<Episode> = withContext(Dispatchers.IO) {
        runCatching {
            val doc = Jsoup.parse(fetchHtml(seriesId), SiteConfig.baseUrl)
            val seriesTitle = doc.selectFirst("h1, .single-title, .title")?.text()?.trim().orEmpty()
            val poster = posterOf(doc.selectFirst(".poster img, .thumb img, .single_poster img, img"))
            val anchors = doc
                .select(".episodes-list a[href], .eplister a[href], .episode-list a[href], .episodes a[href]")
                .ifEmpty { doc.select("a[href*='/episode']") }
            val eps = anchors.mapIndexed { idx, a ->
                val href = a.absUrl("href").ifBlank { a.attr("href") }
                val text = a.text().trim()
                val num = extractEpisodeNumber(text).takeIf { it > 0 } ?: (idx + 1)
                Episode(
                    id = href,
                    seriesId = seriesId,
                    seriesTitle = seriesTitle,
                    poster = poster,
                    number = num,
                    title = text.ifBlank { "الحلقة $num" }
                )
            }
            if (eps.isEmpty()) reporter?.report("parse_error", "Empty episodes for $seriesId")
            eps
        }.onFailure {
            reporter?.report("parse_error", "seriesEpisodes: ${it.message}")
        }.getOrDefault(emptyList())
    }

    override suspend fun episodeServers(episode: Episode): List<ServerStream> {
        if (episode.streams.isNotEmpty()) return episode.streams
        val fetched = fetchEpisodeServers(episode.id)
        if (fetched.isNotEmpty()) return fetched
        reporter?.reportServerError("No servers for ${episode.id}")
        return emptyList()
    }

    /** يجلب قائمة السيرفرات من صفحة الحلقة (#player_servers .server_nth) */
    suspend fun fetchEpisodeServers(episodeUrl: String): List<ServerStream> = withContext(Dispatchers.IO) {
        runCatching {
            val doc = Jsoup.parse(fetchHtml(episodeUrl), SiteConfig.baseUrl)
            val embedBase = "${SiteConfig.baseUrl}/"
            doc.select("#player_servers .server_nth").mapIndexedNotNull { idx, el ->
                val nume = el.attr("data-nume").ifBlank { el.attr("nume") }
                val post = el.attr("data-post").ifBlank { el.attr("post") }
                val type = el.attr("data-type").ifBlank { el.attr("type") }
                if (nume.isBlank() || post.isBlank() || type.isBlank()) return@mapIndexedNotNull null
                val name = el.text().trim().ifBlank { "سيرفر ${idx + 1}" }
                ServerStream(name = name, url = "${embedBase}embed/$nume/$post/$type")
            }
        }.onFailure {
            reporter?.report("server_capture_failed", "fetchServers: ${it.message}")
        }.getOrDefault(emptyList())
    }

    override suspend fun resolveStream(episode: Episode, server: ServerStream): String = withContext(Dispatchers.IO) {
        // 1. المسار السريع: OkHttp + Referer
        val fastUrl = runCatching {
            val html = fetchHtml(server.url, referer = episode.id)
            streamRegex.find(html)?.value
        }.getOrNull()
        if (!fastUrl.isNullOrBlank()) return@withContext fastUrl

        // 2. المسار البديل: WebView مخفي في الخلفية لالتقاط .m3u8 أو .mp4
        val captured = withTimeoutOrNull(15_000L) {
            captureWithHiddenWebView(server.url, episode.id)
        }
        if (!captured.isNullOrBlank()) return@withContext captured

        reporter?.report("server_capture_failed", "Failed to capture ${server.name}")
        server.url
    }

    @SuppressLint("SetJavaScriptEnabled")
    private suspend fun captureWithHiddenWebView(embedUrl: String, referer: String): String? =
        suspendCancellableCoroutine { cont ->
            val mainHandler = Handler(Looper.getMainLooper())
            mainHandler.post {
                var webView: WebView? = null
                fun finish(result: String?) {
                    mainHandler.post {
                        webView?.stopLoading()
                        webView?.destroy()
                        webView = null
                    }
                    if (cont.isActive) cont.resume(result)
                }
                try {
                    webView = WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.userAgentString = Backend.UA
                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val u = request?.url?.toString().orEmpty()
                                if (u.contains(".m3u8", ignoreCase = true) || u.contains(".mp4", ignoreCase = true)) {
                                    finish(u)
                                }
                                return super.shouldInterceptRequest(view, request)
                            }
                        }
                        loadUrl(embedUrl, mapOf("Referer" to referer))
                    }
                } catch (_: Throwable) {
                    finish(null)
                }
                cont.invokeOnCancellation {
                    mainHandler.post {
                        webView?.stopLoading()
                        webView?.destroy()
                    }
                }
            }
        }
}