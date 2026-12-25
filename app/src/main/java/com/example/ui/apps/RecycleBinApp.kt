package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.ui.model.RecycleItem
import com.example.ui.theme.LocalFluentColors
import com.example.ui.theme.WinDanger
import com.example.ui.theme.WinFolderAmber

@Composable
fun RecycleBinApp(
    items: List<RecycleItem>,
    onRestore: (RecycleItem) -> Unit,
    onRestoreAll: () -> Unit,
    onDeletePermanently: (RecycleItem) -> Unit,
    onEmptyAll: () -> Unit
) {
    val fluent = LocalFluentColors.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(fluent.windowHeaderActive.copy(alpha = 0.55f))
                .border(width = 0.5.dp, color = fluent.border)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onRestoreAll,
                enabled = items.isNotEmpty(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Outlined.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Restore all", style = MaterialTheme.typography.labelSmall)
            }
            Button(
                onClick = onEmptyAll,
                enabled = items.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = WinDanger),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Outlined.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Empty Recycle Bin", style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.weight(1f))
            Text("${items.size} item(s)", style = MaterialTheme.typography.labelSmall, color = fluent.textMuted)
        }

        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = fluent.textMuted, modifier = Modifier.size(48.dp))
                    Text("Recycle Bin is empty", style = MaterialTheme.typography.titleSmall, color = fluent.textSecondary)
                    Text("Deleted folders and notes from File Explorer appear here.", style = MaterialTheme.typography.bodySmall, color = fluent.textMuted)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(fluent.cardBg)
                            .border(1.dp, fluent.border, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isFolder) Icons.Outlined.Folder else Icons.Outlined.Description,
                            contentDescription = item.originalName,
                            tint = if (item.isFolder) WinFolderAmber else fluent.accent,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(item.originalName, style = MaterialTheme.typography.labelLarge, color = fluent.textPrimary)
                            Text("Original location: ${item.originalParentPath}", style = MaterialTheme.typography.labelSmall, color = fluent.textMuted)
                        }
                        IconButton(onClick = { onRestore(item) }) {
                            Icon(Icons.Outlined.RestoreFromTrash, contentDescription = "Restore ${item.originalName}", tint = fluent.accent, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { onDeletePermanently(item) }) {
                            Icon(Icons.Outlined.DeleteForever, contentDescription = "Delete permanently", tint = WinDanger, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}
