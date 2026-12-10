package com.rooznegar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.AppSettings
import com.rooznegar.app.model.AppThemePalette
import com.rooznegar.app.model.CardVisualStyle
import com.rooznegar.app.notifications.NotificationScheduler

@Composable
fun SettingsDialog(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onAddQuote: (String) -> Unit,
    onRemoveQuote: (String) -> Unit,
    onTestNotification: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var newQuote by remember { mutableStateOf("") }
    var editingTimeTarget by remember { mutableStateOf<Pair<String, Int>?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(min = 460.dp, max = 670.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تنظیمات روزنگار", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "بستن")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("ظاهر و زیبایی", "اعلان و جملات", "تقویم و صدا").forEachIndexed { idx, title ->
                        val active = selectedTab == idx
                        FilterChip(
                            selected = active,
                            onClick = { selectedTab = idx },
                            label = { Text(title, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            Text("پالت رنگی", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            AppThemePalette.entries.chunked(4).forEach { rowPalettes ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    rowPalettes.forEach { pal ->
                                        val selected = settings.themePalette == pal
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f).clickable { onUpdateSettings(settings.copy(themePalette = pal)) }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(pal.primaryHex))
                                                    .border(if (selected) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(pal.labelFa, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }

                            HorizontalDivider()

                            SettingSwitchRow(
                                title = "حالت تاریک (Dark Mode)",
                                subtitle = "پس‌زمینه تیره و آرامش‌بخش برای شب",
                                checked = settings.darkMode,
                                onCheckedChange = { onUpdateSettings(settings.copy(darkMode = it)) }
                            )

                            SettingSwitchRow(
                                title = "گرادیان رنگی هدر امروز",
                                subtitle = "ترکیب دو رنگ لطیف در کارت بالای صفحه امروز",
                                checked = settings.headerGradient,
                                onCheckedChange = { onUpdateSettings(settings.copy(headerGradient = it)) }
                            )

                            SettingSwitchRow(
                                title = "حالت نمایش فشرده",
                                subtitle = "نمایش تعداد بیشتر کار در یک صفحه",
                                checked = settings.compactMode,
                                onCheckedChange = { onUpdateSettings(settings.copy(compactMode = it)) }
                            )

                            Text("سبک کارت‌ها", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CardVisualStyle.entries.forEach { st ->
                                    FilterChip(
                                        selected = settings.cardStyle == st,
                                        onClick = { onUpdateSettings(settings.copy(cardStyle = st)) },
                                        label = { Text(st.labelFa, fontSize = 10.sp) }
                                    )
                                }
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

                            Text("اندازه متن", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(0.9f to "کوچک", 1.0f to "متعادل", 1.12f to "بزرگ").forEach { (sc, label) ->
                                    FilterChip(
                                        selected = kotlin.math.abs(settings.fontScale - sc) < 0.03f,
                                        onClick = { onUpdateSettings(settings.copy(fontScale = sc)) },
                                        label = { Text(label, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }

                        1 -> {
                            SettingSwitchRow(
                                title = "نوتیفیکیشن وظایف",
                                subtitle = "ارسال یادآور برای کارهای زمان‌دار",
                                checked = settings.taskNotificationsEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(taskNotificationsEnabled = it)) }
                            )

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

                            SettingSwitchRow(
                                title = "بسته جملات معنوی",
                                subtitle = "ارسال جملات شهدا و بزرگان با ذکر سند",
                                checked = settings.spiritualPackEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(spiritualPackEnabled = it)) }
                            )

                            if (settings.spiritualPackEnabled) {
                                Text("تعداد جمله در روز:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    (1..5).forEach { count ->
                                        FilterChip(
                                            selected = settings.spiritualDailyCount == count,
                                            onClick = { onUpdateSettings(settings.copy(spiritualDailyCount = count)) },
                                            label = { Text("${TripleCalendar.toPersianDigits(count)}", fontSize = 11.sp) }
                                        )
                                    }
                                }

                                val count = settings.spiritualDailyCount.coerceIn(1, 5)
                                val defaults = NotificationScheduler.defaultSpiritualTimes(count)
                                Text("ساعت ارسال (اختیاری؛ پیش‌فرض خودکار بین ساعت‌ها تقسیم می‌شود):", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (i in 0 until count) {
                                        val customStr = settings.spiritualTimes.getOrNull(i)
                                        val (h, m) = customStr?.let { NotificationScheduler.parseTime(it) } ?: defaults[i]
                                        val label = TripleCalendar.toPersianDigits("%02d:%02d".format(h, m))
                                        AssistChip(
                                            onClick = { editingTimeTarget = "SPIRITUAL" to i },
                                            label = { Text(label, fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }

                            HorizontalDivider()

                            SettingSwitchRow(
                                title = "نوتیفیکیشن جملات شخصی",
                                subtitle = "${TripleCalendar.toPersianDigits(settings.customQuotes.size)} جمله شخصی ثبت شده",
                                checked = settings.motivationalEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(motivationalEnabled = it)) }
                            )

                            if (settings.motivationalEnabled) {
                                Text("ساعت‌های ارسال روزانه:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                val mTimes = settings.motivationalTimes.ifEmpty { listOf("08:00") }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    mTimes.chunked(3).forEachIndexed { rowIdx, chunk ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            chunk.forEachIndexed { colIdx, tStr ->
                                                val realIdx = rowIdx * 3 + colIdx
                                                InputChip(
                                                    selected = true,
                                                    onClick = { editingTimeTarget = "MOTIVATIONAL" to realIdx },
                                                    label = { Text(TripleCalendar.toPersianDigits(tStr), fontSize = 11.sp) },
                                                    trailingIcon = if (mTimes.size > 1) {
                                                        {
                                                            Icon(
                                                                Icons.Default.Close,
                                                                contentDescription = "حذف ساعت",
                                                                modifier = Modifier.size(14.dp).clickable {
                                                                    val updated = mTimes.toMutableList().apply { removeAt(realIdx) }
                                                                    onUpdateSettings(settings.copy(motivationalTimes = updated))
                                                                }
                                                            )
                                                        }
                                                    } else null
                                                )
                                            }
                                        }
                                    }
                                    TextButton(
                                        onClick = { editingTimeTarget = "MOTIVATIONAL_ADD" to -1 },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("افزودن ساعت جدید", fontSize = 12.sp)
                                    }
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = !settings.motivationalOnlyCustom,
                                        onClick = { onUpdateSettings(settings.copy(motivationalOnlyCustom = false)) },
                                        label = { Text("جملات من + پیش‌فرض", fontSize = 11.sp) }
                                    )
                                    FilterChip(
                                        selected = settings.motivationalOnlyCustom,
                                        onClick = { onUpdateSettings(settings.copy(motivationalOnlyCustom = true)) },
                                        label = { Text("فقط جملات من", fontSize = 11.sp) }
                                    )
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = !settings.motivationalSequential,
                                        onClick = { onUpdateSettings(settings.copy(motivationalSequential = false)) },
                                        label = { Text("ارسال تصادفی", fontSize = 11.sp) }
                                    )
                                    FilterChip(
                                        selected = settings.motivationalSequential,
                                        onClick = { onUpdateSettings(settings.copy(motivationalSequential = true)) },
                                        label = { Text("ارسال به ترتیب", fontSize = 11.sp) }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = newQuote,
                                        onValueChange = { newQuote = it },
                                        label = { Text("افزودن جمله شخصی") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            if (newQuote.isNotBlank()) { onAddQuote(newQuote); newQuote = "" }
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) { Text("ثبت") }
                                }

                                settings.customQuotes.forEach { q ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(q, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                            IconButton(onClick = { onRemoveQuote(q) }, modifier = Modifier.size(26.dp)) {
                                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            SettingSwitchRow(
                                title = "صدای تیک انجام کار",
                                subtitle = "پخش صدای لطیف هنگام تیک زدن کارها",
                                checked = settings.tickSoundEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(tickSoundEnabled = it)) }
                            )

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
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("بستن") }
            }
        }
    }

    if (editingTimeTarget != null) {
        val (mode, idx) = editingTimeTarget!!
        val initialPair = when (mode) {
            "SPIRITUAL" -> {
                val count = settings.spiritualDailyCount.coerceIn(1, 5)
                val defs = NotificationScheduler.defaultSpiritualTimes(count)
                settings.spiritualTimes.getOrNull(idx)?.let { NotificationScheduler.parseTime(it) } ?: defs.getOrElse(idx) { 9 to 0 }
            }
            "MOTIVATIONAL" -> {
                settings.motivationalTimes.getOrNull(idx)?.let { NotificationScheduler.parseTime(it) } ?: (8 to 0)
            }
            else -> 12 to 0
        }
        var pickedHour by remember(editingTimeTarget) { mutableIntStateOf(initialPair.first) }
        var pickedMin by remember(editingTimeTarget) { mutableIntStateOf(initialPair.second) }

        AlertDialog(
            onDismissRequest = { editingTimeTarget = null },
            title = { Text("تنظیم ساعت ارسال", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ساعت", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { pickedHour = (pickedHour + 23) % 24 }) { Text("-") }
                            Text(TripleCalendar.toPersianDigits("%02d".format(pickedHour)), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { pickedHour = (pickedHour + 1) % 24 }) { Text("+") }
                        }
                    }
                    Text(":", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("دقیقه", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { pickedMin = (pickedMin + 55) % 60 }) { Text("-") }
                            Text(TripleCalendar.toPersianDigits("%02d".format(pickedMin)), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { pickedMin = (pickedMin + 5) % 60 }) { Text("+") }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val formatted = "%02d:%02d".format(pickedHour, pickedMin)
                    when (mode) {
                        "SPIRITUAL" -> {
                            val count = settings.spiritualDailyCount.coerceIn(1, 5)
                            val defs = NotificationScheduler.defaultSpiritualTimes(count)
                            val list = MutableList(count) { i ->
                                settings.spiritualTimes.getOrNull(i) ?: "%02d:%02d".format(defs[i].first, defs[i].second)
                            }
                            if (idx in list.indices) list[idx] = formatted
                            onUpdateSettings(settings.copy(spiritualTimes = list))
                        }
                        "MOTIVATIONAL" -> {
                            val list = settings.motivationalTimes.ifEmpty { listOf("08:00") }.toMutableList()
                            if (idx in list.indices) list[idx] = formatted
                            onUpdateSettings(settings.copy(motivationalTimes = list))
                        }
                        "MOTIVATIONAL_ADD" -> {
                            val list = (settings.motivationalTimes + formatted).distinct()
                            onUpdateSettings(settings.copy(motivationalTimes = list))
                        }
                    }
                    editingTimeTarget = null
                }) { Text("تایید") }
            },
            dismissButton = { TextButton(onClick = { editingTimeTarget = null }) { Text("لغو") } }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
