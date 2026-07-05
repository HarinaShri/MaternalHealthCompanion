package com.agcodehers.maternalhealth.models

data class DietPlan(
    val id: String = "",
    val description: String = "",
    val time: String = "", // e.g. "08:00 AM"
    val timestamp: Long = System.currentTimeMillis()
)
