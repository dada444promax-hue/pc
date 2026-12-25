package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.model.DeviceTelemetry
import com.example.ui.system.SystemControllers
import com.example.ui.theme.LocalFluentColors
import com.example.ui.theme.WinDriveBlue
import com.example.ui.theme.WinSuccess
import com.example.ui.theme.WinWarning

@Composable
fun ThisPcApp(
    telemetry: DeviceTelemetry,
    installedAppsCount: Int,
    onOpenExplorerPath: (String) -> Unit
) {
    val fluent = LocalFluentColors.current
    val context = LocalContext.current
    val storageUsed = (telemetry.totalStorageBytes - telemetry.availableStorageBytes).coerceAtLeast(0L)
    val storageFraction = (storageUsed.toFloat() / telemetry.totalStorageBytes.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val ramUsed = (telemetry.totalRamBytes - telemetry.availableRamBytes).coerceAtLeast(0L)
    val ramFraction = (ramUsed.toFloat() / telemetry.totalRamBytes.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Device Identity Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(fluent.cardBg)
                .border(1.dp, fluent.border, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(fluent.accentSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Computer, contentDescription = null, tint = fluent.accent, modifier = Modifier.size(30.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = telemetry.deviceModel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = fluent.textPrimary
                )
                Text(
                    text = "${telemetry.androidVersion}  •  ${telemetry.cpuCores} Cores (${telemetry.cpuAbi})",
                    style = MaterialTheme.typography.bodySmall,
                    color = fluent.textSecondary
                )
                Text(
                    text = "$installedAppsCount launchable Android apps detected  •  Uptime ${telemetry.uptimeMinutes} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = fluent.textMuted
                )
            }
            Button(
                onClick = { SystemControllers.openHomeLauncherSettings(context) },
                colors = ButtonDefaults.buttonColors(containerColor = fluent.accent, contentColor = fluent.onAccent),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Outlined.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(6.dp))
                Text(if (telemetry.isDefaultHomeLauncher) "Default Home" else "Set as Home", style = MaterialTheme.typography.labelSmall)
            }
        }

        // Storage & RAM Cards
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                icon = Icons.Outlined.Storage,
                title = "Local Disk (C:) Storage",
                detail = "${SystemControllers.formatBytes(telemetry.availableStorageBytes)} free of ${SystemControllers.formatBytes(telemetry.totalStorageBytes)}",
                fraction = storageFraction,
                tint = WinDriveBlue,
                modifier = Modifier.weight(1f).clickable { onOpenExplorerPath("C:\\Documents") }
            )
            MetricCard(
                icon = Icons.Outlined.Memory,
                title = "System Memory (RAM)",
                detail = "${SystemControllers.formatBytes(ramUsed)} used of ${SystemControllers.formatBytes(telemetry.totalRamBytes)}",
                fraction = ramFraction,
                tint = fluent.accent,
                modifier = Modifier.weight(1f)
            )
        }

        // Battery & OS Row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoMiniCard(
                icon = Icons.Outlined.BatteryFull,
                title = "Battery Status",
                value = "${telemetry.batteryPercent}% (${if (telemetry.isCharging) "Charging" else "Discharging"})",
                sub = "Health: ${telemetry.batteryHealthLabel} • Temp: ${telemetry.batteryTempCelsius}°C",
                modifier = Modifier.weight(1f)
            )
            InfoMiniCard(
                icon = Icons.Outlined.Android,
                title = "OS Environment",
                value = telemetry.androidVersion,
                sub = "Default Launcher: ${if (telemetry.isDefaultHomeLauncher) "Yes" else "No"}",
                modifier = Modifier.weight(1f)
            )
        }

        // Honest Android Multi-Window Support Notice
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background((if (telemetry.supportsFreeformMultiWindow) WinSuccess else WinWarning).copy(alpha = 0.14f))
                .border(1.dp, (if (telemetry.supportsFreeformMultiWindow) WinSuccess else WinWarning).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Multi-Window Status",
                tint = if (telemetry.supportsFreeformMultiWindow) WinSuccess else WinWarning,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (telemetry.supportsFreeformMultiWindow) {
                        "Hardware Freeform Multi-Window: Supported"
                    } else {
                        "Android Multi-Window Limitation"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = fluent.textPrimary
                )
                Text(
                    text = if (telemetry.supportsFreeformMultiWindow) {
                        "This device reports freeform window support. Built-in apps run natively in up to 6 draggable windows with Snap Layouts."
                    } else {
                        "This Android device does not expose system freeform window embedding to third-party launchers. Built-in desktop apps (File Explorer, Browser, Notepad, Calculator, Settings, Task Manager, Recycle Bin) run in full draggable multi-window & Snap Layouts, while external Android apps launch natively via Android OS."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = fluent.textSecondary
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    detail: String,
    fraction: Float,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val fluent = LocalFluentColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(fluent.cardBg)
            .border(1.dp, fluent.border, RoundedCornerShape(10.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = fluent.textPrimary)
        }
        LinearProgressIndicator(
            progress = { fraction },
            color = tint,
            trackColor = fluent.borderStrong,
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
        )
        Text(detail, style = MaterialTheme.typography.labelSmall, color = fluent.textSecondary)
    }
}

@Composable
private fun InfoMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    val fluent = LocalFluentColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(fluent.cardBg)
            .border(1.dp, fluent.border, RoundedCornerShape(10.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = fluent.accent, modifier = Modifier.size(24.dp))
        Column {
            Text(title, style = MaterialTheme.typography.labelSmall, color = fluent.textMuted)
            Text(value, style = MaterialTheme.typography.labelLarge, color = fluent.textPrimary)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = fluent.textSecondary)
        }
    }
}
