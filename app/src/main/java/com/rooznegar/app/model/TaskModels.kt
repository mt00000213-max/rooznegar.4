package com.rooznegar.app.model

import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.TripleCalendar
import java.util.UUID

enum class RepeatType(val labelFa: String) {
    NONE("بدون تکرار"),
    DAILY("هر روز"),
    WEEKLY("روزهای هفته"),
    MONTHLY("ماهانه")
}

enum class TaskStatus(val labelFa: String) {
    NONE("انجام نشده"),
    PARTIAL("نیمه‌تمام"),
    DONE("انجام کامل"),
    DISMISSED("رد شده"),
    EXCUSED("استراحت / معذور")
}

enum class TaskPriority(val labelFa: String, val sortOrder: Int, val colorHex: Long) {
    HIGH("مهم", 0, 0xFFEF4444),
    NORMAL("معمولی", 1, 0xFF64748B),
    LOW("غیر مهم", 2, 0xFF94A3B8)
}

enum class MoodLevel(val emoji: String, val labelFa: String) {
    HAPPY("😄", "عالی"),
    GOOD("🙂", "خوب"),
    NEUTRAL("😐", "معمولی"),
    TIRED("😔", "خسته"),
    ANGRY("😠", "عصبی")
}

enum class ProjectUnit(val labelFa: String) {
    PAGE("صفحه"),
    CHAPTER("فصل"),
    EPISODE("قسمت"),
    SESSION("جلسه"),
    MINUTE("دقیقه"),
    HOUR("ساعت"),
    ITEM("مورد")
}

data class ProjectItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val unit: ProjectUnit = ProjectUnit.PAGE,
    val currentProgress: Int = 0,
    val totalTarget: Int = 100,
    val addToDailyTasks: Boolean = false,
    val dailyQuota: Int = 1,
    val dailyDaysOfWeek: Set<Int> = emptySet(),
    val isActive: Boolean = true
) {
    val percent: Int
        get() = if (totalTarget <= 0) 0 else ((currentProgress * 100) / totalTarget).coerceIn(0, 100)
}

data class NotebookEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String = "",
    val colorHex: Long = 0xFF9C5A3C,
    val paperTintHex: Long = 0L,
    val tag: String = "",
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isChecklist: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val createdDateKey: String = "",
    val createdTimeText: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

enum class PrayerType(val labelFa: String) {
    FAJR("صبح"),
    DHUHR("ظهر"),
    ASR("عصر"),
    MAGHRIB("مغرب"),
    ISHA("عشا")
}

enum class PrayerStatus(val labelFa: String) {
    NONE("ثبت نشده"),
    PERFORMED("خوانده شد"),
    QAZA("قضا")
}

data class PrayerEntry(
    val status: PrayerStatus = PrayerStatus.NONE,
    val onTime: Boolean = false,
    val withPresence: Boolean = false
)

enum class ThemeMode(val labelFa: String) {
    LIGHT("روشن"),
    DARK("تیره"),
    SYSTEM("خودکار سیستم")
}

enum class LayoutDensity(val labelFa: String) {
    COZY("دنج و باز"),
    BALANCED("متعادل"),
    COMPACT("فشرده")
}

enum class SurfaceWarmth(val labelFa: String) {
    COOL("خنثی سرد"),
    NEUTRAL("متعادل"),
    WARM("گرم و دنج")
}

