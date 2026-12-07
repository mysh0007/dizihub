package com.mysh.dizihub.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request

object SiteConfig {
    private const val PREFS = "dizihub_site_prefs"
    private const val KEY_DOMAIN = "dynamic_domain"
    private const val DEFAULT_BASE = "https://3iskk.xyz"

    @Volatile
    var baseUrl: String = DEFAULT_BASE
        private set

    fun init(context: Context) {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DOMAIN, null)
        if (!saved.isNullOrBlank()) {
            baseUrl = saved.trimEnd('/')
        }
    }

    fun updateDomain(context: Context?, rawDomain: String?) {
        val cleaned = rawDomain?.trim()?.trimEnd('/') ?: return
        if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
            baseUrl = cleaned
            context?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                ?.edit()
                ?.putString(KEY_DOMAIN, cleaned)
                ?.apply()
        }
    }
}

class Backend(
    private val identity: DeviceIdentityProvider,
    private val appContext: Context? = null
) {
    private val client = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true; isLenient = true; coerceInputValues = true }

    val deviceFields: Map<String, String>
        get() = linkedMapOf(
            "app_id" to APP_ID,
            "hardware_id" to identity.hardwareId,
            "device_uuid" to identity.hardwareId,
            "device_model" to identity.deviceModel,
            "android_version" to identity.androidVersion
        )

    suspend fun fetchStatus(): AppStatus = withContext(Dispatchers.IO) {
        if (BASE_URL.isBlank()) return@withContext AppStatus.OK
        runCatching {
            val base = (BASE_URL.trimEnd('/') + "/update.php").toHttpUrlOrNull()
                ?: return@withContext AppStatus.OK
            val urlBuilder = base.newBuilder()
            deviceFields.forEach { (key, value) -> urlBuilder.addQueryParameter(key, value) }
            val request = Request.Builder()
                .url(urlBuilder.build())
                .header("User-Agent", UA)
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val dto = runCatching { json.decodeFromString(UpdateResponse.serializer(), body) }.getOrNull()
                if (response.code == 403 || dto?.banned == true) {
                    return@withContext AppStatus(
                        banned = true,
                        banReason = dto?.banReason.orEmpty(),
                        bannedUntil = dto?.bannedUntil.orEmpty()
                    )
                }
                if (!dto?.faselDomain.isNullOrBlank()) {
                    SiteConfig.updateDomain(appContext, dto?.faselDomain)
                }
                dto?.toStatus() ?: AppStatus.OK
            }
        }.getOrDefault(AppStatus.OK)
    }

    companion object {
        const val APP_ID = "eshq"
        const val BASE_URL = "https://apii.muwassala.com"
        const val UA = "Mozilla/5.0 (Linux; Android 13; Android TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
    }
}

@Serializable
internal data class UpdateResponse(
    val banned: Boolean = false,
    @SerialName("ban_reason") val banReason: String = "",
    @SerialName("banned_until") val bannedUntil: String = "",
    val maintenance: Boolean = false,
    @SerialName("maintenance_message") val maintenanceMessage: String = "",
    @SerialName("fasel_domain") val faselDomain: String = "",
    @SerialName("latest_version") val latestVersion: LatestVersion? = null,
    @SerialName("short_id") val shortId: String = "",
    val notifications: List<NotificationDto> = emptyList()
) {
    fun toStatus(): AppStatus = AppStatus(
        banned = banned,
        banReason = banReason,
        bannedUntil = bannedUntil,
        maintenance = maintenance,
        maintenanceMessage = maintenanceMessage,
        latestVersionCode = latestVersion?.versionCode ?: 0,
        latestVersionName = latestVersion?.versionName.orEmpty(),
        updateUrl = latestVersion?.url.orEmpty(),
        isMandatory = latestVersion?.isMandatory ?: false,
        shortId = shortId,
        notifications = notifications.map { AppNotification(it.id, it.title, it.message, it.showOnce) }
    )
}

@Serializable
internal data class LatestVersion(
    @SerialName("version_code") val versionCode: Int = 0,
    @SerialName("version_name") val versionName: String = "",
    val url: String = "",
    @SerialName("is_mandatory") val isMandatory: Boolean = false
)

@Serializable
internal data class NotificationDto(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    @SerialName("show_once") val showOnce: Boolean = false
)