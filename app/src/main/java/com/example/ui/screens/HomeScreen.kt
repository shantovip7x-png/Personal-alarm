package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shower
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.BanglaFormatter
import com.example.data.Reminder
import com.example.data.ReminderKind
import com.example.data.ScheduleMode
import com.example.ui.ReminderUiState
import com.example.ui.UpcomingReminderInfo
import com.example.ui.theme.AppColors
import com.example.ui.theme.LocalReminderStatusColors
import com.example.ui.theme.ThemeMode

@Composable
fun HomeScreen(
    state: ReminderUiState,
    contentPadding: PaddingValues,
    onToggleReminder: (String, Boolean) -> Unit,
    onChangeTimeClick: (Reminder) -> Unit,
    onEditMessageClick: (Reminder) -> Unit,
    onTestNotification: () -> Unit,
    onQuickSnooze: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onRescheduleAll: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val isDark = when (state.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                HomeTopHeader(
                    onOpenSettings = onOpenSettings
                )
            }

            item {
                NextReminderHeroCard(
                    upcoming = state.upcomingReminder,
                    activeCount = state.activeCount,
                    totalCount = state.reminders.size,
                    scheduleMode = state.scheduleMode
                )
            }

            if (!state.hasNotificationPermission) {
                item {
                    InlinePermissionCard(
                        title = "নোটিফিকেশন পারমিশন প্রয়োজন",
                        body = "প্রতিদিন ঠিক সময়ে রিমাইন্ডার পেতে নোটিফিকেশন অনুমতি দিন। অনুমতি না থাকলেও অ্যাপ নিরাপদে চালু থাকবে।",
                        buttonText = "পারমিশন দিন",
                        isErrorTone = true,
                        testTag = "inline_notif_permission_button",
                        onAction = onRequestNotificationPermission
                    )
                }
            } else if (!state.canScheduleExactAlarms) {
                item {
                    InlinePermissionCard(
                        title = "Exact Alarm পারমিশন বন্ধ আছে",
                        body = "Android 12+ এ একদম সঠিক মিনিটে অ্যালার্ম দিতে Exact Alarm চালু করুন। বন্ধ থাকলে বিকল্প মোডে (inexactAllowWhileIdle) নিরাপদে শিডিউল হবে।",
                        buttonText = "পারমিশন দিন",
                        isErrorTone = false,
                        testTag = "inline_exact_permission_button",
                        onAction = onRequestExactAlarmPermission
                    )
                }
            }

            item {
                AnimatedVisibility(visible = state.timezoneChangedNotice) {
                    TimezoneChangedBanner(
                        timezoneId = state.timezoneId,
                        onReschedule = onRescheduleAll
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "দৈনিক রুটিন",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = state.timezoneId.substringAfterLast('/'),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(items = state.reminders, key = { it.id }) { reminder ->
                ReminderRoutineCard(
                    reminder = reminder,
                    isDarkTheme = isDark,
                    nowMillis = state.nowMillis,
                    onToggle = { enabled -> onToggleReminder(reminder.id, enabled) },
                    onChangeTime = { onChangeTimeClick(reminder) },
                    onEditMessage = { onEditMessageClick(reminder) }
                )
            }

            item {
                QuickTestAndSnoozeCard(
                    onTestNotification = onTestNotification,
                    onQuickSnooze = onQuickSnooze
                )
            }

            item {
                OfflineAssuranceFooter()
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HomeTopHeader(
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "দৈনিক রিমাইন্ডার",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Daily Reminder • অফলাইন লোকাল অ্যালার্ম",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("home_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "সেটিংস খুলুন",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun NextReminderHeroCard(
    upcoming: UpcomingReminderInfo?,
    activeCount: Int,
    totalCount: Int,
    scheduleMode: ScheduleMode
) {
    val primary = MaterialTheme.colorScheme.primary
    val deepTone = MaterialTheme.colorScheme.primaryContainer
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    val gradient = Brush.linearGradient(
        colors = listOf(
            primary,
            Color(
                red = (primary.red * 0.82f + deepTone.red * 0.18f),
                green = (primary.green * 0.82f + deepTone.green * 0.18f),
                blue = (primary.blue * 0.82f + deepTone.blue * 0.18f),
                alpha = 1f
            )
        )
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = onPrimary.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "পরবর্তী রিমাইন্ডার",
                                style = MaterialTheme.typography.labelMedium,
                                color = onPrimary
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${BanglaFormatter.toBanglaNumber(activeCount)}/${BanglaFormatter.toBanglaNumber(totalCount)} চালু",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                if (upcoming != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${upcoming.reminder.title} — ${
                                BanglaFormatter.formatFullTime(
                                    upcoming.reminder.hour,
                                    upcoming.reminder.minute
                                )
                            }",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = onPrimary
                        )
                        Text(
                            text = "${upcoming.dayLabel} • ${upcoming.countdownLabel}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = onPrimary.copy(alpha = 0.90f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "সব রিমাইন্ডার বন্ধ আছে",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = onPrimary
                        )
                        Text(
                            text = "দৈনিক নোটিফিকেশন পেতে নিচের যেকোনো কার্ড চালু করুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = onPrimary.copy(alpha = 0.88f)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = onPrimary.copy(alpha = 0.88f),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (scheduleMode == ScheduleMode.EXACT) {
                            "মোড: নির্ভুল সময় (exactAllowWhileIdle)"
                        } else {
                            "মোড: বিকল্প সময় (inexactAllowWhileIdle)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = onPrimary.copy(alpha = 0.92f)
                    )
                }
            }
        }
    }
}

@Composable
private fun InlinePermissionCard(
    title: String,
    body: String,
    buttonText: String,
    isErrorTone: Boolean,
    testTag: String,
    onAction: () -> Unit
) {
    val statusColors = LocalReminderStatusColors.current
    val containerColor = if (isErrorTone) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        statusColors.warningContainer
    }
    val contentColor = if (isErrorTone) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        statusColors.onWarningContainer
    }
    val iconColor = if (isErrorTone) {
        MaterialTheme.colorScheme.error
    } else {
        statusColors.warning
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if (isErrorTone) {
                        Icons.Rounded.NotificationsOff
                    } else {
                        Icons.Rounded.WarningAmber
                    },
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(24.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = contentColor
                    )
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor.copy(alpha = 0.9f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isErrorTone) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        contentColor = if (isErrorTone) {
                            MaterialTheme.colorScheme.onError
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(testTag)
                ) {
                    Text(buttonText)
                }
            }
        }
    }
}

