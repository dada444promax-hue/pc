package com.example.ui.system

import android.app.Activity
import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import androidx.compose.ui.graphics.asImageBitmap
import com.example.ui.model.DeviceTelemetry
import com.example.ui.model.FileNode
import com.example.ui.model.InstalledApp
import com.example.ui.model.OrientationMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object SystemControllers {

    suspend fun loadInstalledApps(context: Context): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val myPackage = context.packageName
        resolved
            .asSequence()
            .filter { it.activityInfo.packageName != myPackage }
            .distinctBy { it.activityInfo.packageName }
            .map { resolveInfo ->
                val pkg = resolveInfo.activityInfo.packageName
                val label = resolveInfo.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                val appInfo = resolveInfo.activityInfo.applicationInfo
                val isSys = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val iconBitmap = runCatching {
                    drawableToBitmap(resolveInfo.loadIcon(pm), 96).asImageBitmap()
                }.getOrNull()
                InstalledApp(
                    packageName = pkg,
                    label = label,
                    className = resolveInfo.activityInfo.name,
                    isSystemApp = isSys,
                    icon = iconBitmap
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bmp
    }

    fun launchAndroidApp(context: Context, packageName: String): Boolean {
        return runCatching {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or
                    Intent.FLAG_ACTIVITY_MULTIPLE_TASK
            )

            val options = android.app.ActivityOptions.makeBasic()
            val dm = context.resources.displayMetrics
            val w = (dm.widthPixels * 0.72f).toInt().coerceAtLeast(640)
            val h = (dm.heightPixels * 0.78f).toInt().coerceAtLeast(400)
            val left = (dm.widthPixels - w) / 2
            val top = (dm.heightPixels - h) / 2
            options.launchBounds = android.graphics.Rect(left, top, left + w, top + h)

            // Request Android freeform windowing mode (WINDOWING_MODE_FREEFORM = 5) on devices that support it
            runCatching {
                val method = options.javaClass.getMethod("setLaunchWindowingMode", Int::class.javaPrimitiveType)
                method.invoke(options, 5)
            }

            context.startActivity(intent, options.toBundle())
            true
        }.getOrElse {
            runCatching {
                val fallback = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun openSystemSettings(context: Context, action: String) {
        runCatching {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openWifiPanel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                context.startActivity(
                    Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                return
            }
        }
        openSystemSettings(context, Settings.ACTION_WIFI_SETTINGS)
    }

    fun openBluetoothSettings(context: Context) {
        openSystemSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS)
    }

    fun openHomeLauncherSettings(context: Context) {
        openSystemSettings(context, Settings.ACTION_HOME_SETTINGS)
    }

    fun openWriteSettingsPermission(context: Context) {
        runCatching {
            val intent = Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun toggleWifiOrOpenPanel(context: Context): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            openWifiPanel(context)
            "Opened Android Wi-Fi quick panel"
        } else {
            runCatching {
                @Suppress("DEPRECATION")
                val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                @Suppress("DEPRECATION")
                val next = !wm.isWifiEnabled
                @Suppress("DEPRECATION")
                wm.isWifiEnabled = next
                if (next) "Wi-Fi turned on" else "Wi-Fi turned off"
            }.getOrElse {
                openWifiPanel(context)
                "Opened Wi-Fi settings"
            }
        }
    }

    fun setVolumePercent(context: Context, percent: Int) {
        runCatching {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val maxVol = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = ((percent.coerceIn(0, 100) / 100f) * maxVol).toInt()
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun applyBrightness(activity: Activity?, percent: Int) {
        val clamped = percent.coerceIn(5, 100)
        activity?.let { act ->
            val lp = act.window.attributes
            lp.screenBrightness = clamped / 100f
            act.window.attributes = lp
        }
        if (Settings.System.canWrite(activity ?: return)) {
            runCatching {
                val value = ((clamped / 100f) * 255).toInt().coerceIn(12, 255)
                Settings.System.putInt(
                    activity.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    value
                )
            }
        }
    }

    fun openDisplaySettings(context: Context) {
        openSystemSettings(context, Settings.ACTION_DISPLAY_SETTINGS)
    }

    fun isSystemAutoRotateEnabled(context: Context): Boolean {
        return runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1) == 1
        }.getOrDefault(true)
    }

    /**
     * Applies global device rotation when the user has granted WRITE_SETTINGS permission:
     * - PC Mode ON -> disables auto-rotate and locks system USER_ROTATION to landscape (90 deg)
     * - PC Mode OFF (Phone Mode) -> restores global auto-rotate and portrait default
     */
    fun applySystemRotationForMode(context: Context, isPcMode: Boolean): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            if (isPcMode) {
                Settings.System.putInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0)
                Settings.System.putInt(context.contentResolver, Settings.System.USER_ROTATION, android.view.Surface.ROTATION_90)
            } else {
                Settings.System.putInt(context.contentResolver, Settings.System.USER_ROTATION, android.view.Surface.ROTATION_0)
                Settings.System.putInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1)
            }
            true
        }.getOrDefault(false)
    }

    fun applyOrientation(activity: Activity?, mode: OrientationMode) {
        activity?.requestedOrientation = when (mode) {
            OrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            OrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_FULL_USER
            OrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
        }
    }

    fun readDeviceTelemetry(context: Context, currentBrightness: Int): DeviceTelemetry {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNet = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(activeNet)
        val isOnline = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        val wifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val wifiEnabled = runCatching { wm?.isWifiEnabled == true }.getOrDefault(wifiConnected)
        val wifiName = when {
            wifiConnected -> "Wi-Fi Connected"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Mobile Data"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
            wifiEnabled -> "Wi-Fi On"
            else -> "Disconnected"
        }

        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val btEnabled = runCatching { btManager?.adapter?.isEnabled == true }.getOrDefault(false)

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPercent = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 280) ?: 280
        val healthCode = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
        val healthLabel = when (healthCode) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Warm"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Replace"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over voltage"
            else -> "Normal"
        }

        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val curVol = audio?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 5
        val maxVol = (audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val volPercent = (curVol * 100) / maxVol

        val statFs = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val totalStorage = statFs?.totalBytes ?: 0L
        val availStorage = statFs?.availableBytes ?: 0L

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val pm = context.packageManager
        val supportsFreeform = pm.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)

        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val defaultHome = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(homeIntent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        val isDefaultLauncher = defaultHome?.activityInfo?.packageName == context.packageName

        return DeviceTelemetry(
            wifiEnabled = wifiEnabled,
            wifiName = wifiName,
            isOnline = isOnline,
            bluetoothEnabled = btEnabled,
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            batteryTempCelsius = tempTenths / 10f,
            batteryHealthLabel = healthLabel,
            volumePercent = volPercent,
            isMuted = curVol == 0,
            brightnessPercent = currentBrightness,
            hasWriteSettingsPermission = Settings.System.canWrite(context),
            systemAutoRotateEnabled = isSystemAutoRotateEnabled(context),
            totalStorageBytes = totalStorage,
            availableStorageBytes = availStorage,
            totalRamBytes = memInfo.totalMem,
            availableRamBytes = memInfo.availMem,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            cpuAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a",
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            deviceModel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            supportsFreeformMultiWindow = supportsFreeform,
            isDefaultHomeLauncher = isDefaultLauncher,
            uptimeMinutes = SystemClock.elapsedRealtime() / 60_000L
        )
    }

    fun listAppRealFiles(context: Context): List<FileNode> {
        val result = mutableListOf<FileNode>()
        val roots = listOfNotNull(
            context.filesDir,
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        )
        roots.forEach { dir ->
            val children = dir.listFiles().orEmpty()
            children.forEach { file ->
                result.add(
                    FileNode(
                        id = "real_${file.absolutePath.hashCode()}",
                        name = file.name,
                        path = "C:\\Phone\\${dir.name}\\${file.name}",
                        parentPath = "C:\\${dir.name.replaceFirstChar { it.uppercase() }}",
                        isFolder = file.isDirectory,
                        sizeBytes = if (file.isFile) file.length() else 0L,
                        modifiedAt = file.lastModified(),
                        isRealFile = true,
                        realAbsolutePath = file.absolutePath
                    )
                )
            }
        }
        return result
    }

    fun createAppFolder(context: Context, folderName: String): Boolean {
        return runCatching {
            val dir = File(context.filesDir, folderName.trim())
            if (!dir.exists()) dir.mkdirs() else true
        }.getOrDefault(false)
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = 1024.0
        val mb = kb * 1024
        val gb = mb * 1024
        return when {
            bytes >= gb -> String.format("%.1f GB", bytes / gb)
            bytes >= mb -> String.format("%.1f MB", bytes / mb)
            bytes >= kb -> String.format("%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }
}
