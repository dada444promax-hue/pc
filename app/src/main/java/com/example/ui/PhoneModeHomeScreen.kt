package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppIconOrFallback
import com.example.ui.components.appIconFor
import com.example.ui.model.DesktopUiState
import com.example.ui.model.InstalledApp
import com.example.ui.model.WindowAppType
import com.example.ui.system.SystemControllers
import com.example.ui.theme.LocalFluentColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PhoneModeHomeScreen(
    state: DesktopUiState,
    onTogglePcMode: (Boolean) -> Unit,
    onSearchChange: (String) -> Unit,
    onLaunchInstalledApp: (InstalledApp) -> Unit,
    onOpenBuiltInInPcMode: (WindowAppType) -> Unit
) {
    val fluent = LocalFluentColors.current
    val context = LocalContext.current

    var clockText by remember { mutableStateOf(SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())) }
    var dateText by remember { mutableStateOf(SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
            dateText = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
            delay(15_000L)
        }
    }

    val filteredApps = remember(state.searchQuery, state.installedApps) {
        if (state.searchQuery.isBlank()) state.installedApps
        else state.installedApps.filter {
            it.label.contains(state.searchQuery, ignoreCase = true) ||
                it.packageName.contains(state.searchQuery, ignoreCase = true)
        }
    }

    val builtInQuick = listOf(
        WindowAppType.FILE_EXPLORER to Pair(Color(0xFFFCD34D), Color(0xFFD97706)),
        WindowAppType.BROWSER to Pair(Color(0xFF22D3EE), Color(0xFF2563EB)),
        WindowAppType.THIS_PC to Pair(Color(0xFF38BDF8), Color(0xFF0284C7)),
        WindowAppType.SETTINGS to Pair(Color(0xFF60A5FA), Color(0xFF4F46E5))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Mobile Mode Header + Master PC Mode ON/OFF Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(fluent.glassSurface)
                .border(1.dp, fluent.borderStrong, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(fluent.accentSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Smartphone,
                    contentDescription = "Phone Mode",
                    tint = fluent.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Phone Mode Active",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = fluent.textPrimary
                )
                Text(
                    text = "Turn ON for Windows 11 PC Mode",
                    style = MaterialTheme.typography.labelSmall,
                    color = fluent.textSecondary
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "PC",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = fluent.textSecondary
                )
                Switch(
                    checked = state.isPcMode,
                    onCheckedChange = onTogglePcMode,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = fluent.onAccent,
                        checkedTrackColor = fluent.accent
                    ),
                    modifier = Modifier.testTag("phone_mode_pc_switch")
                )
            }
        }

        // Live Portrait Clock Card + Rotation Permission Shortcut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = clockText,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp, lineHeight = 52.sp),
                    color = if (fluent.isDark) Color.White else Color(0xFF0F172A)
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (fluent.isDark) Color.White.copy(alpha = 0.85f) else Color(0xFF334155)
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(fluent.glassSurface)
                        .border(0.8.dp, fluent.borderStrong, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Outlined.Wifi, contentDescription = "Wi-Fi", tint = fluent.textPrimary, modifier = Modifier.size(14.dp))
                    Icon(Icons.Outlined.BatteryFull, contentDescription = "Battery", tint = fluent.textPrimary, modifier = Modifier.size(14.dp))
                    Text("${state.telemetry.batteryPercent}%", style = MaterialTheme.typography.labelSmall, color = fluent.textPrimary)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (state.telemetry.hasWriteSettingsPermission) fluent.accentSubtle else fluent.glassSurface)
                        .border(0.8.dp, fluent.accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .clickable { SystemControllers.openWriteSettingsPermission(context) }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Outlined.ScreenRotation, contentDescription = "Rotation permission", tint = fluent.accent, modifier = Modifier.size(14.dp))
                    Text(
                        text = if (state.telemetry.hasWriteSettingsPermission) "Rotation Ready" else "Allow Rotation",
                        style = MaterialTheme.typography.labelSmall,
                        color = fluent.textPrimary
                    )
                }
            }
        }

        // Search Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(21.dp))
                .background(fluent.glassSurface)
                .border(1.dp, fluent.borderStrong, RoundedCornerShape(21.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Outlined.Search, contentDescription = "Search apps", tint = fluent.accent, modifier = Modifier.size(18.dp))
            Box(Modifier.weight(1f)) {
                if (state.searchQuery.isEmpty()) {
                    Text("Search phone apps...", style = MaterialTheme.typography.bodyMedium, color = fluent.textMuted)
                }
                BasicTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = fluent.textPrimary),
                    cursorBrush = SolidColor(fluent.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Desktop Utilities Quick Strip (switches smoothly into PC Mode window)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            builtInQuick.forEach { (type, colors) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenBuiltInInPcMode(type) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(Brush.linearGradient(listOf(colors.first, colors.second))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(appIconFor(type), contentDescription = type.title, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Text(
                        text = type.title.replace("Edge ", ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (fluent.isDark) Color.White else Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Installed Android Apps Grid
        Text(
            text = "All Apps (${filteredApps.size})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (fluent.isDark) Color.White else Color(0xFF0F172A)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(fluent.glassSurface.copy(alpha = 0.72f))
                .border(0.8.dp, fluent.border, RoundedCornerShape(18.dp)),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredApps, key = { it.packageName }) { app ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onLaunchInstalledApp(app) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    AppIconOrFallback(app = app, sizeDp = 44)
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = fluent.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Bottom Quick Switch Pill to jump right back to PC Mode
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(fluent.accent)
                .clickable { onTogglePcMode(true) }
                .padding(vertical = 11.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.DesktopWindows, contentDescription = null, tint = fluent.onAccent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Switch to Windows 11 PC Mode",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = fluent.onAccent
            )
        }
    }
}
