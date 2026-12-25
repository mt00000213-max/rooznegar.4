package com.rooznegar.app.calendar

enum class OccasionCategory(val labelFa: String) {
    OFFICIAL("سالنمای رسمی"),
    GLOBAL("مناسبت‌های جهانی"),
    REVOLUTION("انقلاب اسلامی")
}

data class CalendarOccasion(
    val title: String,
    val isHoliday: Boolean = false,
    val category: OccasionCategory = OccasionCategory.OFFICIAL
)

object PersianOccasions {

    private val jalaliOfficial: Map<Pair<Int, Int>, List<CalendarOccasion>> = mapOf(
        (1 to 1) to listOf(CalendarOccasion("جشن نوروز (آغاز سال نو)", true, OccasionCategory.OFFICIAL)),
        (1 to 2) to listOf(CalendarOccasion("عید نوروز", true, OccasionCategory.OFFICIAL)),
        (1 to 3) to listOf(CalendarOccasion("عید نوروز", true, OccasionCategory.OFFICIAL)),
        (1 to 4) to listOf(CalendarOccasion("عید نوروز", true, OccasionCategory.OFFICIAL)),
        (1 to 12) to listOf(CalendarOccasion("روز جمهوری اسلامی ایران", true, OccasionCategory.OFFICIAL)),
        (1 to 13) to listOf(CalendarOccasion("روز طبیعت (سیزده‌به‌در)", true, OccasionCategory.OFFICIAL)),
        (2 to 12) to listOf(CalendarOccasion("روز معلم", false, OccasionCategory.OFFICIAL)),
        (3 to 3) to listOf(CalendarOccasion("آزادسازی خرمشهر", false, OccasionCategory.OFFICIAL)),
        (3 to 14) to listOf(CalendarOccasion("رحلت امام خمینی (ره)", true, OccasionCategory.OFFICIAL)),
        (3 to 15) to listOf(CalendarOccasion("قیام ۱۵ خرداد", true, OccasionCategory.OFFICIAL)),
        (4 to 7) to listOf(CalendarOccasion("شهادت آیت‌الله بهشتی", false, OccasionCategory.OFFICIAL)),
        (6 to 17) to listOf(CalendarOccasion("قیام ۱۷ شهریور", false, OccasionCategory.OFFICIAL)),
        (6 to 31) to listOf(CalendarOccasion("آغاز هفته دفاع مقدس", false, OccasionCategory.OFFICIAL)),
        (8 to 13) to listOf(CalendarOccasion("روز دانش‌آموز", false, OccasionCategory.OFFICIAL)),
        (9 to 16) to listOf(CalendarOccasion("روز دانشجو", false, OccasionCategory.OFFICIAL)),
        (9 to 30) to listOf(CalendarOccasion("شب یلدا", false, OccasionCategory.OFFICIAL)),
        (10 to 13) to listOf(CalendarOccasion("شهادت سردار قاسم سلیمانی", false, OccasionCategory.OFFICIAL)),
        (11 to 22) to listOf(CalendarOccasion("پیروزی انقلاب اسلامی", true, OccasionCategory.OFFICIAL)),
        (12 to 29) to listOf(CalendarOccasion("ملی شدن صنعت نفت", true, OccasionCategory.OFFICIAL))
    )

