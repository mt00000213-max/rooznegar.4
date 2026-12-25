package com.rooznegar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.OccasionCategory
import com.rooznegar.app.calendar.PersianOccasions
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.*
import com.rooznegar.app.ui.components.AddEditProjectDialog
import com.rooznegar.app.ui.components.NotebooksDialog
import com.rooznegar.app.ui.components.TaskCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    today: CalendarDate,
    selectedDate: CalendarDate,
    settings: AppSettings,
    tasks: List<TaskItem>,
    labels: List<TaskLabel>,
    notebooks: List<NotebookEntry>,
    onSelectDate: (CalendarDate) -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onSaveNotebook: (NotebookEntry) -> Unit,
    onDeleteNotebook: (String) -> Unit,
    onSaveProjectOnDate: (ProjectItem, CalendarDate) -> Unit,
    onOpenSearch: () -> Unit,
    onToggleDone: (String, String) -> Unit,
    onTogglePartial: (String, String) -> Unit,
    onToggleExcused: (String, String) -> Unit,
    onEditTask: (TaskItem) -> Unit,
    onDeleteTask: (String) -> Unit,
    onEditTaskOnlyThisDay: ((TaskItem, CalendarDate) -> Unit)? = null,
    onMarkTaskMissed: ((String, String) -> Unit)? = null,
    onMoveTaskToDate: ((TaskItem, CalendarDate, CalendarDate) -> Unit)? = null,
    onSkipTaskOccurrence: ((String, String) -> Unit)? = null
) {
    var displayYear by remember(selectedDate) { mutableIntStateOf(selectedDate.year) }
    var displayMonth by remember(selectedDate) { mutableIntStateOf(selectedDate.month) }
    var showNotebooks by remember { mutableStateOf(false) }
    var showProjectDialog by remember { mutableStateOf(false) }
    var showToolsSheet by remember { mutableStateOf(false) }

    val daysInMonth = TripleCalendar.jalaliMonthLength(displayYear, displayMonth)
    val firstDayDow = TripleCalendar.getTripleInfo(CalendarDate(displayYear, displayMonth, 1), settings.hijriOffsetDays).dayOfWeekIndex
    val selectedTriple = TripleCalendar.getTripleInfo(selectedDate, settings.hijriOffsetDays)
    val selectedKey = selectedDate.toKey()
    val dayTasks = tasks.filter { it.isDueOn(selectedDate) }
        .sortedWith(compareBy<TaskItem> { it.statusOn(selectedKey) == TaskStatus.DONE }.thenBy { it.priority.sortOrder })

    val cycleStartJdn = settings.cycleStartDateKey?.let { CalendarDate.fromKey(it) }?.let {
        TripleCalendar.jalaliToJdn(it.year, it.month, it.day)
    }
    val cycleLen = settings.cycleLengthDays.coerceIn(24, 38)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "calendar_top_block") {
            Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                if (displayMonth == 1) { displayMonth = 12; displayYear -= 1 } else displayMonth -= 1
            }) { Icon(Icons.Default.ChevronRight, contentDescription = "ماه قبل") }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${TripleCalendar.jalaliMonths[displayMonth - 1]} ${TripleCalendar.toPersianDigits(displayYear)}",
                    style = MaterialTheme.typography.titleLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = { displayYear = today.year; displayMonth = today.month; onSelectDate(today) },
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("برو به امروز", style = MaterialTheme.typography.labelMedium) }

                    FilterChip(
                        selected = settings.womenCycleEnabled,
                        onClick = { onUpdateSettings(settings.copy(womenCycleEnabled = !settings.womenCycleEnabled)) },
                        label = { Text("تقویم بانوان", fontSize = 10.sp) }
                    )

                    AssistChip(
                        onClick = { showToolsSheet = true },
                        label = { Text("ابزارها", fontSize = 10.sp) },
                        leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    )
                }
            }

            IconButton(onClick = {
                if (displayMonth == 12) { displayMonth = 1; displayYear += 1 } else displayMonth += 1
            }) { Icon(Icons.Default.ChevronLeft, contentDescription = "ماه بعد") }
        }

        if (settings.womenCycleEnabled) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        LegendDot(Color(0xFFF43F5E).copy(alpha = 0.45f), "۱ هفته بعد")
                        LegendDot(Color(0xFFFACC15).copy(alpha = 0.55f), "۱ هفته قبل")
                        LegendDot(Color(0xFF38BDF8).copy(alpha = 0.4f), "عادی")
                    }
                    TextButton(
                        onClick = { onUpdateSettings(settings.copy(cycleStartDateKey = selectedDate.toKey())) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text("ثبت شروع عادت در این روز", fontSize = 11.sp)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("طول سیکل ماهانه:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                val next = (cycleLen - 1).coerceIn(24, 38)
                                onUpdateSettings(settings.copy(cycleLengthDays = next))
                            },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(26.dp)
                        ) { Text("-") }
                        Text(
                            text = "${TripleCalendar.toPersianDigits(cycleLen)} روز",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(
                            onClick = {
                                val next = (cycleLen + 1).coerceIn(24, 38)
                                onUpdateSettings(settings.copy(cycleLengthDays = next))
                            },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(26.dp)
                        ) { Text("+") }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            TripleCalendar.weekDaysShort.forEach { w ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(w, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        val totalCells = firstDayDow + daysInMonth
        val rows = (totalCells + 6) / 7

        val curYear by rememberUpdatedState(displayYear)
        val curMonth by rememberUpdatedState(displayMonth)
        Column(
            modifier = Modifier.pointerInput(Unit) {
                var accum = 0f
                detectHorizontalDragGestures(
                    onDragStart = { accum = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        accum += dragAmount
                    },
                    onDragEnd = {
                        if (accum > 48f) {
                            if (curMonth == 12) { displayMonth = 1; displayYear = curYear + 1 } else displayMonth = curMonth + 1
                        } else if (accum < -48f) {
                            if (curMonth == 1) { displayMonth = 12; displayYear = curYear - 1 } else displayMonth = curMonth - 1
                        }
                        accum = 0f
                    }
                )
            },
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0 until 7) {
                        val cellIndex = r * 7 + c
                        val dayNum = cellIndex - firstDayDow + 1
                        if (dayNum in 1..daysInMonth) {
                            val cellDate = CalendarDate(displayYear, displayMonth, dayNum)
                            val cellJdn = TripleCalendar.jalaliToJdn(cellDate.year, cellDate.month, cellDate.day)
                            val cellTriple = TripleCalendar.getTripleInfo(cellDate, settings.hijriOffsetDays)
                            val isSelected = cellDate == selectedDate
                            val isToday = cellDate == today
                            val hasTasks = tasks.any { it.isDueOn(cellDate) }
                            val cellOccasions = PersianOccasions.getOccasions(cellDate, cellTriple.hijri, cellTriple.gregorian, settings.showGlobalOccasions, settings.showRevolutionOccasions)
                            val isHoliday = cellOccasions.any { it.isHoliday } || cellTriple.dayOfWeekIndex == 6

                            val cycleTint = if (settings.womenCycleEnabled && cycleStartJdn != null) {
                                val diff = ((cellJdn - cycleStartJdn) % cycleLen + cycleLen) % cycleLen
                                when {
                                    diff in 0..6 -> Color(0xFFF43F5E).copy(alpha = 0.22f)
                                    diff in (cycleLen - 7) until cycleLen -> Color(0xFFFACC15).copy(alpha = 0.26f)
                                    else -> Color(0xFF38BDF8).copy(alpha = 0.16f)
                                }
                            } else null

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            cycleTint != null -> cycleTint
                                            isToday -> MaterialTheme.colorScheme.primaryContainer
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .border(
                                        width = if (isToday && !isSelected) 1.5.dp else 0.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectDate(cellDate) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val primaryNumText = when (settings.primaryCalendar) {
                                        "HIJRI" -> TripleCalendar.toPersianDigits(cellTriple.hijri.day)
                                        "GREGORIAN" -> cellTriple.gregorian.day.toString()
                                        else -> TripleCalendar.toPersianDigits(dayNum)
                                    }
                                    val secondarySubText = when (settings.primaryCalendar) {
                                        "HIJRI" -> "${TripleCalendar.toPersianDigits(dayNum)}/${cellTriple.gregorian.day}"
                                        "GREGORIAN" -> "${TripleCalendar.toPersianDigits(dayNum)}/${TripleCalendar.toPersianDigits(cellTriple.hijri.day)}"
                                        else -> "${cellTriple.gregorian.day}/${TripleCalendar.toPersianDigits(cellTriple.hijri.day)}"
                                    }
                                    Text(
                                        text = primaryNumText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when { isSelected -> Color.White; isHoliday -> Color(0xFFDC2626); else -> MaterialTheme.colorScheme.onSurface }
                                    )
                                    Text(
                                        text = secondarySubText,
                                        fontSize = 8.sp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        if (hasTasks) {
                                            Box(
                                                modifier = Modifier.size(4.dp).clip(CircleShape)
                                                    .background(if (isSelected) Color.White else MaterialTheme.colorScheme.primary)
                                            )
                                        }
                                        if (cellOccasions.isNotEmpty()) {
                                            Box(
                                                modifier = Modifier.size(4.dp).clip(CircleShape)
                                                    .background(if (isSelected) Color.White.copy(alpha = 0.85f) else Color(0xFFDC2626))
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).height(48.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                val primaryDateTitle = when (settings.primaryCalendar) {
                    "HIJRI" -> TripleCalendar.formatHijriFull(selectedTriple.hijri)
                    "GREGORIAN" -> TripleCalendar.formatGregorianFull(selectedTriple.gregorian)
                    else -> TripleCalendar.formatJalaliFull(selectedTriple.jalali)
                }
                val secondaryDateLine = when (settings.primaryCalendar) {
                    "HIJRI" -> "شمسی: ${TripleCalendar.formatJalaliFull(selectedTriple.jalali)}   |   میلادی: ${TripleCalendar.formatGregorianFull(selectedTriple.gregorian)}"
                    "GREGORIAN" -> "شمسی: ${TripleCalendar.formatJalaliFull(selectedTriple.jalali)}   |   قمری: ${TripleCalendar.formatHijriFull(selectedTriple.hijri)}"
                    else -> "میلادی: ${TripleCalendar.formatGregorianFull(selectedTriple.gregorian)}   |   قمری: ${TripleCalendar.formatHijriFull(selectedTriple.hijri)}"
                }
                Text(
                    text = "${TripleCalendar.weekDaysFull[selectedTriple.dayOfWeekIndex]}، $primaryDateTitle",
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                )
                Text(
                    text = secondaryDateLine,
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        val selectedOccasions = remember(selectedTriple.jalali, selectedTriple.hijri, selectedTriple.gregorian, settings.showGlobalOccasions, settings.showRevolutionOccasions) {
            PersianOccasions.getOccasions(selectedTriple.jalali, selectedTriple.hijri, selectedTriple.gregorian, settings.showGlobalOccasions, settings.showRevolutionOccasions)
        }
        var occasionsExpanded by remember(selectedDate) { mutableStateOf(false) }

        if (selectedOccasions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            val hasHoliday = selectedOccasions.any { it.isHoliday }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { occasionsExpanded = !occasionsExpanded },
                shape = RoundedCornerShape(12.dp),
                color = if (hasHoliday) Color(0xFFDC2626).copy(alpha = 0.08f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, if (hasHoliday) Color(0xFFDC2626).copy(alpha = 0.25f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (hasHoliday) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary)
                            )
                            Text(
                                text = "مناسبت‌های رسمی این روز (${TripleCalendar.toPersianDigits(selectedOccasions.size)})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (hasHoliday) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = if (occasionsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (occasionsExpanded) {
                        Spacer(modifier = Modifier.height(5.dp))
                        selectedOccasions.forEach { occ ->
                            val catLabel = when (occ.category) {
                                OccasionCategory.GLOBAL -> " (جهانی)"
                                OccasionCategory.REVOLUTION -> " (انقلاب اسلامی)"
                                OccasionCategory.OFFICIAL -> if (occ.isHoliday) " (تعطیل رسمی)" else ""
                            }
                            Text(
                                text = "• ${occ.title}$catLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (occ.isHoliday) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }

            }
        }

        if (dayTasks.isEmpty()) {
            item(key = "calendar_empty_tasks") {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                    Text("وظیفه‌ای برای این روز ثبت نشده است", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            item(key = "calendar_grouped_tasks") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    tonalElevation = 0.5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        dayTasks.forEachIndexed { idx, task ->
                            val lbl = task.labelId?.let { id -> labels.find { it.id == id } }
                            TaskCard(
                                task = task, label = lbl, dateKey = selectedKey,
                                onToggleDone = { onToggleDone(task.id, selectedKey) },
                                onTogglePartial = { onTogglePartial(task.id, selectedKey) },
                                onToggleExcused = { onToggleExcused(task.id, selectedKey) },
                                onEdit = { onEditTask(task) }, onDelete = { onDeleteTask(task.id) },
                                onEditOnlyThisDay = onEditTaskOnlyThisDay?.let { cb -> { cb(task, selectedDate) } },
                                onMarkMissed = onMarkTaskMissed?.let { cb -> { cb(task.id, selectedKey) } },
                                onMoveToDate = onMoveTaskToDate?.let { cb -> { target -> cb(task, selectedDate, target) } },
                                onSkipOccurrence = onSkipTaskOccurrence?.let { cb -> { cb(task.id, selectedKey) } },
                                inGroup = true
                            )
                            if (idx < dayTasks.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotebooks) {
        NotebooksDialog(
            notebooks = notebooks,
            onSaveNotebook = onSaveNotebook,
            onDeleteNotebook = onDeleteNotebook,
            onDismiss = { showNotebooks = false }
        )
    }

    if (showToolsSheet) {
        CalendarToolsBottomSheet(
            initialDate = selectedDate,
            hijriOffsetDays = settings.hijriOffsetDays,
            onJumpToDate = { d ->
                displayYear = d.year
                displayMonth = d.month
                onSelectDate(d)
                showToolsSheet = false
            },
            onDismiss = { showToolsSheet = false }
        )
    }

    if (showProjectDialog) {
        AddEditProjectDialog(
            existing = null,
            onDismiss = { showProjectDialog = false },
            onSave = { p ->
                onSaveProjectOnDate(p, selectedDate)
                showProjectDialog = false
            }
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarToolsBottomSheet(
    initialDate: CalendarDate,
    hijriOffsetDays: Int,
    onJumpToDate: (CalendarDate) -> Unit,
    onDismiss: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0 = برو به تاریخ, 1 = تبدیل تاریخ
    var jYear by remember { mutableStateOf(initialDate.year.toString()) }
    var jMonth by remember { mutableIntStateOf(initialDate.month) }
    var jDayText by remember { mutableStateOf(initialDate.day.toString()) }
    var monthMenuOpen by remember { mutableStateOf(false) }

    var convMode by remember { mutableIntStateOf(0) } // 0=شمسی, 1=میلادی, 2=قمری
    var cYear by remember { mutableStateOf(initialDate.year.toString()) }
    var cMonth by remember { mutableStateOf(initialDate.month.toString()) }
    var cDay by remember { mutableStateOf(initialDate.day.toString()) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("ابزارهای تقویم", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("برو به تاریخ مشخص") }, modifier = Modifier.weight(1f))
                FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("تبدیل تاریخ") }, modifier = Modifier.weight(1f))
            }

            if (tab == 0) {
                val parsedYear = (jYear.toIntOrNull() ?: initialDate.year).coerceIn(1350, 1450)
                val maxDay = TripleCalendar.jalaliMonthLength(parsedYear, jMonth)
                val safeDay = (jDayText.toIntOrNull() ?: initialDate.day).coerceIn(1, maxDay)
                val previewDate = CalendarDate(parsedYear, jMonth, safeDay)
                val previewTriple = TripleCalendar.getTripleInfo(previewDate, hijriOffsetDays)
                val previewOccs = PersianOccasions.getOccasions(previewTriple.jalali, previewTriple.hijri, previewTriple.gregorian, true, true)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = jYear,
                        onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) jYear = it },
                        label = { Text("سال") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.1f)
                    )
                    Box(modifier = Modifier.weight(1.1f)) {
                        OutlinedButton(
                            onClick = { monthMenuOpen = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Text(TripleCalendar.jalaliMonths[jMonth - 1], fontSize = 12.sp, maxLines = 1)
                        }
                        DropdownMenu(expanded = monthMenuOpen, onDismissRequest = { monthMenuOpen = false }) {
                            TripleCalendar.jalaliMonths.forEachIndexed { idx, name ->
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = { jMonth = idx + 1; monthMenuOpen = false }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = jDayText,
                        onValueChange = { if (it.length <= 2 && it.all { ch -> ch.isDigit() }) jDayText = it },
                        label = { Text("روز") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.8f)
                    )
                }

                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "${TripleCalendar.weekDaysFull[previewTriple.dayOfWeekIndex]}، ${TripleCalendar.formatJalaliFull(previewDate)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${TripleCalendar.formatHijriFull(previewTriple.hijri)}  •  ${TripleCalendar.formatGregorianFull(previewTriple.gregorian)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (previewOccs.isNotEmpty()) {
                            Text(
                                "مناسبت‌ها: ${previewOccs.joinToString(" • ") { it.title }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Button(
                    onClick = { onJumpToDate(previewDate) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("پرش به این تاریخ در تقویم") }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "شمسی", 1 to "میلادی", 2 to "قمری").forEach { (id, lbl) ->
                        FilterChip(
                            selected = convMode == id,
                            onClick = {
                                convMode = id
                                val info = TripleCalendar.getTripleInfo(initialDate, hijriOffsetDays)
                                val src = when (id) { 0 -> info.jalali; 1 -> info.gregorian; else -> info.hijri }
                                cYear = src.year.toString(); cMonth = src.month.toString(); cDay = src.day.toString()
                            },
                            label = { Text(lbl, fontSize = 11.sp) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cYear, onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) cYear = it }, label = { Text("سال") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1.2f))
                    OutlinedTextField(value = cMonth, onValueChange = { if (it.length <= 2 && it.all { ch -> ch.isDigit() }) cMonth = it }, label = { Text("ماه") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.8f))
                    OutlinedTextField(value = cDay, onValueChange = { if (it.length <= 2 && it.all { ch -> ch.isDigit() }) cDay = it }, label = { Text("روز") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.8f))
                }
                val y = cYear.toIntOrNull()
                val m = cMonth.toIntOrNull()
                val d = cDay.toIntOrNull()
                val convertedJalali = if (y != null && m != null && d != null && m in 1..12 && d in 1..31) {
                    try {
                        when (convMode) {
                            0 -> CalendarDate(y.coerceIn(1300, 1500), m, d.coerceIn(1, TripleCalendar.jalaliMonthLength(y.coerceIn(1300, 1500), m)))
                            1 -> TripleCalendar.gregorianToJalali(y.coerceIn(1900, 2150), m, d)
                            else -> TripleCalendar.jdnToJalali(TripleCalendar.hijriToJdn(y.coerceIn(1300, 1550), m, d, hijriOffsetDays))
                        }
                    } catch (_: Exception) { null }
                } else null

                if (convertedJalali != null) {
                    val info = TripleCalendar.getTripleInfo(convertedJalali, hijriOffsetDays)
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("روز هفته: ${TripleCalendar.weekDaysFull[info.dayOfWeekIndex]}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("شمسی: ${TripleCalendar.formatJalaliFull(info.jalali)}", style = MaterialTheme.typography.bodySmall)
                            Text("قمری: ${TripleCalendar.formatHijriFull(info.hijri)}", style = MaterialTheme.typography.bodySmall)
                            Text("میلادی: ${TripleCalendar.formatGregorianFull(info.gregorian)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    OutlinedButton(onClick = { onJumpToDate(convertedJalali) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("باز کردن این تاریخ در تقویم")
                    }
                }
            }
        }
    }
}
