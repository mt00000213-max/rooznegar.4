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
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
    onDelete: () -> Unit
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

    val containerColor = when {
        isDone -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        cardStyle == CardVisualStyle.TINTED -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderStroke = when (cardStyle) {
        CardVisualStyle.BORDERED -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        CardVisualStyle.TINTED -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
        CardVisualStyle.ELEVATED -> null
    }
    val elevation = if (cardStyle == CardVisualStyle.ELEVATED) 1.5.dp else 0.dp

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onEdit() },
        shape = RoundedCornerShape(cornerDp),
        border = borderStroke,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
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

                    if (isPartial) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFD97706).copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("انجام ناقص", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD97706), fontWeight = FontWeight.Medium)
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

            if (task.repeatType != RepeatType.NONE && onToggleExcused != null) {
                TextButton(
                    onClick = onToggleExcused,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 1.dp)
                ) {
                    Text(
                        if (isExcused) "عادی" else "استراحت",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isExcused) Color(0xFF0284C7) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            TextButton(
                onClick = onTogglePartial,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                modifier = Modifier.height(28.dp)
            ) {
                Text(if (isPartial) "کامل؟" else "ناقص", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD97706))
            }

            IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "ویرایش", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color(0xFFEF4444).copy(alpha = 0.8f), modifier = Modifier.size(17.dp))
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