enum class AppVisualPreset(val labelFa: String, val descFa: String) {
    WARM_PAPER("کاغذ کاهی و تراکوتا", "دنج، گرم و دفترچه‌ای"),
    SAGE_CALM("سبز مریم‌گلی", "آرام، مدرن و لطیف"),
    NAVY_GOLD("سرمه‌ای و طلایی", "کلاسیک و مجلسی"),
    ESPRESSO_AMBER("کهربایی و اسپرسو", "گرم، عمیق و شبانه"),
    DUSTY_ROSE("رز داستی", "شیک، لطیف و آرام"),
    LAVENDER_MIST("اسطوخودوس", "روشن و خلاقانه"),
    FOREST_MOSS("جنگل و خزه", "طبیعی و متمرکز"),
    SLATE_BLUE("آبی اسلیت", "مدرن و حرفه‌ای"),
    MONOCHROME_SOFT("مونوکروم سافت", "مینیمال خنثی"),
    EMERALD_LIGHT("زمردی روشن", "زلال، شاداب و پرانرژی"),
    EMERALD_NIGHT("زمردی شبانه", "عمیق، لوکس و آرام"),
    OCEAN_BREEZE("نسیم اقیانوس", "خنک، شفاف و متمرکز"),
    MIDNIGHT_INDIGO("نیلی نیمه‌شب", "مدرن، شبانه و آرام‌بخش"),
    ROYAL_VIOLET("یاسی سلطنتی", "هنری، خاص و شیک"),
    CORAL_ROSE("رز مرجانی", "پرطراوت، روشن و صمیمی"),
    OLIVE_MATTE("زیتونی مات", "طبیعی، گرم و مطالعه‌ای"),
    PETROL_DARK("آبی نفتی شب", "متین، جدی و چشم‌نواز"),
    CHARCOAL_DARK("ذغالی مینیمال", "ساده، تاریک و بدون حواس‌پرتی")
}

enum class AppThemePalette(val labelFa: String, val primaryHex: Long, val accentHex: Long) {
    TERRACOTTA("تراکوتا گرم", 0xFF9C5A3C, 0xFFC88462),
    SAGE("سبز مریم‌گلی", 0xFF567360, 0xFF7D9B84),
    NAVY_GOLD("سرمه‌ای و طلایی", 0xFF1F324D, 0xFFC59B5F),
    AMBER("کهربایی", 0xFF9A5B13, 0xFFD99A4E),
    DUSTY_ROSE("رز داستی", 0xFF9E5B69, 0xFFC98B96),
    LAVENDER("اسطوخودوس", 0xFF6B5B8C, 0xFF9A8AC0),
    FOREST("جنگل و خزه", 0xFF2E4E3D, 0xFF5C836B),
    SLATE_BLUE("آبی اسلیت", 0xFF3D5A73, 0xFF6D8DAA),
    CHARCOAL("ذغالی مونوکروم", 0xFF24211E, 0xFF5C544D),
    EMERALD("زمردی", 0xFF0F766E, 0xFF14B8A6),
    OCEAN("اقیانوسی", 0xFF0369A1, 0xFF0EA5E9),
    INDIGO("نیلی شب", 0xFF4338CA, 0xFF6366F1),
    VIOLET("یاسی سلطنتی", 0xFF6D28D9, 0xFFA855F7),
    ROSE("رز مرجانی", 0xFFBE123C, 0xFFF43F5E),
    MATTE_SAGE("زیتونی مات", 0xFF3F6212, 0xFF65A30D),
        PETROL("آبی نفتی", 0xFF0F4C5C, 0xFF1A759F),
    SUNFLOWER("آفتابگردان شاد", 0xFFCA8A04, 0xFFFACC15),
    TANGERINE("نارنجی پرانرژی", 0xFFEA580C, 0xFFFB923C),
    PEACH("هلویی لطیف", 0xFFE07A5F, 0xFFF4A261),
    CHERRY("گیلاسی", 0xFF9F1239, 0xFFE11D48),
    BLUSH_PINK("صورتی پاستلی", 0xFFDB2777, 0xFFF472B6),
    ORCHID("ارکیده", 0xFFA21CAF, 0xFFE879F9),
    MINT("نعنایی خنک", 0xFF0D9488, 0xFF5EEAD4),
    TURQUOISE("فیروزه‌ای ایرانی", 0xFF0E7490, 0xFF22D3EE),
    SKY_SOFT("آسمانی آرام", 0xFF0284C7, 0xFF7DD3FC),
    COBALT("کبالت درخشان", 0xFF1D4ED8, 0xFF60A5FA),
    PLUM("آلو تیره", 0xFF581C87, 0xFF9333EA),
    BURGUNDY("زرشکی سلطنتی", 0xFF7F1D1D, 0xFFB91C1C),
    ESPRESSO("قهوه تلخ", 0xFF451A03, 0xFF92400E),
    SAND_STONE("شنی و سنگی", 0xFF78716C, 0xFFA8A29E),
    STORM_GREY("خاکستری بارانی", 0xFF334155, 0xFF64748B),
    DEEP_CYPRESS("سرو کهن", 0xFF14532D, 0xFF16A34A),
    CORAL_SUN("مرجان آفتابی", 0xFFE11D48, 0xFFFB7185),
    MATCHA("ماچا تازه", 0xFF65A30D, 0xFFA3E635),
    HONEY("عسل طبیعی", 0xFFD97706, 0xFFFBBF24),
    CLAY("سفال گرم", 0xFF9A3412, 0xFFEA580C),
    MAGENTA("سرخابی", 0xFFC026D3, 0xFFE879F9),
    BERRY("توت‌فرنگی", 0xFFBE185D, 0xFFF472B6),
    AQUA("آبی آبزی", 0xFF0891B2, 0xFF67E8F9),
    ROYAL_BLUE("آبی لاجوردی", 0xFF1E40AF, 0xFF3B82F6),
    DENIM("جین کلاسیک", 0xFF334155, 0xFF60A5FA),
    PINE("کاج کوهستانی", 0xFF115E59, 0xFF2DD4BF),
    PISTACHIO("پسته ملایم", 0xFF4D7C0F, 0xFF84CC16),
    COFFEE("کافه لاته", 0xFF78350F, 0xFFD97706),
    WINE("عنابی", 0xFF881337, 0xFFE11D48),
    SLATE_MIST("مه خاکستری", 0xFF475569, 0xFF94A3B8),
    OBSIDIAN("سنگ سیاه", 0xFF18181B, 0xFF71717A),
    PEARL_TEAL("مروارید فیروزه", 0xFF0F766E, 0xFF5EEAD4)
}

