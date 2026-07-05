package com.agcodehers.maternalhealth.managers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.Manifest
import android.content.pm.PackageManager
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.agcodehers.maternalhealth.MainActivity
import com.agcodehers.maternalhealth.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SosWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "ACTION_TRIGGER_SOS") {
            val hasSms = ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
            val hasLoc = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

            if (!hasSms || !hasLoc) {
                showPermissionNotification(context)
            } else {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val profile = FirestoreManager.getUserProfile()
                        val contacts = listOfNotNull(profile?.emergencyContact1, profile?.emergencyContact2)
                            .filter { it.isNotBlank() }
                        
                        if (contacts.isEmpty()) {
                            showNotification(context, "SOS Failed", "No emergency contacts found in profile.")
                        } else {
                            SosManager(context).triggerSOS(contacts)
                            showNotification(context, "SOS Triggered", "Emergency SMS sent to contacts.")
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val intent = Intent(context, SosWidgetProvider::class.java).apply {
                action = "ACTION_TRIGGER_SOS"
            }
            
            val pendingIntent = PendingIntent.getBroadcast(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_sos)
            views.setOnClickPendingIntent(R.id.btn_sos_widget, pendingIntent)
            
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun showPermissionNotification(context: Context) {
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
            
            showNotification(
                context, 
                "SOS Permission Required", 
                "Click here to grant SMS and Location permissions for SOS.",
                pendingIntent
            )
        }

        private fun showNotification(context: Context, title: String, text: String, pendingIntent: PendingIntent? = null) {
            val channelId = "sos_notifications"
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val channel = NotificationChannel(channelId, "SOS System", NotificationManager.IMPORTANCE_HIGH)
                notificationManager.createNotificationChannel(channel)
            }

            val builder = NotificationCompat.Builder(context, channelId)
            builder.setSmallIcon(android.R.drawable.ic_dialog_alert)
            builder.setContentTitle(title)
            builder.setContentText(text)
            builder.setPriority(NotificationCompat.PRIORITY_HIGH)
            builder.setAutoCancel(true)
            if (pendingIntent != null) {
                builder.setContentIntent(pendingIntent)
            }

            notificationManager.notify(1001, builder.build())
        }
    }
}
