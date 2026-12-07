package com.mysh.dizihub.data

import kotlinx.serialization.Serializable

@Serializable
data class Series(
    val id: String,
    val title: String,
    val poster: String = "",
    val story: String = "",
    val info: String = "",
    val genres: List<String> = emptyList(),
    val rating: String = ""
)

@Serializable
data class ServerStream(
    val name: String,
    val url: String
)

@Serializable
data class Episode(
    val id: String,
    val seriesId: String,
    val seriesTitle: String,
    val poster: String = "",
    val number: Int = 0,
    val title: String = "",
    val streams: List<ServerStream> = emptyList()
)

@Serializable
data class WatchProgress(
    val episodeId: String,
    val seriesId: String,
    val seriesTitle: String,
    val poster: String = "",
    val episodeNumber: Int = 0,
    val episodeTitle: String = "",
    val lastPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val updatedAt: Long = 0L
) {
    val fraction: Float
        get() = if (durationMs <= 0L) 0f else (lastPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
}

@Serializable
data class FavoriteItem(
    val seriesId: String,
    val title: String,
    val poster: String = "",
    val addedAt: Long = 0L
)

@Serializable
data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val showOnce: Boolean = false
)

@Serializable
data class AppStatus(
    val banned: Boolean = false,
    val banReason: String = "",
    val bannedUntil: String = "",
    val maintenance: Boolean = false,
    val maintenanceMessage: String = "",
    val latestVersionCode: Int = 0,
    val latestVersionName: String = "",
    val updateUrl: String = "",
    val isMandatory: Boolean = false,
    val shortId: String = "",
    val notifications: List<AppNotification> = emptyList()
) {
    companion object {
        val OK = AppStatus()
    }
}

@Serializable
data class ReportEntry(
    val type: String,
    val message: String = "",
    val ts: Long = 0L,
    val fields: Map<String, String> = emptyMap()
)
