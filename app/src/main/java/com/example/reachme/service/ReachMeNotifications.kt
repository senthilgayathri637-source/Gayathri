package com.example.reachme.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.example.R

object ReachMeNotifications {
    const val CHANNEL_URGENT_ALERTS = "reachme_urgent_alerts"
    const val CHANNEL_MESH_RELAY = "reachme_mesh_relay"
    const val MESH_NOTIFICATION_ID = 4102

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val urgentChannel = NotificationChannel(
            CHANNEL_URGENT_ALERTS,
            context.getString(R.string.reachme_notif_channel_urgent_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.reachme_notif_channel_urgent_desc)
            enableVibration(true)
        }

        val meshChannel = NotificationChannel(
            CHANNEL_MESH_RELAY,
            context.getString(R.string.reachme_notif_channel_mesh_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.reachme_notif_channel_mesh_desc)
            setShowBadge(false)
        }

        manager.createNotificationChannel(urgentChannel)
        manager.createNotificationChannel(meshChannel)
    }
}
