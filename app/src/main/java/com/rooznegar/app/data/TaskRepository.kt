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
        NotificationScheduler.rescheduleAll(context, current, _settings.value)
        RoozNegarWidgetProvider.refreshAll(context)
    }

    fun moveTaskToDate(taskId: String, newDate: CalendarDate) {
        val current = _tasks.value.map { t ->
            if (t.id == taskId) t.copy(startDateKey = newDate.toKey()) else t
        }
        _tasks.value = current
        save()
        NotificationScheduler.rescheduleAll(context, current, _settings.value)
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

        if (status == TaskStatus.DONE && !wasDone) {
            TickFeedback.play(context)
            linkedProjId?.let { pid ->
                _projects.value.find { it.id == pid }?.let { proj ->
                    val nextVal = (proj.currentProgress + proj.dailyQuota).coerceAtMost(proj.totalTarget)
                    updateProjectProgressInternal(pid, nextVal)
                }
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

    fun updatePrayer(dateKey: String, type: PrayerType, entry: PrayerEntry) {
        val all = _prayers.value.toMutableMap()
        val dayMap = (all[dateKey] ?: emptyMap()).toMutableMap()
        dayMap[type] = entry
        all[dateKey] = dayMap
        _prayers.value = all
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
            if ((offset == 0 && !isDoneAnchor) || activeDays.contains(dow)) {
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
        if (project.addToDailyTasks) {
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

    fun addLabel(name: String, colorHex: Long): TaskLabel {
        val newLabel = TaskLabel(name = name.trim(), colorHex = colorHex)
        _labels.value = _labels.value + newLabel
        save()
        return newLabel
    }

    fun updateSettings(newSettings: AppSettings) {
        _settings.value = newSettings
        syncUiPrefs(newSettings)
        save()
        NotificationScheduler.rescheduleAll(context, _tasks.value, newSettings)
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
                if (task.statusOn(d.toKey()) == TaskStatus.DONE) streak++ else break
            }
            jdn--
            guard++
        }
        return streak
    }

    private fun save() {
        try {
            val root = JSONObject()

            val labelsArr = JSONArray()
            _labels.value.forEach { lbl ->
                labelsArr.put(JSONObject().apply {
                    put("id", lbl.id); put("name", lbl.name); put("colorHex", lbl.colorHex)
                })
            }
            root.put("labels", labelsArr)

            val tasksArr = JSONArray()
            _tasks.value.forEach { t ->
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
                    val stObj = JSONObject()
                    t.statusByDate.forEach { (k, v) -> stObj.put(k, v.name) }
                    put("statusByDate", stObj)
                })
            }
            root.put("tasks", tasksArr)

            val prayersObj = JSONObject()
            _prayers.value.forEach { (dk, map) ->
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
            _manualQaza.value.forEach { (pt, count) -> qazaObj.put(pt.name, count) }
            root.put("manualQaza", qazaObj)

            val moodsObj = JSONObject()
            _moods.value.forEach { (dk, m) -> moodsObj.put(dk, m.name) }
            root.put("moods", moodsObj)

            val nbArr = JSONArray()
            _notebooks.value.forEach { nb ->
                nbArr.put(JSONObject().apply {
                    put("id", nb.id); put("title", nb.title); put("content", nb.content)
                    put("colorHex", nb.colorHex); put("updatedAt", nb.updatedAt)
                })
            }
            root.put("notebooks", nbArr)

            val projArr = JSONArray()
            _projects.value.forEach { p ->
                projArr.put(JSONObject().apply {
                    put("id", p.id); put("title", p.title); put("unit", p.unit.name)
                    put("currentProgress", p.currentProgress); put("totalTarget", p.totalTarget)
                    put("addToDailyTasks", p.addToDailyTasks); put("dailyQuota", p.dailyQuota)
                    put("dailyDaysOfWeek", JSONArray(p.dailyDaysOfWeek.toList()))
                })
            }
            root.put("projects", projArr)

            val s = _settings.value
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
                put("headerGradient", s.headerGradient)
                put("cardStyle", s.cardStyle.name)
                put("compactMode", s.compactMode)
                put("womenCycleEnabled", s.womenCycleEnabled)
                put("cycleStartDateKey", s.cycleStartDateKey ?: JSONObject.NULL)
                put("cycleLengthDays", s.cycleLengthDays)
            })

            dataFile.writeText(root.toString(), Charsets.UTF_8)
        } catch (_: Exception) {}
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
                            linkedProjectId = lpId, statusByDate = stMap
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
                            colorHex = o.optLong("colorHex", 0xFF0F766E),
                            updatedAt = o.optLong("updatedAt", 0L)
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
                            dailyDaysOfWeek = dowSet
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
                    headerGradient = s.optBoolean("headerGradient", true),
                    cardStyle = cStyle,
                    compactMode = s.optBoolean("compactMode", false),
                    womenCycleEnabled = s.optBoolean("womenCycleEnabled", false),
                    cycleStartDateKey = csKey,
                    cycleLengthDays = s.optInt("cycleLengthDays", 30)
                )
            }
        } catch (_: Exception) {}
    }
}
