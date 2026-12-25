package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SortByAlpha
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.model.ContextMenuState
import com.example.ui.model.DesktopSortMode
import com.example.ui.model.IconSizePreset
import com.example.ui.model.WindowAppType
import com.example.ui.theme.LocalFluentColors
import kotlin.math.roundToInt

@Composable
fun ContextMenuOverlay(
    state: ContextMenuState,
    containerWidthPx: Float,
    containerHeightPx: Float,
    isDarkTheme: Boolean,
    onDismiss: () -> Unit,
    onOpenApp: (WindowAppType) -> Unit,
    onRefresh: () -> Unit,
    onSetIconSize: (IconSizePreset) -> Unit,
    onSetSortMode: (DesktopSortMode) -> Unit,
    onNewFolder: () -> Unit,
    onNewNote: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenPersonalize: () -> Unit,
    onEmptyRecycleBin: () -> Unit
) {
    if (!state.isVisible) return

    val fluent = LocalFluentColors.current
    val shape = RoundedCornerShape(10.dp)
    val clampedX = state.xPx.coerceIn(12f, (containerWidthPx - 560f).coerceAtLeast(12f))
    val clampedY = state.yPx.coerceIn(12f, (containerHeightPx - 680f).coerceAtLeast(12f))

    Box(
        modifier = Modifier
            .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
            .width(226.dp)
            .shadow(20.dp, shape, ambientColor = fluent.shadowColor, spotColor = fluent.shadowColor)
            .clip(shape)
            .background(fluent.glassSurface)
            .border(1.dp, fluent.borderStrong, shape)
            .padding(6.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (state.targetIconType != null) {
                ContextMenuItem(Icons.Outlined.OpenInNew, "Open ${state.targetIconType.title}") {
                    onDismiss()
                    onOpenApp(state.targetIconType)
                }
                if (state.targetIconType == WindowAppType.RECYCLE_BIN) {
                    ContextMenuItem(Icons.Outlined.DeleteSweep, "Empty Recycle Bin") {
                        onDismiss()
                        onEmptyRecycleBin()
                    }
                }
                ContextDivider()
                ContextMenuItem(Icons.Outlined.Settings, "Properties / This PC") {
                    onDismiss()
                    onOpenApp(WindowAppType.THIS_PC)
                }
            } else {
                ContextMenuItem(Icons.Outlined.Refresh, "Refresh Desktop") {
                    onDismiss()
                    onRefresh()
                }
                ContextMenuItem(Icons.Outlined.GridView, "Icon Size: Small") { onSetIconSize(IconSizePreset.SMALL) }
                ContextMenuItem(Icons.Outlined.GridView, "Icon Size: Medium") { onSetIconSize(IconSizePreset.MEDIUM) }
                ContextMenuItem(Icons.Outlined.GridView, "Icon Size: Large") { onSetIconSize(IconSizePreset.LARGE) }
                ContextDivider()
                ContextMenuItem(Icons.Outlined.SortByAlpha, "Sort by Name") { onSetSortMode(DesktopSortMode.NAME) }
                ContextMenuItem(Icons.Outlined.CreateNewFolder, "New Folder") {
                    onDismiss()
                    onNewFolder()
                }
                ContextMenuItem(Icons.Outlined.Description, "New Text Note") {
                    onDismiss()
                    onNewNote()
                }
                ContextDivider()
                ContextMenuItem(
                    if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode"
                ) {
                    onDismiss()
                    onToggleTheme()
                }
                ContextMenuItem(Icons.Outlined.Image, "Personalize Wallpaper") {
                    onDismiss()
                    onOpenPersonalize()
                }
                ContextMenuItem(Icons.Outlined.MonitorHeart, "Task Manager") {
                    onDismiss()
                    onOpenApp(WindowAppType.TASK_MANAGER)
                }
            }
        }
    }
}

@Composable
private fun ContextMenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val fluent = LocalFluentColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = label, tint = fluent.textPrimary, modifier = Modifier.size(16.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = fluent.textPrimary)
    }
}

@Composable
private fun ContextDivider() {
    val fluent = LocalFluentColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp, horizontal = 8.dp)
            .height(1.dp)
            .background(fluent.border)
    )
}
