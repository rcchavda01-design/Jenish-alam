package com.example.sentencealarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val service = Intent(context, AlarmService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= 26) context.startForegroundService(service) else context.startService(service)
        val full = Intent(context, AlarmActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pi = android.app.PendingIntent.getActivity(context, 2, full, android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE)
        val n = android.app.Notification.Builder(context, "alarm_channel")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("Sentence Alarm")
            .setContentText("Type your sentence to turn off the alarm")
            .setCategory(android.app.Notification.CATEGORY_ALARM).setPriority(android.app.Notification.PRIORITY_MAX)
            .setFullScreenIntent(pi, true).setContentIntent(pi).setOngoing(true).build()
        context.getSystemService(android.app.NotificationManager::class.java).notify(100, n)
    }
}
