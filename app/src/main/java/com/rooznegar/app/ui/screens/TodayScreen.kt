package com.rooznegar.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import kotlin.math.sin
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
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.PersianOccasions
import com.rooznegar.app.calendar.PrayerTimesCalculator
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.*
import com.rooznegar.app.ui.components.AddEditProjectDialog
import com.rooznegar.app.ui.components.LabelFilterRow
import com.rooznegar.app.ui.components.TaskCard
import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.rooznegar.app.R
import com.rooznegar.app.ui.theme.LocalCardCornerDp
import com.rooznegar.app.ui.theme.cardBorderStroke
import com.rooznegar.app.ui.theme.cardContainerColor
import com.rooznegar.app.ui.theme.cardShadowElevation
import com.rooznegar.app.ui.theme.LocalSectionGapDp
import java.io.File
import kotlin.math.roundToInt

@Composable
fun TodayScreen(
    today: CalendarDate,
    activeDate: CalendarDate,
    onSelectActiveDate: (CalendarDate) -> Unit,
    hijriOffsetDays: Int,
    prayerCityId: String,
    showGlobalOccasions: Boolean,
    showRevolutionOccasions: Boolean,
    onOpenPrayerSettings: () -> Unit,
    headerGradient: Boolean,
    userName: String = "",
    dailyMotto: String = "",
    showSevenDayStrip: Boolean = true,
    weekStripStyle: String = "SHORT_TOP",
    showPrayerTimesBar: Boolean = true,
    showDailyPrayersRow: Boolean = false,
    showDeepWorkCard: Boolean = true,
    showSleepCard: Boolean = true,
    sleepSummaryText: String = "برنامه خواب و اذکار شب",
    onOpenSleep: () -> Unit = {},
    showProjectsCard: Boolean = true,
    showMoodRow: Boolean = false,
    todaySectionOrder: List<String> = DEFAULT_TODAY_SECTION_ORDER,
    headerBgPreset: String = "MOUNTAINS",
    headerBgScrimAlpha: Float = 0.42f,
    headerTextContrastMode: String = "AUTO",
    headerBgAnimation: String = "BOTH",
    onOpenNotebooks: () -> Unit = {},
    onOpenAddTask: () -> Unit = {},
    tasks: List<TaskItem>,
    labels: List<TaskLabel>,
    todayPrayers: Map<PrayerType, PrayerEntry>,
    todayMood: MoodLevel?,
    projects: List<ProjectItem>,
    deepWorkMinutesToday: Int,
    onOpenDeepWork: () -> Unit,
    onToggleProjectActive: (String) -> Unit,
    missedMuhasabahDates: List<CalendarDate>,
    onOpenMissedMuhasabah: (CalendarDate) -> Unit,
    onSelectMood: (MoodLevel) -> Unit,
    onUpdatePrayer: (PrayerType, PrayerEntry) -> Unit,
    isTodayClosed: Boolean,
    onToggleCloseToday: () -> Unit,
    overdueOccurrences: List<OverdueOccurrence>,
    onOpenSearch: () -> Unit,
    onToggleDone: (String, String) -> Unit,
    onTogglePartial: (String, String) -> Unit,
    onToggleExcused: (String, String) -> Unit,
    onEditTaskOnlyThisDay: ((TaskItem, CalendarDate) -> Unit)? = null,
    onMarkTaskMissed: ((String, String) -> Unit)? = null,
    onMoveTaskToDate: ((TaskItem, CalendarDate, CalendarDate) -> Unit)? = null,
    onSkipTaskOccurrence: ((String, String) -> Unit)? = null,
    onResolveOverdueOccurrence: (OverdueOccurrence, String) -> Unit,
    onBatchResolveOverdue: (List<OverdueOccurrence>, String) -> Unit,
    onMoveOverdueOccurrencesCustomDate: (List<OverdueOccurrence>, CalendarDate) -> Unit,
    onSaveProject: (ProjectItem) -> Unit,
    onUpdateProjectProgress: (String, Int) -> Unit,
    onDeleteProject: (String) -> Unit,
    onEditTask: (TaskItem) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val cornerDp = LocalCardCornerDp.current.dp

    var selectedLabelId by remember { mutableStateOf<String?>(null) }
    var prayersExpanded by remember { mutableStateOf(false) }
    var overdueExpanded by remember { mutableStateOf(false) }
    var projectsExpanded by remember { mutableStateOf(false) }
    var showProjectDialog by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<ProjectItem?>(null) }
    var directInputProject by remember { mutableStateOf<ProjectItem?>(null) }
    var directInputText by remember { mutableStateOf("") }
    var customMoveOccurrences by remember { mutableStateOf<List<OverdueOccurrence>>(emptyList()) }
    var selectedOverdueKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showCloseSummaryDialog by remember { mutableStateOf(false) }

    val todayKey = activeDate.toKey()
    val todayJdn = TripleCalendar.jalaliToJdn(today.year, today.month, today.day)
    val activeJdn = TripleCalendar.jalaliToJdn(activeDate.year, activeDate.month, activeDate.day)
    val isViewingToday = activeDate == today
    val isPastAutoClosed = activeJdn < todayJdn
    val effectiveClosed = isTodayClosed || isPastAutoClosed
    val stripDates = remember(todayJdn) { (-3..3).map { TripleCalendar.jdnToJalali(todayJdn + it) } }

    val triple = TripleCalendar.getTripleInfo(activeDate, hijriOffsetDays)
    val todayOccasions = remember(triple.jalali, triple.hijri, triple.gregorian, showGlobalOccasions, showRevolutionOccasions) {
        PersianOccasions.getOccasions(triple.jalali, triple.hijri, triple.gregorian, showGlobalOccasions, showRevolutionOccasions)
    }

    val prayerCity = remember(prayerCityId) { PrayerTimesCalculator.cityById(prayerCityId) }
    val prayerTimes = remember(activeDate, prayerCity) { PrayerTimesCalculator.calculate(activeDate, prayerCity) }
    var nowMinutes by remember {
        val cal = java.util.Calendar.getInstance()
        mutableIntStateOf(cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE))
    }
    LaunchedEffect(Unit) {
        while (true) {
            val cal = java.util.Calendar.getInstance()
            nowMinutes = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
            kotlinx.coroutines.delay(30_000L)
        }
    }
    val nextPrayer = remember(prayerTimes, nowMinutes) { PrayerTimesCalculator.nextPrayer(prayerTimes, nowMinutes) }

    val dueToday = tasks.filter { it.isDueOn(activeDate) }
    val filtered = if (selectedLabelId == null) dueToday else dueToday.filter { it.labelId == selectedLabelId }
    val sorted = filtered.sortedWith(
        compareBy<TaskItem> { it.statusOn(todayKey) == TaskStatus.DONE }
            .thenBy { it.priority.sortOrder }
    )

    val completedCount = dueToday.count { it.statusOn(todayKey) == TaskStatus.DONE }
    val totalCount = dueToday.size

    val headerModifier = if (headerGradient) {
        Modifier.fillMaxWidth().clip(RoundedCornerShape(cornerDp + 4.dp)).background(
            Brush.horizontalGradient(
                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
            )
        ).padding(16.dp)
    } else {
        Modifier.fillMaxWidth().clip(RoundedCornerShape(cornerDp + 4.dp))
            .background(MaterialTheme.colorScheme.primary).padding(16.dp)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(LocalSectionGapDp.current),
        contentPadding = PaddingValues(top = 10.dp, bottom = 96.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text("روزنگار", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onOpenNotebooks,
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.EditNote, contentDescription = "دفترچه یادداشت", modifier = Modifier.size(19.dp))
                        }
                    }
                    Surface(
                        onClick = onOpenSearch,
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Search, contentDescription = "جستجو", modifier = Modifier.size(18.dp))
                        }
                    }
                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Settings, contentDescription = "تنظیمات", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item(key = "hero_header") {
            val ctx = LocalContext.current
            val progressTarget = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
            val animProgress by animateFloatAsState(targetValue = progressTarget, animationSpec = tween(420), label = "heroRing")
            val pct = (progressTarget * 100f).roundToInt()
            val primaryCol = MaterialTheme.colorScheme.primary
            val midMin = ((prayerTimes.midnightMinutes % 1440) + 1440) % 1440
            val isSahar = if (midMin < prayerTimes.fajrMinutes) {
                nowMinutes in midMin until prayerTimes.fajrMinutes
            } else {
                nowMinutes >= midMin || nowMinutes < prayerTimes.fajrMinutes
            }
            val greetingBase = when {
                isSahar -> "سحر به‌خیر"
                nowMinutes < 11 * 60 -> "صبح به‌خیر"
                nowMinutes < 15 * 60 -> "ظهر به‌خیر"
                nowMinutes < prayerTimes.maghribMinutes -> "عصر به‌خیر"
                else -> "شب به‌خیر"
            }
            val greeting = if (userName.isNotBlank()) "$greetingBase، ${userName.trim()}!" else "$greetingBase!"
            val remainingTasks = (totalCount - completedCount).coerceAtLeast(0)

            val builtInRes = when (headerBgPreset) {
                "N1" -> R.drawable.header_bg_n1
                "N2" -> R.drawable.header_bg_n2
                "N3" -> R.drawable.header_bg_n3
                "N4" -> R.drawable.header_bg_n4
                "N5" -> R.drawable.header_bg_n5
                "N6" -> R.drawable.header_bg_n6
                "N7" -> R.drawable.header_bg_n7
                "N8" -> R.drawable.header_bg_n8
                "N9" -> R.drawable.header_bg_n9
                "N10" -> R.drawable.header_bg_n10
                "U1" -> R.drawable.header_bg_u1
                "U2" -> R.drawable.header_bg_u2
                "U3" -> R.drawable.header_bg_u3
                "U4" -> R.drawable.header_bg_u4
                "U5" -> R.drawable.header_bg_u5
                "U6" -> R.drawable.header_bg_u6
                "U7" -> R.drawable.header_bg_u7
                "A1" -> R.drawable.header_bg_a1
                "A2" -> R.drawable.header_bg_a2
                "A3" -> R.drawable.header_bg_a3
                "A4" -> R.drawable.header_bg_a4
                "A5" -> R.drawable.header_bg_a5
                "A6" -> R.drawable.header_bg_a6
                "A7" -> R.drawable.header_bg_a7
                "A8" -> R.drawable.header_bg_a8
                "A9" -> R.drawable.header_bg_a9
                "A10" -> R.drawable.header_bg_a10
                "MOUNTAINS" -> R.drawable.header_bg_mountains
                "SAGE" -> R.drawable.header_bg_sage
                "TWILIGHT" -> R.drawable.header_bg_twilight
                "ARCH" -> R.drawable.header_bg_arch
                "AMBER" -> R.drawable.header_bg_amber
                else -> 0
            }
            val customBitmap = remember(headerBgPreset) {
                if (headerBgPreset == "CUSTOM") {
                    val f = File(ctx.filesDir, "header_bg.jpg")
                    if (f.exists()) try {
                        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                        BitmapFactory.decodeFile(f.absolutePath, opts)?.asImageBitmap()
                    } catch (_: Exception) { null } else null
                } else null
            }
            val hasPhoto = builtInRes != 0 || customBitmap != null
            val headerLuminance = remember(headerBgPreset, builtInRes) {
                if (!hasPhoto) 0.25f else {
                    val opts = BitmapFactory.Options().apply { inSampleSize = 32 }
                    val bmp: android.graphics.Bitmap? = try {
                        when {
                            headerBgPreset == "CUSTOM" -> {
                                val f = File(ctx.filesDir, "header_bg.jpg")
                                if (f.exists()) BitmapFactory.decodeFile(f.absolutePath, opts) else null
                            }
                            builtInRes != 0 -> BitmapFactory.decodeResource(ctx.resources, builtInRes, opts)
                            else -> null
                        }
                    } catch (_: Exception) { null }
                    if (bmp == null) 0.25f else {
                        val stepX = (bmp.width / 8).coerceAtLeast(1)
                        val stepY = (bmp.height / 6).coerceAtLeast(1)
                        var sum = 0.0
                        var cnt = 0
                        var y = 0
                        while (y < bmp.height) {
                            var x = 0
                            while (x < bmp.width) {
                                val c = bmp.getPixel(x, y)
                                sum += 0.299 * android.graphics.Color.red(c) + 0.587 * android.graphics.Color.green(c) + 0.114 * android.graphics.Color.blue(c)
                                cnt++
                                x += stepX
                            }
                            y += stepY
                        }
                        bmp.recycle()
                        if (cnt > 0) (sum / (cnt * 255.0)).toFloat() else 0.25f
                    }
                }
            }
            val useDarkHeaderText = when (headerTextContrastMode) {
                "DARK_TEXT" -> true
                "LIGHT_TEXT" -> false
                else -> hasPhoto && headerLuminance > 0.62f
            }
            val fgMain = when {
                !hasPhoto -> MaterialTheme.colorScheme.onSurface
                useDarkHeaderText -> Color(0xFF1A1613)
                else -> Color.White
            }
            val fgSub = if (hasPhoto) Color.White.copy(alpha = 0.86f) else MaterialTheme.colorScheme.onSurfaceVariant
            val ringCol = if (hasPhoto) Color.White else primaryCol
            val ringTrack = if (hasPhoto) Color.White.copy(alpha = 0.28f) else primaryCol.copy(alpha = 0.14f)

            Surface(
                shape = RoundedCornerShape(cornerDp + 2.dp),
                color = if (hasPhoto) MaterialTheme.colorScheme.surface else cardContainerColor(),
                shadowElevation = if (hasPhoto) 2.dp else cardShadowElevation(),
                border = if (hasPhoto) BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)) else cardBorderStroke(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().heightIn(min = if (hasPhoto) 204.dp else 0.dp)) {
                    val animActive = false
                    // Scene-specific subtle optical motion (no fake floating shapes)
                    val isWindScene = headerBgPreset in setOf("U5", "U6", "A3", "A8")
                    val isHorizonScene = headerBgPreset in setOf("U4", "U7", "A2", "A4", "A6", "A9", "MOUNTAINS", "SAGE")
                    val isWarmLightScene = headerBgPreset in setOf("A5", "A7", "A10", "AMBER", "TWILIGHT")

                    val kbTransition = rememberInfiniteTransition(label = "sceneMotion")
                    val kbScale by kbTransition.animateFloat(
                        initialValue = if (isHorizonScene) 1.03f else 1.01f,
                        targetValue = if (isWindScene) 1.045f else 1.065f,
                        animationSpec = infiniteRepeatable(
                            tween(if (isWindScene) 11000 else 22000, easing = FastOutSlowInEasing),
                            RepeatMode.Reverse
                        ),
                        label = "kbScale"
                    )
                    val kbTransX by kbTransition.animateFloat(
                        initialValue = if (isHorizonScene) -14f else if (isWindScene) -5f else -6f,
                        targetValue = if (isHorizonScene) 14f else if (isWindScene) 5f else 6f,
                        animationSpec = infiniteRepeatable(
                            tween(if (isHorizonScene) 28000 else if (isWindScene) 9500 else 24000, easing = FastOutSlowInEasing),
                            RepeatMode.Reverse
                        ),
                        label = "kbTransX"
                    )
                    val kbTransY by kbTransition.animateFloat(
                        initialValue = -3f,
                        targetValue = 3f,
                        animationSpec = infiniteRepeatable(
                            tween(if (isWindScene) 13000 else 26000, easing = FastOutSlowInEasing),
                            RepeatMode.Reverse
                        ),
                        label = "kbTransY"
                    )
                    val warmShimmer by kbTransition.animateFloat(
                        initialValue = 0.0f,
                        targetValue = if (isWarmLightScene) 0.11f else 0.0f,
                        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                        label = "warmShimmer"
                    )

                    val imgMod = if (animActive) {
                        Modifier.matchParentSize().graphicsLayer {
                            scaleX = kbScale
                            scaleY = kbScale
                            translationX = kbTransX
                            translationY = kbTransY
                        }
                    } else Modifier.matchParentSize()

                    if (customBitmap != null) {
                        Image(
                            bitmap = customBitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = imgMod
                        )
                    } else if (builtInRes != 0) {
                        Image(
                            painter = painterResource(builtInRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = imgMod
                        )
                    }
                    if (hasPhoto) {
                        val bottomAlpha = headerBgScrimAlpha.coerceIn(0.22f, 0.80f)
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            (if (useDarkHeaderText) Color.White else Color(0xFF14100D)).copy(alpha = (bottomAlpha * 0.16f).coerceIn(0.04f, 0.22f)),
                                            (if (useDarkHeaderText) Color.White else Color(0xFF14100D)).copy(alpha = (bottomAlpha * 0.40f).coerceIn(0.10f, 0.36f)),
                                            (if (useDarkHeaderText) Color.White else Color(0xFF14100D)).copy(alpha = (bottomAlpha * 0.72f).coerceIn(0.18f, 0.62f))
                                        )
                                    )
                                )
                        )
                        if (animActive && isWarmLightScene) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(Color(0xFFFFB76B).copy(alpha = warmShimmer))
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = if (hasPhoto) 20.dp else 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Right: Folded calendar leaf
                            Surface(
                                onClick = { onSelectActiveDate(today) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (hasPhoto) Color.White.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.width(56.dp).height(60.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        TripleCalendar.toPersianDigits(triple.jalali.day),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = fgMain,
                                        lineHeight = 22.sp
                                    )
                                    Text(
                                        TripleCalendar.jalaliMonths[triple.jalali.month - 1],
                                        fontSize = 9.5.sp,
                                        color = fgSub,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            // Center: Greeting, motto, count & calm End Day pill
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = greeting,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = fgMain,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (dailyMotto.isNotBlank()) dailyMotto
                                    else "${TripleCalendar.toPersianDigits(completedCount)} از ${TripleCalendar.toPersianDigits(totalCount)} انجام شده • ${TripleCalendar.toPersianDigits(remainingTasks)} مانده",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = fgSub,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Surface(
                                    onClick = {
                                        val wasClosed = isTodayClosed
                                        onToggleCloseToday()
                                        if (!wasClosed) showCloseSummaryDialog = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        hasPhoto -> Color.White.copy(alpha = if (isTodayClosed) 0.30f else 0.20f)
                                        isTodayClosed -> primaryCol.copy(alpha = 0.12f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isTodayClosed) Icons.Default.Lock else Icons.Default.DoneAll,
                                            contentDescription = null,
                                            tint = if (hasPhoto) Color.White else if (isTodayClosed) primaryCol else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = when {
                                                !isViewingToday && effectiveClosed -> "بسته شده • قابل ویرایش"
                                                isTodayClosed -> "بسته شد (بازگشایی)"
                                                else -> "پایان امروز"
                                            },
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (hasPhoto) Color.White else if (isTodayClosed) primaryCol else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            // Left: Animated Circular Progress Ring
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(50.dp)) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = 4.5.dp.toPx()
                                    drawArc(
                                        color = ringTrack,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = ringCol,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animProgress,
                                        useCenter = false,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                }
                                Text(
                                    text = "${TripleCalendar.toPersianDigits(pct)}٪",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = fgMain
                                )
                            }
                        }

                        if (todayOccasions.isNotEmpty()) {
                            Text(
                                text = todayOccasions.joinToString(" • ") { it.title },
                                style = MaterialTheme.typography.labelSmall,
                                color = fgSub,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        val activeSectionOrder = todaySectionOrder.filter { it in DEFAULT_TODAY_SECTION_ORDER }.toMutableList().apply {
            DEFAULT_TODAY_SECTION_ORDER.forEach { if (it !in this) add(it) }
        }
        val renderedKeys = mutableSetOf<String>()
        val weekShortNoDigits = listOf("شنبه", "یک", "دو", "سه", "چهار", "پنج", "جمعه")
        val weekSingleLetters = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

        activeSectionOrder.forEachIndexed { secIdx, secKey ->
            if (secKey in renderedKeys) return@forEachIndexed
            val nextKey = activeSectionOrder.getOrNull(secIdx + 1)
            val isPairedFocusSleep =
                (secKey == "deep_work" || secKey == "sleep") &&
                    showDeepWorkCard && showSleepCard &&
                    "deep_work" !in renderedKeys && "sleep" !in renderedKeys

            if (isPairedFocusSleep) {
                renderedKeys.add("deep_work")
                renderedKeys.add("sleep")
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val firstIsDeep = secKey == "deep_work"
                        val pairOrder = if (firstIsDeep) listOf("deep_work", "sleep") else listOf("sleep", "deep_work")
                        pairOrder.forEach { pKey ->
                            if (pKey == "deep_work") {
                                Card(
                                    modifier = Modifier.weight(1f).clickable { onOpenDeepWork() },
                                    shape = RoundedCornerShape(cornerDp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f))
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(
                                                modifier = Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                            }
                                            Text("کار عمیق", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                        Text(
                                            if (deepWorkMinutesToday > 0) "${TripleCalendar.toPersianDigits(deepWorkMinutesToday)} دقیقه امروز"
                                            else "شروع تمرکز",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            } else {
                                Card(
                                    modifier = Modifier.weight(1f).clickable { onOpenSleep() },
                                    shape = RoundedCornerShape(cornerDp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f))
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(
                                                modifier = Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Bedtime, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                            }
                                            Text("خواب و آرامش", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                        Text(
                                            sleepSummaryText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                return@forEachIndexed
            }

            when (secKey) {
                "seven_day" -> {
                    if (showSevenDayStrip) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                stripDates.forEachIndexed { idx, d ->
                                    val isCenterToday = idx == 3
                                    val isSelected = d == activeDate
                                    val dInfo = TripleCalendar.getTripleInfo(d, hijriOffsetDays)
                                    val dowIdx = dInfo.dayOfWeekIndex.coerceIn(0, 6)
                                    val cellHeight = if (isCenterToday) 72.dp else if (isSelected) 58.dp else 46.dp
                                    val cellElevation = if (isCenterToday) 7.dp else if (isSelected) 4.dp else 0.dp
                                    val labelText = when (weekStripStyle) {
                                        "SINGLE_LETTER" -> weekSingleLetters[dowIdx]
                                        else -> weekShortNoDigits[dowIdx]
                                    }
                                    val cellBorder = when {
                                        isCenterToday && !isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                        isSelected -> null
                                        else -> BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                    }
                                    Surface(
                                        onClick = { onSelectActiveDate(d) },
                                        shape = RoundedCornerShape(if (isCenterToday) 20.dp else if (isSelected) 16.dp else 12.dp),
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            isCenterToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                        border = cellBorder,
                                        shadowElevation = cellElevation,
                                        modifier = Modifier.weight(if (isCenterToday) 1.48f else 0.92f).height(cellHeight)
                                    ) {
                                        if (weekStripStyle == "VERTICAL_SIDE") {
                                            Row(
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxSize().padding(horizontal = 2.dp)
                                            ) {
                                                Text(
                                                    text = labelText,
                                                    fontSize = 8.sp,
                                                    lineHeight = 9.sp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f) else if (isCenterToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontWeight = if (isCenterToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1
                                                )
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = TripleCalendar.toPersianDigits(d.day),
                                                        fontSize = if (isCenterToday) 19.sp else if (isSelected) 15.sp else 12.5.sp,
                                                        fontWeight = if (isSelected || isCenterToday) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (isCenterToday) {
                                                        Box(
                                                            modifier = Modifier.size(4.dp).clip(CircleShape).background(
                                                                if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                Text(
                                                    text = labelText,
                                                    fontSize = if (weekStripStyle == "SINGLE_LETTER") 10.sp else 8.5.sp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f) else if (isCenterToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontWeight = if (isCenterToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = TripleCalendar.toPersianDigits(d.day),
                                                    fontSize = if (isCenterToday) 20.sp else if (isSelected) 15.sp else 12.5.sp,
                                                    fontWeight = if (isSelected || isCenterToday) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                                if (isCenterToday) {
                                                    Spacer(modifier = Modifier.height(1.dp))
                                                    Box(
                                                        modifier = Modifier.size(4.5.dp).clip(CircleShape).background(
                                                            if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "prayers" -> {
                    if (showPrayerTimesBar || showDailyPrayersRow) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(cornerDp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (showDailyPrayersRow) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            PrayerType.entries.forEach { pt ->
                                                val entry = todayPrayers[pt] ?: PrayerEntry()
                                                val done = entry.status == PrayerStatus.PERFORMED
                                                val qaza = entry.status == PrayerStatus.QAZA
                                                Surface(
                                                    onClick = {
                                                        val next = when (entry.status) {
                                                            PrayerStatus.NONE -> entry.copy(status = PrayerStatus.PERFORMED)
                                                            PrayerStatus.PERFORMED -> entry.copy(status = PrayerStatus.QAZA)
                                                            PrayerStatus.QAZA -> entry.copy(status = PrayerStatus.NONE, onTime = false, withPresence = false)
                                                        }
                                                        onUpdatePrayer(pt, next)
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = when {
                                                        done -> MaterialTheme.colorScheme.primary
                                                        qaza -> Color(0xFFD97706).copy(alpha = 0.14f)
                                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                                    },
                                                    modifier = Modifier.weight(1f).height(46.dp)
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center
                                                    ) {
                                                        Text(
                                                            pt.labelFa,
                                                            fontSize = 10.5.sp,
                                                            fontWeight = if (done) FontWeight.Bold else FontWeight.Medium,
                                                            color = when {
                                                                done -> MaterialTheme.colorScheme.onPrimary
                                                                qaza -> Color(0xFFB45309)
                                                                else -> MaterialTheme.colorScheme.onSurface
                                                            }
                                                        )
                                                        if (done) {
                                                            Icon(
                                                                Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                        } else if (qaza) {
                                                            Text("قضا", fontSize = 8.sp, color = Color(0xFFB45309))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (showPrayerTimesBar && showDailyPrayersRow) {
                                        HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                                    }

                                    if (showPrayerTimesBar) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            val items = listOf(
                                                "صبح" to prayerTimes.formatFajr(),
                                                "طلوع" to prayerTimes.formatSunrise(),
                                                "ظهر" to prayerTimes.formatDhuhr(),
                                                "غروب" to prayerTimes.formatSunset(),
                                                "مغرب" to prayerTimes.formatMaghrib(),
                                                "نیمه‌شب" to prayerTimes.formatMidnight()
                                            )
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                items.forEach { (lbl, timeStr) ->
                                                    val isNext = isViewingToday && (
                                                        (lbl == "صبح" && nextPrayer.labelFa == "اذان صبح") ||
                                                        (lbl == "طلوع" && nextPrayer.labelFa == "طلوع آفتاب") ||
                                                        (lbl == "ظهر" && nextPrayer.labelFa == "اذان ظهر") ||
                                                        (lbl == "غروب" && nextPrayer.labelFa == "غروب") ||
                                                        (lbl == "مغرب" && nextPrayer.labelFa == "اذان مغرب") ||
                                                        (lbl == "نیمه‌شب" && nextPrayer.labelFa == "نیمه‌شب")
                                                    )
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (isNext) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            lbl,
                                                            fontSize = 8.sp,
                                                            lineHeight = 10.sp,
                                                            color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                        Text(
                                                            timeStr,
                                                            fontSize = 9.5.sp,
                                                            lineHeight = 11.sp,
                                                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                                                            color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }
                                            IconButton(onClick = onOpenPrayerSettings, modifier = Modifier.size(22.dp)) {
                                                Icon(
                                                    Icons.Default.ChevronLeft,
                                                    contentDescription = "تنظیمات اوقات شرعی",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        if (isViewingToday) {
                                            val hRem = nextPrayer.remainingMinutes / 60
                                            val mRem = nextPrayer.remainingMinutes % 60
                                            val remText = if (hRem > 0) "${TripleCalendar.toPersianDigits(hRem)} س و ${TripleCalendar.toPersianDigits(mRem)} د" else "${TripleCalendar.toPersianDigits(mRem)} د"
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("افق ${prayerCity.nameFa}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text("تا ${nextPrayer.labelFa}: $remText", fontSize = 9.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "deep_work" -> if (showDeepWorkCard) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenDeepWork() },
                            shape = RoundedCornerShape(cornerDp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.26f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    }
                                    Column {
                                        Text("کار عمیق و تمرکز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            if (deepWorkMinutesToday > 0) "امروز ${TripleCalendar.toPersianDigits(deepWorkMinutesToday)} دقیقه تمرکز ثبت شده"
                                            else "شروع یک جلسه تمرکز با زمان‌سنج",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                FilledTonalButton(
                                    onClick = onOpenDeepWork,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text("شروع", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                "sleep" -> if (showSleepCard) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenSleep() },
                            shape = RoundedCornerShape(cornerDp),
                            border = BorderStroke(1.dp, Color(0xFF4F46E5).copy(alpha = 0.24f)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF4F46E5).copy(alpha = 0.08f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF4F46E5).copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Bedtime, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(20.dp))
                                    }
                                    Column {
                                        Text("خواب و آرامش شبانه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            sleepSummaryText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                FilledTonalButton(
                                    onClick = onOpenSleep,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text("باز کردن", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                "projects" -> if (showProjectsCard) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(cornerDp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { projectsExpanded = !projectsExpanded },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("پروژه‌ها و مسیرهای پیشرفت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${TripleCalendar.toPersianDigits(projects.count { it.isActive })} پروژه فعال از ${TripleCalendar.toPersianDigits(projects.size)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { editingProject = null; showProjectDialog = true },
                                            modifier = Modifier.size(32.dp)
                                        ) { Icon(Icons.Default.Add, contentDescription = "افزودن پروژه", tint = MaterialTheme.colorScheme.primary) }
                                        Icon(if (projectsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                                    }
                                }

                                if (projectsExpanded) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    if (projects.isEmpty()) {
                                        Text("برای ثبت کتاب، دوره، مستند یا هدف عددی، + را بزنید", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else {
                                        projects.forEach { proj ->
                                            val fraction = if (proj.totalTarget <= 0) 0f else (proj.currentProgress.toFloat() / proj.totalTarget).coerceIn(0f, 1f)
                                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        modifier = Modifier.weight(1f).clickable { editingProject = proj; showProjectDialog = true },
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = proj.title,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = if (proj.isActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                        if (!proj.isActive) {
                                                            Text(
                                                                "غیرفعال",
                                                                fontSize = 10.sp,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(8.dp))
                                                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                    }
                                                    Switch(
                                                        checked = proj.isActive,
                                                        onCheckedChange = { onToggleProjectActive(proj.id) },
                                                        modifier = Modifier.padding(end = 6.dp)
                                                    )
                                                    Text(
                                                        text = "${TripleCalendar.toPersianDigits(proj.currentProgress)}/${TripleCalendar.toPersianDigits(proj.totalTarget)} ${proj.unit.labelFa} (${TripleCalendar.toPersianDigits(proj.percent)}٪)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.clickable {
                                                            directInputProject = proj
                                                            directInputText = proj.currentProgress.toString()
                                                        }
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    OutlinedButton(
                                                        onClick = { onUpdateProjectProgress(proj.id, proj.currentProgress - 1) },
                                                        contentPadding = PaddingValues(0.dp), modifier = Modifier.size(26.dp)
                                                    ) { Text("-") }

                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(26.dp)
                                                            .pointerInput(proj.id, proj.totalTarget, isRtl) {
                                                                detectTapGestures { offset ->
                                                                    val f = if (isRtl) ((size.width - offset.x) / size.width) else (offset.x / size.width)
                                                                    val v = (f.coerceIn(0f, 1f) * proj.totalTarget).roundToInt()
                                                                    onUpdateProjectProgress(proj.id, v)
                                                                }
                                                            }
                                                            .pointerInput(proj.id, proj.totalTarget, isRtl) {
                                                                detectHorizontalDragGestures { change, _ ->
                                                                    change.consume()
                                                                    val f = if (isRtl) ((size.width - change.position.x) / size.width) else (change.position.x / size.width)
                                                                    val v = (f.coerceIn(0f, 1f) * proj.totalTarget).roundToInt()
                                                                    onUpdateProjectProgress(proj.id, v)
                                                                }
                                                            },
                                                        contentAlignment = Alignment.CenterStart
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(9.dp)
                                                                .clip(RoundedCornerShape(5.dp))
                                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth(fraction)
                                                                    .fillMaxHeight()
                                                                    .clip(RoundedCornerShape(5.dp))
                                                                    .background(MaterialTheme.colorScheme.primary)
                                                            )
                                                        }
                                                    }

                                                    Text(
                                                        "${TripleCalendar.toPersianDigits(proj.percent)}٪",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.padding(horizontal = 2.dp)
                                                    )
                                                    OutlinedButton(
                                                        onClick = { onUpdateProjectProgress(proj.id, proj.currentProgress + 1) },
                                                        contentPadding = PaddingValues(0.dp), modifier = Modifier.size(26.dp)
                                                    ) { Text("+") }
                                                    IconButton(onClick = { onDeleteProject(proj.id) }, modifier = Modifier.size(24.dp)) {
                                                        Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color(0xFFEF4444), modifier = Modifier.size(15.dp))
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
                "mood" -> if (showMoodRow) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(cornerDp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("حالم چطوره؟", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    MoodLevel.entries.forEach { mood ->
                                        val selected = todayMood == mood
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                                .clickable { onSelectMood(mood) }
                                                .padding(horizontal = 7.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(mood.emoji, fontSize = 18.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }



        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(cornerDp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { overdueExpanded = !overdueExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("کارهای عقب‌افتاده", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            val totalOverdueCount = overdueOccurrences.size + missedMuhasabahDates.size
                            if (totalOverdueCount > 0) {
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFFEF4444).copy(alpha = 0.14f)).padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(TripleCalendar.toPersianDigits(totalOverdueCount), fontSize = 11.sp, color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Icon(if (overdueExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                    }

                    if (overdueExpanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        if (overdueOccurrences.isEmpty() && missedMuhasabahDates.isEmpty()) {
                            Text("کار عقب‌افتاده‌ای ندارید!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            missedMuhasabahDates.forEach { md ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("محاسبه جاافتاده", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                                        Text(TripleCalendar.formatJalaliFull(md), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenMissedMuhasabah(md) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) { Text("تکمیل سریع", fontSize = 11.sp) }
                                }
                            }
                            if (overdueOccurrences.isNotEmpty()) {
                                val allKeys = overdueOccurrences.map { "${it.task.id}__${it.date.toKey()}" }.toSet()
                                val selectedList = overdueOccurrences.filter { "${it.task.id}__${it.date.toKey()}" in selectedOverdueKeys }
                                var showBatchMoveMenu by remember { mutableStateOf(false) }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable {
                                            selectedOverdueKeys = if (selectedOverdueKeys.size == allKeys.size) emptySet() else allKeys
                                        }
                                    ) {
                                        Checkbox(
                                            checked = selectedOverdueKeys.isNotEmpty() && selectedOverdueKeys.size == allKeys.size,
                                            onCheckedChange = { checked ->
                                                selectedOverdueKeys = if (checked) allKeys else emptySet()
                                            },
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (selectedList.isEmpty()) "انتخاب گروهی" else "${TripleCalendar.toPersianDigits(selectedList.size)} مورد انتخاب شد",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (selectedList.isNotEmpty()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Box {
                                                TextButton(
                                                    onClick = { showBatchMoveMenu = true },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) { Text("انتقال", fontSize = 11.sp, color = Color(0xFF2563EB)) }
                                                DropdownMenu(expanded = showBatchMoveMenu, onDismissRequest = { showBatchMoveMenu = false }) {
                                                    DropdownMenuItem(text = { Text("انتقال همه به امروز") }, onClick = {
                                                        showBatchMoveMenu = false
                                                        onBatchResolveOverdue(selectedList, "TODAY")
                                                        selectedOverdueKeys = emptySet()
                                                    })
                                                    DropdownMenuItem(text = { Text("انتقال همه به فردا") }, onClick = {
                                                        showBatchMoveMenu = false
                                                        onBatchResolveOverdue(selectedList, "TOMORROW")
                                                        selectedOverdueKeys = emptySet()
                                                    })
                                                    DropdownMenuItem(text = { Text("انتقال به تاریخ دلخواه...") }, onClick = {
                                                        showBatchMoveMenu = false
                                                        customMoveOccurrences = selectedList
                                                    })
                                                }
                                            }
                                            TextButton(
                                                onClick = {
                                                    onBatchResolveOverdue(selectedList, "DISMISS")
                                                    selectedOverdueKeys = emptySet()
                                                },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(30.dp)
                                            ) { Text("انجام نشد", fontSize = 11.sp, color = Color(0xFFEF4444)) }
                                            TextButton(
                                                onClick = {
                                                    onBatchResolveOverdue(selectedList, "DONE")
                                                    selectedOverdueKeys = emptySet()
                                                },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(30.dp)
                                            ) { Text("انجام شد", fontSize = 11.sp, color = Color(0xFF16A34A)) }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            overdueOccurrences.forEach { occ ->
                                val occKey = "${occ.task.id}__${occ.date.toKey()}"
                                val isChecked = occKey in selectedOverdueKeys
                                var showMoveMenu by remember { mutableStateOf(false) }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            selectedOverdueKeys = if (checked) selectedOverdueKeys + occKey else selectedOverdueKeys - occKey
                                        },
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(occ.task.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                            if (occ.task.repeatType != RepeatType.NONE) {
                                                Text(
                                                    "تکرارشونده",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Text(TripleCalendar.formatJalaliFull(occ.date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row {
                                        Box {
                                            IconButton(onClick = { showMoveMenu = true }, modifier = Modifier.size(32.dp)) {
                                                Icon(Icons.Default.Schedule, contentDescription = "تغییر زمان", tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                                            }
                                            DropdownMenu(expanded = showMoveMenu, onDismissRequest = { showMoveMenu = false }) {
                                                DropdownMenuItem(text = { Text("انتقال به امروز") }, onClick = { showMoveMenu = false; onResolveOverdueOccurrence(occ, "TODAY") })
                                                DropdownMenuItem(text = { Text("انتقال به فردا") }, onClick = { showMoveMenu = false; onResolveOverdueOccurrence(occ, "TOMORROW") })
                                                DropdownMenuItem(text = { Text("انتقال به تاریخ دلخواه...") }, onClick = { showMoveMenu = false; customMoveOccurrences = listOf(occ) })
                                            }
                                        }
                                        IconButton(onClick = { onResolveOverdueOccurrence(occ, "DISMISS") }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "انجام نشده", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onResolveOverdueOccurrence(occ, "DONE") }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Check, contentDescription = "انجام شد", tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { LabelFilterRow(labels = labels, selectedLabelId = selectedLabelId, onSelect = { selectedLabelId = it }) }

        if (sorted.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("برای امروز کاری ثبت نشده است", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            item(key = "grouped_daily_tasks") {
                Surface(
                    shape = RoundedCornerShape(cornerDp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    tonalElevation = 0.5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        sorted.forEachIndexed { idx, task ->
                            val lbl = task.labelId?.let { id -> labels.find { it.id == id } }
                            TaskCard(
                                task = task, label = lbl, dateKey = todayKey,
                                onToggleDone = { onToggleDone(task.id, todayKey) },
                                onTogglePartial = { onTogglePartial(task.id, todayKey) },
                                onToggleExcused = { onToggleExcused(task.id, todayKey) },
                                onEdit = { onEditTask(task) }, onDelete = { onDeleteTask(task.id) },
                                onEditOnlyThisDay = onEditTaskOnlyThisDay?.let { cb -> { cb(task, activeDate) } },
                                onMarkMissed = onMarkTaskMissed?.let { cb -> { cb(task.id, todayKey) } },
                                onMoveToDate = onMoveTaskToDate?.let { cb -> { target -> cb(task, activeDate, target) } },
                                onSkipOccurrence = onSkipTaskOccurrence?.let { cb -> { cb(task.id, todayKey) } },
                                inGroup = true
                            )
                            if (idx < sorted.lastIndex) {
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

    if (showProjectDialog) {
        AddEditProjectDialog(
            existing = editingProject,
            onDismiss = { showProjectDialog = false },
            onSave = { p -> onSaveProject(p); showProjectDialog = false }
        )
    }

    if (directInputProject != null) {
        val p = directInputProject!!
        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current
        AlertDialog(
            onDismissRequest = { directInputProject = null },
            title = { Text("ثبت دقیق پیشرفت: ${p.title}", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Box(modifier = Modifier.pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus(); keyboardController?.hide() }) }) {
                    OutlinedTextField(
                        value = directInputText,
                        onValueChange = { directInputText = it.filter { c -> c.isDigit() } },
                        label = { Text("تعداد ${p.unit.labelFa} انجام‌شده (از ${p.totalTarget})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() }),
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val v = directInputText.toIntOrNull() ?: p.currentProgress
                    onUpdateProjectProgress(p.id, v)
                    directInputProject = null
                }) { Text("ثبت") }
            },
            dismissButton = { TextButton(onClick = { directInputProject = null }) { Text("انصراف") } }
        )
    }

    if (customMoveOccurrences.isNotEmpty()) {
        val listToMove = customMoveOccurrences
        JalaliDatePickerDialog(
            initialDate = today,
            onDismiss = { customMoveOccurrences = emptyList() },
            onSelectDate = { picked ->
                onMoveOverdueOccurrencesCustomDate(listToMove, picked)
                customMoveOccurrences = emptyList()
                selectedOverdueKeys = emptySet()
            }
        )
    }

    if (showCloseSummaryDialog) {
        val performedPrayers = PrayerType.entries.count { todayPrayers[it]?.status == PrayerStatus.PERFORMED }
        val pct = if (totalCount == 0) 100 else (completedCount * 100) / totalCount
        val cheerMsg = when {
            totalCount == 0 -> "امروز با آرامش بسته شد؛ فردا با انرژی تازه شروع کن!"
            pct >= 80 -> "دمت گرم! یک روز پربار و درخشان را ثبت کردی."
            pct >= 50 -> "خسته نباشی! بخش مهمی از کارهایت را جلو بردی."
            else -> "خسته نباشی؛ همین که امروز را جمع‌بندی کردی یک قدم رو به جلوست."
        }
        AlertDialog(
            onDismissRequest = { showCloseSummaryDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("کارنامه امروز ثبت شد", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(cheerMsg, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "کارهای امروز: ${TripleCalendar.toPersianDigits(completedCount)} از ${TripleCalendar.toPersianDigits(totalCount)} (${TripleCalendar.toPersianDigits(pct)}٪)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                            LinearProgressIndicator(
                                progress = { if (totalCount == 0) 1f else completedCount.toFloat() / totalCount },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                            )
                            Text(
                                "کار عمیق: ${TripleCalendar.toPersianDigits(deepWorkMinutesToday)} دقیقه  •  نماز ثبت‌شده: ${TripleCalendar.toPersianDigits(performedPrayers)} از ۵",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        "هر زمان نیاز داشتی می‌توانی از بالای صفحه روز را بازگشایی و ویرایش کنی.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showCloseSummaryDialog = false }) { Text("عالی، ثبت شد") }
            }
        )
    }
}

@Composable
private fun JalaliDatePickerDialog(
    initialDate: CalendarDate,
    onDismiss: () -> Unit,
    onSelectDate: (CalendarDate) -> Unit
) {
    var year by remember { mutableIntStateOf(initialDate.year) }
    var month by remember { mutableIntStateOf(initialDate.month) }
    var selected by remember { mutableStateOf(initialDate) }

    val daysInMonth = TripleCalendar.jalaliMonthLength(year, month)
    val firstDow = TripleCalendar.getTripleInfo(CalendarDate(year, month, 1)).dayOfWeekIndex
    val totalCells = firstDow + daysInMonth
    val rows = (totalCells + 6) / 7

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب تاریخ دلخواه", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (month == 1) { month = 12; year -= 1 } else month -= 1
                    }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "ماه قبل")
                    }
                    Text("${TripleCalendar.jalaliMonths[month - 1]} ${TripleCalendar.toPersianDigits(year)}", fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        if (month == 12) { month = 1; year += 1 } else month += 1
                    }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "ماه بعد")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    TripleCalendar.weekDaysShort.forEach { w ->
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(w, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                for (r in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (c in 0 until 7) {
                            val d = r * 7 + c - firstDow + 1
                            if (d in 1..daysInMonth) {
                                val cd = CalendarDate(year, month, d)
                                val isSel = cd == selected
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .clickable { selected = cd },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        TripleCalendar.toPersianDigits(d),
                                        fontSize = 12.sp,
                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(34.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onSelectDate(selected) }) { Text("انتقال") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun PrayerRow(prayerType: PrayerType, entry: PrayerEntry, onUpdate: (PrayerEntry) -> Unit) {
    val isPerformed = entry.status == PrayerStatus.PERFORMED
    val isQaza = entry.status == PrayerStatus.QAZA
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(prayerType.labelFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = isPerformed,
                    onClick = { onUpdate(entry.copy(status = if (isPerformed) PrayerStatus.NONE else PrayerStatus.PERFORMED)) },
                    label = { Text("خوانده شد", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = isQaza,
                    onClick = { onUpdate(entry.copy(status = if (isQaza) PrayerStatus.NONE else PrayerStatus.QAZA, onTime = false, withPresence = false)) },
                    label = { Text("قضا", fontSize = 11.sp) }
                )
            }
        }

    }
}
