package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != "android.intent.action.QUICKBOOT_POWERON"
        ) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SettingsRepository(context)
                val settings = repo.settingsFlow.first()
                val enabledAlarms = AppDatabase.getInstance(context).alarmDao().getEnabledAlarms()
                enabledAlarms.forEach { alarm ->
                    PrayerAlarmScheduler.schedule(context, alarm, settings.muazzinId)
                }
                if (settings.salawatEnabled) {
                    val nextTrigger = SalawatAlarmScheduler.scheduleNext(
                        context,
                        settings.salawatIntervalMinutes
                    )
                    repo.updateSalawatNextTrigger(nextTrigger)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
