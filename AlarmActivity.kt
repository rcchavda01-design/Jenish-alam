package com.example.sentencealarm

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.*

class AlarmActivity : Activity() {
    private lateinit var answer: EditText
    private lateinit var status: TextView
    private var done = 0
    private var target = 5
    private var sentence = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        val p = getSharedPreferences("alarm", MODE_PRIVATE)
        sentence = p.getString("sentence", "I am awake and ready for the day") ?: "I am awake"
        target = p.getInt("count", 5)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(24, 24, 24, 24) }
        root.addView(TextView(this).apply { text = "WAKE UP!"; textSize = 30f; gravity = Gravity.CENTER })
        root.addView(TextView(this).apply { text = "Type this sentence $target times to stop the alarm:"; textSize = 17f; gravity = Gravity.CENTER; setPadding(0, 18, 0, 8) })
        root.addView(TextView(this).apply { text = sentence; textSize = 20f; gravity = Gravity.CENTER; setPadding(0, 8, 0, 16) })
        answer = EditText(this).apply { hint = "Type the sentence here"; minLines = 2 }
        root.addView(answer, LinearLayout.LayoutParams(-1, -2))
        status = TextView(this).apply { text = "Completed: 0 / $target"; gravity = Gravity.CENTER; setPadding(0, 12, 0, 12) }
        root.addView(status)
        root.addView(Button(this).apply { text = "CHECK SENTENCE"; setOnClickListener { checkAnswer() } })
        root.addView(Button(this).apply { text = "SNOOZE 5 MINUTES"; setOnClickListener { stopAlarm(); AlarmScheduler.snooze(this@AlarmActivity); finish() } })
        setContentView(root)
    }
    private fun checkAnswer() {
        if (answer.text.toString().trim().equals(sentence, ignoreCase = true)) {
            done++; status.text = "Completed: $done / $target"; answer.text.clear()
            if (done >= target) { stopAlarm(); Toast.makeText(this, "Alarm stopped. Good morning!", Toast.LENGTH_SHORT).show(); finish() }
        } else { status.text = "Not quite. Match the sentence exactly. Completed: $done / $target"; answer.text.clear() }
    }
    private fun stopAlarm() { getSharedPreferences("alarm", MODE_PRIVATE).edit().putLong("next_alarm", 0L).apply(); stopService(Intent(this, AlarmService::class.java)); getSystemService(android.app.NotificationManager::class.java).cancel(100) }
    override fun onBackPressed() { Toast.makeText(this, "Type the sentence or snooze for 5 minutes", Toast.LENGTH_SHORT).show() }
}
