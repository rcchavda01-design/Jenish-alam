package com.example.sentencealarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val at = context.getSharedPreferences("alarm", Context.MODE_PRIVATE).getLong("next_alarm", 0L)
        if (at > System.currentTimeMillis()) AlarmScheduler.schedule(context, at)
    }
}
