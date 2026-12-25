package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.BluetoothDisabled
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.model.ActiveOverlay
import com.example.ui.model.DesktopWindow
import com.example.ui.model.DeviceTelemetry
import com.example.ui.model.WindowAppType
import com.example.ui.theme.LocalFluentColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DesktopTaskbar(
    isPcMode: Boolean,
    windows: List<DesktopWindow>,
    focusedWindowId: String?,
    activeOverlay: ActiveOverlay,
    telemetry: DeviceTelemetry,
    notificationCount: Int,
    onTogglePcMode: () -> Unit,
    onStartClick: () -> Unit,
    onSearchClick: () -> Unit,
    onOpenApp: (WindowAppType) -> Unit,
    onWindowClick: (String) -> Unit,
    onControlCenterClick: () -> Unit,
    onShowDesktopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fluent = LocalFluentColors.current

    var currentTime by remember { mutableStateOf(formatClock()) }
    var currentDate by remember { mutableStateOf(formatDate()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatClock()
            currentDate = formatDate()
            delay(15_000L)
        }
    }

    // Ultra-slim authentic Windows 11 Light/Dark monitor taskbar sitting flush at bottom edge
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .background(fluent.taskbarBg)
    ) {
        // Crisp 1px top bezel hairline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(fluent.borderStrong)
                .align(Alignment.TopCenter)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: 1-tap PC Mode / Phone Mode toggle chip
            Box(
                modifier = Modifier.weight(0.75f),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(fluent.accentSubtle)
                        .border(0.6.dp, fluent.accent.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .clickable(onClick = onTogglePcMode)
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                        .testTag("taskbar_pc_mode_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(fluent.accent)
                    )
                    Text(
                        text = if (isPcMode) "PC ON" else "Phone",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            lineHeight = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = fluent.textPrimary,
                        maxLines = 1
                    )
                }
            }

            // Center: Compact Centered Windows 11 Taskbar Icons
            Row(
                modifier = Modifier.weight(2.4f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Start Button
                val startActive = activeOverlay == ActiveOverlay.START_MENU
                Box(
                    modifier = Modifier
                        .size(width = 28.dp, height = 26.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (startActive) fluent.cardHover else Color.Transparent)
                        .clickable(onClick = onStartClick)
                        .testTag("taskbar_start_button"),
                    contentAlignment = Alignment.Center
                ) {
                    WindowsFourPaneLogo(sizeDp = 14)
                }

                Spacer(modifier = Modifier.width(3.dp))

                // Compact Search Pill
                val searchActive = activeOverlay == ActiveOverlay.SEARCH_MENU
                Row(
                    modifier = Modifier
                        .height(21.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (searchActive) fluent.cardHover else fluent.cardBg)
                        .border(0.7.dp, if (searchActive) fluent.accent else fluent.border, RoundedCornerShape(11.dp))
                        .clickable(onClick = onSearchClick)
                        .padding(horizontal = 8.dp)
                        .testTag("taskbar_search_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search",
                        tint = fluent.textSecondary,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "Search",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 10.sp),
                        color = fluent.textSecondary,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Pinned Core Shortcuts
                val pinnedTypes = listOf(
                    WindowAppType.FILE_EXPLORER,
                    WindowAppType.BROWSER,
                    WindowAppType.SETTINGS
                )
                pinnedTypes.forEach { appType ->
                    val matchingWin = windows.firstOrNull { it.type == appType }
                    val isFocused = matchingWin != null && matchingWin.id == focusedWindowId && !matchingWin.isMinimized
                    TaskbarAppButton(
                        type = appType,
                        isRunning = matchingWin != null,
                        isFocused = isFocused,
                        onClick = {
                            if (matchingWin != null) onWindowClick(matchingWin.id) else onOpenApp(appType)
                        }
                    )
                }

                // Dynamic buttons for other open windows
                val otherOpen = windows.filter { it.type !in pinnedTypes }
                otherOpen.forEach { win ->
                    val isFocused = win.id == focusedWindowId && !win.isMinimized
                    TaskbarAppButton(
                        type = win.type,
                        isRunning = true,
                        isFocused = isFocused,
                        onClick = { onWindowClick(win.id) }
                    )
                }
            }

            // Right: Compact System Tray (Wi-Fi, Bluetooth, Sound, Battery %, Clock/Date, Show Desktop)
            Row(
                modifier = Modifier.weight(1.25f),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val ccActive = activeOverlay == ActiveOverlay.CONTROL_CENTER
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (ccActive) fluent.cardHover else Color.Transparent)
                        .clickable(onClick = onControlCenterClick)
                        .padding(horizontal = 5.dp, vertical = 3.dp)
                        .testTag("taskbar_control_center_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (telemetry.wifiEnabled || telemetry.isOnline) Icons.Outlined.Wifi else Icons.Outlined.WifiOff,
                        contentDescription = "Wi-Fi",
                        tint = if (telemetry.wifiEnabled || telemetry.isOnline) fluent.textPrimary else fluent.textMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Icon(
                        imageVector = if (telemetry.bluetoothEnabled) Icons.Outlined.Bluetooth else Icons.Outlined.BluetoothDisabled,
                        contentDescription = "Bluetooth",
                        tint = if (telemetry.bluetoothEnabled) fluent.accent else fluent.textMuted,
                        modifier = Modifier.size(11.dp)
                    )
                    Icon(
                        imageVector = if (telemetry.isMuted) Icons.AutoMirrored.Outlined.VolumeOff else Icons.AutoMirrored.Outlined.VolumeUp,
                        contentDescription = "Sound",
                        tint = fluent.textPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Icon(
                            imageVector = if (telemetry.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryFull,
                            contentDescription = "Battery",
                            tint = if (telemetry.batteryPercent <= 15 && !telemetry.isCharging) {
                                MaterialTheme.colorScheme.error
                            } else {
                                fluent.textPrimary
                            },
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${telemetry.batteryPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 9.sp),
                            color = fluent.textPrimary
                        )
                    }
                }

                // Stacked Clock & Date
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (ccActive) fluent.cardHover else Color.Transparent)
                        .clickable(onClick = onControlCenterClick)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (notificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(fluent.accent)
                                )
                            }
                            Text(
                                text = currentTime,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    lineHeight = 10.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = fluent.textPrimary,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = currentDate,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp, lineHeight = 9.sp),
                            color = fluent.textSecondary,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(3.dp))

                // Ultra-thin Show Desktop Sliver on far right edge
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(fluent.borderStrong)
                        .clickable(onClick = onShowDesktopClick)
                        .testTag("taskbar_show_desktop_button")
                )
            }
        }
    }
}

