package com.example.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SalawatAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val fallbackInterval = intent.getIntExtra(SalawatAlarmScheduler.EXTRA_INTERVAL_MINUTES, 30)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SettingsRepository(appContext)
                val settings = repo.settingsFlow.first()
                if (!settings.salawatEnabled) {
                    SalawatAlarmScheduler.cancel(appContext)
                    return@launch
                }

                val interval = settings.salawatIntervalMinutes.takeIf { it > 0 } ?: fallbackInterval
                postSalawatNotification(appContext)
                val nextTrigger = SalawatAlarmScheduler.scheduleNext(appContext, interval)
                repo.updateSalawatNextTrigger(nextTrigger)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun postSalawatNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(context, manager)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("صلِّ على النبي ﷺ")
            .setContentText("اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setOnlyAlertOnce(false)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        // Cancel first so Android re-alerts cleanly on repeating interval reminders
        manager.cancel(NOTIFICATION_ID)
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun ensureChannel(context: Context, manager: NotificationManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val soundUri = Uri.parse(
            "${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.salli_ala_muhammad}"
        )
        val channel = NotificationChannel(
            CHANNEL_ID,
            "تذكير الصلاة على النبي ﷺ",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تنبيه صوتي دوري للتذكير بالصلاة على النبي محمد ﷺ"
            setSound(
                soundUri,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "al_muazzin_salawat_voice_v1"
        const val NOTIFICATION_ID = 9001
    }
}
