package com.randallengineering.jokarztimeclock.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.randallengineering.jokarztimeclock.engine.ClockActions

/** Handles the widget's Clock In / Clock Out tap with the same side effects as the in-app button. */
class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            WidgetUpdater.ACTION_TOGGLE_BREAK -> ClockActions.toggleBreak(context)
            WidgetUpdater.ACTION_TOGGLE_CLOCK -> ClockActions.toggleClock(context)
            else -> return
        }
        WidgetUpdater.updateAll(context)
    }
}
