package com.randallengineering.jokarztimeclock.engine

import android.content.Context
import com.randallengineering.jokarztimeclock.data.repository.TimeclockRepository

/**
 * Clock in / out / break from outside the app's screen (the home-screen widget and launcher links),
 * with the same side effects as the in-app button: the live shift service and the Tasker event.
 * Each call is idempotent: clocking in while clocked in does nothing.
 */
object ClockActions {

    fun clockIn(context: Context): Boolean {
        val repository = TimeclockRepository.get(context)
        if (repository.state.value.isClockedIn) return false
        repository.clockIn()
        val settings = repository.state.value.settings
        if (settings.liveNotificationEnabled) LiveShiftService.start(context)
        TaskerBridge(context).sendEvent(TaskerContract.EVENT_CLOCK_IN, TaskerContract.SOURCE_APP, settings)
        return true
    }

    fun clockOut(context: Context): Boolean {
        val repository = TimeclockRepository.get(context)
        if (!repository.state.value.isClockedIn) return false
        repository.clockOut()
        LiveShiftService.stop(context)
        TaskerBridge(context).sendEvent(TaskerContract.EVENT_CLOCK_OUT, TaskerContract.SOURCE_APP, repository.state.value.settings)
        return true
    }

    fun toggleClock(context: Context): Boolean =
        if (TimeclockRepository.get(context).state.value.isClockedIn) clockOut(context) else clockIn(context)

    /** Starts or ends a break; does nothing while clocked out. */
    fun toggleBreak(context: Context): Boolean {
        val repository = TimeclockRepository.get(context)
        if (!repository.state.value.isClockedIn) return false
        repository.toggleBreak()
        return true
    }
}
