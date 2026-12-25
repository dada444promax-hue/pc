package com.example.ui.state

import android.app.Activity
import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.model.ActiveOverlay
import com.example.ui.model.ContextMenuState
import com.example.ui.model.DesktopSortMode
import com.example.ui.model.DesktopUiState
import com.example.ui.model.DesktopWindow
import com.example.ui.model.FileNode
import com.example.ui.model.IconSizePreset
import com.example.ui.model.InstalledApp
import com.example.ui.model.MAX_OPEN_WINDOWS
import com.example.ui.model.NoteEntry
import com.example.ui.model.NotificationItem
import com.example.ui.model.OrientationMode
import com.example.ui.model.RecycleItem
import com.example.ui.model.SnapLayout
import com.example.ui.model.WallpaperPreset
import com.example.ui.model.WindowAppType
import com.example.ui.system.DesktopPreferences
import com.example.ui.system.SystemControllers
import com.example.ui.theme.AccentPreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class DesktopViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferences = DesktopPreferences(appContext)
    private var nextZIndex = 1
    private var currentBrightness = 78

    private val _uiState = MutableStateFlow(
        DesktopUiState(
            virtualFiles = defaultWorkspaceFiles(),
            notifications = initialNotifications()
        )
    )
    val uiState: StateFlow<DesktopUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.prefsFlow.collect { stored ->
                val wallpaper = WallpaperPreset.entries.firstOrNull { it.id == stored.wallpaperId }
                    ?: WallpaperPreset.BLOOM_DARK
                _uiState.update { state ->
                    val updatedNotes = if (state.notes.isEmpty()) {
                        listOf(
                            NoteEntry(
                                id = "default_note",
                                title = stored.savedNoteTitle,
                                content = stored.savedNoteContent
                            )
                        )
                    } else {
                        state.notes
                    }
                    state.copy(
                        isPcMode = stored.isPcMode,
                        isDarkTheme = stored.isDarkTheme,
                        accentPreset = stored.accentPreset,
                        selectedWallpaper = wallpaper,
                        customWallpaperUri = stored.customWallpaperUri,
                        orientationMode = stored.orientationMode,
                        iconSizePreset = stored.iconSizePreset,
                        showPointerIndicator = stored.showPointerIndicator,
                        notes = updatedNotes
                    )
                }
            }
        }

        refreshInstalledApps()
        refreshTelemetry()

        viewModelScope.launch {
            while (true) {
                delay(5000L)
                if (!_uiState.value.isLocked) {
                    refreshTelemetry()
                }
            }
        }
    }

    private fun currentTimeLabel(): String =
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

    private fun defaultWorkspaceFiles(): List<FileNode> {
        val now = System.currentTimeMillis()
        return listOf(
            FileNode("f_doc_1", "Project Notes", "C:\\Documents\\Project Notes", "C:\\Documents", true, 0L, now - 3600_000L),
            FileNode("f_doc_2", "Welcome Guide.txt", "C:\\Documents\\Welcome Guide.txt", "C:\\Documents", false, 2_450L, now - 7200_000L, content = "Welcome to Windows Phone Desktop.\n\nUse File Explorer to organize folders, drag up to 6 windows side-by-side with Snap Layouts, and open any installed Android app from the Start Menu."),
            FileNode("f_doc_3", "Keyboard Shortcuts.txt", "C:\\Documents\\Keyboard Shortcuts.txt", "C:\\Documents", false, 1_120L, now - 10_800_000L, content = "Hardware Keyboard Shortcuts:\n• Ctrl + Esc or Meta: Start Menu\n• Alt + Tab: Switch open window\n• Ctrl + D: Show Desktop / Minimize all\n• Ctrl + Shift + Esc: Task Manager\n• Ctrl + W: Close focused window\n• Ctrl + L: Lock screen\n• Escape: Dismiss menus"),
            FileNode("f_dl_1", "Desktop Wallpaper Pack.zip", "C:\\Downloads\\Desktop Wallpaper Pack.zip", "C:\\Downloads", false, 18_420_000L, now - 86_400_000L),
            FileNode("f_dl_2", "System Specs Report.txt", "C:\\Downloads\\System Specs Report.txt", "C:\\Downloads", false, 4_096L, now - 43_200_000L, content = "Run This PC to view live Android RAM, Storage, CPU Cores, Battery Health, and Freeform Multi-Window capability."),
            FileNode("f_pic_1", "Bloom Night.jpg", "C:\\Pictures\\Bloom Night.jpg", "C:\\Pictures", false, 3_120_000L, now - 172_800_000L),
            FileNode("f_pic_2", "Golden Dusk.jpg", "C:\\Pictures\\Golden Dusk.jpg", "C:\\Pictures", false, 2_890_000L, now - 172_800_000L),
            FileNode("f_pic_3", "Arctic Aurora.jpg", "C:\\Pictures\\Arctic Aurora.jpg", "C:\\Pictures", false, 3_540_000L, now - 172_800_000L),
            FileNode("f_desk_1", "Quick Start.txt", "C:\\Desktop\\Quick Start.txt", "C:\\Desktop", false, 840L, now - 1800_000L, content = "Tip: Long-press or right-click anywhere on the desktop wallpaper to customize your workspace.")
        )
    }

    private fun initialNotifications(): List<NotificationItem> = listOf(
        NotificationItem(
            id = "n_welcome",
            title = "Windows Phone Desktop Ready",
            message = "Open up to 6 windows with Snap Layouts. Press Start to view installed Android apps.",
            source = "System",
            timeLabel = "Now"
        ),
        NotificationItem(
            id = "n_multiwindow",
            title = "Multi-Window Status",
            message = "Built-in desktop apps support full freeform windows. External Android apps open via Android OS.",
            source = "Display",
            timeLabel = "Now"
        )
    )

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = SystemControllers.loadInstalledApps(appContext)
            _uiState.update { it.copy(installedApps = apps, isLoadingApps = false) }
        }
    }

    fun refreshTelemetry() {
        val telemetry = SystemControllers.readDeviceTelemetry(appContext, currentBrightness)
        _uiState.update { it.copy(telemetry = telemetry) }
    }

    fun openWindow(
        type: WindowAppType,
        initialPath: String? = null,
        initialUrl: String? = null,
        noteId: String? = null,
        customTitle: String? = null
    ) {
        _uiState.update { state ->
            // Dismiss overlays & context menus cleanly
            val existing = if (type.singleton) {
                state.windows.firstOrNull { it.type == type }
            } else {
                null
            }

            if (existing != null) {
                val z = nextZIndex++
                val updated = state.windows.map { win ->
                    if (win.id == existing.id) {
                        win.copy(isMinimized = false, zIndex = z)
                    } else {
                        win
                    }
                }
                return@update state.copy(
                    windows = updated,
                    focusedWindowId = existing.id,
                    activeOverlay = ActiveOverlay.NONE,
                    contextMenu = ContextMenuState(),
                    settingsSection = if (type == WindowAppType.SETTINGS && initialPath != null) initialPath else state.settingsSection
                )
            }

            if (state.windows.size >= MAX_OPEN_WINDOWS) {
                return@update state.copy(
                    activeOverlay = ActiveOverlay.NONE,
                    contextMenu = ContextMenuState(),
                    statusToast = "Maximum $MAX_OPEN_WINDOWS windows open — close one first."
                )
            }

            val cascadeIndex = state.windows.size
            val offset = (cascadeIndex * 0.035f).coerceAtMost(0.18f)
            val width = type.defaultWidthFraction
            val height = type.defaultHeightFraction
            val x = (0.09f + offset).coerceIn(0.02f, (1f - width - 0.02f).coerceAtLeast(0.02f))
            val y = (0.06f + offset).coerceIn(0.02f, (1f - height - 0.02f).coerceAtLeast(0.02f))
            val z = nextZIndex++

            val newWindow = DesktopWindow(
                id = UUID.randomUUID().toString(),
                type = type,
                title = customTitle ?: type.title,
                xFraction = x,
                yFraction = y,
                widthFraction = width,
                heightFraction = height,
                restoreX = x,
                restoreY = y,
                restoreWidth = width,
                restoreHeight = height,
                zIndex = z,
                initialPath = initialPath,
                initialUrl = initialUrl,
                noteId = noteId
            )

            state.copy(
                windows = state.windows + newWindow,
                focusedWindowId = newWindow.id,
                activeOverlay = ActiveOverlay.NONE,
                contextMenu = ContextMenuState(),
                settingsSection = if (type == WindowAppType.SETTINGS && initialPath != null) initialPath else state.settingsSection
            )
        }
    }

    fun focusWindow(windowId: String) {
        val z = nextZIndex++
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map {
                    if (it.id == windowId) it.copy(zIndex = z, isMinimized = false) else it
                },
                focusedWindowId = windowId,
                activeOverlay = ActiveOverlay.NONE,
                contextMenu = ContextMenuState()
            )
        }
    }

    fun toggleWindowFromTaskbar(windowId: String) {
        _uiState.update { state ->
            val target = state.windows.firstOrNull { it.id == windowId } ?: return@update state
            val isCurrentlyActive = state.focusedWindowId == windowId && !target.isMinimized && state.activeOverlay == ActiveOverlay.NONE
            if (isCurrentlyActive) {
                val nextFocus = state.windows
                    .filter { it.id != windowId && !it.isMinimized }
                    .maxByOrNull { it.zIndex }?.id
                state.copy(
                    windows = state.windows.map {
                        if (it.id == windowId) it.copy(isMinimized = true) else it
                    },
                    focusedWindowId = nextFocus
                )
            } else {
                val z = nextZIndex++
                state.copy(
                    windows = state.windows.map {
                        if (it.id == windowId) it.copy(isMinimized = false, zIndex = z) else it
                    },
                    focusedWindowId = windowId,
                    activeOverlay = ActiveOverlay.NONE,
                    contextMenu = ContextMenuState()
                )
            }
        }
    }

    fun minimizeWindow(windowId: String) {
        _uiState.update { state ->
            val remainingFocus = state.windows
                .filter { it.id != windowId && !it.isMinimized }
                .maxByOrNull { it.zIndex }?.id
            state.copy(
                windows = state.windows.map {
                    if (it.id == windowId) it.copy(isMinimized = true) else it
                },
                focusedWindowId = if (state.focusedWindowId == windowId) remainingFocus else state.focusedWindowId
            )
        }
    }

    fun closeWindow(windowId: String) {
        _uiState.update { state ->
            val nextList = state.windows.filterNot { it.id == windowId }
            val nextFocus = nextList.filterNot { it.isMinimized }.maxByOrNull { it.zIndex }?.id
            state.copy(
                windows = nextList,
                focusedWindowId = nextFocus
            )
        }
    }

    fun closeFocusedWindow() {
        val focused = _uiState.value.focusedWindowId ?: return
        closeWindow(focused)
    }

    fun showDesktopToggle() {
        _uiState.update { state ->
            val hasVisible = state.windows.any { !it.isMinimized }
            if (hasVisible) {
                state.copy(
                    windows = state.windows.map { it.copy(isMinimized = true) },
                    focusedWindowId = null,
                    activeOverlay = ActiveOverlay.NONE
                )
            } else {
                val top = state.windows.maxByOrNull { it.zIndex }?.id
                state.copy(
                    windows = state.windows.map { it.copy(isMinimized = false) },
                    focusedWindowId = top,
                    activeOverlay = ActiveOverlay.NONE
                )
            }
        }
    }

    fun cycleActiveWindow() {
        _uiState.update { state ->
            if (state.windows.isEmpty()) return@update state
            val ordered = state.windows.sortedByDescending { it.zIndex }
            val currentIdx = ordered.indexOfFirst { it.id == state.focusedWindowId }
            val target = ordered[(currentIdx + 1) % ordered.size]
            val z = nextZIndex++
            state.copy(
                windows = state.windows.map {
                    if (it.id == target.id) it.copy(isMinimized = false, zIndex = z) else it
                },
                focusedWindowId = target.id,
                activeOverlay = ActiveOverlay.NONE
            )
        }
    }

    fun moveWindow(windowId: String, dxFraction: Float, dyFraction: Float) {
        _uiState.update { state ->
            val updated = state.windows.map { win ->
                if (win.id != windowId) {
                    win
                } else {
                    val baseW = if (win.snapLayout != SnapLayout.NONE) win.restoreWidth else win.widthFraction
                    val baseH = if (win.snapLayout != SnapLayout.NONE) win.restoreHeight else win.heightFraction
                    val newX = (win.xFraction + dxFraction).coerceIn(-0.08f, (1f - 0.16f).coerceAtLeast(0.1f))
                    val newY = (win.yFraction + dyFraction).coerceIn(0f, (1f - 0.12f).coerceAtLeast(0.1f))
                    win.copy(
                        xFraction = newX,
                        yFraction = newY,
                        widthFraction = baseW,
                        heightFraction = baseH,
                        snapLayout = SnapLayout.NONE
                    )
                }
            }
            val moving = updated.firstOrNull { it.id == windowId }
            val previewSnap = when {
                moving == null -> SnapLayout.NONE
                moving.xFraction < -0.02f -> SnapLayout.LEFT_HALF
                moving.xFraction + moving.widthFraction > 1.06f -> SnapLayout.RIGHT_HALF
                moving.yFraction <= 0.004f && dyFraction < 0f -> SnapLayout.MAXIMIZED
                else -> SnapLayout.NONE
            }
            state.copy(
                windows = updated,
                snapPreviewLayout = previewSnap,
                snapPreviewWindowId = if (previewSnap != SnapLayout.NONE) windowId else null
            )
        }
    }

    fun finishDragWindow(windowId: String) {
        val state = _uiState.value
        val preview = state.snapPreviewLayout
        if (preview != SnapLayout.NONE && state.snapPreviewWindowId == windowId) {
            applySnapLayout(windowId, preview)
        }
        _uiState.update { it.copy(snapPreviewLayout = SnapLayout.NONE, snapPreviewWindowId = null) }
    }

    fun resizeWindow(windowId: String, dwFraction: Float, dhFraction: Float) {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { win ->
                    if (win.id != windowId) {
                        win
                    } else {
                        val newW = (win.widthFraction + dwFraction).coerceIn(0.28f, 1f - win.xFraction.coerceAtLeast(0f))
                        val newH = (win.heightFraction + dhFraction).coerceIn(0.32f, 1f - win.yFraction.coerceAtLeast(0f))
                        win.copy(
                            widthFraction = newW,
                            heightFraction = newH,
                            restoreWidth = newW,
                            restoreHeight = newH,
                            snapLayout = SnapLayout.NONE
                        )
                    }
                }
            )
        }
    }

    fun toggleMaximize(windowId: String) {
        val win = _uiState.value.windows.firstOrNull { it.id == windowId } ?: return
        if (win.snapLayout == SnapLayout.MAXIMIZED) {
            applySnapLayout(windowId, SnapLayout.NONE)
        } else {
            applySnapLayout(windowId, SnapLayout.MAXIMIZED)
        }
    }

    fun applySnapLayout(windowId: String, layout: SnapLayout) {
        val z = nextZIndex++
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { win ->
                    if (win.id != windowId) {
                        win
                    } else {
                        val saveRestore = win.snapLayout == SnapLayout.NONE && layout != SnapLayout.NONE
                        val rx = if (saveRestore) win.xFraction.coerceIn(0.02f, 0.7f) else win.restoreX
                        val ry = if (saveRestore) win.yFraction.coerceIn(0.02f, 0.6f) else win.restoreY
                        val rw = if (saveRestore) win.widthFraction else win.restoreWidth
                        val rh = if (saveRestore) win.heightFraction else win.restoreHeight

                        val (nx, ny, nw, nh) = when (layout) {
                            SnapLayout.NONE -> Quad(rx, ry, rw, rh)
                            SnapLayout.MAXIMIZED -> Quad(0f, 0f, 1f, 1f)
                            SnapLayout.LEFT_HALF -> Quad(0.005f, 0.008f, 0.492f, 0.984f)
                            SnapLayout.RIGHT_HALF -> Quad(0.503f, 0.008f, 0.492f, 0.984f)
                            SnapLayout.TOP_LEFT -> Quad(0.005f, 0.008f, 0.492f, 0.486f)
                            SnapLayout.TOP_RIGHT -> Quad(0.503f, 0.008f, 0.492f, 0.486f)
                            SnapLayout.BOTTOM_LEFT -> Quad(0.005f, 0.506f, 0.492f, 0.486f)
                            SnapLayout.BOTTOM_RIGHT -> Quad(0.503f, 0.506f, 0.492f, 0.486f)
                            SnapLayout.LEFT_THIRD -> Quad(0.005f, 0.008f, 0.326f, 0.984f)
                            SnapLayout.CENTER_THIRD -> Quad(0.337f, 0.008f, 0.326f, 0.984f)
                            SnapLayout.RIGHT_THIRD -> Quad(0.669f, 0.008f, 0.326f, 0.984f)
                        }
                        win.copy(
                            xFraction = nx,
                            yFraction = ny,
                            widthFraction = nw,
                            heightFraction = nh,
                            restoreX = rx,
                            restoreY = ry,
                            restoreWidth = rw,
                            restoreHeight = rh,
                            snapLayout = layout,
                            isMinimized = false,
                            zIndex = z
                        )
                    }
                },
                focusedWindowId = windowId,
                snapPreviewLayout = SnapLayout.NONE,
                snapPreviewWindowId = null
            )
        }
    }

    fun toggleOverlay(overlay: ActiveOverlay) {
        _uiState.update { state ->
            val next = if (state.activeOverlay == overlay) ActiveOverlay.NONE else overlay
            state.copy(
                activeOverlay = next,
                contextMenu = ContextMenuState(),
                startMenuTab = if (overlay == ActiveOverlay.START_MENU) 0 else state.startMenuTab,
                searchQuery = if (next == ActiveOverlay.NONE) "" else state.searchQuery
            )
        }
        if (overlay == ActiveOverlay.CONTROL_CENTER) {
            refreshTelemetry()
        }
    }

    fun closeOverlays() {
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.NONE,
                contextMenu = ContextMenuState(),
                selectedDesktopIcon = null
            )
        }
    }

    fun setStartMenuTab(tab: Int) {
        _uiState.update { it.copy(startMenuTab = tab) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectDesktopIcon(type: WindowAppType?) {
        _uiState.update { it.copy(selectedDesktopIcon = type, contextMenu = ContextMenuState()) }
    }

    fun showContextMenu(xPx: Float, yPx: Float, targetIconType: WindowAppType? = null) {
        _uiState.update {
            it.copy(
                contextMenu = ContextMenuState(
                    isVisible = true,
                    xPx = xPx,
                    yPx = yPx,
                    targetIconType = targetIconType
                ),
                activeOverlay = ActiveOverlay.NONE,
                selectedDesktopIcon = targetIconType
            )
        }
    }

    fun dismissContextMenu() {
        _uiState.update { it.copy(contextMenu = ContextMenuState()) }
    }

    fun launchInstalledApp(app: InstalledApp) {
        val launched = SystemControllers.launchAndroidApp(appContext, app.packageName)
        if (launched) {
            _uiState.update {
                it.copy(
                    activeOverlay = ActiveOverlay.NONE,
                    statusToast = if (it.telemetry.supportsFreeformMultiWindow) {
                        "Launched ${app.label}"
                    } else {
                        "Opened ${app.label} externally (Android limits freeform embedding)"
                    }
                )
            }
        } else {
            showToast("Unable to launch ${app.label}")
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch { preferences.setDarkTheme(isDark) }
        addNotification(
            title = "Theme Updated",
            message = if (isDark) "Switched to Dark Mica theme." else "Switched to Light Fluent theme.",
            source = "Settings"
        )
    }

    fun toggleDarkTheme() {
        setDarkTheme(!_uiState.value.isDarkTheme)
    }

    fun setAccentPreset(preset: AccentPreset) {
        viewModelScope.launch { preferences.setAccentPreset(preset) }
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        viewModelScope.launch {
            preferences.setWallpaperPreset(preset)
        }
        showToast("Wallpaper set to ${preset.title}")
    }

    fun setCustomWallpaperUri(uriString: String) {
        viewModelScope.launch { preferences.setCustomWallpaperUri(uriString) }
        showToast("Custom wallpaper applied")
    }

    fun setPcMode(enabled: Boolean, activity: Activity?) {
        val nextOrientation = if (enabled) OrientationMode.LANDSCAPE else OrientationMode.PORTRAIT
        SystemControllers.applyOrientation(activity, nextOrientation)
        val globalRotated = SystemControllers.applySystemRotationForMode(appContext, enabled)
        _uiState.update {
            it.copy(
                isPcMode = enabled,
                orientationMode = nextOrientation,
                activeOverlay = ActiveOverlay.NONE,
                contextMenu = ContextMenuState(),
                statusToast = when {
                    enabled && globalRotated -> "PC Mode ON • Global landscape active"
                    enabled -> "PC Mode ON • Grant Rotation permission for all apps"
                    globalRotated -> "Phone Mode ON • Auto-rotate restored"
                    else -> "Phone Mode ON"
                }
            )
        }
        viewModelScope.launch {
            preferences.setPcMode(enabled)
            preferences.setOrientationMode(nextOrientation)
        }
        refreshTelemetry()
    }

    fun togglePcMode(activity: Activity?) {
        setPcMode(!_uiState.value.isPcMode, activity)
    }

    fun setOrientationMode(mode: OrientationMode, activity: Activity?) {
        SystemControllers.applyOrientation(activity, mode)
        viewModelScope.launch { preferences.setOrientationMode(mode) }
        showToast("Orientation: ${mode.label}")
    }

    fun setIconSizePreset(size: IconSizePreset) {
        viewModelScope.launch { preferences.setIconSizePreset(size) }
        _uiState.update { it.copy(contextMenu = ContextMenuState()) }
    }

    fun setSortMode(sortMode: DesktopSortMode) {
        _uiState.update { it.copy(sortMode = sortMode, contextMenu = ContextMenuState()) }
        showToast("Sorted by ${sortMode.label}")
    }

    fun setShowPointerIndicator(show: Boolean) {
        viewModelScope.launch { preferences.setShowPointer(show) }
    }

    fun setSettingsSection(section: String) {
        _uiState.update { it.copy(settingsSection = section) }
    }

    fun onWifiTileClicked() {
        val msg = SystemControllers.toggleWifiOrOpenPanel(appContext)
        showToast(msg)
        viewModelScope.launch {
            delay(800L)
            refreshTelemetry()
        }
    }

    fun onBluetoothTileClicked() {
        SystemControllers.openBluetoothSettings(appContext)
        showToast("Opened Bluetooth settings")
    }

    fun setVolume(percent: Int) {
        SystemControllers.setVolumePercent(appContext, percent)
        _uiState.update {
            it.copy(telemetry = it.telemetry.copy(volumePercent = percent, isMuted = percent == 0))
        }
    }

    fun setBrightness(percent: Int, activity: Activity?) {
        currentBrightness = percent.coerceIn(5, 100)
        SystemControllers.applyBrightness(activity, currentBrightness)
        _uiState.update {
            it.copy(
                telemetry = it.telemetry.copy(
                    brightnessPercent = currentBrightness,
                    hasWriteSettingsPermission = Settings.System.canWrite(appContext)
                )
            )
        }
    }

    fun lockDesktop() {
        _uiState.update {
            it.copy(
                isLocked = true,
                activeOverlay = ActiveOverlay.NONE,
                contextMenu = ContextMenuState()
            )
        }
    }

    fun unlockDesktop() {
        _uiState.update { it.copy(isLocked = false) }
        refreshTelemetry()
    }

    fun clearNotifications() {
        _uiState.update { it.copy(notifications = emptyList()) }
    }

    fun addNotification(title: String, message: String, source: String) {
        val item = NotificationItem(
            id = UUID.randomUUID().toString(),
            title = title,
            message = message,
            source = source,
            timeLabel = currentTimeLabel()
        )
        _uiState.update { state ->
            state.copy(notifications = listOf(item) + state.notifications.take(9))
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(statusToast = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(statusToast = null) }
    }

    // File Explorer & Recycle Bin actions
    fun createVirtualFolder(parentPath: String, name: String) {
        val cleanName = name.trim().ifBlank { "New Folder" }
        val node = FileNode(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            path = "$parentPath\\$cleanName",
            parentPath = parentPath,
            isFolder = true,
            sizeBytes = 0L,
            modifiedAt = System.currentTimeMillis()
        )
        SystemControllers.createAppFolder(appContext, cleanName)
        _uiState.update { it.copy(virtualFiles = listOf(node) + it.virtualFiles) }
        showToast("Created folder \"$cleanName\"")
    }

    fun createVirtualNoteFile(parentPath: String, title: String, content: String = "") {
        val safeTitle = if (title.endsWith(".txt")) title else "${title.trim().ifBlank { "New Note" }}.txt"
        val node = FileNode(
            id = UUID.randomUUID().toString(),
            name = safeTitle,
            path = "$parentPath\\$safeTitle",
            parentPath = parentPath,
            isFolder = false,
            sizeBytes = content.toByteArray().size.toLong(),
            modifiedAt = System.currentTimeMillis(),
            content = content
        )
        _uiState.update { it.copy(virtualFiles = listOf(node) + it.virtualFiles) }
        showToast("Created \"$safeTitle\"")
    }

    fun deleteFileToRecycleBin(node: FileNode) {
        val recycleItem = RecycleItem(
            id = UUID.randomUUID().toString(),
            originalName = node.name,
            originalParentPath = node.parentPath,
            isFolder = node.isFolder,
            sizeBytes = node.sizeBytes,
            deletedAt = System.currentTimeMillis(),
            content = node.content
        )
        _uiState.update { state ->
            state.copy(
                virtualFiles = state.virtualFiles.filterNot { it.id == node.id },
                recycleBin = listOf(recycleItem) + state.recycleBin
            )
        }
        showToast("Moved \"${node.name}\" to Recycle Bin")
    }

    fun restoreFromRecycleBin(item: RecycleItem) {
        val restored = FileNode(
            id = UUID.randomUUID().toString(),
            name = item.originalName,
            path = "${item.originalParentPath}\\${item.originalName}",
            parentPath = item.originalParentPath,
            isFolder = item.isFolder,
            sizeBytes = item.sizeBytes,
            modifiedAt = System.currentTimeMillis(),
            content = item.content
        )
        _uiState.update { state ->
            state.copy(
                recycleBin = state.recycleBin.filterNot { it.id == item.id },
                virtualFiles = listOf(restored) + state.virtualFiles
            )
        }
        showToast("Restored \"${item.originalName}\"")
    }

    fun restoreAllRecycleBin() {
        val items = _uiState.value.recycleBin
        if (items.isEmpty()) return
        val restored = items.map { item ->
            FileNode(
                id = UUID.randomUUID().toString(),
                name = item.originalName,
                path = "${item.originalParentPath}\\${item.originalName}",
                parentPath = item.originalParentPath,
                isFolder = item.isFolder,
                sizeBytes = item.sizeBytes,
                modifiedAt = System.currentTimeMillis(),
                content = item.content
            )
        }
        _uiState.update {
            it.copy(
                recycleBin = emptyList(),
                virtualFiles = restored + it.virtualFiles
            )
        }
        showToast("Restored ${restored.size} item(s)")
    }

    fun deletePermanentlyFromRecycleBin(item: RecycleItem) {
        _uiState.update { state ->
            state.copy(recycleBin = state.recycleBin.filterNot { it.id == item.id })
        }
    }

    fun emptyRecycleBin() {
        _uiState.update { it.copy(recycleBin = emptyList()) }
        showToast("Recycle Bin emptied")
    }

    fun saveNote(noteId: String, title: String, content: String) {
        val cleanTitle = title.trim().ifBlank { "Untitled.txt" }
        _uiState.update { state ->
            val exists = state.notes.any { it.id == noteId }
            val updated = if (exists) {
                state.notes.map {
                    if (it.id == noteId) it.copy(title = cleanTitle, content = content, updatedAt = System.currentTimeMillis()) else it
                }
            } else {
                listOf(NoteEntry(noteId, cleanTitle, content)) + state.notes
            }
            state.copy(notes = updated)
        }
        viewModelScope.launch {
            preferences.saveNote(cleanTitle, content)
        }
        showToast("Saved \"$cleanTitle\"")
    }

    fun openFileInNotepad(file: FileNode) {
        val noteId = "file_${file.id}"
        val entry = NoteEntry(noteId, file.name, file.content.ifBlank { "(Binary/Preview file: ${file.name}, size: ${SystemControllers.formatBytes(file.sizeBytes)})" })
        _uiState.update { state ->
            val merged = listOf(entry) + state.notes.filterNot { it.id == noteId }
            state.copy(notes = merged)
        }
        openWindow(WindowAppType.NOTEPAD, noteId = noteId, customTitle = "${file.name} - Notepad")
    }

    private data class Quad(val x: Float, val y: Float, val w: Float, val h: Float)
}
