package com.rooznegar.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.*
import com.rooznegar.app.ui.theme.LocalCardCornerDp

enum class StatsRangeOption(val labelFa: String, val days: Int) {
    WEEK("۷ روز", 7),
    TWO_WEEKS("۱۴ روز", 14),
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
    var activeTab by remember { mutableIntStateOf(0) } // 0=خلاصه, 1=کارها و تمرکز, 2=معنوی و حال
    var selectedHeatmapIdx by remember { mutableIntStateOf(-1) }
    var selectedBarIdx by remember { mutableIntStateOf(-1) }

    val (rangeStartJdn, rangeEndJdn) = when (selectedRange) {
        StatsRangeOption.CUSTOM -> {
            val s = TripleCalendar.jalaliToJdn(customStart.year, customStart.month, customStart.day)
            val e = TripleCalendar.jalaliToJdn(customEnd.year, customEnd.month, customEnd.day)
            if (s <= e) s to e else e to s
        }
        else -> (todayJdn - (selectedRange.days - 1)) to todayJdn
    }
    val rangeLen = (rangeEndJdn - rangeStartJdn + 1).coerceAtLeast(1)

    val rangeDates = remember(rangeStartJdn, rangeEndJdn) {
        (rangeStartJdn..rangeEndJdn).map { TripleCalendar.jdnToJalali(it) }
    }
    val rangeDateKeys = remember(rangeDates) { rangeDates.map { it.toKey() }.toSet() }

    // Daily stats for selected range
    val dailyStats = remember(rangeDates, tasks) {
        rangeDates.map { d ->
            val dk = d.toKey()
            val due = tasks.filter { it.isDueOn(d) }
            val done = due.count { it.statusOn(dk) == TaskStatus.DONE }
            val excused = due.count { it.statusOn(dk) == TaskStatus.EXCUSED }
            val effective = (due.size - excused).coerceAtLeast(0)
            val pct = if (effective > 0) (done * 100f / effective).toInt() else -1
            Triple(d, done to effective, pct)
        }
    }

    val totalEffective = dailyStats.sumOf { it.second.second }
    val totalDone = dailyStats.sumOf { it.second.first }
    val completionPct = if (totalEffective > 0) (totalDone * 100f / totalEffective).toInt() else 0

    // Previous equal-length period comparison
    val prevPct = remember(rangeStartJdn, rangeLen, tasks) {
        var pDone = 0
        var pEff = 0
        for (jdn in (rangeStartJdn - rangeLen) until rangeStartJdn) {
            val d = TripleCalendar.jdnToJalali(jdn)
            val dk = d.toKey()
            val due = tasks.filter { it.isDueOn(d) }
            val done = due.count { it.statusOn(dk) == TaskStatus.DONE }
            val excused = due.count { it.statusOn(dk) == TaskStatus.EXCUSED }
            pDone += done
            pEff += (due.size - excused).coerceAtLeast(0)
        }
        if (pEff > 0) (pDone * 100f / pEff).toInt() else -1
    }
    val deltaPct = if (prevPct >= 0 && totalEffective > 0) completionPct - prevPct else null

    // 40-day heatmap (always last 40 days ending today)
    val heatmap40 = remember(todayJdn, tasks) {
        (todayJdn - 181..todayJdn).map { jdn ->
            val d = TripleCalendar.jdnToJalali(jdn)
            val dk = d.toKey()
            val due = tasks.filter { it.isDueOn(d) }
            val done = due.count { it.statusOn(dk) == TaskStatus.DONE }
            val excused = due.count { it.statusOn(dk) == TaskStatus.EXCUSED }
            val eff = (due.size - excused).coerceAtLeast(0)
            val pct = if (eff > 0) (done * 100f / eff).toInt() else -1
            Triple(d, done to eff, pct)
        }
    }

