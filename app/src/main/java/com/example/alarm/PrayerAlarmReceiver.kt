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
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.MuazzinCatalog

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra(PrayerAlarmScheduler.EXTRA_ALARM_ID, 1001)
        val label = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_ALARM_LABEL) ?: "منبه الصلاة"
        val vibrateOnly = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_VIBRATE_ONLY, false)
        val muazzinId = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_MUAZZIN_ID) ?: "adhan_makkah"
        val muazzin = MuazzinCatalog.findById(muazzinId)

        val channelId = if (vibrateOnly) {
            CHANNEL_VIBRATE_ID
        } else {
            "al_muazzin_adhan_${muazzin.id}"
        }
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        ensureChannels(context, notificationManager, channelId, muazzin.id, muazzin.arabicName, vibrateOnly)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            alarmId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("المؤذن")
            .setContentText("حان موعد: $label")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        notificationManager.notify(alarmId, notification)

        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 450, 250, 450, 250, 450), -1)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(longArrayOf(0, 450, 250, 450), -1)
        }
    }

    private fun ensureChannels(
        context: Context,
        manager: NotificationManager,
        channelId: String,
        muazzinId: String,
        muazzinName: String,
        vibrateOnly: Boolean
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        if (vibrateOnly) {
            val vibrateChannel = NotificationChannel(
                CHANNEL_VIBRATE_ID,
                "تنبيهات الصلاة (اهتزاز)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات الصلاة بالاهتزاز فقط"
                setSound(null, null)
                enableVibration(true)
            }
            manager.createNotificationChannel(vibrateChannel)
            return
        }

        val rawResId = MuazzinCatalog.resolveRawResId(context, muazzinId)
        val soundUri = Uri.parse(
            "${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/$rawResId"
        )
        val soundChannel = NotificationChannel(
            channelId,
            "أذان: $muazzinName",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "إشعار ومنبه الصلاة بصوت $muazzinName"
            setSound(
                soundUri,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            enableVibration(true)
        }
        manager.createNotificationChannel(soundChannel)
    }

    companion object {
        private const val CHANNEL_VIBRATE_ID = "al_muazzin_alarm_vibrate"
    }
}
