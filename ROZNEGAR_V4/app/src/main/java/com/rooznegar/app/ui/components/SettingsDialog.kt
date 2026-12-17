package com.rooznegar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import android.app.TimePickerDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rooznegar.app.calendar.PrayerTimesCalculator
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.AppSettings
import com.rooznegar.app.model.AppFontStyle
import com.rooznegar.app.model.AppVisualPreset
import com.rooznegar.app.model.ThemeMode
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
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onStartTour: () -> Unit,
    onOpenPrayerSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var newQuote by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var editingTimeTarget by remember { mutableStateOf<Pair<String, Int>?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .heightIn(min = 480.dp, max = 680.dp)
                    .pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus(); keyboardController?.hide() }) },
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
                        Column {
                            Text("تنظیمات روزنگار", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("نسخه ۱۰.۰ طلایی • بنتو مونوکروم", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "بستن")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("ظاهر", "اعلان و جملات", "تقویم و صدا").forEachIndexed { idx, title ->
                                val active = selectedTab == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) MaterialTheme.colorScheme.surface else Color.Transparent)
                                        .clickable { selectedTab = idx }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = title,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (selectedTab) {
                            0 -> {
                                // Live minimal preview card
                                val previewCorner = settings.cardCornerDp.dp
                                val previewContainer = when (settings.cardStyle) {
                                    CardVisualStyle.TINTED -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val previewBorder = when (settings.cardStyle) {
                                    CardVisualStyle.BORDERED -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                    CardVisualStyle.TINTED -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                    CardVisualStyle.ELEVATED -> null
                                }
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(previewCorner),
                                    border = previewBorder,
                                    colors = CardDefaults.cardColors(containerColor = previewContainer),
                                    elevation = CardDefaults.cardElevation(if (settings.cardStyle == CardVisualStyle.ELEVATED) 4.dp else 0.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(
                                                modifier = Modifier.size(20.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                            }
                                            Column {
                                                Text("پیش‌نمایش زنده ظاهر کارت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                                Text("پالت ${settings.themePalette.labelFa} • ${settings.cardStyle.labelFa}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }

                                Text("پوسته‌های آماده یک‌لمسی", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                AppVisualPreset.entries.chunked(2).forEach { rowPresets ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        rowPresets.forEach { pr ->
                                            val sel = settings.visualPreset == pr
                                            Surface(
                                                onClick = {
                                                    val next = when (pr) {
                                                        AppVisualPreset.MONOCHROME_SOFT -> settings.copy(
                                                            visualPreset = pr,
                                                            themePalette = AppThemePalette.CHARCOAL,
                                                            themeMode = ThemeMode.LIGHT,
                                                            darkMode = false,
                                                            cardStyle = CardVisualStyle.ELEVATED,
                                                            cardCornerDp = 20
                                                        )
                                                        AppVisualPreset.EMERALD_CALM -> settings.copy(
                                                            visualPreset = pr,
                                                            themePalette = AppThemePalette.EMERALD,
                                                            themeMode = ThemeMode.LIGHT,
                                                            darkMode = false,
                                                            cardStyle = CardVisualStyle.ELEVATED,
                                                            cardCornerDp = 18
                                                        )
                                                        AppVisualPreset.WARM_PAPER -> settings.copy(
                                                            visualPreset = pr,
                                                            themePalette = AppThemePalette.WARM_SAND,
                                                            themeMode = ThemeMode.LIGHT,
                                                            darkMode = false,
                                                            cardStyle = CardVisualStyle.BORDERED,
                                                            cardCornerDp = 16
                                                        )
                                                        AppVisualPreset.DEEP_NIGHT -> settings.copy(
                                                            visualPreset = pr,
                                                            themePalette = AppThemePalette.CHARCOAL,
                                                            themeMode = ThemeMode.DARK,
                                                            darkMode = true,
                                                            cardStyle = CardVisualStyle.ELEVATED,
                                                            cardCornerDp = 20
                                                        )
                                                    }
                                                    onUpdateSettings(next)
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                                border = if (sel) BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary) else null,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
                                                    Text(pr.labelFa, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                                    Text(pr.descFa, fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                }

                                Text("حالت روشنایی", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ThemeMode.entries.forEach { tm ->
                                        FilterChip(
                                            selected = settings.themeMode == tm,
                                            onClick = { onUpdateSettings(settings.copy(themeMode = tm, darkMode = tm == ThemeMode.DARK)) },
                                            label = { Text(tm.labelFa, fontSize = 11.sp) }
                                        )
                                    }
                                }

                                HorizontalDivider()

                                Text("شخصی‌سازی صفحه امروز", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                OutlinedTextField(
                                    value = settings.userName,
                                    onValueChange = { onUpdateSettings(settings.copy(userName = it)) },
                                    label = { Text("نام یا لقب من (برای سلام امروز)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = settings.dailyMotto,
                                    onValueChange = { onUpdateSettings(settings.copy(dailyMotto = it)) },
                                    label = { Text("شعار کوتاه دلخواه (اختیاری)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("صفحه شروع برنامه", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(0 to "امروز", 2 to "خودنگار", 1 to "تقویم", 3 to "آمار").forEach { (tabId, lbl) ->
                                        FilterChip(
                                            selected = settings.startTab == tabId,
                                            onClick = { onUpdateSettings(settings.copy(startTab = tabId)) },
                                            label = { Text(lbl, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                Text("نمایش و ترتیب بخش‌های صفحه امروز", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                val orderedSections = remember(settings.todaySectionOrder) {
                                    val base = settings.todaySectionOrder.filter { it in com.rooznegar.app.model.DEFAULT_TODAY_SECTION_ORDER }.toMutableList()
                                    com.rooznegar.app.model.DEFAULT_TODAY_SECTION_ORDER.forEach { if (it !in base) base.add(it) }
                                    base
                                }
                                orderedSections.forEachIndexed { idx, key ->
                                    val moveSection: (Int) -> Unit = { dir ->
                                        val targetIdx = idx + dir
                                        if (targetIdx in orderedSections.indices) {
                                            val next = orderedSections.toMutableList()
                                            val tmp = next[idx]
                                            next[idx] = next[targetIdx]
                                            next[targetIdx] = tmp
                                            onUpdateSettings(settings.copy(todaySectionOrder = next))
                                        }
                                    }
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = { moveSection(-1) },
                                                        enabled = idx > 0,
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "بالا", modifier = Modifier.size(18.dp))
                                                    }
                                                    IconButton(
                                                        onClick = { moveSection(1) },
                                                        enabled = idx < orderedSections.lastIndex,
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "پایین", modifier = Modifier.size(18.dp))
                                                    }
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        when (key) {
                                                            "seven_day" -> "نوار تقویم ۷روزه"
                                                            "prayers" -> "نماز و اوقات شرعی"
                                                            "deep_work" -> "کارت کار عمیق"
                                                            "projects" -> "کارت پروژه‌های فعال"
                                                            else -> "ردیف حال روزانه"
                                                        },
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                                when (key) {
                                                    "seven_day" -> Switch(checked = settings.showSevenDayStrip, onCheckedChange = { onUpdateSettings(settings.copy(showSevenDayStrip = it)) })
                                                    "deep_work" -> Switch(checked = settings.showDeepWorkCard, onCheckedChange = { onUpdateSettings(settings.copy(showDeepWorkCard = it)) })
                                                    "projects" -> Switch(checked = settings.showProjectsCard, onCheckedChange = { onUpdateSettings(settings.copy(showProjectsCard = it)) })
                                                    "mood" -> Switch(checked = settings.showMoodRow, onCheckedChange = { onUpdateSettings(settings.copy(showMoodRow = it)) })
                                                    else -> Spacer(modifier = Modifier.width(4.dp))
                                                }
                                            }
                                            if (key == "prayers") {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                SettingSwitchRow("ردیف نمازهای پنج‌گانه", "ثبت سریع یک‌لمسی نماز", settings.showDailyPrayersRow) { onUpdateSettings(settings.copy(showDailyPrayersRow = it)) }
                                                SettingSwitchRow("نوار اوقات شرعی", "نمایش ۶ زمان شرعی و شمارش معکوس", settings.showPrayerTimesBar) { onUpdateSettings(settings.copy(showPrayerTimesBar = it)) }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider()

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

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("انحنای گوشه کارت‌ها و پیام‌ها", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("${TripleCalendar.toPersianDigits(settings.cardCornerDp)} dp", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                Slider(
                                    value = settings.cardCornerDp.toFloat(),
                                    onValueChange = { onUpdateSettings(settings.copy(cardCornerDp = it.toInt())) },
                                    valueRange = 4f..28f,
                                    steps = 5
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(8 to "تیز", 14 to "ملایم", 18 to "متعادل", 24 to "گرد").forEach { (dpVal, label) ->
                                        FilterChip(
                                            selected = settings.cardCornerDp == dpVal,
                                            onClick = { onUpdateSettings(settings.copy(cardCornerDp = dpVal)) },
                                            label = { Text(label, fontSize = 11.sp) }
                                        )
                                    }
                                }

                                Text("سبک فونت و تایپوگرافی", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                AppFontStyle.entries.chunked(2).forEach { rowFonts ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        rowFonts.forEach { fs ->
                                            val sel = settings.fontStyle == fs
                                            Surface(
                                                onClick = { onUpdateSettings(settings.copy(fontStyle = fs)) },
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (sel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                                border = if (sel) BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary) else null,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                                    Text(fs.labelFa, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                                    Text(fs.descFa, fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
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
                                    title = "اعلان وظایف",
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

                                val city = PrayerTimesCalculator.cityById(settings.prayerCityId)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("اوقات شرعی و اعلان اذان", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Text(
                                            "افق ${city.nameFa} • ${if (settings.prayerNotifEnabled) "فعال" else "غیرفعال"}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onDismiss(); onOpenPrayerSettings() },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) { Text("تنظیم", fontSize = 12.sp) }
                                }

                                HorizontalDivider()

                                SettingSwitchRow(
                                    title = "یادآور شبانه بررسی روز",
                                    subtitle = "چند دقیقه وقت بذار و امروز رو بررسی کن",
                                    checked = settings.dailyReviewNotifEnabled,
                                    onCheckedChange = { onUpdateSettings(settings.copy(dailyReviewNotifEnabled = it)) }
                                )
                                if (settings.dailyReviewNotifEnabled) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("ساعت ارسال:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        OutlinedButton(
                                            onClick = { editingTimeTarget = "DAILY_REVIEW" to 0 },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                TripleCalendar.toPersianDigits("%02d:%02d".format(settings.dailyReviewNotifHour, settings.dailyReviewNotifMinute)),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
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
                                    Text("ساعت ارسال (اختیاری؛ در صورت تغییر ندادن خودکار تقسیم می‌شود):", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                    title = "اعلان جملات شخصی",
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
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboardController?.hide() }),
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

                                HorizontalDivider()

                                Text("سالنماهای مناسبت‌های تقویم", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    "سالنمای رسمی همیشه فعال است؛ سایر سالنماها در همان کشوی مناسبت‌ها اضافه می‌شوند.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                SettingSwitchRow(
                                    title = "سالنمای مناسبت‌های جهانی",
                                    subtitle = "روزهای جهانی مانند آب، محیط زیست، کتاب و...",
                                    checked = settings.showGlobalOccasions,
                                    onCheckedChange = { onUpdateSettings(settings.copy(showGlobalOccasions = it)) }
                                )
                                SettingSwitchRow(
                                    title = "سالنمای انقلاب اسلامی ایران",
                                    subtitle = "رویدادهای تاریخی انقلاب، دهه فجر و...",
                                    checked = settings.showRevolutionOccasions,
                                    onCheckedChange = { onUpdateSettings(settings.copy(showRevolutionOccasions = it)) }
                                )

                                HorizontalDivider()

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                        Text("پشتیبان‌گیری و بازیابی", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "تمام کارها، نمازها، پروژه‌ها و عهدهای خودنگار را در یک فایل ذخیره یا بازیابی کنید.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = onExportBackup,
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp)
                                            ) { Text("ذخیره پشتیبان", fontSize = 12.sp) }
                                            Button(
                                                onClick = onImportBackup,
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp)
                                            ) { Text("بازیابی فایل", fontSize = 12.sp) }
                                        }
                                    }
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("تور راهنمای برنامه", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("مرور گام‌به‌گام بخش‌های روزنگار", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Button(
                                            onClick = { onDismiss(); onStartTour() },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) { Text("شروع راهنما", fontSize = 12.sp) }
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
    }

    if (editingTimeTarget != null) {
        val context = LocalContext.current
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
            "DAILY_REVIEW" -> settings.dailyReviewNotifHour to settings.dailyReviewNotifMinute
            else -> 12 to 0
        }
        LaunchedEffect(editingTimeTarget) {
            val dlg = TimePickerDialog(
                context,
                { _, pickedHour, pickedMin ->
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
                        "DAILY_REVIEW" -> {
                            onUpdateSettings(settings.copy(dailyReviewNotifHour = pickedHour, dailyReviewNotifMinute = pickedMin))
                        }
                    }
                    editingTimeTarget = null
                },
                initialPair.first,
                initialPair.second,
                true
            )
            dlg.setOnDismissListener { editingTimeTarget = null }
            dlg.show()
        }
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
