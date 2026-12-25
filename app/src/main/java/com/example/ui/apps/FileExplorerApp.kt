package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.model.DeviceTelemetry
import com.example.ui.model.FileNode
import com.example.ui.system.SystemControllers
import com.example.ui.theme.LocalFluentColors
import com.example.ui.theme.WinDriveBlue
import com.example.ui.theme.WinFolderAmber

@Composable
fun FileExplorerApp(
    initialPath: String?,
    files: List<FileNode>,
    telemetry: DeviceTelemetry,
    recycleBinCount: Int,
    onCreateFolder: (parentPath: String, name: String) -> Unit,
    onCreateNote: (parentPath: String, title: String) -> Unit,
    onOpenFile: (FileNode) -> Unit,
    onDeleteFile: (FileNode) -> Unit,
    onOpenRecycleBin: () -> Unit
) {
    val fluent = LocalFluentColors.current
    var currentPath by remember { mutableStateOf(initialPath ?: "C:\\Documents") }
    var searchQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(true) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newItemName by remember { mutableStateOf("") }
    var dialogIsFolder by remember { mutableStateOf(true) }

    val quickAccess = listOf(
        Triple("This PC", "THIS_PC", Icons.Outlined.Computer),
        Triple("Desktop", "C:\\Desktop", Icons.Outlined.DesktopWindows),
        Triple("Documents", "C:\\Documents", Icons.Outlined.Description),
        Triple("Downloads", "C:\\Downloads", Icons.Outlined.Download),
        Triple("Pictures", "C:\\Pictures", Icons.Outlined.Image)
    )

    val visibleItems = remember(files, currentPath, searchQuery) {
        if (searchQuery.isNotBlank()) {
            files.filter { it.name.contains(searchQuery, ignoreCase = true) }
        } else {
            files.filter { it.parentPath.equals(currentPath, ignoreCase = true) }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Command Ribbon Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(fluent.windowHeaderActive.copy(alpha = 0.55f))
                .border(width = 0.5.dp, color = fluent.border)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ToolbarChip(Icons.Outlined.CreateNewFolder, "New Folder") {
                dialogIsFolder = true
                newItemName = ""
                showNewFolderDialog = true
            }
            ToolbarChip(Icons.Outlined.NoteAdd, "New Note") {
                dialogIsFolder = false
                newItemName = ""
                showNewFolderDialog = true
            }
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isGridView) fluent.cardHover else fluent.cardBg)
                    .clickable { isGridView = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.GridView, contentDescription = "Grid view", tint = fluent.textPrimary, modifier = Modifier.size(16.dp))
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (!isGridView) fluent.cardHover else fluent.cardBg)
                    .clickable { isGridView = false },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Outlined.FormatListBulleted, contentDescription = "List view", tint = fluent.textPrimary, modifier = Modifier.size(16.dp))
            }
        }

        // Address & Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        if (currentPath.count { it == '\\' } > 1) {
                            currentPath = currentPath.substringBeforeLast('\\')
                        } else {
                            currentPath = "THIS_PC"
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = fluent.textSecondary, modifier = Modifier.size(16.dp))
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { currentPath = "THIS_PC" },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.ArrowUpward, contentDescription = "Up", tint = fluent.textSecondary, modifier = Modifier.size(16.dp))
            }

            // Breadcrumb Path Pill
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(fluent.cardBg)
                    .border(1.dp, fluent.border, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Folder, contentDescription = null, tint = WinFolderAmber, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (currentPath == "THIS_PC") "This PC" else currentPath.replace("\\", "  ›  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = fluent.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Search Box
            Row(
                modifier = Modifier
                    .width(156.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(fluent.cardBg)
                    .border(1.dp, fluent.border, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Search, contentDescription = "Search files", tint = fluent.textMuted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Box(Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text("Search", style = MaterialTheme.typography.bodySmall, color = fluent.textMuted)
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = fluent.textPrimary),
                        cursorBrush = SolidColor(fluent.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Split Sidebar + Content Pane
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Left Navigation Sidebar
            Column(
                modifier = Modifier
                    .width(148.dp)
                    .fillMaxHeight()
                    .border(width = 0.5.dp, color = fluent.border)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                quickAccess.forEach { (label, path, icon) ->
                    val selected = currentPath == path && searchQuery.isBlank()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) fluent.accentSubtle else fluent.cardBg.copy(alpha = 0f))
                            .clickable {
                                searchQuery = ""
                                currentPath = path
                            }
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) fluent.accent else fluent.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) fluent.textPrimary else fluent.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenRecycleBin)
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Recycle Bin", tint = fluent.textMuted, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Recycle ($recycleBinCount)",
                        style = MaterialTheme.typography.labelSmall,
                        color = fluent.textMuted,
                        maxLines = 1
                    )
                }
            }

            // Right Files / Drives Pane
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(12.dp)
            ) {
                if (currentPath == "THIS_PC" && searchQuery.isBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Devices and drives",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = fluent.textPrimary
                        )
                        val total = telemetry.totalStorageBytes.coerceAtLeast(1L)
                        val used = (telemetry.totalStorageBytes - telemetry.availableStorageBytes).coerceAtLeast(0L)
                        val progress = (used.toFloat() / total.toFloat()).coerceIn(0f, 1f)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(fluent.cardBg)
                                .border(1.dp, fluent.border, RoundedCornerShape(10.dp))
                                .clickable { currentPath = "C:\\Documents" }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Outlined.Storage, contentDescription = "Local Disk", tint = WinDriveBlue, modifier = Modifier.size(34.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Local Disk (C:) Phone Storage", style = MaterialTheme.typography.labelLarge, color = fluent.textPrimary)
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = if (progress > 0.9f) MaterialTheme.colorScheme.error else fluent.accent,
                                    trackColor = fluent.borderStrong,
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                                )
                                Text(
                                    text = "${SystemControllers.formatBytes(telemetry.availableStorageBytes)} free of ${SystemControllers.formatBytes(telemetry.totalStorageBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fluent.textSecondary
                                )
                            }
                        }
                    }
                } else if (visibleItems.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.Folder, contentDescription = null, tint = fluent.textMuted, modifier = Modifier.size(40.dp))
                            Text(
                                text = "This folder is empty.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = fluent.textMuted
                            )
                        }
                    }
                } else if (isGridView) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(visibleItems, key = { it.id }) { item ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(fluent.cardBg)
                                    .border(1.dp, fluent.border, RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (item.isFolder) currentPath = item.path else onOpenFile(item)
                                    }
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (item.isFolder) Icons.Outlined.Folder else Icons.Outlined.Description,
                                    contentDescription = item.name,
                                    tint = if (item.isFolder) WinFolderAmber else fluent.accent,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fluent.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete ${item.name}",
                                    tint = fluent.textMuted,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onDeleteFile(item) }
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(visibleItems, key = { it.id }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(fluent.cardBg)
                                    .clickable {
                                        if (item.isFolder) currentPath = item.path else onOpenFile(item)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (item.isFolder) Icons.Outlined.Folder else Icons.Outlined.Description,
                                    contentDescription = item.name,
                                    tint = if (item.isFolder) WinFolderAmber else fluent.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(item.name, style = MaterialTheme.typography.bodySmall, color = fluent.textPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (item.isFolder) "Folder" else SystemControllers.formatBytes(item.sizeBytes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fluent.textMuted
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onDeleteFile(item) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Move to Recycle Bin", tint = fluent.textMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text(if (dialogIsFolder) "Create New Folder" else "Create New Text Note") },
            text = {
                OutlinedTextField(
                    value = newItemName,
                    onValueChange = { newItemName = it },
                    label = { Text(if (dialogIsFolder) "Folder name" else "File name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val targetParent = if (currentPath == "THIS_PC") "C:\\Documents" else currentPath
                        if (dialogIsFolder) {
                            onCreateFolder(targetParent, newItemName)
                        } else {
                            onCreateNote(targetParent, newItemName)
                        }
                        showNewFolderDialog = false
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ToolbarChip(icon: ImageVector, label: String, onClick: () -> Unit) {
    val fluent = LocalFluentColors.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(fluent.cardBg)
            .border(1.dp, fluent.border, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = label, tint = fluent.accent, modifier = Modifier.size(15.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = fluent.textPrimary)
    }
}
