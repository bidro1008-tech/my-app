package com.badro.hayatiai.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object NotificationHelper {
    const val CHANNEL_ID = "routine_channel_id"

    fun createNotificationChannel(context: Context) {
        val name = "إشعارات الروتين اليومي"
        val descriptionText = "تذكيرات بالأنشطة اليومية"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
            description = descriptionText
        }
        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}

