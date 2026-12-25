package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FilterNone
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Minimize
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.ui.model.DesktopWindow
import com.example.ui.model.SnapLayout
import com.example.ui.model.WindowAppType
import com.example.ui.theme.LocalFluentColors
import com.example.ui.theme.WinDriveBlue
import com.example.ui.theme.WinFolderAmber
import com.example.ui.theme.WinSuccess
import kotlin.math.roundToInt

fun appIconFor(type: WindowAppType): ImageVector = when (type) {
    WindowAppType.THIS_PC -> Icons.Outlined.Computer
    WindowAppType.RECYCLE_BIN -> Icons.Outlined.DeleteOutline
    WindowAppType.BROWSER -> Icons.Outlined.Public
    WindowAppType.FILE_EXPLORER -> Icons.Outlined.Folder
    WindowAppType.SETTINGS -> Icons.Outlined.Settings
    WindowAppType.NOTEPAD -> Icons.Outlined.Description
    WindowAppType.CALCULATOR -> Icons.Outlined.Calculate
    WindowAppType.TASK_MANAGER -> Icons.Outlined.MonitorHeart
}

fun appTintFor(type: WindowAppType): Color = when (type) {
    WindowAppType.THIS_PC -> WinDriveBlue
    WindowAppType.RECYCLE_BIN -> Color(0xFF8AA4C2)
    WindowAppType.BROWSER -> Color(0xFF0EA5E9)
    WindowAppType.FILE_EXPLORER -> WinFolderAmber
    WindowAppType.SETTINGS -> Color(0xFF60CDFF)
    WindowAppType.NOTEPAD -> Color(0xFF38BDF8)
    WindowAppType.CALCULATOR -> Color(0xFF818CF8)
    WindowAppType.TASK_MANAGER -> WinSuccess
}

