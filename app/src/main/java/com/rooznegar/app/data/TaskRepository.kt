package com.rooznegar.app.data

import android.content.Context
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.*
import com.rooznegar.app.notifications.NotificationScheduler
import com.rooznegar.app.notifications.TickFeedback
import com.rooznegar.app.widget.RoozNegarWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.ceil

class TaskRepository(private val context: Context) {

    private val dataFile = File(context.filesDir, "rooznegar_data.json")
    private val saveExecutor = java.util.concurrent.Executors.newSingleThreadExecutor()

    private val defaultLabels = listOf(
        TaskLabel("lbl_learning", "یادگیری", 0xFF2563EB),
        TaskLabel("lbl_health", "سلامت", 0xFF16A34A),
        TaskLabel("lbl_family", "خانواده", 0xFFDB2777),
        TaskLabel("lbl_work", "کار", 0xFFD97706),
        TaskLabel("lbl_personal", "شخصی", 0xFF7C3AED)
    )

    val builtInQuotes = listOf(
        "هر روز یک قدم کوچک، تو را به هدف‌های بزرگ می‌رساند.",
        "انضباط یعنی انجام کار درست، حتی وقتی حوصله نداری.",
        "امروز بهترین فرصت برای ساختن فردایی است که می‌خواهی.",
        "پیشرفت آهسته هم پیشرفت است؛ ادامه بده!",
        "کارهای کوچکِ منظم، نتایج بزرگ می‌سازند.",
        "تمرکز امروزت، آرامش فردایت را می‌سازد."
    )

    private val _tasks = MutableStateFlow<List<TaskItem>>(emptyList())
    val tasks: StateFlow<List<TaskItem>> = _tasks.asStateFlow()

    private val _labels = MutableStateFlow<List<TaskLabel>>(defaultLabels)
    val labels: StateFlow<List<TaskLabel>> = _labels.asStateFlow()

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _prayers = MutableStateFlow<Map<String, Map<PrayerType, PrayerEntry>>>(emptyMap())
    val prayers: StateFlow<Map<String, Map<PrayerType, PrayerEntry>>> = _prayers.asStateFlow()

    private val _manualQaza = MutableStateFlow<Map<PrayerType, Int>>(emptyMap())
    val manualQaza: StateFlow<Map<PrayerType, Int>> = _manualQaza.asStateFlow()

    private val _moods = MutableStateFlow<Map<String, MoodLevel>>(emptyMap())
    val moods: StateFlow<Map<String, MoodLevel>> = _moods.asStateFlow()

    private val _notebooks = MutableStateFlow<List<NotebookEntry>>(emptyList())
    val notebooks: StateFlow<List<NotebookEntry>> = _notebooks.asStateFlow()

    private val _projects = MutableStateFlow<List<ProjectItem>>(emptyList())
    val projects: StateFlow<List<ProjectItem>> = _projects.asStateFlow()

    private val _covenants = MutableStateFlow<List<CovenantItem>>(emptyList())
    val covenants: StateFlow<List<CovenantItem>> = _covenants.asStateFlow()

    private val _covenantLogs = MutableStateFlow<Map<String, CovenantDailyLog>>(emptyMap())
    val covenantLogs: StateFlow<Map<String, CovenantDailyLog>> = _covenantLogs.asStateFlow()

    private val _muraqabahNotes = MutableStateFlow<List<MuraqabahNote>>(emptyList())
    val muraqabahNotes: StateFlow<List<MuraqabahNote>> = _muraqabahNotes.asStateFlow()

    private val _moralSettings = MutableStateFlow(MoralModuleSettings())
    val moralSettings: StateFlow<MoralModuleSettings> = _moralSettings.asStateFlow()

    private val _deepWorkSessions = MutableStateFlow<List<DeepWorkSession>>(emptyList())
    val deepWorkSessions: StateFlow<List<DeepWorkSession>> = _deepWorkSessions.asStateFlow()

    init {
        load()
        syncUiPrefs(_settings.value)
    }

