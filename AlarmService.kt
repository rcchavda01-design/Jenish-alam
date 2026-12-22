package com.example.sentencealarm

import android.app.*
import android.content.*
import android.media.MediaPlayer
import android.net.Uri
import android.os.*

class AlarmService : Service() {
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    override fun onCreate() {
        super.onCreate()
        val pi = PendingIntent.getActivity(this, 2, Intent(this, AlarmActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(this, "alarm_channel").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("Alarm ringing").setContentText("Type your sentence to stop").setCategory(Notification.CATEGORY_ALARM).setFullScreenIntent(pi, true).setContentIntent(pi).build()
        startForeground(100, n)
        val p = getSharedPreferences("alarm", MODE_PRIVATE)
        val uri = p.getString("song", null)
        try {
            player = if (uri != null) MediaPlayer.create(this, Uri.parse(uri)) else MediaPlayer.create(this, android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI)
            player?.isLooping = true; player?.start()
        } catch (_: Exception) { }
        if (p.getBoolean("vibrate", true)) {
            vibrator = getSystemService(Vibrator::class.java)
            val pattern = longArrayOf(0, 700, 400, 700)
            if (Build.VERSION.SDK_INT >= 26) vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0)) else @Suppress("DEPRECATION") vibrator?.vibrate(pattern, 0)
        }
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY
    override fun onBind(intent: Intent?) = null
    override fun onDestroy() { player?.stop(); player?.release(); vibrator?.cancel(); stopForeground(STOP_FOREGROUND_REMOVE); super.onDestroy() }
}
