package com.rooznegar.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.*
import com.rooznegar.app.ui.components.AddEditProjectDialog
import com.rooznegar.app.ui.components.LabelFilterRow
import com.rooznegar.app.ui.components.TaskCard
import com.rooznegar.app.ui.theme.LocalCardCornerDp
import kotlin.math.roundToInt

@Composable
fun TodayScreen(
    today: CalendarDate,
    hijriOffsetDays: Int,
    headerGradient: Boolean,
    tasks: List<TaskItem>,
    labels: List<TaskLabel>,
    todayPrayers: Map<PrayerType, PrayerEntry>,
    todayMood: MoodLevel?,
    projects: List<ProjectItem>,
    onSelectMood: (MoodLevel) -> Unit,
    onUpdatePrayer: (PrayerType, PrayerEntry) -> Unit,
    onToggleDone: (String, String) -> Unit,
    onTogglePartial: (String, String) -> Unit,
    onResolveOverdue: (TaskItem, String) -> Unit,
    onMoveOverdueCustomDate: (TaskItem, CalendarDate) -> Unit,
    onSaveProject: (ProjectItem) -> Unit,
    onUpdateProjectProgress: (String, Int) -> Unit,
    onDeleteProject: (String) -> Unit,
    onEditTask: (TaskItem) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val cornerDp = LocalCardCornerDp.current.dp

    var selectedLabelId by remember { mutableStateOf<String?>(null) }
    var prayersExpanded by remember { mutableStateOf(false) }
    var overdueExpanded by remember { mutableStateOf(false) }
    var projectsExpanded by remember { mutableStateOf(false) }
    var showProjectDialog by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<ProjectItem?>(null) }
    var directInputProject by remember { mutableStateOf<ProjectItem?>(null) }
    var directInputText by remember { mutableStateOf("") }
    var customMoveTask by remember { mutableStateOf<TaskItem?>(null) }

    val todayKey = today.toKey()
    val todayJdn = TripleCalendar.jalaliToJdn(today.year, today.month, today.day)
    val triple = TripleCalendar.getTripleInfo(today, hijriOffsetDays)

    val dueToday = tasks.filter { it.isDueOn(today) }
    val filtered = if (selectedLabelId == null) dueToday else dueToday.filter { it.labelId == selectedLabelId }
    val sorted = filtered.sortedWith(
        compareBy<TaskItem> { it.statusOn(todayKey) == TaskStatus.DONE }
            .thenBy { it.priority.sortOrder }
    )

    val overdueTasks = tasks.filter { t ->
        if (t.repeatType != RepeatType.NONE) false
        else {
            val sd = CalendarDate.fromKey(t.startDateKey)
            if (sd == null) false
            else {
                val sJdn = TripleCalendar.jalaliToJdn(sd.year, sd.month, sd.day)
                sJdn < todayJdn && t.statusOn(t.startDateKey) == TaskStatus.NONE
            }
        }
    }

    val completedCount = dueToday.count { it.statusOn(todayKey) == TaskStatus.DONE }
    val totalCount = dueToday.size

    val headerModifier = if (headerGradient) {
        Modifier.fillMaxWidth().clip(RoundedCornerShape(cornerDp + 4.dp)).background(
            Brush.horizontalGradient(
                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
            )
        ).padding(16.dp)
    } else {
        Modifier.fillMaxWidth().clip(RoundedCornerShape(cornerDp + 4.dp))
            .background(MaterialTheme.colorScheme.primary).padding(16.dp)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp)
    ) {
        item {
            Box(modifier = headerModifier) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${TripleCalendar.weekDaysFull[triple.dayOfWeekIndex]}، ${TripleCalendar.formatJalaliFull(triple.jalali)}",
                                color = Color.White, style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${TripleCalendar.formatGregorianFull(triple.gregorian)}  •  ${TripleCalendar.formatHijriFull(triple.hijri)}",
                                color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall
                            )
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Default.Settings, contentDescription = "تنظیمات", tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val progress = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                        color = Color.White, trackColor = Color.White.copy(alpha = 0.25f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${TripleCalendar.toPersianDigits(completedCount)} از ${TripleCalendar.toPersianDigits(totalCount)} کار امروز انجام شده",
                        color = Color.White, style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            val performedCount = PrayerType.entries.count { todayPrayers[it]?.status == PrayerStatus.PERFORMED }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(cornerDp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { prayersExpanded = !prayersExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("نمازهای پنج‌گانه امروز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${TripleCalendar.toPersianDigits(performedCount)} از ۵ نماز ثبت شده", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(if (prayersExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                    }
                    if (prayersExpanded) {
                        Spacer(modifier = Modifier.height(10.dp))
                        PrayerType.entries.forEach { pt ->
                            PrayerRow(pt, todayPrayers[pt] ?: PrayerEntry()) { onUpdatePrayer(pt, it) }
                            if (pt != PrayerType.ISHA) HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(cornerDp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { overdueExpanded = !overdueExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("کارهای عقب‌افتاده", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (overdueTasks.isNotEmpty()) {
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFFEF4444).copy(alpha = 0.14f)).padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(TripleCalendar.toPersianDigits(overdueTasks.size), fontSize = 11.sp, color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Icon(if (overdueExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                    }

                    if (overdueExpanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        if (overdueTasks.isEmpty()) {
                            Text("کار عقب‌افتاده‌ای ندارید!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            overdueTasks.forEach { ot ->
                                var showMoveMenu by remember { mutableStateOf(false) }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ot.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        CalendarDate.fromKey(ot.startDateKey)?.let { d ->
                                            Text(TripleCalendar.formatJalaliFull(d), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Row {
                                        Box {
                                            IconButton(onClick = { showMoveMenu = true }, modifier = Modifier.size(32.dp)) {
                                                Icon(Icons.Default.Schedule, contentDescription = "تغییر زمان", tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                                            }
                                            DropdownMenu(expanded = showMoveMenu, onDismissRequest = { showMoveMenu = false }) {
                                                DropdownMenuItem(text = { Text("انتقال به امروز") }, onClick = { showMoveMenu = false; onResolveOverdue(ot, "TODAY") })
                                                DropdownMenuItem(text = { Text("انتقال به فردا") }, onClick = { showMoveMenu = false; onResolveOverdue(ot, "TOMORROW") })
                                                DropdownMenuItem(text = { Text("انتقال به تاریخ دلخواه...") }, onClick = { showMoveMenu = false; customMoveTask = ot })
                                            }
                                        }
                                        IconButton(onClick = { onResolveOverdue(ot, "DISMISS") }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "انجام نشده", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onResolveOverdue(ot, "DONE") }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Check, contentDescription = "انجام شد", tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(cornerDp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { projectsExpanded = !projectsExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("پروژه‌ها و مسیرهای پیشرفت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${TripleCalendar.toPersianDigits(projects.size)} پروژه فعال", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { editingProject = null; showProjectDialog = true },
                                modifier = Modifier.size(32.dp)
                            ) { Icon(Icons.Default.Add, contentDescription = "افزودن پروژه", tint = MaterialTheme.colorScheme.primary) }
                            Icon(if (projectsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                        }
                    }

                    if (projectsExpanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        if (projects.isEmpty()) {
                            Text("برای ثبت کتاب، دوره، مستند یا هدف عددی، + را بزنید", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            projects.forEach { proj ->
                                val fraction = if (proj.totalTarget <= 0) 0f else (proj.currentProgress.toFloat() / proj.totalTarget).coerceIn(0f, 1f)
                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = proj.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f).clickable { editingProject = proj; showProjectDialog = true }
                                        )
                                        Text(
                                            text = "${TripleCalendar.toPersianDigits(proj.currentProgress)}/${TripleCalendar.toPersianDigits(proj.totalTarget)} ${proj.unit.labelFa} (${TripleCalendar.toPersianDigits(proj.percent)}٪)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable {
                                                directInputProject = proj
                                                directInputText = proj.currentProgress.toString()
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { onUpdateProjectProgress(proj.id, proj.currentProgress - 1) },
                                            contentPadding = PaddingValues(0.dp), modifier = Modifier.size(26.dp)
                                        ) { Text("-") }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(26.dp)
                                                .pointerInput(proj.id, proj.totalTarget, isRtl) {
                                                    detectTapGestures { offset ->
                                                        val f = if (isRtl) ((size.width - offset.x) / size.width) else (offset.x / size.width)
                                                        val v = (f.coerceIn(0f, 1f) * proj.totalTarget).roundToInt()
                                                        onUpdateProjectProgress(proj.id, v)
                                                    }
                                                }
                                                .pointerInput(proj.id, proj.totalTarget, isRtl) {
                                                    detectHorizontalDragGestures { change, _ ->
                                                        change.consume()
                                                        val f = if (isRtl) ((size.width - change.position.x) / size.width) else (change.position.x / size.width)
                                                        val v = (f.coerceIn(0f, 1f) * proj.totalTarget).roundToInt()
                                                        onUpdateProjectProgress(proj.id, v)
                                                    }
                                                },
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(9.dp)
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(fraction)
                                                        .fillMaxHeight()
                                                        .clip(RoundedCornerShape(5.dp))
                                                        .background(MaterialTheme.colorScheme.primary)
                                                )
                                            }
                                        }

                                        OutlinedButton(
                                            onClick = { onUpdateProjectProgress(proj.id, proj.currentProgress + 1) },
                                            contentPadding = PaddingValues(0.dp), modifier = Modifier.size(26.dp)
                                        ) { Text("+") }
                                        IconButton(onClick = { onDeleteProject(proj.id) }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color(0xFFEF4444), modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { LabelFilterRow(labels = labels, selectedLabelId = selectedLabelId, onSelect = { selectedLabelId = it }) }

        if (sorted.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("برای امروز کاری ثبت نشده است", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(sorted, key = { it.id }) { task ->
                val lbl = task.labelId?.let { id -> labels.find { it.id == id } }
                TaskCard(
                    task = task, label = lbl, dateKey = todayKey,
                    onToggleDone = { onToggleDone(task.id, todayKey) },
                    onTogglePartial = { onTogglePartial(task.id, todayKey) },
                    onEdit = { onEditTask(task) }, onDelete = { onDeleteTask(task.id) }
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(cornerDp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("حالم چطوره؟", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        MoodLevel.entries.forEach { mood ->
                            val selected = todayMood == mood
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .clickable { onSelectMood(mood) }
                                    .padding(horizontal = 7.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(mood.emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProjectDialog) {
        AddEditProjectDialog(
            existing = editingProject,
            onDismiss = { showProjectDialog = false },
            onSave = { p -> onSaveProject(p); showProjectDialog = false }
        )
    }

    if (directInputProject != null) {
        val p = directInputProject!!
        AlertDialog(
            onDismissRequest = { directInputProject = null },
            title = { Text("ثبت دقیق پیشرفت: ${p.title}", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = directInputText,
                    onValueChange = { directInputText = it.filter { c -> c.isDigit() } },
                    label = { Text("تعداد ${p.unit.labelFa} انجام‌شده (از ${p.totalTarget})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val v = directInputText.toIntOrNull() ?: p.currentProgress
                    onUpdateProjectProgress(p.id, v)
                    directInputProject = null
                }) { Text("ثبت") }
            },
            dismissButton = { TextButton(onClick = { directInputProject = null }) { Text("انصراف") } }
        )
    }

    if (customMoveTask != null) {
        val taskToMove = customMoveTask!!
        JalaliDatePickerDialog(
            initialDate = today,
            onDismiss = { customMoveTask = null },
            onSelectDate = { picked ->
                onMoveOverdueCustomDate(taskToMove, picked)
                customMoveTask = null
            }
        )
    }
}

@Composable
private fun JalaliDatePickerDialog(
    initialDate: CalendarDate,
    onDismiss: () -> Unit,
    onSelectDate: (CalendarDate) -> Unit
) {
    var year by remember { mutableIntStateOf(initialDate.year) }
    var month by remember { mutableIntStateOf(initialDate.month) }
    var selected by remember { mutableStateOf(initialDate) }

    val daysInMonth = TripleCalendar.jalaliMonthLength(year, month)
    val firstDow = TripleCalendar.getTripleInfo(CalendarDate(year, month, 1)).dayOfWeekIndex
    val totalCells = firstDow + daysInMonth
    val rows = (totalCells + 6) / 7

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب تاریخ دلخواه", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (month == 1) { month = 12; year -= 1 } else month -= 1
                    }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "ماه قبل")
                    }
                    Text("${TripleCalendar.jalaliMonths[month - 1]} ${TripleCalendar.toPersianDigits(year)}", fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        if (month == 12) { month = 1; year += 1 } else month += 1
                    }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "ماه بعد")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    TripleCalendar.weekDaysShort.forEach { w ->
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(w, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                for (r in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (c in 0 until 7) {
                            val d = r * 7 + c - firstDow + 1
                            if (d in 1..daysInMonth) {
                                val cd = CalendarDate(year, month, d)
                                val isSel = cd == selected
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .clickable { selected = cd },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        TripleCalendar.toPersianDigits(d),
                                        fontSize = 12.sp,
                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(34.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onSelectDate(selected) }) { Text("انتقال") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun PrayerRow(prayerType: PrayerType, entry: PrayerEntry, onUpdate: (PrayerEntry) -> Unit) {
    val isPerformed = entry.status == PrayerStatus.PERFORMED
    val isQaza = entry.status == PrayerStatus.QAZA
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(prayerType.labelFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = isPerformed,
                    onClick = { onUpdate(entry.copy(status = if (isPerformed) PrayerStatus.NONE else PrayerStatus.PERFORMED)) },
                    label = { Text("خوانده شد", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = isQaza,
                    onClick = { onUpdate(entry.copy(status = if (isQaza) PrayerStatus.NONE else PrayerStatus.QAZA, onTime = false, withPresence = false)) },
                    label = { Text("قضا", fontSize = 11.sp) }
                )
            }
        }
        if (isPerformed) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = entry.onTime, onClick = { onUpdate(entry.copy(onTime = !entry.onTime)) }, label = { Text("اول وقت", fontSize = 11.sp) })
                FilterChip(selected = entry.withPresence, onClick = { onUpdate(entry.copy(withPresence = !entry.withPresence)) }, label = { Text("با حضور قلب", fontSize = 11.sp) })
            }
        }
    }
}
