package com.rooznegar.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.data.TaskRepository
import com.rooznegar.app.model.TaskItem
import com.rooznegar.app.model.TaskStatus
import com.rooznegar.app.model.RepeatType
import com.rooznegar.app.notifications.NotificationScheduler
import com.rooznegar.app.ui.components.AddEditProjectDialog
import com.rooznegar.app.ui.components.AppLockOverlay
import com.rooznegar.app.ui.components.NotebooksDialog
import com.rooznegar.app.ui.components.AddEditTaskDialog
import com.rooznegar.app.ui.components.DeepWorkDialog
import com.rooznegar.app.ui.components.GlobalSearchDialog
import com.rooznegar.app.ui.components.OnboardingTourDialog
import com.rooznegar.app.ui.components.PrayerSettingsDialog
import com.rooznegar.app.ui.components.SettingsDialog
import com.rooznegar.app.ui.screens.CalendarScreen
import com.rooznegar.app.ui.screens.StatsScreen
import com.rooznegar.app.ui.screens.FocusMuhasabahDialog
import com.rooznegar.app.ui.screens.MoralScreen
import com.rooznegar.app.ui.screens.AddEditCovenantDialog
import com.rooznegar.app.ui.screens.TodayScreen
import androidx.compose.foundation.isSystemInDarkTheme
import kotlinx.coroutines.launch
import com.rooznegar.app.model.ThemeMode
import com.rooznegar.app.ui.theme.RoozNegarTheme
import com.rooznegar.app.widget.RoozNegarWidgetProvider
import com.rooznegar.app.ui.components.SleepRoutineDialog
import com.rooznegar.app.ui.components.WhatsNewDialog
import com.rooznegar.app.ui.components.FirstLaunchOnboardingDialog
import com.rooznegar.app.model.CovenantType
import com.rooznegar.app.model.CovenantPeriodType
import com.rooznegar.app.model.CovenantItem
import com.rooznegar.app.calendar.PrayerTimesCalculator
import androidx.compose.ui.res.painterResource

class MainActivity : ComponentActivity() {
    private var widgetAddDateState by mutableStateOf<String?>(null)
    private var openSleepState by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.layoutDirection = View.LAYOUT_DIRECTION_RTL
        widgetAddDateState = intent?.getStringExtra(RoozNegarWidgetProvider.EXTRA_OPEN_ADD_DATE)
        openSleepState = intent?.getBooleanExtra(NotificationScheduler.EXTRA_OPEN_SLEEP, false) == true

        val repository = TaskRepository(applicationContext)
        NotificationScheduler.rescheduleAll(applicationContext, repository.tasks.value, repository.settings.value, repository.moralSettings.value)

