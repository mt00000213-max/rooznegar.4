package com.rooznegar.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import android.app.TimePickerDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.*

@Composable
fun AddEditTaskDialog(
    initialDate: CalendarDate,
    existingTask: TaskItem?,
    labels: List<TaskLabel>,
    onCreateLabel: (String, Long) -> TaskLabel,
    onDismiss: () -> Unit,
    onSave: (TaskItem) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var taskDate by remember { mutableStateOf(existingTask?.let { CalendarDate.fromKey(it.startDateKey) } ?: initialDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf(existingTask?.title ?: "") }
    val titleFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (existingTask == null) {
            runCatching { titleFocusRequester.requestFocus() }
        }
    }
    var note by remember { mutableStateOf(existingTask?.note ?: "") }
    var selectedLabelId by remember { mutableStateOf(existingTask?.labelId) }
    var selectedPriority by remember { mutableStateOf(existingTask?.priority ?: TaskPriority.NORMAL) }
    var repeatType by remember { mutableStateOf(existingTask?.repeatType ?: RepeatType.NONE) }
    var endDate by remember { mutableStateOf(existingTask?.endDateKey?.let { CalendarDate.fromKey(it) }) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var countOnlyScheduledDays by remember { mutableStateOf(false) }
    var selectedDurationCount by remember { mutableStateOf<Int?>(null) }
    var selectedDays by remember {
        mutableStateOf(
            existingTask?.repeatDaysOfWeek?.takeIf { it.isNotEmpty() }
                ?: setOf(TripleCalendar.getTripleInfo(initialDate).dayOfWeekIndex)
        )
    }
    var reminderEnabled by remember { mutableStateOf(existingTask?.reminderEnabled ?: false) }
    var reminderHour by remember { mutableIntStateOf(existingTask?.reminderHour ?: 9) }
    var reminderMinute by remember { mutableIntStateOf(existingTask?.reminderMinute ?: 0) }

    var showNewLabelBox by remember { mutableStateOf(false) }
    var newLabelName by remember { mutableStateOf("") }
    val palette = listOf(0xFF2563EB, 0xFF16A34A, 0xFFDB2777, 0xFFD97706, 0xFF7C3AED, 0xFF0D9488)
    var newLabelColor by remember { mutableLongStateOf(palette[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingTask == null) "افزودن وظیفه جدید" else "ویرایش وظیفه",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        })
                    }
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { showDatePicker = !showDatePicker },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                "تاریخ: ${TripleCalendar.formatJalaliFull(taskDate)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(if (showDatePicker) "بستن تقویم" else "تغییر تاریخ", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (showDatePicker) {
                    var pYear by remember(taskDate) { mutableIntStateOf(taskDate.year) }
                    var pMonth by remember(taskDate) { mutableIntStateOf(taskDate.month) }
                    val dInMonth = TripleCalendar.jalaliMonthLength(pYear, pMonth)
                    val firstDow = TripleCalendar.getTripleInfo(CalendarDate(pYear, pMonth, 1)).dayOfWeekIndex
                    val rows = (firstDow + dInMonth + 6) / 7
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)).padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (pMonth == 1) { pMonth = 12; pYear -= 1 } else pMonth -= 1 }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "ماه قبل")
                            }
                            Text("${TripleCalendar.jalaliMonths[pMonth - 1]} ${TripleCalendar.toPersianDigits(pYear)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { if (pMonth == 12) { pMonth = 1; pYear += 1 } else pMonth += 1 }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "ماه بعد")
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            TripleCalendar.weekDaysShort.forEach { w ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    Text(w, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        for (r in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                for (c in 0 until 7) {
                                    val dayN = r * 7 + c - firstDow + 1
                                    if (dayN in 1..dInMonth) {
                                        val cd = CalendarDate(pYear, pMonth, dayN)
                                        val isSel = cd == taskDate
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(28.dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent)
                                                .clickable {
                                                    taskDate = cd
                                                    showDatePicker = false
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                TripleCalendar.toPersianDigits(dayN),
                                                fontSize = 11.sp,
                                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f).height(28.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("عنوان کار") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(titleFocusRequester),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (title.isNotBlank()) {
                            keyboardController?.hide()
                            val item = (existingTask ?: TaskItem(
                                title = title.trim(), labelId = selectedLabelId, startDateKey = taskDate.toKey()
                            )).copy(
                                title = title.trim(), note = note.trim(), labelId = selectedLabelId,
                                startDateKey = taskDate.toKey(),
                                priority = selectedPriority, repeatType = repeatType,
                                endDateKey = if (repeatType == RepeatType.NONE) null else endDate?.toKey(),
                                repeatDaysOfWeek = if (repeatType == RepeatType.WEEKLY) selectedDays else emptySet(),
                                reminderEnabled = reminderEnabled, reminderHour = reminderHour, reminderMinute = reminderMinute
                            )
                            onSave(item)
                        } else {
                            focusManager.clearFocus(); keyboardController?.hide()
                        }
                    })
                )

                OutlinedTextField(
                    value = note, onValueChange = { note = it },
                    label = { Text("توضیحات (اختیاری)") }, maxLines = 2, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                )

                Text("اولویت (اختیاری):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = selectedPriority == p,
                            onClick = { selectedPriority = p },
                            label = { Text(p.labelFa, fontSize = 12.sp) },
                            leadingIcon = {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(p.colorHex)))
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("برچسب (اختیاری):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    TextButton(onClick = { showNewLabelBox = !showNewLabelBox }) {
                        Text(if (showNewLabelBox) "بستن" else "+ برچسب جدید", fontSize = 12.sp)
                    }
                }

                if (showNewLabelBox) {
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newLabelName, onValueChange = { newLabelName = it },
                            label = { Text("نام برچسب جدید") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            palette.forEach { c ->
                                Box(
                                    modifier = Modifier.size(26.dp).clip(CircleShape).background(Color(c))
                                        .border(if (newLabelColor == c) 2.5.dp else 0.dp, Color.Black, CircleShape)
                                        .clickable { newLabelColor = c }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (newLabelName.isNotBlank()) {
                                    val created = onCreateLabel(newLabelName, newLabelColor)
                                    selectedLabelId = created.id
                                    newLabelName = ""
                                    showNewLabelBox = false
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) { Text("ثبت برچسب") }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedLabelId == null,
                        onClick = { selectedLabelId = null },
                        label = { Text("بدون برچسب", fontSize = 12.sp) }
                    )
                    labels.forEach { lbl ->
                        FilterChip(
                            selected = selectedLabelId == lbl.id,
                            onClick = { selectedLabelId = lbl.id },
                            label = { Text(lbl.name, fontSize = 12.sp) },
                            leadingIcon = { Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(lbl.colorHex))) }
                        )
                    }
                }

                Text("تکرار (روتین):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RepeatType.entries.forEach { rt ->
                        FilterChip(selected = repeatType == rt, onClick = { repeatType = rt }, label = { Text(rt.labelFa, fontSize = 12.sp) })
                    }
                }

                if (repeatType == RepeatType.WEEKLY) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TripleCalendar.weekDaysShort.forEachIndexed { idx, label ->
                            val isSel = selectedDays.contains(idx)
                            Box(
                                modifier = Modifier.size(34.dp).clip(CircleShape)
                                    .background(if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { selectedDays = if (isSel && selectedDays.size > 1) selectedDays - idx else selectedDays + idx },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (repeatType != RepeatType.NONE) {
                    val computeEndDate: (Int, Boolean) -> CalendarDate = { count, onlyScheduled ->
                        if (!onlyScheduled || repeatType == RepeatType.DAILY) {
                            TripleCalendar.addDays(taskDate, (count - 1).coerceAtLeast(0))
                        } else {
                            var found = 0
                            var cur = taskDate
                            var guard = 0
                            val maxGuard = (count * 40).coerceAtLeast(1800)
                            while (guard < maxGuard) {
                                val isDue = when (repeatType) {
                                    RepeatType.WEEKLY -> selectedDays.contains(TripleCalendar.getTripleInfo(cur).dayOfWeekIndex)
                                    RepeatType.MONTHLY -> cur.day == taskDate.day.coerceAtMost(TripleCalendar.jalaliMonthLength(cur.year, cur.month))
                                    else -> true
                                }
                                if (isDue) {
                                    found++
                                    if (found >= count) break
                                }
                                cur = TripleCalendar.addDays(cur, 1)
                                guard++
                            }
                            cur
                        }
                    }

                    Text("غایت و آمد (پایان تکرار):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    if (repeatType != RepeatType.DAILY) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = !countOnlyScheduledDays,
                                onClick = {
                                    countOnlyScheduledDays = false
                                    selectedDurationCount?.let { endDate = computeEndDate(it, false) }
                                },
                                label = { Text("با احتساب همه روزها", fontSize = 10.5.sp) }
                            )
                            FilterChip(
                                selected = countOnlyScheduledDays,
                                onClick = {
                                    countOnlyScheduledDays = true
                                    selectedDurationCount?.let { endDate = computeEndDate(it, true) }
                                },
                                label = { Text("بدون احتساب روزهای غیرکاری", fontSize = 10.5.sp) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = endDate == null,
                            onClick = { endDate = null; selectedDurationCount = null; showEndDatePicker = false },
                            label = { Text("بدون پایان", fontSize = 11.sp) }
                        )
                        val unitLabel = if (countOnlyScheduledDays && repeatType != RepeatType.DAILY) "نوبت" else "روز"
                        listOf(7, 14, 30, 40).forEach { count ->
                            val target = computeEndDate(count, countOnlyScheduledDays)
                            FilterChip(
                                selected = selectedDurationCount == count || (selectedDurationCount == null && endDate == target),
                                onClick = {
                                    selectedDurationCount = count
                                    endDate = target
                                    showEndDatePicker = false
                                },
                                label = { Text("${TripleCalendar.toPersianDigits(count)} $unitLabel", fontSize = 11.sp) }
                            )
                        }
                        FilterChip(
                            selected = showEndDatePicker,
                            onClick = { showEndDatePicker = !showEndDatePicker },
                            label = { Text("انتخاب تاریخ", fontSize = 11.sp) }
                        )
                    }
                    if (endDate != null) {
                        val modeHint = when {
                            repeatType == RepeatType.DAILY -> ""
                            selectedDurationCount != null && countOnlyScheduledDays -> " (${TripleCalendar.toPersianDigits(selectedDurationCount!!)} نوبت تعریف‌شده)"
                            selectedDurationCount != null -> " (با احتساب همه روزها)"
                            else -> ""
                        }
                        Text(
                            "پایان تکرار: ${TripleCalendar.formatJalaliFull(endDate!!)}$modeHint",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (showEndDatePicker) {
                        val initEnd = endDate ?: taskDate
                        var eYear by remember(initEnd) { mutableIntStateOf(initEnd.year) }
                        var eMonth by remember(initEnd) { mutableIntStateOf(initEnd.month) }
                        val eDays = TripleCalendar.jalaliMonthLength(eYear, eMonth)
                        val eFirstDow = TripleCalendar.getTripleInfo(CalendarDate(eYear, eMonth, 1)).dayOfWeekIndex
                        val eRows = (eFirstDow + eDays + 6) / 7
                        val startJdn = TripleCalendar.jalaliToJdn(taskDate.year, taskDate.month, taskDate.day)
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)).padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { if (eMonth == 1) { eMonth = 12; eYear -= 1 } else eMonth -= 1 }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.ChevronRight, contentDescription = "ماه قبل")
                                }
                                Text("${TripleCalendar.jalaliMonths[eMonth - 1]} ${TripleCalendar.toPersianDigits(eYear)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { if (eMonth == 12) { eMonth = 1; eYear += 1 } else eMonth += 1 }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.ChevronLeft, contentDescription = "ماه بعد")
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                TripleCalendar.weekDaysShort.forEach { w ->
                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                        Text(w, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            for (r in 0 until eRows) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    for (c in 0 until 7) {
                                        val dayN = r * 7 + c - eFirstDow + 1
                                        if (dayN in 1..eDays) {
                                            val cd = CalendarDate(eYear, eMonth, dayN)
                                            val cdJdn = TripleCalendar.jalaliToJdn(cd.year, cd.month, cd.day)
                                            val isValid = cdJdn >= startJdn
                                            val isSel = cd == endDate
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(28.dp)
                                                    .clip(RoundedCornerShape(7.dp))
                                                    .background(if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent)
                                                    .clickable(enabled = isValid) {
                                                        endDate = cd
                                                        selectedDurationCount = null
                                                        showEndDatePicker = false
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    TripleCalendar.toPersianDigits(dayN),
                                                    fontSize = 11.sp,
                                                    color = when {
                                                        isSel -> Color.White
                                                        !isValid -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f).height(28.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("یادآور اعلان (اختیاری)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }

                if (reminderEnabled) {
                    val context = LocalContext.current
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("ساعت یادآور:", fontSize = 13.sp)
                        OutlinedButton(onClick = {
                            TimePickerDialog(context, { _, h, m ->
                                reminderHour = h
                                reminderMinute = m
                            }, reminderHour, reminderMinute, true).show()
                        }) {
                            Text("ساعت: ${TripleCalendar.toPersianDigits("%02d:%02d".format(reminderHour, reminderMinute))}")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    val item = (existingTask ?: TaskItem(
                        title = title.trim(), labelId = selectedLabelId, startDateKey = taskDate.toKey()
                    )).copy(
                        title = title.trim(), note = note.trim(), labelId = selectedLabelId,
                        startDateKey = taskDate.toKey(),
                        priority = selectedPriority, repeatType = repeatType,
                        endDateKey = if (repeatType == RepeatType.NONE) null else endDate?.toKey(),
                        repeatDaysOfWeek = if (repeatType == RepeatType.WEEKLY) selectedDays else emptySet(),
                        reminderEnabled = reminderEnabled, reminderHour = reminderHour, reminderMinute = reminderMinute
                    )
                    onSave(item)
                }
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
