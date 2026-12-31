package com.example.ui.screens

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.audio.AmbientTrack
import com.example.data.ShayariLanguage
import com.example.data.UserPrefsState
import com.example.notifications.DailyShayariNotificationManager
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlumShadow
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.WarmIvory
import com.example.util.UpdateCheckResult
import com.example.widget.ShayariWidgetProvider

@Composable
fun SettingsScreen(
    prefs: UserPrefsState,
    currentTrack: AmbientTrack,
    musicIsPlaying: Boolean,
    totalShayariCount: Int,
    updateResult: UpdateCheckResult,
    onUpdateDailyNotification: (Boolean, Int, Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onOpenMusicSheet: () -> Unit,
    onToggleMusic: () -> Unit,
    onUpdateFontScale: (Float) -> Unit,
    onUpdateDefaultLanguage: (String) -> Unit,
    onUpdateShowAuthor: (Boolean) -> Unit,
    onCheckGithubUpdate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var repoInput by remember(prefs.githubRepoSlug) { mutableStateOf(prefs.githubRepoSlug) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateDailyNotification(true, prefs.notifHour, prefs.notifMinute)
            onSendTestNotification()
            Toast.makeText(context, context.getString(R.string.notif_test_sent), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, context.getString(R.string.notif_permission_needed), Toast.LENGTH_LONG).show()
        }
    }

    val presetTimes = listOf(
        8 to "8 AM",
        13 to "1 PM",
        19 to "7 PM",
        21 to "9 PM",
        23 to "11 PM"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Mahal Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = BrightGold
                )
                Text(
                    text = "Daily notifications, audio, widget & GitHub APK updates",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedParchment
                )
            }
        }

        // 1. Daily Notifications
        item {
            SettingsCard(
                icon = Icons.Rounded.NotificationsActive,
                title = "Daily Status Notifications",
                subtitle = "Get a fresh broken heart or royal shayari every day"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (prefs.dailyNotifEnabled) "Enabled daily" else "Paused",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (prefs.dailyNotifEnabled) BrightGold else MutedParchment
                    )
                    Switch(
                        checked = prefs.dailyNotifEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !DailyShayariNotificationManager.hasNotificationPermission(context)
                            ) {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onUpdateDailyNotification(enable, prefs.notifHour, prefs.notifMinute)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianVoid,
                            checkedTrackColor = AntiqueGold,
                            uncheckedThumbColor = MutedParchment,
                            uncheckedTrackColor = PlumShadow
                        ),
                        modifier = Modifier.testTag("daily_notif_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Reminder Time", style = MaterialTheme.typography.labelMedium, color = MutedParchment)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetTimes.forEach { (hour, label) ->
                        val selected = prefs.notifHour == hour
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onUpdateDailyNotification(prefs.dailyNotifEnabled, hour, 0)
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.24f),
                                selectedLabelColor = BrightGold,
                                containerColor = PlumShadow,
                                labelColor = MutedParchment
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !DailyShayariNotificationManager.hasNotificationPermission(context)
                        ) {
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSendTestNotification()
                            Toast.makeText(context, context.getString(R.string.notif_test_sent), Toast.LENGTH_SHORT).show()
                        }
                    },
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_notif_btn")
                ) {
                    Text("Send Test Daily Notification", color = BrightGold)
                }
            }
        }

        // 2. Ambient Background Music
        item {
            SettingsCard(
                icon = Icons.Rounded.MusicNote,
                title = "Background Ambient Music",
                subtitle = "Active track: ${currentTrack.title} • ${if (musicIsPlaying) "Playing" else "Stopped"}"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleMusic,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGold,
                            contentColor = ObsidianVoid
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (musicIsPlaying) "Pause Audio" else "Play Audio")
                    }
                    OutlinedButton(
                        onClick = onOpenMusicSheet,
                        border = BorderStroke(1.dp, GoldHairline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Change Track", color = WarmIvory)
                    }
                }
            }
        }

        // 3. Home Screen Random Shayari Widget
        item {
            SettingsCard(
                icon = Icons.Rounded.AddToHomeScreen,
                title = "Home Screen Shayari Widget",
                subtitle = "Show random broken heart & royal lines on your launcher"
            ) {
                // Visual preview card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF1A1522), Color(0xFF100D16), Color(0xFF1B1018)))
                            )
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("SHAYARI MAHAL", style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
                            Text("BROKEN HEART", style = MaterialTheme.typography.labelSmall, color = BrightGold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Toote hue dil ki khamoshi bhi ek shayari hoti hai...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmIvory
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            val manager = context.getSystemService(AppWidgetManager::class.java)
                            val provider = ComponentName(context, ShayariWidgetProvider::class.java)
                            if (manager != null && manager.isRequestPinAppWidgetSupported) {
                                manager.requestPinAppWidget(provider, null, null)
                                return@Button
                            }
                        }
                        Toast.makeText(
                            context,
                            context.getString(R.string.widget_pin_unsupported),
                            Toast.LENGTH_LONG
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlumShadow,
                        contentColor = BrightGold
                    ),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_widget_btn")
                ) {
                    Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Widget to Home Screen")
                }
            }
        }

        // 4. Reading Preferences
        item {
            SettingsCard(
                icon = Icons.Rounded.TextFields,
                title = "Reading & Display Preferences",
                subtitle = "Auto-fits all Android phone & tablet screens"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Shayari Font Size", style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                    Text("${(prefs.readingFontScale * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                }
                Slider(
                    value = prefs.readingFontScale,
                    onValueChange = onUpdateFontScale,
                    valueRange = 0.85f..1.35f,
                    colors = SliderDefaults.colors(
                        thumbColor = BrightGold,
                        activeTrackColor = AntiqueGold,
                        inactiveTrackColor = PlumShadow
                    )
                )

                Text("Default Language Filter", style = MaterialTheme.typography.labelMedium, color = MutedParchment)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShayariLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = prefs.defaultLanguage == lang.code,
                            onClick = { onUpdateDefaultLanguage(lang.code) },
                            label = { Text(lang.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold.copy(alpha = 0.24f),
                                selectedLabelColor = BrightGold,
                                containerColor = PlumShadow,
                                labelColor = MutedParchment
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Show Author Signature", style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
                    Switch(
                        checked = prefs.showAuthorWatermark,
                        onCheckedChange = onUpdateShowAuthor,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianVoid,
                            checkedTrackColor = AntiqueGold,
                            uncheckedThumbColor = MutedParchment,
                            uncheckedTrackColor = PlumShadow
                        )
                    )
                }
            }
        }

        // 5. GitHub APK Direct Updates
        item {
            SettingsCard(
                icon = Icons.Rounded.SystemUpdate,
                title = "App Version & GitHub Updates",
                subtitle = "By Dk Enterprisess Coder Dk • v${BuildConfig.VERSION_NAME} • $totalShayariCount offline shayaris"
            ) {
                OutlinedTextField(
                    value = repoInput,
                    onValueChange = { repoInput = it },
                    label = { Text("GitHub Repo (owner/repo)") },
                    placeholder = { Text("e.g. myusername/shayari-mahal") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_repo_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiqueGold,
                        unfocusedBorderColor = GoldHairline,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory,
                        cursorColor = AntiqueGold
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onCheckGithubUpdate(repoInput) },
                    enabled = updateResult !is UpdateCheckResult.Checking,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueGold,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("check_update_btn")
                ) {
                    if (updateResult is UpdateCheckResult.Checking) {
                        CircularProgressIndicator(
                            color = ObsidianVoid,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("Check GitHub Release Update")
                }

                Spacer(modifier = Modifier.height(8.dp))
                when (updateResult) {
                    is UpdateCheckResult.UpToDate -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = RoyalEmerald, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "You are on the latest version (v${updateResult.currentVersion}).",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalEmerald
                            )
                        }
                    }
                    is UpdateCheckResult.UpdateAvailable -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AntiqueGold.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "New Version v${updateResult.latestVersion} Available!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrightGold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    updateResult.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmIvory
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(updateResult.downloadUrl))
                                        context.startActivity(intent)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AntiqueGold,
                                        contentColor = ObsidianVoid
                                    )
                                ) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (updateResult.isDirectApk) "Download APK Update" else "Open Release")
                                }
                            }
                        }
                    }
                    is UpdateCheckResult.Error -> {
                        Text(
                            text = updateResult.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedParchment
                        )
                    }
                    else -> {
                        Text(
                            text = "Push this project to GitHub — the bundled workflow automatically builds an installable APK on every push or tag.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedParchment
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = VelvetCharcoal,
        border = BorderStroke(1.dp, GoldHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AntiqueGold,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedParchment)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}
