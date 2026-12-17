package com.rooznegar.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.*
import com.rooznegar.app.ui.theme.LocalCardCornerDp
import com.rooznegar.app.ui.theme.LocalCardStyle
import com.rooznegar.app.model.CardVisualStyle

private enum class StatsRangeOption(val labelFa: String, val days: Int) {
    TODAY("امروز", 1),
    WEEK("۷ روز", 7),
    MONTH("۳۰ روز", 30),
    QUARTER("۹۰ روز", 90),
    CUSTOM("بازه دلخواه", 0)
}

@Composable
fun StatsScreen(
    today: CalendarDate,
    tasks: List<TaskItem>,
    labels: List<TaskLabel>,
    prayers: Map<String, Map<PrayerType, PrayerEntry>>,
    manualQaza: Map<PrayerType, Int>,
    moods: Map<String, MoodLevel>,
    deepWorkSessions: List<DeepWorkSession>,
    covenants: List<CovenantItem>,
    covenantLogs: Map<String, CovenantDailyLog>,
    moralSettings: MoralModuleSettings,
    onAdjustManualQaza: (PrayerType, Int) -> Unit,
    computeStreak: (TaskItem) -> Int
) {
    val todayJdn = TripleCalendar.jalaliToJdn(today.year, today.month, today.day)
    val cornerDp = LocalCardCornerDp.current.dp

    var selectedRange by remember { mutableStateOf(StatsRangeOption.MONTH) }
    var customStart by remember { mutableStateOf(TripleCalendar.jdnToJalali(todayJdn - 13)) }
    var customEnd by remember { mutableStateOf(today) }
    var showCustomRangeDialog by remember { mutableStateOf(false) }

    val (startJdn, endJdn) = remember(selectedRange, customStart, customEnd, todayJdn) {
        if (selectedRange == StatsRangeOption.CUSTOM) {
            val s = TripleCalendar.jalaliToJdn(customStart.year, customStart.month, customStart.day)
            val e = TripleCalendar.jalaliToJdn(customEnd.year, customEnd.month, customEnd.day)
            if (s <= e) s to e else e to s
        } else {
            (todayJdn - (selectedRange.days - 1)) to todayJdn
        }
    }
    val totalDaysInRange = (endJdn - startJdn + 1).coerceAtLeast(1)

    // Collapsible drawer states
    var trendExpanded by remember { mutableStateOf(true) }
    var moodExpanded by remember { mutableStateOf(true) }
    var prayerExpanded by remember { mutableStateOf(false) }
    var labelExpanded by remember { mutableStateOf(false) }
    var moralExpanded by remember { mutableStateOf(true) }
    var deepWorkExpanded by remember { mutableStateOf(true) }
    var routinesExpanded by remember { mutableStateOf(false) }

    // Compute task totals & daily completion ratios
    var rangeTotal = 0
    var rangeDone = 0
    var rangePartial = 0
    val dailyTaskRatios = mutableListOf<Pair<String, Float>>()
    for (j in startJdn..endJdn) {
        val d = TripleCalendar.jdnToJalali(j)
        val key = d.toKey()
        val due = tasks.filter { it.isDueOn(d) }
        val dDone = due.count { it.statusOn(key) == TaskStatus.DONE }
        val dPartial = due.count { it.statusOn(key) == TaskStatus.PARTIAL }
        rangeTotal += due.size
        rangeDone += dDone
        rangePartial += dPartial
        val ratio = if (due.isEmpty()) 0f else (dDone.toFloat() / due.size.toFloat()).coerceIn(0f, 1f)
        dailyTaskRatios.add(TripleCalendar.toPersianDigits("${d.month}/${d.day}") to ratio)
    }

    // Deep Work stats in range
    val rangeDateKeys = remember(startJdn, endJdn) {
        (startJdn..endJdn).map { TripleCalendar.jdnToJalali(it).toKey() }.toSet()
    }
    val rangeDeepSessions = remember(deepWorkSessions, rangeDateKeys) {
        deepWorkSessions.filter { it.dateKey in rangeDateKeys }
    }
    val totalDeepMinutes = rangeDeepSessions.sumOf { it.minutes }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("آمار و نمودار پیشرفت", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatsRangeOption.entries.forEach { opt ->
                        FilterChip(
                            selected = selectedRange == opt,
                            onClick = {
                                if (opt == StatsRangeOption.CUSTOM) {
                                    showCustomRangeDialog = true
                                } else {
                                    selectedRange = opt
                                }
                            },
                            label = { Text(opt.labelFa, fontSize = 12.sp) }
                        )
                    }
                }
                if (selectedRange == StatsRangeOption.CUSTOM) {
                    Text(
                        "بازه: ${TripleCalendar.formatJalaliShort(customStart)} تا ${TripleCalendar.formatJalaliShort(customEnd)} (${TripleCalendar.toPersianDigits(totalDaysInRange)} روز)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Top KPI summary row
        item {
            val pct = if (rangeTotal == 0) 0 else (rangeDone * 100) / rangeTotal
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("انجام کارها", "${TripleCalendar.toPersianDigits(pct)}٪", "${TripleCalendar.toPersianDigits(rangeDone)} از ${TripleCalendar.toPersianDigits(rangeTotal)}", cornerDp, Modifier.weight(1f))
                KpiCard("انجام ناقص", TripleCalendar.toPersianDigits(rangePartial), "در این بازه", cornerDp, Modifier.weight(1f))
                KpiCard("کار عمیق", "${TripleCalendar.toPersianDigits(totalDeepMinutes)} د", "${TripleCalendar.toPersianDigits(rangeDeepSessions.size)} جلسه", cornerDp, Modifier.weight(1f))
            }
        }

        // 1. Daily Completion Trend Chart (Collapsible)
        item {
            CollapsibleStatsCard(
                title = "نمودار روند انجام کارها",
                subtitle = "${TripleCalendar.toPersianDigits(totalDaysInRange)} روز اخیر",
                expanded = trendExpanded,
                cornerDp = cornerDp,
                onToggle = { trendExpanded = !trendExpanded }
            ) {
                val displayBars = if (dailyTaskRatios.size <= 14) {
                    dailyTaskRatios
                } else {
                    val step = (dailyTaskRatios.size + 13) / 14
                    dailyTaskRatios.chunked(step).map { chunk ->
                        val avg = chunk.map { it.second }.average().toFloat()
                        chunk.first().first to avg
                    }
                }
                BarTrendChart(
                    bars = displayBars,
                    barColor = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        // 2. Mood ("حالم چطوره؟") Stats (Collapsible)
        item {
            val moodCounts = MoodLevel.entries.associateWith { m ->
                rangeDateKeys.count { dk -> moods[dk] == m }
            }
            val totalMoodDays = moodCounts.values.sum()
            CollapsibleStatsCard(
                title = "آمار حال و احوال (حالم چطوره؟)",
                subtitle = if (totalMoodDays == 0) "ثبت نشده" else "${TripleCalendar.toPersianDigits(totalMoodDays)} روز ثبت‌شده",
                expanded = moodExpanded,
                cornerDp = cornerDp,
                onToggle = { moodExpanded = !moodExpanded }
            ) {
                if (totalMoodDays == 0) {
                    Text("در این بازه هنوز حالی ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MoodLevel.entries.forEach { m ->
                            val cnt = moodCounts[m] ?: 0
                            val ratio = cnt.toFloat() / totalMoodDays.toFloat()
                            val pct = (ratio * 100).toInt()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("${m.emoji} ${m.labelFa}", modifier = Modifier.width(88.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp))
                                )
                                Text("${TripleCalendar.toPersianDigits(cnt)} (${TripleCalendar.toPersianDigits(pct)}٪)", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(56.dp))
                            }
                        }
                    }
                }
            }
        }

        // 3. KhodNegar Stats (Collapsible)
        item {
            var covTotalEval = 0
            var covMet = 0
            var totalCountSum = 0
            var totalMinuteSum = 0
            var qualSum = 0
            var qualCount = 0
            val causeFreq = mutableMapOf<String, Int>()
            val activeCovs = covenants.filter { !it.isArchived }
            rangeDateKeys.forEach { dk ->
                activeCovs.forEach { c ->
                    val log = covenantLogs["${c.id}__${dk}"]
                    if (log != null && log.isRecorded(c)) {
                        covTotalEval++
                        if (log.meetsThreshold(c)) covMet++
                        if (c.type == CovenantType.COUNT_TIME) {
                            if (c.unit == CovenantUnit.COUNT) totalCountSum += log.value else totalMinuteSum += log.value
                        }
                        if (c.type == CovenantType.QUALITY && log.qualityRating > 0) {
                            qualSum += log.qualityRating
                            qualCount++
                        }
                        if (log.triggerNote.isNotBlank() && !log.meetsThreshold(c)) {
                            log.triggerNote.split("،", ",").map { it.trim() }.filter { it.isNotBlank() }.forEach { tag ->
                                causeFreq[tag] = (causeFreq[tag] ?: 0) + 1
                            }
                        }
                    }
                }
            }
            val adherencePct = if (covTotalEval == 0) 0 else (covMet * 100) / covTotalEval
            val topCauses = causeFreq.entries.sortedByDescending { it.value }.take(3).map { "${it.key} (${TripleCalendar.toPersianDigits(it.value)})" }

            CollapsibleStatsCard(
                title = "آمار خودنگار (مشارطه و محاسبه)",
                subtitle = "پایبندی: ${TripleCalendar.toPersianDigits(adherencePct)}٪",
                expanded = moralExpanded,
                cornerDp = cornerDp,
                onToggle = { moralExpanded = !moralExpanded }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("موارد موفق: ${TripleCalendar.toPersianDigits(covMet)} از ${TripleCalendar.toPersianDigits(covTotalEval)}", style = MaterialTheme.typography.bodySmall)
                        Text("روزهای محاسبه: ${TripleCalendar.toPersianDigits(rangeDateKeys.count { it in moralSettings.muhasabahCompletedDates })}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (totalCountSum > 0 || totalMinuteSum > 0) {
                        Text("مجموع ثبت‌شده: ${TripleCalendar.toPersianDigits(totalCountSum)} عدد • ${TripleCalendar.toPersianDigits(totalMinuteSum)} دقیقه", style = MaterialTheme.typography.bodySmall)
                    }
                    if (qualCount > 0) {
                        val avgQual = String.format("%.1f", qualSum.toFloat() / qualCount)
                        Text("میانگین امتیاز کیفی: ${TripleCalendar.toPersianDigits(avgQual)} از ۵", style = MaterialTheme.typography.bodySmall)
                    }
                    if (topCauses.isNotEmpty()) {
                        Text("بیشترین علل لغزش: ${topCauses.joinToString("، ")}", style = MaterialTheme.typography.labelMedium, color = Color(0xFFB45309))
                    }
                }
            }
        }

        // 4. Deep Work Stats (Collapsible)
        item {
            val dwBars = remember(startJdn, endJdn, rangeDeepSessions) {
                val raw = (startJdn..endJdn).map { j ->
                    val d = TripleCalendar.jdnToJalali(j)
                    val dk = d.toKey()
                    val mins = rangeDeepSessions.filter { it.dateKey == dk }.sumOf { it.minutes }
                    TripleCalendar.toPersianDigits("${d.month}/${d.day}") to mins
                }
                val chunked = if (raw.size <= 14) raw else {
                    val step = (raw.size + 13) / 14
                    raw.chunked(step).map { ch -> ch.first().first to ch.sumOf { it.second } }
                }
                val maxM = (chunked.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                chunked.map { it.first to (it.second.toFloat() / maxM.toFloat()) }
            }
            CollapsibleStatsCard(
                title = "آمار کار عمیق و تمرکز",
                subtitle = "${TripleCalendar.toPersianDigits(totalDeepMinutes)} دقیقه (${TripleCalendar.toPersianDigits(rangeDeepSessions.size)} جلسه)",
                expanded = deepWorkExpanded,
                cornerDp = cornerDp,
                onToggle = { deepWorkExpanded = !deepWorkExpanded }
            ) {
                if (rangeDeepSessions.isEmpty()) {
                    Text("در این بازه هنوز جلسه کار عمیقی ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BarTrendChart(
                            bars = dwBars,
                            barColor = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        rangeDeepSessions.take(4).forEach { s ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(s.taskTitle.ifBlank { "تمرکز آزاد" }, style = MaterialTheme.typography.bodySmall)
                                Text("${TripleCalendar.toPersianDigits(s.minutes)} دقیقه", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // 5. Prayers & Qaza (Collapsible)
        item {
            var totalPerformed = 0
            rangeDateKeys.forEach { key ->
                prayers[key]?.values?.forEach { e ->
                    if (e.status == PrayerStatus.PERFORMED) totalPerformed++
                }
            }
            val totalQaza = PrayerType.entries.sumOf { pt ->
                prayers.values.count { day -> day[pt]?.status == PrayerStatus.QAZA } + (manualQaza[pt] ?: 0)
            }
            CollapsibleStatsCard(
                title = "آمار نماز و قضا",
                subtitle = "${TripleCalendar.toPersianDigits(totalPerformed)} خوانده‌شده • ${TripleCalendar.toPersianDigits(totalQaza)} قضا",
                expanded = prayerExpanded,
                cornerDp = cornerDp,
                onToggle = { prayerExpanded = !prayerExpanded }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("نمازهای خوانده‌شده در این بازه: ${TripleCalendar.toPersianDigits(totalPerformed)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    Text("تعداد و نوع نمازهای قضا:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    PrayerType.entries.forEach { pt ->
                        val fromDays = prayers.values.count { day -> day[pt]?.status == PrayerStatus.QAZA }
                        val qCount = fromDays + (manualQaza[pt] ?: 0)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("نماز ${pt.labelFa}", style = MaterialTheme.typography.bodyMedium)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onAdjustManualQaza(pt, -1) },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(28.dp)
                                ) { Text("-") }
                                Text(
                                    text = "${TripleCalendar.toPersianDigits(qCount)} قضا",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (qCount > 0) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary
                                )
                                OutlinedButton(
                                    onClick = { onAdjustManualQaza(pt, 1) },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(28.dp)
                                ) { Text("+") }
                            }
                        }
                    }
                }
            }
        }

        // 6. Labels Progress (Collapsible)
        item {
            CollapsibleStatsCard(
                title = "پیشرفت بر اساس برچسب",
                subtitle = "${TripleCalendar.toPersianDigits(labels.size)} برچسب",
                expanded = labelExpanded,
                cornerDp = cornerDp,
                onToggle = { labelExpanded = !labelExpanded }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    labels.forEach { lbl ->
                        var lTotal = 0
                        var lDone = 0
                        for (j in startJdn..endJdn) {
                            val d = TripleCalendar.jdnToJalali(j)
                            val key = d.toKey()
                            val due = tasks.filter { it.labelId == lbl.id && it.isDueOn(d) }
                            lTotal += due.size
                            lDone += due.count { it.statusOn(key) == TaskStatus.DONE }
                        }
                        val pct = if (lTotal == 0) 0 else (lDone * 100) / lTotal
                        val progress = if (lTotal == 0) 0f else lDone.toFloat() / lTotal
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(lbl.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color(lbl.colorHex))
                                Text("${TripleCalendar.toPersianDigits(pct)}٪ (${TripleCalendar.toPersianDigits(lDone)}/${TripleCalendar.toPersianDigits(lTotal)})", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                color = Color(lbl.colorHex),
                                trackColor = Color(lbl.colorHex).copy(alpha = 0.16f)
                            )
                        }
                    }
                }
            }
        }

        // 7. Routines Streak (Collapsible)
        item {
            val routines = tasks.filter { it.repeatType != RepeatType.NONE }
            CollapsibleStatsCard(
                title = "زنجیره عادت‌ها و روتین‌ها",
                subtitle = "${TripleCalendar.toPersianDigits(routines.size)} روتین فعال",
                expanded = routinesExpanded,
                cornerDp = cornerDp,
                onToggle = { routinesExpanded = !routinesExpanded }
            ) {
                if (routines.isEmpty()) {
                    Text("هنوز کار تکراری ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        routines.forEach { r ->
                            val streak = computeStreak(r)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(r.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(r.repeatType.labelFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("${TripleCalendar.toPersianDigits(streak)} روز متوالی", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomRangeDialog) {
        CustomDateRangeDialog(
            initialStart = customStart,
            initialEnd = customEnd,
            onDismiss = { showCustomRangeDialog = false },
            onApply = { s, e ->
                customStart = s
                customEnd = e
                selectedRange = StatsRangeOption.CUSTOM
                showCustomRangeDialog = false
            }
        )
    }
}

@Composable
private fun KpiCard(title: String, value: String, subtitle: String, cornerDp: androidx.compose.ui.unit.Dp, modifier: Modifier) {
    val cStyle = LocalCardStyle.current
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(cornerDp),
        border = when (cStyle) {
            CardVisualStyle.BORDERED -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            CardVisualStyle.TINTED -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            CardVisualStyle.ELEVATED -> null
        },
        elevation = CardDefaults.cardElevation(if (cStyle == CardVisualStyle.ELEVATED) 2.dp else 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CollapsibleStatsCard(
    title: String,
    subtitle: String,
    expanded: Boolean,
    cornerDp: androidx.compose.ui.unit.Dp,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    val cStyle = LocalCardStyle.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerDp),
        border = when (cStyle) {
            CardVisualStyle.BORDERED -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            CardVisualStyle.TINTED -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            CardVisualStyle.ELEVATED -> null
        },
        elevation = CardDefaults.cardElevation(if (cStyle == CardVisualStyle.ELEVATED) 2.dp else 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                content()
            }
        }
    }
}

@Composable
private fun BarTrendChart(
    bars: List<Pair<String, Float>>,
    barColor: Color,
    trackColor: Color
) {
    if (bars.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
            val count = bars.size
            val slotW = size.width / count.toFloat()
            val barW = (slotW * 0.56f).coerceIn(6.dp.toPx(), 24.dp.toPx())
            val h = size.height
            bars.forEachIndexed { idx, (_, ratio) ->
                val x = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                val fillH = (h * ratio.coerceIn(0f, 1f)).coerceAtLeast(if (ratio > 0f) 4.dp.toPx() else 0f)
                if (fillH > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, h - fillH),
                        size = Size(barW, fillH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(bars.first().first, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (bars.size > 2) {
                Text(bars[bars.size / 2].first, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(bars.last().first, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CustomDateRangeDialog(
    initialStart: CalendarDate,
    initialEnd: CalendarDate,
    onDismiss: () -> Unit,
    onApply: (CalendarDate, CalendarDate) -> Unit
) {
    var startDate by remember { mutableStateOf(initialStart) }
    var endDate by remember { mutableStateOf(initialEnd) }
    var editingStart by remember { mutableStateOf(true) }

    val active = if (editingStart) startDate else endDate
    fun shiftDay(delta: Int) {
        val jdn = TripleCalendar.jalaliToJdn(active.year, active.month, active.day) + delta
        val next = TripleCalendar.jdnToJalali(jdn)
        if (editingStart) startDate = next else endDate = next
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب بازه دلخواه", fontWeight = FontWeight.Bold) },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = editingStart,
                            onClick = { editingStart = true },
                            label = { Text("از: ${TripleCalendar.formatJalaliShort(startDate)}", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = !editingStart,
                            onClick = { editingStart = false },
                            label = { Text("تا: ${TripleCalendar.formatJalaliShort(endDate)}", fontSize = 11.sp) }
                        )
                    }
                    Text(TripleCalendar.formatJalaliFull(active), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { shiftDay(-7) }, modifier = Modifier.weight(1f)) { Text("-۷ روز", fontSize = 11.sp) }
                        OutlinedButton(onClick = { shiftDay(-1) }, modifier = Modifier.weight(1f)) { Text("-۱ روز", fontSize = 11.sp) }
                        OutlinedButton(onClick = { shiftDay(1) }, modifier = Modifier.weight(1f)) { Text("+۱ روز", fontSize = 11.sp) }
                        OutlinedButton(onClick = { shiftDay(7) }, modifier = Modifier.weight(1f)) { Text("+۷ روز", fontSize = 11.sp) }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onApply(startDate, endDate) }) { Text("اعمال بازه") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
