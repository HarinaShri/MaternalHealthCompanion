package com.agcodehers.maternalhealth.managers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.agcodehers.maternalhealth.MainActivity
import com.agcodehers.maternalhealth.R
import com.agcodehers.maternalhealth.models.MedicineReminder
import com.agcodehers.maternalhealth.models.DietPlan

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra("name") ?: "Plan"
        val id   = intent.getStringExtra("id")   ?: name
        val time = intent.getStringExtra("time") ?: ""
        val isDiet = intent.getBooleanExtra("isDiet", false)

        Log.d("ReminderReceiver", "Alarm fired for $name ($id), Diet=$isDiet")

        val title = if (isDiet) "🥗 Time for your meal!" else "💊 Time for your medicine!"
        val message = if (isDiet) "It's time for: $name" else "Please take your $name now."
        val bigText = if (isDiet) 
            "Your scheduled meal '$name' is ready. Proper nutrition is key for you and your baby! 🍎" 
            else "It's time to take $name. Stay consistent for a healthy pregnancy! 🌸"

        // --- Use TTS ---
        val reminderManager = ReminderManager(context)
        reminderManager.speakReminder("$title. $message")

        // --- Show notification ---
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = if (isDiet) "diet_channel" else "medicine_channel"
            val channelName = if (isDiet) "Diet Reminders" else "Medicine Reminders"
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily reminders for $channelName"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val channelId = if (isDiet) "diet_channel" else "medicine_channel"
        val actionIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val tapPendingIntent = PendingIntent.getActivity(
            context,
            id.hashCode(),
            actionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(tapPendingIntent)
            .build()

        notificationManager.notify(id.hashCode(), notification)

        // --- Self-reschedule for next day ---
        if (id.isNotBlank() && time.isNotBlank()) {
            try {
                if (isDiet) {
                    val diet = DietPlan(id = id, description = name, time = time)
                    reminderManager.scheduleDietReminder(diet)
                } else {
                    val medicine = MedicineReminder(id = id, name = name, time = time)
                    reminderManager.scheduleMedicineReminder(medicine)
                }
            } catch (e: Exception) {
                Log.e("ReminderReceiver", "Failed to reschedule alarm", e)
            }
        }
    }
}
