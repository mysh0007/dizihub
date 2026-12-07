package com.mysh.dizihub.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.mysh.dizihub.ui.components.PrimaryButton
import com.mysh.dizihub.ui.theme.Brand
import com.mysh.dizihub.ui.theme.TextPrimary

@Composable
fun UpdateDialog(
    latestVersion: String,
    mandatory: Boolean,
    downloading: Boolean,
    progress: Float,
    onUpdate: () -> Unit,
    onLater: () -> Unit
) {
    DialogCard(dismissible = !mandatory, onDismiss = onLater) {
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
        Text("توفّر تحديث جديد", style = MaterialTheme.typography.headlineMedium, color = Brand)
        Text(
            "الإصدار الجديد: $latestVersion",
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            modifier = Modifier.padding(top = 14.dp)
        )
        if (downloading) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                color = Brand
            )
            Text(
                "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PrimaryButton(
                if (downloading) "جارٍ التنزيل…" else "تحديث الآن",
                onClick = onUpdate,
                modifier = Modifier.focusRequester(focusRequester)
            )
            if (!mandatory) {
                GhostButton("لاحقاً", onClick = onLater)
            }
        }
    }
}

@Composable
fun ResumeDialog(
    positionText: String,
    onResume: () -> Unit,
    onRestart: () -> Unit
) {
    DialogCard(dismissible = false, onDismiss = {}) {
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
        Text("متابعة المشاهدة", style = MaterialTheme.typography.titleLarge, color = Brand)
        Text(
            "هل تريد استكمال الحلقة من آخر توقّف؟",
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            modifier = Modifier.padding(top = 14.dp)
        )
        Row(
            Modifier.fillMaxWidth().padding(top = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PrimaryButton(
                "استكمال من $positionText",
                onClick = onResume,
                modifier = Modifier.focusRequester(focusRequester)
            )
            GhostButton("البدء من جديد", onClick = onRestart)
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "تأكيد",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    DialogCard(dismissible = true, onDismiss = onDismiss) {
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
        Text(title, style = MaterialTheme.typography.titleLarge, color = Brand)
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            modifier = Modifier.padding(top = 14.dp)
        )
        Row(
            Modifier.fillMaxWidth().padding(top = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PrimaryButton(confirmText, onClick = onConfirm)
            GhostButton("إلغاء", onClick = onDismiss, modifier = Modifier.focusRequester(focusRequester))
        }
    }
}
