package com.agcodehers.maternalhealth.models

data class MedicineReminder(
    val id: String = "",
    val name: String = "",
    val time: String = "", // e.g. "08:00 AM"
    val timestamp: Long = System.currentTimeMillis()
)
