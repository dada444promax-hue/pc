package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.BluetoothDisabled
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.model.DeviceTelemetry
import com.example.ui.model.NotificationItem
import com.example.ui.model.OrientationMode
import com.example.ui.theme.LocalFluentColors

@Composable
fun ControlCenterOverlay(
    isPcMode: Boolean,
    telemetry: DeviceTelemetry,
    isDarkTheme: Boolean,
    orientationMode: OrientationMode,
    notifications: List<NotificationItem>,
    onTogglePcMode: () -> Unit,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onToggleTheme: () -> Unit,
    onCycleOrientation: () -> Unit,
    onBrightnessChange: (Int) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onClearNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fluent = LocalFluentColors.current
    val shape = RoundedCornerShape(10.dp)

    Column(
        modifier = modifier.width(268.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Notification Panel Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .shadow(16.dp, shape, ambientColor = fluent.shadowColor, spotColor = fluent.shadowColor)
                .clip(shape)
                .background(fluent.glassSurface)
                .border(0.8.dp, fluent.borderStrong, shape)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = fluent.textPrimary
                )
                if (notifications.isNotEmpty()) {
                    Text(
                        text = "Clear all",
                        style = MaterialTheme.typography.labelSmall,
                        color = fluent.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onClearNotifications)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (notifications.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No new notifications",
                        style = MaterialTheme.typography.bodySmall,
                        color = fluent.textMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(fluent.cardBg)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.source,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fluent.accent
                                )
                                Text(
                                    text = item.timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fluent.textMuted
                                )
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = fluent.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.message,
                                style = MaterialTheme.typography.labelSmall,
                                color = fluent.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Quick Settings Control Center Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(20.dp, shape, ambientColor = fluent.shadowColor, spotColor = fluent.shadowColor)
                .clip(shape)
                .background(fluent.glassSurface)
                .border(0.8.dp, fluent.borderStrong, shape)
                .padding(12.dp)
                .testTag("control_center_panel"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Master PC Mode ON / Phone Mode OFF Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isPcMode) fluent.accent else fluent.cardBg)
                    .border(1.dp, if (isPcMode) fluent.accent else fluent.border, RoundedCornerShape(9.dp))
                    .clickable(onClick = onTogglePcMode)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("control_center_pc_mode_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isPcMode) "PC Mode: ON" else "Phone Mode: ON",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isPcMode) fluent.onAccent else fluent.textPrimary
                    )
                    Text(
                        text = if (isPcMode) "Tap to switch to Phone Mode" else "Tap to switch to Windows 11 PC",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPcMode) fluent.onAccent.copy(alpha = 0.85f) else fluent.textMuted
                    )
                }
                Text(
                    text = if (isPcMode) "ON" else "OFF",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isPcMode) fluent.onAccent else fluent.accent
                )
            }

            // Quick Toggle Tiles Row 1
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickSettingTile(
                    icon = if (telemetry.wifiEnabled || telemetry.isOnline) Icons.Outlined.Wifi else Icons.Outlined.WifiOff,
                    title = "Wi-Fi",
                    subtitle = telemetry.wifiName,
                    active = telemetry.wifiEnabled || telemetry.isOnline,
                    modifier = Modifier.weight(1f),
                    onClick = onWifiClick
                )
                QuickSettingTile(
                    icon = if (telemetry.bluetoothEnabled) Icons.Outlined.Bluetooth else Icons.Outlined.BluetoothDisabled,
                    title = "Bluetooth",
                    subtitle = if (telemetry.bluetoothEnabled) "On" else "Off",
                    active = telemetry.bluetoothEnabled,
                    modifier = Modifier.weight(1f),
                    onClick = onBluetoothClick
                )
            }

            // Quick Toggle Tiles Row 2
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickSettingTile(
                    icon = if (isDarkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                    title = if (isDarkTheme) "Dark Mode" else "Light Mode",
                    subtitle = "Fluent Theme",
                    active = isDarkTheme,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleTheme
                )
                QuickSettingTile(
                    icon = Icons.Outlined.ScreenRotation,
                    title = when (orientationMode) {
                        OrientationMode.LANDSCAPE -> "Landscape"
                        OrientationMode.AUTO -> "Auto Rotate"
                        OrientationMode.PORTRAIT -> "Portrait"
                    },
                    subtitle = "Orientation",
                    active = orientationMode == OrientationMode.LANDSCAPE,
                    modifier = Modifier.weight(1f),
                    onClick = onCycleOrientation
                )
            }

            // Brightness Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Brightness6,
                    contentDescription = "Brightness",
                    tint = fluent.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Slider(
                    value = telemetry.brightnessPercent.toFloat(),
                    onValueChange = { onBrightnessChange(it.toInt()) },
                    valueRange = 5f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = fluent.accent,
                        activeTrackColor = fluent.accent,
                        inactiveTrackColor = fluent.borderStrong
                    ),
                    modifier = Modifier.weight(1f).height(28.dp)
                )
                Text(
                    text = "${telemetry.brightnessPercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = fluent.textSecondary,
                    modifier = Modifier.width(30.dp)
                )
            }

            // Volume Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                    contentDescription = "Volume",
                    tint = fluent.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Slider(
                    value = telemetry.volumePercent.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = fluent.accent,
                        activeTrackColor = fluent.accent,
                        inactiveTrackColor = fluent.borderStrong
                    ),
                    modifier = Modifier.weight(1f).height(28.dp)
                )
                Text(
                    text = "${telemetry.volumePercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = fluent.textSecondary,
                    modifier = Modifier.width(30.dp)
                )
            }

            // Bottom Footer (Battery + Settings shortcut)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, fluent.border, RoundedCornerShape(8.dp))
                    .background(fluent.cardBg, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (telemetry.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryFull,
                        contentDescription = "Battery percentage",
                        tint = fluent.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${telemetry.batteryPercent}%${if (telemetry.isCharging) " • Charging" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = fluent.textPrimary
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Open Settings",
                        tint = fluent.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text("Settings", style = MaterialTheme.typography.labelSmall, color = fluent.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun QuickSettingTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val fluent = LocalFluentColors.current
    Row(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (active) fluent.accent else fluent.cardBg)
            .border(1.dp, if (active) fluent.accent else fluent.border, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (active) fluent.onAccent else fluent.textPrimary,
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (active) fluent.onAccent else fluent.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) fluent.onAccent.copy(alpha = 0.8f) else fluent.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
