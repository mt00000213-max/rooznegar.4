package com.rooznegar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.PersianOccasions
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.*

private enum class SearchScope(val labelFa: String) {
    ALL("همه"),
    TASKS("کارها"),
    NOTEBOOKS("یادداشت‌ها"),
    OCCASIONS("مناسبت‌ها"),
    PROJECTS("پروژه‌ها"),
    KHODNEGAR("خودنگار"),
    SETTINGS("تنظیمات")
}

private data class SearchResultItem(
    val id: String,
    val scope: SearchScope,
    val title: String,
    val subtitle: String,
    val badge: String,
    val badgeColor: Color,
    val icon: ImageVector,
    val jumpDate: CalendarDate? = null,
    val task: TaskItem? = null,
    val settingsTab: Int? = null
)

@Composable
fun GlobalSearchDialog(
    today: CalendarDate,
    hijriOffsetDays: Int,
    tasks: List<TaskItem>,
    labels: List<TaskLabel>,
    notebooks: List<NotebookEntry>,
    projects: List<ProjectItem>,
    covenants: List<CovenantItem>,
    muraqabahNotes: List<MuraqabahNote>,
    onSelectTask: (TaskItem) -> Unit,
    onJumpToDate: (CalendarDate) -> Unit,
    onOpenKhodNegar: () -> Unit,
    onOpenSettingsTab: (Int) -> Unit = {},
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var scope by remember { mutableStateOf(SearchScope.ALL) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val yearOccasions = remember(today.year, hijriOffsetDays) {
        val list = mutableListOf<Triple<CalendarDate, String, Boolean>>()
        for (m in 1..12) {
            val len = TripleCalendar.jalaliMonthLength(today.year, m)
            for (d in 1..len) {
                val cd = CalendarDate(today.year, m, d)
                val info = TripleCalendar.getTripleInfo(cd, hijriOffsetDays)
                val occs = PersianOccasions.getOccasions(info.jalali, info.hijri)
                occs.forEach { occ ->
                    list.add(Triple(cd, occ.title, occ.isHoliday))
                }
            }
        }
        list
    }

    val results = remember(query, scope, tasks, labels, notebooks, projects, covenants, muraqabahNotes, yearOccasions) {
        val q = query.trim()
        val out = mutableListOf<SearchResultItem>()

        if (scope == SearchScope.ALL || scope == SearchScope.SETTINGS) {
            val settingsIndex = listOf(
                Triple("تم و رنگ‌بندی برنامه", "ظاهر، پیش‌تنظیم، رنگ، پالت، روشن، تاریک، شب، روز", 0),
                Triple("گرمی سطوح و تراکم چیدمان", "گرم، سرد، خنثی، دنج، متعادل، فشرده، کارت، فاصله", 0),
                Triple("تصویر پس‌زمینه سربرگ امروز", "عکس، گالری، برش، کراپ، منظره، والپیپر، تیرگی، لایه", 0),
                Triple("حرکت ملایم پس‌زمینه سربرگ", "انیمیشن، متحرک، ثابت، خاموش", 0),
                Triple("فونت و اندازه متن", "قلم، اندازه، ریز، درشت، مقیاس، وزیرمتن", 0),
                Triple("نام و شعار صفحه امروز", "سلام، نام، لقب، شعار", 0),
                Triple("ترتیب بخش‌های صفحه امروز", "چیدمان، نمایش، جابه‌جایی، مرتب‌سازی، کار عمیق، پروژه‌ها", 0),
                Triple("صفحه شروع برنامه", "شروع، تب پیش‌فرض، امروز، تقویم، آمار، خودنگار", 0),
                Triple("اعلان‌ها و صدا", "نوتیف، یادآور، صدا، تیک، ویبره، تست اعلان، سکوت", 1),
                Triple("جملات معنوی روزانه", "سخن، جمله، امام، شهید، معنوی، تصادفی، بسته", 1),
                Triple("جملات انگیزشی شخصی", "انگیزشی، دلخواه، نقل‌قول، افزودن جمله", 1),
                Triple("اوقات شرعی و شهر", "نماز، اذان، صبح، ظهر، غروب، مغرب، نیمه‌شب، افق، شهر", 2),
                Triple("تنظیم اختلاف روز قمری", "قمری، هلال، هجری، اختلاف", 2),
                Triple("قفل برنامه و امنیت", "رمز، پین، قفل، خصوصی، یادداشت، خودنگار، اثر انگشت", 2),
                Triple("پشتیبان‌گیری و بازیابی", "بکاپ، پشتیبان، بازیابی، ذخیره، اکسل، json، فایل", 2),
                Triple("تقویم بانوان و راهنمای شروع", "بانوان، چرخه، تور، راهنما، آموزش", 2)
            )
            settingsIndex.forEachIndexed { idx, (title, keywords, tabIdx) ->
                if (q.isEmpty() || title.contains(q, true) || keywords.contains(q, true)) {
                    out.add(
                        SearchResultItem(
                            id = "setting_$idx",
                            scope = SearchScope.SETTINGS,
                            title = title,
                            subtitle = when (tabIdx) { 0 -> "تنظیمات ← ظاهر"; 1 -> "تنظیمات ← اعلان و جملات"; else -> "تنظیمات ← ابزار و امنیت" },
                            badge = "تنظیمات",
                            badgeColor = Color(0xFF475569),
                            icon = Icons.Default.Settings,
                            settingsTab = tabIdx
                        )
                    )
                }
            }
        }

        if (scope == SearchScope.ALL || scope == SearchScope.TASKS) {
            tasks.filter { t ->
                val lbl = t.labelId?.let { id -> labels.find { it.id == id }?.name }.orEmpty()
                q.isEmpty() || t.title.contains(q, true) || t.note.contains(q, true) || lbl.contains(q, true)
            }.take(40).forEach { t ->
                val d = CalendarDate.fromKey(t.startDateKey)
                val lbl = t.labelId?.let { id -> labels.find { it.id == id } }
                out.add(
                    SearchResultItem(
                        id = "task_${t.id}",
                        scope = SearchScope.TASKS,
                        title = t.title,
                        subtitle = listOfNotNull(d?.let { TripleCalendar.formatJalaliShort(it) }, t.note.takeIf { it.isNotBlank() }).joinToString(" • "),
                        badge = lbl?.name ?: "کار",
                        badgeColor = lbl?.let { Color(it.colorHex) } ?: Color(0xFF0F766E),
                        icon = Icons.Default.TaskAlt,
                        task = t
                    )
                )
            }
        }

        if (scope == SearchScope.ALL || scope == SearchScope.NOTEBOOKS) {
            notebooks.filter { nb ->
                q.isEmpty() || nb.title.contains(q, true) || nb.content.contains(q, true)
            }.take(30).forEach { nb ->
                out.add(
                    SearchResultItem(
                        id = "nb_${nb.id}",
                        scope = SearchScope.NOTEBOOKS,
                        title = nb.title.ifBlank { "یادداشت بدون عنوان" },
                        subtitle = nb.content.ifBlank { "بدون متن" },
                        badge = "یادداشت",
                        badgeColor = Color(nb.colorHex),
                        icon = Icons.Default.MenuBook
                    )
                )
            }
        }

        if (scope == SearchScope.ALL || scope == SearchScope.OCCASIONS) {
            yearOccasions.filter { (_, title, _) ->
                q.isEmpty() || title.contains(q, true)
            }.take(40).forEach { (cd, title, isHoliday) ->
                out.add(
                    SearchResultItem(
                        id = "occ_${cd.toKey()}_$title",
                        scope = SearchScope.OCCASIONS,
                        title = title,
                        subtitle = TripleCalendar.formatJalaliFull(cd),
                        badge = if (isHoliday) "تعطیل رسمی" else "مناسبت",
                        badgeColor = if (isHoliday) Color(0xFFDC2626) else Color(0xFF2563EB),
                        icon = Icons.Default.Event,
                        jumpDate = cd
                    )
                )
            }
        }

        if (scope == SearchScope.ALL || scope == SearchScope.PROJECTS) {
            projects.filter { p ->
                q.isEmpty() || p.title.contains(q, true)
            }.take(30).forEach { p ->
                out.add(
                    SearchResultItem(
                        id = "proj_${p.id}",
                        scope = SearchScope.PROJECTS,
                        title = p.title,
                        subtitle = "${TripleCalendar.toPersianDigits(p.currentProgress)} از ${TripleCalendar.toPersianDigits(p.totalTarget)} ${p.unit.labelFa} (${TripleCalendar.toPersianDigits(p.percent)}٪)",
                        badge = if (p.isActive) "پروژه فعال" else "متوقف",
                        badgeColor = Color(0xFF7C3AED),
                        icon = Icons.Default.Flag
                    )
                )
            }
        }

        if (scope == SearchScope.ALL || scope == SearchScope.KHODNEGAR) {
            covenants.filter { c ->
                q.isEmpty() || c.title.contains(q, true) || c.description.contains(q, true) || c.muaqabahTitle.contains(q, true)
            }.take(30).forEach { c ->
                out.add(
                    SearchResultItem(
                        id = "cov_${c.id}",
                        scope = SearchScope.KHODNEGAR,
                        title = c.title,
                        subtitle = c.description.ifBlank { c.type.labelFa },
                        badge = "عهد خودنگار",
                        badgeColor = Color(0xFFD97706),
                        icon = Icons.Default.SelfImprovement
                    )
                )
            }
            muraqabahNotes.filter { n ->
                q.isEmpty() || n.text.contains(q, true)
            }.take(25).forEach { n ->
                val d = CalendarDate.fromKey(n.dateKey)
                out.add(
                    SearchResultItem(
                        id = "mur_${n.id}",
                        scope = SearchScope.KHODNEGAR,
                        title = n.text,
                        subtitle = "${d?.let { TripleCalendar.formatJalaliShort(it) } ?: n.dateKey} • ${TripleCalendar.toPersianDigits(n.timeText)}",
                        badge = "مراقبه",
                        badgeColor = Color(0xFF0284C7),
                        icon = Icons.Default.Visibility
                    )
                )
            }
        }

        out
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .heightIn(min = 460.dp, max = 680.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        })
                    },
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("جستجوی پیشرفته سراسری", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "بستن")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("جستجو بین کارها، یادداشت‌ها، مناسبت‌ها، عهدها...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "پاک کردن")
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() }),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SearchScope.entries.forEach { sc ->
                            FilterChip(
                                selected = scope == sc,
                                onClick = { scope = sc },
                                label = { Text(sc.labelFa, fontSize = 12.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (results.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Text("نتیجه‌ای پیدا نشد", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(results, key = { it.id }) { item ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            when {
                                                item.task != null -> {
                                                    onDismiss()
                                                    onSelectTask(item.task)
                                                }
                                                item.jumpDate != null -> {
                                                    onDismiss()
                                                    onJumpToDate(item.jumpDate)
                                                }
                                                item.scope == SearchScope.KHODNEGAR -> {
                                                    onDismiss()
                                                    onOpenKhodNegar()
                                                }
                                                item.scope == SearchScope.SETTINGS && item.settingsTab != null -> {
                                                    onDismiss()
                                                    onOpenSettingsTab(item.settingsTab)
                                                }
                                            }
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(item.badgeColor.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(item.icon, contentDescription = null, tint = item.badgeColor, modifier = Modifier.size(18.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            if (item.subtitle.isNotBlank()) {
                                                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(item.badgeColor.copy(alpha = 0.12f))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(item.badge, fontSize = 10.sp, color = item.badgeColor, fontWeight = FontWeight.Bold)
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
