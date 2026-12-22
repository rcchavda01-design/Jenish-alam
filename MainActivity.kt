package com.example.sentencealarm

import android.app.*
import android.content.*
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import java.util.Calendar

class MainActivity : Activity() {
    private lateinit var time: TimePicker
    private lateinit var sentence: EditText
    private lateinit var repeats: EditText
    private var song: Uri? = null
    private lateinit var songLabel: TextView
    private var vibrate = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 28, 24, 24); gravity = Gravity.CENTER_HORIZONTAL }
        root.addView(TextView(this).apply { text = "Sentence Alarm"; textSize = 28f; setTextColor(0xff20234a.toInt()) })
        root.addView(TextView(this).apply { text = "Choose when you want to wake up"; textSize = 15f; setPadding(0, 8, 0, 12) })
        time = TimePicker(this).apply { setIs24HourView(false) }
        root.addView(time)
        sentence = EditText(this).apply { hint = "Type your sentence to stop the alarm"; setSingleLine(false); minLines = 2 }
        root.addView(sentence, LinearLayout.LayoutParams(-1, -2))
        repeats = EditText(this).apply { hint = "Number of times (e.g. 5)"; inputType = 2; setText("5") }
        root.addView(repeats, LinearLayout.LayoutParams(-1, -2))
        val vib = CheckBox(this).apply { text = "Vibrate"; isChecked = true; setOnCheckedChangeListener { _, b -> vibrate = b } }
        root.addView(vib)
        songLabel = TextView(this).apply { text = "No song selected (default alarm sound)"; setPadding(0, 12, 0, 8) }
        root.addView(songLabel)
        root.addView(Button(this).apply { text = "Choose a song from phone"; setOnClickListener { val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type = "audio/*"; addCategory(Intent.CATEGORY_OPENABLE) }; startActivityForResult(i, 22) } })
        root.addView(Button(this).apply { text = "SET ALARM"; setOnClickListener { saveAlarm() } })
        root.addView(TextView(this).apply { text = "Snooze is always 5 minutes. Alarms are stored on this phone and work offline."; textSize = 12f; setPadding(4, 18, 4, 0) })
        setContentView(ScrollView(this).apply { addView(root) })
        createChannel()
        if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 7)
        if (android.os.Build.VERSION.SDK_INT >= 31 && !getSystemService(AlarmManager::class.java).canScheduleExactAlarms()) {
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 22 && resultCode == RESULT_OK) {
            song = data?.data
            song?.let { try { contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {} }
            songLabel.text = "Selected: ${song?.lastPathSegment ?: "audio file"}"
        }
    }

    private fun saveAlarm() {
        val line = sentence.text.toString().trim()
        val count = repeats.text.toString().toIntOrNull() ?: 5
        if (line.isBlank() || count !in 1..50) { Toast.makeText(this, "Enter a sentence and a repeat count from 1 to 50", Toast.LENGTH_LONG).show(); return }
        getSharedPreferences("alarm", MODE_PRIVATE).edit().putString("sentence", line).putInt("count", count).putBoolean("vibrate", vibrate).putString("song", song?.toString()).apply()
        val c = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, time.hour); set(Calendar.MINUTE, time.minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0); if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1) }
        AlarmScheduler.schedule(this, c.timeInMillis)
        Toast.makeText(this, "Alarm set for ${time.hour}:${time.minute.toString().padStart(2, '0')}", Toast.LENGTH_LONG).show()
    }

    private fun createChannel() {
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel("alarm_channel", "Alarm", NotificationManager.IMPORTANCE_HIGH).apply { description = "Wake-up alarm"; lockscreenVisibility = Notification.VISIBILITY_PUBLIC }
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }
}

object AlarmScheduler {
    fun schedule(context: Context, at: Long) {
        context.getSharedPreferences("alarm", Context.MODE_PRIVATE).edit().putLong("next_alarm", at).apply()
        val am = context.getSystemService(AlarmManager::class.java)
        val pi = PendingIntent.getBroadcast(context, 1, Intent(context, AlarmReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (android.os.Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) return
        am.setAlarmClock(AlarmManager.AlarmClockInfo(at, pi), pi)
    }
    fun snooze(context: Context) = schedule(context, System.currentTimeMillis() + 5 * 60 * 1000L)
}
