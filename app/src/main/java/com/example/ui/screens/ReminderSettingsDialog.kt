package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.AnimalBuddy
import com.example.data.AppLanguage
import com.example.notifications.ReminderConfig
import com.example.notifications.SafariNotificationHelper
import com.example.ui.components.BuddyAvatar
import com.example.ui.components.TactileSafariButton
import com.example.ui.theme.ForestInk
import com.example.ui.theme.ForestMutedInk
import com.example.ui.theme.JungleBackground
import com.example.ui.theme.JungleEmerald
import com.example.ui.theme.JungleEmeraldContainer
import com.example.ui.theme.JungleSandBorder
import com.example.ui.theme.JungleSurface
import com.example.ui.theme.JungleSurfaceVariant
import com.example.ui.theme.MangoSunshine
import com.example.ui.theme.SoftRetryAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderSettingsDialog(
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var config by remember { mutableStateOf(SafariNotificationHelper.loadConfig(context, language)) }
    var statusText by remember { mutableStateOf("") }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            SafariNotificationHelper.saveConfig(context, config)
            val sent = SafariNotificationHelper.showCustomNotificationNow(
                context = context,
                title = config.customTitle,
                message = config.customMessage
            )
            statusText = if (sent) {
                if (language == AppLanguage.NEPALI) "सूचना पठाइयो!" else "Notification sent!"
            } else ""
        } else {
            permissionDeniedNote = true
        }
    }

    fun requestOrSendPreview(saveAlso: Boolean) {
        if (saveAlso) {
            SafariNotificationHelper.saveConfig(context, config)
        }
        if (SafariNotificationHelper.hasNotificationPermission(context)) {
            SafariNotificationHelper.showCustomNotificationNow(
                context = context,
                title = config.customTitle,
                message = config.customMessage
            )
            statusText = if (language == AppLanguage.NEPALI) "सूचना पठाइयो!" else "Custom notification sent!"
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val presetTimes = listOf(
        Triple(16, 0, "4:00 PM"),
        Triple(17, 30, "5:30 PM"),
        Triple(19, 0, "7:00 PM")
    )

    val presetMessages = if (language == AppLanguage.NEPALI) {
        listOf(
            "आरवको सफारी समय!" to "कक्षा २ को तयारीका लागि आज ३ सुनौला तारा जितौँ!",
            "गुणा र शब्द खेल!" to "आउनुहोस् आरव! ५ मिनेट रमाइलो गणित र नेपाली खेलौँ।",
            "सुत्नु अघिको कथा" to "बाँदर वाक्य लहरा खेलेर नयाँ स्टिकर खोलौँ!"
        )
    } else {
        listOf(
            "Aarav's Safari Time!" to "2 months to Class 2! Let's earn 3 golden stars today!",
            "Multiplication Quest!" to "Ready Aarav? Let's practice ×2 and ×5 berry baskets!",
            "Bedtime Word Fun!" to "Play Parrot Word Nest & unlock a new Safari Sticker!"
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = JungleSurface,
            border = BorderStroke(2.dp, JungleSandBorder),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BuddyAvatar(buddy = AnimalBuddy.AARAV, size = 48.dp, animateBob = true)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.NEPALI) "आरवको सूचना सेटिङ" else "Custom Reminders",
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestInk
                        )
                        Text(
                            text = if (language == AppLanguage.NEPALI) "दैनिक अध्ययन सूचना मिलाउनुहोस्" else "Daily Class 2 prep alerts for Aarav",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ForestMutedInk
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = JungleSurfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == AppLanguage.NEPALI) "दैनिक रिमाइन्डर" else "Daily Reminder",
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestInk
                        )
                        Switch(
                            checked = config.enabled,
                            onCheckedChange = { enabled ->
                                config = config.copy(enabled = enabled)
                                if (enabled && !SafariNotificationHelper.hasNotificationPermission(context) &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                ) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = JungleEmerald
                            ),
                            modifier = Modifier.testTag("reminder_enabled_switch")
                        )
                    }
                }

                Text(
                    text = if (language == AppLanguage.NEPALI) "समय छान्नुहोस्" else "Reminder Time",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestInk
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetTimes.forEach { (h, m, label) ->
                        val selected = config.hour == h && config.minute == m
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .minimumInteractiveComponentSize()
                                .clickable { config = config.copy(hour = h, minute = m) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) JungleEmeraldContainer else JungleBackground,
                            border = BorderStroke(1.5.dp, if (selected) JungleEmerald else JungleSandBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = if (selected) JungleEmerald else ForestMutedInk,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ForestInk
                                )
                            }
                        }
                    }
                }

                Text(
                    text = if (language == AppLanguage.NEPALI) "सन्देश छान्नुहोस् वा लेख्नुहोस्" else "Quick Message Templates",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestInk
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetMessages.forEach { (title, msg) ->
                        val selected = config.customTitle == title
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    config = config.copy(customTitle = title, customMessage = msg)
                                },
                            shape = RoundedCornerShape(50),
                            color = if (selected) MangoSunshine else JungleBackground,
                            border = BorderStroke(1.dp, if (selected) MangoSunshine else JungleSandBorder)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else ForestInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = config.customTitle,
                    onValueChange = { if (it.length <= 42) config = config.copy(customTitle = it) },
                    label = { Text(if (language == AppLanguage.NEPALI) "सूचना शीर्षक" else "Notification Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JungleEmerald,
                        unfocusedBorderColor = JungleSandBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_title_input")
                )

                OutlinedTextField(
                    value = config.customMessage,
                    onValueChange = { if (it.length <= 120) config = config.copy(customMessage = it) },
                    label = { Text(if (language == AppLanguage.NEPALI) "सूचना सन्देश" else "Custom Message") },
                    maxLines = 2,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JungleEmerald,
                        unfocusedBorderColor = JungleSandBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_message_input")
                )

                if (permissionDeniedNote) {
                    Text(
                        text = if (language == AppLanguage.NEPALI) {
                            "कृपया सूचना अनुमति खोल्नुहोस्।"
                        } else {
                            "Please allow notification permission to preview alerts."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftRetryAmber
                    )
                }

                if (statusText.isNotEmpty()) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleMedium,
                        color = JungleEmerald
                    )
                }

                TactileSafariButton(
                    text = if (language == AppLanguage.NEPALI) "अहिले सूचना हेर्नुहोस्" else "Send Preview Notification",
                    onClick = { requestOrSendPreview(saveAlso = true) },
                    containerColor = MangoSunshine,
                    testTag = "send_test_notification_button",
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = Color.White
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(if (language == AppLanguage.NEPALI) "बन्द गर्नुहोस्" else "Close")
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    TactileSafariButton(
                        text = if (language == AppLanguage.NEPALI) "सुरक्षित गर्नुहोस्" else "Save",
                        onClick = {
                            SafariNotificationHelper.saveConfig(context, config)
                            onDismiss()
                        },
                        containerColor = JungleEmerald,
                        testTag = "save_reminder_button"
                    )
                }
            }
        }
    }
}
