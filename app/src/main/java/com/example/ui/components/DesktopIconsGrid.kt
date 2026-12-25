package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.model.DesktopSortMode
import com.example.ui.model.IconSizePreset
import com.example.ui.model.InstalledApp
import com.example.ui.model.WindowAppType
import com.example.ui.theme.LocalFluentColors

data class DesktopShortcut(
    val type: WindowAppType,
    val label: String,
    val gradientStart: Color,
    val gradientEnd: Color
)

fun desktopShortcuts(sortMode: DesktopSortMode): List<DesktopShortcut> {
    val base = listOf(
        DesktopShortcut(WindowAppType.THIS_PC, "This PC", Color(0xFF38BDF8), Color(0xFF0284C7)),
        DesktopShortcut(WindowAppType.RECYCLE_BIN, "Recycle Bin", Color(0xFF94A3B8), Color(0xFF475569)),
        DesktopShortcut(WindowAppType.FILE_EXPLORER, "Explorer", Color(0xFFFCD34D), Color(0xFFD97706)),
        DesktopShortcut(WindowAppType.BROWSER, "Browser", Color(0xFF22D3EE), Color(0xFF2563EB)),
        DesktopShortcut(WindowAppType.SETTINGS, "Settings", Color(0xFF60A5FA), Color(0xFF4F46E5)),
        DesktopShortcut(WindowAppType.NOTEPAD, "Notepad", Color(0xFF7DD3FC), Color(0xFF0369A1)),
        DesktopShortcut(WindowAppType.CALCULATOR, "Calculator", Color(0xFFA5B4FC), Color(0xFF4338CA)),
        DesktopShortcut(WindowAppType.TASK_MANAGER, "Task Mgr", Color(0xFF34D399), Color(0xFF047857))
    )
    return when (sortMode) {
        DesktopSortMode.DEFAULT -> base
        DesktopSortMode.NAME -> base.sortedBy { it.label }
        DesktopSortMode.TYPE -> base.sortedBy { it.type.name }
    }
}

