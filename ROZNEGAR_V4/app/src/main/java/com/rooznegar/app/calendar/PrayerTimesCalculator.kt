package com.rooznegar.app.calendar

import kotlin.math.*

data class PrayerCity(
    val id: String,
    val nameFa: String,
    val latitude: Double,
    val longitude: Double,
    val provinceFa: String = "",
    val timeZoneOffsetHours: Double = 3.5
)

data class DailyPrayerTimes(
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val sunsetMinutes: Int,
    val maghribMinutes: Int,
    val midnightMinutes: Int
) {
    fun formatFajr(): String = formatMinutes(fajrMinutes)
    fun formatSunrise(): String = formatMinutes(sunriseMinutes)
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
 * مبنای مؤسسه ژئوفیزیک دانشگاه تهران:
 * - اذان صبح: ۱۷.۷ درجه زیر افق
 * - طلوع و غروب آفتاب: ۰.۸۳۳ درجه زیر افق
 * - اذان مغرب: ۴.۵ درجه زیر افق
 * - نیمه‌شب شرعی: میانه غروب آفتاب تا اذان صبح فردا
 */
object PrayerTimesCalculator {

    val cities: List<PrayerCity> = listOf(
        // تهران و البرز
        PrayerCity("tehran", "تهران", 35.6892, 51.3890, "تهران"),
        PrayerCity("eslamshahr", "اسلامشهر", 35.5522, 51.2350, "تهران"),
        PrayerCity("shahriar", "شهریار", 35.6596, 51.0593, "تهران"),
        PrayerCity("varamin", "ورامین", 35.3242, 51.6457, "تهران"),
        PrayerCity("pakdasht", "پاکدشت", 35.4819, 51.6803, "تهران"),
        PrayerCity("rey", "شهر ری", 35.5935, 51.4347, "تهران"),
        PrayerCity("damavand", "دماوند", 35.7178, 52.0650, "تهران"),
        PrayerCity("pardis", "پردیس", 35.7410, 51.8160, "تهران"),
        PrayerCity("karaj", "کرج", 35.8400, 50.9391, "البرز"),
        PrayerCity("fardis", "فردیس", 35.7240, 50.9880, "البرز"),
        PrayerCity("hashtgerd", "هشتگرد", 35.9619, 50.6800, "البرز"),
        PrayerCity("nazarabad", "نظرآباد", 35.9541, 50.6061, "البرز"),
        // خراسان
        PrayerCity("mashhad", "مشهد", 36.2605, 59.6168, "خراسان رضوی"),
        PrayerCity("neyshabur", "نیشابور", 36.2133, 58.7958, "خراسان رضوی"),
        PrayerCity("sabzevar", "سبزوار", 36.2126, 57.6819, "خراسان رضوی"),
        PrayerCity("torbat", "تربت حیدریه", 35.2740, 59.2195, "خراسان رضوی"),
        PrayerCity("quchan", "قوچان", 37.1060, 58.5095, "خراسان رضوی"),
        PrayerCity("kashmar", "کاشمر", 35.2383, 58.4656, "خراسان رضوی"),
        PrayerCity("gonabad", "گناباد", 34.3529, 58.6837, "خراسان رضوی"),
        PrayerCity("bojnurd", "بجنورد", 37.4747, 57.3290, "خراسان شمالی"),
        PrayerCity("shirvan", "شیروان", 37.3967, 57.9295, "خراسان شمالی"),
        PrayerCity("esfarayen", "اسفراین", 37.0765, 57.5101, "خراسان شمالی"),
        PrayerCity("birjand", "بیرجند", 32.8663, 59.2211, "خراسان جنوبی"),
        PrayerCity("qaen", "قاین", 33.7265, 59.1844, "خراسان جنوبی"),
        PrayerCity("tabas", "طبس", 33.5959, 56.9244, "خراسان جنوبی"),
        // اصفهان و یزد و چهارمحال
        PrayerCity("isfahan", "اصفهان", 32.6546, 51.6680, "اصفهان"),
        PrayerCity("kashan", "کاشان", 33.9850, 51.4100, "اصفهان"),
        PrayerCity("khomeinishahr", "خمینی‌شهر", 32.6856, 51.5361, "اصفهان"),
        PrayerCity("najafabad", "نجف‌آباد", 32.6344, 51.3668, "اصفهان"),
        PrayerCity("shahinshahr", "شاهین‌شهر", 32.8579, 51.5529, "اصفهان"),
        PrayerCity("shahreza", "شهرضا", 32.0089, 51.8668, "اصفهان"),
        PrayerCity("yazd", "یزد", 31.8974, 54.3569, "یزد"),
        PrayerCity("meybod", "میبد", 32.2501, 54.0166, "یزد"),
        PrayerCity("ardakan", "اردکان", 32.3100, 54.0175, "یزد"),
        PrayerCity("shahrekord", "شهرکرد", 32.3256, 50.8644, "چهارمحال و بختیاری"),
        PrayerCity("borujen", "بروجن", 31.9683, 51.2873, "چهارمحال و بختیاری"),
        // قم و مرکزی و قزوین و سمنان و زنجان
        PrayerCity("qom", "قم", 34.6416, 50.8746, "قم"),
        PrayerCity("arak", "اراک", 34.0917, 49.6892, "مرکزی"),
        PrayerCity("saveh", "ساوه", 35.0213, 50.3566, "مرکزی"),
        PrayerCity("khomein", "خمین", 33.6422, 50.0789, "مرکزی"),
        PrayerCity("mahallat", "محلات", 33.9056, 50.4573, "مرکزی"),
        PrayerCity("qazvin", "قزوین", 36.2797, 50.0049, "قزوین"),
        PrayerCity("takestan", "تاکستان", 36.0696, 49.6959, "قزوین"),
        PrayerCity("semnan", "سمنان", 35.5769, 53.3920, "سمنان"),
        PrayerCity("shahroud", "شاهرود", 36.4182, 54.9763, "سمنان"),
        PrayerCity("damghan", "دامغان", 36.1683, 54.3480, "سمنان"),
        PrayerCity("zanjan", "زنجان", 36.6736, 48.4787, "زنجان"),
        PrayerCity("abhar", "ابهر", 36.1468, 49.2180, "زنجان"),
        // فارس و بوشهر و هرمزگان و کهگیلویه
        PrayerCity("shiraz", "شیراز", 29.5918, 52.5837, "فارس"),
        PrayerCity("marvdasht", "مرودشت", 29.8742, 52.8025, "فارس"),
        PrayerCity("jahrom", "جهرم", 28.5000, 53.5605, "فارس"),
        PrayerCity("fasa", "فسا", 28.9383, 53.6482, "فارس"),
        PrayerCity("kazerun", "کازرون", 29.6195, 51.6541, "فارس"),
        PrayerCity("lar", "لار", 27.6833, 54.3417, "فارس"),
        PrayerCity("yasuj", "یاسوج", 30.6682, 51.5880, "کهگیلویه و بویراحمد"),
        PrayerCity("bushehr", "بوشهر", 28.9234, 50.8203, "بوشهر"),
        PrayerCity("borazjan", "برازجان", 29.2666, 51.2159, "بوشهر"),
        PrayerCity("bandarabbas", "بندرعباس", 27.1832, 56.2666, "هرمزگان"),
        PrayerCity("qeshm", "قشم", 26.9581, 56.2719, "هرمزگان"),
        PrayerCity("kish", "کیش", 26.5325, 53.9868, "هرمزگان"),
        PrayerCity("minab", "میناب", 27.1310, 57.0872, "هرمزگان"),
        // آذربایجان و اردبیل
        PrayerCity("tabriz", "تبریز", 38.0962, 46.2738, "آذربایجان شرقی"),
        PrayerCity("maragheh", "مراغه", 37.3919, 46.2391, "آذربایجان شرقی"),
        PrayerCity("marand", "مرند", 38.4329, 45.7749, "آذربایجان شرقی"),
        PrayerCity("mianeh", "میانه", 37.4210, 47.7150, "آذربایجان شرقی"),
        PrayerCity("ahar", "اهر", 38.4774, 47.0699, "آذربایجان شرقی"),
        PrayerCity("urmia", "ارومیه", 37.5527, 45.0761, "آذربایجان غربی"),
        PrayerCity("khoy", "خوی", 38.5503, 44.9521, "آذربایجان غربی"),
        PrayerCity("bukam", "بوکان", 36.5210, 46.2089, "آذربایجان غربی"),
        PrayerCity("mahabad", "مهاباد", 36.7631, 45.7222, "آذربایجان غربی"),
        PrayerCity("miandoab", "میاندوآب", 36.9694, 46.1027, "آذربایجان غربی"),
        PrayerCity("ardabil", "اردبیل", 38.2498, 48.2933, "اردبیل"),
        PrayerCity("parsabad", "پارس‌آباد", 39.6482, 47.9174, "اردبیل"),
        PrayerCity("meshginshahr", "مشگین‌شهر", 38.3989, 47.6820, "اردبیل"),
        // شمال (گیلان، مازندران، گلستان)
        PrayerCity("rasht", "رشت", 37.2808, 49.5832, "گیلان"),
        PrayerCity("anzali", "بندر انزلی", 37.4732, 49.4570, "گیلان"),
        PrayerCity("lahijan", "لاهیجان", 37.2071, 50.0039, "گیلان"),
        PrayerCity("astara", "آستارا", 38.4291, 48.8720, "گیلان"),
        PrayerCity("sari", "ساری", 36.5633, 53.0601, "مازندران"),
        PrayerCity("babol", "بابل", 36.5513, 52.6789, "مازندران"),
        PrayerCity("amol", "آمل", 36.4696, 52.3507, "مازندران"),
        PrayerCity("qaemshahr", "قائم‌شهر", 36.4631, 52.8601, "مازندران"),
        PrayerCity("babolsar", "بابلسر", 36.7025, 52.6576, "مازندران"),
        PrayerCity("chalus", "چالوس", 36.6550, 51.4204, "مازندران"),
        PrayerCity("ramsar", "رامسر", 36.9025, 50.6584, "مازندران"),
        PrayerCity("behshahr", "بهشهر", 36.6923, 53.5526, "مازندران"),
        PrayerCity("gorgan", "گرگان", 36.8427, 54.4439, "گلستان"),
        PrayerCity("gonbad", "گنبد کاووس", 37.2500, 55.1672, "گلستان"),
        // غرب و جنوب‌غرب
        PrayerCity("ahvaz", "اهواز", 31.3183, 48.6706, "خوزستان"),
        PrayerCity("dezful", "دزفول", 32.3834, 48.4011, "خوزستان"),
        PrayerCity("abadan", "آبادان", 30.3392, 48.3043, "خوزستان"),
        PrayerCity("khorramshahr", "خرمشهر", 30.4397, 48.1664, "خوزستان"),
        PrayerCity("behbahan", "بهبهان", 30.5959, 50.2417, "خوزستان"),
        PrayerCity("kermanshah", "کرمانشاه", 34.3142, 47.0650, "کرمانشاه"),
        PrayerCity("eslamabadgharb", "اسلام‌آباد غرب", 34.1094, 46.5275, "کرمانشاه"),
        PrayerCity("hamadan", "همدان", 34.7989, 48.5150, "همدان"),
        PrayerCity("malayer", "ملایر", 34.2969, 48.8235, "همدان"),
        PrayerCity("nahavand", "نهاوند", 34.1883, 48.3769, "همدان"),
        PrayerCity("sanandaj", "سنندج", 35.3219, 46.9862, "کردستان"),
        PrayerCity("saqqez", "سقز", 36.2499, 46.2735, "کردستان"),
        PrayerCity("marivan", "مریوان", 35.5269, 46.1760, "کردستان"),
        PrayerCity("khorramabad", "خرم‌آباد", 33.4878, 48.3558, "لرستان"),
        PrayerCity("borujerd", "بروجرد", 33.8973, 48.7516, "لرستان"),
        PrayerCity("dorud", "دورود", 33.4933, 49.0750, "لرستان"),
        PrayerCity("ilam", "ایلام", 33.6374, 46.4227, "ایلام"),
        // کرمان و سیستان و بلوچستان
        PrayerCity("kerman", "کرمان", 30.2839, 57.0834, "کرمان"),
        PrayerCity("sirjan", "سیرجان", 29.4514, 55.6814, "کرمان"),
        PrayerCity("rafsanjan", "رفسنجان", 30.4067, 55.9939, "کرمان"),
        PrayerCity("bam", "بم", 29.1060, 58.3570, "کرمان"),
        PrayerCity("jiroft", "جیرفت", 28.6781, 57.7406, "کرمان"),
        PrayerCity("zahedan", "زاهدان", 29.4963, 60.8629, "سیستان و بلوچستان"),
        PrayerCity("chabahar", "چابهار", 25.2919, 60.6430, "سیستان و بلوچستان"),
        PrayerCity("zabol", "زابل", 31.0287, 61.5012, "سیستان و بلوچستان"),
        PrayerCity("iranshahr", "ایرانشهر", 27.2024, 60.6848, "سیستان و بلوچستان")
    )

    fun cityById(id: String): PrayerCity = cities.find { it.id == id } ?: cities.first()

    fun calculate(date: CalendarDate, city: PrayerCity): DailyPrayerTimes {
        val jdn = TripleCalendar.jalaliToJdn(date.year, date.month, date.day)
        val jd = jdn.toDouble() - city.longitude / (15.0 * 24.0)

        val fajrAngle = 17.7
        val maghribAngle = 4.5
        val sunEdgeAngle = 0.833

        val fajrH = sunAngleTime(jd, city.latitude, city.longitude, city.timeZoneOffsetHours, fajrAngle, beforeNoon = true)
        val sunriseH = sunAngleTime(jd, city.latitude, city.longitude, city.timeZoneOffsetHours, sunEdgeAngle, beforeNoon = true)
        val dhuhrH = computeMidDay(jd, city.longitude, city.timeZoneOffsetHours)
        val sunsetH = sunAngleTime(jd, city.latitude, city.longitude, city.timeZoneOffsetHours, sunEdgeAngle, beforeNoon = false)
        val maghribH = sunAngleTime(jd, city.latitude, city.longitude, city.timeZoneOffsetHours, maghribAngle, beforeNoon = false)

        val nextFajrH = sunAngleTime(jd + 1.0, city.latitude, city.longitude, city.timeZoneOffsetHours, fajrAngle, beforeNoon = true)
        val nightDuration = ((nextFajrH - sunsetH) + 24.0) % 24.0
        val midnightH = (sunsetH + nightDuration / 2.0) % 24.0

        return DailyPrayerTimes(
            fajrMinutes = hoursToMinutes(fajrH),
            sunriseMinutes = hoursToMinutes(sunriseH),
            dhuhrMinutes = hoursToMinutes(dhuhrH),
            sunsetMinutes = hoursToMinutes(sunsetH),
            maghribMinutes = hoursToMinutes(maghribH),
            midnightMinutes = hoursToMinutes(midnightH)
        )
    }

    fun nextPrayer(times: DailyPrayerTimes, currentMinutesOfDay: Int): NextPrayerInfo {
        val ordered = listOf(
            "اذان صبح" to times.fajrMinutes,
            "طلوع" to times.sunriseMinutes,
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
