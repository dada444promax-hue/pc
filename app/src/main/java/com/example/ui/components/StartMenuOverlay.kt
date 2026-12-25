package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.ui.model.InstalledApp
import com.example.ui.model.WindowAppType
import com.example.ui.system.SystemControllers
import com.example.ui.theme.LocalFluentColors

@Composable
fun StartMenuOverlay(
    searchQuery: String,
    startMenuTab: Int,
    installedApps: List<InstalledApp>,
    isLoadingApps: Boolean,
    deviceModel: String,
    onSearchChange: (String) -> Unit,
    onTabChange: (Int) -> Unit,
    onOpenBuiltInApp: (WindowAppType) -> Unit,
    onLaunchInstalledApp: (InstalledApp) -> Unit,
    onRefreshApps: () -> Unit,
    onLockClick: () -> Unit,
    onRestartDesktop: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fluent = LocalFluentColors.current
    val context = LocalContext.current
    var showPowerPopover by remember { mutableStateOf(false) }

    val builtInApps = remember {
        listOf(
            WindowAppType.FILE_EXPLORER,
            WindowAppType.BROWSER,
            WindowAppType.THIS_PC,
            WindowAppType.SETTINGS,
            WindowAppType.NOTEPAD,
            WindowAppType.CALCULATOR,
            WindowAppType.RECYCLE_BIN,
            WindowAppType.TASK_MANAGER
        )
    }

    val filteredBuiltIn = remember(searchQuery) {
        if (searchQuery.isBlank()) builtInApps
        else builtInApps.filter { it.title.contains(searchQuery, ignoreCase = true) }
    }

    val filteredInstalled = remember(searchQuery, installedApps) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter {
            it.label.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth(0.68f)
            .height(292.dp)
            .shadow(20.dp, shape, ambientColor = fluent.shadowColor, spotColor = fluent.shadowColor)
            .clip(shape)
            .background(fluent.glassSurface)
            .border(0.8.dp, fluent.borderStrong, shape)
            .testTag("start_menu_overlay")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(fluent.cardBg)
                    .border(1.dp, fluent.borderStrong, RoundedCornerShape(19.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search apps",
                    tint = fluent.accent,
                    modifier = Modifier.size(18.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search apps, settings, and files...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = fluent.textMuted
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = fluent.textPrimary),
                        cursorBrush = SolidColor(fluent.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_menu_search_input")
                    )
                }
            }

            // Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                if (searchQuery.isNotBlank()) {
                    // Instant Search Results
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        if (filteredBuiltIn.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Desktop Apps",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = fluent.textMuted,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            items(filteredBuiltIn, key = { "b_${it.name}" }) { type ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenBuiltInApp(type) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = appIconFor(type),
                                        contentDescription = type.title,
                                        tint = appTintFor(type),
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(type.title, style = MaterialTheme.typography.bodyMedium, color = fluent.textPrimary)
                                        Text("Built-in window app", style = MaterialTheme.typography.labelSmall, color = fluent.textMuted)
                                    }
                                }
                            }
                        }

                        if (filteredInstalled.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Installed Android Apps (${filteredInstalled.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = fluent.textMuted,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                )
                            }
                            items(filteredInstalled, key = { "i_${it.packageName}" }) { app ->
                                InstalledAppRow(app = app, onClick = { onLaunchInstalledApp(app) })
                            }
                        }

                        if (filteredBuiltIn.isEmpty() && filteredInstalled.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No apps found for \"$searchQuery\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = fluent.textMuted
                                    )
                                }
                            }
                        }
                    }
                } else if (startMenuTab == 0) {
                    // Pinned Desktop & Quick Android Apps View
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pinned",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = fluent.textPrimary
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(fluent.cardBg)
                                    .clickable { onTabChange(1) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("start_all_apps_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "All apps (${installedApps.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fluent.textPrimary
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = "All apps",
                                    tint = fluent.textPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(builtInApps, key = { it.name }) { type ->
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenBuiltInApp(type) }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(appTintFor(type).copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = appIconFor(type),
                                            contentDescription = type.title,
                                            tint = appTintFor(type),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = type.title.replace("Edge ", ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fluent.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        // Installed Android Apps preview strip
                        if (installedApps.isNotEmpty()) {
                            Text(
                                text = "Installed Apps",
                                style = MaterialTheme.typography.labelMedium,
                                color = fluent.textSecondary,
                                modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                installedApps.take(5).forEach { app ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onLaunchInstalledApp(app) }
                                            .padding(vertical = 4.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        AppIconOrFallback(app = app, sizeDp = 28)
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = fluent.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Full Alphabetical Installed Apps List
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "All Installed Apps (${installedApps.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = fluent.textPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(fluent.cardBg)
                                        .clickable(onClick = onRefreshApps)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Outlined.Refresh, contentDescription = "Refresh", tint = fluent.textPrimary, modifier = Modifier.size(13.dp))
                                    Text("Refresh", style = MaterialTheme.typography.labelSmall, color = fluent.textPrimary)
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(fluent.cardBg)
                                        .clickable { onTabChange(0) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = fluent.textPrimary, modifier = Modifier.size(13.dp))
                                    Text("Back", style = MaterialTheme.typography.labelSmall, color = fluent.textPrimary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (isLoadingApps) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = fluent.accent, modifier = Modifier.size(28.dp))
                            }
                        } else if (installedApps.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "No external launchable apps detected.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = fluent.textMuted
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                contentPadding = PaddingValues(bottom = 8.dp)
                            ) {
                                items(installedApps, key = { it.packageName }) { app ->
                                    InstalledAppRow(app = app, onClick = { onLaunchInstalledApp(app) })
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Footer Bar (Profile + Quick Settings/Explorer + Power Menu)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .background(fluent.windowHeaderActive.copy(alpha = 0.85f))
                    .border(width = 1.dp, color = fluent.border)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenBuiltInApp(WindowAppType.THIS_PC) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(fluent.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "PC",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = fluent.onAccent
                        )
                    }
                    Text(
                        text = deviceModel,
                        style = MaterialTheme.typography.labelMedium,
                        color = fluent.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenBuiltInApp(WindowAppType.FILE_EXPLORER) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = appIconFor(WindowAppType.FILE_EXPLORER),
                            contentDescription = "File Explorer",
                            tint = fluent.textPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenBuiltInApp(WindowAppType.SETTINGS) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            tint = fluent.textPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Box {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showPowerPopover = !showPowerPopover }
                                .testTag("start_power_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PowerSettingsNew,
                                contentDescription = "Power menu",
                                tint = fluent.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (showPowerPopover) {
                            Popup(
                                alignment = Alignment.BottomEnd,
                                onDismissRequest = { showPowerPopover = false },
                                properties = PopupProperties(focusable = true)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = fluent.glassSurface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, fluent.borderStrong),
                                    shadowElevation = 16.dp,
                                    modifier = Modifier.padding(bottom = 44.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.width(196.dp).padding(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        PowerMenuItem(Icons.Outlined.Lock, "Lock Desktop") {
                                            showPowerPopover = false
                                            onLockClick()
                                        }
                                        PowerMenuItem(Icons.Outlined.Refresh, "Restart Workspace") {
                                            showPowerPopover = false
                                            onRestartDesktop()
                                        }
                                        PowerMenuItem(Icons.Outlined.Home, "Default Home Settings") {
                                            showPowerPopover = false
                                            onDismiss()
                                            SystemControllers.openHomeLauncherSettings(context)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstalledAppRow(
    app: InstalledApp,
    onClick: () -> Unit
) {
    val fluent = LocalFluentColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AppIconOrFallback(app = app, sizeDp = 28)
        Column(Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyMedium,
                color = fluent.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (app.isSystemApp) "System app" else "Android app",
                style = MaterialTheme.typography.labelSmall,
                color = fluent.textMuted
            )
        }
    }
}

@Composable
fun AppIconOrFallback(app: InstalledApp, sizeDp: Int) {
    val fluent = LocalFluentColors.current
    if (app.icon != null) {
        Image(
            bitmap = app.icon,
            contentDescription = app.label,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(7.dp))
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(fluent.accentSubtle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Android,
                contentDescription = app.label,
                tint = fluent.accent,
                modifier = Modifier.size((sizeDp * 0.65f).dp)
            )
        }
    }
}

@Composable
private fun PowerMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val fluent = LocalFluentColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = label, tint = fluent.textPrimary, modifier = Modifier.size(16.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = fluent.textPrimary)
    }
}