    private val jalaliRevolution: Map<Pair<Int, Int>, List<CalendarOccasion>> = mapOf(
        (1 to 12) to listOf(CalendarOccasion("رأی ۹۸.۲٪ به جمهوری اسلامی ایران", false, OccasionCategory.REVOLUTION)),
        (3 to 15) to listOf(CalendarOccasion("سرآغاز نهضت اسلامی در سال ۱۳۴۲", false, OccasionCategory.REVOLUTION)),
        (6 to 17) to listOf(CalendarOccasion("جمعه سیاه میدان ژاله", false, OccasionCategory.REVOLUTION)),
        (8 to 13) to listOf(CalendarOccasion("روز ملی مبارزه با استکبار جهانی", false, OccasionCategory.REVOLUTION)),
        (9 to 9) to listOf(CalendarOccasion("روز بصیرت و میثاق امت با ولایت", false, OccasionCategory.REVOLUTION)),
        (10 to 19) to listOf(CalendarOccasion("قیام خونین مردم قم (۱۳۵۶)", false, OccasionCategory.REVOLUTION)),
        (11 to 12) to listOf(CalendarOccasion("بازگشت امام خمینی (ره) به میهن — آغاز دهه فجر", false, OccasionCategory.REVOLUTION)),
        (11 to 19) to listOf(CalendarOccasion("روز نیروی هوایی (بیعت همافران با امام)", false, OccasionCategory.REVOLUTION)),
        (11 to 22) to listOf(CalendarOccasion("سالروز پیروزی انقلاب اسلامی ایران (۱۳۵۷)", false, OccasionCategory.REVOLUTION)),
        (12 to 29) to listOf(CalendarOccasion("سالروز ملی شدن صنعت نفت ایران", false, OccasionCategory.REVOLUTION))
    )

    private val gregorianGlobal: Map<Pair<Int, Int>, List<CalendarOccasion>> = mapOf(
        (1 to 1) to listOf(CalendarOccasion("آغاز سال نو میلادی", false, OccasionCategory.GLOBAL)),
        (2 to 14) to listOf(CalendarOccasion("روز جهانی کتاب‌اهدایی", false, OccasionCategory.GLOBAL)),
        (3 to 8) to listOf(CalendarOccasion("روز جهانی زن", false, OccasionCategory.GLOBAL)),
        (3 to 22) to listOf(CalendarOccasion("روز جهانی آب", false, OccasionCategory.GLOBAL)),
        (4 to 7) to listOf(CalendarOccasion("روز جهانی بهداشت", false, OccasionCategory.GLOBAL)),
        (4 to 22) to listOf(CalendarOccasion("روز جهانی زمین پاک", false, OccasionCategory.GLOBAL)),
        (5 to 1) to listOf(CalendarOccasion("روز جهانی کارگر", false, OccasionCategory.GLOBAL)),
        (5 to 8) to listOf(CalendarOccasion("روز جهانی صلیب سرخ و هلال احمر", false, OccasionCategory.GLOBAL)),
        (5 to 15) to listOf(CalendarOccasion("روز جهانی خانواده", false, OccasionCategory.GLOBAL)),
        (6 to 5) to listOf(CalendarOccasion("روز جهانی محیط زیست", false, OccasionCategory.GLOBAL)),
        (6 to 14) to listOf(CalendarOccasion("روز جهانی اهدای خون", false, OccasionCategory.GLOBAL)),
        (9 to 21) to listOf(CalendarOccasion("روز جهانی صلح", false, OccasionCategory.GLOBAL)),
        (10 to 5) to listOf(CalendarOccasion("روز جهانی معلم", false, OccasionCategory.GLOBAL)),
        (10 to 10) to listOf(CalendarOccasion("روز جهانی سلامت روان", false, OccasionCategory.GLOBAL)),
        (10 to 16) to listOf(CalendarOccasion("روز جهانی غذا", false, OccasionCategory.GLOBAL)),
        (11 to 14) to listOf(CalendarOccasion("روز جهانی دیابت", false, OccasionCategory.GLOBAL)),
        (11 to 20) to listOf(CalendarOccasion("روز جهانی کودک", false, OccasionCategory.GLOBAL)),
        (12 to 10) to listOf(CalendarOccasion("روز جهانی حقوق بشر", false, OccasionCategory.GLOBAL))
    )

