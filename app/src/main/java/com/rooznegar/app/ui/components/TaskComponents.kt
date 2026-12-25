package com.rooznegar.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import com.rooznegar.app.calendar.CalendarDate
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.*
import com.rooznegar.app.ui.theme.LocalCardCornerDp
import com.rooznegar.app.ui.theme.LocalCardStyle
import com.rooznegar.app.ui.theme.cardBorderStroke
import com.rooznegar.app.ui.theme.cardContainerColor
import com.rooznegar.app.ui.theme.cardShadowElevation
import com.rooznegar.app.ui.theme.LocalCompactMode

@Composable
fun TaskCard(
    task: TaskItem,
    label: TaskLabel?,
    dateKey: String,
    onToggleDone: () -> Unit,
    onTogglePartial: () -> Unit,
    onToggleExcused: (() -> Unit)? = null,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onEditOnlyThisDay: (() -> Unit)? = null,
    onMarkMissed: (() -> Unit)? = null,
    onMoveToDate: ((CalendarDate) -> Unit)? = null,
    onSkipOccurrence: (() -> Unit)? = null,
    inGroup: Boolean = false
) {
    val cornerDp = LocalCardCornerDp.current.dp
    val cardStyle = LocalCardStyle.current
    val compact = LocalCompactMode.current
    val vPad = if (compact) 10.dp else 14.dp

    val status = task.statusOn(dateKey)
    val isDone = status == TaskStatus.DONE
    val isPartial = status == TaskStatus.PARTIAL
    val isExcused = status == TaskStatus.EXCUSED
    val labelColor = Color(label?.colorHex ?: 0xFF64748B)

    val checkBg by animateColorAsState(
        targetValue = when (status) {
            TaskStatus.DONE -> MaterialTheme.colorScheme.primary
            TaskStatus.PARTIAL -> Color(0xFFD97706)
            TaskStatus.EXCUSED -> Color(0xFF0284C7)
            else -> Color.Transparent
        },
        label = "checkBg"
    )

    val containerColor = if (isDone) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else cardContainerColor()
    val borderStroke = cardBorderStroke()
    val elevation = cardShadowElevation()

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onEdit() },
        shape = if (inGroup) RoundedCornerShape(0.dp) else RoundedCornerShape(cornerDp),
        border = if (inGroup) null else borderStroke,
        colors = CardDefaults.cardColors(containerColor = if (inGroup) (if (isDone) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f) else Color.Transparent) else containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (inGroup) 0.dp else elevation)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 12.dp, top = vPad - 4.dp, bottom = vPad - 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onToggleDone() },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(23.dp)
                        .clip(CircleShape)
                        .background(checkBg)
                        .border(
                            width = if (status == TaskStatus.NONE) 1.5.dp else 0.dp,
                            color = if (status == TaskStatus.NONE) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f) else Color.Transparent,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    else if (isPartial) Icon(Icons.Default.HorizontalRule, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    else if (isExcused) Icon(Icons.Default.Pause, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (task.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = task.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(if (compact) 5.dp else 8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (task.isMuaqabah) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFD97706).copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("جبران", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB45309), fontWeight = FontWeight.Bold)
                        }
                    }

                    if (task.priority != TaskPriority.NORMAL) {
                        val pCol = Color(task.priority.colorHex)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(pCol.copy(alpha = 0.13f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(task.priority.labelFa, style = MaterialTheme.typography.labelSmall, color = pCol, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isExcused) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF0284C7).copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("استراحت • زنجیره محفوظ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0284C7), fontWeight = FontWeight.Medium)
                        }
                    }

                    if (label != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(labelColor.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(label.name, style = MaterialTheme.typography.labelSmall, color = labelColor, fontWeight = FontWeight.Medium)
                        }
                    }

                    if (task.repeatType != RepeatType.NONE) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Repeat, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(task.repeatType.labelFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    if (task.reminderEnabled) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsNone, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(TripleCalendar.toPersianDigits("%02d:%02d".format(task.reminderHour, task.reminderMinute)), style = MaterialTheme.typography.labelSmall, color = Color(0xFFD97706))
                        }
                    }
                }
            }

            val isMoralDailyTask = task.title.contains("مشارطه") || task.title.contains("محاسبه")
            var menuExpanded by remember { mutableStateOf(false) }
            var showRecurringEditChoice by remember { mutableStateOf(false) }
            var showMoveDialog by remember { mutableStateOf(false) }
            var showCustomDateMove by remember { mutableStateOf(false) }

            val triggerEdit: () -> Unit = {
                if (task.repeatType != RepeatType.NONE && onEditOnlyThisDay != null) {
                    showRecurringEditChoice = true
                } else {
                    onEdit()
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "گزینه‌ها",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("ویرایش") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        onClick = { menuExpanded = false; triggerEdit() }
                    )
                    if (onMarkMissed != null) {
                        DropdownMenuItem(
                            text = { Text("انجام نشد") },
                            leadingIcon = { Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(18.dp)) },
                            onClick = { menuExpanded = false; onMarkMissed() }
                        )
                    }
                    if (onMoveToDate != null || onSkipOccurrence != null) {
                        DropdownMenuItem(
                            text = { Text("انتقال") },
                            leadingIcon = { Icon(Icons.Default.FastForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) },
                            onClick = { menuExpanded = false; showMoveDialog = true }
                        )
                    }
                    if (task.repeatType != RepeatType.NONE && onToggleExcused != null && !isMoralDailyTask) {
                        DropdownMenuItem(
                            text = { Text(if (isExcused) "برگشت به حالت عادی" else "استراحت (حفظ زنجیره)") },
                            onClick = { menuExpanded = false; onToggleExcused() }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("حذف", color = Color(0xFFC25B4A)) },
                        leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFC25B4A), modifier = Modifier.size(18.dp)) },
                        onClick = { menuExpanded = false; onDelete() }
                    )
                }
            }

            if (showRecurringEditChoice) {
                AlertDialog(
                    onDismissRequest = { showRecurringEditChoice = false },
                    title = { Text("ویرایش وظیفه تکراری", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                    text = { Text("می‌خواهید تغییرات روی کدام بخش اعمال شود؟", style = MaterialTheme.typography.bodyMedium) },
                    confirmButton = {
                        Button(onClick = { showRecurringEditChoice = false; onEditOnlyThisDay?.invoke() }) {
                            Text("فقط همین روز")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRecurringEditChoice = false; onEdit() }) {
                            Text("کل وظیفه")
                        }
                    }
                )
            }

            if (showMoveDialog) {
                val curDate = CalendarDate.fromKey(dateKey) ?: TripleCalendar.todayJalali()
                val tomorrowDate = TripleCalendar.addDays(TripleCalendar.todayJalali(), 1)
                AlertDialog(
                    onDismissRequest = { showMoveDialog = false },
                    title = { Text("انتقال وظیفه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("این نوبت «${task.title}» به کجا منتقل شود؟", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (onMoveToDate != null) {
                                OutlinedButton(
                                    onClick = { showMoveDialog = false; onMoveToDate(tomorrowDate) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("فردا (${TripleCalendar.formatJalaliShort(tomorrowDate)})")
                                }
                                OutlinedButton(
                                    onClick = { showMoveDialog = false; showCustomDateMove = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("تاریخ دلخواه")
                                }
                            }
                            if (onSkipOccurrence != null) {
                                TextButton(
                                    onClick = { showMoveDialog = false; onSkipOccurrence() },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("صرف‌نظر از این نوبت", color = Color(0xFFB45309))
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showMoveDialog = false }) { Text("انصراف") }
                    }
                )
            }

            if (showCustomDateMove && onMoveToDate != null) {
                val baseDate = CalendarDate.fromKey(dateKey) ?: TripleCalendar.todayJalali()
                val quickDates = (1..7).map { TripleCalendar.addDays(TripleCalendar.todayJalali(), it) }
                AlertDialog(
                    onDismissRequest = { showCustomDateMove = false },
                    title = { Text("انتخاب تاریخ جدید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            quickDates.forEach { d ->
                                val tr = TripleCalendar.getTripleInfo(d)
                                OutlinedButton(
                                    onClick = { showCustomDateMove = false; onMoveToDate(d) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("${TripleCalendar.weekDaysFull[tr.dayOfWeekIndex]}، ${TripleCalendar.formatJalaliShort(d)}")
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showCustomDateMove = false }) { Text("بستن") }
                    }
                )
            }
        }
    }
}

@Composable
fun LabelFilterRow(
    labels: List<TaskLabel>,
    selectedLabelId: String?,
    onSelect: (String?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedLabelId == null,
            onClick = { onSelect(null) },
            shape = RoundedCornerShape(20.dp),
            label = { Text("همه", style = MaterialTheme.typography.labelMedium) }
        )
        labels.forEach { lbl ->
            FilterChip(
                selected = selectedLabelId == lbl.id,
                onClick = { onSelect(if (selectedLabelId == lbl.id) null else lbl.id) },
                shape = RoundedCornerShape(20.dp),
                label = { Text(lbl.name, style = MaterialTheme.typography.labelMedium) },
                leadingIcon = {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(lbl.colorHex)))
                }
            )
        }
    }
}
