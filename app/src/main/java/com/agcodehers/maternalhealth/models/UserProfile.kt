package com.agcodehers.maternalhealth.models

data class UserProfile(
    val age: String = "",
    val bloodGroup: String = "",
    val pregnancyMonth: String = "",
    val hasDiabetes: Boolean = false,
    val hasBp: Boolean = false,
    val hasThyroid: Boolean = false,
    val hasAnemia: Boolean = false,
    val emergencyContact1: String = "",
    val emergencyContact2: String = "",
    val language: String = "en"
)
