package com.mysh.dizihub.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mysh.dizihub.BuildConfig
import com.mysh.dizihub.data.AppContainer
import com.mysh.dizihub.ui.components.ActionRow
import com.mysh.dizihub.ui.components.DiziLogo
import com.mysh.dizihub.ui.components.DiziWordmark
import com.mysh.dizihub.ui.components.InfoRow
import com.mysh.dizihub.ui.components.SectionHeader
import com.mysh.dizihub.ui.dialogs.ConfirmDialog
import com.mysh.dizihub.ui.theme.Brand
import com.mysh.dizihub.ui.theme.GlassStroke
import com.mysh.dizihub.ui.theme.TextMuted
import kotlinx.coroutines.launch

private enum class ConfirmTarget { HISTORY, FAVORITES }

private fun formatSize(bytes: Long): String {
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1 -> "%.1f م.ب".format(mb)
        kb >= 1 -> "%.1f ك.ب".format(kb)
        else -> "$bytes بايت"
    }
}

@Composable
fun SettingsScreen(container: AppContainer, shortId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf<String?>(null) }
    var checkResult by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf<ConfirmTarget?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 34.dp, vertical = 22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DiziLogo(dimension = 52.dp)
            Column(Modifier.padding(start = 14.dp)) {
                DiziWordmark(fontSize = 26.sp)
                Text(
                    "الإعدادات والدعم الفني",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        SectionHeader("معلومات التطبيق")
        InfoRow("اسم التطبيق", "DiziHub")
        InfoRow("الإصدار", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        InfoRow("معرّف التطبيق", BuildConfig.APPLICATION_ID)

        SectionHeader(
            "الجهاز والدعم الفني",
            subtitle = "أرسل هذه البيانات لفريق الدعم عند وجود مشكلة"
        )
        InfoRow("رمز الجهاز (short_id)", shortId.ifBlank { "—" })
        InfoRow("معرّف الجهاز (hardware_id)", container.identity.hardwareId)
        InfoRow("طراز الجهاز", container.identity.deviceModel)
        InfoRow("نسخة أندرويد", container.identity.androidVersion)
        ActionRow(
            title = "نسخ بيانات الجهاز",
            value = "نسخ",
            onClick = {
                val payload = buildString {
                    append("short_id=").append(shortId.ifBlank { "-" })
                    append(" | hardware_id=").append(container.identity.hardwareId)
                    append(" | model=").append(container.identity.deviceModel)
                    append(" | android=").append(container.identity.androidVersion)
                    append(" | app=").append(BuildConfig.VERSION_NAME)
                }
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("DiziHub device", payload))
                message = "تم نسخ بيانات الجهاز"
            }
        )

        SectionHeader("التحديثات")
        ActionRow(
            title = "فحص التحديثات الآن",
            value = if (checking) "جارٍ الفحص…" else checkResult,
            accent = true,
            onClick = {
                if (!checking) {
                    scope.launch {
                        checking = true
                        val status = container.backend.fetchStatus()
                        checkResult = if (status.latestVersionCode > BuildConfig.VERSION_CODE) {
                            "يتوفّر إصدار أحدث (${status.latestVersionName})"
                        } else {
                            "أنت على أحدث إصدار"
                        }
                        checking = false
                    }
                }
            }
        )

        SectionHeader("إدارة البيانات")
        ActionRow(
            title = "مسح الكاش والصور المؤقتة",
            onClick = {
                val freed = container.clearCache()
                message = "تم تحرير ${formatSize(freed)}"
            }
        )
        ActionRow(
            title = "مسح سجل متابعة المشاهدة",
            onClick = { confirm = ConfirmTarget.HISTORY }
        )
        ActionRow(
            title = "مسح المفضلة",
            onClick = { confirm = ConfirmTarget.FAVORITES }
        )

        message?.let { text ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brand.copy(alpha = 0.12f))
                    .border(1.dp, Brand.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(text, style = MaterialTheme.typography.bodySmall, color = Brand)
            }
        }
        Text(
            "DiziHub © ${BuildConfig.VERSION_NAME} — جميع الحقوق محفوظة",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.padding(top = 22.dp, bottom = 18.dp)
        )
    }

    when (confirm) {
        ConfirmTarget.HISTORY -> ConfirmDialog(
            title = "مسح سجل المتابعة",
            message = "سيتم حذف كل سجل متابعة المشاهدة. هل تريد المتابعة؟",
            confirmText = "مسح",
            onConfirm = {
                container.progress.clearAll()
                confirm = null
                message = "تم مسح سجل المتابعة"
            },
            onDismiss = { confirm = null }
        )
        ConfirmTarget.FAVORITES -> ConfirmDialog(
            title = "مسح المفضلة",
            message = "سيتم حذف كل المسلسلات المفضلة. هل تريد المتابعة؟",
            confirmText = "مسح",
            onConfirm = {
                container.favorites.clear()
                confirm = null
                message = "تم مسح المفضلة"
            },
            onDismiss = { confirm = null }
        )
        null -> Unit
    }
}