enum class AppFontStyle(val labelFa: String, val descFa: String) {
    VAZIRMATN("وزیرمتن مدرن", "خوانا و متعادل"),
    ESTEDAD("استعداد", "مدرن و شکیل"),
    SAHEL("ساحل", "تیتر و متنی"),
    SAMIM("صمیم", "آرام و کتابی"),
    AMIRI("امیری", "ادبی و سنتی"),
    SHABNAM("شبنم", "نرم و دوست‌داشتنی"),
    LALEZAR("لاله‌زار", "تیترهای شاخص و پرانرژی"),
    NOTO_SANS("نوتو مدرن", "شفاف و گرد امروزی"),
    KUFI("کوفی هندسی", "رسمی و متمایز"),
    NASKH("نسخ کلاسیک", "زیبا و کتابی"),
    NASTALIQ("نستعلیق هنری", "سنتی و خوشنویسی"),
    LITERARY_SERIF("ادبی و مطالعه‌ای", "شکیل با فاصله سطر باز"),
    AIRY_WIDE("آرام و کشیده", "فاصله حروف بیشتر و مدرن"),
    CLEAN_SANS("سانس سیستمی", "ساده و سبک دستگاه"),
    TANHA("تنها", "ساده و دلنشین"),
    GANDOM("گندم", "گرم و کتابی"),
    PARASTOO("پرستو", "لطیف و روان"),
    NAHID("ناهید", "متعادل و روزنامه‌ای"),
    LATEEF("لطیف", "نرم و خوشنویسی"),
    SCHEHERAZADE("شهرزاد", "کلاسیک و قرآنی"),
    MARKAZI("مرکزی", "تیتر و مطبوعاتی"),
    REEM_KUFI("ریم کوفی", "هندسی و مدرن"),
    HARMATTAN("هارماتان", "خودکاری و ساده"),
    GULZAR("گلزار", "نستعلیق ساده"),
    DORAN("دوران", "مدرن و حرفه‌ای"),
    HASTI("هستی", "ضخیم و شاخص"),
    IBM_PLEX("آی‌بی‌ام پلکس", "فنی، دقیق و مدرن"),
    IRNAZLI("ایران‌نازلی", "کتابی و خوانا"),
    B_NAZLI("بی نازلی", "کلاسیک و رسمی"),
    MANSHOOR("منشور", "مدرن و متوازن"),
    MIREMAD("میرعماد", "خوشنویسی اصیل"),
    NIAN("نیان", "مدرن و ساده"),
    NOOR_NAZLI("نور نازلی", "خوانا و کتابی"),
    ON("آن", "مدرن و مینیمال"),
    PARSA("پارسا", "نرم و خوش‌فرم"),
    RAY("ری", "امروزی و هندسی"),
    KARA("کارا", "تمیز و حرفه‌ای"),
    TOODEH("توده", "شاخص و مجله‌ای"),
    ABAR("ابار", "مدرن و متوازن")
}