        setContent {
            val settings by repository.settings.collectAsState()
            val effectiveDark = when (settings.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            RoozNegarTheme(
                palette = settings.themePalette,
                darkMode = effectiveDark,
                fontScale = settings.fontScale,
                fontStyle = settings.fontStyle,
                cardCornerDp = settings.cardCornerDp,
                cardStyle = settings.cardStyle,
                compactMode = settings.compactMode,
                layoutDensity = settings.layoutDensity,
                surfaceWarmth = settings.surfaceWarmth
            ) {
                val currentBg = MaterialTheme.colorScheme.background
                val bgInt = android.graphics.Color.argb(
                    (currentBg.alpha * 255).toInt(),
                    (currentBg.red * 255).toInt(),
                    (currentBg.green * 255).toInt(),
                    (currentBg.blue * 255).toInt()
                )
                LaunchedEffect(effectiveDark, settings.surfaceWarmth) {
                    window.statusBarColor = bgInt
                    window.navigationBarColor = bgInt
                    val ctrl = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
                    ctrl.isAppearanceLightStatusBars = !effectiveDark
                    ctrl.isAppearanceLightNavigationBars = !effectiveDark
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    RoozNegarApp(
                        repository = repository,
                        widgetAddDateKey = widgetAddDateState,
                        onConsumeWidgetAdd = { widgetAddDateState = null },
                        openSleepFromAlarm = openSleepState,
                        onConsumeOpenSleep = { openSleepState = false }
                    )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        widgetAddDateState = intent.getStringExtra(RoozNegarWidgetProvider.EXTRA_OPEN_ADD_DATE)
        openSleepState = intent.getBooleanExtra(NotificationScheduler.EXTRA_OPEN_SLEEP, false)
    }
}

@Composable
fun RoozNegarApp(
    repository: TaskRepository,
    widgetAddDateKey: String?,
    onConsumeWidgetAdd: () -> Unit,
    openSleepFromAlarm: Boolean = false,
    onConsumeOpenSleep: () -> Unit = {}
) {
    val context = LocalContext.current
    val tasks by repository.tasks.collectAsState()
    val labels by repository.labels.collectAsState()
    val settings by repository.settings.collectAsState()
    val prayers by repository.prayers.collectAsState()
    val manualQaza by repository.manualQaza.collectAsState()
    val moods by repository.moods.collectAsState()
    val notebooks by repository.notebooks.collectAsState()
    val projects by repository.projects.collectAsState()
    val covenants by repository.covenants.collectAsState()
    val covenantLogs by repository.covenantLogs.collectAsState()
    val muraqabahNotes by repository.muraqabahNotes.collectAsState()
    val moralSettings by repository.moralSettings.collectAsState()
    val deepWorkSessions by repository.deepWorkSessions.collectAsState()

    var today by remember { mutableStateOf(TripleCalendar.todayJalali()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                val nowDate = TripleCalendar.todayJalali()
                if (nowDate != today) today = nowDate
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val todayJdn = TripleCalendar.jalaliToJdn(today.year, today.month, today.day)
    var currentTab by remember { mutableIntStateOf(repository.settings.value.startTab.coerceIn(0, 3)) }
    var selectedCalendarDate by remember { mutableStateOf(today) }
    var activeTodayDate by remember { mutableStateOf(today) }
    var showPrayerSettings by remember { mutableStateOf(false) }

    var showTaskDialog by remember { mutableStateOf(false) }
    var showCalendarProjectDialog by remember { mutableStateOf(false) }
    var showFabMenu by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var dialogTargetDate by remember { mutableStateOf(today) }
    var showSettings by remember { mutableStateOf(false) }
    var settingsInitialTab by remember { mutableIntStateOf(0) }
    var showDeepWorkDialog by remember { mutableStateOf(false) }
    var showGlobalSearch by remember { mutableStateOf(false) }
    var showOnboardingTour by remember { mutableStateOf(false) }
    var showFirstLaunch by remember { mutableStateOf(!settings.hasSeenOnboarding) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var sleepInitialTab by remember { mutableIntStateOf(1) }
    var sleepPendingCovenant by remember { mutableStateOf<CovenantItem?>(null) }
    LaunchedEffect(openSleepFromAlarm) { if (openSleepFromAlarm) { sleepInitialTab = 1; showSleepDialog = true; onConsumeOpenSleep() } }
    var showGlobalNotebooks by remember { mutableStateOf(false) }
    var isAppUnlocked by remember(settings.appLockEnabled) { mutableStateOf(!settings.appLockEnabled) }
    val lockWholeApp = settings.appLockEnabled && settings.appLockScope == "ALL" && !isAppUnlocked
    val lockPrivateSections = settings.appLockEnabled && settings.appLockScope == "PRIVATE" && !isAppUnlocked
    var missedMuhasabahDate by remember { mutableStateOf<CalendarDate?>(null) }
    val missedMuhasabahDates = remember(covenants, moralSettings, today) {
        repository.missedMuhasabahDates(today)
    }
    val overdueOccurrences = remember(tasks, settings.closedDates, today) {
        repository.overdueOccurrences(today)
    }

    LaunchedEffect(widgetAddDateKey) {
        if (widgetAddDateKey != null) {
            editingTask = null
            dialogTargetDate = CalendarDate.fromKey(widgetAddDateKey) ?: today
            showTaskDialog = true
            onConsumeWidgetAdd()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            NotificationScheduler.sendTestNotification(context)
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            try {
                val data = repository.exportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(data.toByteArray(Charsets.UTF_8))
                }
                repository.recordBackupTimestamp()
                Toast.makeText(context, "پشتیبان با موفقیت ذخیره شد", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(context, "خطا در ذخیره فایل پشتیبان", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val jsonText = context.contentResolver.openInputStream(uri)?.use { inp ->
                    inp.bufferedReader(Charsets.UTF_8).readText()
                } ?: ""
                val ok = repository.importBackupJson(jsonText)
                Toast.makeText(
                    context,
                    if (ok) "اطلاعات با موفقیت بازیابی شد" else "فایل پشتیبان معتبر نیست",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (_: Exception) {
                Toast.makeText(context, "خطا در خواندن فایل پشتیبان", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    if (lockWholeApp) {
        AppLockOverlay(
            pin = settings.appLockPin,
            useDeviceCredential = true,
            title = "روزنگار قفل است",
            onUnlocked = { isAppUnlocked = true }
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        floatingActionButton = {
            if (currentTab == 0 || currentTab == 1) {
                Box {
                    FloatingActionButton(
                        onClick = {
                            if (currentTab == 1) {
                                showFabMenu = true
                            } else {
                                editingTask = null
                                dialogTargetDate = today
                                showTaskDialog = true
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = MaterialTheme.colorScheme.primary
                    ) { Icon(Icons.Default.Add, contentDescription = "افزودن") }

                    DropdownMenu(
                        expanded = showFabMenu,
                        onDismissRequest = { showFabMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("کار جدید") },
                            leadingIcon = { Icon(Icons.Default.TaskAlt, contentDescription = null) },
                            onClick = {
                                showFabMenu = false
                                editingTask = null
                                dialogTargetDate = selectedCalendarDate
                                showTaskDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("پروژه و فرآیند جدید") },
                            leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) },
                            onClick = {
                                showFabMenu = false
                                showCalendarProjectDialog = true
                            }
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Column {
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    NavigationBarItem(selected = currentTab == 0, onClick = { currentTab = 0 }, icon = { Icon(Icons.Default.Today, null) }, label = { Text("امروز", fontSize = 11.sp) })
                    NavigationBarItem(selected = currentTab == 2, onClick = { currentTab = 2 }, icon = { Icon(if (currentTab == 2) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null) }, label = { Text("خودنگار", fontSize = 11.sp) })
                    NavigationBarItem(selected = currentTab == 1, onClick = { currentTab = 1 }, icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("تقویم", fontSize = 11.sp) })
                    NavigationBarItem(selected = currentTab == 3, onClick = { currentTab = 3 }, icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("آمار", fontSize = 11.sp) })
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentTab) {
                0 -> TodayScreen(
                    today = today,
                    activeDate = activeTodayDate,
                    onSelectActiveDate = { activeTodayDate = it },
                    hijriOffsetDays = settings.hijriOffsetDays,
                    prayerCityId = settings.prayerCityId,
                    showGlobalOccasions = settings.showGlobalOccasions,
                    showRevolutionOccasions = settings.showRevolutionOccasions,
                    onOpenPrayerSettings = { showPrayerSettings = true },
                    headerGradient = settings.headerGradient,
                    userName = settings.userName,
                    dailyMotto = settings.dailyMotto,
                    showSevenDayStrip = settings.showSevenDayStrip,
                    weekStripStyle = settings.weekStripStyle,
                    showSleepCard = settings.showSleepCard,
                    sleepSummaryText = settings.sleepSettings.let { sl ->
                        when {
                            sl.lastSleepBedTime.isNotBlank() -> "خواب ${TripleCalendar.toPersianDigits(sl.lastSleepBedTime)} • اذکار شبانه"
                            sl.calcMode == "BY_BED" -> "خواب ${TripleCalendar.toPersianDigits("%02d:%02d".format(sl.manualBedHour, sl.manualBedMinute))} • اذکار شبانه"
                            sl.wakeAnchor == "FAJR" -> "بیداری با اذان صبح • اذکار"
                            sl.wakeAnchor == "SUNRISE" -> "بیداری با طلوع • اذکار"
                            else -> "بیداری ${TripleCalendar.toPersianDigits("%02d:%02d".format(sl.manualWakeHour, sl.manualWakeMinute))} • اذکار"
                        }
                    },
                    onOpenSleep = { sleepInitialTab = 1; showSleepDialog = true },
                    onEditTaskOnlyThisDay = { t, d ->
                        val singleCopy = t.copy(
                            id = java.util.UUID.randomUUID().toString(),
                            startDateKey = d.toKey(),
                            endDateKey = null,
                            repeatType = RepeatType.NONE,
                            repeatDaysOfWeek = emptySet(),
                            statusByDate = emptyMap()
                        )
                        repository.setTaskStatus(t.id, d.toKey(), TaskStatus.DISMISSED)
                        editingTask = singleCopy
                        dialogTargetDate = d
                        showTaskDialog = true
                    },
                    onMarkTaskMissed = { taskId, dk -> repository.setTaskStatus(taskId, dk, TaskStatus.DISMISSED) },
                    onMoveTaskToDate = { t, d, target ->
                        if (t.repeatType == RepeatType.NONE) {
                            repository.moveTaskToDate(t.id, target)
                        } else {
                            repository.setTaskStatus(t.id, d.toKey(), TaskStatus.DISMISSED)
                            repository.addOrUpdateTask(
                                t.copy(
                                    id = java.util.UUID.randomUUID().toString(),
                                    startDateKey = target.toKey(),
                                    endDateKey = null,
                                    repeatType = RepeatType.NONE,
                                    repeatDaysOfWeek = emptySet(),
                                    statusByDate = emptyMap()
                                )
                            )
                        }
                    },
                    onSkipTaskOccurrence = { taskId, dk -> repository.setTaskStatus(taskId, dk, TaskStatus.DISMISSED) },
                    showPrayerTimesBar = settings.showPrayerTimesBar,
                    showDailyPrayersRow = settings.showDailyPrayersRow,
                    showDeepWorkCard = settings.showDeepWorkCard,
                    showProjectsCard = settings.showProjectsCard,
                    showMoodRow = settings.showMoodRow,
                    todaySectionOrder = settings.todaySectionOrder,
                    headerBgPreset = settings.headerBgPreset,
                    headerBgScrimAlpha = settings.headerBgScrimAlpha,
                    headerTextContrastMode = settings.headerTextContrastMode,
                    headerBgAnimation = settings.headerBgAnimation,
                    onOpenNotebooks = { showGlobalNotebooks = true },
                    onOpenAddTask = {
                        editingTask = null
                        dialogTargetDate = activeTodayDate
                        showTaskDialog = true
                    },
                    tasks = tasks,
                    labels = labels,
                    todayPrayers = prayers[activeTodayDate.toKey()] ?: emptyMap(),
                    todayMood = moods[activeTodayDate.toKey()],
                    projects = projects,
                    deepWorkMinutesToday = deepWorkSessions.filter { it.dateKey == today.toKey() }.sumOf { it.minutes },
                    onOpenDeepWork = { showDeepWorkDialog = true },
                    onToggleProjectActive = { pid -> repository.toggleProjectActive(pid, today) },
                    missedMuhasabahDates = missedMuhasabahDates,
                    onOpenMissedMuhasabah = { d -> missedMuhasabahDate = d },
                    onSelectMood = { m -> repository.setMood(activeTodayDate.toKey(), m) },
                    onUpdatePrayer = { pt, entry -> repository.updatePrayer(activeTodayDate.toKey(), pt, entry) },
                    isTodayClosed = activeTodayDate.toKey() in settings.closedDates,
                    onToggleCloseToday = { repository.toggleCloseDay(activeTodayDate.toKey()) },
                    overdueOccurrences = overdueOccurrences,
                    onOpenSearch = { showGlobalSearch = true },
                    onToggleDone = { id, key -> repository.toggleTaskDone(id, key) },
                    onTogglePartial = { id, key -> repository.toggleTaskPartial(id, key) },
                    onToggleExcused = { id, key -> repository.toggleTaskExcused(id, key) },
                    onResolveOverdueOccurrence = { occ, action ->
                        when (action) {
                            "DONE" -> repository.resolveOverdueOccurrence(occ, "DONE")
                            "DISMISS" -> repository.resolveOverdueOccurrence(occ, "DISMISS")
                            "TODAY" -> repository.resolveOverdueOccurrence(occ, "MOVE", today)
                            "TOMORROW" -> repository.resolveOverdueOccurrence(occ, "MOVE", TripleCalendar.jdnToJalali(todayJdn + 1))
                        }
                    },
                    onBatchResolveOverdue = { list, action ->
                        val target = when (action) {
                            "TODAY" -> today
                            "TOMORROW" -> TripleCalendar.jdnToJalali(todayJdn + 1)
                            else -> null
                        }
                        val mapped = if (target != null) "MOVE" else action
                        list.forEach { occ -> repository.resolveOverdueOccurrence(occ, mapped, target) }
                    },
                    onMoveOverdueOccurrencesCustomDate = { list, picked ->
                        list.forEach { occ -> repository.resolveOverdueOccurrence(occ, "MOVE", picked) }
                    },
                    onSaveProject = { p -> repository.addOrUpdateProject(p, today) },
                    onUpdateProjectProgress = { pid, v -> repository.updateProjectProgress(pid, v) },
                    onDeleteProject = { pid -> repository.deleteProject(pid) },
                    onEditTask = { task ->
                        editingTask = task
                        dialogTargetDate = CalendarDate.fromKey(task.startDateKey) ?: today
                        showTaskDialog = true
                    },
                    onDeleteTask = { id ->
                        val removed = tasks.find { it.id == id }
                        repository.deleteTask(id)
                        if (removed != null) {
                            snackbarScope.launch {
                                val res = snackbarHostState.showSnackbar(
                                    message = "«${removed.title}» حذف شد",
                                    actionLabel = "واگرد",
                                    duration = SnackbarDuration.Short
                                )
                                if (res == SnackbarResult.ActionPerformed) {
                                    repository.addOrUpdateTask(removed)
                                }
                            }
                        }
                    },
                    onOpenSettings = { settingsInitialTab = 0; showSettings = true }
                )
                1 -> CalendarScreen(
                    today = today,
                    selectedDate = selectedCalendarDate,
                    settings = settings,
                    tasks = tasks,
                    labels = labels,
                    notebooks = notebooks,
                    onSelectDate = { selectedCalendarDate = it },
                    onUpdateSettings = { repository.updateSettings(it) },
                    onSaveNotebook = { repository.addOrUpdateNotebook(it) },
                    onDeleteNotebook = { repository.deleteNotebook(it) },
                    onSaveProjectOnDate = { p, date -> repository.addOrUpdateProject(p, date) },
                    onOpenSearch = { showGlobalSearch = true },
                    onToggleDone = { id, key -> repository.toggleTaskDone(id, key) },
                    onTogglePartial = { id, key -> repository.toggleTaskPartial(id, key) },
                    onToggleExcused = { id, key -> repository.toggleTaskExcused(id, key) },
                    onEditTask = { task ->
                        editingTask = task
                        dialogTargetDate = CalendarDate.fromKey(task.startDateKey) ?: selectedCalendarDate
                        showTaskDialog = true
                    },
                    onDeleteTask = { id -> repository.deleteTask(id) },
                    onEditTaskOnlyThisDay = { t, d ->
                        val singleCopy = t.copy(
                            id = java.util.UUID.randomUUID().toString(),
                            startDateKey = d.toKey(),
                            endDateKey = null,
                            repeatType = RepeatType.NONE,
                            repeatDaysOfWeek = emptySet(),
                            statusByDate = emptyMap()
                        )
                        repository.setTaskStatus(t.id, d.toKey(), TaskStatus.DISMISSED)
                        editingTask = singleCopy
                        dialogTargetDate = d
                        showTaskDialog = true
                    },
                    onMarkTaskMissed = { taskId, dk -> repository.setTaskStatus(taskId, dk, TaskStatus.DISMISSED) },
                    onMoveTaskToDate = { t, d, target ->
                        if (t.repeatType == RepeatType.NONE) {
                            repository.moveTaskToDate(t.id, target)
                        } else {
                            repository.setTaskStatus(t.id, d.toKey(), TaskStatus.DISMISSED)
                            repository.addOrUpdateTask(
                                t.copy(
                                    id = java.util.UUID.randomUUID().toString(),
                                    startDateKey = target.toKey(),
                                    endDateKey = null,
                                    repeatType = RepeatType.NONE,
                                    repeatDaysOfWeek = emptySet(),
                                    statusByDate = emptyMap()
                                )
                            )
                        }
                    },
                    onSkipTaskOccurrence = { taskId, dk -> repository.setTaskStatus(taskId, dk, TaskStatus.DISMISSED) }
                )
                2 -> if (lockPrivateSections) {
                    AppLockOverlay(
                        pin = settings.appLockPin,
                        useDeviceCredential = true,
                        title = "بخش خودنگار قفل است",
                        onUnlocked = { isAppUnlocked = true }
                    )
                } else {
                    MoralScreen(
                        today = today,
                        covenants = covenants,
                        covenantLogs = covenantLogs,
                        muraqabahNotes = muraqabahNotes,
                        moralSettings = moralSettings,
                        tasks = tasks,
                        labels = labels,
                        onCreateLabel = { name, color -> repository.addLabel(name, color) },
                        onSaveCovenant = { cov, task -> repository.addOrUpdateCovenant(cov, task) },
                        onToggleArchive = { cid -> repository.toggleCovenantArchive(cid) },
                        onDeleteCovenant = { cid -> repository.deleteCovenant(cid) },
                        onUpdateLog = { log -> repository.updateCovenantLog(log) },
                        onAddMuraqabahNote = { text, cid, nt, showMuh -> repository.addMuraqabahNote(today.toKey(), text, cid, nt, showMuh) },
                        onToggleMuraqabahShowInMuhasabah = { nid -> repository.toggleMuraqabahShowInMuhasabah(nid) },
                        onToggleMuraqabahPin = { nid -> repository.toggleMuraqabahPin(nid) },
                        onDeleteMuraqabahNote = { nid -> repository.deleteMuraqabahNote(nid) },
                        onSaveCovenantReminder = { rem -> repository.addOrUpdateCovenantReminder(rem) },
                        onToggleCovenantReminder = { rid -> repository.toggleCovenantReminder(rid) },
                        onDeleteCovenantReminder = { rid -> repository.deleteCovenantReminder(rid) },
                        onPledgeToday = { repository.pledgeToday(today.toKey()) },
                        onCompleteMuhasabah = { repository.completeMuhasabah(today.toKey()) },
                        onApplyMuaqabah = { cov, logDk, targetDate, target -> repository.applyMuaqabah(cov, logDk, targetDate, target) },
                        onUpdateMoralSettings = { ms, task, forMush -> repository.updateMoralSettings(ms, task, forMush) },
                        appSettings = settings,
                        onUpdateAppSettings = { repository.updateSettings(it) }
                    )
                }
                3 -> StatsScreen(
                    today = today,
                    tasks = tasks,
                    labels = labels,
                    prayers = prayers,
                    manualQaza = manualQaza,
                    moods = moods,
                    deepWorkSessions = deepWorkSessions,
                    covenants = covenants,
                    covenantLogs = covenantLogs,
                    moralSettings = moralSettings,
                    onAdjustManualQaza = { pt, delta -> repository.adjustManualQaza(pt, delta) },
                    computeStreak = { task -> repository.computeRoutineStreak(task, today) }
                )
            }
        }
    }

    if (showTaskDialog) {
        AddEditTaskDialog(
            initialDate = dialogTargetDate,
            existingTask = editingTask,
            labels = labels,
            onCreateLabel = { name, color -> repository.addLabel(name, color) },
            onDismiss = { showTaskDialog = false },
            onSave = { task -> repository.addOrUpdateTask(task); showTaskDialog = false }
        )
    }

    if (showCalendarProjectDialog) {
        AddEditProjectDialog(
            existing = null,
            defaultAddToDaily = true,
            onDismiss = { showCalendarProjectDialog = false },
            onSave = { proj ->
                repository.addOrUpdateProject(proj, selectedCalendarDate)
                showCalendarProjectDialog = false
            }
        )
    }

    missedMuhasabahDate?.let { mDate ->
        val mCovs = covenants.filter { it.isActiveOn(mDate) }
        val nextJdn = TripleCalendar.jalaliToJdn(mDate.year, mDate.month, mDate.day) + 1
        val nextDay = TripleCalendar.jdnToJalali(nextJdn)
        if (mCovs.isNotEmpty()) {
            FocusMuhasabahDialog(
                targetDate = mDate,
                nextDay = nextDay,
                covenants = mCovs,
                covenantLogs = covenantLogs,
                onUpdateLog = { log -> repository.updateCovenantLog(log) },
                onApplyMuaqabah = { cov, target -> repository.applyMuaqabah(cov, mDate.toKey(), TripleCalendar.jdnToJalali(todayJdn + 1), target) },
                onCompleteDay = {
                    repository.completeMuhasabah(mDate.toKey())
                    missedMuhasabahDate = null
                },
                onDismiss = { missedMuhasabahDate = null }
            )
        } else {
            missedMuhasabahDate = null
        }
    }

    if (showDeepWorkDialog) {
        val todayTasks = tasks.filter { it.isDueOn(today) }
        DeepWorkDialog(
            todayTasks = todayTasks,
            onFinishSession = { mins, tTitle ->
                repository.addDeepWorkSession(today.toKey(), mins, tTitle)
                showDeepWorkDialog = false
                Toast.makeText(context, "${TripleCalendar.toPersianDigits(mins)} دقیقه کار عمیق ثبت شد", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showDeepWorkDialog = false }
        )
    }

    if (showSettings) {
        SettingsDialog(
            settings = settings,
            onUpdateSettings = { repository.updateSettings(it) },
            onAddQuote = { repository.addCustomQuote(it) },
            onRemoveQuote = { repository.removeCustomQuote(it) },
            onExportBackup = {
                exportBackupLauncher.launch("rooznegar_backup_${today.toKey()}.json")
            },
            onImportBackup = {
                importBackupLauncher.launch(arrayOf("application/json", "*/*"))
            },
            onStartTour = { showOnboardingTour = true },
            onOpenPrayerSettings = { showPrayerSettings = true },
            onTestNotification = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    val ok = NotificationScheduler.sendTestNotification(context)
                    val msg = if (ok) "اعلان امتحانی ارسال شد" else "لطفاً مجوز اعلان را در تنظیمات گوشی فعال کنید"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            initialTab = settingsInitialTab,
            onDismiss = { showSettings = false }
        )
    }

    if (showGlobalSearch) {
        GlobalSearchDialog(
            today = today,
            hijriOffsetDays = settings.hijriOffsetDays,
            tasks = tasks,
            labels = labels,
            notebooks = notebooks,
            projects = projects,
            covenants = covenants,
            muraqabahNotes = muraqabahNotes,
            onSelectTask = { task ->
                editingTask = task
                dialogTargetDate = CalendarDate.fromKey(task.startDateKey) ?: today
                showTaskDialog = true
            },
            onJumpToDate = { d ->
                selectedCalendarDate = d
                currentTab = 1
            },
            onOpenKhodNegar = { currentTab = 2 },
            onOpenSettingsTab = { tab -> settingsInitialTab = tab; showSettings = true },
            onDismiss = { showGlobalSearch = false }
        )
    }

    if (showOnboardingTour) {
        OnboardingTourDialog(
            onSwitchTab = { tab -> currentTab = tab },
            onFinish = {
                repository.markOnboardingSeen()
                showOnboardingTour = false
            }
        )
    }

    if (showGlobalNotebooks) {
        if (lockPrivateSections) {
            AppLockOverlay(
                pin = settings.appLockPin,
                useDeviceCredential = true,
                title = "یادداشت‌ها قفل هستند",
                onUnlocked = { isAppUnlocked = true }
            )
        } else {
            NotebooksDialog(
                notebooks = notebooks,
                onSaveNotebook = { repository.addOrUpdateNotebook(it) },
                onDeleteNotebook = { repository.deleteNotebook(it) },
                onDismiss = { showGlobalNotebooks = false }
            )
        }
    }

    if (showPrayerSettings) {
        PrayerSettingsDialog(
            settings = settings,
            onUpdateSettings = {
                repository.updateSettings(it)
                RoozNegarWidgetProvider.refreshAll(context)
            },
            onDismiss = { showPrayerSettings = false }
        )
    }

    if (showFirstLaunch) {
        FirstLaunchOnboardingDialog(
            settings = settings,
            onComplete = { updated ->
                repository.updateSettings(updated.copy(hasSeenOnboarding = true))
                showFirstLaunch = false
            }
        )
    }


    sleepPendingCovenant?.let { draftCov ->
        AddEditCovenantDialog(
            showAddToDailyTasksOption = false,
            initialDate = today,
            existing = draftCov,
            existingLinkedTask = null,
            labels = labels,
            onCreateLabel = { name, color -> repository.addLabel(name, color) },
            onDismiss = { sleepPendingCovenant = null },
            onSave = { cov, linkedTask ->
                var finalCov = cov
                if (linkedTask != null) {
                    repository.addOrUpdateTask(linkedTask)
                    finalCov = cov.copy(linkedTaskId = linkedTask.id)
                }
                repository.addOrUpdateCovenant(finalCov)
                sleepPendingCovenant = null
            }
        )
    }


    val currentAppVersionCode = remember(context) {
        try {
            val pi = context.packageManager.getPackageInfo(context.packageName, 0)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) pi.longVersionCode.toInt()
            else @Suppress("DEPRECATION") pi.versionCode
        } catch (_: Exception) { 1 }
    }
    val currentAppVersionName = remember(context) {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "12.0"
        } catch (_: Exception) { "12.0" }
    }
    if (settings.hasSeenOnboarding && settings.lastSeenVersionCode < currentAppVersionCode) {
        WhatsNewDialog(
            versionName = currentAppVersionName,
            onDismiss = {
                repository.updateSettings(settings.copy(lastSeenVersionCode = currentAppVersionCode))
            }
        )
    }

    if (showSleepDialog) {
        val city = PrayerTimesCalculator.cityById(settings.prayerCityId)
        val pt = PrayerTimesCalculator.calculate(today, city)
        val todayKeyStr = today.toKey()
        val linkedTodayTitles = tasks.map { it.title.trim() }.toSet()
        val linkedCovTitles = covenants.map { it.title.trim() }.toSet()
        SleepRoutineDialog(
            sleepSettings = settings.sleepSettings,
            prayerTimes = pt,
            todayKey = todayKeyStr,
            initialTab = sleepInitialTab,
            linkedTodayTitles = linkedTodayTitles,
            linkedCovenantTitles = linkedCovTitles,
            onUpdateSleep = { updatedSleep ->
                repository.updateSettings(settings.copy(sleepSettings = updatedSleep))
            },
            onAddDeedToToday = { title ->
                val clean = title.trim()
                if (tasks.none { it.title.trim() == clean }) {
                    editingTask = TaskItem(
                        title = clean,
                        startDateKey = todayKeyStr,
                        repeatType = RepeatType.DAILY
                    )
                    dialogTargetDate = today
                    showTaskDialog = true
                }
            },
            onRemoveDeedFromToday = { title ->
                val clean = title.trim()
                tasks.filter { it.title.trim() == clean }.forEach { repository.deleteTask(it.id) }
            },
            onAddDeedAsCovenant = { title ->
                val clean = title.trim()
                if (covenants.none { it.title.trim() == clean }) {
                    sleepPendingCovenant = CovenantItem(
                        title = clean,
                        type = CovenantType.YES_NO,
                        periodType = CovenantPeriodType.ONGOING
                    )
                }
            },
            onRemoveDeedFromCovenant = { title ->
                val clean = title.trim()
                covenants.filter { it.title.trim() == clean }.forEach { repository.deleteCovenant(it.id) }
            },
            onToggleDeedSynced = { title, isDone ->
                val clean = title.trim()
                val status = if (isDone) TaskStatus.DONE else TaskStatus.NONE
                tasks.filter { it.title.trim() == clean }.forEach { t ->
                    repository.setTaskStatus(t.id, todayKeyStr, status)
                }
                covenants.filter { it.title.trim() == clean }.forEach { c ->
                    val curLog = covenantLogs["${c.id}__${todayKeyStr}"]
                        ?: com.rooznegar.app.model.CovenantDailyLog(covenantId = c.id, dateKey = todayKeyStr)
                    repository.updateCovenantLog(curLog.copy(done = isDone))
                }
            },
            onOpenMuhasabah = {
                showSleepDialog = false
                currentTab = 2
            },
            onDismiss = { showSleepDialog = false }
        )
    }

}
