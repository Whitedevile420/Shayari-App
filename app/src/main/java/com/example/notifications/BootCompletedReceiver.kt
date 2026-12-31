package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val prefs = UserPreferencesRepository(context).prefsFlow.first()
                    if (prefs.dailyNotifEnabled) {
                        DailyShayariNotificationManager.scheduleDaily(
                            context,
                            prefs.notifHour,
                            prefs.notifMinute
                        )
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
