package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BanglaFormatter
import com.example.data.Reminder

private const val MAX_BODY_CHARS = 160

@Composable
fun EditMessageDialog(
    reminder: Reminder,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var draft by remember(reminder.id, reminder.notificationBody) {
        mutableStateOf(reminder.notificationBody)
    }
    val isValid = draft.trim().isNotEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Text(
                    text = "নোটিফিকেশন বার্তা এডিট",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${reminder.title} • ${BanglaFormatter.formatFullTime(reminder.hour, reminder.minute)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = draft,
                    onValueChange = { next ->
                        if (next.length <= MAX_BODY_CHARS) {
                            draft = next
                        }
                    },
                    label = { Text("নোটিফিকেশনের টেক্সট") },
                    supportingText = {
                        Text("${BanglaFormatter.toBanglaNumber(draft.length)} / ${BanglaFormatter.toBanglaNumber(MAX_BODY_CHARS)}")
                    },
                    isError = !isValid,
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("message_input_field")
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = { draft = reminder.kind.defaultBody },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("message_reset_default_button")
                ) {
                    Text("ডিফল্ট বার্তা ফিরিয়ে আনুন")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("message_cancel_button")
                    ) {
                        Text("বাতিল")
                    }
                    Button(
                        onClick = { onConfirm(draft.trim()) },
                        enabled = isValid,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("message_save_button")
                    ) {
                        Text("সেভ করুন")
                    }
                }
            }
        }
    }
}
