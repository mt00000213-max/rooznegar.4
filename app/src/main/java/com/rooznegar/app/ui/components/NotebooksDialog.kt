package com.rooznegar.app.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.NotebookEntry
import java.util.Calendar
import java.util.UUID

private val notebookAccentColors = listOf(
    0xFF9C5A3CL, // Terracotta
    0xFF567360L, // Sage
    0xFF1F324DL, // Navy
    0xFF9E5B69L, // Dusty Rose
    0xFF6B5B8CL, // Lavender
    0xFFD99A4EL  // Amber
)

private val paperTintColors = listOf(
    0x00000000L to "ساده",
    0xFFFBF3E4L to "کاهی",
    0xFFEDF4EEL to "مریم‌گلی",
    0xFFEDF2F8L to "مه‌آلود",
    0xFFF8EDF0L to "رز لطیف"
)

private fun currentTimeText(): String {
    val cal = Calendar.getInstance()
    return "%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
}

private fun formatNoteStamp(entry: NotebookEntry): String {
    val datePart = CalendarDate.fromKey(entry.createdDateKey)?.let { TripleCalendar.formatJalaliShort(it) } ?: ""
    val timePart = entry.createdTimeText.takeIf { it.isNotBlank() }?.let { TripleCalendar.toPersianDigits(it) } ?: ""
    return listOf(datePart, timePart).filter { it.isNotBlank() }.joinToString(" • ")
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotebooksDialog(
    notebooks: List<NotebookEntry>,
    onSaveNotebook: (NotebookEntry) -> Unit,
    onDeleteNotebook: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var editingNotebook by remember { mutableStateOf<NotebookEntry?>(null) }
    var isNewNote by remember { mutableStateOf(false) }
    var draftTitle by remember { mutableStateOf("") }
    var draftContent by remember { mutableStateOf("") }
    var draftColor by remember { mutableLongStateOf(notebookAccentColors.first()) }
    var draftTint by remember { mutableLongStateOf(0L) }
    var draftTag by remember { mutableStateOf("") }
    var draftIsChecklist by remember { mutableStateOf(false) }
    var draftIsPinned by remember { mutableStateOf(false) }
    var draftIsArchived by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var showArchived by remember { mutableStateOf(false) }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var gridView by remember { mutableStateOf(true) }
    var selectMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var showBatchDeleteConfirm by remember { mutableStateOf(false) }
    var showBatchTagDialog by remember { mutableStateOf(false) }
    var batchTagDraft by remember { mutableStateOf("") }

    val allTags = remember(notebooks) {
        notebooks.mapNotNull { it.tag.trim().takeIf { t -> t.isNotBlank() } }.distinct().sorted()
    }

    val filteredNotebooks = remember(notebooks, searchQuery, showArchived, selectedTag) {
        notebooks
            .filter { it.isArchived == showArchived }
            .filter { selectedTag == null || it.tag.trim() == selectedTag }
            .filter {
                searchQuery.isBlank() ||
                    it.title.contains(searchQuery, ignoreCase = true) ||
                    it.content.contains(searchQuery, ignoreCase = true) ||
                    it.tag.contains(searchQuery, ignoreCase = true)
            }
            .sortedWith(compareByDescending<NotebookEntry> { it.isPinned }.thenByDescending { it.updatedAt })
    }

    fun openEditor(entry: NotebookEntry?, checklist: Boolean = false) {
        if (entry == null) {
            isNewNote = true
            val today = TripleCalendar.todayJalali()
            val fresh = NotebookEntry(
                id = UUID.randomUUID().toString(),
                title = "",
                content = if (checklist) "☐ " else "",
                colorHex = notebookAccentColors.first(),
                isChecklist = checklist,
                createdAt = System.currentTimeMillis(),
                createdDateKey = today.toKey(),
                createdTimeText = currentTimeText(),
                updatedAt = System.currentTimeMillis()
            )
            editingNotebook = fresh
            draftTitle = ""
            draftContent = fresh.content
            draftColor = fresh.colorHex
            draftTint = 0L
            draftTag = ""
            draftIsChecklist = checklist
            draftIsPinned = false
            draftIsArchived = false
        } else {
            isNewNote = false
            editingNotebook = entry
            draftTitle = entry.title
            draftContent = entry.content
            draftColor = entry.colorHex
            draftTint = entry.paperTintHex
            draftTag = entry.tag
            draftIsChecklist = entry.isChecklist
            draftIsPinned = entry.isPinned
            draftIsArchived = entry.isArchived
        }
    }

    fun saveAndCloseEditor() {
        val base = editingNotebook ?: return
        val cleanTitle = draftTitle.trim()
        val cleanContent = draftContent.trim()
        if (cleanTitle.isNotBlank() || cleanContent.isNotBlank()) {
            val now = System.currentTimeMillis()
            val createdDk = base.createdDateKey.ifBlank { TripleCalendar.todayJalali().toKey() }
            val createdTt = base.createdTimeText.ifBlank { currentTimeText() }
            onSaveNotebook(
                base.copy(
                    title = cleanTitle.ifBlank { "یادداشت بدون عنوان" },
                    content = draftContent,
                    colorHex = draftColor,
                    paperTintHex = draftTint,
                    tag = draftTag.trim(),
                    isChecklist = draftIsChecklist,
                    isPinned = draftIsPinned,
                    isArchived = draftIsArchived,
                    createdDateKey = createdDk,
                    createdTimeText = createdTt,
                    updatedAt = now
                )
            )
        }
        editingNotebook = null
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                if (editingNotebook != null) {
                    val base = editingNotebook!!
                    val wordCount = draftContent.trim().split(Regex("\\s+")).count { it.isNotBlank() }
                    val baseBg = if (draftTint != 0L) Color(draftTint) else MaterialTheme.colorScheme.background
                    val bgColor = baseBg
                    val accentTintBg = Color(draftColor).copy(alpha = 0.08f)
                    val onBgColor = if (draftTint != 0L) Color(0xFF221C17) else MaterialTheme.colorScheme.onSurface
                    val mutedOnBg = if (draftTint != 0L) Color(0xFF6B5D51) else MaterialTheme.colorScheme.onSurfaceVariant
                    val editorScroll = rememberScrollState()
                    val imeBottomPx = WindowInsets.ime.getBottom(LocalDensity.current)
                    LaunchedEffect(imeBottomPx, draftContent.length) {
                        if (imeBottomPx > 0 || draftContent.length > 40) {
                            kotlinx.coroutines.delay(80)
                            editorScroll.animateScrollTo(editorScroll.maxValue)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(bgColor)
                            .background(accentTintBg)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp)
                    ) {
                        // Top bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { saveAndCloseEditor() }) {
                                Icon(Icons.Default.ArrowForward, contentDescription = "ذخیره و بازگشت", tint = onBgColor)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { draftIsPinned = !draftIsPinned }) {
                                    Icon(
                                        Icons.Default.PushPin,
                                        contentDescription = "سنجاق",
                                        tint = if (draftIsPinned) Color(draftColor) else mutedOnBg,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString("${draftTitle}\n\n${draftContent}"))
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "کپی", tint = mutedOnBg, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${draftTitle}\n\n${draftContent}")
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری یادداشت"))
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "اشتراک", tint = mutedOnBg, modifier = Modifier.size(20.dp))
                                }
                                TextButton(onClick = { saveAndCloseEditor() }) {
                                    Text("ذخیره", fontWeight = FontWeight.Bold, color = Color(draftColor))
                                }
                            }
                        }

                        // Auto Jalali timestamp & word count
                        val stamp = formatNoteStamp(base)
                        val isEdited = !isNewNote && (base.updatedAt - base.createdAt > 60_000L)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                buildString {
                                    if (stamp.isNotBlank()) append(stamp) else append("ثبت‌شده در امروز")
                                    if (isEdited) append("  •  ویرایش‌شده")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = mutedOnBg
                            )
                            Text(
                                "${TripleCalendar.toPersianDigits(wordCount)} کلمه",
                                style = MaterialTheme.typography.labelSmall,
                                color = mutedOnBg
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Style options strip (accent color, paper tint, tag, checklist toggle)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            notebookAccentColors.forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(if (draftColor == hex) 2.5.dp else 0.5.dp, if (draftColor == hex) onBgColor else Color.Transparent, CircleShape)
                                        .clickable { draftColor = hex }
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            paperTintColors.forEach { (hex, lbl) ->
                                FilterChip(
                                    selected = draftTint == hex,
                                    onClick = { draftTint = hex },
                                    label = { Text(lbl, fontSize = 10.sp) }
                                )
                            }
                            FilterChip(
                                selected = draftIsChecklist,
                                onClick = { draftIsChecklist = !draftIsChecklist },
                                label = { Text("چک‌لیست", fontSize = 10.sp) }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Column(modifier = Modifier.weight(1f).verticalScroll(editorScroll)) {
                            OutlinedTextField(
                                value = draftTitle,
                                onValueChange = { draftTitle = it },
                                placeholder = { Text("عنوان یادداشت...", color = mutedOnBg) },
                                textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = onBgColor),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = draftTag,
                                onValueChange = { draftTag = it },
                                placeholder = { Text("برچسب کوتاه (مثلاً: ایده، کتاب، کار)", fontSize = 12.sp, color = mutedOnBg) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.labelMedium.copy(color = Color(draftColor)),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            HorizontalDivider(color = onBgColor.copy(alpha = 0.08f))

                            if (draftIsChecklist) {
                                val lines = draftContent.split("\n").toMutableList()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 8.dp)) {
                                    lines.forEachIndexed { idx, line ->
                                        val trimmed = line.trimStart()
                                        val isCheckItem = trimmed.startsWith("☑") || trimmed.startsWith("☐")
                                        if (isCheckItem) {
                                            val checked = trimmed.startsWith("☑")
                                            val cleanLine = trimmed.removePrefix("☑").removePrefix("☐").trimStart()
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                                Checkbox(
                                                    checked = checked,
                                                    onCheckedChange = { isNow ->
                                                        lines[idx] = (if (isNow) "☑ " else "☐ ") + cleanLine
                                                        draftContent = lines.joinToString("\n")
                                                    }
                                                )
                                                OutlinedTextField(
                                                    value = cleanLine,
                                                    onValueChange = { v ->
                                                        lines[idx] = (if (checked) "☑ " else "☐ ") + v
                                                        draftContent = lines.joinToString("\n")
                                                    },
                                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                        color = if (checked) mutedOnBg else onBgColor,
                                                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                                                    ),
                                                    singleLine = true,
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = Color.Transparent,
                                                        unfocusedBorderColor = Color.Transparent
                                                    ),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (lines.size > 1) {
                                                    IconButton(onClick = {
                                                        lines.removeAt(idx)
                                                        draftContent = lines.joinToString("\n")
                                                    }, modifier = Modifier.size(28.dp)) {
                                                        Icon(Icons.Default.Close, contentDescription = "حذف سطر", tint = mutedOnBg, modifier = Modifier.size(15.dp))
                                                    }
                                                }
                                            }
                                        } else {
                                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                                                OutlinedTextField(
                                                    value = line,
                                                    onValueChange = { v ->
                                                        lines[idx] = v
                                                        draftContent = lines.joinToString("\n")
                                                    },
                                                    placeholder = { Text("متن یادداشت...", color = mutedOnBg) },
                                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                        color = onBgColor,
                                                        lineHeight = 24.sp
                                                    ),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = Color.Transparent,
                                                        unfocusedBorderColor = Color.Transparent
                                                    ),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (lines.size > 1) {
                                                    IconButton(onClick = {
                                                        lines.removeAt(idx)
                                                        draftContent = lines.joinToString("\n")
                                                    }, modifier = Modifier.size(28.dp)) {
                                                        Icon(Icons.Default.Close, contentDescription = "حذف سطر", tint = mutedOnBg, modifier = Modifier.size(15.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = {
                                            draftContent = if (draftContent.isBlank()) "☐ " else "$draftContent\n☐ "
                                        }) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("مورد چک‌لیست")
                                        }
                                        TextButton(onClick = {
                                            draftContent = if (draftContent.isBlank()) "" else "$draftContent\n"
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("خط متن")
                                        }
                                    }
                                }
                            } else {
                                OutlinedTextField(
                                    value = draftContent,
                                    onValueChange = { draftContent = it },
                                    placeholder = { Text("شروع به نوشتن کن...", color = mutedOnBg) },
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        color = onBgColor,
                                        lineHeight = 27.sp
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent
                                    ),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 320.dp)
                                )
                                Spacer(modifier = Modifier.height(120.dp))
                            }
                        }

                        if (!isNewNote) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(onClick = {
                                    draftIsArchived = !draftIsArchived
                                    saveAndCloseEditor()
                                }) {
                                    Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (draftIsArchived) "بازگردانی از آرشیو" else "آرشیو")
                                }
                                TextButton(
                                    onClick = {
                                        onDeleteNotebook(base.id)
                                        editingNotebook = null
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFC25B4A))
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("حذف")
                                }
                            }
                        }
                    }
                } else {
                    // Main Notes Gallery / List Screen
                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selectMode) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(onClick = { selectMode = false; selectedIds = emptySet() }) {
                                        Icon(Icons.Default.Close, contentDescription = "لغو انتخاب")
                                    }
                                    Text(
                                        "${TripleCalendar.toPersianDigits(selectedIds.size)} انتخاب‌شده",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = {
                                        selectedIds = if (selectedIds.size == filteredNotebooks.size) emptySet()
                                        else filteredNotebooks.map { it.id }.toSet()
                                    }) {
                                        Text(
                                            if (selectedIds.size == filteredNotebooks.size && filteredNotebooks.isNotEmpty()) "لغو همه" else "انتخاب همه",
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            } else {
                                Column {
                                    Text(
                                        if (showArchived) "یادداشت‌های آرشیو" else "دفترچه یادداشت",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "${TripleCalendar.toPersianDigits(filteredNotebooks.size)} یادداشت",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (filteredNotebooks.isNotEmpty()) {
                                        TextButton(onClick = { selectMode = true; selectedIds = emptySet() }) {
                                            Text("انتخاب", fontSize = 12.sp)
                                        }
                                    }
                                    IconButton(onClick = { gridView = !gridView }) {
                                        Icon(
                                            if (gridView) Icons.Default.ViewAgenda else Icons.Default.GridView,
                                            contentDescription = "تغییر نما"
                                        )
                                    }
                                    IconButton(onClick = { showArchived = !showArchived; selectMode = false; selectedIds = emptySet() }) {
                                        Icon(
                                            Icons.Default.Inventory2,
                                            contentDescription = "آرشیو",
                                            tint = if (showArchived) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = onDismiss) {
                                        Icon(Icons.Default.Close, contentDescription = "بستن")
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("جستجو در عنوان، متن یا برچسب...", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = if (searchQuery.isNotEmpty()) {
                                { IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp)) } }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus(); keyboardController?.hide() }),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (allTags.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = selectedTag == null,
                                    onClick = { selectedTag = null },
                                    label = { Text("همه", fontSize = 11.sp) }
                                )
                                allTags.forEach { t ->
                                    FilterChip(
                                        selected = selectedTag == t,
                                        onClick = { selectedTag = if (selectedTag == t) null else t },
                                        label = { Text(t, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (selectMode) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val hasSel = selectedIds.isNotEmpty()
                                    val selList = notebooks.filter { it.id in selectedIds }
                                    val allPinned = selList.isNotEmpty() && selList.all { it.isPinned }
                                    TextButton(
                                        enabled = hasSel,
                                        onClick = {
                                            selList.forEach { onSaveNotebook(it.copy(isPinned = !allPinned)) }
                                            selectMode = false; selectedIds = emptySet()
                                        }
                                    ) {
                                        Text(if (allPinned) "بی‌پین" else "پین", fontSize = 11.sp)
                                    }
                                    TextButton(
                                        enabled = hasSel,
                                        onClick = {
                                            selList.forEach { onSaveNotebook(it.copy(isArchived = !showArchived)) }
                                            selectMode = false; selectedIds = emptySet()
                                        }
                                    ) {
                                        Text(if (showArchived) "خروج آرشیو" else "آرشیو", fontSize = 11.sp)
                                    }
                                    TextButton(
                                        enabled = hasSel,
                                        onClick = { batchTagDraft = ""; showBatchTagDialog = true }
                                    ) {
                                        Text("برچسب", fontSize = 11.sp)
                                    }
                                    TextButton(
                                        enabled = hasSel,
                                        onClick = { showBatchDeleteConfirm = true }
                                    ) {
                                        Text("حذف", fontSize = 11.sp, color = Color(0xFFC25B4A), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { openEditor(null, checklist = false) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("یادداشت جدید")
                                }
                                FilledTonalButton(
                                    onClick = { openEditor(null, checklist = true) },
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.CheckBox, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("چک‌لیست")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (filteredNotebooks.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        if (showArchived) "آرشیو خالی است" else "هنوز یادداشتی ننوشته‌ای",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else if (gridView) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(filteredNotebooks.chunked(2)) { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { entry ->
                                            ModernNoteCard(
                                                entry = entry,
                                                modifier = Modifier.weight(1f),
                                                isSelected = entry.id in selectedIds,
                                                selectMode = selectMode,
                                                onClick = {
                                                    if (selectMode) {
                                                        selectedIds = if (entry.id in selectedIds) selectedIds - entry.id else selectedIds + entry.id
                                                    } else openEditor(entry)
                                                },
                                                onLongClick = {
                                                    selectMode = true
                                                    selectedIds = selectedIds + entry.id
                                                },
                                                onToggleChecklistLine = { lineIdx ->
                                                    val ls = entry.content.split("\n").toMutableList()
                                                    if (lineIdx in ls.indices) {
                                                        val l = ls[lineIdx]
                                                        val chk = l.trimStart().startsWith("☑")
                                                        val clean = l.trimStart().removePrefix("☑").removePrefix("☐").trimStart()
                                                        ls[lineIdx] = (if (chk) "☐ " else "☑ ") + clean
                                                        onSaveNotebook(entry.copy(content = ls.joinToString("\n"), updatedAt = System.currentTimeMillis()))
                                                    }
                                                }
                                            )
                                        }
                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(filteredNotebooks, key = { it.id }) { entry ->
                                    ModernNoteCard(
                                        entry = entry,
                                        modifier = Modifier.fillMaxWidth(),
                                        isSelected = entry.id in selectedIds,
                                        selectMode = selectMode,
                                        onClick = {
                                            if (selectMode) {
                                                selectedIds = if (entry.id in selectedIds) selectedIds - entry.id else selectedIds + entry.id
                                            } else openEditor(entry)
                                        },
                                        onLongClick = {
                                            selectMode = true
                                            selectedIds = selectedIds + entry.id
                                        },
                                        onToggleChecklistLine = { lineIdx ->
                                            val ls = entry.content.split("\n").toMutableList()
                                            if (lineIdx in ls.indices) {
                                                val l = ls[lineIdx]
                                                val chk = l.trimStart().startsWith("☑")
                                                val clean = l.trimStart().removePrefix("☑").removePrefix("☐").trimStart()
                                                ls[lineIdx] = (if (chk) "☐ " else "☑ ") + clean
                                                onSaveNotebook(entry.copy(content = ls.joinToString("\n"), updatedAt = System.currentTimeMillis()))
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBatchDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showBatchDeleteConfirm = false },
            title = { Text("حذف جمعی یادداشت‌ها", fontWeight = FontWeight.Bold) },
            text = { Text("آیا از حذف ${TripleCalendar.toPersianDigits(selectedIds.size)} یادداشت انتخاب‌شده مطمئن هستید؟") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC25B4A)),
                    onClick = {
                        selectedIds.toList().forEach { onDeleteNotebook(it) }
                        showBatchDeleteConfirm = false
                        selectMode = false
                        selectedIds = emptySet()
                    }
                ) { Text("بله، حذف کن") }
            },
            dismissButton = {
                TextButton(onClick = { showBatchDeleteConfirm = false }) { Text("انصراف") }
            }
        )
    }

    if (showBatchTagDialog) {
        AlertDialog(
            onDismissRequest = { showBatchTagDialog = false },
            title = { Text("تغییر برچسب جمعی", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = batchTagDraft,
                        onValueChange = { batchTagDraft = it },
                        label = { Text("نام برچسب جدید (خالی = حذف برچسب)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (allTags.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            allTags.forEach { t ->
                                FilterChip(
                                    selected = batchTagDraft == t,
                                    onClick = { batchTagDraft = t },
                                    label = { Text(t, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cleanTag = batchTagDraft.trim()
                    notebooks.filter { it.id in selectedIds }.forEach {
                        onSaveNotebook(it.copy(tag = cleanTag))
                    }
                    showBatchTagDialog = false
                    selectMode = false
                    selectedIds = emptySet()
                }) { Text("اعمال") }
            },
            dismissButton = {
                TextButton(onClick = { showBatchTagDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ModernNoteCard(
    entry: NotebookEntry,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    selectMode: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onToggleChecklistLine: (Int) -> Unit
) {
    val accent = Color(entry.colorHex)
    val cardBg = if (entry.paperTintHex != 0L) Color(entry.paperTintHex) else MaterialTheme.colorScheme.surface
    val titleColor = if (entry.paperTintHex != 0L) Color(0xFF221C17) else MaterialTheme.colorScheme.onSurface
    val subColor = if (entry.paperTintHex != 0L) Color(0xFF6B5D51) else MaterialTheme.colorScheme.onSurfaceVariant
    val stamp = formatNoteStamp(entry)

    Surface(
        modifier = modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else cardBg,
        tonalElevation = if (isSelected) 2.dp else 1.dp,
        border = BorderStroke(
            if (isSelected) 1.8.dp else 0.5.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        entry.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (entry.isPinned) {
                    Icon(Icons.Default.PushPin, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                }
            }

            if (entry.isChecklist) {
                val previewLines = entry.content.split("\n").filter { it.isNotBlank() }.take(4)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    previewLines.forEachIndexed { idx, line ->
                        val chk = line.trimStart().startsWith("☑")
                        val clean = line.trimStart().removePrefix("☑").removePrefix("☐").trimStart()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onToggleChecklistLine(idx) }
                        ) {
                            Icon(
                                if (chk) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (chk) accent else subColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                clean,
                                fontSize = 11.5.sp,
                                color = if (chk) subColor else titleColor,
                                textDecoration = if (chk) TextDecoration.LineThrough else TextDecoration.None,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else if (entry.content.isNotBlank()) {
                Text(
                    entry.content.trim(),
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (entry.tag.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(accent.copy(alpha = 0.12f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(entry.tag, fontSize = 9.5.sp, color = accent, fontWeight = FontWeight.Medium)
                    }
                } else {
                    Spacer(modifier = Modifier.width(2.dp))
                }
                if (stamp.isNotBlank()) {
                    Text(stamp, fontSize = 9.5.sp, color = subColor)
                }
            }
        }
    }
}
