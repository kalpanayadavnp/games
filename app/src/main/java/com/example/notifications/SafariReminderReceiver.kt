package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AppLanguage

class SafariReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences("safari_prefs", Context.MODE_PRIVATE)
        val lang = AppLanguage.fromCode(prefs.getString("app_language", AppLanguage.ENGLISH.code))
        val config = SafariNotificationHelper.loadConfig(context, lang)
        if (config.enabled) {
            SafariNotificationHelper.showCustomNotificationNow(
                context = context,
                title = config.customTitle,
                message = config.customMessage
            )
        }
    }
}
