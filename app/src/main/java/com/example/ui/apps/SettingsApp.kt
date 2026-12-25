package com.example.ui.apps

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DisplaySettings
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.components.AppIconOrFallback
import com.example.ui.model.DeviceTelemetry
import com.example.ui.model.IconSizePreset
import com.example.ui.model.InstalledApp
import com.example.ui.model.OrientationMode
import com.example.ui.model.WallpaperPreset
import com.example.ui.system.SystemControllers
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.LocalFluentColors

@Composable
fun SettingsApp(
    activeSection: String,
    isPcMode: Boolean,
    isDarkTheme: Boolean,
    accentPreset: AccentPreset,
    selectedWallpaper: WallpaperPreset,
    customWallpaperUri: String?,
    orientationMode: OrientationMode,
    iconSizePreset: IconSizePreset,
    showPointerIndicator: Boolean,
    telemetry: DeviceTelemetry,
    installedApps: List<InstalledApp>,
    onSelectSection: (String) -> Unit,
    onSetPcMode: (Boolean) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetAccent: (AccentPreset) -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onPickCustomWallpaper: (String) -> Unit,
    onSetOrientation: (OrientationMode) -> Unit,
    onSetIconSize: (IconSizePreset) -> Unit,
    onSetPointerIndicator: (Boolean) -> Unit,
    onLaunchInstalledApp: (InstalledApp) -> Unit
) {
    val fluent = LocalFluentColors.current
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickCustomWallpaper(uri.toString())
        }
    }

    val sections = listOf(
        "Personalization" to Icons.Outlined.Palette,
        "Display" to Icons.Outlined.DisplaySettings,
        "Apps" to Icons.Outlined.Apps,
        "System" to Icons.Outlined.Info
    )

    Row(modifier = Modifier.fillMaxSize()) {
        // Left Navigation Rail
        Column(
            modifier = Modifier
                .width(164.dp)
                .fillMaxHeight()
                .border(width = 0.5.dp, color = fluent.border)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            sections.forEach { (title, icon) ->
                val selected = activeSection == title
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) fluent.accentSubtle else fluent.cardBg.copy(alpha = 0f))
                        .clickable { onSelectSection(title) }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (selected) fluent.accent else fluent.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) fluent.textPrimary else fluent.textSecondary
                    )
                }
            }
        }

        // Right Content Pane
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(18.dp)
        ) {
            when (activeSection) {
                "Personalization" -> {
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Personalization", style = MaterialTheme.typography.titleLarge, color = fluent.textPrimary)

                        // Theme Toggle Card
                        SettingRowCard("Dark Theme", "Use dark smoky Fluent Mica surfaces across windows and taskbar") {
                            Switch(checked = isDarkTheme, onCheckedChange = onSetDarkTheme)
                        }

                        // Wallpapers Grid
                        Text("Desktop Wallpaper", style = MaterialTheme.typography.titleSmall, color = fluent.textPrimary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            WallpaperPreset.entries.forEach { preset ->
                                val isActive = customWallpaperUri == null && selectedWallpaper == preset
                                val previewPainter = if (LocalInspectionMode.current) painterResource(preset.drawableRes) else null
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(
                                            width = if (isActive) 2.dp else 1.dp,
                                            color = if (isActive) fluent.accent else fluent.border,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { onSelectWallpaper(preset) }
                                        .padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    AsyncImage(
                                        model = preset.drawableRes,
                                        contentDescription = preset.title,
                                        placeholder = previewPainter,
                                        error = previewPainter,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(6.dp))
                                    )
                                    Text(
                                        text = preset.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fluent.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Choose Custom Wallpaper from Photos")
                        }

                        // Accent Color Picker
                        Text("Accent Color", style = MaterialTheme.typography.titleSmall, color = fluent.textPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AccentPreset.entries.forEach { preset ->
                                val selected = accentPreset == preset
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(preset.colorFor(isDarkTheme))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) fluent.textPrimary else fluent.border,
                                            shape = CircleShape
                                        )
                                        .clickable { onSetAccent(preset) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(Icons.Outlined.Check, contentDescription = preset.label, tint = fluent.onAccent, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                "Display" -> {
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Display & Orientation", style = MaterialTheme.typography.titleLarge, color = fluent.textPrimary)

                        Text("Screen Orientation Control", style = MaterialTheme.typography.titleSmall, color = fluent.textPrimary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OrientationMode.entries.forEach { mode ->
                                val selected = orientationMode == mode
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) fluent.accent else fluent.cardBg)
                                        .border(1.dp, if (selected) fluent.accent else fluent.border, RoundedCornerShape(10.dp))
                                        .clickable { onSetOrientation(mode) }
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) fluent.onAccent else fluent.textPrimary
                                    )
                                    Text(
                                        text = mode.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) fluent.onAccent.copy(alpha = 0.85f) else fluent.textMuted
                                    )
                                }
                            }
                        }

                        Text("Desktop Icon Size", style = MaterialTheme.typography.titleSmall, color = fluent.textPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconSizePreset.entries.forEach { size ->
                                val selected = iconSizePreset == size
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) fluent.accent else fluent.cardBg)
                                        .border(1.dp, if (selected) fluent.accent else fluent.border, RoundedCornerShape(8.dp))
                                        .clickable { onSetIconSize(size) }
                                        .padding(horizontal = 14.dp, vertical = 9.dp)
                                ) {
                                    Text(size.label, style = MaterialTheme.typography.labelMedium, color = if (selected) fluent.onAccent else fluent.textPrimary)
                                }
                            }
                        }

                        SettingRowCard("Mouse Pointer Feedback", "Show hover highlights and custom desktop cursor cues") {
                            Switch(checked = showPointerIndicator, onCheckedChange = onSetPointerIndicator)
                        }

                        SettingRowCard(
                            "PC Mode (ON = Desktop / OFF = Phone)",
                            if (isPcMode) "Active: Landscape Windows 11 Desktop Mode" else "Off: Portrait Phone Mode"
                        ) {
                            Switch(checked = isPcMode, onCheckedChange = onSetPcMode)
                        }

                        SettingRowCard(
                            "All-Apps Rotation Permission (WRITE_SETTINGS)",
                            if (telemetry.hasWriteSettingsPermission) "Granted — PC Mode can lock global landscape rotation" else "Required to control system-wide screen rotation for other apps"
                        ) {
                            Button(
                                onClick = { SystemControllers.openWriteSettingsPermission(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = fluent.accent, contentColor = fluent.onAccent)
                            ) {
                                Text(if (telemetry.hasWriteSettingsPermission) "Manage" else "Grant")
                            }
                        }

                        SettingRowCard(
                            "Android Display & Auto-Rotate",
                            if (telemetry.systemAutoRotateEnabled) "System Auto-Rotate is currently ON" else "System Auto-Rotate is currently OFF"
                        ) {
                            OutlinedButton(onClick = { SystemControllers.openDisplaySettings(context) }) {
                                Text("Open")
                            }
                        }
                    }
                }

                "Apps" -> {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Installed Android Apps (${installedApps.size})", style = MaterialTheme.typography.titleLarge, color = fluent.textPrimary)
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(installedApps, key = { it.packageName }) { app ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(fluent.cardBg)
                                        .border(1.dp, fluent.border, RoundedCornerShape(8.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AppIconOrFallback(app, 32)
                                    Column(Modifier.weight(1f)) {
                                        Text(app.label, style = MaterialTheme.typography.labelLarge, color = fluent.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(app.packageName, style = MaterialTheme.typography.labelSmall, color = fluent.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    OutlinedButton(onClick = { SystemControllers.openAppInfo(context, app.packageName) }) {
                                        Text("Info", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Button(
                                        onClick = { onLaunchInstalledApp(app) },
                                        colors = ButtonDefaults.buttonColors(containerColor = fluent.accent, contentColor = fluent.onAccent)
                                    ) {
                                        Text("Open", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("System & Multi-Window", style = MaterialTheme.typography.titleLarge, color = fluent.textPrimary)
                        SettingRowCard(
                            "PC Mode Switch",
                            if (isPcMode) "PC Mode is ON (Landscape Desktop)." else "Phone Mode is ON (Portrait Launcher)."
                        ) {
                            Switch(checked = isPcMode, onCheckedChange = onSetPcMode)
                        }
                        SettingRowCard(
                            "All-Apps Rotation Permission",
                            if (telemetry.hasWriteSettingsPermission) "Granted — global orientation & brightness enabled." else "Tap Grant to allow PC Mode to rotate system screen for all apps."
                        ) {
                            Button(
                                onClick = { SystemControllers.openWriteSettingsPermission(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = fluent.accent, contentColor = fluent.onAccent)
                            ) {
                                Text(if (telemetry.hasWriteSettingsPermission) "Manage" else "Grant")
                            }
                        }
                        SettingRowCard(
                            "Default Home Launcher",
                            if (telemetry.isDefaultHomeLauncher) "Windows Phone Desktop is your active Home app." else "Set as default launcher so Home button opens this desktop."
                        ) {
                            Button(
                                onClick = { SystemControllers.openHomeLauncherSettings(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = fluent.accent, contentColor = fluent.onAccent)
                            ) {
                                Text("Choose")
                            }
                        }
                        SettingRowCard(
                            "Freeform Multi-Window Support",
                            if (telemetry.supportsFreeformMultiWindow) "Device supports Android freeform windows." else "External apps cannot be embedded inside launcher windows on standard Android OS; built-in desktop apps support full 6-window Snap Layouts."
                        ) {}
                        SettingRowCard("Device Model", "${telemetry.deviceModel} • ${telemetry.androidVersion}") {}
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingRowCard(
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit
) {
    val fluent = LocalFluentColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(fluent.cardBg)
            .border(1.dp, fluent.border, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium), color = fluent.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = fluent.textSecondary)
        }
        trailing()
    }
}
