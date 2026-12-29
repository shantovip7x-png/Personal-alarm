package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AlarmOn
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BanglaFormatter
import com.example.data.ScheduleMode
import com.example.ui.ReminderUiState
import com.example.ui.theme.LocalReminderStatusColors
import com.example.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    state: ReminderUiState,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onRescheduleAll: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit
) {
    var batteryGuideExpanded by remember { mutableStateOf(true) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "পিছনে যান",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "সেটিংস ও নির্ভরযোগ্যতা",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "পারমিশন, ব্যাটারি গাইড ও রিবুট সুরক্ষা",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SectionLabel("পারমিশন স্ট্যাটাস")
            }

            item {
                PermissionStatusCard(
                    icon = Icons.Rounded.Notifications,
                    title = "নোটিফিকেশন পারমিশন",
                    description = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        "Android 13+ এ রিমাইন্ডার দেখাতে POST_NOTIFICATIONS অনুমতি জরুরি। অনুমতি না দিলে অ্যাপ ক্র্যাশ না করে সতর্কতা দেখাবে।"
                    } else {
                        "এই Android সংস্করণে নোটিফিকেশন অনুমতি সিস্টেম সেটিংস থেকে নিয়ন্ত্রণ করা যায়।"
                    },
                    isGranted = state.hasNotificationPermission,
                    statusText = if (state.hasNotificationPermission) "অনুমোদিত" else "অনুমতি নেই",
                    actionLabel = if (state.hasNotificationPermission) "সেটিংস খুলুন" else "পারমিশন দিন",
                    testTag = "settings_notif_permission_button",
                    onAction = if (state.hasNotificationPermission) {
                        onOpenNotificationSettings
                    } else {
                        onRequestNotificationPermission
                    }
                )
            }

            item {
                PermissionStatusCard(
                    icon = Icons.Rounded.AlarmOn,
                    title = "Exact Alarm পারমিশন (Android 12+)",
                    description = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (state.canScheduleExactAlarms) {
                            "নির্ভুল সময়ে (exactAllowWhileIdle) অ্যালার্ম চালু আছে।"
                        } else {
                            "অনুমতি বন্ধ আছে। অ্যাপ ক্র্যাশ না করে বিকল্প মোড (inexactAllowWhileIdle) ব্যবহার করছে।"
                        }
                    } else {
                        "এই Android সংস্করণে আলাদা Exact Alarm অনুমতি লাগে না; নির্ভুল অ্যালার্ম স্বয়ংক্রিয়ভাবে কাজ করে।"
                    },
                    isGranted = state.canScheduleExactAlarms,
                    statusText = if (state.canScheduleExactAlarms) {
                        "নির্ভুল সময় (Exact)"
                    } else {
                        "বিকল্প সময় (Inexact)"
                    },
                    actionLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (state.canScheduleExactAlarms) "সেটিংস দেখুন" else "পারমিশন দিন"
                    } else {
                        null
                    },
                    testTag = "settings_exact_permission_button",
                    onAction = onRequestExactAlarmPermission
                )
            }

            item {
                SectionLabel("ব্যাকগ্রাউন্ড ও রিবুট সুরক্ষা")
            }

            item {
                RebootProtectionCard(
                    timezoneId = state.timezoneId,
                    lastRescheduledAt = state.lastRescheduledAt,
                    scheduleMode = state.scheduleMode,
                    onRescheduleAll = onRescheduleAll
                )
            }

            item {
                BatteryOptimizationGuideCard(
                    isIgnoringOptimization = state.isIgnoringBatteryOptimizations,
                    expanded = batteryGuideExpanded,
                    onToggleExpand = { batteryGuideExpanded = !batteryGuideExpanded },
                    onOpenBatterySettings = onOpenBatterySettings
                )
            }

            item {
                SectionLabel("থিম (Color Matrix)")
            }

            item {
                ThemeMatrixCard(
                    selectedMode = state.themeMode,
                    onSelectMode = onThemeModeSelected
                )
            }

            item {
                SectionLabel("রিয়েল ডিভাইস টেস্ট নির্দেশনা")
            }

            item {
                RealDeviceTestGuideCard()
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
    )
}

