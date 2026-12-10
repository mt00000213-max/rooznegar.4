package com.rooznegar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooznegar.app.model.NotebookEntry

@Composable
fun NotebooksDialog(
    notebooks: List<NotebookEntry>,
    onSaveNotebook: (NotebookEntry) -> Unit,
    onDeleteNotebook: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var editingNotebook by remember { mutableStateOf<NotebookEntry?>(null) }
    var draftTitle by remember { mutableStateOf("") }
    var draftContent by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (editingNotebook != null) {
                    IconButton(onClick = { editingNotebook = null }) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "بازگشت")
                    }
                    Text("ویرایش دفترچه", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                } else {
                    Text("دفترچه‌های یادداشت", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    IconButton(onClick = {
                        val fresh = NotebookEntry(title = "یادداشت جدید")
                        editingNotebook = fresh
                        draftTitle = ""
                        draftContent = ""
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "دفترچه جدید")
                    }
                }
            }
        },
        text = {
            if (editingNotebook != null) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        label = { Text("عنوان دفترچه") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draftContent,
                        onValueChange = { draftContent = it },
                        label = { Text("متن یادداشت...") },
                        minLines = 6,
                        maxLines = 12,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                if (notebooks.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                        Text("هنوز دفترچه‌ای نساخته‌اید؛ + را بزنید", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(notebooks, key = { it.id }) { nb ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    editingNotebook = nb
                                    draftTitle = nb.title
                                    draftContent = nb.content
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(nb.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (nb.content.isNotBlank()) {
                                            Text(nb.content, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteNotebook(nb.id) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (editingNotebook != null) {
                Button(onClick = {
                    val nb = editingNotebook!!
                    onSaveNotebook(nb.copy(title = draftTitle.ifBlank { "بدون عنوان" }, content = draftContent))
                    editingNotebook = null
                }) { Text("ذخیره") }
            } else {
                Button(onClick = onDismiss) { Text("بستن") }
            }
        },
        dismissButton = {
            if (editingNotebook != null) {
                TextButton(onClick = { editingNotebook = null }) { Text("لغو") }
            }
        }
    )
}