    private fun syncUiPrefs(s: AppSettings) {
        context.getSharedPreferences(TickFeedback.PREFS_UI, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(TickFeedback.KEY_TICK_SOUND, s.tickSoundEnabled)
            .apply()
    }

    fun loadSpiritualPackQuotes(): List<String> {
        return try {
            val txt = context.assets.open("spiritual_quotes.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(txt)
            List(arr.length()) { i -> arr.getString(i) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun allPersonalQuotes(): List<String> {
        val s = _settings.value
        return if (s.motivationalOnlyCustom && s.customQuotes.isNotEmpty()) {
            s.customQuotes
        } else {
            (s.customQuotes + builtInQuotes).distinct()
        }
    }

    fun nextPersonalQuote(): String {
        val list = allPersonalQuotes()
        if (list.isEmpty()) return "امروز روز توست!"
        val s = _settings.value
        return if (s.motivationalSequential) {
            val idx = s.motivationalCursor % list.size
            val q = list[idx]
            _settings.value = s.copy(motivationalCursor = (idx + 1) % list.size)
            save()
            q
        } else {
            list.random()
        }
    }

    fun addOrUpdateTask(task: TaskItem) {
        val current = _tasks.value.toMutableList()
        val idx = current.indexOfFirst { it.id == task.id }
        if (idx >= 0) current[idx] = task else current.add(0, task)
        _tasks.value = current
        save()
        NotificationScheduler.rescheduleAll(context, current, _settings.value, _moralSettings.value)
        RoozNegarWidgetProvider.refreshAll(context)
    }

    fun moveTaskToDate(taskId: String, newDate: CalendarDate) {
        val current = _tasks.value.map { t ->
            if (t.id == taskId) t.copy(startDateKey = newDate.toKey()) else t
        }
        _tasks.value = current
        save()
        NotificationScheduler.rescheduleAll(context, current, _settings.value, _moralSettings.value)
        RoozNegarWidgetProvider.refreshAll(context)
    }

    fun deleteTask(taskId: String) {
        _tasks.value = _tasks.value.filterNot { it.id == taskId }
        save()
        NotificationScheduler.cancelTaskAlarm(context, taskId)
        RoozNegarWidgetProvider.refreshAll(context)
    }

    fun setTaskStatus(taskId: String, dateKey: String, status: TaskStatus) {
        var linkedProjId: String? = null
        var wasDone = false
        val current = _tasks.value.map { task ->
            if (task.id == taskId) {
                wasDone = task.statusOn(dateKey) == TaskStatus.DONE
                linkedProjId = task.linkedProjectId
                val updated = task.statusByDate.toMutableMap()
                if (status == TaskStatus.NONE) updated.remove(dateKey) else updated[dateKey] = status
                task.copy(statusByDate = updated)
            } else task
        }
        _tasks.value = current

        val targetProj = linkedProjId?.let { pid -> _projects.value.find { it.id == pid } }
            ?: _tasks.value.find { it.id == taskId }?.let { t ->
                _projects.value.find { p -> p.isActive && t.title.contains(p.title) }
            }
        if (status == TaskStatus.DONE && !wasDone) {
            TickFeedback.play(context)
            targetProj?.let { proj ->
                val step = proj.dailyQuota.coerceAtLeast(1)
                val nextVal = (proj.currentProgress + step).coerceAtMost(proj.totalTarget)
                updateProjectProgressInternal(proj.id, nextVal)
            }
        } else if (wasDone && status != TaskStatus.DONE) {
            targetProj?.let { proj ->
                val step = proj.dailyQuota.coerceAtLeast(1)
                val nextVal = (proj.currentProgress - step).coerceAtLeast(0)
                updateProjectProgressInternal(proj.id, nextVal)
            }
        }

        save()
        RoozNegarWidgetProvider.refreshAll(context)
    }

    fun toggleTaskDone(taskId: String, dateKey: String) {
        val task = _tasks.value.find { it.id == taskId } ?: return
        val next = if (task.statusOn(dateKey) == TaskStatus.DONE) TaskStatus.NONE else TaskStatus.DONE
        setTaskStatus(taskId, dateKey, next)
    }

    fun toggleTaskPartial(taskId: String, dateKey: String) {
        val task = _tasks.value.find { it.id == taskId } ?: return
        val next = if (task.statusOn(dateKey) == TaskStatus.PARTIAL) TaskStatus.NONE else TaskStatus.PARTIAL
        setTaskStatus(taskId, dateKey, next)
    }

    fun toggleTaskExcused(taskId: String, dateKey: String) {
        val task = _tasks.value.find { it.id == taskId } ?: return
        val next = if (task.statusOn(dateKey) == TaskStatus.EXCUSED) TaskStatus.NONE else TaskStatus.EXCUSED
        setTaskStatus(taskId, dateKey, next)
    }

    fun markOnboardingSeen() {
        if (!_settings.value.hasSeenOnboarding) {
            _settings.value = _settings.value.copy(hasSeenOnboarding = true)
            save()
        }
    }

    fun updatePrayer(dateKey: String, type: PrayerType, entry: PrayerEntry) {
        val all = _prayers.value.toMutableMap()
        val dayMap = (all[dateKey] ?: emptyMap()).toMutableMap()
        val prevStatus = dayMap[type]?.status ?: PrayerStatus.NONE
        dayMap[type] = entry
        all[dateKey] = dayMap
        _prayers.value = all

        // Keep Qaza statistics automatically in sync with daily five-prayer status
        if (prevStatus != PrayerStatus.QAZA && entry.status == PrayerStatus.QAZA) {
            val qMap = _manualQaza.value.toMutableMap()
            qMap[type] = (qMap[type] ?: 0) + 1
            _manualQaza.value = qMap
        } else if (prevStatus == PrayerStatus.QAZA && entry.status != PrayerStatus.QAZA) {
            val qMap = _manualQaza.value.toMutableMap()
            qMap[type] = ((qMap[type] ?: 0) - 1).coerceAtLeast(0)
            _manualQaza.value = qMap
        }

        if (entry.status == PrayerStatus.PERFORMED) TickFeedback.play(context)
        save()
    }

    fun adjustManualQaza(type: PrayerType, delta: Int) {
        val current = _manualQaza.value.toMutableMap()
        current[type] = ((current[type] ?: 0) + delta).coerceAtLeast(0)
        _manualQaza.value = current
        save()
    }

    fun setMood(dateKey: String, mood: MoodLevel) {
        val m = _moods.value.toMutableMap()
        m[dateKey] = mood
        _moods.value = m
        save()
    }

    fun addOrUpdateNotebook(entry: NotebookEntry) {
        val list = _notebooks.value.toMutableList()
        val idx = list.indexOfFirst { it.id == entry.id }
        val updated = entry.copy(updatedAt = System.currentTimeMillis())
        if (idx >= 0) list[idx] = updated else list.add(0, updated)
        _notebooks.value = list
        save()
    }

    fun deleteNotebook(id: String) {
        _notebooks.value = _notebooks.value.filterNot { it.id == id }
        save()
    }

    fun batchDeleteNotebooks(ids: Set<String>) {
        if (ids.isEmpty()) return
        _notebooks.value = _notebooks.value.filterNot { it.id in ids }
        save()
    }

    fun batchPinNotebooks(ids: Set<String>, pinned: Boolean) {
        if (ids.isEmpty()) return
        _notebooks.value = _notebooks.value.map {
            if (it.id in ids) it.copy(isPinned = pinned) else it
        }
        save()
    }

    fun batchArchiveNotebooks(ids: Set<String>, archived: Boolean) {
        if (ids.isEmpty()) return
        _notebooks.value = _notebooks.value.map {
            if (it.id in ids) it.copy(isArchived = archived) else it
        }
        save()
    }

    fun batchTagNotebooks(ids: Set<String>, tag: String) {
        if (ids.isEmpty()) return
        val clean = tag.trim()
        _notebooks.value = _notebooks.value.map {
            if (it.id in ids) it.copy(tag = clean) else it
        }
        save()
    }

    private fun computeProjectTaskEndDateKey(project: ProjectItem, task: TaskItem, anchorDate: CalendarDate): String {
        val anchorKey = anchorDate.toKey()
        val anchorJdn = TripleCalendar.jalaliToJdn(anchorDate.year, anchorDate.month, anchorDate.day)
        val remaining = (project.totalTarget - project.currentProgress).coerceAtLeast(0)
        val isDoneAnchor = task.statusOn(anchorKey) == TaskStatus.DONE
        if (remaining <= 0 || project.dailyQuota <= 0) {
            return if (isDoneAnchor) anchorKey else TripleCalendar.jdnToJalali(anchorJdn - 1).toKey()
        }

        val sessionsNeeded = ceil(remaining.toDouble() / project.dailyQuota.toDouble()).toInt().coerceAtLeast(1)
        val activeDays = project.dailyDaysOfWeek
        if (activeDays.isEmpty()) {
            val offset = if (isDoneAnchor) sessionsNeeded else (sessionsNeeded - 1)
            return TripleCalendar.jdnToJalali(anchorJdn + offset).toKey()
        }

        var count = 0
        var offset = if (isDoneAnchor) 1 else 0
        var lastMatchJdn = anchorJdn
        var guard = 0
        while (count < sessionsNeeded && guard < 1500) {
            val d = TripleCalendar.jdnToJalali(anchorJdn + offset)
            val dow = TripleCalendar.getTripleInfo(d).dayOfWeekIndex
            if (activeDays.contains(dow)) {
                count++
                lastMatchJdn = anchorJdn + offset
            }
            offset++
            guard++
        }
        return TripleCalendar.jdnToJalali(lastMatchJdn).toKey()
    }

    fun addOrUpdateProject(project: ProjectItem, anchorDate: CalendarDate) {
        val list = _projects.value.toMutableList()
        val idx = list.indexOfFirst { it.id == project.id }
        if (idx >= 0) list[idx] = project else list.add(0, project)
        _projects.value = list

        val existingTask = _tasks.value.find { it.linkedProjectId == project.id }
        if (project.isActive && project.addToDailyTasks) {
            val taskTitle = "${project.title} (${TripleCalendar.toPersianDigits(project.dailyQuota)} ${project.unit.labelFa})"
            val repType = if (project.dailyDaysOfWeek.isEmpty()) RepeatType.DAILY else RepeatType.WEEKLY
            val baseTask = (existingTask ?: TaskItem(
                title = taskTitle,
                startDateKey = anchorDate.toKey(),
                repeatType = repType,
                repeatDaysOfWeek = project.dailyDaysOfWeek,
                linkedProjectId = project.id
            )).copy(
                title = taskTitle,
                repeatType = repType,
                repeatDaysOfWeek = project.dailyDaysOfWeek,
                linkedProjectId = project.id
            )
            val effectiveAnchor = CalendarDate.fromKey(baseTask.startDateKey) ?: anchorDate
            val endKey = computeProjectTaskEndDateKey(project, baseTask, effectiveAnchor)
            val task = baseTask.copy(endDateKey = endKey)
            val tList = _tasks.value.toMutableList()
            val tIdx = tList.indexOfFirst { it.id == task.id }
            if (tIdx >= 0) tList[tIdx] = task else tList.add(0, task)
            _tasks.value = tList
        } else if (existingTask != null) {
            _tasks.value = _tasks.value.filterNot { it.id == existingTask.id }
        }
        save()
        RoozNegarWidgetProvider.refreshAll(context)
    }

    fun toggleProjectActive(projectId: String, anchorDate: CalendarDate = TripleCalendar.todayJalali()) {
        val proj = _projects.value.find { it.id == projectId } ?: return
        addOrUpdateProject(proj.copy(isActive = !proj.isActive), anchorDate)
    }

    fun addDeepWorkSession(dateKey: String, minutes: Int, taskTitle: String = "") {
        if (minutes <= 0) return
        val session = DeepWorkSession(dateKey = dateKey, minutes = minutes, taskTitle = taskTitle.trim())
        _deepWorkSessions.value = listOf(session) + _deepWorkSessions.value
        save()
    }

    private fun updateProjectProgressInternal(projectId: String, newValue: Int) {
        var updatedProj: ProjectItem? = null
        _projects.value = _projects.value.map { p ->
            if (p.id == projectId) {
                val np = p.copy(currentProgress = newValue.coerceIn(0, p.totalTarget))
                updatedProj = np
                np
            } else p
        }
        val proj = updatedProj ?: return
        val today = TripleCalendar.todayJalali()
        _tasks.value = _tasks.value.map { t ->
            if (t.linkedProjectId == projectId) {
                t.copy(endDateKey = computeProjectTaskEndDateKey(proj, t, today))
            } else t
        }
    }

    fun updateProjectProgress(projectId: String, newValue: Int) {
        updateProjectProgressInternal(projectId, newValue)
        save()
        RoozNegarWidgetProvider.refreshAll(context)
    }

    fun deleteProject(projectId: String) {
        _projects.value = _projects.value.filterNot { it.id == projectId }
        _tasks.value = _tasks.value.filterNot { it.linkedProjectId == projectId }
        save()
        RoozNegarWidgetProvider.refreshAll(context)
    }

    fun deleteLabel(labelId: String) {
        _labels.value = _labels.value.filterNot { it.id == labelId }
        _tasks.value = _tasks.value.map { if (it.labelId == labelId) it.copy(labelId = null) else it }
        save()
    }

    fun addLabel(name: String, colorHex: Long): TaskLabel {
        val newLabel = TaskLabel(name = name.trim(), colorHex = colorHex)
        _labels.value = _labels.value + newLabel
        save()
        return newLabel
    }

    fun updateSettings(newSettings: AppSettings) {
        val prev = _settings.value
        _settings.value = newSettings
        syncUiPrefs(newSettings)
        save()
        val alarmsChanged = prev.taskNotificationsEnabled != newSettings.taskNotificationsEnabled ||
            prev.motivationalEnabled != newSettings.motivationalEnabled ||
            prev.motivationalTimes != newSettings.motivationalTimes ||
            prev.spiritualPackEnabled != newSettings.spiritualPackEnabled ||
            prev.spiritualTimes != newSettings.spiritualTimes ||
            prev.spiritualDailyCount != newSettings.spiritualDailyCount ||
            prev.prayerCityId != newSettings.prayerCityId ||
            prev.prayerNotifEnabled != newSettings.prayerNotifEnabled ||
            prev.prayerNotifOffsetMinutes != newSettings.prayerNotifOffsetMinutes ||
            prev.prayerNotifSlots != newSettings.prayerNotifSlots ||
            prev.dailyReviewNotifEnabled != newSettings.dailyReviewNotifEnabled ||
            prev.dailyReviewNotifHour != newSettings.dailyReviewNotifHour ||
            prev.dailyReviewNotifMinute != newSettings.dailyReviewNotifMinute ||
            prev.sleepSettings != newSettings.sleepSettings
        if (alarmsChanged) {
            NotificationScheduler.rescheduleAll(context, _tasks.value, newSettings, _moralSettings.value)
        }
    }

    fun addCustomQuote(quote: String) {
        val clean = quote.trim()
        if (clean.isEmpty()) return
        val s = _settings.value
        updateSettings(s.copy(customQuotes = listOf(clean) + s.customQuotes))
    }

    fun removeCustomQuote(quote: String) {
        val s = _settings.value
        updateSettings(s.copy(customQuotes = s.customQuotes.filterNot { it == quote }))
    }

    fun toggleCloseDay(dateKey: String) {
        val cur = _settings.value
        val next = if (dateKey in cur.closedDates) cur.closedDates - dateKey else cur.closedDates + dateKey
        _settings.value = cur.copy(closedDates = next)
        save()
    }

    fun overdueOccurrences(today: CalendarDate, lookbackDays: Int = 14): List<OverdueOccurrence> {
        val todayJdn = TripleCalendar.jalaliToJdn(today.year, today.month, today.day)
        val todayClosed = today.toKey() in _settings.value.closedDates
        val startOffset = if (todayClosed) 0 else 1
        val result = mutableListOf<OverdueOccurrence>()
        _tasks.value.forEach { t ->
            if (t.repeatType == RepeatType.NONE) {
                val sd = CalendarDate.fromKey(t.startDateKey)
                if (sd != null) {
                    val sJdn = TripleCalendar.jalaliToJdn(sd.year, sd.month, sd.day)
                    val isOverdueDate = sJdn < todayJdn || (todayClosed && sJdn == todayJdn)
                    if (isOverdueDate && t.statusOn(t.startDateKey) == TaskStatus.NONE) {
                        result.add(OverdueOccurrence(t, sd))
                    }
                }
            } else {
                for (offset in startOffset..lookbackDays) {
                    val d = TripleCalendar.jdnToJalali(todayJdn - offset)
                    val dk = d.toKey()
                    if (t.isDueOn(d) && t.statusOn(dk) == TaskStatus.NONE) {
                        result.add(OverdueOccurrence(t, d))
                    }
                }
            }
        }
        return result.sortedByDescending { TripleCalendar.jalaliToJdn(it.date.year, it.date.month, it.date.day) }
    }

    fun resolveOverdueOccurrence(occ: OverdueOccurrence, action: String, targetDate: CalendarDate? = null) {
        val dk = occ.date.toKey()
        when (action) {
            "DONE" -> setTaskStatus(occ.task.id, dk, TaskStatus.DONE)
            "DISMISS" -> setTaskStatus(occ.task.id, dk, TaskStatus.DISMISSED)
            "MOVE" -> if (targetDate != null) {
                if (occ.task.repeatType == RepeatType.NONE) {
                    moveTaskToDate(occ.task.id, targetDate)
                } else {
                    setTaskStatus(occ.task.id, dk, TaskStatus.DISMISSED)
                    addOrUpdateTask(
                        occ.task.copy(
                            id = java.util.UUID.randomUUID().toString(),
                            startDateKey = targetDate.toKey(),
                            endDateKey = null,
                            repeatType = RepeatType.NONE,
                            repeatDaysOfWeek = emptySet(),
                            statusByDate = emptyMap()
                        )
                    )
                }
            }
        }
    }

    fun exportBackupJson(): String {
        save()
        return if (dataFile.exists()) dataFile.readText(Charsets.UTF_8) else "{}"
    }

    fun importBackupJson(jsonText: String): Boolean {
        return try {
            val obj = JSONObject(jsonText)
            if (!obj.has("tasks") && !obj.has("settings") && !obj.has("covenants")) return false
            dataFile.writeText(obj.toString(), Charsets.UTF_8)
            load()
            syncUiPrefs(_settings.value)
            NotificationScheduler.rescheduleAll(context, _tasks.value, _settings.value, _moralSettings.value)
            RoozNegarWidgetProvider.refreshAll(context)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun logKey(covenantId: String, dateKey: String) = "${covenantId}__${dateKey}"

    fun getCovenantLog(covenantId: String, dateKey: String): CovenantDailyLog =
        _covenantLogs.value[logKey(covenantId, dateKey)] ?: CovenantDailyLog(covenantId = covenantId, dateKey = dateKey)

    fun updateMoralSettings(
        newSettings: MoralModuleSettings,
        sectionTaskTemplate: TaskItem? = null,
        forMusharatah: Boolean? = null
    ) {
        var updated = newSettings
        if (forMusharatah != null) {
            if (forMusharatah) {
                if (updated.musharatahInDailyTasks && sectionTaskTemplate != null) {
                    val taskId = updated.musharatahTaskId ?: sectionTaskTemplate.id
                    val t = sectionTaskTemplate.copy(id = taskId)
                    addOrUpdateTask(t)
                    updated = updated.copy(musharatahTaskId = taskId)
                } else if (!updated.musharatahInDailyTasks && updated.musharatahTaskId != null) {
                    deleteTask(updated.musharatahTaskId!!)
                    updated = updated.copy(musharatahTaskId = null)
                }
            } else {
                if (updated.muhasabahInDailyTasks && sectionTaskTemplate != null) {
                    val taskId = updated.muhasabahTaskId ?: sectionTaskTemplate.id
                    val t = sectionTaskTemplate.copy(id = taskId)
                    addOrUpdateTask(t)
                    updated = updated.copy(muhasabahTaskId = taskId)
                } else if (!updated.muhasabahInDailyTasks && updated.muhasabahTaskId != null) {
                    deleteTask(updated.muhasabahTaskId!!)
                    updated = updated.copy(muhasabahTaskId = null)
                }
            }
        }
        _moralSettings.value = updated
        save()
        NotificationScheduler.rescheduleAll(context, _tasks.value, _settings.value, _moralSettings.value)
    }

    fun addOrUpdateCovenant(covenant: CovenantItem, linkedTaskTemplate: TaskItem? = null) {
        var finalCov = covenant
        if (finalCov.addToDailyTasks && linkedTaskTemplate != null) {
            val tid = finalCov.linkedTaskId ?: linkedTaskTemplate.id
            addOrUpdateTask(linkedTaskTemplate.copy(id = tid))
            finalCov = finalCov.copy(linkedTaskId = tid)
        } else if (!finalCov.addToDailyTasks && finalCov.linkedTaskId != null) {
            deleteTask(finalCov.linkedTaskId!!)
            finalCov = finalCov.copy(linkedTaskId = null)
        }
        val list = _covenants.value.toMutableList()
        val idx = list.indexOfFirst { it.id == finalCov.id }
        if (idx >= 0) list[idx] = finalCov else list.add(0, finalCov)
        _covenants.value = list
        save()
    }

    fun toggleCovenantArchive(covenantId: String) {
        _covenants.value = _covenants.value.map {
            if (it.id == covenantId) it.copy(isArchived = !it.isArchived) else it
        }
        save()
    }

    fun deleteCovenant(covenantId: String) {
        val target = _covenants.value.find { it.id == covenantId }
        if (target?.linkedTaskId != null) {
            deleteTask(target.linkedTaskId)
        }
        _covenants.value = _covenants.value.filterNot { it.id == covenantId }
        save()
    }

    fun updateCovenantLog(log: CovenantDailyLog) {
        val map = _covenantLogs.value.toMutableMap()
        map[logKey(log.covenantId, log.dateKey)] = log
        _covenantLogs.value = map
        save()
    }

    fun addMuraqabahNote(
        dateKey: String,
        text: String,
        covenantId: String? = null,
        noteType: MuraqabahNoteType = MuraqabahNoteType.REFLECTION,
        showInMuhasabah: Boolean = (noteType == MuraqabahNoteType.TRIGGER),
        isPinned: Boolean = false
    ) {
        val clean = text.trim()
        if (clean.isBlank()) return
        val cal = java.util.Calendar.getInstance()
        val timeText = "%02d:%02d".format(cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
        _muraqabahNotes.value = listOf(
            MuraqabahNote(
                dateKey = dateKey,
                timeText = timeText,
                text = clean,
                covenantId = covenantId,
                noteType = noteType,
                showInMuhasabah = showInMuhasabah,
                isPinned = isPinned,
                createdAt = System.currentTimeMillis()
            )
        ) + _muraqabahNotes.value
        save()
    }

    fun toggleMuraqabahShowInMuhasabah(noteId: String) {
        _muraqabahNotes.value = _muraqabahNotes.value.map {
            if (it.id == noteId) it.copy(showInMuhasabah = !it.showInMuhasabah) else it
        }
        save()
    }

    fun toggleMuraqabahPin(noteId: String) {
        _muraqabahNotes.value = _muraqabahNotes.value.map {
            if (it.id == noteId) it.copy(isPinned = !it.isPinned) else it
        }
        save()
    }

    fun deleteMuraqabahNote(noteId: String) {
        _muraqabahNotes.value = _muraqabahNotes.value.filterNot { it.id == noteId }
        save()
    }

    fun addOrUpdateCovenantReminder(reminder: CovenantReminder) {
        val list = _moralSettings.value.covenantReminders.toMutableList()
        val idx = list.indexOfFirst { it.id == reminder.id }
        if (idx >= 0) list[idx] = reminder else list.add(0, reminder)
        _moralSettings.value = _moralSettings.value.copy(covenantReminders = list)
        save()
        NotificationScheduler.rescheduleAll(context, _tasks.value, _settings.value, _moralSettings.value)
    }

    fun toggleCovenantReminder(reminderId: String) {
        val list = _moralSettings.value.covenantReminders.map {
            if (it.id == reminderId) it.copy(enabled = !it.enabled) else it
        }
        _moralSettings.value = _moralSettings.value.copy(covenantReminders = list)
        save()
        NotificationScheduler.rescheduleAll(context, _tasks.value, _settings.value, _moralSettings.value)
    }

    fun deleteCovenantReminder(reminderId: String) {
        val list = _moralSettings.value.covenantReminders.filterNot { it.id == reminderId }
        _moralSettings.value = _moralSettings.value.copy(covenantReminders = list)
        save()
        NotificationScheduler.rescheduleAll(context, _tasks.value, _settings.value, _moralSettings.value)
    }

    fun recordBackupTimestamp() {
        _settings.value = _settings.value.copy(lastBackupAt = System.currentTimeMillis())
        save()
    }

    fun pledgeToday(dateKey: String) {
        val cur = _moralSettings.value
        _moralSettings.value = cur.copy(pledgedDates = cur.pledgedDates + dateKey)
        save()
    }

    fun completeMuhasabah(dateKey: String) {
        val cur = _moralSettings.value
        _moralSettings.value = cur.copy(muhasabahCompletedDates = cur.muhasabahCompletedDates + dateKey)
        save()
    }

    fun applyMuaqabah(
        covenant: CovenantItem,
        logDateKey: String,
        targetDate: CalendarDate,
        target: MuaqabahTarget
    ) {
        val titleText = covenant.muaqabahTitle.trim().ifBlank { "جبران: ${covenant.title}" }
        if (target == MuaqabahTarget.TOMORROW_DAILY || target == MuaqabahTarget.BOTH) {
            addOrUpdateTask(
                TaskItem(
                    title = if (titleText.startsWith("جبران")) titleText else "جبران: $titleText",
                    note = "معاتبه مربوط به «${covenant.title}»",
                    priority = TaskPriority.HIGH,
                    startDateKey = targetDate.toKey(),
                    repeatType = RepeatType.NONE,
                    isMuaqabah = true
                )
            )
        }
        if (target == MuaqabahTarget.TOMORROW_MUHASABAH || target == MuaqabahTarget.BOTH) {
            addOrUpdateCovenant(
                CovenantItem(
                    title = if (titleText.startsWith("جبران")) titleText else "جبران: $titleText",
                    description = "معاتبه مربوط به «${covenant.title}»",
                    type = CovenantType.YES_NO,
                    minThreshold = 1,
                    periodType = CovenantPeriodType.CUSTOM,
                    durationDays = 1,
                    startDateKey = targetDate.toKey(),
                    isPinned = true,
                    isMuaqabahCompensation = true
                )
            )
        }
        val existing = getCovenantLog(covenant.id, logDateKey)
        updateCovenantLog(existing.copy(muaqabahApplied = true))
    }

    fun missedMuhasabahDates(today: CalendarDate, lookbackDays: Int = 7): List<CalendarDate> {
        val covs = _covenants.value.filter { !it.isArchived }
        if (covs.isEmpty()) return emptyList()
        val todayJdn = TripleCalendar.jalaliToJdn(today.year, today.month, today.day)
        val completed = _moralSettings.value.muhasabahCompletedDates
        val result = mutableListOf<CalendarDate>()
        for (offset in 1..lookbackDays) {
            val d = TripleCalendar.jdnToJalali(todayJdn - offset)
            val key = d.toKey()
            if (key !in completed && covs.any { it.isActiveOn(d) }) {
                result.add(d)
            }
        }
        return result
    }

    fun computeRoutineStreak(task: TaskItem, today: CalendarDate): Int {
        if (task.repeatType == RepeatType.NONE) return 0
        var streak = 0
        var jdn = TripleCalendar.jalaliToJdn(today.year, today.month, today.day)
        val start = CalendarDate.fromKey(task.startDateKey) ?: return 0
        val startJdn = TripleCalendar.jalaliToJdn(start.year, start.month, start.day)

        val todayDate = TripleCalendar.jdnToJalali(jdn)
        if (task.isDueOn(todayDate) && task.statusOn(todayDate.toKey()) != TaskStatus.DONE) {
            jdn -= 1
        }

        var guard = 0
        while (jdn >= startJdn && guard < 365) {
            val d = TripleCalendar.jdnToJalali(jdn)
            if (task.isDueOn(d)) {
                when (task.statusOn(d.toKey())) {
                    TaskStatus.DONE -> streak++
                    TaskStatus.EXCUSED -> { /* محافظ زنجیره */ }
                    else -> break
                }
            }
            jdn--
            guard++
        }
        return streak
    }

    private fun save() {
        val labelsSnap = _labels.value
        val tasksSnap = _tasks.value
        val prayersSnap = _prayers.value
        val manualQazaSnap = _manualQaza.value
        val moodsSnap = _moods.value
        val notebooksSnap = _notebooks.value
        val projectsSnap = _projects.value
        val settingsSnap = _settings.value
        val covenantsSnap = _covenants.value
        val covenantLogsSnap = _covenantLogs.value.values.toList()
        val muraqabahNotesSnap = _muraqabahNotes.value
        val moralSettingsSnap = _moralSettings.value
        val deepWorkSnap = _deepWorkSessions.value

        saveExecutor.execute {
        try {
            val root = JSONObject()

            val labelsArr = JSONArray()
            labelsSnap.forEach { lbl ->
                labelsArr.put(JSONObject().apply {
                    put("id", lbl.id); put("name", lbl.name); put("colorHex", lbl.colorHex)
                })
            }
            root.put("labels", labelsArr)

            val tasksArr = JSONArray()
            tasksSnap.forEach { t ->
                tasksArr.put(JSONObject().apply {
                    put("id", t.id); put("title", t.title); put("note", t.note)
                    put("labelId", t.labelId ?: JSONObject.NULL)
                    put("priority", t.priority.name)
                    put("startDateKey", t.startDateKey)
                    put("endDateKey", t.endDateKey ?: JSONObject.NULL)
                    put("repeatType", t.repeatType.name)
                    put("repeatDaysOfWeek", JSONArray(t.repeatDaysOfWeek.toList()))
                    put("reminderEnabled", t.reminderEnabled)
                    put("reminderHour", t.reminderHour); put("reminderMinute", t.reminderMinute)
                    put("linkedProjectId", t.linkedProjectId ?: JSONObject.NULL)
                    put("isMuaqabah", t.isMuaqabah)
                    val stObj = JSONObject()
                    t.statusByDate.forEach { (k, v) -> stObj.put(k, v.name) }
                    put("statusByDate", stObj)
                })
            }
            root.put("tasks", tasksArr)

            val prayersObj = JSONObject()
            prayersSnap.forEach { (dk, map) ->
                val dayObj = JSONObject()
                map.forEach { (pt, e) ->
                    dayObj.put(pt.name, JSONObject().apply {
                        put("status", e.status.name); put("onTime", e.onTime); put("withPresence", e.withPresence)
                    })
                }
                prayersObj.put(dk, dayObj)
            }
            root.put("prayers", prayersObj)

            val qazaObj = JSONObject()
            manualQazaSnap.forEach { (pt, count) -> qazaObj.put(pt.name, count) }
            root.put("manualQaza", qazaObj)

            val moodsObj = JSONObject()
            moodsSnap.forEach { (dk, m) -> moodsObj.put(dk, m.name) }
            root.put("moods", moodsObj)

            val nbArr = JSONArray()
            notebooksSnap.forEach { nb ->
                nbArr.put(JSONObject().apply {
                    put("id", nb.id); put("title", nb.title); put("content", nb.content)
                    put("colorHex", nb.colorHex); put("updatedAt", nb.updatedAt)
                    put("paperTintHex", nb.paperTintHex); put("tag", nb.tag)
                    put("isPinned", nb.isPinned); put("isArchived", nb.isArchived)
                    put("isChecklist", nb.isChecklist)
                    put("createdAt", nb.createdAt); put("createdDateKey", nb.createdDateKey)
                    put("createdTimeText", nb.createdTimeText)
                })
            }
            root.put("notebooks", nbArr)

            val projArr = JSONArray()
            projectsSnap.forEach { p ->
                projArr.put(JSONObject().apply {
                    put("id", p.id); put("title", p.title); put("unit", p.unit.name)
                    put("currentProgress", p.currentProgress); put("totalTarget", p.totalTarget)
                    put("addToDailyTasks", p.addToDailyTasks); put("dailyQuota", p.dailyQuota)
                    put("dailyDaysOfWeek", JSONArray(p.dailyDaysOfWeek.toList()))
                    put("isActive", p.isActive)
                })
            }
            root.put("projects", projArr)

            val s = settingsSnap
            root.put("settings", JSONObject().apply {
                put("taskNotificationsEnabled", s.taskNotificationsEnabled)
                put("tickSoundEnabled", s.tickSoundEnabled)
                put("motivationalEnabled", s.motivationalEnabled)
                put("motivationalHour", s.motivationalHour); put("motivationalMinute", s.motivationalMinute)
                put("motivationalTimes", JSONArray(s.motivationalTimes))
                put("motivationalOnlyCustom", s.motivationalOnlyCustom)
                put("motivationalSequential", s.motivationalSequential)
                put("motivationalCursor", s.motivationalCursor)
                put("spiritualPackEnabled", s.spiritualPackEnabled)
                put("spiritualDailyCount", s.spiritualDailyCount)
                put("spiritualTimes", JSONArray(s.spiritualTimes))
                put("hijriOffsetDays", s.hijriOffsetDays)
                put("customQuotes", JSONArray(s.customQuotes))
                put("themePalette", s.themePalette.name); put("darkMode", s.darkMode)
                put("cardCornerDp", s.cardCornerDp)
                put("fontScale", s.fontScale.toDouble())
                put("fontStyle", s.fontStyle.name)
                put("headerGradient", s.headerGradient)
                put("cardStyle", s.cardStyle.name)
                put("compactMode", s.compactMode)
                put("womenCycleEnabled", s.womenCycleEnabled)
                put("cycleStartDateKey", s.cycleStartDateKey ?: JSONObject.NULL)
                put("cycleLengthDays", s.cycleLengthDays)
                put("closedDates", JSONArray(s.closedDates.toList()))
                put("hasSeenOnboarding", s.hasSeenOnboarding)
                put("lastSeenVersionCode", s.lastSeenVersionCode)
                put("prayerCityId", s.prayerCityId)
                put("prayerNotifEnabled", s.prayerNotifEnabled)
                put("prayerNotifOffsetMinutes", s.prayerNotifOffsetMinutes)
                put("prayerNotifSlots", JSONArray(s.prayerNotifSlots.toList()))
                put("dailyReviewNotifEnabled", s.dailyReviewNotifEnabled)
                put("dailyReviewNotifHour", s.dailyReviewNotifHour)
                put("dailyReviewNotifMinute", s.dailyReviewNotifMinute)
                put("showGlobalOccasions", s.showGlobalOccasions)
                put("showRevolutionOccasions", s.showRevolutionOccasions)
                put("themeMode", s.themeMode.name)
                put("visualPreset", s.visualPreset.name)
                put("userName", s.userName)
                put("dailyMotto", s.dailyMotto)
                put("startTab", s.startTab)
                put("showSevenDayStrip", s.showSevenDayStrip)
                put("showPrayerTimesBar", s.showPrayerTimesBar)
                put("showDailyPrayersRow", s.showDailyPrayersRow)
            put("todaySectionOrder", JSONArray().apply { s.todaySectionOrder.forEach { put(it) } })
            put("primaryCalendar", s.primaryCalendar)
            put("userGender", s.userGender)
            put("weekStripStyle", s.weekStripStyle)
            put("showSleepCard", s.showSleepCard)
            put("musharatahMsgMode", s.musharatahMsgMode)
            put("musharatahCustomMsg", s.musharatahCustomMsg)
            put("musharatahCommittedDateKey", s.musharatahCommittedDateKey)
            put("musharatahCommittedTime", s.musharatahCommittedTime)
            put("musharatahDailyNiyyah", s.musharatahDailyNiyyah)
            put("duaAhdStreakDays", s.duaAhdStreakDays)
            put("duaAhdLastDateKey", s.duaAhdLastDateKey)
            put("savedTodayLayouts", JSONArray().apply {
                s.savedTodayLayouts.forEach { l ->
                    put(JSONObject().apply {
                        put("id", l.id)
                        put("name", l.name)
                        put("order", JSONArray().apply { l.order.forEach { put(it) } })
                        put("showSevenDayStrip", l.showSevenDayStrip)
                        put("showPrayerTimesBar", l.showPrayerTimesBar)
                        put("showDailyPrayersRow", l.showDailyPrayersRow)
                        put("showDeepWorkCard", l.showDeepWorkCard)
                        put("showSleepCard", l.showSleepCard)
                        put("showProjectsCard", l.showProjectsCard)
                        put("showMoodRow", l.showMoodRow)
                    })
                }
            })
            put("sleepSettings", JSONObject().apply {
                val sl = s.sleepSettings
                put("calcMode", sl.calcMode)
                put("targetSleepMinutes", sl.targetSleepMinutes)
                put("onsetMinutes", sl.onsetMinutes)
                put("wakeAnchor", sl.wakeAnchor)
                put("wakeOffsetMinutes", sl.wakeOffsetMinutes)
                put("manualWakeHour", sl.manualWakeHour)
                put("manualWakeMinute", sl.manualWakeMinute)
                put("manualBedHour", sl.manualBedHour)
                put("manualBedMinute", sl.manualBedMinute)
                put("bedtimeNotifEnabled", sl.bedtimeNotifEnabled)
                put("bedtimeNotifLeadMinutes", sl.bedtimeNotifLeadMinutes)
                put("enabledDeeds", JSONArray().apply { sl.enabledDeeds.forEach { put(it) } })
                put("enabledDhikr", JSONArray().apply { sl.enabledDhikr.forEach { put(it) } })
                put("deedsDateKey", sl.deedsDateKey)
                put("completedDeedsToday", JSONArray().apply { sl.completedDeedsToday.forEach { put(it) } })
                put("completedDhikrToday", JSONArray().apply { sl.completedDhikrToday.forEach { put(it) } })
                put("lastSleepBedTime", sl.lastSleepBedTime)
                put("lastSleepWakeTime", sl.lastSleepWakeTime)
            })
                put("showDeepWorkCard", s.showDeepWorkCard)
                put("showProjectsCard", s.showProjectsCard)
                put("showMoodRow", s.showMoodRow)
                put("lastBackupAt", s.lastBackupAt)
            put("layoutDensity", s.layoutDensity.name)
            put("surfaceWarmth", s.surfaceWarmth.name)
            put("headerBgPreset", s.headerBgPreset)
            put("headerBgScrimAlpha", s.headerBgScrimAlpha.toDouble())
            put("headerTextContrastMode", s.headerTextContrastMode)
                put("headerBgAnimation", s.headerBgAnimation)
            put("appLockEnabled", s.appLockEnabled)
            put("appLockPin", s.appLockPin)
            put("appLockScope", s.appLockScope)
            put("useDeviceCredential", s.useDeviceCredential)
            })

            val covArr = JSONArray()
            covenantsSnap.forEach { c ->
                covArr.put(JSONObject().apply {
                    put("id", c.id); put("title", c.title); put("description", c.description)
                    put("type", c.type.name); put("unit", c.unit.name)
                    put("targetValue", c.targetValue); put("minThreshold", c.minThreshold)
                    put("periodType", c.periodType.name); put("durationDays", c.durationDays)
                    put("startDateKey", c.startDateKey); put("isPinned", c.isPinned)
                    put("isArchived", c.isArchived); put("isMuaqabahCompensation", c.isMuaqabahCompensation)
                    put("muaqabahTitle", c.muaqabahTitle); put("muaqabahTarget", c.muaqabahTarget.name)
                    put("addToDailyTasks", c.addToDailyTasks)
                    put("linkedTaskId", c.linkedTaskId ?: JSONObject.NULL)
                })
            }
            root.put("covenants", covArr)

            val logArr = JSONArray()
            covenantLogsSnap.forEach { l ->
                logArr.put(JSONObject().apply {
                    put("covenantId", l.covenantId); put("dateKey", l.dateKey)
                    put("done", l.done); put("yesNoFailed", l.yesNoFailed); put("value", l.value)
                    put("abstinenceOutcome", l.abstinenceOutcome.name)
                    put("slipCount", l.slipCount); put("qualityRating", l.qualityRating)
                    put("triggerNote", l.triggerNote); put("muaqabahApplied", l.muaqabahApplied)
                })
            }
            root.put("covenantLogs", logArr)

            val mnArr = JSONArray()
            muraqabahNotesSnap.forEach { n ->
                mnArr.put(JSONObject().apply {
                    put("id", n.id); put("dateKey", n.dateKey); put("timeText", n.timeText); put("text", n.text)
                    put("covenantId", n.covenantId ?: JSONObject.NULL)
                    put("noteType", n.noteType.name)
                    put("showInMuhasabah", n.showInMuhasabah)
                    put("isPinned", n.isPinned)
                    put("createdAt", n.createdAt)
                })
            }
            root.put("muraqabahNotes", mnArr)

            val ms = moralSettingsSnap
            root.put("moralSettings", JSONObject().apply {
                put("musharatahNotifEnabled", ms.musharatahNotifEnabled)
                put("musharatahTitle", ms.musharatahTitle)
                put("musharatahBody", ms.musharatahBody)
                put("musharatahHour", ms.musharatahHour); put("musharatahMinute", ms.musharatahMinute)
                put("musharatahInDailyTasks", ms.musharatahInDailyTasks)
                put("musharatahTaskId", ms.musharatahTaskId ?: JSONObject.NULL)
                put("muraqabahMiddayEnabled", ms.muraqabahMiddayEnabled)
                put("muraqabahMiddayTimes", JSONArray(ms.muraqabahMiddayTimes))
                put("muhasabahNotifEnabled", ms.muhasabahNotifEnabled)
                put("muhasabahTitle", ms.muhasabahTitle)
                put("muhasabahBody", ms.muhasabahBody)
                put("muhasabahHour", ms.muhasabahHour); put("muhasabahMinute", ms.muhasabahMinute)
                put("muhasabahInDailyTasks", ms.muhasabahInDailyTasks)
                put("muhasabahTaskId", ms.muhasabahTaskId ?: JSONObject.NULL)
                put("pledgedDates", JSONArray(ms.pledgedDates.toList()))
                put("muhasabahCompletedDates", JSONArray(ms.muhasabahCompletedDates.toList()))
                put("covenantReminders", JSONArray().apply {
                    ms.covenantReminders.forEach { r ->
                        put(JSONObject().apply {
                            put("id", r.id)
                            put("covenantId", r.covenantId ?: JSONObject.NULL)
                            put("message", r.message)
                            put("hour", r.hour); put("minute", r.minute)
                            put("repeatDaily", r.repeatDaily); put("enabled", r.enabled)
                        })
                    }
                })
            })

            val dwArr = JSONArray()
            deepWorkSnap.forEach { d ->
                dwArr.put(JSONObject().apply {
                    put("id", d.id); put("dateKey", d.dateKey); put("minutes", d.minutes)
                    put("taskTitle", d.taskTitle); put("completedAt", d.completedAt)
                })
            }
            root.put("deepWorkSessions", dwArr)

            val tmpFile = File(context.filesDir, "rooznegar_data.json.tmp")
            tmpFile.writeText(root.toString(), Charsets.UTF_8)
            if (!tmpFile.renameTo(dataFile)) {
                dataFile.writeText(root.toString(), Charsets.UTF_8)
                tmpFile.delete()
            }
        } catch (_: Exception) {}
        }
    }

    private fun load() {
        if (!dataFile.exists()) return
        try {
            val root = JSONObject(dataFile.readText(Charsets.UTF_8))

            root.optJSONArray("labels")?.let { arr ->
                val list = mutableListOf<TaskLabel>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(TaskLabel(o.getString("id"), o.getString("name"), o.getLong("colorHex")))
                }
                if (list.isNotEmpty()) _labels.value = list
            }

            root.optJSONArray("tasks")?.let { arr ->
                val list = mutableListOf<TaskItem>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val dowSet = mutableSetOf<Int>()
                    o.optJSONArray("repeatDaysOfWeek")?.let { d -> for (j in 0 until d.length()) dowSet.add(d.getInt(j)) }
                    val stMap = mutableMapOf<String, TaskStatus>()
                    o.optJSONObject("statusByDate")?.let { stObj ->
                        val keys = stObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            try { stMap[k] = TaskStatus.valueOf(stObj.getString(k)) } catch (_: Exception) {}
                        }
                    }
                    val rep = try { RepeatType.valueOf(o.optString("repeatType", "NONE")) } catch (_: Exception) { RepeatType.NONE }
                    val prio = try { TaskPriority.valueOf(o.optString("priority", "NORMAL")) } catch (_: Exception) { TaskPriority.NORMAL }
                    val lblId = if (o.isNull("labelId")) null else o.optString("labelId", "").takeIf { it.isNotBlank() }
                    val endKey = if (o.isNull("endDateKey")) null else o.optString("endDateKey", "").takeIf { it.isNotBlank() }
                    val lpId = if (o.isNull("linkedProjectId")) null else o.optString("linkedProjectId", "").takeIf { it.isNotBlank() }

                    list.add(
                        TaskItem(
                            id = o.getString("id"), title = o.getString("title"), note = o.optString("note", ""),
                            labelId = lblId, priority = prio, startDateKey = o.getString("startDateKey"),
                            endDateKey = endKey,
                            repeatType = rep, repeatDaysOfWeek = dowSet,
                            reminderEnabled = o.optBoolean("reminderEnabled", false),
                            reminderHour = o.optInt("reminderHour", 9), reminderMinute = o.optInt("reminderMinute", 0),
                            linkedProjectId = lpId, isMuaqabah = o.optBoolean("isMuaqabah", false), statusByDate = stMap
                        )
                    )
                }
                _tasks.value = list
            }

            root.optJSONObject("prayers")?.let { pObj ->
                val all = mutableMapOf<String, Map<PrayerType, PrayerEntry>>()
                val dKeys = pObj.keys()
                while (dKeys.hasNext()) {
                    val dk = dKeys.next()
                    val dayObj = pObj.getJSONObject(dk)
                    val dayMap = mutableMapOf<PrayerType, PrayerEntry>()
                    PrayerType.entries.forEach { pt ->
                        dayObj.optJSONObject(pt.name)?.let { eo ->
                            val st = try { PrayerStatus.valueOf(eo.optString("status", "NONE")) } catch (_: Exception) { PrayerStatus.NONE }
                            dayMap[pt] = PrayerEntry(st, eo.optBoolean("onTime", false), eo.optBoolean("withPresence", false))
                        }
                    }
                    all[dk] = dayMap
                }
                _prayers.value = all
            }

            root.optJSONObject("manualQaza")?.let { qObj ->
                val qMap = mutableMapOf<PrayerType, Int>()
                PrayerType.entries.forEach { pt -> qMap[pt] = qObj.optInt(pt.name, 0) }
                _manualQaza.value = qMap
            }

            root.optJSONObject("moods")?.let { mObj ->
                val mMap = mutableMapOf<String, MoodLevel>()
                val keys = mObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    try { mMap[k] = MoodLevel.valueOf(mObj.getString(k)) } catch (_: Exception) {}
                }
                _moods.value = mMap
            }

            root.optJSONArray("notebooks")?.let { arr ->
                val list = mutableListOf<NotebookEntry>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        NotebookEntry(
                            id = o.getString("id"),
                            title = o.getString("title"),
                            content = o.optString("content", ""),
                            colorHex = o.optLong("colorHex", 0xFF9C5A3C),
                            updatedAt = o.optLong("updatedAt", 0L),
                            paperTintHex = o.optLong("paperTintHex", 0L),
                            tag = o.optString("tag", ""),
                            isPinned = o.optBoolean("isPinned", false),
                            isArchived = o.optBoolean("isArchived", false),
                            isChecklist = o.optBoolean("isChecklist", false),
                            createdAt = o.optLong("createdAt", o.optLong("updatedAt", System.currentTimeMillis())),
                            createdDateKey = o.optString("createdDateKey", ""),
                            createdTimeText = o.optString("createdTimeText", "")
                        )
                    )
                }
                _notebooks.value = list
            }

            root.optJSONArray("projects")?.let { arr ->
                val list = mutableListOf<ProjectItem>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val u = try { ProjectUnit.valueOf(o.optString("unit", "PAGE")) } catch (_: Exception) { ProjectUnit.PAGE }
                    val dowSet = mutableSetOf<Int>()
                    o.optJSONArray("dailyDaysOfWeek")?.let { d -> for (j in 0 until d.length()) dowSet.add(d.getInt(j)) }
                    list.add(
                        ProjectItem(
                            id = o.getString("id"), title = o.getString("title"), unit = u,
                            currentProgress = o.optInt("currentProgress", 0), totalTarget = o.optInt("totalTarget", 100),
                            addToDailyTasks = o.optBoolean("addToDailyTasks", false), dailyQuota = o.optInt("dailyQuota", 1),
                            dailyDaysOfWeek = dowSet,
                            isActive = o.optBoolean("isActive", true)
                        )
                    )
                }
                _projects.value = list
            }

            root.optJSONObject("settings")?.let { s ->
                val quotes = mutableListOf<String>()
                s.optJSONArray("customQuotes")?.let { qArr -> for (i in 0 until qArr.length()) quotes.add(qArr.getString(i)) }
                val mTimes = mutableListOf<String>()
                s.optJSONArray("motivationalTimes")?.let { tArr -> for (i in 0 until tArr.length()) mTimes.add(tArr.getString(i)) }
                val spTimes = mutableListOf<String>()
                s.optJSONArray("spiritualTimes")?.let { tArr -> for (i in 0 until tArr.length()) spTimes.add(tArr.getString(i)) }

                val pal = try { AppThemePalette.valueOf(s.optString("themePalette", "EMERALD")) } catch (_: Exception) { AppThemePalette.EMERALD }
                val cStyle = try { CardVisualStyle.valueOf(s.optString("cardStyle", "BORDERED")) } catch (_: Exception) { CardVisualStyle.BORDERED }
                val csKey = if (s.isNull("cycleStartDateKey")) null else s.optString("cycleStartDateKey", "").takeIf { it.isNotBlank() }

                _settings.value = AppSettings(
                    taskNotificationsEnabled = s.optBoolean("taskNotificationsEnabled", true),
                    tickSoundEnabled = s.optBoolean("tickSoundEnabled", true),
                    motivationalEnabled = s.optBoolean("motivationalEnabled", false),
                    motivationalHour = s.optInt("motivationalHour", 8),
                    motivationalMinute = s.optInt("motivationalMinute", 0),
                    motivationalTimes = if (mTimes.isNotEmpty()) mTimes else listOf("%02d:%02d".format(s.optInt("motivationalHour", 8), s.optInt("motivationalMinute", 0))),
                    motivationalOnlyCustom = s.optBoolean("motivationalOnlyCustom", false),
                    motivationalSequential = s.optBoolean("motivationalSequential", false),
                    motivationalCursor = s.optInt("motivationalCursor", 0),
                    spiritualPackEnabled = s.optBoolean("spiritualPackEnabled", false),
                    spiritualDailyCount = s.optInt("spiritualDailyCount", 1),
                    spiritualTimes = spTimes,
                    hijriOffsetDays = s.optInt("hijriOffsetDays", 0),
                    customQuotes = quotes, themePalette = pal, darkMode = s.optBoolean("darkMode", false),
                    cardCornerDp = s.optInt("cardCornerDp", 18),
                    fontScale = s.optDouble("fontScale", 1.0).toFloat(),
                    fontStyle = AppFontStyle.entries.find { it.name == s.optString("fontStyle") } ?: AppFontStyle.VAZIRMATN,
                    headerGradient = s.optBoolean("headerGradient", true),
                    cardStyle = cStyle,
                    compactMode = s.optBoolean("compactMode", false),
                    womenCycleEnabled = s.optBoolean("womenCycleEnabled", false),
                    cycleStartDateKey = csKey,
                    cycleLengthDays = s.optInt("cycleLengthDays", 30),
                    closedDates = buildSet {
                        s.optJSONArray("closedDates")?.let { arr -> for (i in 0 until arr.length()) add(arr.getString(i)) }
                    },
                    hasSeenOnboarding = s.optBoolean("hasSeenOnboarding", false),
                    lastSeenVersionCode = s.optInt("lastSeenVersionCode", 0),
                    prayerCityId = s.optString("prayerCityId", "tehran"),
                    prayerNotifEnabled = s.optBoolean("prayerNotifEnabled", false),
                    prayerNotifOffsetMinutes = s.optInt("prayerNotifOffsetMinutes", 0),
                    prayerNotifSlots = buildSet {
                        val arr = s.optJSONArray("prayerNotifSlots")
                        if (arr == null) {
                            add("FAJR"); add("DHUHR"); add("MAGHRIB")
                        } else {
                            for (i in 0 until arr.length()) add(arr.getString(i))
                        }
                    },
                    dailyReviewNotifEnabled = s.optBoolean("dailyReviewNotifEnabled", false),
                    dailyReviewNotifHour = s.optInt("dailyReviewNotifHour", 22),
                    dailyReviewNotifMinute = s.optInt("dailyReviewNotifMinute", 30),
                    showGlobalOccasions = s.optBoolean("showGlobalOccasions", false),
                    showRevolutionOccasions = s.optBoolean("showRevolutionOccasions", false),
                    themeMode = ThemeMode.entries.find { it.name == s.optString("themeMode") }
                        ?: if (s.optBoolean("darkMode", false)) ThemeMode.DARK else ThemeMode.LIGHT,
                    visualPreset = AppVisualPreset.entries.find { it.name == s.optString("visualPreset") } ?: AppVisualPreset.MONOCHROME_SOFT,
                    userName = s.optString("userName", ""),
                    dailyMotto = s.optString("dailyMotto", ""),
                    startTab = s.optInt("startTab", 0).coerceIn(0, 3),
                    showSevenDayStrip = s.optBoolean("showSevenDayStrip", true),
                    showPrayerTimesBar = s.optBoolean("showPrayerTimesBar", true),
                    showDailyPrayersRow = s.optBoolean("showDailyPrayersRow", false),
                    showDeepWorkCard = s.optBoolean("showDeepWorkCard", true),
                    showProjectsCard = s.optBoolean("showProjectsCard", true),
                    showMoodRow = s.optBoolean("showMoodRow", false),
                todaySectionOrder = run {
                    val arr = s.optJSONArray("todaySectionOrder")
                    val loaded = mutableListOf<String>()
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val k = arr.optString(i)
                            if (k in com.rooznegar.app.model.DEFAULT_TODAY_SECTION_ORDER && k !in loaded) loaded.add(k)
                        }
                    }
                    com.rooznegar.app.model.DEFAULT_TODAY_SECTION_ORDER.forEach { if (it !in loaded) loaded.add(it) }
                    loaded
                },
                    lastBackupAt = s.optLong("lastBackupAt", 0L),
                    primaryCalendar = s.optString("primaryCalendar", "JALALI"),
                    userGender = s.optString("userGender", "UNSET"),
                    weekStripStyle = s.optString("weekStripStyle", "SHORT_TOP"),
                    showSleepCard = s.optBoolean("showSleepCard", true),
                    musharatahMsgMode = s.optString("musharatahMsgMode", "VERSE"),
                    musharatahCustomMsg = s.optString("musharatahCustomMsg", "با آرامش و توکل، امروز را با نیت روشن شروع می‌کنم."),
                    musharatahCommittedDateKey = s.optString("musharatahCommittedDateKey", ""),
                    musharatahCommittedTime = s.optString("musharatahCommittedTime", ""),
                    musharatahDailyNiyyah = s.optString("musharatahDailyNiyyah", ""),
                    duaAhdStreakDays = s.optInt("duaAhdStreakDays", 0),
                    duaAhdLastDateKey = s.optString("duaAhdLastDateKey", ""),
                    savedTodayLayouts = run {
                        val arr = s.optJSONArray("savedTodayLayouts")
                        if (arr == null) emptyList() else (0 until arr.length()).mapNotNull { idx ->
                            arr.optJSONObject(idx)?.let { lo ->
                                val oArr = lo.optJSONArray("order")
                                val oList = if (oArr == null) DEFAULT_TODAY_SECTION_ORDER else (0 until oArr.length()).mapNotNull { j -> oArr.optString(j).takeIf { it.isNotBlank() } }
                                SavedTodayLayout(
                                    id = lo.optString("id", java.util.UUID.randomUUID().toString()),
                                    name = lo.optString("name", "چینش"),
                                    order = oList.ifEmpty { DEFAULT_TODAY_SECTION_ORDER },
                                    showSevenDayStrip = lo.optBoolean("showSevenDayStrip", true),
                                    showPrayerTimesBar = lo.optBoolean("showPrayerTimesBar", true),
                                    showDailyPrayersRow = lo.optBoolean("showDailyPrayersRow", false),
                                    showDeepWorkCard = lo.optBoolean("showDeepWorkCard", true),
                                    showSleepCard = lo.optBoolean("showSleepCard", true),
                                    showProjectsCard = lo.optBoolean("showProjectsCard", true),
                                    showMoodRow = lo.optBoolean("showMoodRow", false)
                                )
                            }
                        }
                    },
                    sleepSettings = run {
                        val sl = s.optJSONObject("sleepSettings") ?: return@run SleepSettings()
                        fun strList(key: String, def: List<String>): List<String> {
                            val a = sl.optJSONArray(key) ?: return def
                            return (0 until a.length()).mapNotNull { a.optString(it).takeIf { v -> v.isNotBlank() } }
                        }
                        SleepSettings(
                            calcMode = sl.optString("calcMode", "BY_WAKE"),
                            targetSleepMinutes = sl.optInt("targetSleepMinutes", 450),
                            onsetMinutes = sl.optInt("onsetMinutes", 15),
                            wakeAnchor = sl.optString("wakeAnchor", "FAJR"),
                            wakeOffsetMinutes = sl.optInt("wakeOffsetMinutes", 0),
                            manualWakeHour = sl.optInt("manualWakeHour", 6),
                            manualWakeMinute = sl.optInt("manualWakeMinute", 0),
                            manualBedHour = sl.optInt("manualBedHour", 22),
                            manualBedMinute = sl.optInt("manualBedMinute", 30),
                            bedtimeNotifEnabled = sl.optBoolean("bedtimeNotifEnabled", false),
                            bedtimeNotifLeadMinutes = sl.optInt("bedtimeNotifLeadMinutes", 15),
                            enabledDeeds = strList("enabledDeeds", DEFAULT_BEDTIME_DEEDS),
                            enabledDhikr = strList("enabledDhikr", DEFAULT_BEDTIME_DHIKR),
                            deedsDateKey = sl.optString("deedsDateKey", ""),
                            completedDeedsToday = strList("completedDeedsToday", emptyList()).toSet(),
                            completedDhikrToday = strList("completedDhikrToday", emptyList()).toSet(),
                            lastSleepBedTime = sl.optString("lastSleepBedTime", ""),
                            lastSleepWakeTime = sl.optString("lastSleepWakeTime", "")
                        )
                    },
                    layoutDensity = LayoutDensity.entries.find { it.name == s.optString("layoutDensity") } ?: LayoutDensity.BALANCED,
                    surfaceWarmth = SurfaceWarmth.entries.find { it.name == s.optString("surfaceWarmth") } ?: SurfaceWarmth.WARM,
                    headerBgPreset = s.optString("headerBgPreset", "MOUNTAINS"),
                    headerBgScrimAlpha = s.optDouble("headerBgScrimAlpha", 0.42).toFloat().coerceIn(0.1f, 0.8f),
                    headerBgAnimation = s.optString("headerBgAnimation", "BOTH"),
                    appLockEnabled = s.optBoolean("appLockEnabled", false),
                    appLockPin = s.optString("appLockPin", ""),
                    appLockScope = s.optString("appLockScope", "ALL"),
                    useDeviceCredential = s.optBoolean("useDeviceCredential", false)
                )
            }

            root.optJSONArray("covenants")?.let { arr ->
                val list = mutableListOf<CovenantItem>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val t = try { CovenantType.valueOf(o.optString("type", "YES_NO")) } catch (_: Exception) { CovenantType.YES_NO }
                    val u = try { CovenantUnit.valueOf(o.optString("unit", "COUNT")) } catch (_: Exception) { CovenantUnit.COUNT }
                    val pt = try { CovenantPeriodType.valueOf(o.optString("periodType", "ONGOING")) } catch (_: Exception) { CovenantPeriodType.ONGOING }
                    val mt = try { MuaqabahTarget.valueOf(o.optString("muaqabahTarget", "TOMORROW_DAILY")) } catch (_: Exception) { MuaqabahTarget.TOMORROW_DAILY }
                    val ltId = if (o.isNull("linkedTaskId")) null else o.optString("linkedTaskId", "").takeIf { it.isNotBlank() }
                    list.add(
                        CovenantItem(
                            id = o.getString("id"),
                            title = o.getString("title"),
                            description = o.optString("description", ""),
                            type = t, unit = u,
                            targetValue = o.optInt("targetValue", 100),
                            minThreshold = o.optInt("minThreshold", 1),
                            periodType = pt,
                            durationDays = o.optInt("durationDays", 0),
                            startDateKey = o.optString("startDateKey", TripleCalendar.todayJalali().toKey()),
                            isPinned = o.optBoolean("isPinned", false),
                            isArchived = o.optBoolean("isArchived", false),
                            isMuaqabahCompensation = o.optBoolean("isMuaqabahCompensation", false),
                            muaqabahTitle = o.optString("muaqabahTitle", ""),
                            muaqabahTarget = mt,
                            addToDailyTasks = o.optBoolean("addToDailyTasks", false),
                            linkedTaskId = ltId
                        )
                    )
                }
                _covenants.value = list
            }