@Composable
private fun TaskbarAppButton(
    type: WindowAppType,
    isRunning: Boolean,
    isFocused: Boolean,
    onClick: () -> Unit
) {
    val fluent = LocalFluentColors.current
    val bgColor by animateColorAsState(
        targetValue = if (isFocused) fluent.cardHover else Color.Transparent,
        label = "tbBg"
    )
    Box(
        modifier = Modifier
            .size(width = 28.dp, height = 26.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .testTag("taskbar_app_${type.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = appIconFor(type),
            contentDescription = type.title,
            tint = appTintFor(type),
            modifier = Modifier.size(15.dp)
        )
        if (isRunning) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 1.dp)
                    .width(if (isFocused) 12.dp else 5.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (isFocused) fluent.accent else fluent.textMuted)
            )
        }
    }
}

@Composable
fun WindowsFourPaneLogo(sizeDp: Int) {
    val s = (sizeDp * 0.44f).dp
    val gap = (sizeDp * 0.10f).dp
    val gradTopLeft = Brush.linearGradient(listOf(Color(0xFF4CC2FF), Color(0xFF0078D4)))
    val gradTopRight = Brush.linearGradient(listOf(Color(0xFF60CDFF), Color(0xFF2B88D8)))
    val gradBottomLeft = Brush.linearGradient(listOf(Color(0xFF2B88D8), Color(0xFF005A9E)))
    val gradBottomRight = Brush.linearGradient(listOf(Color(0xFF0078D4), Color(0xFF004578)))

    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Box(Modifier.size(s).clip(RoundedCornerShape(1.dp)).background(gradTopLeft))
            Box(Modifier.size(s).clip(RoundedCornerShape(1.dp)).background(gradTopRight))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Box(Modifier.size(s).clip(RoundedCornerShape(1.dp)).background(gradBottomLeft))
            Box(Modifier.size(s).clip(RoundedCornerShape(1.dp)).background(gradBottomRight))
        }
    }
}

private fun formatClock(): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

private fun formatDate(): String =
    SimpleDateFormat("M/d/yy", Locale.getDefault()).format(Date())
