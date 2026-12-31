package de.ricodessau.countdown

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
import java.time.Duration
import java.time.ZonedDateTime

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Test per adb: "--ei test 15" startet 15 Sekunden vor Mitternacht.
        val test = intent.getIntExtra("test", 0)
        val offset = if (test > 0) {
            val now = ZonedDateTime.now()
            val midnight = now.toLocalDate().withDayOfYear(1).plusYears(1).atStartOfDay(now.zone)
            Duration.between(now, midnight).minusSeconds(test.toLong())
        } else {
            Duration.ZERO
        }
        setContentView(CountdownView(this, offset))
    }

    override fun onResume() {
        super.onResume()
        CountdownWidget.refresh(this)
    }
}
