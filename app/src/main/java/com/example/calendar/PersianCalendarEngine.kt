package com.example.calendar

import java.util.Calendar
import java.util.Locale

data class GregorianDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<GregorianDate> {

    fun toDateKey(): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun toJdn(): Int = PersianCalendarEngine.gregorianToJdn(year, month, day)

    fun toJalali(): JalaliDate = PersianCalendarEngine.jdnToJalali(toJdn())

    fun toHijri(): HijriDate = PersianCalendarEngine.jdnToHijri(toJdn())

    /** 0 = شنبه (Saturday) .. 6 = جمعه (Friday) */
    fun persianDayOfWeek(): Int = (toJdn() + 2) % 7

    fun plusDays(days: Int): GregorianDate = PersianCalendarEngine.jdnToGregorian(toJdn() + days)

    override fun compareTo(other: GregorianDate): Int =
        compareValuesBy(this, other, { it.year }, { it.month }, { it.day })

    companion object {
        fun today(): GregorianDate {
            val cal = Calendar.getInstance()
            return GregorianDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun fromDateKey(dateKey: String): GregorianDate? {
            val parts = dateKey.split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (m !in 1..12 || d !in 1..31) return null
            return GregorianDate(y, m, d)
        }
    }
}

data class JalaliDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<JalaliDate> {

    fun toJdn(): Int = PersianCalendarEngine.jalaliToJdn(year, month, day)

    fun toGregorian(): GregorianDate = PersianCalendarEngine.jdnToGregorian(toJdn())

    fun toHijri(): HijriDate = PersianCalendarEngine.jdnToHijri(toJdn())

    fun toDateKey(): String = toGregorian().toDateKey()

    /** 0 = شنبه .. 6 = جمعه */
    fun persianDayOfWeek(): Int = (toJdn() + 2) % 7

    fun plusDays(days: Int): JalaliDate = PersianCalendarEngine.jdnToJalali(toJdn() + days)

    fun plusMonths(delta: Int): JalaliDate {
        val totalMonths = (year * 12 + (month - 1)) + delta
        val newYear = Math.floorDiv(totalMonths, 12)
        val newMonth = Math.floorMod(totalMonths, 12) + 1
        val maxDay = PersianCalendarEngine.jalaliMonthLength(newYear, newMonth)
        return JalaliDate(newYear, newMonth, day.coerceAtMost(maxDay))
    }

    fun formatFullPersian(): String =
        "${PersianCalendarEngine.persianWeekdayName(persianDayOfWeek())} ${PersianCalendarEngine.toPersianDigits(day)} ${PersianCalendarEngine.persianMonthName(month)} ${PersianCalendarEngine.toPersianDigits(year)}"

    fun formatShortPersian(): String =
        "${PersianCalendarEngine.toPersianDigits(day)} ${PersianCalendarEngine.persianMonthName(month)} ${PersianCalendarEngine.toPersianDigits(year)}"

    override fun compareTo(other: JalaliDate): Int =
        compareValuesBy(this, other, { it.year }, { it.month }, { it.day })

    companion object {
        fun today(): JalaliDate = GregorianDate.today().toJalali()
    }
}

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..30
) {
    fun toJdn(): Int = PersianCalendarEngine.hijriToJdn(year, month, day)

    fun toGregorian(): GregorianDate = PersianCalendarEngine.jdnToGregorian(toJdn())

    fun toJalali(): JalaliDate = PersianCalendarEngine.jdnToJalali(toJdn())

    fun formatPersian(): String =
        "${PersianCalendarEngine.toPersianDigits(day)} ${PersianCalendarEngine.hijriMonthNamePersian(month)} ${PersianCalendarEngine.toPersianDigits(year)}"
}

object PersianCalendarEngine {

