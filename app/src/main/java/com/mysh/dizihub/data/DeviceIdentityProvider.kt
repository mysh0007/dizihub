package com.mysh.dizihub.data

import android.content.Context
import android.os.Build
import android.provider.Settings
import java.security.MessageDigest
import java.util.UUID

/**
 * هوية جهاز ثابتة لا تتغيّر بين التشغيلات ولا بعد إعادة التثبيت (حسب ANDROID_ID)،
 * بطول لا يتجاوز 64 حرفاً، تُرسل مع كل طلب إلى update.php و report.php
 * وتُعرض في شاشة الإعدادات لخدمة الدعم الفني.
 */
class DeviceIdentityProvider(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** معرّف الجهاز الثابت (hardware_id / device_uuid). */
    val hardwareId: String = loadOrCreate()

    /** مطابق لـ hardware_id، يُرسل ضمن الحقول باسم device_uuid. */
    val deviceUuid: String get() = hardwareId

    val deviceModel: String
        get() = Build.MODEL?.trim().takeUnless { it.isNullOrBlank() } ?: "Android TV"

    val androidVersion: String
        get() = Build.VERSION.RELEASE.orEmpty()

    val manufacturer: String
        get() = Build.MANUFACTURER.orEmpty()

    /** ANDROID_ID الخام (للقراءة فقط، غير مُرسل). */
    val androidId: String
        get() = runCatching {
            Settings.Secure.getString(appContext.contentResolver, Settings.Secure.ANDROID_ID).orEmpty()
        }.getOrDefault("")

    private fun loadOrCreate(): String {
        val saved = prefs.getString(KEY_HW, null)
        if (!saved.isNullOrBlank() && saved.length in 8..64) return saved

        val seed = androidId.trim()
        val raw = if (seed.isNotBlank() && seed != "9774d56d682e549c") {
            "th" + sha256(seed)
        } else {
            "tv" + UUID.randomUUID().toString().replace("-", "")
        }
        val id = raw.replace(Regex("[^A-Za-z0-9]"), "").take(64)
        prefs.edit().putString(KEY_HW, id).apply()
        return id
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        val builder = StringBuilder(digest.size * 2)
        for (byte in digest) {
            builder.append(String.format("%02x", byte))
        }
        return builder.toString()
    }

    private companion object {
        const val PREFS = "dizihub_device"
        const val KEY_HW = "hardware_id"
    }
}