    private val hijriOfficial: Map<Pair<Int, Int>, List<CalendarOccasion>> = mapOf(
        (1 to 1) to listOf(CalendarOccasion("آغاز سال هجری قمری", false, OccasionCategory.OFFICIAL)),
        (1 to 9) to listOf(CalendarOccasion("تاسوعای حسینی", true, OccasionCategory.OFFICIAL)),
        (1 to 10) to listOf(CalendarOccasion("عاشورای حسینی", true, OccasionCategory.OFFICIAL)),
        (1 to 12) to listOf(CalendarOccasion("شهادت امام سجاد (ع)", false, OccasionCategory.OFFICIAL)),
        (2 to 20) to listOf(CalendarOccasion("اربعین حسینی", true, OccasionCategory.OFFICIAL)),
        (2 to 28) to listOf(CalendarOccasion("رحلت پیامبر اکرم (ص) و شهادت امام حسن (ع)", true, OccasionCategory.OFFICIAL)),
        (2 to 29) to listOf(CalendarOccasion("شهادت امام رضا (ع)", true, OccasionCategory.OFFICIAL)),
        (2 to 30) to listOf(CalendarOccasion("شهادت امام رضا (ع) (بنابر ۳۰ روزه بودن صفر)", false, OccasionCategory.OFFICIAL)),
        (3 to 8) to listOf(CalendarOccasion("شهادت امام حسن عسکری (ع)", true, OccasionCategory.OFFICIAL)),
        (3 to 17) to listOf(CalendarOccasion("ولادت پیامبر اکرم (ص) و امام صادق (ع)", true, OccasionCategory.OFFICIAL)),
        (6 to 3) to listOf(CalendarOccasion("شهادت حضرت فاطمه زهرا (س)", true, OccasionCategory.OFFICIAL)),
        (6 to 20) to listOf(CalendarOccasion("ولادت حضرت فاطمه زهرا (س) و روز مادر", false, OccasionCategory.OFFICIAL)),
        (7 to 13) to listOf(CalendarOccasion("ولادت امام علی (ع) و روز پدر", true, OccasionCategory.OFFICIAL)),
        (7 to 27) to listOf(CalendarOccasion("مبعث پیامبر اکرم (ص)", true, OccasionCategory.OFFICIAL)),
        (8 to 3) to listOf(CalendarOccasion("ولادت امام حسین (ع)", false, OccasionCategory.OFFICIAL)),
        (8 to 15) to listOf(CalendarOccasion("ولادت امام زمان (عج) - نیمه شعبان", true, OccasionCategory.OFFICIAL)),
        (9 to 19) to listOf(CalendarOccasion("ضربت خوردن امام علی (ع)", false, OccasionCategory.OFFICIAL)),
        (9 to 21) to listOf(CalendarOccasion("شهادت امام علی (ع)", true, OccasionCategory.OFFICIAL)),
        (10 to 1) to listOf(CalendarOccasion("عید سعید فطر", true, OccasionCategory.OFFICIAL)),
        (10 to 2) to listOf(CalendarOccasion("تعطیل عید سعید فطر", true, OccasionCategory.OFFICIAL)),
        (10 to 25) to listOf(CalendarOccasion("شهادت امام صادق (ع)", true, OccasionCategory.OFFICIAL)),
        (11 to 11) to listOf(CalendarOccasion("ولادت امام رضا (ع)", false, OccasionCategory.OFFICIAL)),
        (12 to 10) to listOf(CalendarOccasion("عید سعید قربان", true, OccasionCategory.OFFICIAL)),
        (12 to 18) to listOf(CalendarOccasion("عید سعید غدیر خم", true, OccasionCategory.OFFICIAL))
    )

    fun getOccasions(
        jalali: CalendarDate,
        hijri: CalendarDate,
        gregorian: CalendarDate? = null,
        includeGlobal: Boolean = false,
        includeRevolution: Boolean = false
    ): List<CalendarOccasion> {
        val list = mutableListOf<CalendarOccasion>()
        jalaliOfficial[jalali.month to jalali.day]?.let { list.addAll(it) }
        hijriOfficial[hijri.month to hijri.day]?.let { list.addAll(it) }
        if (includeRevolution) {
            jalaliRevolution[jalali.month to jalali.day]?.let { list.addAll(it) }
        }
        if (includeGlobal && gregorian != null) {
            gregorianGlobal[gregorian.month to gregorian.day]?.let { list.addAll(it) }
        }
        return list
    }
}
