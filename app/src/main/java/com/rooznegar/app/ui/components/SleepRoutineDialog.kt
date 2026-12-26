package com.rooznegar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rooznegar.app.calendar.DailyPrayerTimes
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.SleepSettings
import com.rooznegar.app.ui.theme.AmiriFamily
import com.rooznegar.app.ui.theme.NotoNaskhFamily

data class BedtimeDeedDef(val id: String, val titleFa: String, val descFa: String, val hasTasbihatCounter: Boolean = false, val opensMuhasabah: Boolean = false)
data class BedtimeDhikrDef(val id: String, val titleFa: String, val repeatCount: Int, val arabic: String, val translationFa: String, val noteFa: String = "")

val BEDTIME_DEED_CATALOG = listOf(
    BedtimeDeedDef("brush", "مسواک زدن", "بهداشت دهان و شادابی صبحگاه"),
    BedtimeDeedDef("wudu", "وضو گرفتن", "طهارت و آرامش قلب پیش از خواب"),
    BedtimeDeedDef("muhasabah", "محاسبه شبانه", "مرور کوتاه کارها و عهدهای امروز", opensMuhasabah = true),
    BedtimeDeedDef("tasbihat", "تسبیحات حضرت زهرا (س)", "۳۴ الله‌اکبر • ۳۳ الحمدلله • ۳۳ سبحان‌الله", hasTasbihatCounter = true)
)

