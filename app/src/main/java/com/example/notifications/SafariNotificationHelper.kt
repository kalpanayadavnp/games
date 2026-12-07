package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppLanguage
import java.util.Calendar

data class ReminderConfig(
    val enabled: Boolean = false,
    val hour: Int = 17,
    val minute: Int = 30,
    val customTitle: String = "Aarav's Safari Time!",
    val customMessage: String = "2 months to Class 2! Let's win 3 golden stars today!"
)

object SafariNotificationHelper {

    const val CHANNEL_ID = "safari_daily_reminders"
    private const val NOTIFICATION_ID = 2026
    private const val ALARM_REQUEST_CODE = 7788
    private const val PREFS_NAME = "safari_reminders"

    private const val KEY_ENABLED = "reminder_enabled"
    private const val KEY_HOUR = "reminder_hour"
    private const val KEY_MINUTE = "reminder_minute"
    private const val KEY_TITLE = "reminder_title"
    private const val KEY_MESSAGE = "reminder_message"

    fun loadConfig(context: Context, language: AppLanguage): ReminderConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val defaultTitle = if (language == AppLanguage.NEPALI) {
            "आरवको सफारी समय!"
        } else {
            "Aarav's Safari Time!"
        }
        val defaultMessage = if (language == AppLanguage.NEPALI) {
            "कक्षा २ को तयारीका लागि आज ३ सुनौला तारा जितौँ!"
        } else {
            "2 months to Class 2! Let's play Multiplication & Reading!"
        }
        return ReminderConfig(
            enabled = prefs.getBoolean(KEY_ENABLED, false),
            hour = prefs.getInt(KEY_HOUR, 17),
            minute = prefs.getInt(KEY_MINUTE, 30),
            customTitle = prefs.getString(KEY_TITLE, defaultTitle) ?: defaultTitle,
            customMessage = prefs.getString(KEY_MESSAGE, defaultMessage) ?: defaultMessage
        )
    }

    fun saveConfig(context: Context, config: ReminderConfig) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, config.enabled)
            .putInt(KEY_HOUR, config.hour)
            .putInt(KEY_MINUTE, config.minute)
            .putString(KEY_TITLE, config.customTitle.trim())
            .putString(KEY_MESSAGE, config.customMessage.trim())
            .apply()

        if (config.enabled) {
            scheduleDailyReminder(context, config.hour, config.minute)
        } else {
            cancelDailyReminder(context)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Aarav's Learning Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Customized daily Class 1 to Class 2 safari study reminders"
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun showCustomNotificationNow(
        context: Context,
        title: String,
        message: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val aaravBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_aarav_cartoon)
        }.getOrNull()

        val safeTitle = title.trim().ifBlank { "Aarav's Safari Time!" }
        val safeMessage = message.trim().ifBlank { "Let's earn 3 golden stars today!" }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(safeTitle)
            .setContentText(safeMessage)
            .setStyle(NotificationCompat.BigTextStyle().bigText(safeMessage))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)

        if (aaravBitmap != null) {
            builder.setLargeIcon(aaravBitmap)
        }

        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun scheduleDailyReminder(context: Context, hour: Int, minute: Int) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, SafariReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, SafariReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