    // Weekday productivity breakdown (0=Sat .. 6=Fri)
    val weekdayStats = remember(rangeDates, tasks) {
        val doneArr = IntArray(7)
        val effArr = IntArray(7)
        for (d in rangeDates) {
            val jdn = TripleCalendar.jalaliToJdn(d.year, d.month, d.day)
            val dow = ((jdn + 2) % 7 + 7) % 7
            val dk = d.toKey()
            val due = tasks.filter { it.isDueOn(d) }
            doneArr[dow] += due.count { it.statusOn(dk) == TaskStatus.DONE }
            effArr[dow] += (due.size - due.count { it.statusOn(dk) == TaskStatus.EXCUSED }).coerceAtLeast(0)
        }
        (0..6).map { dow ->
            if (effArr[dow] > 0) (doneArr[dow] * 100f / effArr[dow]).toInt() else -1
        }
    }
    val bestDow = weekdayStats.withIndex().filter { it.value >= 0 }.maxByOrNull { it.value }

    // Moral & covenant summary
    val activeCovenants = remember(covenants) { covenants.filter { !it.isArchived } }
    val covResults = remember(rangeDates, activeCovenants, covenantLogs) {
        var met = 0
        var totalEval = 0
        var totalCountSum = 0
        var totalMinuteSum = 0
        var qualSum = 0
        var qualCount = 0
        val causeCounts = mutableMapOf<String, Int>()
        val perCov = mutableMapOf<String, Pair<Int, Int>>() // covId -> (met, eval)

        for (d in rangeDates) {
            val dk = d.toKey()
            for (c in activeCovenants) {
                if (!c.isActiveOn(d)) continue
                val log = covenantLogs["${c.id}_$dk"] ?: continue
                if (!log.isRecorded(c)) continue
                totalEval++
                val cur = perCov[c.id] ?: (0 to 0)
                val isMet = log.meetsThreshold(c)
                if (isMet) met++
                perCov[c.id] = (cur.first + if (isMet) 1 else 0) to (cur.second + 1)
                if (log.value > 0 && c.type == CovenantType.COUNT_TIME) {
                    if (c.unit == CovenantUnit.COUNT) totalCountSum += log.value
                    if (c.unit == CovenantUnit.MINUTE) totalMinuteSum += log.value
                }
                if (log.qualityRating > 0) { qualSum += log.qualityRating; qualCount++ }
                if (!isMet && log.triggerNote.isNotBlank()) {
                    val causeKey = log.triggerNote.trim()
                    causeCounts[causeKey] = (causeCounts[causeKey] ?: 0) + 1
                }
            }
        }
        val avgQual = if (qualCount > 0) (qualSum.toFloat() / qualCount) else 0f
        val topCauses = causeCounts.entries.sortedByDescending { it.value }.take(3).map { "${it.key} (${TripleCalendar.toPersianDigits(it.value)})" }
        CovSummary(met, totalEval, totalCountSum, totalMinuteSum, avgQual, topCauses, perCov)
    }

    val rangeMuhasabahDays = rangeDateKeys.count { it in moralSettings.muhasabahCompletedDates }
    val rangeDeepWork = remember(deepWorkSessions, rangeDateKeys) {
        deepWorkSessions.filter { it.dateKey in rangeDateKeys }
    }
    val totalDeepWorkMin = rangeDeepWork.sumOf { it.minutes }

    // Smart offline insight text
    val smartInsight = remember(bestDow, completionPct, deltaPct, totalDeepWorkMin, covResults) {
        buildString {
            if (bestDow != null && bestDow.value > 0) {
                append("پربازده‌ترین روز شما ${TripleCalendar.weekDaysFull[bestDow.index]}‌ها (${TripleCalendar.toPersianDigits(bestDow.value)}٪) بوده")
            } else {
                append("با ثبت کارها، الگوی بازدهی هفتگی شما اینجا نمایش داده می‌شود")
            }
            if (deltaPct != null && deltaPct != 0) {
                append(if (deltaPct > 0) " و نسبت به دوره قبل ${TripleCalendar.toPersianDigits(deltaPct)}٪ رشد داشته‌اید." else "؛ تمرکز روی اولویت‌های روزانه می‌تواند روند را به بالا برگرداند.")
            } else if (totalDeepWorkMin >= 60) {
                append(" و ${TripleCalendar.toPersianDigits(totalDeepWorkMin / 60)} ساعت کار عمیق ثبت کرده‌اید.")
            } else {
                append(".")
            }
        }
    }

