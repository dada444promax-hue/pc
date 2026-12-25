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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ClearAll
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.example.ui.model.NoteEntry
import com.example.ui.theme.LocalFluentColors

@Composable
fun NotepadApp(
    note: NoteEntry,
    onSave: (id: String, title: String, content: String) -> Unit
) {
    val fluent = LocalFluentColors.current
    var title by remember(note.id) { mutableStateOf(note.title) }
    var text by remember(note.id) { mutableStateOf(note.content) }

    val wordCount = remember(text) {
        if (text.isBlank()) 0 else text.trim().split(Regex("\\s+")).size
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(fluent.windowHeaderActive.copy(alpha = 0.55f))
                .border(width = 0.5.dp, color = fluent.border)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleSmall.copy(color = fluent.textPrimary),
                cursorBrush = SolidColor(fluent.accent),
                modifier = Modifier
                    .weight(1f)
                    .background(fluent.cardBg, RoundedCornerShape(6.dp))
                    .border(1.dp, fluent.border, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            )
            OutlinedButton(onClick = { text = "" }, shape = RoundedCornerShape(6.dp)) {
                Icon(Icons.Outlined.ClearAll, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Clear", style = MaterialTheme.typography.labelSmall)
            }
            Button(
                onClick = { onSave(note.id, title, text) },
                colors = ButtonDefaults.buttonColors(containerColor = fluent.accent, contentColor = fluent.onAccent),
                shape = RoundedCornerShape(6.dp)
            ) {
                Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Save", style = MaterialTheme.typography.labelSmall)
            }
        }

        // Main Editor Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            if (text.isEmpty()) {
                Text(
                    text = "Start typing your note...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = fluent.textMuted
                )
            }
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = fluent.textPrimary),
                cursorBrush = SolidColor(fluent.accent),
                modifier = Modifier.fillMaxSize()
            )
        }

        // Status Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(fluent.windowHeaderActive.copy(alpha = 0.45f))
                .border(width = 0.5.dp, color = fluent.border)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("$wordCount words  •  ${text.length} characters", style = MaterialTheme.typography.labelSmall, color = fluent.textMuted)
            Text("UTF-8  •  Saved locally", style = MaterialTheme.typography.labelSmall, color = fluent.textMuted)
        }
    }
}
