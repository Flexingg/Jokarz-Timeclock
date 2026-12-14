package com.randallengineering.jokarztimeclock.launcher

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import com.randallengineering.jokarztimeclock.data.repository.TimeclockRepository
import com.randallengineering.jokarztimeclock.engine.ClockActions
import com.randallengineering.jokarztimeclock.widget.WidgetUpdater

/**
 * `jokarz://launcher?action=clock_in|clock_out|toggle|break`: clocks in or out from a launcher widget
 * without bringing the app to the front. No UI (Theme.NoDisplay): it acts, shows a toast and finishes
 * before it is ever drawn, so the user stays on the home screen.
 *
 * It does no more than the `jokarz://timeclock?action=…` deep link and the Tasker receiver already
 * let any app do; it only skips opening the app.
 */
class LauncherActionActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val action = intent?.data?.takeIf { it.host == LauncherContract.ACTION_HOST }?.getQueryParameter("action")
        val message = when (action) {
            LauncherContract.ACTION_CLOCK_IN -> if (ClockActions.clockIn(this)) "Clocked in" else "Already clocked in"
            LauncherContract.ACTION_CLOCK_OUT -> if (ClockActions.clockOut(this)) "Clocked out" else "Not clocked in"
            LauncherContract.ACTION_TOGGLE -> if (ClockActions.toggleClock(this)) {
                if (TimeclockRepository.get(this).state.value.isClockedIn) "Clocked in" else "Clocked out"
            } else null
            LauncherContract.ACTION_BREAK -> if (ClockActions.toggleBreak(this)) {
                if (TimeclockRepository.get(this).state.value.isOnBreak) "Break started" else "Break ended"
            } else "Clock in first"
            else -> null
        }
        if (message != null) {
            WidgetUpdater.updateAll(this)
            Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
        }
        finish()
    }
}
