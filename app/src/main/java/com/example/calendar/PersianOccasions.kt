package com.example.calendar

data class CalendarOccasion(
    val title: String,
    val isHoliday: Boolean
)

object PersianOccasions {

    private val jalaliOccasions: Map<Pair<Int, Int>, List<CalendarOccasion>> = mapOf(
        (1 to 1) to listOf(CalendarOccasion("جشن نوروز (آغاز سال نو)", true)),
        (1 to 2) to listOf(CalendarOccasion("عید نوروز", true)),
        (1 to 3) to listOf(CalendarOccasion("عید نوروز", true)),
        (1 to 4) to listOf(CalendarOccasion("عید نوروز", true)),
        (1 to 6) to listOf(CalendarOccasion("روز امید و شادباش‌نویسی", false)),
        (1 to 12) to listOf(CalendarOccasion("روز جمهوری اسلامی ایران", true)),
        (1 to 13) to listOf(CalendarOccasion("جشن سیزده‌به‌در (روز طبیعت)", true)),
        (2 to 1) to listOf(CalendarOccasion("روز بزرگداشت سعدی", false)),
        (2 to 3) to listOf(CalendarOccasion("روز بزرگداشت شیخ بهایی", false)),
        (2 to 10) to listOf(CalendarOccasion("روز ملی خلیج فارس", false)),
        (2 to 12) to listOf(CalendarOccasion("روز معلم", false)),
        (2 to 25) to listOf(CalendarOccasion("روز بزرگداشت حکیم ابوالقاسم فردوسی", false)),
        (2 to 28) to listOf(CalendarOccasion("روز بزرگداشت حکیم عمر خیام", false)),
        (3 to 14) to listOf(CalendarOccasion("رحلت امام خمینی (ره)", true)),
        (3 to 15) to listOf(CalendarOccasion("قیام ۱۵ خرداد", true)),
        (4 to 1) to listOf(CalendarOccasion("آغاز فصل تابستان", false)),
        (4 to 13) to listOf(CalendarOccasion("جشن تیرگان", false)),
        (4 to 14) to listOf(CalendarOccasion("روز قلم", false)),
        (5 to 7) to listOf(CalendarOccasion("جشن امردادگان", false)),
        (6 to 1) to listOf(CalendarOccasion("روز بزرگداشت ابوعلی سینا (روز پزشک)", false)),
        (6 to 4) to listOf(CalendarOccasion("جشن شهریورگان", false)),
        (6 to 5) to listOf(CalendarOccasion("روز بزرگداشت محمدبن زکریای رازی (روز داروساز)", false)),
        (6 to 11) to listOf(CalendarOccasion("روز صنعت چاپ", false)),
        (6 to 27) to listOf(CalendarOccasion("روز شعر و ادب فارسی (بزرگداشت شهریار)", false)),
        (7 to 1) to listOf(CalendarOccasion("آغاز فصل پاییز", false)),
        (7 to 8) to listOf(CalendarOccasion("روز بزرگداشت مولوی", false)),
        (7 to 10) to listOf(CalendarOccasion("جشن مهرگان", false)),
        (7 to 20) to listOf(CalendarOccasion("روز بزرگداشت حافظ", false)),
        (8 to 7) to listOf(CalendarOccasion("روز بزرگداشت کوروش بزرگ", false)),
        (8 to 10) to listOf(CalendarOccasion("جشن آبانگان", false)),
        (8 to 13) to listOf(CalendarOccasion("روز دانش‌آموز", false)),
        (9 to 9) to listOf(CalendarOccasion("جشن آذرگان", false)),
        (9 to 16) to listOf(CalendarOccasion("روز دانشجو", false)),
        (9 to 25) to listOf(CalendarOccasion("روز پژوهش", false)),
        (9 to 30) to listOf(CalendarOccasion("شب یلدا (جشن شب چله)", false)),
        (10 to 1) to listOf(CalendarOccasion("آغاز فصل زمستان (جشن دیگان)", false)),
        (11 to 10) to listOf(CalendarOccasion("جشن سده", false)),
        (11 to 22) to listOf(CalendarOccasion("پیروزی انقلاب اسلامی", true)),
        (11 to 29) to listOf(CalendarOccasion("جشن سپندارمذگان (روز عشق ایرانی)", false)),
        (12 to 5) to listOf(CalendarOccasion("روز بزرگداشت خواجه نصیرالدین طوسی (روز مهندس)", false)),
        (12 to 15) to listOf(CalendarOccasion("روز درختکاری", false)),
        (12 to 29) to listOf(CalendarOccasion("روز ملی شدن صنعت نفت ایران", true))
    )

    private val hijriOccasions: Map<Pair<Int, Int>, List<CalendarOccasion>> = mapOf(
        (1 to 9) to listOf(CalendarOccasion("تاسوعای حسینی", true)),
        (1 to 10) to listOf(CalendarOccasion("عاشورای حسینی", true)),
        (2 to 20) to listOf(CalendarOccasion("اربعین حسینی", true)),
        (2 to 28) to listOf(CalendarOccasion("رحلت پیامبر اکرم (ص) و شهادت امام حسن مجتبی (ع)", true)),
        (2 to 29) to listOf(CalendarOccasion("شهادت امام رضا (ع)", true)),
        (3 to 17) to listOf(CalendarOccasion("میلاد پیامبر اکرم (ص) و امام جعفر صادق (ع)", true)),
        (6 to 3) to listOf(CalendarOccasion("شهادت حضرت فاطمه زهرا (س)", true)),
        (7 to 13) to listOf(CalendarOccasion("ولادت امام علی (ع) و روز پدر", true)),
        (7 to 27) to listOf(CalendarOccasion("مبعث پیامبر اکرم (ص)", true)),
        (8 to 15) to listOf(CalendarOccasion("ولادت حضرت مهدی (عج) - نیمه شعبان", true)),
        (9 to 21) to listOf(CalendarOccasion("شهادت امام علی (ع)", true)),
        (10 to 1) to listOf(CalendarOccasion("عید سعید فطر", true)),
        (10 to 25) to listOf(CalendarOccasion("شهادت امام جعفر صادق (ع)", true)),
        (12 to 10) to listOf(CalendarOccasion("عید سعید قربان", true)),
        (12 to 18) to listOf(CalendarOccasion("عید سعید غدیر خم", true))
    )

    fun occasionsFor(jalali: JalaliDate, hijri: HijriDate): List<CalendarOccasion> {
        val list = mutableListOf<CalendarOccasion>()
        jalaliOccasions[jalali.month to jalali.day]?.let { list.addAll(it) }
        hijriOccasions[hijri.month to hijri.day]?.let { list.addAll(it) }
        return list
    }

    fun isHoliday(jalali: JalaliDate, hijri: HijriDate): Boolean {
        if (jalali.persianDayOfWeek() == 6) return true // جمعه
        return occasionsFor(jalali, hijri).any { it.isHoliday }
    }
}
