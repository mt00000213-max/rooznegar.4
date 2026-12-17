package com.rooznegar.app.calendar

import kotlin.math.*

data class PrayerCity(
    val id: String,
    val nameFa: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneOffsetHours: Double = 3.5
)

data class DailyPrayerTimes(
    val fajrMinutes: Int,
    val dhuhrMinutes: Int,
    val sunsetMinutes: Int,
    val maghribMinutes: Int,
    val midnightMinutes: Int
) {
    fun formatFajr(): String = formatMinutes(fajrMinutes)
    fun formatDhuhr(): String = formatMinutes(dhuhrMinutes)
    fun formatSunset(): String = formatMinutes(sunsetMinutes)
    fun formatMaghrib(): String = formatMinutes(maghribMinutes)
    fun formatMidnight(): String = formatMinutes(midnightMinutes)

    companion object {
        fun formatMinutes(totalMin: Int): String {
            val m = ((totalMin % 1440) + 1440) % 1440
            val hh = m / 60
            val mm = m % 60
            return TripleCalendar.toPersianDigits("%02d:%02d".format(hh, mm))
        }
    }
}

data class NextPrayerInfo(
    val labelFa: String,
    val minutesOfDay: Int,
    val remainingMinutes: Int
)

/**
 * محاسبه دقیق نجومی اوقات شرعی به‌صورت کاملاً آفلاین
 * بر اساس مبنای مؤسسه ژئوفیزیک دانشگاه تهران:
 * - زاویه اذان صبح: ۱۷.۷ درجه زیر افق
 * - زاویه اذان مغرب: ۴.۵ درجه زیر افق
 * - غروب آفتاب: ۰.۸۳۳ درجه زیر افق
 * - نیمه‌شب شرعی: میانه غروب آفتاب تا اذان صبح فردا
 */
object PrayerTimesCalculator {

    val cities: List<PrayerCity> = listOf(
        PrayerCity("tehran", "تهران", 35.6892, 51.3890),
        PrayerCity("mashhad", "مشهد", 36.2605, 59.6168),
        PrayerCity("isfahan", "اصفهان", 32.6546, 51.6680),
        PrayerCity("shiraz", "شیراز", 29.5918, 52.5837),
        PrayerCity("tabriz", "تبریز", 38.0962, 46.2738),
        PrayerCity("qom", "قم", 34.6416, 50.8746),
        PrayerCity("karaj", "کرج", 35.8400, 50.9391),
        PrayerCity("ahvaz", "اهواز", 31.3183, 48.6706),
        PrayerCity("kermanshah", "کرمانشاه", 34.3142, 47.0650),
        PrayerCity("urmia", "ارومیه", 37.5527, 45.0761),
        PrayerCity("rasht", "رشت", 37.2808, 49.5832),
        PrayerCity("zahedan", "زاهدان", 29.4963, 60.8629),
        PrayerCity("hamadan", "همدان", 34.7989, 48.5150),
        PrayerCity("kerman", "کرمان", 30.2839, 57.0834),
        PrayerCity("yazd", "یزد", 31.8974, 54.3569),
        PrayerCity("ardabil", "اردبیل", 38.2498, 48.2933),
        PrayerCity("bandarabbas", "بندرعباس", 27.1832, 56.2666),
        PrayerCity("arak", "اراک", 34.0917, 49.6892),
        PrayerCity("eslamshahr", "اسلامشهر", 35.5522, 51.2350),
        PrayerCity("zanjan", "زنجان", 36.6736, 48.4787),
        PrayerCity("sanandaj", "سنندج", 35.3219, 46.9862),
        PrayerCity("qazvin", "قزوین", 36.2797, 50.0049),
        PrayerCity("khorramabad", "خرم‌آباد", 33.4878, 48.3558),
        PrayerCity("gorgan", "گرگان", 36.8427, 54.4439),
        PrayerCity("sari", "ساری", 36.5633, 53.0601),
        PrayerCity("bojnurd", "بجنورد", 37.4747, 57.3290),
        PrayerCity("birjand", "بیرجند", 32.8663, 59.2211),
        PrayerCity("bushehr", "بوشهر", 28.9234, 50.8203),
        PrayerCity("ilam", "ایلام", 33.6374, 46.4227),
        PrayerCity("shahrekord", "شهرکرد", 32.3256, 50.8644),
        PrayerCity("yasuj", "یاسوج", 30.6682, 51.5880),
        PrayerCity("semnan", "سمنان", 35.5769, 53.3920)
    )

