package com.agcodehers.maternalhealth.managers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.telephony.SmsManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices

class SosManager(private val context: Context) {
    
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    fun triggerSOS(emergencyContacts: List<String>) {
        if (emergencyContacts.isEmpty()) return

        // Check for SMS permission first
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) 
            != PackageManager.PERMISSION_GRANTED) {
            Log.e("SosManager", "SMS Permission denied")
            return
        }

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED) {
            
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                val (lat, lng) = if (location != null) {
                    Pair(location.latitude, location.longitude)
                } else {
                    Pair(0.0, 0.0)
                }
                
                val locationLink = if (lat != 0.0) "https://maps.google.com/?q=$lat,$lng" else "Location unavailable"
                val message = "EMERGENCY SOS: I need immediate medical help. My location is: $locationLink"
                
                sendSmsToContacts(emergencyContacts, message)
            }.addOnFailureListener {
                // Fallback if location fails
                sendSmsToContacts(emergencyContacts, "EMERGENCY SOS: I need immediate medical help! Cannot fetch GPS at the moment.")
            }
        } else {
            sendSmsToContacts(emergencyContacts, "EMERGENCY SOS: I need immediate medical help! Location permission not granted.")
        }
    }

    private fun sendSmsToContacts(contacts: List<String>, message: String) {
        try {
            val smsManager = context.getSystemService(SmsManager::class.java)
            for (contact in contacts) {
                smsManager.sendTextMessage(contact, null, message, null, null)
                Log.d("SosManager", "SOS sent to $contact")
            }
        } catch (e: Exception) {
            Log.e("SosManager", "Failed to send SMS", e)
        }
    }
}
