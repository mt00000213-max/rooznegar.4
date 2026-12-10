package com.rooznegar.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.AppSettings
import com.rooznegar.app.model.AppThemePalette

@Composable
fun SettingsDialog(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onAddQuote: (String) -> Unit,
    onRemoveQuote: (String) -> Unit,
    onTestNotification: () -> Unit,
    onDismiss: () -> Unit
) {
    var newQuote by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تنظیمات و ظاهر", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("رنگ و تم برنامه", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                AppThemePalette.entries.chunked(4).forEach { rowPalettes ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        rowPalettes.forEach { pal ->
                            val selected = settings.themePalette == pal
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f).clickable { onUpdateSettings(settings.copy(themePalette = pal)) }
                            ) {
                                Box(
                                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(pal.primaryHex))
                                        .border(if (selected) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(pal.labelFa, fontSize = 10.sp)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("حالت تاریک (Dark Mode)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Switch(checked = settings.darkMode, onCheckedChange = { onUpdateSettings(settings.copy(darkMode = it)) })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("گرادیان رنگی هدر امروز", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Switch(checked = settings.headerGradient, onCheckedChange = { onUpdateSettings(settings.copy(headerGradient = it)) })
                }

                Text("انحنای گوشه کارت‌ها", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10 to "تیز", 18 to "متعادل", 24 to "گرد").forEach { (dpVal, label) ->
                        FilterChip(
                            selected = settings.cardCornerDp == dpVal,
                            onClick = { onUpdateSettings(settings.copy(cardCornerDp = dpVal)) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }

                Text("اندازه متن برنامه", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.9f to "کوچک", 1.0f to "عادی", 1.12f to "بزرگ").forEach { (sc, label) ->
                        FilterChip(
                            selected = kotlin.math.abs(settings.fontScale - sc) < 0.03f,
                            onClick = { onUpdateSettings(settings.copy(fontScale = sc)) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("صدای تیک انجام کار", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("پخش صدای لطیف هنگام تیک زدن", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = settings.tickSoundEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(tickSoundEnabled = it)) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("نوتیفیکیشن وظایف", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("ارسال یادآور برای کارهای زمان‌دار", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = settings.taskNotificationsEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(taskNotificationsEnabled = it)) }
                    )
                }

                OutlinedButton(
                    onClick = onTestNotification,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ارسال اعلان امتحانی")
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("بسته جملات معنوی", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("ارسال جملات شهدا و بزرگان با ذکر سند", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = settings.spiritualPackEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(spiritualPackEnabled = it)) }
                    )
                }

                if (settings.spiritualPackEnabled) {
                    Text("تعداد جمله در روز:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        (1..5).forEach { count ->
                            FilterChip(
                                selected = settings.spiritualDailyCount == count,
                                onClick = { onUpdateSettings(settings.copy(spiritualDailyCount = count)) },
                                label = { Text("${TripleCalendar.toPersianDigits(count)} جمله", fontSize = 11.sp) }
                            )
                        }
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("نوتیفیکیشن انگیزشی شخصی", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        val timeText = "%02d:%02d".format(settings.motivationalHour, settings.motivationalMinute)
                        Text("ساعت ${TripleCalendar.toPersianDigits(timeText)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = settings.motivationalEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(motivationalEnabled = it)) }
                    )
                }

                if (settings.motivationalEnabled) {
                    OutlinedTextField(
                        value = newQuote, onValueChange = { newQuote = it },
                        label = { Text("افزودن جمله شخصی دلخواه") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (newQuote.isNotBlank()) { onAddQuote(newQuote); newQuote = "" }
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) { Text("افزودن") }

                    settings.customQuotes.forEach { q ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("• $q", fontSize = 12.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onRemoveQuote(q) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                HorizontalDivider()

                Text("تنظیم دقیق تقویم قمری (روز)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf(-2, -1, 0, 1, 2).forEach { off ->
                        FilterChip(
                            selected = settings.hijriOffsetDays == off,
                            onClick = { onUpdateSettings(settings.copy(hijriOffsetDays = off)) },
                            label = {
                                val txt = if (off > 0) "+${TripleCalendar.toPersianDigits(off)}" else TripleCalendar.toPersianDigits(off)
                                Text(txt, fontSize = 12.sp)
                            }
                        )
                    }
                }
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("بستن") } }
    )
}
