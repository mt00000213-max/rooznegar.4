package com.rooznegar.app.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.*
import androidx.compose.material.icons.filled.MenuBook
import com.rooznegar.app.ui.theme.AmiriFamily
import com.rooznegar.app.ui.theme.NotoNaskhFamily
import com.rooznegar.app.ui.components.MUSHARATAH_VERSES
import com.rooznegar.app.ui.components.DuaAhdReaderDialog
import com.rooznegar.app.ui.components.AddEditTaskDialog
import com.rooznegar.app.ui.theme.LocalCardCornerDp
import kotlinx.coroutines.delay

private val QUICK_CAUSE_TAGS = listOf("خستگی", "عجله", "گوشی", "جمع", "استرس")

private data class CovenantTemplate(
    val title: String,
    val description: String,
    val type: CovenantType,
    val unit: CovenantUnit = CovenantUnit.COUNT,
    val targetValue: Int = 100,
    val minThreshold: Int = 1,
    val periodType: CovenantPeriodType = CovenantPeriodType.ONGOING,
    val muaqabahTitle: String = ""
)

private val BUILTIN_TEMPLATES = listOf(
    CovenantTemplate(
        title = "ذکر صلوات روزانه",
        description = "فرستادن صلوات با توجه قلبی در طول روز",
        type = CovenantType.COUNT_TIME,
        unit = CovenantUnit.COUNT,
        targetValue = 100,
        minThreshold = 30,
        periodType = CovenantPeriodType.CHELLAH,
        muaqabahTitle = "۱۰۰ صلوات جبرانی فردا"
    ),
    CovenantTemplate(
        title = "ترک غیبت و صیانت زبان",
        description = "پرهیز از غیبت، کنایه و قضاوت دیگران",
        type = CovenantType.ABSTINENCE,
        minThreshold = 0,
        periodType = CovenantPeriodType.CHELLAH,
        muaqabahTitle = "استغفار و دعای خیر در حق فرد مقابل"
    ),
    CovenantTemplate(
        title = "حضور قلب در نماز",
        description = "توجه و آرامش در هنگام ادای نمازهای روزانه",
        type = CovenantType.QUALITY,
        minThreshold = 3,
        periodType = CovenantPeriodType.ONGOING,
        muaqabahTitle = "۲ رکعت نماز با تمرکز و آرامش"
    ),
    CovenantTemplate(
        title = "مطالعه و انس با قرآن یا کتاب اخلاقی",
        description = "تخصیص زمان مشخص به تلاوت و تدبر",
        type = CovenantType.COUNT_TIME,
        unit = CovenantUnit.MINUTE,
        targetValue = 20,
        minThreshold = 10,
        periodType = CovenantPeriodType.TWO_WEEKS,
        muaqabahTitle = "جبران زمان مطالعه فردا"
    ),
    CovenantTemplate(
        title = "نماز اول وقت",
        description = "ادای نماز در ابتدای وقت فضیلت",
        type = CovenantType.YES_NO,
        minThreshold = 1,
        periodType = CovenantPeriodType.CHELLAH,
        muaqabahTitle = "تسبیحات حضرت زهرا (س) و ۵۰ صلوات"
    )
)