@Composable
fun DesktopWindowFrame(
    window: DesktopWindow,
    isFocused: Boolean,
    containerWidthPx: Float,
    containerHeightPx: Float,
    onFocus: () -> Unit,
    onMove: (dxFraction: Float, dyFraction: Float) -> Unit,
    onFinishMove: () -> Unit,
    onResize: (dwFraction: Float, dhFraction: Float) -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onApplySnap: (SnapLayout) -> Unit,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    val fluent = LocalFluentColors.current
    val density = LocalDensity.current
    var showSnapMenu by remember { mutableStateOf(false) }

    val cornerRadius by animateDpAsState(
        targetValue = if (window.snapLayout == SnapLayout.MAXIMIZED) 0.dp else 8.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "windowCorner"
    )
    val shadowElev by animateDpAsState(
        targetValue = if (window.snapLayout == SnapLayout.MAXIMIZED) 0.dp else if (isFocused) 16.dp else 6.dp,
        label = "windowShadow"
    )

    val xPx = (window.xFraction * containerWidthPx).roundToInt()
    val yPx = (window.yFraction * containerHeightPx).roundToInt()
    val widthDp = with(density) { (window.widthFraction * containerWidthPx).coerceAtLeast(180f).toDp() }
    val heightDp = with(density) { (window.heightFraction * containerHeightPx).coerceAtLeast(140f).toDp() }

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = Modifier
            .offset { IntOffset(xPx, yPx) }
            .width(widthDp)
            .height(heightDp)
            .shadow(shadowElev, shape, ambientColor = fluent.shadowColor, spotColor = fluent.shadowColor)
            .clip(shape)
            .background(fluent.windowBg)
            .border(
                width = if (window.snapLayout == SnapLayout.MAXIMIZED) 0.dp else 0.8.dp,
                color = if (isFocused) fluent.borderStrong else fluent.border,
                shape = shape
            )
            .pointerInput(window.id) {
                detectTapGestures(onPress = {
                    onFocus()
                    tryAwaitRelease()
                })
            }
            .testTag("window_${window.type.name.lowercase()}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact PC-style Windows 11 Title Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(if (isFocused) fluent.windowHeaderActive else fluent.windowHeaderInactive)
                    .pointerInput(window.id, containerWidthPx, containerHeightPx) {
                        detectTapGestures(
                            onDoubleTap = { onToggleMaximize() },
                            onPress = { onFocus(); tryAwaitRelease() }
                        )
                    }
                    .pointerInput(window.id, containerWidthPx, containerHeightPx) {
                        detectDragGestures(
                            onDragStart = { onFocus() },
                            onDragEnd = { onFinishMove() },
                            onDragCancel = { onFinishMove() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (containerWidthPx > 0f && containerHeightPx > 0f) {
                                    onMove(dragAmount.x / containerWidthPx, dragAmount.y / containerHeightPx)
                                }
                            }
                        )
                    }
                    .padding(start = 8.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = appIconFor(window.type),
                    contentDescription = window.title,
                    tint = appTintFor(window.type),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = window.title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isFocused) fluent.textPrimary else fluent.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // Snap Layout Selector Button
                Box {
                    WindowCaptionButton(
                        icon = Icons.Outlined.GridView,
                        contentDescription = "Snap layouts",
                        testTag = "window_snap_button",
                        onClick = {
                            onFocus()
                            showSnapMenu = !showSnapMenu
                        }
                    )
                    if (showSnapMenu) {
                        Popup(
                            alignment = Alignment.TopEnd,
                            onDismissRequest = { showSnapMenu = false },
                            properties = PopupProperties(focusable = true)
                        ) {
                            SnapLayoutsPopover(
                                activeLayout = window.snapLayout,
                                onSelect = { layout ->
                                    showSnapMenu = false
                                    onApplySnap(layout)
                                }
                            )
                        }
                    }
                }

                // Minimize
                WindowCaptionButton(
                    icon = Icons.Rounded.HorizontalRule,
                    contentDescription = "Minimize window",
                    testTag = "window_minimize_button",
                    onClick = onMinimize
                )

                // Maximize / Restore
                WindowCaptionButton(
                    icon = if (window.snapLayout == SnapLayout.MAXIMIZED) {
                        Icons.Rounded.FilterNone
                    } else {
                        Icons.Rounded.CropSquare
                    },
                    contentDescription = if (window.snapLayout == SnapLayout.MAXIMIZED) "Restore" else "Maximize",
                    testTag = "window_maximize_button",
                    onClick = onToggleMaximize
                )

                // Close
                WindowCaptionButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close window",
                    isClose = true,
                    testTag = "window_close_button",
                    onClick = onClose
                )
            }

            // Hairline divider under title bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .background(fluent.border)
            )

            // Main window content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                content()
            }
        }

        // Bottom-Right Resize Grip (hidden when maximized)
        if (window.snapLayout != SnapLayout.MAXIMIZED) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(28.dp)
                    .pointerHoverIcon(PointerIcon.Crosshair)
                    .pointerInput(window.id, containerWidthPx, containerHeightPx) {
                        detectDragGestures(
                            onDragStart = { onFocus() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (containerWidthPx > 0f && containerHeightPx > 0f) {
                                    onResize(dragAmount.x / containerWidthPx, dragAmount.y / containerHeightPx)
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.BottomEnd
            ) {
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(fluent.borderStrong)
                )
            }
        }
    }
}

@Composable
private fun WindowCaptionButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    isClose: Boolean = false,
    onClick: () -> Unit
) {
    val fluent = LocalFluentColors.current
    Box(
        modifier = Modifier
            .width(30.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isClose) fluent.textPrimary else fluent.textSecondary,
            modifier = Modifier.size(13.dp)
        )
    }
}

