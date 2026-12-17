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
    onDeleteTask: (String) -> Unit
) {
    var displayYear by remember(selectedDate) { mutableIntStateOf(selectedDate.year) }
    var displayMonth by remember(selectedDate) { mutableIntStateOf(selectedDate.month) }
    var showNotebooks by remember { mutableStateOf(false) }
    var showProjectDialog by remember { mutableStateOf(false) }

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

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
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
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenSearch, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Search, contentDescription = "جستجو", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { showNotebooks = true }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.EditNote, contentDescription = "دفترچه یادداشت", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = {
                    if (displayMonth == 12) { displayMonth = 1; displayYear += 1 } else displayMonth += 1
                }, modifier = Modifier.size(34.dp)) { Icon(Icons.Default.ChevronLeft, contentDescription = "ماه بعد") }
            }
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
                                    Text(
                                        text = TripleCalendar.toPersianDigits(dayNum),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when { isSelected -> Color.White; isHoliday -> Color(0xFFDC2626); else -> MaterialTheme.colorScheme.onSurface }
                                    )
                                    Text(
                                        text = "${cellTriple.gregorian.day}/${TripleCalendar.toPersianDigits(cellTriple.hijri.day)}",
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
                Text(
                    text = "${TripleCalendar.weekDaysFull[selectedTriple.dayOfWeekIndex]}، ${TripleCalendar.formatJalaliFull(selectedTriple.jalali)}",
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                )
                Text(
                    text = "میلادی: ${TripleCalendar.formatGregorianFull(selectedTriple.gregorian)}   |   قمری: ${TripleCalendar.formatHijriFull(selectedTriple.hijri)}",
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

        Spacer(modifier = Modifier.height(8.dp))

        if (dayTasks.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("وظیفه‌ای برای این روز ثبت نشده است", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 84.dp)
            ) {
                items(dayTasks, key = { it.id }) { task ->
                    val lbl = task.labelId?.let { id -> labels.find { it.id == id } }
                    TaskCard(
                        task = task, label = lbl, dateKey = selectedKey,
                        onToggleDone = { onToggleDone(task.id, selectedKey) },
                        onTogglePartial = { onTogglePartial(task.id, selectedKey) },
                        onToggleExcused = { onToggleExcused(task.id, selectedKey) },
                        onEdit = { onEditTask(task) }, onDelete = { onDeleteTask(task.id) }
                    )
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
