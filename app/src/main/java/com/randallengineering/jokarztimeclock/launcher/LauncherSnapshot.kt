package com.randallengineering.jokarztimeclock.launcher

import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import com.randallengineering.jokarztimeclock.data.models.PayMode
import com.randallengineering.jokarztimeclock.data.models.TimeclockState
import com.randallengineering.jokarztimeclock.engine.PayrollEngine
import com.randallengineering.jokarztimeclock.engine.ShiftClockOutTarget
import com.randallengineering.jokarztimeclock.engine.ShiftTimeMath
import java.util.Date

/**
 * The JSON a launcher reads (docs/OMALAUNCHER.md). Pure JVM so it is unit-tested.
 *
 * Times are Unix seconds and durations whole seconds, so an OWL widget can compare them with its
 * own `clock` source. The running shift is NOT baked into the totals: `todaySeconds`,
 * `weekSeconds` and `periodSeconds` count finished shifts only, and the widget adds the live shift
 * (`now - shiftStart`) itself, so its timer ticks every second without the app waking up.
 *
 * Field names are a public format: only ever add to [Data].
 */
object LauncherSnapshot {

    data class Money(
        val today: Double,
        val period: Double,
        /** "gross" or "net", whichever the app is showing. */
        val mode: String,
        val currency: String = "USD"
    )

    data class Links(
        val open: String,
        val clockIn: String,
        val clockOut: String,
        val toggle: String,
        @SerializedName("break") val breakToggle: String,
        val settings: String
    )

    data class Data(
        val version: Int,
        val clockedIn: Boolean,
        val onBreak: Boolean,
        /** When the running shift started, or null while clocked out. */
        val shiftStart: Long?,
        /** When the current break started, or null when not on one. */
        val breakStart: Long?,
        /** Breaks already finished in the running shift (the current one is `now - breakStart`). */
        val breakSeconds: Long,
        /** The end of the standard (non-overtime) shift, or null while clocked out. */
        val clockOutAt: Long?,
        /** Local midnight that starts today. A shift belongs to the day it started on. */
        val dayStart: Long,
        val todaySeconds: Long,
        val weekStart: Long,
        val weekSeconds: Long,
        val periodStart: Long,
        val periodEnd: Long,
        val periodSeconds: Long,
        /** Hours banked this week (negative = behind), as of [asOf], the running shift included. */
        val bankedHours: Double,
        val standardShiftHours: Double,
        /** Earnings as of [asOf], the running shift included; null when the app hides money amounts. */
        val money: Money?,
        /** When this snapshot was taken. */
        val asOf: Long,
        val links: Links
    )

    private val gson = GsonBuilder().serializeNulls().create()

    val LINKS = Links(
        open = LauncherContract.LINK_OPEN,
        clockIn = LauncherContract.actionLink(LauncherContract.ACTION_CLOCK_IN),
        clockOut = LauncherContract.actionLink(LauncherContract.ACTION_CLOCK_OUT),
        toggle = LauncherContract.actionLink(LauncherContract.ACTION_TOGGLE),
        breakToggle = LauncherContract.actionLink(LauncherContract.ACTION_BREAK),
        settings = LauncherContract.LINK_ALLOW
    )

    fun json(state: TimeclockState, nowMs: Long = System.currentTimeMillis()): String = gson.toJson(of(state, nowMs))

    fun of(state: TimeclockState, nowMs: Long): Data {
        val clockedIn = state.isClockedIn && state.currentSessionStart != null
        val onBreak = clockedIn && state.isOnBreak && state.breakStartTime != null
        val dayStart = ShiftTimeMath.startOfDayMs(nowMs)
        val weekStart = PayrollEngine.getStartOfWeekDate(Date(nowMs))
        val periodStart = PayrollEngine.getStartOfPayPeriod(Date(nowMs), state)
        val periodEnd = PayrollEngine.getEndOfPayPeriod(Date(nowMs), state)
        val totals = PayrollEngine.calculatePeriodTotals(state, nowMs)

        var banked = 0.0
        for (day in PayrollEngine.localMidnightsBetween(weekStart, ShiftTimeMath.addDays(dayStart, 1))) {
            banked += PayrollEngine.calculateDayStats(day, excludeActive = false, state = state, nowMs = nowMs).bankedHours
        }

        return Data(
            version = LauncherContract.DATA_VERSION,
            clockedIn = clockedIn,
            onBreak = onBreak,
            shiftStart = if (clockedIn) seconds(state.currentSessionStart!!) else null,
            breakStart = if (onBreak) seconds(state.breakStartTime!!) else null,
            breakSeconds = if (clockedIn) state.accumulatedBreakMs / 1000 else 0,
            clockOutAt = ShiftClockOutTarget.clockOutAtMs(state, nowMs)?.let(::seconds),
            dayStart = seconds(dayStart),
            todaySeconds = finishedSeconds(state, dayStart, ShiftTimeMath.addDays(dayStart, 1), nowMs),
            weekStart = seconds(weekStart),
            weekSeconds = finishedSeconds(state, weekStart, ShiftTimeMath.addDays(dayStart, 1), nowMs),
            periodStart = seconds(periodStart),
            periodEnd = seconds(periodEnd),
            periodSeconds = finishedSeconds(state, periodStart, ShiftTimeMath.addDays(minOf(dayStart, periodEnd), 1), nowMs),
            bankedHours = round2(banked),
            standardShiftHours = state.settings.standardShiftHours,
            money = if (state.settings.hideMoneyAmounts) null else Money(
                today = round2(totals.todayEarnings),
                period = round2(totals.periodEarnings),
                mode = if (state.displayMode == PayMode.GROSS) "gross" else "net"
            ),
            asOf = seconds(nowMs),
            links = LINKS
        )
    }

    /** Clocked time of finished shifts that started in [fromMs, toMsExclusive), by local day. */
    private fun finishedSeconds(state: TimeclockState, fromMs: Long, toMsExclusive: Long, nowMs: Long): Long =
        PayrollEngine.localMidnightsBetween(fromMs, toMsExclusive).sumOf {
            PayrollEngine.calculateDayStats(it, excludeActive = true, state = state, nowMs = nowMs).clockedMs
        } / 1000

    private fun seconds(ms: Long) = ms / 1000
    private fun round2(v: Double) = Math.round(v * 100) / 100.0
}
