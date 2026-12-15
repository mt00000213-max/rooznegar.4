package com.rooznegar.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.ProjectItem
import com.rooznegar.app.model.ProjectUnit

@Composable
fun AddEditProjectDialog(
    existing: ProjectItem?,
    defaultAddToDaily: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (ProjectItem) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var unit by remember { mutableStateOf(existing?.unit ?: ProjectUnit.PAGE) }
    var currentStr by remember { mutableStateOf((existing?.currentProgress ?: 0).toString()) }
    var totalStr by remember { mutableStateOf((existing?.totalTarget ?: 100).toString()) }
    var addToDaily by remember { mutableStateOf(existing?.addToDailyTasks ?: defaultAddToDaily) }
    var quotaStr by remember { mutableStateOf((existing?.dailyQuota ?: 1).toString()) }
    var selectedDays by remember { mutableStateOf(existing?.dailyDaysOfWeek ?: emptySet()) }
    var isActive by remember { mutableStateOf(existing?.isActive ?: true) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(if (existing == null) "پروژه / مسیر جدید" else "ویرایش پروژه", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    modifier = Modifier.fillMaxWidth().pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus(); keyboardController?.hide() }) }.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title, onValueChange = { title = it },
                        label = { Text("نام کتاب، دوره، مستند یا هدف") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() }),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("واحد شمارش:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ProjectUnit.entries.forEach { u ->
                            FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u.labelFa, fontSize = 12.sp) })
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = currentStr, onValueChange = { currentStr = it.filter { c -> c.isDigit() } },
                            label = { Text("انجام‌شده") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() }),
                            singleLine = true, modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = totalStr, onValueChange = { totalStr = it.filter { c -> c.isDigit() } },
                            label = { Text("کل هدف") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() }),
                            singleLine = true, modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("افزودن به کارهای روزانه", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Switch(checked = addToDaily, onCheckedChange = { addToDaily = it })
                    }

                    if (addToDaily) {
                        OutlinedTextField(
                            value = quotaStr, onValueChange = { quotaStr = it.filter { c -> c.isDigit() } },
                            label = { Text("تعداد در هر نوبت (${unit.labelFa})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() }),
                            singleLine = true, modifier = Modifier.fillMaxWidth()
                        )

                        Text("روزهای انجام در هفته:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilterChip(
                                selected = selectedDays.isEmpty(),
                                onClick = { selectedDays = emptySet() },
                                label = { Text("همه روزها", fontSize = 11.sp) }
                            )
                            TripleCalendar.weekDaysShort.forEachIndexed { idx, dayName ->
                                val isSel = selectedDays.contains(idx)
                                FilterChip(
                                    selected = isSel,
                                    onClick = {
                                        selectedDays = if (isSel) selectedDays - idx else selectedDays + idx
                                    },
                                    label = { Text(dayName, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("پروژه فعال است", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Switch(checked = isActive, onCheckedChange = { isActive = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    val tot = (totalStr.toIntOrNull() ?: 100).coerceAtLeast(1)
                    val cur = (currentStr.toIntOrNull() ?: 0).coerceIn(0, tot)
                    val q = (quotaStr.toIntOrNull() ?: 1).coerceAtLeast(1)
                    val item = (existing ?: ProjectItem(title = title.trim())).copy(
                        title = title.trim(), unit = unit, currentProgress = cur,
                        totalTarget = tot, addToDailyTasks = addToDaily, dailyQuota = q,
                        dailyDaysOfWeek = if (addToDaily) selectedDays else emptySet(),
                        isActive = isActive
                    )
                    onSave(item)
                }
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