    fun cityById(id: String): PrayerCity = cities.find { it.id == id } ?: cities.first()

    fun calculate(date: CalendarDate, city: PrayerCity): DailyPrayerTimes {
        val jdn = TripleCalendar.jalaliToJdn(date.year, date.month, date.day)
        val jd = jdn.toDouble() - city.longitude / (15.0 * 24.0)

        val fajrAngle = 17.7
        val maghribAngle = 4.5
        val sunsetAngle = 0.833

        val fajrH = sunAngleTime(jd, city.latitude, city.longitude, city.timeZoneOffsetHours, fajrAngle, beforeNoon = true)
        val dhuhrH = computeMidDay(jd, city.longitude, city.timeZoneOffsetHours)
        val sunsetH = sunAngleTime(jd, city.latitude, city.longitude, city.timeZoneOffsetHours, sunsetAngle, beforeNoon = false)
        val maghribH = sunAngleTime(jd, city.latitude, city.longitude, city.timeZoneOffsetHours, maghribAngle, beforeNoon = false)

        val nextFajrH = sunAngleTime(jd + 1.0, city.latitude, city.longitude, city.timeZoneOffsetHours, fajrAngle, beforeNoon = true)
        val nightDuration = ((nextFajrH - sunsetH) + 24.0) % 24.0
        val midnightH = (sunsetH + nightDuration / 2.0) % 24.0

        return DailyPrayerTimes(
            fajrMinutes = hoursToMinutes(fajrH),
            dhuhrMinutes = hoursToMinutes(dhuhrH),
            sunsetMinutes = hoursToMinutes(sunsetH),
            maghribMinutes = hoursToMinutes(maghribH),
            midnightMinutes = hoursToMinutes(midnightH)
        )
    }

    fun nextPrayer(times: DailyPrayerTimes, currentMinutesOfDay: Int): NextPrayerInfo {
        val ordered = listOf(
            "اذان صبح" to times.fajrMinutes,
            "اذان ظهر" to times.dhuhrMinutes,
            "غروب" to times.sunsetMinutes,
            "اذان مغرب" to times.maghribMinutes,
            "نیمه‌شب" to times.midnightMinutes
        )
        for ((label, min) in ordered) {
            if (min > currentMinutesOfDay) {
                return NextPrayerInfo(label, min, min - currentMinutesOfDay)
            }
        }
        val rem = (1440 - currentMinutesOfDay) + times.fajrMinutes
        return NextPrayerInfo("اذان صبح", times.fajrMinutes, rem)
    }

    private fun hoursToMinutes(hours: Double): Int {
        val wrapped = ((hours % 24.0) + 24.0) % 24.0
        return (wrapped * 60.0).roundToInt() % 1440
    }

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI

    private fun fixAngle(a: Double): Double {
        var x = a - 360.0 * floor(a / 360.0)
        if (x < 0) x += 360.0
        return x
    }

    private fun fixHour(h: Double): Double {
        var x = h - 24.0 * floor(h / 24.0)
        if (x < 0) x += 24.0
        return x
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2.0 * g)))

        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        return decl to eqt
    }

    private fun computeMidDay(jd: Double, longitude: Double, tz: Double): Double {
        val (_, eqt) = sunPosition(jd + 0.5)
        return fixHour(12.0 - eqt + tz - longitude / 15.0)
    }

    private fun sunAngleTime(
        jd: Double,
        lat: Double,
        lon: Double,
        tz: Double,
        angle: Double,
        beforeNoon: Boolean
    ): Double {
        val midDay = computeMidDay(jd, lon, tz)
        val (decl, _) = sunPosition(jd + (if (beforeNoon) 0.2 else 0.7))
        val cosVal = (-sin(degToRad(angle)) - sin(degToRad(decl)) * sin(degToRad(lat))) /
            (cos(degToRad(decl)) * cos(degToRad(lat)))
        val clamped = cosVal.coerceIn(-1.0, 1.0)
        val t = radToDeg(acos(clamped)) / 15.0
        return fixHour(if (beforeNoon) midDay - t else midDay + t)
    }
}