@Composable
private fun PermissionStatusCard(
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    statusText: String,
    actionLabel: String?,
    testTag: String,
    onAction: () -> Unit
) {
    val statusColors = LocalReminderStatusColors.current
    val badgeBg = if (isGranted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        statusColors.warningContainer
    }
    val badgeFg = if (isGranted) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        statusColors.onWarningContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = badgeBg,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isGranted) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.WarningAmber
                                },
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeFg
                            )
                        }
                    }
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (actionLabel != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (isGranted) {
                        OutlinedButton(
                            onClick = onAction,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag(testTag)
                        ) {
                            Text(actionLabel)
                        }
                    } else {
                        Button(
                            onClick = onAction,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag(testTag)
                        ) {
                            Text(actionLabel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RebootProtectionCard(
    timezoneId: String,
    lastRescheduledAt: Long,
    scheduleMode: ScheduleMode,
    onRescheduleAll: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Reboot-এর পর রিমাইন্ডার আবার সেট হবে",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "ফোন রিস্টার্ট (BOOT_COMPLETED), অ্যাপ আপডেট অথবা টাইমজোন পরিবর্তন হলে চালু থাকা সব রিমাইন্ডার স্বয়ংক্রিয়ভাবে পুনরায় শিডিউল হয়।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InfoLine(
                        icon = Icons.Rounded.Schedule,
                        label = "টাইমজোন",
                        value = timezoneId
                    )
                    InfoLine(
                        icon = Icons.Rounded.Refresh,
                        label = "সর্বশেষ সিঙ্ক",
                        value = BanglaFormatter.formatTimestamp(lastRescheduledAt)
                    )
                    InfoLine(
                        icon = Icons.Rounded.AlarmOn,
                        label = "শিডিউল মোড",
                        value = if (scheduleMode == ScheduleMode.EXACT) {
                            "exactAllowWhileIdle"
                        } else {
                            "inexactAllowWhileIdle (ফলব্যাক)"
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FilledTonalButton(
                    onClick = onRescheduleAll,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("settings_reschedule_all_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("সব রিমাইন্ডার রি-শিডিউল করুন")
                }
            }
        }
    }
}

@Composable
private fun InfoLine(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun BatteryOptimizationGuideCard(
    isIgnoringOptimization: Boolean,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val statusColors = LocalReminderStatusColors.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isIgnoringOptimization) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        statusColors.warningContainer
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.BatterySaver,
                            contentDescription = null,
                            tint = if (isIgnoringOptimization) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                statusColors.onWarningContainer
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ব্যাটারি অপটিমাইজেশন বন্ধের গাইড",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isIgnoringOptimization) {
                            "স্ট্যাটাস: অনিয়ন্ত্রিত (সুপারিশকৃত)"
                        } else {
                            "স্ট্যাটাস: অপটিমাইজড (দেরি হতে পারে)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "গাইড লুকান" else "গাইড দেখুন"
                    )
                }
            }

            Text(
                text = "কিছু Android ফোনের ব্যাটারি সেভার রিমাইন্ডারে দেরি করতে পারে। আমরা জোর করে কিছু বন্ধ করি না — চাইলে নিজেই নিচের ধাপ অনুসরণ করতে পারেন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OemTipRow("Xiaomi / Redmi / POCO", "Settings → Apps → দৈনিক রিমাইন্ডার → Battery saver → No restrictions।")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    OemTipRow("Samsung", "Settings → Apps → দৈনিক রিমাইন্ডার → Battery → Unrestricted নির্বাচন করুন।")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    OemTipRow("Oppo / Realme / OnePlus", "Battery → App battery management → Allow background activity চালু করুন।")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    OemTipRow("Vivo / iQOO", "Background power consumption → High background power usage অনুমোদন করুন।")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onOpenBatterySettings,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("settings_battery_guide_button")
                ) {
                    Text("ব্যাটারি সেটিংস দেখুন")
                }
            }
        }
    }
}

@Composable
private fun OemTipRow(brand: String, instruction: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = brand,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = instruction,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemeMatrixCard(
    selectedMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit
) {
    val options = listOf(
        ThemeMode.SYSTEM to "সিস্টেম",
        ThemeMode.LIGHT to "লাইট",
        ThemeMode.DARK to "ডার্ক"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "থিম পছন্দ ও কালার টোকেন",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                options.forEachIndexed { index, (mode, label) ->
                    SegmentedButton(
                        selected = selectedMode == mode,
                        onClick = { onSelectMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("theme_option_${mode.name.lowercase()}")
                    ) {
                        Text(label)
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColorTokenSwatch("Primary", MaterialTheme.colorScheme.primary)
                ColorTokenSwatch("Secondary", MaterialTheme.colorScheme.secondary)
                ColorTokenSwatch("Background", MaterialTheme.colorScheme.background)
                ColorTokenSwatch("Surface", MaterialTheme.colorScheme.surfaceContainerHigh)
                ColorTokenSwatch("Error", MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun ColorTokenSwatch(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RealDeviceTestGuideCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhoneAndroid,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "আসল ফোনে পরীক্ষা করুন",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Emulator-এ Doze মোড ও ফোন ব্র্যান্ডের ব্যাটারি কিলার ঠিকমতো দেখা যায় না। নির্ভরযোগ্যতা নিশ্চিত করতে আসল ফোনে পরীক্ষা করুন:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "১. হোম থেকে “Test Notification” চেপে সাউন্ড ও ভাইব্রেশন দেখুন।\n" +
                    "২. নোটিফিকেশন থেকে “৫ মিনিট স্নুজ” চেপে অপেক্ষা করুন।\n" +
                    "৩. বর্তমান সময়ের ২ মিনিট পরের সময় সেট করে স্ক্রিন লক করে দেখুন।\n" +
                    "৪. ফোন Reboot করে নিশ্চিত হোন অ্যালার্ম পুনরায় সেট হয়েছে।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
