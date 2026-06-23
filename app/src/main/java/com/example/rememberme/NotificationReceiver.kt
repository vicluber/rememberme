package com.example.rememberme

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.intent.action.BOOT_COMPLETED") {
            return
        }

        val id = intent.getIntExtra("id", 0)
        val title = intent.getStringExtra("title") ?: "Reminder"
        val intervalMinutes = intent.getIntExtra("interval", 0)
        val tone = intent.getStringExtra("tone") ?: "Default"
        val soundUri = intent.getStringExtra("soundUri")

        val repository = NotificationRepository(context)
        val notification = repository.getNotifications().find { it.id == id }
        
        if (notification != null && notification.isActive) {
            showNotification(context, title, id, tone, soundUri)
            
            if (intervalMinutes > 0) {
                AlarmHelper.scheduleAlarm(context, id, title, intervalMinutes, tone, soundUri)
            }
        } else {
            AlarmHelper.cancelAlarm(context, id)
        }
    }

    private fun showNotification(context: Context, title: String, id: Int, tone: String, soundUriString: String?) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Generate a channel ID based on the sound to ensure unique behavior per sound
        val channelId = if (soundUriString != null) {
            "channel_sound_${soundUriString.hashCode()}"
        } else if (tone == "Silent") {
            "channel_silent"
        } else {
            "channel_default"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Reminders ($tone)"
            val importance = if (tone == "Silent") NotificationManager.IMPORTANCE_LOW else NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance)
            
            if (soundUriString != null) {
                val soundUri = Uri.parse(soundUriString)
                val audioAttributes = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()
                channel.setSound(soundUri, audioAttributes)
            } else if (tone == "Silent") {
                channel.setSound(null, null)
            }
            
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(context, id, intent, PendingIntent.FLAG_IMMUTABLE)

        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle("RememberMe")
            .setContentText(title)
            .setPriority(if (tone == "Silent") NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (soundUriString != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            notificationBuilder.setSound(Uri.parse(soundUriString))
        }

        notificationManager.notify(id, notificationBuilder.build())
    }
}