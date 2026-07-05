package com.agcodehers.maternalhealth.managers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Reschedules all medicine reminder alarms after a device reboot.
 * AlarmManager alarms are wiped on reboot, so we must re-register them.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != "android.intent.action.QUICKBOOT_POWERON"
        ) return

        Log.d("BootReceiver", "Device booted – rescheduling medicine reminders")

        val reminderManager = ReminderManager(context)

        // Fetch medicines and diet plans from Firestore and reschedule
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Medicines
                val medicines = FirestoreManager.getMedicinesOnce()
                medicines.forEach { medicine ->
                    reminderManager.scheduleMedicineReminder(medicine)
                }
                
                // Diet Plans
                val dietPlans = FirestoreManager.getDietPlansOnce()
                dietPlans.forEach { plan ->
                    reminderManager.scheduleDietReminder(plan)
                }
                
                Log.d("BootReceiver", "Rescheduled ${medicines.size} medicine(s) and ${dietPlans.size} diet plan(s)")
            } catch (e: Exception) {
                Log.e("BootReceiver", "Failed to reschedule reminders after boot", e)
            }
        }
    }
}
