package com.example.domain

import java.util.Calendar
import kotlin.math.floor

object HijriCalendarHelper {

    private val hijriMonths = arrayOf(
        "محرم",
        "صفر",
        "ربيع الأول",
        "ربيع الثاني",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوال",
        "ذو القعدة",
        "ذو الحجة"
    )

    private val gregorianMonths = arrayOf(
        "يناير",
        "فبراير",
        "مارس",
        "أبريل",
        "مايو",
        "يونيو",
        "يوليو",
        "أغسطس",
        "سبتمبر",
        "أكتوبر",
        "نوفمبر",
        "ديسمبر"
    )

    private val arabicWeekdays = arrayOf(
        "الأحد",
        "الاثنين",
        "الثلاثاء",
        "الأربعاء",
        "الخميس",
        "الجمعة",
        "السبت"
    )

    fun formatGregorianArabic(calendar: Calendar): String {
        val weekday = arabicWeekdays[(calendar.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = gregorianMonths[calendar.get(Calendar.MONTH).coerceIn(0, 11)]
        val year = calendar.get(Calendar.YEAR)
        return "$weekday، $day $month $year"
    }

    data class HijriDate(val day: Int, val month: Int, val year: Int)

    data class RamadanCountdown(
        val isRamadan: Boolean,
        val currentRamadanDay: Int,
        val daysRemaining: Int
    )

    fun isFriday(calendar: Calendar): Boolean =
        calendar.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

    fun toHijri(calendar: Calendar): HijriDate {
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)

        val jd = if ((year > 1582) || (year == 1582 && month > 10) || (year == 1582 && month == 10 && day > 14)) {
            ((1461 * (year + 4800 + ((month - 14) / 12))) / 4) +
                ((367 * (month - 2 - 12 * ((month - 14) / 12))) / 12) -
                ((3 * ((year + 4900 + ((month - 14) / 12)) / 100)) / 4) +
                day - 32075
        } else {
            367 * year - ((7 * (year + 5001 + ((month - 9) / 7))) / 4) +
                ((275 * month) / 9) + day + 1729777
        }

        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0).toInt()) * (floor((50 * l2) / 17719.0).toInt()) +
            (floor(l2 / 5670.0).toInt()) * (floor((43 * l2) / 15238.0).toInt())
        val l3 = l2 - (floor((30 - j) / 15.0).toInt()) * (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) * (floor((15238 * j) / 43.0).toInt()) + 29
        val hMonth = floor((24 * l3) / 709.0).toInt()
        val hDay = l3 - floor((709 * hMonth) / 24.0).toInt()
        val hYear = 30 * n + j - 30
        return HijriDate(day = hDay, month = hMonth, year = hYear)
    }

    /**
     * Kuwaiti tabular Islamic calendar algorithm (accurate offline conversion).
     */
    fun formatHijriArabic(calendar: Calendar): String {
        val hijri = toHijri(calendar)
        val monthName = hijriMonths[(hijri.month - 1).coerceIn(0, 11)]
        return "${hijri.day} $monthName ${hijri.year} هـ"
    }

    /**
     * Calculates exact days remaining until 1 Ramadan using the same Hijri converter
     * so the countdown always matches the displayed Hijri date.
     */
    fun getRamadanCountdown(calendar: Calendar): RamadanCountdown {
        val today = toHijri(calendar)
        if (today.month == 9) {
            return RamadanCountdown(
                isRamadan = true,
                currentRamadanDay = today.day,
                daysRemaining = 0
            )
        }
        val cursor = (calendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        for (offset in 1..366) {
            cursor.add(Calendar.DAY_OF_YEAR, 1)
            val h = toHijri(cursor)
            if (h.month == 9 && h.day == 1) {
                return RamadanCountdown(
                    isRamadan = false,
                    currentRamadanDay = 0,
                    daysRemaining = offset
                )
            }
        }
        return RamadanCountdown(isRamadan = false, currentRamadanDay = 0, daysRemaining = 0)
    }

    fun formatArabicDaysCount(days: Int): String = when {
        days <= 0 -> "اليوم"
        days == 1 -> "يوم واحد"
        days == 2 -> "يومان"
        days in 3..10 -> "$days أيام"
        else -> "$days يوماً"
    }
}
