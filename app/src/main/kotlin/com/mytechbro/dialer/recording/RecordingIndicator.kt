package com.mytechbro.dialer.recording

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

object RecordingIndicator {
    private const val NOTIFICATION_ID = 9001
    private const val CHANNEL_ACTIVE = "call_recording_active"
    private const val CHANNEL_BLOCKED = "call_recording_blocked"


    private fun manager(context: Context) =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

//    private fun ensureChannel(context: Context) {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            val channel = NotificationChannel(
//                CHANNEL_ID,
//                "Call Recording",
//                NotificationManager.IMPORTANCE_LOW
//            )
//            manager(context).createNotificationChannel(channel)
//        }
//    }

    private fun ensureChannel(context: Context, blocked: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                if (blocked) CHANNEL_BLOCKED else CHANNEL_ACTIVE,
                if (blocked) "Call recording error" else "Call recording",
                if (blocked)
                    NotificationManager.IMPORTANCE_HIGH   // 🔥 IMPORTANT
                else
                    NotificationManager.IMPORTANCE_LOW
            )
            manager(context).createNotificationChannel(channel)
        }
    }


    //    fun show(context: Context, started: Boolean = true) {
//        ensureChannel(context)
//
//        if (started && isShowing) return
//        if (!started && !isShowing) return
//        isShowing = started
//
//        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
//            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
//            .setContentTitle("Call Recording")
//            .setContentText(
//                if (started) "Recording is active" else "Recording stopped"
//            )
//            .setOngoing(started)
//            .build()
//
//        manager(context).notify(NOTIFICATION_ID, notification)
//    }
//
//    fun hide(context: Context) {
//        if (!isShowing) return
//        isShowing = false
//        manager(context).cancel(NOTIFICATION_ID)
//    }
    fun showRecording(context: Context) {
        ensureChannel(context, false)

        val notification = NotificationCompat.Builder(context, CHANNEL_ACTIVE)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("Call Recording")
            .setContentText("Recording is active")
            .setOngoing(true)
            .build()

        manager(context).notify(NOTIFICATION_ID, notification)
    }

    fun showBlocked(context: Context) {
        ensureChannel(context, true)

        val notification = NotificationCompat.Builder(context, CHANNEL_BLOCKED)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Call recording unavailable")
            .setContentText(
                "Another app (Google Phone) is already recording this call."
            )
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager(context).notify(NOTIFICATION_ID, notification)
    }

    fun hide(context: Context) {
        manager(context).cancel(NOTIFICATION_ID)
    }
}