@Composable
fun MoralScreen(
    today: CalendarDate,
    covenants: List<CovenantItem>,
    covenantLogs: Map<String, CovenantDailyLog>,
    muraqabahNotes: List<MuraqabahNote>,
    moralSettings: MoralModuleSettings,
    tasks: List<TaskItem>,
    labels: List<TaskLabel>,
    onCreateLabel: (String, Long) -> TaskLabel,
    onSaveCovenant: (CovenantItem, TaskItem?) -> Unit,
    onToggleArchive: (String) -> Unit,
    onDeleteCovenant: (String) -> Unit,
    onUpdateLog: (CovenantDailyLog) -> Unit,
    onAddMuraqabahNote: (String, String?, MuraqabahNoteType, Boolean) -> Unit,
    onToggleMuraqabahShowInMuhasabah: (String) -> Unit,
    onToggleMuraqabahPin: (String) -> Unit,
    onDeleteMuraqabahNote: (String) -> Unit,
    onSaveCovenantReminder: (CovenantReminder) -> Unit,
    onToggleCovenantReminder: (String) -> Unit,
    onDeleteCovenantReminder: (String) -> Unit,
    onPledgeToday: () -> Unit,
    onCompleteMuhasabah: () -> Unit,
    onApplyMuaqabah: (CovenantItem, String, CalendarDate, MuaqabahTarget) -> Unit,
    onUpdateMoralSettings: (MoralModuleSettings, TaskItem?, Boolean?) -> Unit,
    appSettings: AppSettings = AppSettings(),
    onUpdateAppSettings: ((AppSettings) -> Unit)? = null
) {
    val todayKey = today.toKey()
    val tomorrow = remember(today) {
        val jdn = TripleCalendar.jalaliToJdn(today.year, today.month, today.day)
        TripleCalendar.jdnToJalali(jdn + 1)
    }
    val cornerDp = LocalCardCornerDp.current.dp
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingCovenant by remember { mutableStateOf<CovenantItem?>(null) }
    var showTemplatesDialog by remember { mutableStateOf(false) }
    var showMoralSettingsDialog by remember { mutableStateOf(false) }
    var showFocusReview by remember { mutableStateOf(false) }
    var showArchived by remember { mutableStateOf(false) }
    var quickLinkCovenant by remember { mutableStateOf<CovenantItem?>(null) }

    val activeToday = remember(covenants, todayKey) {
        covenants.filter { it.isActiveOn(today) }
            .sortedWith(compareByDescending<CovenantItem> { it.isPinned }.thenByDescending { it.isMuaqabahCompensation })
    }
    val archivedList = remember(covenants) { covenants.filter { it.isArchived } }

    val isPledgedToday = todayKey in moralSettings.pledgedDates
    val isMuhasabahDoneToday = todayKey in moralSettings.muhasabahCompletedDates

    val getLog: (String) -> CovenantDailyLog = { cid ->
        covenantLogs["${cid}__${todayKey}"] ?: CovenantDailyLog(covenantId = cid, dateKey = todayKey)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("خودنگار", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    TripleCalendar.formatJalaliFull(today),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { showMoralSettingsDialog = true }) {
                Icon(Icons.Default.NotificationsActive, contentDescription = "تنظیمات اعلان و کار روزانه", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3 clean pill tabs
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        ) {
            Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("مشارطه", "مراقبه", "محاسبه").forEachIndexed { idx, label ->
                    val selected = selectedSubTab == idx
                    Surface(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable { selectedSubTab = idx },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedSubTab) {
            // ================= TAB 1: MUSHARATAH =================
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                item {
                    var showDuaAhd by remember { mutableStateOf(false) }
                    var showCustomMsgDialog by remember { mutableStateOf(false) }
                    var draftNiyyah by remember(todayKey, appSettings.musharatahDailyNiyyah) {
                        mutableStateOf(
                            if (appSettings.musharatahCommittedDateKey == todayKey) appSettings.musharatahDailyNiyyah else ""
                        )
                    }
                    val dailyVerse = remember(todayKey) {
                        val jdn = TripleCalendar.jalaliToJdn(today.year, today.month, today.day)
                        MUSHARATAH_VERSES[((jdn % MUSHARATAH_VERSES.size) + MUSHARATAH_VERSES.size) % MUSHARATAH_VERSES.size]
                    }
                    val useCustomMsg = appSettings.musharatahMsgMode == "CUSTOM" && appSettings.musharatahCustomMsg.isNotBlank()
                    val committedToday = isPledgedToday || appSettings.musharatahCommittedDateKey == todayKey

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(cornerDp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.26f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("پیمان امروز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    FilterChip(
                                        selected = !useCustomMsg,
                                        onClick = { onUpdateAppSettings?.invoke(appSettings.copy(musharatahMsgMode = "VERSE")) },
                                        label = { Text("آیه روز", fontSize = 10.sp) }
                                    )
                                    FilterChip(
                                        selected = useCustomMsg,
                                        onClick = { showCustomMsgDialog = true },
                                        label = { Text("متن دلخواه", fontSize = 10.sp) }
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (useCustomMsg) {
                                        Text(
                                            text = appSettings.musharatahCustomMsg,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    } else {
                                        Text(
                                            text = dailyVerse.arabic,
                                            fontFamily = AmiriFamily,
                                            fontSize = 18.sp,
                                            lineHeight = 36.sp,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                        )
                                        Text(
                                            text = dailyVerse.translationFa,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = dailyVerse.refFa,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            if (committedToday) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF16A34A).copy(alpha = 0.14f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(18.dp))
                                        Column {
                                            val tStamp = appSettings.musharatahCommittedTime.takeIf { it.isNotBlank() }?.let { " • ساعت ${TripleCalendar.toPersianDigits(it)}" } ?: ""
                                            Text("عهد امروز ثبت شد$tStamp", color = Color(0xFF15803D), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                            if (appSettings.musharatahDailyNiyyah.isNotBlank()) {
                                                Text("نیت: ${appSettings.musharatahDailyNiyyah}", color = Color(0xFF166534), style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            } else {
                                OutlinedTextField(
                                    value = draftNiyyah,
                                    onValueChange = { draftNiyyah = it },
                                    placeholder = { Text("نیت امروزت را کوتاه بنویس (اختیاری)", fontSize = 12.sp) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!committedToday) {
                                    Button(
                                        onClick = {
                                            val cal = java.util.Calendar.getInstance()
                                            val timeStr = "%02d:%02d".format(cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
                                            onUpdateAppSettings?.invoke(
                                                appSettings.copy(
                                                    musharatahCommittedDateKey = todayKey,
                                                    musharatahCommittedTime = timeStr,
                                                    musharatahDailyNiyyah = draftNiyyah.trim()
                                                )
                                            )
                                            onPledgeToday()
                                        },
                                        modifier = Modifier.weight(1.35f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("ثبت عهد امروز", fontSize = 13.sp)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showDuaAhd = true },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("دعای عهد", fontSize = 12.5.sp)
                                }
                            }
                        }
                    }

                    if (showCustomMsgDialog) {
                        var customDraft by remember { mutableStateOf(appSettings.musharatahCustomMsg) }
                        AlertDialog(
                            onDismissRequest = { showCustomMsgDialog = false },
                            title = { Text("متن دلخواه پیمان روزانه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                            text = {
                                OutlinedTextField(
                                    value = customDraft,
                                    onValueChange = { customDraft = it },
                                    placeholder = { Text("مثلاً: امروز آرامش و صداقت را در اولویت می‌گذارم.") },
                                    minLines = 2,
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        onUpdateAppSettings?.invoke(
                                            appSettings.copy(
                                                musharatahMsgMode = if (customDraft.trim().isNotEmpty()) "CUSTOM" else "VERSE",
                                                musharatahCustomMsg = customDraft.trim()
                                            )
                                        )
                                        showCustomMsgDialog = false
                                    }
                                ) { Text("ذخیره") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showCustomMsgDialog = false }) { Text("انصراف") }
                            }
                        )
                    }

                    if (showDuaAhd) {
                        val readToday = appSettings.duaAhdLastDateKey == todayKey
                        DuaAhdReaderDialog(
                            streakDays = appSettings.duaAhdStreakDays,
                            alreadyReadToday = readToday,
                            onMarkReadToday = {
                                if (!readToday) {
                                    val yKey = TripleCalendar.addDays(today, -1).toKey()
                                    val nextStreak = if (appSettings.duaAhdLastDateKey == yKey) appSettings.duaAhdStreakDays + 1 else 1
                                    onUpdateAppSettings?.invoke(
                                        appSettings.copy(
                                            duaAhdStreakDays = nextStreak,
                                            duaAhdLastDateKey = todayKey
                                        )
                                    )
                                }
                            },
                            onDismiss = { showDuaAhd = false }
                        )
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { editingCovenant = null; showAddEditDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("عهد جدید")
                        }
                        OutlinedButton(
                            onClick = { showTemplatesDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("الگوهای آماده")
                        }
                    }
                }

                if (activeToday.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(cornerDp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                "هنوز عهدی تعریف نکرده‌اید. از «عهد جدید» یا «الگوهای آماده» شروع کنید.",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(activeToday, key = { it.id }) { cov ->
                        CovenantOverviewCard(
                            covenant = cov,
                            today = today,
                            cornerDp = cornerDp,
                            onEdit = { editingCovenant = cov; showAddEditDialog = true },
                            onLinkDaily = { quickLinkCovenant = cov },
                            onToggleArchive = { onToggleArchive(cov.id) },
                            onDelete = { onDeleteCovenant(cov.id) }
                        )
                    }
                }

                if (archivedList.isNotEmpty()) {
                    item {
                        TextButton(onClick = { showArchived = !showArchived }) {
                            Icon(if (showArchived) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("عهدهای بایگانی / متوقف (${TripleCalendar.toPersianDigits(archivedList.size)})")
                        }
                    }
                    if (showArchived) {
                        items(archivedList, key = { "arch_${it.id}" }) { cov ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(cornerDp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cov.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                                        Text(cov.type.labelFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row {
                                        TextButton(onClick = { onToggleArchive(cov.id) }) { Text("بازگردانی") }
                                        IconButton(onClick = { onDeleteCovenant(cov.id) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color(0xFFEF4444))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ================= TAB 2: MURAQABAH =================
            1 -> {
                val context = LocalContext.current
                var viewDate by remember { mutableStateOf(today) }
                val viewDateKey = viewDate.toKey()
                var selectedCovFilter by remember { mutableStateOf<String?>(null) } // null = همه
                var groupByCovenant by remember { mutableStateOf(false) }

                var noteDraft by remember { mutableStateOf("") }
                var draftCovId by remember { mutableStateOf<String?>(null) }
                var draftType by remember { mutableStateOf(MuraqabahNoteType.NUDGE) }
                var draftShowInMuh by remember { mutableStateOf(false) }

                var showAddReminderDialog by remember { mutableStateOf(false) }
                var remCovId by remember { mutableStateOf<String?>(null) }
                var remMessage by remember { mutableStateOf("") }
                var remHour by remember { mutableIntStateOf(14) }
                var remMinute by remember { mutableIntStateOf(0) }
                var remDaily by remember { mutableStateOf(true) }

                val dayNotes = remember(muraqabahNotes, viewDateKey, selectedCovFilter) {
                    val pinnedOtherDays = muraqabahNotes.filter { it.isPinned && it.dateKey != viewDateKey }
                    val todayList = muraqabahNotes.filter { it.dateKey == viewDateKey }
                    (pinnedOtherDays + todayList)
                        .filter { selectedCovFilter == null || it.covenantId == selectedCovFilter }
                        .sortedWith(compareByDescending<MuraqabahNote> { it.isPinned }.thenByDescending { it.createdAt })
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    // Date switcher + "+ اعلان جدید" button
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewDate = TripleCalendar.addDays(viewDate, -1) },
                                    modifier = Modifier.size(32.dp)
                                ) { Icon(Icons.Default.ChevronRight, contentDescription = "روز قبل") }
                                Text(
                                    if (viewDateKey == todayKey) "امروز • ${TripleCalendar.formatJalaliShort(viewDate)}"
                                    else TripleCalendar.formatJalaliShort(viewDate),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { if (viewDateKey != todayKey) viewDate = TripleCalendar.addDays(viewDate, 1) },
                                    enabled = viewDateKey != todayKey,
                                    modifier = Modifier.size(32.dp)
                                ) { Icon(Icons.Default.ChevronLeft, contentDescription = "روز بعد") }
                            }
                            FilledTonalButton(
                                onClick = {
                                    remCovId = selectedCovFilter
                                    remMessage = ""
                                    showAddReminderDialog = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("اعلان جدید", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Covenant filter chips
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val totalCount = muraqabahNotes.count { it.dateKey == viewDateKey }
                            FilterChip(
                                selected = selectedCovFilter == null,
                                onClick = { selectedCovFilter = null; draftCovId = null },
                                label = { Text("همه (${TripleCalendar.toPersianDigits(totalCount)})", fontSize = 11.sp) }
                            )
                            activeToday.forEach { cov ->
                                val cnt = muraqabahNotes.count { it.dateKey == viewDateKey && it.covenantId == cov.id }
                                FilterChip(
                                    selected = selectedCovFilter == cov.id,
                                    onClick = { selectedCovFilter = cov.id; draftCovId = cov.id },
                                    label = {
                                        Text(
                                            if (cnt > 0) "${cov.title} (${TripleCalendar.toPersianDigits(cnt)})" else cov.title,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Quick-add covenant-linked note card
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(cornerDp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Type selector
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                    MuraqabahNoteType.entries.forEach { nt ->
                                        val sel = draftType == nt
                                        val tint = Color(nt.colorHex)
                                        FilterChip(
                                            selected = sel,
                                            onClick = {
                                                draftType = nt
                                                if (nt == MuraqabahNoteType.TRIGGER) draftShowInMuh = true
                                            },
                                            label = { Text(nt.labelFa, fontSize = 11.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = tint.copy(alpha = 0.16f),
                                                selectedLabelColor = tint
                                            )
                                        )
                                    }
                                }

                                // Covenant selector mini-row
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                    AssistChip(
                                        onClick = { draftCovId = null },
                                        label = { Text(if (draftCovId == null) "✓ کلی" else "کلی", fontSize = 10.sp) }
                                    )
                                    activeToday.forEach { cov ->
                                        AssistChip(
                                            onClick = { draftCovId = cov.id },
                                            label = { Text(if (draftCovId == cov.id) "✓ ${cov.title}" else cov.title, fontSize = 10.sp) }
                                        )
                                    }
                                }

                                val placeholder = when (draftType) {
                                    MuraqabahNoteType.TRIGGER -> "چه چیزی باعث لغزش شد؟ خستگی، جمع، گوشی..."
                                    MuraqabahNoteType.NUDGE -> "تلنگر یا هشداری که می‌خواهی جلوی چشمت باشد..."
                                    MuraqabahNoteType.REFLECTION -> "تجربه یا نکته خوب امروز..."
                                }
                                OutlinedTextField(
                                    value = noteDraft,
                                    onValueChange = { noteDraft = it },
                                    placeholder = { Text(placeholder, fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 3,
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable { draftShowInMuh = !draftShowInMuh }
                                    ) {
                                        Icon(
                                            if (draftShowInMuh) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = null,
                                            tint = if (draftShowInMuh) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            if (draftShowInMuh) "نمایش در محاسبه امشب" else "فقط در مراقبه بماند",
                                            fontSize = 11.sp,
                                            color = if (draftShowInMuh) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            if (noteDraft.isNotBlank()) {
                                                onAddMuraqabahNote(noteDraft, draftCovId, draftType, draftShowInMuh)
                                                noteDraft = ""
                                                draftShowInMuh = (draftType == MuraqabahNoteType.TRIGGER)
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                                    ) { Text("ثبت", fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }

                    // Active Covenant-pinned reminders list
                    if (moralSettings.covenantReminders.isNotEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(cornerDp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("اعلان‌های سنجاق‌شده به عهد", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    moralSettings.covenantReminders.forEach { rem ->
                                        val covTitle = rem.covenantId?.let { id -> covenants.find { it.id == id }?.title }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "${TripleCalendar.toPersianDigits("%02d:%02d".format(rem.hour, rem.minute))}${if (!covTitle.isNullOrBlank()) " • $covTitle" else " • کلی"}${if (!rem.repeatDaily) " (یک‌بار)" else ""}",
                                                    fontSize = 10.5.sp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(rem.message, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Switch(checked = rem.enabled, onCheckedChange = { onToggleCovenantReminder(rem.id) })
                                                IconButton(onClick = { onDeleteCovenantReminder(rem.id) }, modifier = Modifier.size(28.dp)) {
                                                    Icon(Icons.Default.DeleteOutline, contentDescription = "حذف اعلان", tint = Color(0xFFC25B4A), modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // View mode toggle: زمانی / به تفکیک عهد
                    if (dayNotes.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("یادداشت‌های مراقبه (${TripleCalendar.toPersianDigits(dayNotes.size)})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(selected = !groupByCovenant, onClick = { groupByCovenant = false }, label = { Text("زمانی", fontSize = 10.sp) })
                                    FilterChip(selected = groupByCovenant, onClick = { groupByCovenant = true }, label = { Text("تفکیک عهد", fontSize = 10.sp) })
                                }
                            }
                        }
                    }

                    if (dayNotes.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp), contentAlignment = Alignment.Center) {
                                Text("یادداشتی برای این روز ثبت نشده است", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else if (!groupByCovenant) {
                        items(dayNotes, key = { "mn_${it.id}" }) { n ->
                            val covName = n.covenantId?.let { id -> covenants.find { it.id == id }?.title } ?: "کلی"
                            val accent = Color(n.noteType.colorHex)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(cornerDp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                                    Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(accent))
                                    Column(modifier = Modifier.weight(1f).padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text(covName, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                                Box(
                                                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(accent.copy(alpha = 0.14f)).padding(horizontal = 6.dp, vertical = 1.dp)
                                                ) { Text(n.noteType.labelFa, fontSize = 9.5.sp, color = accent, fontWeight = FontWeight.Medium) }
                                            }
                                            Text(
                                                "${if (n.isPinned && n.dateKey != viewDateKey) "سنجاق • " else ""}${TripleCalendar.toPersianDigits(n.timeText)}",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(n.text, style = MaterialTheme.typography.bodyMedium, lineHeight = 21.sp)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { onToggleMuraqabahShowInMuhasabah(n.id) }
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Icon(
                                                    if (n.showInMuhasabah) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                    contentDescription = null,
                                                    tint = if (n.showInMuhasabah) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    if (n.showInMuhasabah) "در محاسبه" else "فقط مراقبه",
                                                    fontSize = 10.sp,
                                                    color = if (n.showInMuhasabah) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = { onToggleMuraqabahPin(n.id) }, modifier = Modifier.size(28.dp)) {
                                                    Icon(
                                                        Icons.Default.PushPin,
                                                        contentDescription = "سنجاق",
                                                        tint = if (n.isPinned) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                                IconButton(onClick = { onDeleteMuraqabahNote(n.id) }, modifier = Modifier.size(28.dp)) {
                                                    Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color(0xFFC25B4A).copy(alpha = 0.8f), modifier = Modifier.size(15.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val grouped = dayNotes.groupBy { it.covenantId }
                        items(grouped.entries.toList(), key = { "grp_${it.key ?: "general"}" }) { (cid, notesList) ->
                            val covName = cid?.let { id -> covenants.find { it.id == id }?.title } ?: "یادداشت‌های کلی"
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(cornerDp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(covName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    notesList.forEach { n ->
                                        val accent = Color(n.noteType.colorHex)
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                            Box(modifier = Modifier.padding(top = 6.dp).size(6.dp).clip(CircleShape).background(accent))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${n.noteType.labelFa} • ${TripleCalendar.toPersianDigits(n.timeText)}", fontSize = 9.5.sp, color = accent)
                                                Text(n.text, style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp)
                                            }
                                            IconButton(onClick = { onToggleMuraqabahShowInMuhasabah(n.id) }, modifier = Modifier.size(26.dp)) {
                                                Icon(
                                                    if (n.showInMuhasabah) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                    contentDescription = null,
                                                    tint = if (n.showInMuhasabah) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showAddReminderDialog) {
                    AlertDialog(
                        onDismissRequest = { showAddReminderDialog = false },
                        title = { Text("اعلان سنجاق‌شده به عهد", fontWeight = FontWeight.Bold) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("اتصال به عهد:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                    FilterChip(selected = remCovId == null, onClick = { remCovId = null }, label = { Text("کلی", fontSize = 11.sp) })
                                    activeToday.forEach { cov ->
                                        FilterChip(selected = remCovId == cov.id, onClick = { remCovId = cov.id }, label = { Text(cov.title, fontSize = 11.sp) })
                                    }
                                }
                                OutlinedTextField(
                                    value = remMessage,
                                    onValueChange = { remMessage = it },
                                    label = { Text("متن دلخواه اعلان") },
                                    placeholder = { Text("مثلاً: مراقب لحن صحبتت باش") },
                                    maxLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedButton(onClick = {
                                        TimePickerDialog(context, { _, h, m -> remHour = h; remMinute = m }, remHour, remMinute, true).show()
                                    }) {
                                        Text("ساعت: ${TripleCalendar.toPersianDigits("%02d:%02d".format(remHour, remMinute))}")
                                    }
                                    FilterChip(
                                        selected = remDaily,
                                        onClick = { remDaily = !remDaily },
                                        label = { Text(if (remDaily) "هر روز" else "فقط یک‌بار", fontSize = 11.sp) }
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            Button(onClick = {
                                if (remMessage.isNotBlank()) {
                                    onSaveCovenantReminder(
                                        CovenantReminder(
                                            covenantId = remCovId,
                                            message = remMessage.trim(),
                                            hour = remHour,
                                            minute = remMinute,
                                            repeatDaily = remDaily,
                                            enabled = true
                                        )
                                    )
                                    showAddReminderDialog = false
                                }
                            }) { Text("ثبت اعلان") }
                        },
                        dismissButton = { TextButton(onClick = { showAddReminderDialog = false }) { Text("انصراف") } }
                    )
                }
            }

            // ================= TAB 3: MUHASABAH =================
            else -> {
                var muhFilter by remember { mutableIntStateOf(0) } // 0=همه, 1=مانده, 2=جبران
                var showNotesDrawer by remember { mutableStateOf(false) }
                val muhNotes = remember(muraqabahNotes, todayKey) {
                    muraqabahNotes.filter { it.showInMuhasabah && (it.dateKey == todayKey || it.isPinned) }
                }
                val generalMuhNotes = remember(muhNotes) { muhNotes.filter { it.covenantId == null } }
                // Stable initial order captured once per date/filter so cards don't jump mid-tap
                val initialOrderIds = remember(todayKey, activeToday.size) {
                    activeToday.sortedBy { cov ->
                        val l = getLog(cov.id)
                        when {
                            !l.isRecorded(cov) -> 0
                            !l.meetsThreshold(cov) -> 1
                            else -> 2
                        }
                    }.map { it.id }
                }
                val orderedCovenants = remember(activeToday, initialOrderIds) {
                    val idxMap = initialOrderIds.withIndex().associate { it.value to it.index }
                    activeToday.sortedBy { idxMap[it.id] ?: Int.MAX_VALUE }
                }
                val metCount = activeToday.count { getLog(it.id).meetsThreshold(it) }
                val recordedCount = activeToday.count { getLog(it.id).isRecorded(it) }
                val needsCount = activeToday.count { val l = getLog(it.id); l.isRecorded(it) && !l.meetsThreshold(it) }
                val remainingCount = (activeToday.size - recordedCount).coerceAtLeast(0)

                val visibleCovenants = when (muhFilter) {
                    1 -> orderedCovenants.filter { !getLog(it.id).isRecorded(it) }
                    2 -> orderedCovenants.filter { val l = getLog(it.id); l.isRecorded(it) && !l.meetsThreshold(it) }
                    else -> orderedCovenants
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(cornerDp + 2.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("محاسبه امشب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("جمع‌بندی آرام عهدهای امروز", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    OutlinedButton(
                                        onClick = { if (activeToday.isNotEmpty()) showFocusReview = true },
                                        shape = RoundedCornerShape(12.dp),
                                        enabled = activeToday.isNotEmpty(),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.Default.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("مرور شبانه", fontSize = 11.sp)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Triple("ثبت‌شده", "$recordedCount/${activeToday.size}", MaterialTheme.colorScheme.primary),
                                        Triple("موفق", "$metCount", Color(0xFF0F766E)),
                                        Triple("نیاز به جبران", "$needsCount", Color(0xFFD97706))
                                    ).forEach { (lbl, valStr, tint) ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = tint.copy(alpha = 0.08f),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                            ) {
                                                Text(
                                                    TripleCalendar.toPersianDigits(valStr),
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = tint
                                                )
                                                Text(lbl, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        0 to "همه (${TripleCalendar.toPersianDigits(activeToday.size)})",
                                        1 to "مانده (${TripleCalendar.toPersianDigits(remainingCount)})",
                                        2 to "جبران (${TripleCalendar.toPersianDigits(needsCount)})"
                                    ).forEach { (idx, label) ->
                                        val active = muhFilter == idx
                                        Surface(
                                            onClick = { muhFilter = idx },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            modifier = Modifier.weight(1f).height(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    label,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(visibleCovenants, key = { "muh_${it.id}" }) { cov ->
                        val log = getLog(cov.id)
                        val covNotes = muhNotes.filter { it.covenantId == cov.id }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            // 7-day mini streak dots
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("روند ۷ روز اخیر", fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (dOff in -6..0) {
                                        val dKey = TripleCalendar.addDays(today, dOff).toKey()
                                        val dLog = covenantLogs["${cov.id}__${dKey}"]
                                        val dotColor = when {
                                            dLog == null || !dLog.isRecorded(cov) -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                            dLog.meetsThreshold(cov) -> Color(0xFF567360)
                                            else -> Color(0xFFC25B4A)
                                        }
                                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor))
                                    }
                                }
                            }
                            MuhasabahCovenantCard(
                                covenant = cov,
                                log = log,
                                tomorrow = tomorrow,
                                cornerDp = cornerDp,
                                onUpdateLog = onUpdateLog,
                                onApplyMuaqabah = { target -> onApplyMuaqabah(cov, todayKey, tomorrow, target) }
                            )
                            if (covNotes.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        for (n in covNotes) {
                                            val ntColor = Color(n.noteType.colorHex)
                                            Text(
                                                "${n.noteType.labelFa} (${TripleCalendar.toPersianDigits(n.timeText)}): ${n.text}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ntColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (generalMuhNotes.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(cornerDp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable { showNotesDrawer = !showNotesDrawer },
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "یادداشت‌های کلی مراقبه (${TripleCalendar.toPersianDigits(generalMuhNotes.size)})",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Icon(
                                            if (showNotesDrawer) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (showNotesDrawer) {
                                        val noteStyle = MaterialTheme.typography.bodySmall
                                        val noteColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        Spacer(modifier = Modifier.height(6.dp))
                                        for (n in generalMuhNotes) {
                                            Text(
                                                "${TripleCalendar.toPersianDigits(n.timeText)} — ${n.text}",
                                                style = noteStyle,
                                                color = noteColor,
                                                modifier = Modifier.padding(vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (activeToday.isNotEmpty()) {
                        item {
                            Button(
                                onClick = onCompleteMuhasabah,
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (isMuhasabahDoneToday) "به‌روزرسانی ثبت محاسبه امشب ✓" else "ثبت و بستن محاسبه امشب",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddEditDialog) {
        AddEditCovenantDialog(
            initialDate = today,
            existing = editingCovenant,
            existingLinkedTask = editingCovenant?.linkedTaskId?.let { tid -> tasks.find { it.id == tid } },
            labels = labels,
            onCreateLabel = onCreateLabel,
            onDismiss = { showAddEditDialog = false },
            onSave = { cov, linkedTask ->
                onSaveCovenant(cov, linkedTask)
                showAddEditDialog = false
            }
        )
    }

    if (quickLinkCovenant != null) {
        val cov = quickLinkCovenant!!
        val existingTask = cov.linkedTaskId?.let { tid -> tasks.find { it.id == tid } } ?: TaskItem(
            title = cov.title,
            note = cov.description,
            startDateKey = todayKey,
            repeatType = RepeatType.DAILY
        )
        AddEditTaskDialog(
            initialDate = today,
            existingTask = existingTask,
            labels = labels,
            onCreateLabel = onCreateLabel,
            onDismiss = { quickLinkCovenant = null },
            onSave = { task ->
                onSaveCovenant(cov.copy(addToDailyTasks = true), task)
                quickLinkCovenant = null
            }
        )
    }

    if (showTemplatesDialog) {
        CovenantTemplatesDialog(
            onDismiss = { showTemplatesDialog = false },
            onSelectTemplate = { tpl ->
                onSaveCovenant(
                    CovenantItem(
                        title = tpl.title,
                        description = tpl.description,
                        type = tpl.type,
                        unit = tpl.unit,
                        targetValue = tpl.targetValue,
                        minThreshold = tpl.minThreshold,
                        periodType = tpl.periodType,
                        durationDays = tpl.periodType.defaultDays,
                        startDateKey = todayKey,
                        muaqabahTitle = tpl.muaqabahTitle
                    ),
                    null
                )
                showTemplatesDialog = false
            }
        )
    }

    if (showMoralSettingsDialog) {
        MoralNotificationSettingsDialog(
            today = today,
            moralSettings = moralSettings,
            tasks = tasks,
            labels = labels,
            onCreateLabel = onCreateLabel,
            onSave = { updated, taskTemplate, forMush ->
                onUpdateMoralSettings(updated, taskTemplate, forMush)
            },
            onDismiss = { showMoralSettingsDialog = false }
        )
    }

    if (showFocusReview && activeToday.isNotEmpty()) {
        FocusMuhasabahDialog(
            targetDate = today,
            nextDay = tomorrow,
            covenants = activeToday,
            covenantLogs = covenantLogs,
            onUpdateLog = onUpdateLog,
            onApplyMuaqabah = { cov, target -> onApplyMuaqabah(cov, todayKey, tomorrow, target) },
            onCompleteDay = {
                onCompleteMuhasabah()
                showFocusReview = false
            },
            onDismiss = { showFocusReview = false }
        )
    }
}

@Composable
private fun CovenantOverviewCard(
    covenant: CovenantItem,
    today: CalendarDate,
    cornerDp: androidx.compose.ui.unit.Dp,
    onEdit: () -> Unit,
    onLinkDaily: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val dayInfo = covenant.dayNumberOn(today)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerDp),
        border = BorderStroke(
            1.dp,
            if (covenant.isPinned) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (covenant.isPinned) {
                        Icon(Icons.Default.Star, contentDescription = "محوری", tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                    }
                    Text(covenant.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row {
                    IconButton(onClick = onLinkDaily, modifier = Modifier.size(30.dp)) {
                        Icon(
                            Icons.Default.Today,
                            contentDescription = "تنظیم در کارهای روزانه",
                            tint = if (covenant.addToDailyTasks) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "ویرایش", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onToggleArchive, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Inventory2, contentDescription = "بایگانی", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (covenant.description.isNotBlank()) {
                Text(covenant.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SmallBadge(covenant.type.labelFa, MaterialTheme.colorScheme.primary)
                if (dayInfo != null) {
                    SmallBadge("روز ${TripleCalendar.toPersianDigits(dayInfo.first)} از ${TripleCalendar.toPersianDigits(dayInfo.second)}", Color(0xFF0369A1))
                } else {
                    SmallBadge("همیشگی", Color(0xFF64748B))
                }
                if (covenant.addToDailyTasks) {
                    SmallBadge("در کارهای روزانه", Color(0xFF15803D))
                }
                if (covenant.isMuaqabahCompensation) {
                    SmallBadge("جبران", Color(0xFFB45309))
                }
            }

            val thresholdText = when (covenant.type) {
                CovenantType.YES_NO -> "حد کف: انجام کامل"
                CovenantType.COUNT_TIME -> "مطلوب: ${TripleCalendar.toPersianDigits(covenant.targetValue)} ${covenant.unit.labelFa} • حد کف: ${TripleCalendar.toPersianDigits(covenant.minThreshold)}"
                CovenantType.ABSTINENCE -> if (covenant.minThreshold == 0) "حد کف: پاکِ کامل (۰ لغزش)" else "حد کف: حداکثر ${TripleCalendar.toPersianDigits(covenant.minThreshold)} لغزش جزئی"
                CovenantType.QUALITY -> "حد کف: امتیاز ${TripleCalendar.toPersianDigits(covenant.minThreshold)} از ۵"
            }
            Text(thresholdText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (covenant.muaqabahTitle.isNotBlank()) {
                Text("معاتبه: ${covenant.muaqabahTitle}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB45309))
            }
        }
    }
}

@Composable
private fun MuraqabahCovenantCard(
    covenant: CovenantItem,
    log: CovenantDailyLog,
    today: CalendarDate,
    cornerDp: androidx.compose.ui.unit.Dp,
    onUpdateLog: (CovenantDailyLog) -> Unit
) {
    var timerRunning by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(timerRunning) {
        while (timerRunning) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerDp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(covenant.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                covenant.dayNumberOn(today)?.let { (d, tot) ->
                    Text("${TripleCalendar.toPersianDigits(d)}/${TripleCalendar.toPersianDigits(tot)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            when (covenant.type) {
                CovenantType.YES_NO -> {
                    FilterChip(
                        selected = log.done,
                        onClick = { onUpdateLog(log.copy(done = !log.done)) },
                        label = { Text(if (log.done) "موفق ✓" else "ثبت موفق") }
                    )
                }
                CovenantType.COUNT_TIME -> {
                    val progress = if (covenant.targetValue <= 0) 0f else (log.value.toFloat() / covenant.targetValue).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${TripleCalendar.toPersianDigits(log.value)} از ${TripleCalendar.toPersianDigits(covenant.targetValue)} ${covenant.unit.labelFa}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onUpdateLog(log.copy(value = (log.value - 1).coerceAtLeast(0))) },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.height(32.dp)
                            ) { Text("-۱") }
                            Button(
                                onClick = { onUpdateLog(log.copy(value = log.value + 1)) },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.height(32.dp)
                            ) { Text("+۱") }
                            if (covenant.targetValue >= 20) {
                                OutlinedButton(
                                    onClick = { onUpdateLog(log.copy(value = log.value + 10)) },
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier.height(32.dp)
                                ) { Text("+۱۰") }
                            }
                        }
                    }
                    if (covenant.unit == CovenantUnit.MINUTE) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    if (timerRunning) {
                                        val mins = (elapsedSeconds / 60).coerceAtLeast(1)
                                        onUpdateLog(log.copy(value = log.value + mins))
                                        elapsedSeconds = 0
                                        timerRunning = false
                                    } else {
                                        timerRunning = true
                                    }
                                },
                                modifier = Modifier.height(32.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(if (timerRunning) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (timerRunning) "توقف و افزودن (${TripleCalendar.toPersianDigits(elapsedSeconds / 60)}:${TripleCalendar.toPersianDigits("%02d".format(elapsedSeconds % 60))})" else "زمان‌سنج دقیقه‌ای", fontSize = 11.sp)
                            }
                        }
                    }
                }
                CovenantType.ABSTINENCE -> {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = log.abstinenceOutcome == AbstinenceOutcome.CLEAN,
                            onClick = { onUpdateLog(log.copy(abstinenceOutcome = AbstinenceOutcome.CLEAN, slipCount = 0)) },
                            label = { Text("پاک و در حال مراقبت", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = log.abstinenceOutcome == AbstinenceOutcome.MINOR_SLIP,
                            onClick = {
                                onUpdateLog(log.copy(abstinenceOutcome = AbstinenceOutcome.MINOR_SLIP, slipCount = (log.slipCount + 1).coerceAtLeast(1)))
                            },
                            label = { Text("لغزش (${TripleCalendar.toPersianDigits(log.slipCount)})", fontSize = 11.sp) }
                        )
                    }
                }
                CovenantType.QUALITY -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (star in 1..5) {
                            IconButton(onClick = { onUpdateLog(log.copy(qualityRating = star)) }, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    if (star <= log.qualityRating) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = null,
                                    tint = if (star <= log.qualityRating) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MuhasabahCovenantCard(
    covenant: CovenantItem,
    log: CovenantDailyLog,
    tomorrow: CalendarDate,
    cornerDp: androidx.compose.ui.unit.Dp,
    onUpdateLog: (CovenantDailyLog) -> Unit,
    onApplyMuaqabah: (MuaqabahTarget) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val recorded = log.isRecorded(covenant)
    val met = log.meetsThreshold(covenant)
    val needsMuaqabah = recorded && !met
    var detailsExpanded by remember(covenant.id) { mutableStateOf(false) }

    val borderCol = when {
        !recorded -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        met -> Color(0xFF0F766E).copy(alpha = 0.4f)
        else -> Color(0xFFD97706).copy(alpha = 0.45f)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerDp),
        border = BorderStroke(1.dp, borderCol),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    covenant.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (recorded) {
                    SmallBadge(
                        when {
                            met -> "موفق ✓"
                            log.muaqabahApplied -> "جبران ثبت شد ✓"
                            else -> "نیاز به جبران"
                        },
                        when {
                            met -> Color(0xFF0F766E)
                            log.muaqabahApplied -> Color(0xFF15803D)
                            else -> Color(0xFFD97706)
                        }
                    )
                }
            }

            MuhasabahInputControls(covenant = covenant, log = log, onUpdateLog = onUpdateLog)

            if (needsMuaqabah) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .clickable { detailsExpanded = !detailsExpanded }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (detailsExpanded) "بستن جزئیات و جبران" else "ریشه‌یابی و ثبت جبران (اختیاری)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (log.muaqabahApplied) Color(0xFF15803D) else Color(0xFFB45309),
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        imageVector = if (detailsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (log.muaqabahApplied) Color(0xFF15803D) else Color(0xFFB45309)
                    )
                }

                if (detailsExpanded) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QUICK_CAUSE_TAGS.forEach { tag ->
                            val selected = log.triggerNote.contains(tag)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val nextNote = if (selected) log.triggerNote else if (log.triggerNote.isBlank()) tag else "${log.triggerNote}، $tag"
                                    onUpdateLog(log.copy(triggerNote = nextNote))
                                },
                                label = { Text(tag, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = log.triggerNote,
                        onValueChange = { onUpdateLog(log.copy(triggerNote = it)) },
                        placeholder = { Text("چه چیزی باعث این لغزش شد؟ (اختیاری)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                    )

                    val mTitle = covenant.muaqabahTitle.ifBlank { "جبران: ${covenant.title}" }
                    if (log.muaqabahApplied) {
                        Text(
                            "معاتبه برای فردا (${TripleCalendar.formatJalaliShort(tomorrow)}) ثبت شد ✓",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF15803D),
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text("جبران پیشنهادی: $mTitle", style = MaterialTheme.typography.labelMedium, color = Color(0xFFB45309), fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onApplyMuaqabah(MuaqabahTarget.TOMORROW_MUHASABAH) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) { Text("محاسبه فردا", fontSize = 11.sp) }
                            OutlinedButton(
                                onClick = { onApplyMuaqabah(MuaqabahTarget.TOMORROW_DAILY) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) { Text("کارهای فردا", fontSize = 11.sp) }
                            Button(
                                onClick = { onApplyMuaqabah(MuaqabahTarget.BOTH) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) { Text("هر دو", fontSize = 11.sp) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MuhasabahInputControls(
    covenant: CovenantItem,
    log: CovenantDailyLog,
    onUpdateLog: (CovenantDailyLog) -> Unit
) {
    var showDirectNumDialog by remember(covenant.id) { mutableStateOf(false) }
    var directNumText by remember(covenant.id, log.value) { mutableStateOf(log.value.toString()) }

    when (covenant.type) {
        CovenantType.YES_NO -> {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val yesSelected = log.done
                val noSelected = !log.done && (log.yesNoFailed || log.triggerNote.isNotBlank() || log.muaqabahApplied)
                Surface(
                    onClick = { onUpdateLog(log.copy(done = true, yesNoFailed = false)) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (yesSelected) Color(0xFF0F766E) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = if (yesSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "موفق",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (yesSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    onClick = { onUpdateLog(log.copy(done = false, yesNoFailed = true)) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (noSelected) Color(0xFFD97706) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            tint = if (noSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "ناموفق",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (noSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        CovenantType.COUNT_TIME -> {
            val pct = if (covenant.targetValue <= 0) 0f else (log.value.toFloat() / covenant.targetValue).coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "کف قبولی: ${TripleCalendar.toPersianDigits(covenant.minThreshold)} ${covenant.unit.labelFa}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        onClick = {
                            directNumText = log.value.toString()
                            showDirectNumDialog = true
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ) {
                        Text(
                            "${TripleCalendar.toPersianDigits(log.value)} / ${TripleCalendar.toPersianDigits(covenant.targetValue)} ${covenant.unit.labelFa}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = { onUpdateLog(log.copy(value = (log.value - 1).coerceAtLeast(0))) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text("−", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                    }
                    Surface(
                        onClick = { onUpdateLog(log.copy(value = log.value + 1)) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text("+۱", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary) }
                    }
                    Surface(
                        onClick = { onUpdateLog(log.copy(value = log.value + 5)) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text("+۵", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                    }
                    Surface(
                        onClick = { onUpdateLog(log.copy(value = covenant.targetValue)) },
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF0F766E).copy(alpha = 0.14f),
                        modifier = Modifier.weight(1.2f).height(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text("کامل", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E)) }
                    }
                }
            }
            if (showDirectNumDialog) {
                AlertDialog(
                    onDismissRequest = { showDirectNumDialog = false },
                    title = { Text("ثبت مقدار دقیق (${covenant.unit.labelFa})", fontSize = 15.sp, fontWeight = FontWeight.Bold) },
                    text = {
                        OutlinedTextField(
                            value = directNumText,
                            onValueChange = { s -> directNumText = s.filter { it.isDigit() } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                val parsed = directNumText.toIntOrNull()?.coerceAtLeast(0) ?: log.value
                                onUpdateLog(log.copy(value = parsed))
                                showDirectNumDialog = false
                            })
                        )
                    },
                    confirmButton = {
                        Button(onClick = {
                            val parsed = directNumText.toIntOrNull()?.coerceAtLeast(0) ?: log.value
                            onUpdateLog(log.copy(value = parsed))
                            showDirectNumDialog = false
                        }) { Text("ثبت") }
                    },
                    dismissButton = { TextButton(onClick = { showDirectNumDialog = false }) { Text("انصراف") } }
                )
            }
        }
        CovenantType.ABSTINENCE -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val rows = listOf(
                    listOf(AbstinenceOutcome.CLEAN, AbstinenceOutcome.MINOR_SLIP),
                    listOf(AbstinenceOutcome.BROKEN, AbstinenceOutcome.NO_SITUATION)
                )
                rows.forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { outcome ->
                            val selected = log.abstinenceOutcome == outcome
                            val activeBg = when (outcome) {
                                AbstinenceOutcome.CLEAN -> Color(0xFF0F766E)
                                AbstinenceOutcome.MINOR_SLIP -> Color(0xFFD97706)
                                AbstinenceOutcome.BROKEN -> Color(0xFFDC2626)
                                else -> MaterialTheme.colorScheme.primary
                            }
                            Surface(
                                onClick = {
                                    val nextSlips = if (outcome == AbstinenceOutcome.MINOR_SLIP) log.slipCount.coerceAtLeast(1) else 0
                                    onUpdateLog(log.copy(abstinenceOutcome = outcome, slipCount = nextSlips))
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) activeBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        outcome.labelFa,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
                if (log.abstinenceOutcome == AbstinenceOutcome.MINOR_SLIP) {
                    val safeSlips = log.slipCount.coerceAtLeast(1)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تعداد لغزش:", style = MaterialTheme.typography.labelMedium)
                        Surface(
                            onClick = { onUpdateLog(log.copy(slipCount = (safeSlips - 1).coerceAtLeast(1))) },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(34.dp)
                        ) { Box(contentAlignment = Alignment.Center) { Text("−", fontWeight = FontWeight.Bold, fontSize = 16.sp) } }
                        Text(TripleCalendar.toPersianDigits(safeSlips), fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 4.dp))
                        Surface(
                            onClick = { onUpdateLog(log.copy(slipCount = safeSlips + 1)) },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        ) { Box(contentAlignment = Alignment.Center) { Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimary) } }
                    }
                }
            }
        }
        CovenantType.QUALITY -> {
            val ratingLabel = when (log.qualityRating) {
                1 -> "ضعیف"
                2 -> "کم"
                3 -> "متوسط"
                4 -> "خوب"
                5 -> "عالی"
                else -> "انتخاب کنید"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (star in 1..5) {
                        IconButton(onClick = { onUpdateLog(log.copy(qualityRating = star)) }, modifier = Modifier.size(38.dp)) {
                            Icon(
                                if (star <= log.qualityRating) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = null,
                                tint = if (star <= log.qualityRating) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text(
                    ratingLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (log.qualityRating > 0) FontWeight.Bold else FontWeight.Normal,
                    color = if (log.qualityRating > 0) Color(0xFFB45309) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun FocusMuhasabahDialog(
    targetDate: CalendarDate,
    nextDay: CalendarDate,
    covenants: List<CovenantItem>,
    covenantLogs: Map<String, CovenantDailyLog>,
    onUpdateLog: (CovenantDailyLog) -> Unit,
    onApplyMuaqabah: (CovenantItem, MuaqabahTarget) -> Unit,
    onCompleteDay: () -> Unit,
    onDismiss: () -> Unit
) {
    val dateKey = targetDate.toKey()
    var index by remember { mutableIntStateOf(0) }
    val safeIdx = index.coerceIn(0, (covenants.size - 1).coerceAtLeast(0))
    val cov = covenants[safeIdx]
    val log = covenantLogs["${cov.id}__${dateKey}"] ?: CovenantDailyLog(covenantId = cov.id, dateKey = dateKey)

    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "محاسبه ${TripleCalendar.formatJalaliShort(targetDate)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${TripleCalendar.toPersianDigits(safeIdx + 1)} از ${TripleCalendar.toPersianDigits(covenants.size)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (safeIdx + 1).toFloat() / covenants.size.coerceAtLeast(1) },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp))
                    )

                    MuhasabahCovenantCard(
                        covenant = cov,
                        log = log,
                        tomorrow = nextDay,
                        cornerDp = 16.dp,
                        onUpdateLog = onUpdateLog,
                        onApplyMuaqabah = { target -> onApplyMuaqabah(cov, target) }
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = onDismiss) { Text("بستن") }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (safeIdx > 0) {
                                OutlinedButton(onClick = { index = safeIdx - 1 }) { Text("قبلی") }
                            }
                            if (safeIdx < covenants.lastIndex) {
                                Button(onClick = { index = safeIdx + 1 }) { Text("بعدی") }
                            } else {
                                Button(onClick = onCompleteDay) { Text("ثبت نهایی محاسبه") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditCovenantDialog(
    initialDate: CalendarDate,
    existing: CovenantItem?,
    existingLinkedTask: TaskItem?,
    labels: List<TaskLabel>,
    onCreateLabel: (String, Long) -> TaskLabel,
    showAddToDailyTasksOption: Boolean = true,
    onDismiss: () -> Unit,
    onSave: (CovenantItem, TaskItem?) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var type by remember { mutableStateOf(existing?.type ?: CovenantType.YES_NO) }
    var unit by remember { mutableStateOf(existing?.unit ?: CovenantUnit.COUNT) }
    var targetValueText by remember { mutableStateOf((existing?.targetValue ?: 100).toString()) }
    var minThresholdText by remember {
        mutableStateOf(
            when (existing?.type ?: CovenantType.YES_NO) {
                CovenantType.YES_NO -> "1"
                CovenantType.COUNT_TIME -> (existing?.minThreshold ?: 30).toString()
                CovenantType.ABSTINENCE -> (existing?.minThreshold ?: 0).toString()
                CovenantType.QUALITY -> (existing?.minThreshold ?: 3).toString()
            }
        )
    }
    var periodType by remember { mutableStateOf(existing?.periodType ?: CovenantPeriodType.ONGOING) }
    var customDaysText by remember { mutableStateOf((existing?.durationDays?.takeIf { it > 0 } ?: 7).toString()) }
    var isPinned by remember { mutableStateOf(existing?.isPinned ?: false) }
    var muaqabahTitle by remember { mutableStateOf(existing?.muaqabahTitle ?: "") }
    var muaqabahTarget by remember { mutableStateOf(existing?.muaqabahTarget ?: MuaqabahTarget.TOMORROW_DAILY) }

    var addToDailyTasks by remember { mutableStateOf(existing?.addToDailyTasks ?: false) }
    var linkedTaskTemplate by remember {
        mutableStateOf(
            existingLinkedTask ?: TaskItem(
                title = title,
                note = description,
                startDateKey = initialDate.toKey(),
                repeatType = RepeatType.DAILY
            )
        )
    }
    var showDailyTaskEditor by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Card(
                modifier = Modifier.fillMaxWidth().heightIn(max = 640.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        if (existing == null) "افزودن عهد جدید" else "ویرایش عهد",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان عهد") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    ,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("توضیح کوتاه (اختیاری)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    ,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                    )

                    Text("مدل محاسبه:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    CovenantType.entries.forEachIndexed { idx, ct ->
                        val selected = type == ct
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    type = ct
                                    minThresholdText = when (ct) {
                                        CovenantType.YES_NO -> "1"
                                        CovenantType.COUNT_TIME -> "30"
                                        CovenantType.ABSTINENCE -> "0"
                                        CovenantType.QUALITY -> "3"
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${TripleCalendar.toPersianDigits(idx + 1)}. ${ct.labelFa}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text(ct.descriptionFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(ct.exampleFa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    if (type == CovenantType.COUNT_TIME) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CovenantUnit.entries.forEach { u ->
                                FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u.labelFa) })
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = targetValueText,
                                onValueChange = { targetValueText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("عدد مطلوب") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            ,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                            )
                            OutlinedTextField(
                                value = minThresholdText,
                                onValueChange = { minThresholdText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("حد کف معاتبه") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            ,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                            )
                        }
                    } else if (type == CovenantType.ABSTINENCE) {
                        OutlinedTextField(
                            value = minThresholdText,
                            onValueChange = { minThresholdText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("حد کف لغزش مجاز (۰ = پاکِ کامل)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        ,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                        )
                    } else if (type == CovenantType.QUALITY) {
                        Text("حد کف امتیاز (۱ تا ۵):", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (q in 1..5) {
                                FilterChip(
                                    selected = (minThresholdText.toIntOrNull() ?: 3) == q,
                                    onClick = { minThresholdText = q.toString() },
                                    label = { Text(TripleCalendar.toPersianDigits(q)) }
                                )
                            }
                        }
                    }

                    Text("دوره / چله:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CovenantPeriodType.entries.forEach { pt ->
                            FilterChip(
                                selected = periodType == pt,
                                onClick = { periodType = pt },
                                label = { Text(pt.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }
                    if (periodType == CovenantPeriodType.CUSTOM) {
                        OutlinedTextField(
                            value = customDaysText,
                            onValueChange = { customDaysText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("تعداد روز دوره") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        ,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                        )
                    }

                    OutlinedTextField(
                        value = muaqabahTitle,
                        onValueChange = { muaqabahTitle = it },
                        label = { Text("معاتبه در صورت نرسیدن به حد کف (اختیاری)") },
                        placeholder = { Text("مثلاً: ۵۰ صلوات یا ۲ رکعت نماز جبرانی") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    ,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                    )

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("ستاره‌دار (عهد محوری)", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = isPinned, onCheckedChange = { isPinned = it })
                    }

                    if (showAddToDailyTasksOption) {
                        HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Checkbox(checked = addToDailyTasks, onCheckedChange = { addToDailyTasks = it })
                            Text("افزودن به کارهای روزانه", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            if (addToDailyTasks) {
                                TextButton(onClick = { showDailyTaskEditor = true }) { Text("جزئیات کار") }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismiss) { Text("انصراف") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val cleanTitle = title.trim()
                                if (cleanTitle.isEmpty()) return@Button
                                val duration = when (periodType) {
                                    CovenantPeriodType.ONGOING -> 0
                                    CovenantPeriodType.CHELLAH -> 40
                                    CovenantPeriodType.TWO_WEEKS -> 14
                                    CovenantPeriodType.CUSTOM -> (customDaysText.toIntOrNull() ?: 7).coerceAtLeast(1)
                                }
                                val targetVal = (targetValueText.toIntOrNull() ?: 100).coerceAtLeast(1)
                                val minThr = when (type) {
                                    CovenantType.YES_NO -> 1
                                    CovenantType.COUNT_TIME -> (minThresholdText.toIntOrNull() ?: 1).coerceIn(1, targetVal)
                                    CovenantType.ABSTINENCE -> (minThresholdText.toIntOrNull() ?: 0).coerceAtLeast(0)
                                    CovenantType.QUALITY -> (minThresholdText.toIntOrNull() ?: 3).coerceIn(1, 5)
                                }
                                val cov = CovenantItem(
                                    id = existing?.id ?: java.util.UUID.randomUUID().toString(),
                                    title = cleanTitle,
                                    description = description.trim(),
                                    type = type,
                                    unit = unit,
                                    targetValue = targetVal,
                                    minThreshold = minThr,
                                    periodType = periodType,
                                    durationDays = duration,
                                    startDateKey = existing?.startDateKey ?: initialDate.toKey(),
                                    isPinned = isPinned,
                                    isArchived = existing?.isArchived ?: false,
                                    isMuaqabahCompensation = existing?.isMuaqabahCompensation ?: false,
                                    muaqabahTitle = muaqabahTitle.trim(),
                                    muaqabahTarget = muaqabahTarget,
                                    addToDailyTasks = addToDailyTasks,
                                    linkedTaskId = existing?.linkedTaskId
                                )
                                val taskToSave = if (addToDailyTasks) {
                                    linkedTaskTemplate.copy(
                                        title = linkedTaskTemplate.title.ifBlank { cleanTitle },
                                        note = linkedTaskTemplate.note.ifBlank { description.trim() }
                                    )
                                } else null
                                onSave(cov, taskToSave)
                            }
                        ) { Text("ذخیره") }
                    }
                }
            }
        }
    }

    if (showDailyTaskEditor) {
        AddEditTaskDialog(
            initialDate = initialDate,
            existingTask = linkedTaskTemplate.copy(title = linkedTaskTemplate.title.ifBlank { title }),
            labels = labels,
            onCreateLabel = onCreateLabel,
            onDismiss = { showDailyTaskEditor = false },
            onSave = { t ->
                linkedTaskTemplate = t
                addToDailyTasks = true
                showDailyTaskEditor = false
            }
        )
    }
}

@Composable
private fun CovenantTemplatesDialog(
    onDismiss: () -> Unit,
    onSelectTemplate: (CovenantTemplate) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Card(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("الگوهای آماده مشارطه", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    BUILTIN_TEMPLATES.forEach { tpl ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onSelectTemplate(tpl) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(tpl.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text(tpl.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${tpl.type.labelFa} • ${tpl.periodType.labelFa}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismiss) { Text("بستن") }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoralNotificationSettingsDialog(
    today: CalendarDate,
    moralSettings: MoralModuleSettings,
    tasks: List<TaskItem>,
    labels: List<TaskLabel>,
    onCreateLabel: (String, Long) -> TaskLabel,
    onSave: (MoralModuleSettings, TaskItem?, Boolean?) -> Unit,
    onDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current
    var state by remember { mutableStateOf(moralSettings) }
    var editingDailyForMusharatah by remember { mutableStateOf<Boolean?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Card(
                modifier = Modifier.fillMaxWidth().heightIn(max = 640.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("تنظیمات اعلان و کار روزانه", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                    // Musharatah section
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("اعلان مشارطه صبح", fontWeight = FontWeight.Bold)
                            Text("مستقل از لیست کارهای امروز", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = state.musharatahNotifEnabled, onCheckedChange = {
                            state = state.copy(musharatahNotifEnabled = it)
                            onSave(state, null, null)
                        })
                    }
                    OutlinedTextField(
                        value = state.musharatahTitle,
                        onValueChange = { state = state.copy(musharatahTitle = it) },
                        label = { Text("عنوان اعلان مشارطه") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    ,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                    )
                    OutlinedTextField(
                        value = state.musharatahBody,
                        onValueChange = { state = state.copy(musharatahBody = it) },
                        label = { Text("متن توضیح اعلان مشارطه") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    ,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = {
                            TimePickerDialog(context, { _, h, m ->
                                state = state.copy(musharatahHour = h, musharatahMinute = m)
                                onSave(state, null, null)
                            }, state.musharatahHour, state.musharatahMinute, true).show()
                        }) {
                            Text("ساعت: ${TripleCalendar.toPersianDigits("%02d:%02d".format(state.musharatahHour, state.musharatahMinute))}")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = state.musharatahInDailyTasks, onCheckedChange = { checked ->
                                val next = state.copy(musharatahInDailyTasks = checked)
                                state = next
                                if (checked) {
                                    val defTask = state.musharatahTaskId?.let { id -> tasks.find { it.id == id } } ?: TaskItem(
                                        title = state.musharatahTitle.ifBlank { "مشارطه صبح" },
                                        note = state.musharatahBody,
                                        startDateKey = today.toKey(),
                                        repeatType = RepeatType.DAILY,
                                        reminderEnabled = state.musharatahNotifEnabled,
                                        reminderHour = state.musharatahHour,
                                        reminderMinute = state.musharatahMinute
                                    )
                                    onSave(next, defTask, true)
                                } else {
                                    onSave(next, null, true)
                                }
                            })
                            Text("در کارهای روزانه", fontSize = 12.sp)
                        }
                    }
                    if (state.musharatahInDailyTasks) {
                        TextButton(onClick = { editingDailyForMusharatah = true }) { Text("ویرایش جزئیات کار روزانه مشارطه (اهمیت، برچسب، تکرار...)") }
                    }

                    HorizontalDivider()

                    // Midday Muraqabah
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("یادآورهای مراقبه میان‌روز", fontWeight = FontWeight.Bold)
                        Switch(checked = state.muraqabahMiddayEnabled, onCheckedChange = {
                            state = state.copy(muraqabahMiddayEnabled = it)
                            onSave(state, null, null)
                        })
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.muraqabahMiddayTimes.forEachIndexed { idx, tStr ->
                            InputChip(
                                selected = true,
                                onClick = {
                                    val nextTimes = state.muraqabahMiddayTimes.toMutableList().apply { removeAt(idx) }
                                    state = state.copy(muraqabahMiddayTimes = nextTimes.ifEmpty { listOf("13:00") })
                                    onSave(state, null, null)
                                },
                                label = { Text("${TripleCalendar.toPersianDigits(tStr)} ✕") }
                            )
                        }
                        OutlinedButton(onClick = {
                            TimePickerDialog(context, { _, h, m ->
                                val formatted = "%02d:%02d".format(h, m)
                                state = state.copy(muraqabahMiddayTimes = (state.muraqabahMiddayTimes + formatted).distinct())
                                onSave(state, null, null)
                            }, 13, 0, true).show()
                        }) { Text("+ افزودن ساعت") }
                    }

                    HorizontalDivider()

                    // Muhasabah section
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("اعلان محاسبه شب", fontWeight = FontWeight.Bold)
                            Text("مستقل از لیست کارهای امروز", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = state.muhasabahNotifEnabled, onCheckedChange = {
                            state = state.copy(muhasabahNotifEnabled = it)
                            onSave(state, null, null)
                        })
                    }
                    OutlinedTextField(
                        value = state.muhasabahTitle,
                        onValueChange = { state = state.copy(muhasabahTitle = it) },
                        label = { Text("عنوان اعلان محاسبه") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    ,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                    )
                    OutlinedTextField(
                        value = state.muhasabahBody,
                        onValueChange = { state = state.copy(muhasabahBody = it) },
                        label = { Text("متن توضیح اعلان محاسبه") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    ,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() })
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = {
                            TimePickerDialog(context, { _, h, m ->
                                state = state.copy(muhasabahHour = h, muhasabahMinute = m)
                                onSave(state, null, null)
                            }, state.muhasabahHour, state.muhasabahMinute, true).show()
                        }) {
                            Text("ساعت: ${TripleCalendar.toPersianDigits("%02d:%02d".format(state.muhasabahHour, state.muhasabahMinute))}")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = state.muhasabahInDailyTasks, onCheckedChange = { checked ->
                                val next = state.copy(muhasabahInDailyTasks = checked)
                                state = next
                                if (checked) {
                                    val defTask = state.muhasabahTaskId?.let { id -> tasks.find { it.id == id } } ?: TaskItem(
                                        title = state.muhasabahTitle.ifBlank { "محاسبه شب" },
                                        note = state.muhasabahBody,
                                        startDateKey = today.toKey(),
                                        repeatType = RepeatType.DAILY,
                                        reminderEnabled = state.muhasabahNotifEnabled,
                                        reminderHour = state.muhasabahHour,
                                        reminderMinute = state.muhasabahMinute
                                    )
                                    onSave(next, defTask, false)
                                } else {
                                    onSave(next, null, false)
                                }
                            })
                            Text("در کارهای روزانه", fontSize = 12.sp)
                        }
                    }
                    if (state.muhasabahInDailyTasks) {
                        TextButton(onClick = { editingDailyForMusharatah = false }) { Text("ویرایش جزئیات کار روزانه محاسبه (اهمیت، برچسب، تکرار...)") }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(onClick = {
                            onSave(state, null, null)
                            onDismiss()
                        }) { Text("ذخیره و بستن") }
                    }
                }
            }
        }
    }

    editingDailyForMusharatah?.let { isMush ->
        val existingId = if (isMush) state.musharatahTaskId else state.muhasabahTaskId
        val baseTask = existingId?.let { id -> tasks.find { it.id == id } } ?: TaskItem(
            title = if (isMush) state.musharatahTitle else state.muhasabahTitle,
            note = if (isMush) state.musharatahBody else state.muhasabahBody,
            startDateKey = today.toKey(),
            repeatType = RepeatType.DAILY,
            reminderEnabled = true,
            reminderHour = if (isMush) state.musharatahHour else state.muhasabahHour,
            reminderMinute = if (isMush) state.musharatahMinute else state.muhasabahMinute
        )
        AddEditTaskDialog(
            initialDate = today,
            existingTask = baseTask,
            labels = labels,
            onCreateLabel = onCreateLabel,
            onDismiss = { editingDailyForMusharatah = null },
            onSave = { task ->
                val updated = if (isMush) state.copy(musharatahInDailyTasks = true) else state.copy(muhasabahInDailyTasks = true)
                state = updated
                onSave(updated, task, isMush)
                editingDailyForMusharatah = null
            }
        )
    }
}

@Composable
private fun SmallBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.13f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Medium)
    }
}