val BEDTIME_DHIKR_CATALOG = listOf(
    BedtimeDhikrDef(
        "tawhid3",
        "سه مرتبه سوره توحید",
        3,
        "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ",
        "بگو: او خدای یکتاست؛ خدای بی‌نیاز؛ نه زاده است و نه زاده شده؛ و هیچ‌کس همتای او نیست."
    ),
    BedtimeDhikrDef(
        "takathur",
        "سوره تکاثر",
        1,
        "أَلْهَاكُمُ التَّكَاثُرُ ۝ حَتَّىٰ زُرْتُمُ الْمَقَابِرَ ۝ كَلَّا سَوْفَ تَعْلَمُونَ ۝ ثُمَّ كَلَّا سَوْفَ تَعْلَمُونَ ۝ كَلَّا لَوْ تَعْلَمُونَ عِلْمَ الْيَقِينِ ۝ لَتَرَوُنَّ الْجَحِيمَ ۝ ثُمَّ لَتَرَوُنَّهَا عَيْنَ الْيَقِينِ ۝ ثُمَّ لَتُسْأَلُنَّ يَوْمَئِذٍ عَنِ النَّعِيمِ",
        "افزون‌طلبی شما را به خود مشغول کرد، تا آنجا که به دیدار گورها رفتید. چنین نیست، به‌زودی خواهید دانست؛ باز هم چنین نیست، به‌زودی خواهید دانست. چنین نیست، اگر به علم‌الیقین می‌دانستید، بی‌تردید دوزخ را خواهید دید؛ سپس آن را به عین‌الیقین خواهید دید؛ سپس در آن روز از نعمت‌ها بازخواست خواهید شد."
    ),
    BedtimeDhikrDef(
        "ayatul_kursi",
        "آیت‌الکرسی",
        1,
        "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ ۝ لَا إِكْرَاهَ فِي الدِّينِ ۖ قَدْ تَبَيَّنَ الرُّشْدُ مِنَ الْغَيِّ ۚ فَمَنْ يَكْفُرْ بِالطَّاغُوتِ وَيُؤْمِنْ بِاللَّهِ فَقَدِ اسْتَمْسَكَ بِالْعُرْوَةِ الْوُثْقَىٰ لَا انْفِصَامَ لَهَا ۗ وَاللَّهُ سَمِيعٌ عَلِيمٌ ۝ اللَّهُ وَلِيُّ الَّذِينَ آمَنُوا يُخْرِجُهُمْ مِنَ الظُّلُمَاتِ إِلَى النُّورِ ۖ وَالَّذِينَ كَفَرُوا أَوْلِيَاؤُهُمُ الطَّاغُوتُ يُخْرِجُونَهُمْ مِنَ النُّورِ إِلَى الظُّلُمَاتِ ۗ أُولَٰئِكَ أَصْحَابُ النَّارِ ۖ هُمْ فِيهَا خَالِدُونَ",
        "خداوند است که معبودی جز او نیست، زنده و پاینده است؛ نه چرت او را فرا می‌گیرد و نه خواب. آنچه در آسمان‌ها و زمین است از آنِ اوست. کیست آن که جز به اذن او در نزدش شفاعت کند؟ آنچه پیش رو و پشت سر آنان است می‌داند، و به چیزی از علم او احاطه نمی‌یابند مگر به آنچه او خواهد. کرسی او آسمان‌ها و زمین را در بر گرفته و نگهداری آن دو بر او دشوار نیست، و او بلندمرتبه و بزرگ است. در دین هیچ اجباری نیست؛ بی‌تردید راه هدایت از گمراهی آشکار شده است. پس هر کس به طاغوت کفر ورزد و به خدا ایمان آورد، به دستاویز استواری چنگ زده که گسستنی برایش نیست، و خدا شنوا و داناست. خداوند سرپرست کسانی است که ایمان آورده‌اند؛ آنان را از تاریکی‌ها به سوی نور بیرون می‌برد. و کسانی که کفر ورزیدند سرپرستانشان طاغوتند که آنان را از نور به سوی تاریکی‌ها بیرون می‌برند؛ آنان اهل آتشند و در آن جاودانه‌اند."
    ),
    BedtimeDhikrDef(
        "forgive3",
        "دعای آمرزش (۳ مرتبه)",
        3,
        "الْحَمْدُ لِلَّهِ الَّذِي عَلَا فَقَهَرَ، وَالْحَمْدُ لِلَّهِ الَّذِي بَطَنَ فَخَبَرَ، وَالْحَمْدُ لِلَّهِ الَّذِي مَلَكَ فَقَدَرَ، وَالْحَمْدُ لِلَّهِ الَّذِي يُحْيِي الْمَوْتَىٰ وَيُمِيتُ الْأَحْيَاءَ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
        "خدا را ستایش که برتر شد و چیره گشت، و باطن شد و آگاه گشت، و مالک شد و توانا گشت، و مردگان را زنده می‌کند و زندگان را می‌میراند و او بر هر کاری تواناست.",
        noteFa = "پاک شدن از گناهان مانند روز ولادت"
    ),
    BedtimeDhikrDef(
        "kahf_last",
        "آیه آخر سوره کهف",
        1,
        "قُلْ إِنَّمَا أَنَا بَشَرٌ مِثْلُكُمْ يُوحَىٰ إِلَيَّ أَنَّمَا إِلَٰهُكُمْ إِلَٰهٌ وَاحِدٌ ۖ فَمَنْ كَانَ يَرْجُو لِقَاءَ رَبِّهِ فَلْيَعْمَلْ عَمَلًا صَالِحًا وَلَا يُشْرِكْ بِعِبَادَةِ رَبِّهِ أَحَدًا",
        "بگو جز این نیست که من بشری چون شمایم و بر من وحی می‌شود که معبود شما یکی است؛ پس هر که امید دیدار پروردگارش را دارد باید کار نیک انجام دهد و کسی را شریک عبادت او نکند.",
        noteFa = "برای بیدار شدن به‌موقع نماز شب"
    ),
    BedtimeDhikrDef(
        "sleep_dua",
        "دعای پیش از خواب",
        1,
        "بِسْمِ اللَّهِ وَضَعْتُ جَنْبِي لِلَّهِ، عَلَى مِلَّةِ إِبْرَاهِيمَ وَدِينِ مُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَآلِهِ وَوِلَايَةِ مَنِ افْتَرَضَ اللَّهُ طَاعَتَهُ، مَا شَاءَ اللَّهُ كَانَ وَمَا لَمْ يَشَأْ لَمْ يَكُنْ",
        "به نام خدا پهلویم را برای خدا بر زمین گذاشتم، بر آیین ابراهیم و دین محمد (ص) و ولایت کسی که خدا اطاعتش را واجب کرد؛ هر چه خدا خواهد شود و هر چه نخواهد نشود.",
        noteFa = "روایت از امیر مؤمنان (ع)؛ دست راست زیر گونه راست"
    ),
    BedtimeDhikrDef(
        "ihtilam",
        "دعای ایمنی از احتلام و خواب بد",
        1,
        "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْاحْتِلَامِ، وَمِنْ سُوءِ الْأَحْلَامِ، وَمِنْ أَنْ يَتَلَاعَبَ بِيَ الشَّيْطَانُ فِي الْيَقَظَةِ وَالْمَنَامِ",
        "خدایا به تو پناه می‌برم از احتلام و از خواب‌های ناخوشایند و از اینکه شیطان در بیداری و خواب مرا به بازی گیرد."
    )
)

