package com.example.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Calendar

class DailyReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("DailyReminderReceiver", "Alert alarm triggered!")
        
        val action = intent.action
        if (action == "ACTION_SNOOZE_ALL") {
            // User requested to snooze all alerts for today
            CoroutineScope(Dispatchers.IO).launch {
                val db = AppDatabase.getDatabase(context)
                val repository = PaymentRepository(db)
                val clients = repository.allClients.firstOrNull() ?: emptyList()
                for (client in clients) {
                    if (!client.isPaid) {
                        repository.snoozeClient(client)
                    }
                }
                
                // Clear active notifications
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(NOTIFICATION_ID)
            }
            return
        }

        // Standard alarm trigger: check for unpaid clients
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(context)
            val repository = PaymentRepository(db)
            val clients = repository.allClients.firstOrNull() ?: emptyList()
            val settings = repository.getSettings()

            // Count unpaid clients
            val unpaidClients = clients.filter { !it.isPaid }
            if (unpaidClients.isEmpty()) {
                Log.d("DailyReminderReceiver", "No unpaid clients today. No notifications.")
                return@launch
            }

            // Check if all are already snoozed today
            val unsnoozedClients = unpaidClients.filter {
                val lastSnoozed = it.lastSnoozedDate ?: 0L
                val diffTime = System.currentTimeMillis() - lastSnoozed
                // If snoozed less than 12 hours ago, consider it active snooze
                diffTime > 12 * 60 * 60 * 1000
            }

            if (unsnoozedClients.isEmpty()) {
                Log.d("DailyReminderReceiver", "All unpaid clients are currently snoozed.")
                return@launch
            }

            // Show system Notification
            showSystemNotification(context, unsnoozedClients.size, settings.isAlarmSoundEnabled)
        }
    }

    private fun showSystemNotification(context: Context, count: Int, playSound: Boolean) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "tamil_payment_reminder_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Rappels et Alarmes"
            val descriptionText = "Rappels quotidiens de paiement de Tamil Payment Reminder"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Snooze action button
        val snoozeIntent = Intent(context, DailyReminderReceiver::class.java).apply {
            action = "ACTION_SNOOZE_ALL"
        }
        val pendingSnoozeIntent = PendingIntent.getBroadcast(
            context,
            1,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "Tamil Payment Reminder 🔔"
        val text = "Vous avez $count paiement(s) en attente aujourd'hui. Cliquez pour préparer les messages."

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .addAction(
                android.R.drawable.ic_dialog_info,
                "Snoozer (Reporter)",
                pendingSnoozeIntent
            )

        if (playSound) {
            val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            builder.setSound(defaultSoundUri)
            // Play a standard ringtone for audible feedback
            try {
                val r = RingtoneManager.getRingtone(context, defaultSoundUri)
                r.play()
            } catch (e: Exception) {
                Log.e("DailyReminderReceiver", "Error playing notification sound", e)
            }
        }

        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }

    companion object {
        private const val NOTIFICATION_ID = 2626
    }
}