enum class CardVisualStyle(val labelFa: String) {
    BORDERED("خطی مینیمال"),
    ELEVATED("سایه‌دار لطیف"),
    TINTED("شیشه‌ای ملایم")
}

data class TaskLabel(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colorHex: Long
)

data class TaskItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val labelId: String? = null,
    val priority: TaskPriority = TaskPriority.NORMAL,
    val startDateKey: String,
    val endDateKey: String? = null,
    val repeatType: RepeatType = RepeatType.NONE,
    val repeatDaysOfWeek: Set<Int> = emptySet(),
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val linkedProjectId: String? = null,
    val isMuaqabah: Boolean = false,
    val statusByDate: Map<String, TaskStatus> = emptyMap()
) {
    fun isDueOn(date: CalendarDate): Boolean {
        val key = date.toKey()
        val start = CalendarDate.fromKey(startDateKey) ?: return false
        val targetJdn = TripleCalendar.jalaliToJdn(date.year, date.month, date.day)
        val startJdn = TripleCalendar.jalaliToJdn(start.year, start.month, start.day)
        if (targetJdn < startJdn) return false

        if (endDateKey != null) {
            val end = CalendarDate.fromKey(endDateKey)
            if (end != null) {
                val endJdn = TripleCalendar.jalaliToJdn(end.year, end.month, end.day)
                if (targetJdn > endJdn) return false
            }
        }

        return when (repeatType) {
            RepeatType.NONE -> key == startDateKey
            RepeatType.DAILY -> true
            RepeatType.WEEKLY -> {
                val dow = TripleCalendar.getTripleInfo(date).dayOfWeekIndex
                repeatDaysOfWeek.contains(dow)
            }
            RepeatType.MONTHLY -> {
                val maxDay = TripleCalendar.jalaliMonthLength(date.year, date.month)
                val targetDay = start.day.coerceAtMost(maxDay)
                date.day == targetDay
            }
        }
    }

    fun statusOn(dateKey: String): TaskStatus = statusByDate[dateKey] ?: TaskStatus.NONE
    fun isCompletedOn(dateKey: String): Boolean = statusOn(dateKey) == TaskStatus.DONE
}

enum class CovenantType(
    val labelFa: String,
    val descriptionFa: String,
    val exampleFa: String
) {
    YES_NO(
        "بله / خیر",
        "انجام دادن یا ندادن یک کار مشخص در طول روز",
        "مثال: نماز اول وقت، صدقه روزانه، خواندن یک صفحه قرآن"
    ),
    COUNT_TIME(
        "تعدادی / زمانی",
        "کارهایی که با عدد یا دقیقه شمرده می‌شوند و هدف مشخص دارند",
        "مثال: ۱۰۰ صلوات، ۳۰ دقیقه مطالعه، ۵۰ استغفار"
    ),
    ABSTINENCE(
        "تَرکی / صیانتی",
        "حفظ پاکی و نقض نکردن یک عهد در طول روز",
        "مثال: ترک غیبت، حفظ اخلاص، کنترل خشم"
    ),
    QUALITY(
        "کیفی (۱ تا ۵)",
        "سنجش کیفیت و حال درونی در یک طیف ۵ درجه‌ای",
        "مثال: حضور قلب در نماز، خوش‌خلقی با خانواده"
    )
}

enum class CovenantUnit(val labelFa: String) {
    COUNT("عدد"),
    MINUTE("دقیقه")
}

enum class AbstinenceOutcome(val labelFa: String) {
    NONE("ثبت نشده"),
    CLEAN("کامل و پاک"),
    MINOR_SLIP("لغزش جزئی"),
    BROKEN("نقض شد"),
    NO_SITUATION("شرایطش نبود")
}

enum class CovenantPeriodType(val labelFa: String, val defaultDays: Int) {
    ONGOING("همیشگی", 0),
    CHELLAH("چله ۴۰ روزه", 40),
    TWO_WEEKS("دوره ۱۴ روزه", 14),
    CUSTOM("مدت دلخواه", 7)
}