            root.optJSONArray("covenantLogs")?.let { arr ->
                val map = mutableMapOf<String, CovenantDailyLog>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val ao = try { AbstinenceOutcome.valueOf(o.optString("abstinenceOutcome", "NONE")) } catch (_: Exception) { AbstinenceOutcome.NONE }
                    val log = CovenantDailyLog(
                        covenantId = o.getString("covenantId"),
                        dateKey = o.getString("dateKey"),
                        done = o.optBoolean("done", false),
                        yesNoFailed = o.optBoolean("yesNoFailed", false),
                        value = o.optInt("value", 0),
                        abstinenceOutcome = ao,
                        slipCount = o.optInt("slipCount", 0),
                        qualityRating = o.optInt("qualityRating", 0),
                        triggerNote = o.optString("triggerNote", ""),
                        muaqabahApplied = o.optBoolean("muaqabahApplied", false)
                    )
                    map[logKey(log.covenantId, log.dateKey)] = log
                }
                _covenantLogs.value = map
            }

            root.optJSONArray("muraqabahNotes")?.let { arr ->
                val list = mutableListOf<MuraqabahNote>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val cid = if (o.isNull("covenantId")) null else o.optString("covenantId", "").takeIf { it.isNotBlank() }
                    val nt = MuraqabahNoteType.entries.find { it.name == o.optString("noteType") } ?: MuraqabahNoteType.REFLECTION
                    list.add(
                        MuraqabahNote(
                            id = o.getString("id"),
                            dateKey = o.getString("dateKey"),
                            timeText = o.optString("timeText", ""),
                            text = o.getString("text"),
                            covenantId = cid,
                            noteType = nt,
                            showInMuhasabah = o.optBoolean("showInMuhasabah", false),
                            isPinned = o.optBoolean("isPinned", false),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
                _muraqabahNotes.value = list
            }

            root.optJSONObject("moralSettings")?.let { ms ->
                val midTimes = mutableListOf<String>()
                ms.optJSONArray("muraqabahMiddayTimes")?.let { a -> for (i in 0 until a.length()) midTimes.add(a.getString(i)) }
                val pledged = mutableSetOf<String>()
                ms.optJSONArray("pledgedDates")?.let { a -> for (i in 0 until a.length()) pledged.add(a.getString(i)) }
                val comp = mutableSetOf<String>()
                ms.optJSONArray("muhasabahCompletedDates")?.let { a -> for (i in 0 until a.length()) comp.add(a.getString(i)) }
                val mTaskId = if (ms.isNull("musharatahTaskId")) null else ms.optString("musharatahTaskId", "").takeIf { it.isNotBlank() }
                val muTaskId = if (ms.isNull("muhasabahTaskId")) null else ms.optString("muhasabahTaskId", "").takeIf { it.isNotBlank() }

                _moralSettings.value = MoralModuleSettings(
                    musharatahNotifEnabled = ms.optBoolean("musharatahNotifEnabled", false),
                    musharatahTitle = ms.optString("musharatahTitle", "مشارطه صبح"),
                    musharatahBody = ms.optString("musharatahBody", "امروز با خودت عهد ببند و نیتت را تازه کن"),
                    musharatahHour = ms.optInt("musharatahHour", 7),
                    musharatahMinute = ms.optInt("musharatahMinute", 30),
                    musharatahInDailyTasks = ms.optBoolean("musharatahInDailyTasks", false),
                    musharatahTaskId = mTaskId,
                    muraqabahMiddayEnabled = ms.optBoolean("muraqabahMiddayEnabled", false),
                    muraqabahMiddayTimes = if (midTimes.isNotEmpty()) midTimes else listOf("13:00"),
                    muhasabahNotifEnabled = ms.optBoolean("muhasabahNotifEnabled", false),
                    muhasabahTitle = ms.optString("muhasabahTitle", "محاسبه شب"),
                    muhasabahBody = ms.optString("muhasabahBody", "وقت مرور عهدهای امروز و ثبت محاسبه نفس است"),
                    muhasabahHour = ms.optInt("muhasabahHour", 22),
                    muhasabahMinute = ms.optInt("muhasabahMinute", 0),
                    muhasabahInDailyTasks = ms.optBoolean("muhasabahInDailyTasks", false),
                    muhasabahTaskId = muTaskId,
                    pledgedDates = pledged,
                    muhasabahCompletedDates = comp,
                    covenantReminders = buildList {
                        ms.optJSONArray("covenantReminders")?.let { ra ->
                            for (i in 0 until ra.length()) {
                                val ro = ra.getJSONObject(i)
                                val rcid = if (ro.isNull("covenantId")) null else ro.optString("covenantId", "").takeIf { it.isNotBlank() }
                                add(
                                    CovenantReminder(
                                        id = ro.getString("id"),
                                        covenantId = rcid,
                                        message = ro.optString("message", ""),
                                        hour = ro.optInt("hour", 14),
                                        minute = ro.optInt("minute", 0),
                                        repeatDaily = ro.optBoolean("repeatDaily", true),
                                        enabled = ro.optBoolean("enabled", true)
                                    )
                                )
                            }
                        }
                    }
                )
            }

            root.optJSONArray("deepWorkSessions")?.let { arr ->
                val list = mutableListOf<DeepWorkSession>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        DeepWorkSession(
                            id = o.getString("id"),
                            dateKey = o.getString("dateKey"),
                            minutes = o.optInt("minutes", 0),
                            taskTitle = o.optString("taskTitle", ""),
                            completedAt = o.optLong("completedAt", 0L)
                        )
                    )
                }
                _deepWorkSessions.value = list
            }
        } catch (_: Exception) {}
    }
}