@Composable
private fun SnapLayoutsPopover(
    activeLayout: SnapLayout,
    onSelect: (SnapLayout) -> Unit
) {
    val fluent = LocalFluentColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = fluent.glassSurface,
        border = BorderStroke(1.dp, fluent.borderStrong),
        shadowElevation = 14.dp,
        modifier = Modifier.padding(top = 40.dp, end = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Snap Layouts",
                style = MaterialTheme.typography.labelMedium,
                color = fluent.textSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // 50 / 50 Split
                SnapPresetBox(label = "Split") {
                    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        SnapZoneTile(SnapLayout.LEFT_HALF, activeLayout, Modifier.weight(1f).fillMaxHeight(), onSelect)
                        SnapZoneTile(SnapLayout.RIGHT_HALF, activeLayout, Modifier.weight(1f).fillMaxHeight(), onSelect)
                    }
                }
                // 3-Column Split
                SnapPresetBox(label = "Thirds") {
                    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        SnapZoneTile(SnapLayout.LEFT_THIRD, activeLayout, Modifier.weight(1f).fillMaxHeight(), onSelect)
                        SnapZoneTile(SnapLayout.CENTER_THIRD, activeLayout, Modifier.weight(1f).fillMaxHeight(), onSelect)
                        SnapZoneTile(SnapLayout.RIGHT_THIRD, activeLayout, Modifier.weight(1f).fillMaxHeight(), onSelect)
                    }
                }
                // 4-Corner Quadrant Grid
                SnapPresetBox(label = "Grid") {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            SnapZoneTile(SnapLayout.TOP_LEFT, activeLayout, Modifier.weight(1f).fillMaxHeight(), onSelect)
                            SnapZoneTile(SnapLayout.TOP_RIGHT, activeLayout, Modifier.weight(1f).fillMaxHeight(), onSelect)
                        }
                        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            SnapZoneTile(SnapLayout.BOTTOM_LEFT, activeLayout, Modifier.weight(1f).fillMaxHeight(), onSelect)
                            SnapZoneTile(SnapLayout.BOTTOM_RIGHT, activeLayout, Modifier.weight(1f).fillMaxHeight(), onSelect)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapPresetBox(label: String, content: @Composable () -> Unit) {
    val fluent = LocalFluentColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .width(74.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(fluent.cardBg)
                .padding(3.dp)
        ) {
            content()
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fluent.textMuted
        )
    }
}

@Composable
private fun SnapZoneTile(
    layout: SnapLayout,
    activeLayout: SnapLayout,
    modifier: Modifier = Modifier,
    onSelect: (SnapLayout) -> Unit
) {
    val fluent = LocalFluentColors.current
    val selected = layout == activeLayout
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .background(if (selected) fluent.accent else fluent.accentSubtle)
            .border(
                width = 0.8.dp,
                color = if (selected) fluent.accent else fluent.borderStrong,
                shape = RoundedCornerShape(3.dp)
            )
            .clickable { onSelect(layout) }
    )
}

@Composable
fun SnapPreviewGhost(
    layout: SnapLayout,
    containerWidthPx: Float,
    containerHeightPx: Float
) {
    val fluent = LocalFluentColors.current
    val density = LocalDensity.current

    AnimatedVisibility(
        visible = layout != SnapLayout.NONE,
        enter = fadeIn() + scaleIn(initialScale = 0.96f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f)
    ) {
        val (x, y, w, h) = when (layout) {
            SnapLayout.LEFT_HALF -> listOf(0.01f, 0.01f, 0.485f, 0.98f)
            SnapLayout.RIGHT_HALF -> listOf(0.505f, 0.01f, 0.485f, 0.98f)
            SnapLayout.MAXIMIZED -> listOf(0.008f, 0.008f, 0.984f, 0.984f)
            else -> listOf(0f, 0f, 0f, 0f)
        }
        if (w > 0f) {
            Box(
                modifier = Modifier
                    .offset { IntOffset((x * containerWidthPx).roundToInt(), (y * containerHeightPx).roundToInt()) }
                    .width(with(density) { (w * containerWidthPx).toDp() })
                    .height(with(density) { (h * containerHeightPx).toDp() })
                    .clip(RoundedCornerShape(12.dp))
                    .background(fluent.accent.copy(alpha = 0.22f))
                    .border(2.dp, fluent.accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            )
        }
    }
}
