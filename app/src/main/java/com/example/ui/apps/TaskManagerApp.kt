package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.appIconFor
import com.example.ui.components.appTintFor
import com.example.ui.model.DesktopWindow
import com.example.ui.model.DeviceTelemetry
import com.example.ui.model.MAX_OPEN_WINDOWS
import com.example.ui.system.SystemControllers
import com.example.ui.theme.LocalFluentColors
import com.example.ui.theme.WinDanger
import com.example.ui.theme.WinSuccess

@Composable
fun TaskManagerApp(
    windows: List<DesktopWindow>,
    telemetry: DeviceTelemetry,
    installedAppsCount: Int,
    onFocusWindow: (String) -> Unit,
    onCloseWindow: (String) -> Unit
) {
    val fluent = LocalFluentColors.current
    val ramUsed = (telemetry.totalRamBytes - telemetry.availableRamBytes).coerceAtLeast(0L)
    val ramFrac = (ramUsed.toFloat() / telemetry.totalRamBytes.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live System Performance Summary Strip
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(
                modifier = Modifier
                    .weight(1.4f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(fluent.cardBg)
                    .border(1.dp, fluent.border, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Memory, contentDescription = null, tint = WinSuccess, modifier = Modifier.size(18.dp))
                    Text("Memory Usage (${(ramFrac * 100).toInt()}%)", style = MaterialTheme.typography.labelLarge, color = fluent.textPrimary)
                }
                LinearProgressIndicator(
                    progress = { ramFrac },
                    color = if (ramFrac > 0.85f) WinDanger else WinSuccess,
                    trackColor = fluent.borderStrong,
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                )
                Text(
                    text = "${SystemControllers.formatBytes(ramUsed)} / ${SystemControllers.formatBytes(telemetry.totalRamBytes)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = fluent.textSecondary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(fluent.cardBg)
                    .border(1.dp, fluent.border, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text("Open Windows", style = MaterialTheme.typography.labelSmall, color = fluent.textMuted)
                Text("${windows.size} / $MAX_OPEN_WINDOWS", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = fluent.accent)
                Text("$installedAppsCount phone apps indexed", style = MaterialTheme.typography.labelSmall, color = fluent.textSecondary)
            }
        }

        Text("Running Desktop Processes", style = MaterialTheme.typography.titleSmall, color = fluent.textPrimary)

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(windows, key = { it.id }) { win ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(fluent.cardBg)
                        .border(1.dp, fluent.border, RoundedCornerShape(8.dp))
                        .clickable { onFocusWindow(win.id) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(appIconFor(win.type), contentDescription = win.title, tint = appTintFor(win.type), modifier = Modifier.size(20.dp))
                    Column(Modifier.weight(1f)) {
                        Text(win.title, style = MaterialTheme.typography.labelLarge, color = fluent.textPrimary)
                        Text(
                            text = if (win.isMinimized) "Minimized • Tap to restore" else "Active • Snap: ${win.snapLayout.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = fluent.textMuted
                        )
                    }
                    OutlinedButton(
                        onClick = { onCloseWindow(win.id) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WinDanger),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                        Text(" End Task", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