    val animatedRing by animateFloatAsState(
        targetValue = (completionPct / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "statsHeroRing"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("آمار و نمودار پیشرفت", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatsRangeOption.entries.forEach { opt ->
                        val isSel = selectedRange == opt
                        FilterChip(
                            selected = isSel,
                            onClick = {
                                if (opt == StatsRangeOption.CUSTOM) {
                                    showCustomRangeDialog = true
                                } else {
                                    selectedRange = opt
                                    selectedBarIdx = -1
                                }
                            },
                            label = {
                                Text(
                                    if (opt == StatsRangeOption.CUSTOM && selectedRange == StatsRangeOption.CUSTOM)
                                        "${TripleCalendar.formatJalaliShort(customStart)} تا ${TripleCalendar.formatJalaliShort(customEnd)}"
                                    else opt.labelFa,
                                    fontSize = 11.sp
                                )
                            }
                        )
                    }
                }
            }
        }

        // Clean 3-tab segmented switcher
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("خلاصه", "کارها و تمرکز", "معنوی و حال").forEachIndexed { idx, title ->
                        val active = activeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) MaterialTheme.colorScheme.surface else Color.Transparent)
                                .clickable { activeTab = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                title,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        when (activeTab) {
            0 -> {
                // Hero Insight Card
                item {
                    val primaryCol = MaterialTheme.colorScheme.primary
                    Surface(
                        shape = RoundedCornerShape(cornerDp + 2.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val stroke = 7.dp.toPx()
                                        drawArc(
                                            color = primaryCol.copy(alpha = 0.14f),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(stroke, cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = primaryCol,
                                            startAngle = -90f,
                                            sweepAngle = 360f * animatedRing,
                                            useCenter = false,
                                            style = Stroke(stroke, cap = StrokeCap.Round)
                                        )
                                    }
                                    Text(
                                        "${TripleCalendar.toPersianDigits(completionPct)}٪",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryCol
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("امتیاز تعادل بازه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        smartInsight,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 18.sp
                                    )
                                    if (deltaPct != null) {
                                        val up = deltaPct >= 0
                                        val dCol = if (up) Color(0xFF2E7D32) else Color(0xFFC25B4A)
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = dCol.copy(alpha = 0.12f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    if (up) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                                    contentDescription = null,
                                                    tint = dCol,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    "${if (up) "+" else ""}${TripleCalendar.toPersianDigits(deltaPct)}٪ نسبت به دوره قبل",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = dCol
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MiniKpi("انجام‌شده", "${TripleCalendar.toPersianDigits(totalDone)}/${TripleCalendar.toPersianDigits(totalEffective)}", Modifier.weight(1f))
                                MiniKpi("روزهای محاسبه", "${TripleCalendar.toPersianDigits(rangeMuhasabahDays)} روز", Modifier.weight(1f))
                                MiniKpi("کار عمیق", "${TripleCalendar.toPersianDigits(totalDeepWorkMin)} دقیقه", Modifier.weight(1f))
                            }
                        }
                    }
                }

                // 40-day Contribution Heatmap (5 rows x 8 cols)
                item {
                    val primaryCol = MaterialTheme.colorScheme.primary
                    Surface(
                        shape = RoundedCornerShape(cornerDp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("نقشه حرارتی ۶ ماه اخیر", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("کم", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    listOf(0.12f, 0.32f, 0.62f, 0.95f).forEach { a ->
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(primaryCol.copy(alpha = a))
                                        )
                                    }
                                    Text("زیاد", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            val hmScroll = rememberScrollState()
                            LaunchedEffect(Unit) { hmScroll.scrollTo(hmScroll.maxValue) }
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(hmScroll),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (col in 0 until 26) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        for (row in 0 until 7) {
                                            val idx = col * 7 + row
                                            if (idx < heatmap40.size) {
                                                val item = heatmap40[idx]
                                                val pct = item.third
                                                val isSel = selectedHeatmapIdx == idx
                                                val cellColor = when {
                                                    pct < 0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                    pct == 0 -> MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                                                    pct < 40 -> primaryCol.copy(alpha = 0.28f)
                                                    pct < 75 -> primaryCol.copy(alpha = 0.58f)
                                                    else -> primaryCol
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(RoundedCornerShape(3.5.dp))
                                                        .background(cellColor)
                                                        .border(
                                                            if (isSel) 1.5.dp else 0.dp,
                                                            if (isSel) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                                            RoundedCornerShape(3.5.dp)
                                                        )
                                                        .clickable { selectedHeatmapIdx = if (isSel) -1 else idx }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            val selItem = heatmap40.getOrNull(selectedHeatmapIdx)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (selItem != null) {
                                        val (d, pair, pct) = selItem
                                        if (pct >= 0) "${TripleCalendar.formatJalaliFull(d)}: ${TripleCalendar.toPersianDigits(pair.first)} از ${TripleCalendar.toPersianDigits(pair.second)} کار (${TripleCalendar.toPersianDigits(pct)}٪)"
                                        else "${TripleCalendar.formatJalaliFull(d)}: کاری ثبت نشده"
                                    } else {
                                        "برای دیدن آمار دقیق هر روز، روی یکی از مربع‌ها بزنید."
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // Interactive Bar Trend Chart
                item {
                    val primaryCol = MaterialTheme.colorScheme.primary
                    val bars = dailyStats.takeLast(14)
                    Surface(
                        shape = RoundedCornerShape(cornerDp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("روند روزانه (حداکثر ۱۴ روز آخر بازه)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                val sb = bars.getOrNull(selectedBarIdx)
                                if (sb != null) {
                                    Text(
                                        "${TripleCalendar.formatJalaliShort(sb.first)}: ${if (sb.third >= 0) "${TripleCalendar.toPersianDigits(sb.third)}٪" else "بدون کار"}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = primaryCol
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().height(110.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                bars.forEachIndexed { idx, (_, _, pct) ->
                                    val hFrac = if (pct > 0) (pct / 100f).coerceIn(0.08f, 1f) else 0.04f
                                    val isSel = selectedBarIdx == idx
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clickable { selectedBarIdx = if (isSel) -1 else idx },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.72f)
                                                .fillMaxHeight(hFrac * 0.85f)
                                                .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                                .background(
                                                    when {
                                                        pct < 0 -> MaterialTheme.colorScheme.surfaceVariant
                                                        isSel -> primaryCol
                                                        else -> primaryCol.copy(alpha = 0.65f)
                                                    }
                                                )
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            TripleCalendar.toPersianDigits(bars[idx].first.day),
                                            fontSize = 9.sp,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSel) primaryCol else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Weekday Productivity Analysis
                item {
                    val primaryCol = MaterialTheme.colorScheme.primary
                    Surface(
                        shape = RoundedCornerShape(cornerDp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("مقایسه بازدهی روزهای هفته", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            TripleCalendar.weekDaysFull.forEachIndexed { dow, name ->
                                val pct = weekdayStats[dow]
                                val isBest = bestDow?.index == dow && pct > 0
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        name,
                                        fontSize = 11.sp,
                                        fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.width(62.dp)
                                    )
                                    LinearProgressIndicator(
                                        progress = { if (pct >= 0) pct / 100f else 0f },
                                        modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(6.dp)),
                                        color = if (isBest) primaryCol else primaryCol.copy(alpha = 0.55f),
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Text(
                                        if (pct >= 0) "${TripleCalendar.toPersianDigits(pct)}٪" else "—",
                                        fontSize = 11.sp,
                                        fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.width(34.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Labels breakdown
                item {
                    Surface(
                        shape = RoundedCornerShape(cornerDp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("پیشرفت بر اساس برچسب‌ها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            val labelStats = labels.mapNotNull { lbl ->
                                var lDone = 0; var lTotal = 0
                                for (d in rangeDates) {
                                    val dk = d.toKey()
                                    val due = tasks.filter { it.labelId == lbl.id && it.isDueOn(d) }
                                    lDone += due.count { it.statusOn(dk) == TaskStatus.DONE }
                                    lTotal += (due.size - due.count { it.statusOn(dk) == TaskStatus.EXCUSED }).coerceAtLeast(0)
                                }
                                if (lTotal > 0) Triple(lbl, lDone, lTotal) else null
                            }
                            if (labelStats.isEmpty()) {
                                Text("در این بازه کاری با برچسب ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                labelStats.forEach { (lbl, lDone, lTotal) ->
                                    val pct = (lDone * 100f / lTotal).toInt()
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(lbl.colorHex)))
                                                Text(lbl.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                            }
                                            Text("${TripleCalendar.toPersianDigits(pct)}٪ (${TripleCalendar.toPersianDigits(lDone)}/${TripleCalendar.toPersianDigits(lTotal)})", style = MaterialTheme.typography.bodySmall)
                                        }
                                        LinearProgressIndicator(
                                            progress = { pct / 100f },
                                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(6.dp)),
                                            color = Color(lbl.colorHex),
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Deep work sessions
                item {
                    Surface(
                        shape = RoundedCornerShape(cornerDp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("کار عمیق و تمرکز", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "مجموع: ${TripleCalendar.toPersianDigits(totalDeepWorkMin)} دقیقه",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (rangeDeepWork.isEmpty()) {
                                Text("در این بازه هنوز جلسه کار عمیقی ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                rangeDeepWork.take(10).forEachIndexed { idx, s ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            s.taskTitle.takeIf { it.isNotBlank() } ?: "جلسه تمرکز آزاد",
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            "${TripleCalendar.toPersianDigits(s.minutes)} دقیقه",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (idx < rangeDeepWork.take(10).lastIndex) {
                                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                    }
                                }
                            }
                        }
                    }
                }

                // Routine streaks
                item {
                    val routines = tasks.filter { it.repeatType != RepeatType.NONE }
                    Surface(
                        shape = RoundedCornerShape(cornerDp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("زنجیره روتین‌ها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (routines.isEmpty()) {
                                Text("هنوز کار تکراری ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                routines.forEachIndexed { idx, r ->
                                    val streak = computeStreak(r)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(r.title, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                        ) {
                                            Text(
                                                "${TripleCalendar.toPersianDigits(streak)} روز متوالی",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    if (idx < routines.lastIndex) {
                                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Moral & covenants summary + per-covenant rates
                item {
                    Surface(
                        shape = RoundedCornerShape(cornerDp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("خودنگار و عهدها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("موارد موفق: ${TripleCalendar.toPersianDigits(covResults.met)} از ${TripleCalendar.toPersianDigits(covResults.totalEval)}", style = MaterialTheme.typography.bodySmall)
                            Text("روزهای محاسبه: ${TripleCalendar.toPersianDigits(rangeMuhasabahDays)}", style = MaterialTheme.typography.bodySmall)
                            if (covResults.totalCountSum > 0 || covResults.totalMinuteSum > 0) {
                                Text("مجموع ثبت‌شده: ${TripleCalendar.toPersianDigits(covResults.totalCountSum)} عدد • ${TripleCalendar.toPersianDigits(covResults.totalMinuteSum)} دقیقه", style = MaterialTheme.typography.bodySmall)
                            }
                            if (covResults.avgQual > 0f) {
                                Text("میانگین امتیاز کیفی: ${TripleCalendar.toPersianDigits("%.1f".format(covResults.avgQual))} از ۵", style = MaterialTheme.typography.bodySmall)
                            }
                            if (covResults.topCauses.isNotEmpty()) {
                                Text("بیشترین علل لغزش: ${covResults.topCauses.joinToString("، ")}", style = MaterialTheme.typography.labelMedium, color = Color(0xFFB45309))
                            }
                            if (activeCovenants.isNotEmpty() && covResults.perCov.isNotEmpty()) {
                                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                Text("نرخ موفقیت هر عهد:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                activeCovenants.forEach { c ->
                                    val pair = covResults.perCov[c.id] ?: return@forEach
                                    val pct = if (pair.second > 0) (pair.first * 100f / pair.second).toInt() else 0
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(c.title, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                            Text("${TripleCalendar.toPersianDigits(pct)}٪ (${TripleCalendar.toPersianDigits(pair.first)}/${TripleCalendar.toPersianDigits(pair.second)})", style = MaterialTheme.typography.labelSmall)
                                        }
                                        LinearProgressIndicator(
                                            progress = { pct / 100f },
                                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)),
                                            color = MaterialTheme.colorScheme.primary,
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Prayers & Qaza (linked live with daily 5-prayer strip + +/- counters)
                item {
                    var totalPerformed = 0
                    var totalQazaInRange = 0
                    for (dk in rangeDateKeys) {
                        val map = prayers[dk] ?: continue
                        totalPerformed += map.values.count { it.status == PrayerStatus.PERFORMED }
                        totalQazaInRange += map.values.count { it.status == PrayerStatus.QAZA }
                    }
                    val totalQazaRemaining = PrayerType.entries.sumOf { manualQaza[it] ?: 0 }
                    Surface(
                        shape = RoundedCornerShape(cornerDp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("نمازها و قضا", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("نمازهای خوانده‌شده در این بازه: ${TripleCalendar.toPersianDigits(totalPerformed)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            if (totalQazaInRange > 0) {
                                Text("ثبت‌شده به عنوان قضا در این بازه: ${TripleCalendar.toPersianDigits(totalQazaInRange)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB45309))
                            }
                            Text("تعداد و نوع نمازهای قضا (مجموع: ${TripleCalendar.toPersianDigits(totalQazaRemaining)}):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            PrayerType.entries.forEach { pt ->
                                val qCount = manualQaza[pt] ?: 0
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("نماز ${pt.labelFa}", style = MaterialTheme.typography.bodyMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onAdjustManualQaza(pt, -1) },
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier.size(32.dp)
                                        ) { Text("-") }
                                        Text(
                                            TripleCalendar.toPersianDigits(qCount),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.widthIn(min = 24.dp)
                                        )
                                        OutlinedButton(
                                            onClick = { onAdjustManualQaza(pt, 1) },
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier.size(32.dp)
                                        ) { Text("+") }
                                    }
                                }
                            }
                        }
                    }
                }

                // Moods with Donut Chart
                item {
                    val moodEntries = rangeDateKeys.mapNotNull { moods[it] }
                    val moodColors = listOf(Color(0xFF2E7D32), Color(0xFF567360), Color(0xFFD97706), Color(0xFF64748B), Color(0xFFC25B4A))
                    Surface(
                        shape = RoundedCornerShape(cornerDp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("حال‌وهوای روزانه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (moodEntries.isEmpty()) {
                                Text("در این بازه هنوز حالی ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                val counts = MoodLevel.entries.map { m -> m to moodEntries.count { it == m } }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            var start = -90f
                                            val totalF = moodEntries.size.toFloat()
                                            counts.forEachIndexed { idx, (_, cnt) ->
                                                if (cnt > 0) {
                                                    val sweep = (cnt / totalF) * 360f
                                                    drawArc(
                                                        color = moodColors[idx % moodColors.size],
                                                        startAngle = start,
                                                        sweepAngle = sweep,
                                                        useCenter = false,
                                                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Butt)
                                                    )
                                                    start += sweep
                                                }
                                            }
                                        }
                                        Text("${TripleCalendar.toPersianDigits(moodEntries.size)}\nثبت", fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        counts.forEachIndexed { idx, (m, cnt) ->
                                            val pct = (cnt * 100f / moodEntries.size).toInt()
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(moodColors[idx % moodColors.size]))
                                                Text("${m.emoji} ${m.labelFa}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                                Text("${TripleCalendar.toPersianDigits(cnt)} (${TripleCalendar.toPersianDigits(pct)}٪)", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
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
            onApply = { s, e ->
                customStart = s
                customEnd = e
                selectedRange = StatsRangeOption.CUSTOM
                selectedBarIdx = -1
                showCustomRangeDialog = false
            },
            onDismiss = { showCustomRangeDialog = false }
        )
    }
}

private data class CovSummary(
    val met: Int,
    val totalEval: Int,
    val totalCountSum: Int,
    val totalMinuteSum: Int,
    val avgQual: Float,
    val topCauses: List<String>,
    val perCov: Map<String, Pair<Int, Int>>
)

@Composable
private fun MiniKpi(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun CustomDateRangeDialog(
    initialStart: CalendarDate,
    initialEnd: CalendarDate,
    onApply: (CalendarDate, CalendarDate) -> Unit,
    onDismiss: () -> Unit
) {
    var sYear by remember { mutableStateOf(initialStart.year.toString()) }
    var sMonth by remember { mutableIntStateOf(initialStart.month) }
    var sDay by remember { mutableStateOf(initialStart.day.toString()) }
    var sMonthOpen by remember { mutableStateOf(false) }

    var eYear by remember { mutableStateOf(initialEnd.year.toString()) }
    var eMonth by remember { mutableIntStateOf(initialEnd.month) }
    var eDay by remember { mutableStateOf(initialEnd.day.toString()) }
    var eMonthOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب بازه دلخواه", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("تاریخ شروع (شمسی)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = sYear,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) sYear = it },
                        label = { Text("سال") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.05f)
                    )
                    Box(modifier = Modifier.weight(1.1f)) {
                        OutlinedButton(onClick = { sMonthOpen = true }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().height(52.dp)) {
                            Text(TripleCalendar.jalaliMonths[sMonth - 1], fontSize = 11.sp, maxLines = 1)
                        }
                        DropdownMenu(expanded = sMonthOpen, onDismissRequest = { sMonthOpen = false }) {
                            TripleCalendar.jalaliMonths.forEachIndexed { idx, name ->
                                DropdownMenuItem(text = { Text(name) }, onClick = { sMonth = idx + 1; sMonthOpen = false })
                            }
                        }
                    }
                    OutlinedTextField(
                        value = sDay,
                        onValueChange = { if (it.length <= 2 && it.all { c -> c.isDigit() }) sDay = it },
                        label = { Text("روز") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.75f)
                    )
                }

                Text("تاریخ پایان (شمسی)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = eYear,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) eYear = it },
                        label = { Text("سال") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.05f)
                    )
                    Box(modifier = Modifier.weight(1.1f)) {
                        OutlinedButton(onClick = { eMonthOpen = true }, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().height(52.dp)) {
                            Text(TripleCalendar.jalaliMonths[eMonth - 1], fontSize = 11.sp, maxLines = 1)
                        }
                        DropdownMenu(expanded = eMonthOpen, onDismissRequest = { eMonthOpen = false }) {
                            TripleCalendar.jalaliMonths.forEachIndexed { idx, name ->
                                DropdownMenuItem(text = { Text(name) }, onClick = { eMonth = idx + 1; eMonthOpen = false })
                            }
                        }
                    }
                    OutlinedTextField(
                        value = eDay,
                        onValueChange = { if (it.length <= 2 && it.all { c -> c.isDigit() }) eDay = it },
                        label = { Text("روز") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.75f)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val sy = (sYear.toIntOrNull() ?: initialStart.year).coerceIn(1350, 1450)
                val sd = (sDay.toIntOrNull() ?: initialStart.day).coerceIn(1, TripleCalendar.jalaliMonthLength(sy, sMonth))
                val ey = (eYear.toIntOrNull() ?: initialEnd.year).coerceIn(1350, 1450)
                val ed = (eDay.toIntOrNull() ?: initialEnd.day).coerceIn(1, TripleCalendar.jalaliMonthLength(ey, eMonth))
                onApply(CalendarDate(sy, sMonth, sd), CalendarDate(ey, eMonth, ed))
            }) { Text("اعمال بازه") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
