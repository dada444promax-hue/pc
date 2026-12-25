package com.example.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.apps.BrowserApp
import com.example.ui.apps.CalculatorApp
import com.example.ui.apps.FileExplorerApp
import com.example.ui.apps.NotepadApp
import com.example.ui.apps.RecycleBinApp
import com.example.ui.apps.SettingsApp
import com.example.ui.apps.TaskManagerApp
import com.example.ui.apps.ThisPcApp
import com.example.ui.components.ContextMenuOverlay
import com.example.ui.components.ControlCenterOverlay
import com.example.ui.components.DesktopIconsGrid
import com.example.ui.components.DesktopTaskbar
import com.example.ui.components.DesktopWindowFrame
import com.example.ui.components.LockScreenOverlay
import com.example.ui.components.SnapPreviewGhost
import com.example.ui.components.StartMenuOverlay
import com.example.ui.model.ActiveOverlay
import com.example.ui.model.NoteEntry
import com.example.ui.model.OrientationMode
import com.example.ui.model.WindowAppType
import com.example.ui.state.DesktopViewModel
import com.example.ui.theme.LocalFluentColors
import kotlinx.coroutines.delay

@Composable
fun DesktopScreen(
    viewModel: DesktopViewModel,
    activity: Activity?
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val fluent = LocalFluentColors.current
    val density = LocalDensity.current
    val context = LocalContext.current

    // Auto-dismiss transient toast pills
    LaunchedEffect(state.statusToast) {
        if (state.statusToast != null) {
            delay(2800L)
            viewModel.clearToast()
        }
    }

    // Back gesture closes overlays or minimizes focused window on Home Launcher
    BackHandler(enabled = state.activeOverlay != ActiveOverlay.NONE || state.contextMenu.isVisible || state.focusedWindowId != null) {
        when {
            state.contextMenu.isVisible -> viewModel.dismissContextMenu()
            state.activeOverlay != ActiveOverlay.NONE -> viewModel.closeOverlays()
            state.focusedWindowId != null -> viewModel.minimizeWindow(state.focusedWindowId!!)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    if (state.isLocked) {
                        viewModel.unlockDesktop()
                        return@onPreviewKeyEvent true
                    }
                    when {
                        event.key == Key.Escape -> {
                            if (state.contextMenu.isVisible || state.activeOverlay != ActiveOverlay.NONE) {
                                viewModel.closeOverlays()
                                true
                            } else false
                        }
                        event.isCtrlPressed && event.isShiftPressed && event.key == Key.Escape -> {
                            viewModel.openWindow(WindowAppType.TASK_MANAGER)
                            true
                        }
                        event.isCtrlPressed && event.key == Key.Escape -> {
                            viewModel.toggleOverlay(ActiveOverlay.START_MENU)
                            true
                        }
                        event.isAltPressed && event.key == Key.Tab -> {
                            viewModel.cycleActiveWindow()
                            true
                        }
                        event.isCtrlPressed && event.key == Key.D -> {
                            viewModel.showDesktopToggle()
                            true
                        }
                        event.isCtrlPressed && event.key == Key.W -> {
                            viewModel.closeFocusedWindow()
                            true
                        }
                        event.isCtrlPressed && event.key == Key.L -> {
                            viewModel.lockDesktop()
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        // Wallpaper Background Layer (Coil AsyncImage for bundled & Photo Picker URIs)
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(state.selectedWallpaper.drawableRes)
        } else {
            null
        }
        AsyncImage(
            model = state.customWallpaperUri ?: state.selectedWallpaper.drawableRes,
            contentDescription = "Desktop wallpaper",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Switch cleanly between Phone Mode (Portrait Launcher) and PC Mode (Landscape Windows 11 Desktop)
        if (!state.isPcMode) {
            PhoneModeHomeScreen(
                state = state,
                onTogglePcMode = { enabled -> viewModel.setPcMode(enabled, activity) },
                onSearchChange = { viewModel.setSearchQuery(it) },
                onLaunchInstalledApp = { viewModel.launchInstalledApp(it) },
                onOpenBuiltInInPcMode = { appType ->
                    viewModel.setPcMode(true, activity)
                    viewModel.openWindow(appType)
                }
            )
        } else {
        // Main Desktop Workspace + Bottom Taskbar
        Column(modifier = Modifier.fillMaxSize()) {
            // Full-bleed PC Desktop Workspace (system bars hidden in immersive mode)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { viewModel.closeOverlays() },
                            onLongPress = { offset ->
                                viewModel.showContextMenu(offset.x, offset.y, null)
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                    val pos = event.changes.firstOrNull()?.position ?: Offset.Zero
                                    viewModel.showContextMenu(pos.x, pos.y, null)
                                }
                            }
                        }
                    }
            ) {
                val containerWidthPx = with(density) { maxWidth.toPx() }
                val containerHeightPx = with(density) { maxHeight.toPx() }

                // Compact Desktop Icons Columns (System + Real Installed Android Apps)
                DesktopIconsGrid(
                    selectedIcon = state.selectedDesktopIcon,
                    iconSizePreset = state.iconSizePreset,
                    sortMode = state.sortMode,
                    recycleBinCount = state.recycleBin.size,
                    installedApps = state.installedApps,
                    onSelectIcon = { viewModel.selectDesktopIcon(it) },
                    onOpenApp = { viewModel.openWindow(it) },
                    onLaunchInstalledApp = { viewModel.launchInstalledApp(it) },
                    onContextMenu = { iconType, x, y ->
                        viewModel.showContextMenu(x, y, iconType)
                    },
                    modifier = Modifier.align(Alignment.TopStart)
                )

                // Edge Snap Preview Ghost
                SnapPreviewGhost(
                    layout = state.snapPreviewLayout,
                    containerWidthPx = containerWidthPx,
                    containerHeightPx = containerHeightPx
                )

                // Open Floating Multi-Windows ordered by zIndex
                val orderedVisibleWindows = state.windows
                    .filterNot { it.isMinimized }
                    .sortedBy { it.zIndex }

                orderedVisibleWindows.forEach { win ->
                    key(win.id) {
                        DesktopWindowFrame(
                            window = win,
                            isFocused = win.id == state.focusedWindowId,
                            containerWidthPx = containerWidthPx,
                            containerHeightPx = containerHeightPx,
                            onFocus = { viewModel.focusWindow(win.id) },
                            onMove = { dx, dy -> viewModel.moveWindow(win.id, dx, dy) },
                            onFinishMove = { viewModel.finishDragWindow(win.id) },
                            onResize = { dw, dh -> viewModel.resizeWindow(win.id, dw, dh) },
                            onMinimize = { viewModel.minimizeWindow(win.id) },
                            onToggleMaximize = { viewModel.toggleMaximize(win.id) },
                            onApplySnap = { layout -> viewModel.applySnapLayout(win.id, layout) },
                            onClose = { viewModel.closeWindow(win.id) }
                        ) {
                            when (win.type) {
                                WindowAppType.FILE_EXPLORER -> FileExplorerApp(
                                    initialPath = win.initialPath,
                                    files = state.virtualFiles,
                                    telemetry = state.telemetry,
                                    recycleBinCount = state.recycleBin.size,
                                    onCreateFolder = { p, name -> viewModel.createVirtualFolder(p, name) },
                                    onCreateNote = { p, title -> viewModel.createVirtualNoteFile(p, title) },
                                    onOpenFile = { viewModel.openFileInNotepad(it) },
                                    onDeleteFile = { viewModel.deleteFileToRecycleBin(it) },
                                    onOpenRecycleBin = { viewModel.openWindow(WindowAppType.RECYCLE_BIN) }
                                )

                                WindowAppType.BROWSER -> BrowserApp(initialUrl = win.initialUrl)

                                WindowAppType.THIS_PC -> ThisPcApp(
                                    telemetry = state.telemetry,
                                    installedAppsCount = state.installedApps.size,
                                    onOpenExplorerPath = { path ->
                                        viewModel.openWindow(WindowAppType.FILE_EXPLORER, initialPath = path)
                                    }
                                )

                                WindowAppType.SETTINGS -> SettingsApp(
                                    activeSection = state.settingsSection,
                                    isPcMode = state.isPcMode,
                                    isDarkTheme = state.isDarkTheme,
                                    accentPreset = state.accentPreset,
                                    selectedWallpaper = state.selectedWallpaper,
                                    customWallpaperUri = state.customWallpaperUri,
                                    orientationMode = state.orientationMode,
                                    iconSizePreset = state.iconSizePreset,
                                    showPointerIndicator = state.showPointerIndicator,
                                    telemetry = state.telemetry,
                                    installedApps = state.installedApps,
                                    onSelectSection = { viewModel.setSettingsSection(it) },
                                    onSetPcMode = { viewModel.setPcMode(it, activity) },
                                    onSetDarkTheme = { viewModel.setDarkTheme(it) },
                                    onSetAccent = { viewModel.setAccentPreset(it) },
                                    onSelectWallpaper = { viewModel.setWallpaperPreset(it) },
                                    onPickCustomWallpaper = { viewModel.setCustomWallpaperUri(it) },
                                    onSetOrientation = { viewModel.setOrientationMode(it, activity) },
                                    onSetIconSize = { viewModel.setIconSizePreset(it) },
                                    onSetPointerIndicator = { viewModel.setShowPointerIndicator(it) },
                                    onLaunchInstalledApp = { viewModel.launchInstalledApp(it) }
                                )

                                WindowAppType.RECYCLE_BIN -> RecycleBinApp(
                                    items = state.recycleBin,
                                    onRestore = { viewModel.restoreFromRecycleBin(it) },
                                    onRestoreAll = { viewModel.restoreAllRecycleBin() },
                                    onDeletePermanently = { viewModel.deletePermanentlyFromRecycleBin(it) },
                                    onEmptyAll = { viewModel.emptyRecycleBin() }
                                )

                                WindowAppType.NOTEPAD -> {
                                    val note = state.notes.firstOrNull { it.id == win.noteId }
                                        ?: state.notes.firstOrNull()
                                        ?: NoteEntry("default_note", "Welcome.txt", "")
                                    NotepadApp(
                                        note = note,
                                        onSave = { id, title, body -> viewModel.saveNote(id, title, body) }
                                    )
                                }

                                WindowAppType.CALCULATOR -> CalculatorApp()

                                WindowAppType.TASK_MANAGER -> TaskManagerApp(
                                    windows = state.windows,
                                    telemetry = state.telemetry,
                                    installedAppsCount = state.installedApps.size,
                                    onFocusWindow = { viewModel.focusWindow(it) },
                                    onCloseWindow = { viewModel.closeWindow(it) }
                                )
                            }
                        }
                    }
                }

                // Start Menu / Search Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.activeOverlay == ActiveOverlay.START_MENU || state.activeOverlay == ActiveOverlay.SEARCH_MENU,
                    enter = fadeIn() + slideInVertically(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        initialOffsetY = { it / 6 }
                    ),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 6 }),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 5.dp)
                ) {
                    StartMenuOverlay(
                        searchQuery = state.searchQuery,
                        startMenuTab = state.startMenuTab,
                        installedApps = state.installedApps,
                        isLoadingApps = state.isLoadingApps,
                        deviceModel = state.telemetry.deviceModel,
                        onSearchChange = { viewModel.setSearchQuery(it) },
                        onTabChange = { viewModel.setStartMenuTab(it) },
                        onOpenBuiltInApp = { viewModel.openWindow(it) },
                        onLaunchInstalledApp = { viewModel.launchInstalledApp(it) },
                        onRefreshApps = { viewModel.refreshInstalledApps() },
                        onLockClick = { viewModel.lockDesktop() },
                        onRestartDesktop = {
                            viewModel.closeOverlays()
                            viewModel.refreshInstalledApps()
                            viewModel.refreshTelemetry()
                            viewModel.showToast("Desktop workspace refreshed")
                        },
                        onDismiss = { viewModel.closeOverlays() }
                    )
                }

                // Quick Settings Control Center + Notification Center
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.activeOverlay == ActiveOverlay.CONTROL_CENTER,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 6 }),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 6.dp, bottom = 5.dp)
                ) {
                    ControlCenterOverlay(
                        isPcMode = state.isPcMode,
                        telemetry = state.telemetry,
                        isDarkTheme = state.isDarkTheme,
                        orientationMode = state.orientationMode,
                        notifications = state.notifications,
                        onTogglePcMode = { viewModel.togglePcMode(activity) },
                        onWifiClick = { viewModel.onWifiTileClicked() },
                        onBluetoothClick = { viewModel.onBluetoothTileClicked() },
                        onToggleTheme = { viewModel.toggleDarkTheme() },
                        onCycleOrientation = {
                            val next = when (state.orientationMode) {
                                OrientationMode.LANDSCAPE -> OrientationMode.AUTO
                                OrientationMode.AUTO -> OrientationMode.PORTRAIT
                                OrientationMode.PORTRAIT -> OrientationMode.LANDSCAPE
                            }
                            viewModel.setOrientationMode(next, activity)
                        },
                        onBrightnessChange = { viewModel.setBrightness(it, activity) },
                        onVolumeChange = { viewModel.setVolume(it) },
                        onOpenSettings = { viewModel.openWindow(WindowAppType.SETTINGS) },
                        onClearNotifications = { viewModel.clearNotifications() }
                    )
                }

                // Right-Click / Long-Press Context Menu
                ContextMenuOverlay(
                    state = state.contextMenu,
                    containerWidthPx = containerWidthPx,
                    containerHeightPx = containerHeightPx,
                    isDarkTheme = state.isDarkTheme,
                    onDismiss = { viewModel.dismissContextMenu() },
                    onOpenApp = { viewModel.openWindow(it) },
                    onRefresh = {
                        viewModel.refreshInstalledApps()
                        viewModel.refreshTelemetry()
                        viewModel.showToast("Desktop refreshed")
                    },
                    onSetIconSize = { viewModel.setIconSizePreset(it) },
                    onSetSortMode = { viewModel.setSortMode(it) },
                    onNewFolder = {
                        viewModel.createVirtualFolder("C:\\Desktop", "New Folder ${(state.virtualFiles.size + 1)}")
                    },
                    onNewNote = {
                        viewModel.createVirtualNoteFile("C:\\Desktop", "Note ${(state.virtualFiles.size + 1)}.txt", "")
                    },
                    onToggleTheme = { viewModel.toggleDarkTheme() },
                    onOpenPersonalize = { viewModel.openWindow(WindowAppType.SETTINGS, initialPath = "Personalization") },
                    onEmptyRecycleBin = { viewModel.emptyRecycleBin() }
                )

                // Transient Desktop Status Toast Pill
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.statusToast != null,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .shadow(12.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(fluent.glassSurface)
                            .border(1.dp, fluent.borderStrong, RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = fluent.accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = state.statusToast.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = fluent.textPrimary
                        )
                    }
                }
            }

            // Bottom Windows 11 Centered Floating Taskbar
            DesktopTaskbar(
                isPcMode = state.isPcMode,
                windows = state.windows,
                focusedWindowId = state.focusedWindowId,
                activeOverlay = state.activeOverlay,
                telemetry = state.telemetry,
                notificationCount = state.notifications.size,
                onTogglePcMode = { viewModel.togglePcMode(activity) },
                onStartClick = { viewModel.toggleOverlay(ActiveOverlay.START_MENU) },
                onSearchClick = { viewModel.toggleOverlay(ActiveOverlay.SEARCH_MENU) },
                onOpenApp = { viewModel.openWindow(it) },
                onWindowClick = { viewModel.toggleWindowFromTaskbar(it) },
                onControlCenterClick = { viewModel.toggleOverlay(ActiveOverlay.CONTROL_CENTER) },
                onShowDesktopClick = { viewModel.showDesktopToggle() }
            )
        }
        }

        // Lock Screen Overlay
        AnimatedVisibility(
            visible = state.isLocked,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LockScreenOverlay(
                batteryPercent = state.telemetry.batteryPercent,
                onUnlock = { viewModel.unlockDesktop() }
            )
        }
    }
}