enum class MuaqabahTarget(val labelFa: String) {
    TOMORROW_MUHASABAH("لیست محاسبه فردا"),
    TOMORROW_DAILY("کارهای روزانه فردا"),
    BOTH("هر دو")
}

data class CovenantItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val type: CovenantType = CovenantType.YES_NO,
    val unit: CovenantUnit = CovenantUnit.COUNT,
    val targetValue: Int = 100,
    val minThreshold: Int = 1,
    val periodType: CovenantPeriodType = CovenantPeriodType.ONGOING,
    val durationDays: Int = 0,
    val startDateKey: String = TripleCalendar.todayJalali().toKey(),
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isMuaqabahCompensation: Boolean = false,
    val muaqabahTitle: String = "",
    val muaqabahTarget: MuaqabahTarget = MuaqabahTarget.TOMORROW_DAILY,
    val addToDailyTasks: Boolean = false,
    val linkedTaskId: String? = null
) {
    fun isActiveOn(date: CalendarDate): Boolean {
        if (isArchived) return false
        val start = CalendarDate.fromKey(startDateKey) ?: return true
        val startJdn = TripleCalendar.jalaliToJdn(start.year, start.month, start.day)
        val targetJdn = TripleCalendar.jalaliToJdn(date.year, date.month, date.day)
        if (targetJdn < startJdn) return false
        val effectiveDays = when (periodType) {
            CovenantPeriodType.ONGOING -> 0
            CovenantPeriodType.CHELLAH -> if (durationDays > 0) durationDays else 40
            CovenantPeriodType.TWO_WEEKS -> if (durationDays > 0) durationDays else 14
            CovenantPeriodType.CUSTOM -> durationDays.coerceAtLeast(1)
        }
        if (effectiveDays <= 0) return true
        return (targetJdn - startJdn) < effectiveDays
    }

    fun dayNumberOn(date: CalendarDate): Pair<Int, Int>? {
        val effectiveDays = when (periodType) {
            CovenantPeriodType.ONGOING -> 0
            CovenantPeriodType.CHELLAH -> if (durationDays > 0) durationDays else 40
            CovenantPeriodType.TWO_WEEKS -> if (durationDays > 0) durationDays else 14
            CovenantPeriodType.CUSTOM -> durationDays.coerceAtLeast(1)
        }
        if (effectiveDays <= 0) return null
        val start = CalendarDate.fromKey(startDateKey) ?: return null
        val startJdn = TripleCalendar.jalaliToJdn(start.year, start.month, start.day)
        val targetJdn = TripleCalendar.jalaliToJdn(date.year, date.month, date.day)
        val dayNum = (targetJdn - startJdn + 1).coerceIn(1, effectiveDays)
        return dayNum to effectiveDays
    }
}

data class CovenantDailyLog(
    val covenantId: String,
    val dateKey: String,
    val done: Boolean = false,
    val yesNoFailed: Boolean = false,
    val value: Int = 0,
    val abstinenceOutcome: AbstinenceOutcome = AbstinenceOutcome.NONE,
    val slipCount: Int = 0,
    val qualityRating: Int = 0,
    val triggerNote: String = "",
    val muaqabahApplied: Boolean = false
) {
    fun isRecorded(covenant: CovenantItem): Boolean = when (covenant.type) {
        CovenantType.YES_NO -> done || yesNoFailed || triggerNote.isNotBlank() || muaqabahApplied
        CovenantType.COUNT_TIME -> value > 0 || triggerNote.isNotBlank() || muaqabahApplied
        CovenantType.ABSTINENCE -> abstinenceOutcome != AbstinenceOutcome.NONE
        CovenantType.QUALITY -> qualityRating > 0
    }

    fun meetsThreshold(covenant: CovenantItem): Boolean = when (covenant.type) {
        CovenantType.YES_NO -> done
        CovenantType.COUNT_TIME -> value >= covenant.minThreshold.coerceAtLeast(1)
        CovenantType.ABSTINENCE -> when (abstinenceOutcome) {
            AbstinenceOutcome.CLEAN, AbstinenceOutcome.NO_SITUATION -> true
            AbstinenceOutcome.MINOR_SLIP -> slipCount <= covenant.minThreshold.coerceAtLeast(0)
            AbstinenceOutcome.BROKEN, AbstinenceOutcome.NONE -> false
        }
        CovenantType.QUALITY -> qualityRating >= covenant.minThreshold.coerceIn(1, 5)
    }
}