    private val JALALI_BREAKS = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
        1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    private val PERSIAN_MONTHS = arrayOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    private val PERSIAN_WEEKDAYS = arrayOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    )

    private val PERSIAN_WEEKDAYS_SHORT = arrayOf(
        "ش", "ی", "د", "س", "چ", "پ", "ج"
    )

    private val GREGORIAN_MONTHS_PERSIAN = arrayOf(
        "ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
        "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر"
    )

    private val HIJRI_MONTHS_PERSIAN = arrayOf(
        "محرم", "صفر", "ربیع‌الاول", "ربیع‌الثانی", "جمادی‌الاول", "جمادی‌الثانی",
        "رجب", "شعبان", "رمضان", "شوال", "ذی‌القعده", "ذی‌الحجه"
    )

    fun persianMonthName(month: Int): String =
        PERSIAN_MONTHS.getOrElse(month - 1) { "" }

    fun persianWeekdayName(dayIndex: Int): String =
        PERSIAN_WEEKDAYS.getOrElse(Math.floorMod(dayIndex, 7)) { "" }

    fun persianWeekdayShort(dayIndex: Int): String =
        PERSIAN_WEEKDAYS_SHORT.getOrElse(Math.floorMod(dayIndex, 7)) { "" }

    fun gregorianMonthNamePersian(month: Int): String =
        GREGORIAN_MONTHS_PERSIAN.getOrElse(month - 1) { "" }

    fun hijriMonthNamePersian(month: Int): String =
        HIJRI_MONTHS_PERSIAN.getOrElse(month - 1) { "" }

    fun formatGregorianPersian(date: GregorianDate): String =
        "${toPersianDigits(date.day)} ${gregorianMonthNamePersian(date.month)} ${toPersianDigits(date.year)}"

    fun toPersianDigits(number: Int): String = toPersianDigits(number.toString())

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '0'..'9' -> sb.append(('۰'.code + (ch - '0')).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatMinutesPersian(totalMinutes: Long): String {
        val clamped = totalMinutes.coerceIn(0L, 1439L)
        val h = (clamped / 60).toInt()
        val m = (clamped % 60).toInt()
        return toPersianDigits(String.format(Locale.US, "%02d:%02d", h, m))
    }

    fun gregorianToJdn(gy: Int, gm: Int, gd: Int): Int {
        val a = (14 - gm) / 12
        val y = gy + 4800 - a
        val m = gm + 12 * a - 3
        return gd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun jdnToGregorian(jdn: Int): GregorianDate {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + (m / 10)
        return GregorianDate(year, month, day)
    }

    private data class JalCalResult(val leap: Int, val gy: Int, val march: Int)

    private fun jalCal(jy: Int): JalCalResult {
        val bl = JALALI_BREAKS.size
        val gy = jy + 621
        var leapJ = -14
        var jp = JALALI_BREAKS[0]
        var jump = 0

        for (i in 1 until bl) {
            val jm = JALALI_BREAKS[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            jp = jm
        }
        var n = jy - jp
        leapJ += (n / 33) * 8 + ((n % 33) + 3) / 4
        if (jump % 33 == 4 && jump - n == 4) {
            leapJ += 1
        }
        val leapG = gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150
        val march = 20 + leapJ - leapG

        if (jump - n < 6) {
            n = n - jump + ((jump + 4) / 33) * 33
        }
        var leap = (((n + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4
        return JalCalResult(leap, gy, march)
    }

    fun isJalaliLeapYear(jy: Int): Boolean = jalCal(jy).leap == 0

    fun jalaliMonthLength(jy: Int, jm: Int): Int = when {
        jm <= 6 -> 31
        jm <= 11 -> 30
        isJalaliLeapYear(jy) -> 30
        else -> 29
    }

    fun isGregorianLeapYear(gy: Int): Boolean =
        (gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)

    fun gregorianMonthLength(gy: Int, gm: Int): Int = when (gm) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isGregorianLeapYear(gy)) 29 else 28
        else -> 30
    }

    fun jalaliToJdn(jy: Int, jm: Int, jd: Int): Int {
        val r = jalCal(jy)
        return gregorianToJdn(r.gy, 3, r.march) + (jm - 1) * 31 - (jm / 7) * (jm - 7) + jd - 1
    }

    fun jdnToJalali(jdn: Int): JalaliDate {
        val gy = jdnToGregorian(jdn).year
        var jy = gy - 621
        val r = jalCal(jy)
        val jdn1f = gregorianToJdn(gy, 3, r.march)
        var k = jdn - jdn1f
        if (k >= 0) {
            if (k <= 185) {
                val jm = 1 + k / 31
                val jd = (k % 31) + 1
                return JalaliDate(jy, jm, jd)
            } else {
                k -= 186
            }
        } else {
            jy -= 1
            k += 179
            if (r.leap == 1) k += 1
        }
        val jm = 7 + k / 30
        val jd = (k % 30) + 1
        return JalaliDate(jy, jm, jd)
    }

    fun jdnToHijri(jdn: Int): HijriDate {
        var l = jdn - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val month = (24 * l) / 709
        val day = l - (709 * month) / 24
        val year = 30 * n + j - 30
        return HijriDate(year, month, day)
    }

    fun hijriToJdn(hy: Int, hm: Int, hd: Int): Int {
        return ((11 * hy + 3) / 30) + 354 * hy + 30 * hm - ((hm - 1) / 2) + hd + 1948440 - 385
    }

    fun hijriMonthLength(hy: Int, hm: Int): Int {
        val start = hijriToJdn(hy, hm, 1)
        val next = if (hm == 12) hijriToJdn(hy + 1, 1, 1) else hijriToJdn(hy, hm + 1, 1)
        return (next - start).coerceIn(29, 30)
    }
}
