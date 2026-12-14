package com.example

import com.example.calendar.GregorianDate
import com.example.calendar.JalaliDate
import com.example.calendar.PersianCalendarEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersianCalendarEngineTest {

    @Test
    fun knownGregorianToJalaliDatesMatchExpected() {
        assertEquals(JalaliDate(1405, 9, 23), GregorianDate(2026, 12, 14).toJalali())
        assertEquals(JalaliDate(1405, 1, 1), GregorianDate(2026, 3, 21).toJalali())
        assertEquals(JalaliDate(1403, 12, 30), GregorianDate(2025, 3, 20).toJalali())
        assertEquals(JalaliDate(1404, 1, 1), GregorianDate(2025, 3, 21).toJalali())
    }

    @Test
    fun jalaliLeapYearsAndMonthLengthsAreAccurate() {
        assertTrue(PersianCalendarEngine.isJalaliLeapYear(1403))
        assertFalse(PersianCalendarEngine.isJalaliLeapYear(1404))
        assertFalse(PersianCalendarEngine.isJalaliLeapYear(1405))
        assertEquals(30, PersianCalendarEngine.jalaliMonthLength(1403, 12))
        assertEquals(29, PersianCalendarEngine.jalaliMonthLength(1405, 12))
        assertEquals(31, PersianCalendarEngine.jalaliMonthLength(1405, 1))
        assertEquals(30, PersianCalendarEngine.jalaliMonthLength(1405, 9))
    }

    @Test
    fun roundTripConversionAcrossYearsIsExact() {
        val start = GregorianDate(2024, 1, 1)
        for (offset in 0..1200) {
            val g = start.plusDays(offset)
            val j = g.toJalali()
            assertEquals(g, j.toGregorian())
        }
    }

    @Test
    fun persianDayOfWeekStartsOnSaturday() {
        // 2026-12-14 is Monday -> شنبه=0, یکشنبه=1, دوشنبه=2
        assertEquals(2, GregorianDate(2026, 12, 14).persianDayOfWeek())
        // 2026-12-18 is Friday -> جمعه=6
        assertEquals(6, GregorianDate(2026, 12, 18).persianDayOfWeek())
        // 2026-12-19 is Saturday -> شنبه=0
        assertEquals(0, GregorianDate(2026, 12, 19).persianDayOfWeek())
    }
}