enum class MuraqabahNoteType(val labelFa: String, val colorHex: Long) {
    NUDGE("تلنگر / هشدار", 0xFFD99A4E),
    TRIGGER("علت لغزش", 0xFFC25B4A),
    REFLECTION("تجربه / نکته", 0xFF567360)
}

data class MuraqabahNote(
    val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val timeText: String,
    val text: String,
    val covenantId: String? = null,
    val noteType: MuraqabahNoteType = MuraqabahNoteType.REFLECTION,
    val showInMuhasabah: Boolean = false,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class CovenantReminder(
    val id: String = UUID.randomUUID().toString(),
    val covenantId: String? = null,
    val message: String,
    val hour: Int = 14,
    val minute: Int = 0,
    val repeatDaily: Boolean = true,
    val enabled: Boolean = true
)

data class MoralModuleSettings(
    val musharatahNotifEnabled: Boolean = false,
    val musharatahTitle: String = "مشارطه صبح",
    val musharatahBody: String = "امروز با خودت عهد ببند و نیتت را تازه کن",
    val musharatahHour: Int = 7,
    val musharatahMinute: Int = 30,
    val musharatahInDailyTasks: Boolean = false,
    val musharatahTaskId: String? = null,
    val muraqabahMiddayEnabled: Boolean = false,
    val muraqabahMiddayTimes: List<String> = listOf("13:00"),
    val muhasabahNotifEnabled: Boolean = false,
    val muhasabahTitle: String = "محاسبه شب",
    val muhasabahBody: String = "وقت مرور عهدهای امروز و ثبت محاسبه نفس است",
    val muhasabahHour: Int = 22,
    val muhasabahMinute: Int = 0,
    val muhasabahInDailyTasks: Boolean = false,
    val muhasabahTaskId: String? = null,
    val pledgedDates: Set<String> = emptySet(),
    val muhasabahCompletedDates: Set<String> = emptySet(),
    val covenantReminders: List<CovenantReminder> = emptyList()
)

val DEFAULT_TODAY_SECTION_ORDER = listOf("seven_day", "prayers", "deep_work", "sleep", "projects", "mood")

data class SavedTodayLayout(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val order: List<String> = DEFAULT_TODAY_SECTION_ORDER,
    val showSevenDayStrip: Boolean = true,
    val showPrayerTimesBar: Boolean = true,
    val showDailyPrayersRow: Boolean = false,
    val showDeepWorkCard: Boolean = true,
    val showSleepCard: Boolean = true,
    val showProjectsCard: Boolean = true,
    val showMoodRow: Boolean = false
)

val DEFAULT_BEDTIME_DEEDS = listOf("brush", "wudu", "muhasabah", "tasbihat")
val DEFAULT_BEDTIME_DHIKR = listOf("tawhid3", "ayatul_kursi", "sleep_dua")

data class SleepSettings(
    val calcMode: String = "BY_WAKE",          // BY_WAKE | BY_BED
    val targetSleepMinutes: Int = 450,         // 7h 30m (5 x 90m cycles)
    val onsetMinutes: Int = 15,                // ~15m to fall asleep
    val wakeAnchor: String = "FAJR",           // MANUAL | FAJR | SUNRISE
    val wakeOffsetMinutes: Int = 0,            // e.g. -10 before fajr, +15 after
    val manualWakeHour: Int = 6,
    val manualWakeMinute: Int = 0,
    val manualBedHour: Int = 22,
    val manualBedMinute: Int = 30,
    val bedtimeNotifEnabled: Boolean = false,
    val bedtimeNotifLeadMinutes: Int = 15,     // notify N min before calculated bedtime
    val enabledDeeds: List<String> = DEFAULT_BEDTIME_DEEDS,
    val enabledDhikr: List<String> = DEFAULT_BEDTIME_DHIKR,
    val deedsDateKey: String = "",
    val completedDeedsToday: Set<String> = emptySet(),
    val completedDhikrToday: Set<String> = emptySet(),
    val lastSleepBedTime: String = "",
    val lastSleepWakeTime: String = ""
)

data class AppSettings(
    val taskNotificationsEnabled: Boolean = true,
    val tickSoundEnabled: Boolean = true,
    val motivationalEnabled: Boolean = false,
    val motivationalHour: Int = 8,
    val motivationalMinute: Int = 0,
    val motivationalTimes: List<String> = listOf("08:00"),
    val motivationalOnlyCustom: Boolean = false,
    val motivationalSequential: Boolean = false,
    val motivationalCursor: Int = 0,
    val spiritualPackEnabled: Boolean = false,
    val spiritualDailyCount: Int = 1,
    val spiritualTimes: List<String> = emptyList(),
    val hijriOffsetDays: Int = 0,
    val customQuotes: List<String> = emptyList(),
    val themePalette: AppThemePalette = AppThemePalette.SAGE,
    val darkMode: Boolean = false,
    val cardCornerDp: Int = 20,
    val fontScale: Float = 1.0f,
    val fontStyle: AppFontStyle = AppFontStyle.DORAN,
    val headerGradient: Boolean = true,
    val cardStyle: CardVisualStyle = CardVisualStyle.ELEVATED,
    val compactMode: Boolean = false,
    val womenCycleEnabled: Boolean = false,
    val cycleStartDateKey: String? = null,
    val cycleLengthDays: Int = 30,
    val closedDates: Set<String> = emptySet(),
    val hasSeenOnboarding: Boolean = false,
    val lastSeenVersionCode: Int = 0,
    val prayerCityId: String = "tehran",
    val prayerNotifEnabled: Boolean = false,
    val prayerNotifOffsetMinutes: Int = 0,
    val prayerNotifSlots: Set<String> = setOf("FAJR", "DHUHR", "MAGHRIB"),
    val dailyReviewNotifEnabled: Boolean = false,
    val dailyReviewNotifHour: Int = 22,
    val dailyReviewNotifMinute: Int = 30,
    val showGlobalOccasions: Boolean = false,
    val showRevolutionOccasions: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val visualPreset: AppVisualPreset = AppVisualPreset.WARM_PAPER,
    val layoutDensity: LayoutDensity = LayoutDensity.BALANCED,
    val surfaceWarmth: SurfaceWarmth = SurfaceWarmth.WARM,
    val headerBgPreset: String = "SAGE",
    val headerBgScrimAlpha: Float = 0.42f,
    val headerTextContrastMode: String = "AUTO", // AUTO | LIGHT_TEXT | DARK_TEXT
    val headerBgAnimation: String = "BOTH",
    val appLockEnabled: Boolean = false,
    val appLockPin: String = "",
    val appLockScope: String = "ALL",
    val useDeviceCredential: Boolean = false,
    val userName: String = "",
    val dailyMotto: String = "",
    val startTab: Int = 0,
    val showSevenDayStrip: Boolean = true,
    val showPrayerTimesBar: Boolean = true,
    val showDailyPrayersRow: Boolean = false,
    val showDeepWorkCard: Boolean = true,
    val showProjectsCard: Boolean = true,
    val showMoodRow: Boolean = false,
    val todaySectionOrder: List<String> = DEFAULT_TODAY_SECTION_ORDER,
    val lastBackupAt: Long = 0L,
    val primaryCalendar: String = "JALALI",
    val userGender: String = "UNSET",
    val weekStripStyle: String = "SHORT_TOP",
    val showSleepCard: Boolean = true,
    val savedTodayLayouts: List<SavedTodayLayout> = emptyList(),
    val sleepSettings: SleepSettings = SleepSettings(),
    val musharatahMsgMode: String = "VERSE",
    val musharatahCustomMsg: String = "با آرامش و توکل، امروز را با نیت روشن شروع می‌کنم.",
    val musharatahCommittedDateKey: String = "",
    val musharatahCommittedTime: String = "",
    val musharatahDailyNiyyah: String = "",
    val duaAhdStreakDays: Int = 0,
    val duaAhdLastDateKey: String = ""
)

data class OverdueOccurrence(
    val task: TaskItem,
    val date: CalendarDate
) {
    val uid: String get() = "${task.id}__${date.toKey()}"
}


data class DeepWorkSession(
    val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val minutes: Int,
    val taskTitle: String = "",
    val completedAt: Long = System.currentTimeMillis()
)
