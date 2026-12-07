package com.mysh.dizihub.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mysh.dizihub.ui.components.DiziLogo
import com.mysh.dizihub.ui.components.PrimaryButton
import com.mysh.dizihub.ui.theme.Brand
import com.mysh.dizihub.ui.theme.GlassStroke
import com.mysh.dizihub.ui.theme.OnBrand
import com.mysh.dizihub.ui.theme.TextMuted
import com.mysh.dizihub.ui.theme.TextPrimary
import com.mysh.dizihub.ui.theme.TextSecondary

@Composable
internal fun DialogCard(
    dismissible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = { if (dismissible) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xD9060A12), Color(0xE6060A12)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier
                    .widthIn(min = 480.dp, max = 720.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF16202F), Color(0xFF0D1420)))
                    )
                    .border(1.dp, GlassStroke, RoundedCornerShape(22.dp))
                    .padding(32.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DiziLogo(dimension = 30.dp)
                    Text(
                        "DiziHub",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                Column(Modifier.fillMaxWidth().padding(top = 16.dp)) { content() }
            }
        }
    }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(12.dp))
            .background(if (focused) Color(0x22FFFFFF) else Color.Transparent)
            .then(if (focused) Modifier.border(2.dp, TextSecondary, RoundedCornerShape(12.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
    }
}

@Composable
fun BanScreen(reason: String, until: String) {
    DialogCard(dismissible = false, onDismiss = {}) {
        Text("تم إيقاف الوصول", style = MaterialTheme.typography.headlineMedium, color = Brand)
        Text(
            reason.ifBlank { "تم حظر استخدام هذا التطبيق على هذا الجهاز." },
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            modifier = Modifier.padding(top = 16.dp)
        )
        if (until.isNotBlank()) {
            Text(
                "ينتهي الحظر: $until",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        Text(
            "للتواصل مع الدعم الفني أرسل معرّف الجهاز الظاهر في الإعدادات",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.padding(top = 18.dp)
        )
    }
}

@Composable
fun MaintenanceScreen(message: String) {
    DialogCard(dismissible = false, onDismiss = {}) {
        Text("أعمال صيانة", style = MaterialTheme.typography.headlineMedium, color = Brand)
        Text(
            message.ifBlank { "التطبيق تحت الصيانة حالياً، يرجى المحاولة لاحقاً." },
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            "نعمل على تحسين الخدمة، شكراً لصبركم",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.padding(top = 18.dp)
        )
    }
}

@Composable
fun NotificationDialog(title: String, message: String, onClose: () -> Unit) {
    DialogCard(dismissible = true, onDismiss = onClose) {
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) {
            runCatching { focusRequester.requestFocus() }
        }
        Text(title.ifBlank { "إشعار" }, style = MaterialTheme.typography.titleLarge, color = Brand)
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            modifier = Modifier.padding(top = 14.dp)
        )
        Row(
            Modifier.fillMaxWidth().padding(top = 24.dp),
            horizontalArrangement = Arrangement.End
        ) {
            PrimaryButton(
                text = "حسناً",
                onClick = onClose,
                modifier = Modifier.focusRequester(focusRequester)
            )
        }
    }
}