fun computeSleepTimes(sleep: SleepSettings, prayerTimes: DailyPrayerTimes): Pair<Int, Int> {
    // Returns Pair(bedMinutesOfDay, wakeMinutesOfDay) in 0..1439
    val total = (sleep.targetSleepMinutes + sleep.onsetMinutes).coerceAtLeast(180)
    return if (sleep.calcMode == "BY_WAKE") {
        val baseWake = when (sleep.wakeAnchor) {
            "FAJR" -> prayerTimes.fajrMinutes + sleep.wakeOffsetMinutes
            "SUNRISE" -> prayerTimes.sunriseMinutes + sleep.wakeOffsetMinutes
            else -> sleep.manualWakeHour * 60 + sleep.manualWakeMinute
        }
        val wake = ((baseWake % 1440) + 1440) % 1440
        val bed = (((wake - total) % 1440) + 1440) % 1440
        bed to wake
    } else {
        val bed = (((sleep.manualBedHour * 60 + sleep.manualBedMinute) % 1440) + 1440) % 1440
        val wake = (((bed + total) % 1440) + 1440) % 1440
        bed to wake
    }
}

fun formatHmFa(minOfDay: Int): String {
    val norm = ((minOfDay % 1440) + 1440) % 1440
    val h = norm / 60
    val m = norm % 60
    return TripleCalendar.toPersianDigits(String.format("%02d:%02d", h, m))
}

