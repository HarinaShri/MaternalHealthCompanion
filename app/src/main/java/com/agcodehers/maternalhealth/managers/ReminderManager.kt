package com.agcodehers.maternalhealth.managers

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.util.Log
import com.agcodehers.maternalhealth.models.MedicineReminder
import java.util.Calendar
import java.util.Locale

class ReminderManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.getDefault())
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("ReminderManager", "TTS Language not supported")
            } else {
                isTtsInitialized = true
            }
        } else {
            Log.e("ReminderManager", "TTS Initialization failed")
        }
    }

    fun speakReminder(message: String) {
        if (isTtsInitialized) {
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "reminder_utterance")
        } else {
            Log.e("ReminderManager", "Cannot speak, TTS not initialized")
        }
    }

    fun scheduleMedicineReminder(medicine: MedicineReminder) {
        scheduleReminder(medicine.id, medicine.name, medicine.time, isDiet = false)
    }

    fun scheduleDietReminder(dietPlan: com.agcodehers.maternalhealth.models.DietPlan) {
        scheduleReminder(dietPlan.id, dietPlan.description, dietPlan.time, isDiet = true)
    }

    private fun scheduleReminder(id: String, name: String, time: String, isDiet: Boolean) {
        try {
            val timeString = time.trim()
            val amPm = if (timeString.uppercase().contains("PM")) "PM" else "AM"
            val timeParts = timeString
                .replace("AM", "", ignoreCase = true)
                .replace("PM", "", ignoreCase = true)
                .trim()
                .split(":")

            if (timeParts.size >= 2) {
                var hour = timeParts[0].toInt()
                val minute = timeParts[1].toInt()

                if (amPm == "PM" && hour < 12) hour += 12
                if (amPm == "AM" && hour == 12) hour = 0

                val calendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }

                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                val intent = Intent(context, ReminderReceiver::class.java).apply {
                    putExtra("name", name)
                    putExtra("id", id)
                    putExtra("time", time)
                    putExtra("isDiet", isDiet)
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    id.hashCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
                Log.d("ReminderManager", "Scheduled ${if(isDiet) "diet" else "medicine"} alarm for $name at ${calendar.time}")
            }
        } catch (e: Exception) {
            Log.e("ReminderManager", "Failed to schedule alarm for $name", e)
        }
    }

    fun cancelReminder(id: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        Log.d("ReminderManager", "Cancelled alarm for ID: $id")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
