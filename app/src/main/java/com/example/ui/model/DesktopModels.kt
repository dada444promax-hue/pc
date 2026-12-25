package com.example.ui.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import com.example.R
import com.example.ui.theme.AccentPreset

const val MAX_OPEN_WINDOWS = 6

enum class WindowAppType(
    val title: String,
    val defaultWidthFraction: Float,
    val defaultHeightFraction: Float,
    val singleton: Boolean = true
) {
    FILE_EXPLORER("File Explorer", 0.60f, 0.72f, singleton = false),
    BROWSER("Edge Browser", 0.64f, 0.76f, singleton = false),
    THIS_PC("This PC", 0.56f, 0.70f),
    SETTINGS("Settings", 0.62f, 0.74f),
    RECYCLE_BIN("Recycle Bin", 0.52f, 0.62f),
    NOTEPAD("Notepad", 0.44f, 0.60f, singleton = false),
    CALCULATOR("Calculator", 0.28f, 0.68f),
    TASK_MANAGER("Task Manager", 0.54f, 0.68f)
}

enum class SnapLayout(val label: String) {
    NONE("Restore"),
    MAXIMIZED("Maximize"),
    LEFT_HALF("Left Half"),
    RIGHT_HALF("Right Half"),
    TOP_LEFT("Top Left"),
    TOP_RIGHT("Top Right"),
    BOTTOM_LEFT("Bottom Left"),
    BOTTOM_RIGHT("Bottom Right"),
    LEFT_THIRD("Left Third"),
    CENTER_THIRD("Center Third"),
    RIGHT_THIRD("Right Third")
}

enum class OrientationMode(val label: String, val subtitle: String) {
    LANDSCAPE("Landscape Lock", "Classic desktop wide view"),
    AUTO("Auto Rotate", "Follows device rotation sensor"),
    PORTRAIT("Portrait Lock", "Vertical handheld layout")
}

enum class IconSizePreset(val label: String) {
    SMALL("Small icons"),
    MEDIUM("Medium icons"),
    LARGE("Large icons")
}

enum class DesktopSortMode(val label: String) {
    DEFAULT("Default"),
    NAME("Name"),
    TYPE("Item type")
}

enum class WallpaperPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    @param:DrawableRes val drawableRes: Int,
    val suggestedDark: Boolean
) {
    BLOOM_DARK(
        "bloom_dark",
        "Bloom Night",
        "Sapphire glass ribbons",
        R.drawable.img_wallpaper_bloom_dark_1798178754082,
        suggestedDark = true
    ),
    BLOOM_LIGHT(
        "bloom_light",
        "Bloom Daylight",
        "Airy frosted petals",
        R.drawable.img_wallpaper_bloom_light_1798178754238,
        suggestedDark = false
    ),
    SUNSET_RIDGE(
        "sunset_ridge",
        "Golden Dusk",
        "Twilight mountain lake",
        R.drawable.img_wallpaper_sunset_1798178754668,
        suggestedDark = true
    ),
    AURORA_FJORD(
        "aurora_fjord",
        "Arctic Aurora",
        "Emerald night sky",
        R.drawable.img_wallpaper_aurora_1798178754870,
        suggestedDark = true
    )
}

@Immutable
data class DesktopWindow(
    val id: String,
    val type: WindowAppType,
    val title: String,
    val xFraction: Float,
    val yFraction: Float,
    val widthFraction: Float,
    val heightFraction: Float,
    val restoreX: Float = xFraction,
    val restoreY: Float = yFraction,
    val restoreWidth: Float = widthFraction,
    val restoreHeight: Float = heightFraction,
    val isMinimized: Boolean = false,
    val snapLayout: SnapLayout = SnapLayout.NONE,
    val zIndex: Int = 0,
    val initialPath: String? = null,
    val initialUrl: String? = null,
    val noteId: String? = null
)

