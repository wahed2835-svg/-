package com.example.domain

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private fun degToRad(d: Double): Double = d * Math.PI / 180.0
    private fun radToDeg(r: Double): Double = r * 180.0 / Math.PI
    private fun dSin(d: Double): Double = sin(degToRad(d))
    private fun dCos(d: Double): Double = cos(degToRad(d))
    private fun dTan(d: Double): Double = tan(degToRad(d))
    private fun dArcSin(x: Double): Double = radToDeg(asin(x.coerceIn(-1.0, 1.0)))
    private fun dArcCos(x: Double): Double = radToDeg(acos(x.coerceIn(-1.0, 1.0)))
    private fun dArcTan(x: Double): Double = radToDeg(atan(x))
    private fun dArcTan2(y: Double, x: Double): Double = radToDeg(atan2(y, x))

    private fun fixAngle(a: Double): Double {
        var angle = a - 360.0 * floor(a / 360.0)
        if (angle < 0) angle += 360.0
        return angle
    }

    private fun fixHour(h: Double): Double {
        var hour = h - 24.0 * floor(h / 24.0)
        if (hour < 0) hour += 24.0
        return hour
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dSin(g) + 0.020 * dSin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = dArcTan2(dCos(e) * dSin(l), dCos(l)) / 15.0
        val decl = dArcSin(dSin(e) * dSin(l))
        val eqT = q / 15.0 - fixHour(ra)
        return decl to eqT
    }

    private fun hourAngleHours(lat: Double, decl: Double, angle: Double): Double {
        val cosH = (-dSin(angle) - dSin(lat) * dSin(decl)) / (dCos(lat) * dCos(decl))
        return if (cosH in -1.0..1.0) {
            dArcCos(cosH) / 15.0
        } else {
            Double.NaN
        }
    }

    private fun asrFactorAngle(lat: Double, decl: Double, shadowFactor: Double): Double {
        val diff = abs(lat - decl)
        return -dArcTan(1.0 / (shadowFactor + dTan(diff)))
    }

    fun calculateDaySchedule(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        latitude: Double,
        longitude: Double,
        timezoneOffsetHours: Double,
        method: CalculationMethod,
        asrMethod: AsrMethod,
        offsets: PrayerOffsets,
        referenceNowMillis: Long = System.currentTimeMillis()
    ): List<PrayerTimeEntry> {
        val jd = julianDate(year, monthZeroBased + 1, dayOfMonth) - longitude / (15.0 * 24.0)
        val (decl, eqT) = sunPosition(jd + 0.5)

        val dhuhrUtc = 12.0 - eqT - longitude / 15.0
        val dhuhr = fixHour(dhuhrUtc + timezoneOffsetHours)

        val sunriseDiff = hourAngleHours(latitude, decl, 0.833)
        val sunrise = if (sunriseDiff.isNaN()) dhuhr - 6.0 else dhuhr - sunriseDiff
        val sunset = if (sunriseDiff.isNaN()) dhuhr + 6.0 else dhuhr + sunriseDiff

        val nightDuration = fixHour(sunrise + 24.0 - sunset)

        val fajrDiff = hourAngleHours(latitude, decl, method.fajrAngle)
        val fajr = if (fajrDiff.isNaN()) {
            sunrise - nightDuration * (method.fajrAngle / 60.0)
        } else {
            dhuhr - fajrDiff
        }

        val asrAngle = asrFactorAngle(latitude, decl, asrMethod.shadowFactor)
        val asrDiff = hourAngleHours(latitude, decl, asrAngle)
        val asr = if (asrDiff.isNaN()) dhuhr + 3.5 else dhuhr + asrDiff

        val maghrib = sunset

        val isha = if (method.ishaIntervalMinutes != null) {
            maghrib + method.ishaIntervalMinutes / 60.0
        } else {
            val ishaAngle = method.ishaAngle ?: 17.0
            val ishaDiff = hourAngleHours(latitude, decl, ishaAngle)
            if (ishaDiff.isNaN()) {
                sunset + nightDuration * (ishaAngle / 60.0)
            } else {
                dhuhr + ishaDiff
            }
        }

        val tzId = String.format("GMT%+03d:%02d",
            timezoneOffsetHours.toInt(),
            abs(((timezoneOffsetHours - timezoneOffsetHours.toInt()) * 60).roundToInt())
        )
        val baseCalendar = Calendar.getInstance(TimeZone.getTimeZone(tzId)).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val midnightMillis = baseCalendar.timeInMillis

        val rawMap = listOf(
            PrayerType.FAJR to fajr,
            PrayerType.SUNRISE to sunrise,
            PrayerType.DHUHR to dhuhr,
            PrayerType.ASR to asr,
            PrayerType.MAGHRIB to maghrib,
            PrayerType.ISHA to isha
        )

        val entries = rawMap.map { (type, hours) ->
            val totalMinutesRaw = (hours * 60.0).roundToInt() + offsets.get(type)
            val normalizedMinutes = ((totalMinutesRaw % 1440) + 1440) % 1440
            PrayerTimeEntry(
                type = type,
                minutesFromMidnight = normalizedMinutes,
                timeMillis = midnightMillis + normalizedMinutes * 60_000L
            )
        }

        val nextIdx = entries.indexOfFirst { it.timeMillis > referenceNowMillis }
        return entries.mapIndexed { idx, entry ->
            entry.copy(isNext = idx == nextIdx)
        }
    }

    fun formatMinutes(minutesFromMidnight: Int, use24Hour: Boolean): String {
        val norm = ((minutesFromMidnight % 1440) + 1440) % 1440
        val hour24 = norm / 60
        val min = norm % 60
        return if (use24Hour) {
            String.format("%02d:%02d", hour24, min)
        } else {
            val period = if (hour24 < 12) "ص" else "م"
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            String.format("%d:%02d %s", hour12, min, period)
        }
    }
}