private sealed interface GridEntry {
    val key: String
    data class SystemShortcut(val shortcut: DesktopShortcut) : GridEntry {
        override val key = "sys_${shortcut.type.name}"
    }
    data class PhoneApp(val app: InstalledApp) : GridEntry {
        override val key = "app_${app.packageName}"
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopIconsGrid(
    selectedIcon: WindowAppType?,
    iconSizePreset: IconSizePreset,
    sortMode: DesktopSortMode,
    recycleBinCount: Int,
    installedApps: List<InstalledApp>,
    onSelectIcon: (WindowAppType) -> Unit,
    onOpenApp: (WindowAppType) -> Unit,
    onLaunchInstalledApp: (InstalledApp) -> Unit,
    onContextMenu: (WindowAppType, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val fluent = LocalFluentColors.current
    val shortcuts = desktopShortcuts(sortMode)

    // Combine core Windows desktop shortcuts + top installed Android apps into crisp left columns like user's photo!
    val entries = buildList {
        shortcuts.forEach { add(GridEntry.SystemShortcut(it)) }
        installedApps.take(10).forEach { add(GridEntry.PhoneApp(it)) }
    }

    val tileWidth = when (iconSizePreset) {
        IconSizePreset.SMALL -> 52.dp
        IconSizePreset.MEDIUM -> 64.dp
        IconSizePreset.LARGE -> 78.dp
    }
    val tileHeight = when (iconSizePreset) {
        IconSizePreset.SMALL -> 46.dp
        IconSizePreset.MEDIUM -> 58.dp
        IconSizePreset.LARGE -> 70.dp
    }
    val badgeSize = when (iconSizePreset) {
        IconSizePreset.SMALL -> 24.dp
        IconSizePreset.MEDIUM -> 30.dp
        IconSizePreset.LARGE -> 38.dp
    }
    val glyphSize = when (iconSizePreset) {
        IconSizePreset.SMALL -> 14.dp
        IconSizePreset.MEDIUM -> 18.dp
        IconSizePreset.LARGE -> 22.dp
    }
    val labelSp = when (iconSizePreset) {
        IconSizePreset.SMALL -> 7.5.sp
        IconSizePreset.MEDIUM -> 8.5.sp
        IconSizePreset.LARGE -> 10.sp
    }

    // In light mode against pale blue wallpaper use crisp deep slate label with subtle white glow,
    // matching real Windows 11 light monitor readability
    val labelColor = if (fluent.isDark) Color.White else Color(0xFF0F172A)
    val labelShadow = Shadow(
        color = if (fluent.isDark) Color.Black.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.85f),
        offset = Offset(0f, 0.8f),
        blurRadius = 2.5f
    )

    LazyHorizontalGrid(
        rows = GridCells.FixedSize(tileHeight),
        modifier = modifier
            .fillMaxHeight()
            .padding(start = 6.dp, top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(entries, key = { it.key }) { entry ->
            when (entry) {
                is GridEntry.SystemShortcut -> {
                    val item = entry.shortcut
                    val isSelected = selectedIcon == item.type
                    var rootPos = Offset.Zero

                    Column(
                        modifier = Modifier
                            .width(tileWidth)
                            .height(tileHeight)
                            .onGloballyPositioned { rootPos = it.positionInRoot() }
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (isSelected) fluent.accent.copy(alpha = 0.22f) else Color.Transparent)
                            .border(
                                width = if (isSelected) 0.8.dp else 0.dp,
                                color = if (isSelected) fluent.accent.copy(alpha = 0.65f) else Color.Transparent,
                                shape = RoundedCornerShape(5.dp)
                            )
                            .pointerHoverIcon(PointerIcon.Hand)
                            .pointerInput(item.type) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                            val pos = event.changes.firstOrNull()?.position ?: Offset.Zero
                                            onContextMenu(item.type, rootPos.x + pos.x, rootPos.y + pos.y)
                                        }
                                    }
                                }
                            }
                            .combinedClickable(
                                onClick = {
                                    onSelectIcon(item.type)
                                    onOpenApp(item.type)
                                },
                                onLongClick = {
                                    onContextMenu(item.type, rootPos.x + 18f, rootPos.y + 18f)
                                }
                            )
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .testTag("desktop_icon_${item.type.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Box(
                                modifier = Modifier
                                    .size(badgeSize)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(item.gradientStart, item.gradientEnd)
                                        )
                                    )
                                    .border(0.6.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = appIconFor(item.type),
                                    contentDescription = item.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(glyphSize)
                                )
                            }
                            if (item.type == WindowAppType.RECYCLE_BIN && recycleBinCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(fluent.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = recycleBinCount.coerceAtMost(9).toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.5.sp, fontWeight = FontWeight.Bold),
                                        color = fluent.onAccent
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = labelSp,
                                lineHeight = (labelSp.value + 1.5f).sp,
                                fontWeight = FontWeight.Medium,
                                shadow = labelShadow
                            ),
                            color = labelColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                is GridEntry.PhoneApp -> {
                    val app = entry.app
                    Column(
                        modifier = Modifier
                            .width(tileWidth)
                            .height(tileHeight)
                            .clip(RoundedCornerShape(5.dp))
                            .pointerHoverIcon(PointerIcon.Hand)
                            .combinedClickable(
                                onClick = { onLaunchInstalledApp(app) }
                            )
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (app.icon != null) {
                            Image(
                                bitmap = app.icon,
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(badgeSize)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(badgeSize)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(fluent.accentSubtle),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Android,
                                    contentDescription = app.label,
                                    tint = fluent.accent,
                                    modifier = Modifier.size(glyphSize)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = labelSp,
                                lineHeight = (labelSp.value + 1.5f).sp,
                                fontWeight = FontWeight.Medium,
                                shadow = labelShadow
                            ),
                            color = labelColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
