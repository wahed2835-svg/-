package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

data class SalawatIntervalOption(
    val minutes: Int,
    val arabicLabel: String,
    val shortLabel: String
)

object SalawatAlarmScheduler {

    const val EXTRA_INTERVAL_MINUTES = "extra_salawat_interval_minutes"
    private const val REQUEST_CODE = 9001

    val intervalOptions: List<SalawatIntervalOption> = listOf(
        SalawatIntervalOption(1, "كل دقيقة واحدة", "1 دقيقة"),
        SalawatIntervalOption(5, "كل 5 دقائق", "5 دقائق"),
        SalawatIntervalOption(30, "كل 30 دقيقة", "30 دقيقة"),
        SalawatIntervalOption(60, "كل ساعة", "1 ساعة"),
        SalawatIntervalOption(180, "كل 3 ساعات", "3 ساعات"),
        SalawatIntervalOption(360, "كل 6 ساعات", "6 ساعات")
    )

    fun labelForMinutes(minutes: Int): String =
        intervalOptions.firstOrNull { it.minutes == minutes }?.arabicLabel ?: "كل $minutes دقيقة"

    fun shortLabelForMinutes(minutes: Int): String =
        intervalOptions.firstOrNull { it.minutes == minutes }?.shortLabel ?: "$minutes د"

    fun scheduleNext(context: Context, intervalMinutes: Int): Long {
        val safeMinutes = intervalMinutes.coerceAtLeast(1)
        val triggerAt = System.currentTimeMillis() + safeMinutes * 60_000L
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SalawatAlarmReceiver::class.java).apply {
            putExtra(EXTRA_INTERVAL_MINUTES, safeMinutes)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (PrayerAlarmScheduler.canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        }
        return triggerAt
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SalawatAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
