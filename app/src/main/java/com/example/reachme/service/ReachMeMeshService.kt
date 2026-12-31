package com.example.reachme.service

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * Play-compliant Foreground Service for ReachMe Nearby/Mesh Relay.
 * - Started ONLY when the user explicitly toggles Nearby Mesh Relay on.
 * - Uses explicit foregroundServiceType="connectedDevice" in AndroidManifest.xml.
 * - Always displays a clear, persistent notification with a one-tap Stop action.
 */
class ReachMeMeshService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        ReachMeNotifications.ensureChannels(this)
        val openIntent = Intent(this, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, ReachMeMeshService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, ReachMeNotifications.CHANNEL_MESH_RELAY)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.reachme_mesh_notif_title))
            .setContentText(getString(R.string.reachme_mesh_notif_body))
            .setOngoing(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(R.string.reachme_stop_relay),
                stopPendingIntent
            )
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                ReachMeNotifications.MESH_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
            )
        } else {
            startForeground(ReachMeNotifications.MESH_NOTIFICATION_ID, notification)
        }

        return START_NOT_STICKY
    }

    companion object {
        const val ACTION_START = "com.example.reachme.ACTION_START_MESH"
        const val ACTION_STOP = "com.example.reachme.ACTION_STOP_MESH"

        fun start(context: Context) {
            val intent = Intent(context, ReachMeMeshService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, ReachMeMeshService::class.java).apply {
                action = ACTION_STOP
            }
            context.stopService(intent)
        }
    }
}