@Composable
fun SleepRoutineDialog(
    sleepSettings: SleepSettings,
    prayerTimes: DailyPrayerTimes,
    todayKey: String,
    initialTab: Int = 1,
    onUpdateSleep: (SleepSettings) -> Unit,
    onAddDeedToToday: (String) -> Unit,
    onAddDeedAsCovenant: (String) -> Unit,
    linkedTodayTitles: Set<String> = emptySet(),
    linkedCovenantTitles: Set<String> = emptySet(),
    onRemoveDeedFromToday: (String) -> Unit = {},
    onRemoveDeedFromCovenant: (String) -> Unit = {},
    onToggleDeedSynced: (String, Boolean) -> Unit = { _, _ -> },
    onOpenMuhasabah: () -> Unit,
    onDismiss: () -> Unit
) {
    var tab by remember { mutableIntStateOf(initialTab) }
    var showDhikrTranslation by remember { mutableStateOf(false) }
    var showCustomize by remember { mutableStateOf(false) }
    var showScientificGuide by remember { mutableStateOf(false) }
    var expandedDhikrId by remember { mutableStateOf<String?>(null) }
    var tasbihatCount by remember { mutableIntStateOf(0) }
    val dhikrCounters = remember { mutableStateMapOf<String, Int>() }

    // Reset daily checkmarks if date rolled over
    val effectiveDeedsDone = if (sleepSettings.deedsDateKey == todayKey) sleepSettings.completedDeedsToday else emptySet()
    val effectiveDhikrDone = if (sleepSettings.deedsDateKey == todayKey) sleepSettings.completedDhikrToday else emptySet()

    val (bedMin, wakeMin) = remember(sleepSettings, prayerTimes) { computeSleepTimes(sleepSettings, prayerTimes) }
    val sleepHours = sleepSettings.targetSleepMinutes / 60
    val sleepRem = sleepSettings.targetSleepMinutes % 60
    val cycles = sleepSettings.targetSleepMinutes / 90f

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.ArrowForward, contentDescription = "بازگشت")
                                }
                                Column {
                                    Text("خواب و اعمال شبانه", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("برنامه‌ریزی بر اساس چرخه‌های خواب و اوقات شرعی", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        TabRow(selectedTabIndex = tab) {
                            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("محاسبه زمان خواب", fontSize = 12.sp) })
                            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("اعمال و اذکار", fontSize = 12.sp) })
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (tab == 0) {
                        // Result Hero Card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        if (sleepSettings.calcMode == "BY_WAKE") "زمان پیشنهادی خواب امشب" else "زمان پیشنهادی بیداری",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        formatHmFa(if (sleepSettings.calcMode == "BY_WAKE") bedMin else wakeMin),
                                        color = Color.White,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "مدت: ${TripleCalendar.toPersianDigits(sleepHours)} ساعت و ${TripleCalendar.toPersianDigits(sleepRem)} دقیقه (+${TripleCalendar.toPersianDigits(sleepSettings.onsetMinutes)} دقیقه به خواب رفتن)",
                                        color = Color.White.copy(alpha = 0.82f),
                                        fontSize = 10.5.sp
                                    )
                                }
                                Icon(Icons.Default.Bedtime, null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(38.dp))
                            }
                        }

                        // Mode switch
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = sleepSettings.calcMode == "BY_WAKE",
                                onClick = { onUpdateSleep(sleepSettings.copy(calcMode = "BY_WAKE")) },
                                label = { Text("بر اساس ساعت بیداری", fontSize = 11.5.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = sleepSettings.calcMode == "BY_BED",
                                onClick = { onUpdateSleep(sleepSettings.copy(calcMode = "BY_BED")) },
                                label = { Text("بر اساس ساعت خواب", fontSize = 11.5.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Duration & cycles
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("میزان خواب هدف", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    TextButton(onClick = { showScientificGuide = !showScientificGuide }) {
                                        Text(if (showScientificGuide) "بستن راهنمای علمی" else "راهنمای علمی خواب", fontSize = 11.sp)
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(270 to "۴.۵ ساعت", 360 to "۶ ساعت", 450 to "۷.۵ ساعت", 540 to "۹ ساعت").forEach { (mins, lbl) ->
                                        FilterChip(
                                            selected = sleepSettings.targetSleepMinutes == mins,
                                            onClick = { onUpdateSleep(sleepSettings.copy(targetSleepMinutes = mins)) },
                                            label = { Text(lbl, fontSize = 10.5.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { onUpdateSleep(sleepSettings.copy(targetSleepMinutes = (sleepSettings.targetSleepMinutes - 15).coerceAtLeast(180))) }) {
                                        Icon(Icons.Default.RemoveCircleOutline, null)
                                    }
                                    Text(
                                        "${TripleCalendar.toPersianDigits(sleepHours)}:${TripleCalendar.toPersianDigits(String.format("%02d", sleepRem))} ساعت  (≈ ${TripleCalendar.toPersianDigits(String.format("%.1f", cycles))} چرخه)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    IconButton(onClick = { onUpdateSleep(sleepSettings.copy(targetSleepMinutes = (sleepSettings.targetSleepMinutes + 15).coerceAtMost(720))) }) {
                                        Icon(Icons.Default.AddCircleOutline, null)
                                    }
                                }

                                if (showScientificGuide) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("چطور خواب استاندارد خود را پیدا کنیم؟", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Text("• هر چرخه کامل خواب حدود ۹۰ دقیقه طول می‌کشد (خواب سبک ← عمیق ← REM). اگر وسط چرخه و در خواب عمیق بیدار شوید، احساس سنگینی و کسالت می‌کنید.", fontSize = 11.sp)
                                            Text("• برای بیداری سرحال‌تر، مضرب‌های ۹۰ دقیقه (مثلاً ۶ یا ۷.۵ ساعت) به‌اضافه حدود ۱۵ دقیقه زمان به خواب رفتن را هدف بگذارید.", fontSize = 11.sp)
                                            Text("• بازه پیشنهادی سنی (مکمل): نوجوانان ۸ تا ۱۰ ساعت، بزرگسالان ۷ تا ۹ ساعت، سالمندان ۷ تا ۸ ساعت. نکته کلیدی این است که با ساعت بیداری ثابت ۱ تا ۲ هفته تست کنید تا ببینید در کدام چرخه پرانرژی‌ترینید.", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }

                        // Wake / Bed anchor picker
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (sleepSettings.calcMode == "BY_WAKE") {
                                    Text("ساعت بیداری", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("FAJR" to "اذان صبح", "SUNRISE" to "طلوع آفتاب", "MANUAL" to "ساعت دستی").forEach { (k, lbl) ->
                                            FilterChip(
                                                selected = sleepSettings.wakeAnchor == k,
                                                onClick = { onUpdateSleep(sleepSettings.copy(wakeAnchor = k)) },
                                                label = { Text(lbl, fontSize = 11.sp) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    if (sleepSettings.wakeAnchor != "MANUAL") {
                                        val refTime = if (sleepSettings.wakeAnchor == "FAJR") prayerTimes.fajrMinutes else prayerTimes.sunriseMinutes
                                        val off = sleepSettings.wakeOffsetMinutes
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { onUpdateSleep(sleepSettings.copy(wakeOffsetMinutes = (off - 5).coerceIn(-120, 120))) }) {
                                                Icon(Icons.Default.RemoveCircleOutline, null)
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                val lbl = when {
                                                    off < 0 -> "${TripleCalendar.toPersianDigits(-off)} دقیقه قبل"
                                                    off > 0 -> "${TripleCalendar.toPersianDigits(off)} دقیقه بعد"
                                                    else -> "دقیقاً سر وقت"
                                                }
                                                Text(lbl, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text("بیداری: ${formatHmFa(refTime + off)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                            }
                                            IconButton(onClick = { onUpdateSleep(sleepSettings.copy(wakeOffsetMinutes = (off + 5).coerceIn(-120, 120))) }) {
                                                Icon(Icons.Default.AddCircleOutline, null)
                                            }
                                        }
                                    } else {
                                        SleekTimeStepper(
                                            hour = sleepSettings.manualWakeHour,
                                            minute = sleepSettings.manualWakeMinute,
                                            onChange = { h, m -> onUpdateSleep(sleepSettings.copy(manualWakeHour = h, manualWakeMinute = m)) }
                                        )
                                    }
                                } else {
                                    Text("ساعت خواب", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    SleekTimeStepper(
                                        hour = sleepSettings.manualBedHour,
                                        minute = sleepSettings.manualBedMinute,
                                        onChange = { h, m -> onUpdateSleep(sleepSettings.copy(manualBedHour = h, manualBedMinute = m)) }
                                    )
                                }
                            }
                        }

                        // Bedtime notification
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("اعلان وقت خواب", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text("با لمس اعلان، مستقیم صفحه اعمال قبل از خواب باز می‌شود.", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(
                                        checked = sleepSettings.bedtimeNotifEnabled,
                                        onCheckedChange = { onUpdateSleep(sleepSettings.copy(bedtimeNotifEnabled = it)) }
                                    )
                                }
                                if (sleepSettings.bedtimeNotifEnabled) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(0 to "سر وقت", 15 to "۱۵ دقیقه قبل", 30 to "۳۰ دقیقه قبل").forEach { (lead, lbl) ->
                                            FilterChip(
                                                selected = sleepSettings.bedtimeNotifLeadMinutes == lead,
                                                onClick = { onUpdateSleep(sleepSettings.copy(bedtimeNotifLeadMinutes = lead)) },
                                                label = { Text(lbl, fontSize = 11.sp) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Tab 1: Customizable Bedtime Deeds & Dhikr
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("اعمال و اذکار قبل از خواب", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            TextButton(onClick = { showCustomize = !showCustomize }) {
                                Icon(Icons.Default.Tune, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (showCustomize) "پایان انتخاب" else "شخصی‌سازی", fontSize = 12.sp)
                            }
                        }

                        if (showCustomize) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("اعمال عملی:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    BEDTIME_DEED_CATALOG.forEach { d ->
                                        val en = d.id in sleepSettings.enabledDeeds
                                        Row(
                                            modifier = Modifier.fillMaxWidth().clickable {
                                                val next = if (en) sleepSettings.enabledDeeds - d.id else sleepSettings.enabledDeeds + d.id
                                                onUpdateSleep(sleepSettings.copy(enabledDeeds = next))
                                            }.padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(checked = en, onCheckedChange = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(d.titleFa, fontSize = 12.5.sp)
                                        }
                                    }
                                    HorizontalDivider(thickness = 0.6.dp)
                                    Text("اذکار و ادعیه:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    BEDTIME_DHIKR_CATALOG.forEach { z ->
                                        val en = z.id in sleepSettings.enabledDhikr
                                        Row(
                                            modifier = Modifier.fillMaxWidth().clickable {
                                                val next = if (en) sleepSettings.enabledDhikr - z.id else sleepSettings.enabledDhikr + z.id
                                                onUpdateSleep(sleepSettings.copy(enabledDhikr = next))
                                            }.padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(checked = en, onCheckedChange = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(z.titleFa, fontSize = 12.5.sp)
                                        }
                                    }
                                }
                            }
                        }

                        val activeDeeds = BEDTIME_DEED_CATALOG.filter { it.id in sleepSettings.enabledDeeds }
                        if (activeDeeds.isNotEmpty()) {
                            Text("اعمال قبل خواب", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary)
                            activeDeeds.forEach { d ->
                                val done = d.id in effectiveDeedsDone
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().clickable {
                                                val nowDone = !done
                                                val nextDone = if (done) effectiveDeedsDone - d.id else effectiveDeedsDone + d.id
                                                onUpdateSleep(sleepSettings.copy(deedsDateKey = todayKey, completedDeedsToday = nextDone))
                                                onToggleDeedSynced(d.titleFa, nowDone)
                                            },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(
                                                    if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                    null,
                                                    tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(d.titleFa, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                                    Text(d.descFa, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            if (d.opensMuhasabah) {
                                                TextButton(onClick = onOpenMuhasabah) { Text("باز کردن", fontSize = 11.sp) }
                                            }
                                        }
                                        if (d.hasTasbihatCounter) {
                                            val stageLabel = when {
                                                tasbihatCount < 34 -> "الله‌اکبر (${TripleCalendar.toPersianDigits(tasbihatCount)}/۳۴)"
                                                tasbihatCount < 67 -> "الحمدلله (${TripleCalendar.toPersianDigits(tasbihatCount - 34)}/۳۳)"
                                                tasbihatCount < 100 -> "سبحان‌الله (${TripleCalendar.toPersianDigits(tasbihatCount - 67)}/۳۳)"
                                                else -> "تکمیل شد!"
                                            }
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Button(
                                                    onClick = {
                                                        if (tasbihatCount < 100) tasbihatCount++
                                                        if (tasbihatCount == 100) {
                                                            onUpdateSleep(sleepSettings.copy(deedsDateKey = todayKey, completedDeedsToday = effectiveDeedsDone + d.id))
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                                                ) { Text(stageLabel, fontSize = 11.5.sp) }
                                                TextButton(onClick = { tasbihatCount = 0 }) { Text("صفر", fontSize = 11.sp) }
                                            }
                                        }
                                        val inToday = d.titleFa.trim() in linkedTodayTitles
                                        val inCov = d.titleFa.trim() in linkedCovenantTitles
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            FilterChip(
                                                selected = inToday,
                                                onClick = {
                                                    if (inToday) onRemoveDeedFromToday(d.titleFa)
                                                    else onAddDeedToToday(d.titleFa)
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        if (inToday) Icons.Default.CheckCircle else Icons.Default.AddCircleOutline,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                },
                                                label = { Text(if (inToday) "در کارهای امروز" else "افزودن به امروز", fontSize = 10.sp) }
                                            )
                                            FilterChip(
                                                selected = inCov,
                                                onClick = {
                                                    if (inCov) onRemoveDeedFromCovenant(d.titleFa)
                                                    else onAddDeedAsCovenant(d.titleFa)
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        if (inCov) Icons.Default.CheckCircle else Icons.Default.AddCircleOutline,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                },
                                                label = { Text(if (inCov) "در مشارطه" else "افزودن به مشارطه", fontSize = 10.sp) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val activeDhikr = BEDTIME_DHIKR_CATALOG.filter { it.id in sleepSettings.enabledDhikr }
                        if (activeDhikr.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("اذکار و ادعیه قبل خواب", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary)
                                FilterChip(
                                    selected = showDhikrTranslation,
                                    onClick = { showDhikrTranslation = !showDhikrTranslation },
                                    label = { Text(if (showDhikrTranslation) "مخفی کردن ترجمه" else "نمایش ترجمه", fontSize = 10.sp) }
                                )
                            }
                            activeDhikr.forEach { z ->
                                val done = z.id in effectiveDhikrDone
                                val expanded = expandedDhikrId == z.id
                                val cnt = dhikrCounters[z.id] ?: 0
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().clickable { expandedDhikrId = if (expanded) null else z.id },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                IconButton(
                                                    onClick = {
                                                        val nowDone = !done
                                                        val nextDone = if (done) effectiveDhikrDone - z.id else effectiveDhikrDone + z.id
                                                        onUpdateSleep(sleepSettings.copy(deedsDateKey = todayKey, completedDhikrToday = nextDone))
                                                        onToggleDeedSynced(z.titleFa, nowDone)
                                                    },
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Icon(
                                                        if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                        null,
                                                        tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Column {
                                                    Text(z.titleFa, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                                    if (z.noteFa.isNotBlank()) Text(z.noteFa, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
                                        }
                                        if (expanded) {
                                            HorizontalDivider(thickness = 0.5.dp)
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f),
                                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    z.arabic,
                                                    fontFamily = AmiriFamily,
                                                    fontSize = 20.sp,
                                                    lineHeight = 42.sp,
                                                    textAlign = TextAlign.Center,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp)
                                                )
                                            }
                                            if (showDhikrTranslation) { Text(z.translationFa, fontSize = 12.sp, lineHeight = 21.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Start) }
                                            if (z.repeatCount > 1) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Button(
                                                        onClick = {
                                                            val next = (cnt + 1).coerceAtMost(z.repeatCount)
                                                            dhikrCounters[z.id] = next
                                                            if (next >= z.repeatCount) {
                                                                onUpdateSleep(sleepSettings.copy(deedsDateKey = todayKey, completedDhikrToday = effectiveDhikrDone + z.id))
                                                            }
                                                        },
                                                        shape = RoundedCornerShape(10.dp),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                                    ) {
                                                        Text("شمارش: ${TripleCalendar.toPersianDigits(cnt)} از ${TripleCalendar.toPersianDigits(z.repeatCount)}", fontSize = 11.5.sp)
                                                    }
                                                    if (cnt > 0) TextButton(onClick = { dhikrCounters[z.id] = 0 }) { Text("صفر", fontSize = 11.sp) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Button(
                            onClick = { onDismiss() },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ثبت و بستن", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SleekTimeStepper(hour: Int, minute: Int, onChange: (Int, Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Minute column
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { onChange(hour, (minute + 5) % 60) }) { Icon(Icons.Default.KeyboardArrowUp, null) }
            Box(
                modifier = Modifier
                    .width(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(TripleCalendar.toPersianDigits(String.format("%02d", minute)), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = { onChange(hour, (minute + 55) % 60) }) { Icon(Icons.Default.KeyboardArrowDown, null) }
        }
        Text(" : ", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
        // Hour column
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { onChange((hour + 1) % 24, minute) }) { Icon(Icons.Default.KeyboardArrowUp, null) }
            Box(
                modifier = Modifier
                    .width(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(TripleCalendar.toPersianDigits(String.format("%02d", hour)), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = { onChange((hour + 23) % 24, minute) }) { Icon(Icons.Default.KeyboardArrowDown, null) }
        }
    }
}
