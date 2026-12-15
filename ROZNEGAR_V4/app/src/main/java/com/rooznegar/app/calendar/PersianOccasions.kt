package com.rooznegar.app.calendar

data class CalendarOccasion(
    val title: String,
    val isHoliday: Boolean = false
)

object PersianOccasions {

    private val jalaliOccasions: Map<Pair<Int, Int>, List<CalendarOccasion>> = mapOf(
        (1 to 1) to listOf(CalendarOccasion("جشن نوروز (آغاز سال نو)", true)),
        (1 to 2) to listOf(CalendarOccasion("عید نوروز", true)),
        (1 to 3) to listOf(CalendarOccasion("عید نوروز", true)),
        (1 to 4) to listOf(CalendarOccasion("عید نوروز", true)),
        (1 to 12) to listOf(CalendarOccasion("روز جمهوری اسلامی ایران", true)),
        (1 to 13) to listOf(CalendarOccasion("روز طبیعت (سیزده‌به‌در)", true)),
        (2 to 12) to listOf(CalendarOccasion("روز معلم", false)),
        (3 to 3) to listOf(CalendarOccasion("آزادسازی خرمشهر", false)),
        (3 to 14) to listOf(CalendarOccasion("رحلت امام خمینی (ره)", true)),
        (3 to 15) to listOf(CalendarOccasion("قیام ۱۵ خرداد", true)),
        (4 to 7) to listOf(CalendarOccasion("شهادت آیت‌الله بهشتی", false)),
        (6 to 17) to listOf(CalendarOccasion("قیام ۱۷ شهریور", false)),
        (6 to 31) to listOf(CalendarOccasion("آغاز هفته دفاع مقدس", false)),
        (8 to 13) to listOf(CalendarOccasion("روز دانش‌آموز", false)),
        (9 to 16) to listOf(CalendarOccasion("روز دانشجو", false)),
        (9 to 30) to listOf(CalendarOccasion("شب یلدا", false)),
        (10 to 13) to listOf(CalendarOccasion("شهادت سردار قاسم سلیمانی", false)),
        (11 to 22) to listOf(CalendarOccasion("پیروزی انقلاب اسلامی", true)),
        (12 to 29) to listOf(CalendarOccasion("ملی شدن صنعت نفت", true))
    )

    private val hijriOccasions: Map<Pair<Int, Int>, List<CalendarOccasion>> = mapOf(
        (1 to 1) to listOf(CalendarOccasion("آغاز سال هجری قمری", false)),
        (1 to 9) to listOf(CalendarOccasion("تاسوعای حسینی", true)),
        (1 to 10) to listOf(CalendarOccasion("عاشورای حسینی", true)),
        (1 to 12) to listOf(CalendarOccasion("شهادت امام سجاد (ع)", false)),
        (2 to 20) to listOf(CalendarOccasion("اربعین حسینی", true)),
        (2 to 28) to listOf(CalendarOccasion("رحلت پیامبر اکرم (ص) و شهادت امام حسن (ع)", true)),
        (2 to 29) to listOf(CalendarOccasion("شهادت امام رضا (ع)", true)),
        (2 to 30) to listOf(CalendarOccasion("شهادت امام رضا (ع) (بنابر ۳۰ روزه بودن صفر)", false)),
        (3 to 8) to listOf(CalendarOccasion("شهادت امام حسن عسکری (ع)", true)),
        (3 to 17) to listOf(CalendarOccasion("ولادت پیامبر اکرم (ص) و امام صادق (ع)", true)),
        (6 to 3) to listOf(CalendarOccasion("شهادت حضرت فاطمه زهرا (س)", true)),
        (6 to 20) to listOf(CalendarOccasion("ولادت حضرت فاطمه زهرا (س) و روز مادر", false)),
        (7 to 13) to listOf(CalendarOccasion("ولادت امام علی (ع) و روز پدر", true)),
        (7 to 27) to listOf(CalendarOccasion("مبعث پیامبر اکرم (ص)", true)),
        (8 to 3) to listOf(CalendarOccasion("ولادت امام حسین (ع)", false)),
        (8 to 15) to listOf(CalendarOccasion("ولادت امام زمان (عج) - نیمه شعبان", true)),
        (9 to 19) to listOf(CalendarOccasion("ضربت خوردن امام علی (ع)", false)),
        (9 to 21) to listOf(CalendarOccasion("شهادت امام علی (ع)", true)),
        (10 to 1) to listOf(CalendarOccasion("عید سعید فطر", true)),
        (10 to 2) to listOf(CalendarOccasion("تعطیل عید سعید فطر", true)),
        (10 to 25) to listOf(CalendarOccasion("شهادت امام صادق (ع)", true)),
        (11 to 11) to listOf(CalendarOccasion("ولادت امام رضا (ع)", false)),
        (12 to 10) to listOf(CalendarOccasion("عید سعید قربان", true)),
        (12 to 18) to listOf(CalendarOccasion("عید سعید غدیر خم", true))
    )

    fun getOccasions(jalali: CalendarDate, hijri: CalendarDate): List<CalendarOccasion> {
        val list = mutableListOf<CalendarOccasion>()
        jalaliOccasions[jalali.month to jalali.day]?.let { list.addAll(it) }
        hijriOccasions[hijri.month to hijri.day]?.let { list.addAll(it) }
        return list
    }
}
