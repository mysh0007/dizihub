package com.mysh.dizihub.data

/**
 * واجهة موحّدة لمصدر المحتوى. تعرض بيانات فقط (مسلسلات/حلقات/روابط بث).
 * تُترك قابلة للاستبدال بمصدر API خاص بك تملك حقوق محتواه.
 */
interface ContentRepository {
    suspend fun latestSeries(page: Int): List<Series>
    suspend fun latestEpisodes(page: Int): List<Episode>
    suspend fun search(query: String, page: Int): List<Series>
    suspend fun seriesDetail(id: String): Series
    suspend fun seriesEpisodes(seriesId: String): List<Episode>
    suspend fun resolveStream(episode: Episode, server: ServerStream): String

    /** يجلب قائمة السيرفرات الخاصة بالحلقة عند عدم توفّرها في الكائن الممرَّر. */
    suspend fun episodeServers(episode: Episode): List<ServerStream>
}

/**
 * مصدر محتوى تجريبي (Demo) جاهز للمعاينة، يعمل بالكامل دون الاتصال بأي موقع خارجي.
 * البيانات والبوسترات تجريبية، وروابط البث هي عيّنات اختبار مجانية عامة.
 */
class DemoContentRepository : ContentRepository {

    private val pageSize = 12

    private val titles = listOf(
        "قلب المدينة", "طريق الحلم", "أسرار الليل", "عاصفة الشمال",
        "وعد الأمل", "حكاية حي", "ظلال الماضي", "مفاتيح الغد",
        "رحلة نجاة", "بيت الجيران", "أغاني الحارة", "سهرة الذكريات",
        "نبض الحياة", "مقهى الصباح", "الحلم الأخير", "خطوة للأمام",
        "وجوه المدينة", "شرفة البحر", "عودة الغريب", "أضواء المسرح",
        "حكايات الجدة", "طعم الفرح", "درس الحياة", "نجمة الشرق"
    )

    private val stories = listOf(
        "قصة عائلية تتابع تفاصيل الحياة اليومية وتحوّلاتها بين الأمل والتحدّي.",
        "رحلة إنسانية عن الصداقة والوفاء وقوة الالتزام في مواجهة الصعاب.",
        "حكاية رومانسية تجمع بين قلبين تتقاطع طريقهما في ظروف غير متوقّعة.",
        "دراما اجتماعية تسلّط الضوء على العلاقات الأسرية وقيم المجتمع.",
        "مغامرة مثيرة عن البحث عن الحقيقة وإعادة اكتشاف الذات."
    )

    // عيّنات بث اختبار مجانية عامة (HLS + MP4).
    private val hlsSample = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    private val mp4Sample = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"

    private val allSeries: List<Series> = titles.mapIndexed { i, title ->
        val count = 8 + (i % 5)
        Series(
            id = "s%02d".format(i + 1),
            title = title,
            poster = "https://picsum.photos/seed/dizihub${i + 1}/400/600",
            story = stories[i % stories.size],
            info = "${2020 + (i % 5)} • دراما • $count حلقة",
            genres = if (i % 2 == 0) listOf("دراما", "رومانسي") else listOf("تشويق", "عائلي"),
            rating = "8.${i % 9}"
        )
    }

    private val episodes: Map<String, List<Episode>> = allSeries.associate { series ->
        val count = 8 + (allSeries.indexOf(series) % 5)
        val list = (1..count).map { n ->
            Episode(
                id = "${series.id}_e$n",
                seriesId = series.id,
                seriesTitle = series.title,
                poster = series.poster,
                number = n,
                title = "الحلقة $n",
                streams = listOf(
                    ServerStream("سيرفر HLS", hlsSample),
                    ServerStream("سيرفر MP4", mp4Sample)
                )
            )
        }
        series.id to list
    }

    // تغذية "أحدث الحلقات": أحدث حلقة من كل مسلسل ثم الأقدم تدريجياً.
    private val allEpisodes: List<Episode> = buildList {
        var round = 0
        while (true) {
            var added = false
            for (series in allSeries) {
                val list = episodes[series.id].orEmpty()
                val idx = list.lastIndex - round
                if (idx >= 0) {
                    add(list[idx])
                    added = true
                }
            }
            if (!added) break
            round++
        }
    }

    override suspend fun latestSeries(page: Int): List<Series> = paginate(allSeries, page)

    override suspend fun latestEpisodes(page: Int): List<Episode> = paginate(allEpisodes, page)

    override suspend fun search(query: String, page: Int): List<Series> {
        if (query.isBlank()) return emptyList()
        val result = allSeries.filter { it.title.contains(query.trim(), ignoreCase = true) }
        return paginate(result, page)
    }

    override suspend fun seriesDetail(id: String): Series =
        allSeries.firstOrNull { it.id == id } ?: allSeries.first()

    override suspend fun seriesEpisodes(seriesId: String): List<Episode> =
        episodes[seriesId].orEmpty()

    override suspend fun resolveStream(episode: Episode, server: ServerStream): String = server.url

    override suspend fun episodeServers(episode: Episode): List<ServerStream> =
        episode.streams.ifEmpty {
            listOf(
                ServerStream("سيرفر HLS", hlsSample),
                ServerStream("سيرفر MP4", mp4Sample)
            )
        }

    private fun <T> paginate(list: List<T>, page: Int): List<T> {
        val start = (page - 1).coerceAtLeast(0) * pageSize
        if (start >= list.size) return emptyList()
        val end = minOf(start + pageSize, list.size)
        return list.subList(start, end)
    }
}