@Immutable
data class InstalledApp(
    val packageName: String,
    val label: String,
    val className: String,
    val isSystemApp: Boolean,
    val icon: ImageBitmap? = null
)

@Immutable
data class FileNode(
    val id: String,
    val name: String,
    val path: String,
    val parentPath: String,
    val isFolder: Boolean,
    val sizeBytes: Long = 0L,
    val modifiedAt: Long = System.currentTimeMillis(),
    val isRealFile: Boolean = false,
    val realAbsolutePath: String? = null,
    val content: String = ""
)

@Immutable
data class RecycleItem(
    val id: String,
    val originalName: String,
    val originalParentPath: String,
    val isFolder: Boolean,
    val sizeBytes: Long,
    val deletedAt: Long,
    val content: String = ""
)

@Immutable
data class NoteEntry(
    val id: String,
    val title: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Immutable
data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val source: String,
    val timeLabel: String
)

@Immutable
data class ContextMenuState(
    val isVisible: Boolean = false,
    val xPx: Float = 0f,
    val yPx: Float = 0f,
    val targetIconType: WindowAppType? = null
)

@Immutable
data class DeviceTelemetry(
    val wifiEnabled: Boolean = true,
    val wifiName: String = "Connected",
    val isOnline: Boolean = true,
    val bluetoothEnabled: Boolean = false,
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val batteryTempCelsius: Float = 28.0f,
    val batteryHealthLabel: String = "Good",
    val volumePercent: Int = 65,
    val isMuted: Boolean = false,
    val brightnessPercent: Int = 78,
    val hasWriteSettingsPermission: Boolean = false,
    val systemAutoRotateEnabled: Boolean = true,
    val totalStorageBytes: Long = 0L,
    val availableStorageBytes: Long = 0L,
    val totalRamBytes: Long = 0L,
    val availableRamBytes: Long = 0L,
    val cpuCores: Int = 4,
    val cpuAbi: String = "arm64-v8a",
    val androidVersion: String = "Android",
    val deviceModel: String = "Android Device",
    val supportsFreeformMultiWindow: Boolean = false,
    val isDefaultHomeLauncher: Boolean = false,
    val uptimeMinutes: Long = 0L
)

enum class ActiveOverlay {
    NONE,
    START_MENU,
    SEARCH_MENU,
    CONTROL_CENTER,
    POWER_MENU
}

@Immutable
data class DesktopUiState(
    val isPcMode: Boolean = true,
    val windows: List<DesktopWindow> = emptyList(),
    val focusedWindowId: String? = null,
    val activeOverlay: ActiveOverlay = ActiveOverlay.NONE,
    val startMenuTab: Int = 0, // 0 = Pinned/Main, 1 = All Apps
    val searchQuery: String = "",
    val isDarkTheme: Boolean = false,
    val accentPreset: AccentPreset = AccentPreset.AZURE,
    val selectedWallpaper: WallpaperPreset = WallpaperPreset.BLOOM_LIGHT,
    val customWallpaperUri: String? = null,
    val orientationMode: OrientationMode = OrientationMode.LANDSCAPE,
    val iconSizePreset: IconSizePreset = IconSizePreset.SMALL,
    val sortMode: DesktopSortMode = DesktopSortMode.DEFAULT,
    val showPointerIndicator: Boolean = true,
    val isLocked: Boolean = false,
    val installedApps: List<InstalledApp> = emptyList(),
    val isLoadingApps: Boolean = true,
    val virtualFiles: List<FileNode> = emptyList(),
    val recycleBin: List<RecycleItem> = emptyList(),
    val notes: List<NoteEntry> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val contextMenu: ContextMenuState = ContextMenuState(),
    val snapPreviewLayout: SnapLayout = SnapLayout.NONE,
    val snapPreviewWindowId: String? = null,
    val statusToast: String? = null,
    val selectedDesktopIcon: WindowAppType? = null,
    val settingsSection: String = "Personalization"
)