@Composable
private fun TimezoneChangedBanner(
    timezoneId: String,
    onReschedule: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "টাইমজোন আপডেট হয়েছে ($timezoneId)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "রিমাইন্ডারগুলো নতুন স্থানীয় সময়ে সিঙ্ক করা হয়েছে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                )
            }
            FilledTonalButton(
                onClick = onReschedule,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("সিঙ্ক")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderRoutineCard(
    reminder: Reminder,
    isDarkTheme: Boolean,
    nowMillis: Long,
    onToggle: (Boolean) -> Unit,
    onChangeTime: () -> Unit,
    onEditMessage: () -> Unit
) {
    val kind = reminder.kind
    val icon: ImageVector = when (kind) {
        ReminderKind.WAKE_UP -> Icons.Rounded.WbSunny
        ReminderKind.BATH -> Icons.Rounded.Shower
        ReminderKind.SLEEP -> Icons.Rounded.Bedtime
    }

    val borderColor by animateColorAsState(
        targetValue = if (reminder.enabled) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_border"
    )

    val artworkFilter = when {
        !reminder.enabled -> ColorFilter.colorMatrix(AppColors.PausedArtworkColorMatrix)
        isDarkTheme -> ColorFilter.colorMatrix(AppColors.DarkModeArtworkMatrix)
        else -> null
    }

    val nextMillis = BanglaFormatter.computeNextTriggerMillis(
        hour24 = reminder.hour,
        minute = reminder.minute,
        nowMillis = nowMillis
    )
    val nextLabel = if (reminder.enabled) {
        "${BanglaFormatter.formatScheduledDateLabel(nextMillis, nowMillis)} • ${
            BanglaFormatter.formatCountdown(nextMillis, nowMillis)
        }"
    } else {
        "এই রিমাইন্ডারটি এখন বন্ধ আছে"
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(kind.illustrationRes)
    } else {
        null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reminder_card_${reminder.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (reminder.enabled) 2.dp else 0.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column {
            // Illustrated Color Matrix header strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.65f)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                AsyncImage(
                    model = kind.illustrationRes,
                    contentDescription = "${reminder.title} ইলাস্ট্রেশন",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    colorFilter = artworkFilter,
                    modifier = Modifier.fillMaxSize()
                )

                // Soft bottom scrim for legible badges
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Black.copy(alpha = 0.42f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (reminder.enabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = kind.periodLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        color = if (reminder.enabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (reminder.enabled) "চালু" else "বন্ধ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (reminder.enabled) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = reminder.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = BanglaFormatter.formatFullTime(reminder.hour, reminder.minute),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (reminder.enabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = BanglaFormatter.formatClock24(reminder.hour, reminder.minute),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = nextLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Switch(
                        checked = reminder.enabled,
                        onCheckedChange = onToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("toggle_${reminder.id}")
                    )
                }

                // Editable notification message preview box
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = reminder.notificationBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                // Responsive wrapped action buttons (handles large font scales safely)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onChangeTime,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("change_time_${reminder.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("সময় বদলান")
                    }

                    OutlinedButton(
                        onClick = onEditMessage,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("edit_message_${reminder.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("বার্তা এডিট")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickTestAndSnoozeCard(
    onTestNotification: () -> Unit,
    onQuickSnooze: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "তাৎক্ষণিক পরীক্ষা ও স্নুজ",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "নোটিফিকেশন, সাউন্ড, ভাইব্রেশন ও “৫ মিনিট স্নুজ” এখনই পরীক্ষা করে দেখুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTestNotification,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("test_notification_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Test Notification")
                }

                FilledTonalButton(
                    onClick = onQuickSnooze,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("snooze_5_min_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Snooze,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("৫ মিনিট স্নুজ")
                }
            }
        }
    }
}

@Composable
private fun OfflineAssuranceFooter() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "১০০% অফলাইন ও নিরাপদ",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "সব ডেটা শুধু আপনার ফোনেই সেভ থাকে। ফোন Reboot-এর পর চালু রিমাইন্ডারগুলো আবার সেট হবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
