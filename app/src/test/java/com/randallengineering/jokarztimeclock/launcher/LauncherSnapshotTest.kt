package com.randallengineering.jokarztimeclock.launcher

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.randallengineering.jokarztimeclock.data.models.AppSettings
import com.randallengineering.jokarztimeclock.data.models.Session
import com.randallengineering.jokarztimeclock.data.models.TimeclockState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * The JSON Omalauncher widgets read (docs/OMALAUNCHER.md). Its field names are a public format:
 * widgets on phones read them as they are, so these tests pin names, units and the running-shift rule.
 */
class LauncherSnapshotTest {

    private val ny = TimeZone.getTimeZone("America/New_York")
    private lateinit var previous: TimeZone
    private val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { timeZone = ny }

    @Before
    fun setUp() {
        previous = TimeZone.getDefault()
        TimeZone.setDefault(ny)
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(previous)
    }

    private fun at(text: String): Long = sdf.parse(text)!!.time
    private fun sec(text: String): Long = at(text) / 1000

    private fun parse(state: TimeclockState, now: String): JsonObject =
        JsonParser.parseString(LauncherSnapshot.json(state, at(now))).asJsonObject

    // Wed 2026-09-23; Monday's finished 10h shift is in the week but not today.
    private val monday = Session(start = at("2026-09-21 06:00"), end = at("2026-09-21 16:00"))
    private val wednesdayMorning = Session(start = at("2026-09-23 05:00"), end = at("2026-09-23 07:00"))

    @Test
    fun clockedOutHasNullShiftFieldsAndFinishedTotals() {
        val o = parse(TimeclockState(sessions = listOf(monday, wednesdayMorning)), "2026-09-23 12:00")
        assertFalse(o["clockedIn"].asBoolean)
        assertFalse(o["onBreak"].asBoolean)
        assertTrue(o["shiftStart"].isJsonNull)
        assertTrue(o["breakStart"].isJsonNull)
        assertTrue(o["clockOutAt"].isJsonNull)
        assertEquals(2 * 3600L, o["todaySeconds"].asLong)
        assertEquals(12 * 3600L, o["weekSeconds"].asLong)
        assertEquals(sec("2026-09-23 00:00"), o["dayStart"].asLong)
        assertEquals(sec("2026-09-21 00:00"), o["weekStart"].asLong)
        assertEquals(sec("2026-09-23 12:00"), o["asOf"].asLong)
        assertEquals(1, o["version"].asInt)
    }

    /** The widget adds the running shift itself (`now - shiftStart`), so it must not be in the totals too. */
    @Test
    fun runningShiftIsNotCountedInTheTotals() {
        val state = TimeclockState(
            isClockedIn = true,
            currentSessionStart = at("2026-09-23 08:00"),
            accumulatedBreakMs = 15 * 60_000L,
            sessions = listOf(monday, wednesdayMorning)
        )
        val o = parse(state, "2026-09-23 12:00")
        assertTrue(o["clockedIn"].asBoolean)
        assertEquals(sec("2026-09-23 08:00"), o["shiftStart"].asLong)
        assertEquals(15 * 60L, o["breakSeconds"].asLong)
        assertEquals(2 * 3600L, o["todaySeconds"].asLong)
        assertEquals(12 * 3600L, o["weekSeconds"].asLong)
        assertFalse(o["clockOutAt"].isJsonNull)
    }

    @Test
    fun breakInProgressGivesItsStart() {
        val state = TimeclockState(
            isClockedIn = true,
            currentSessionStart = at("2026-09-23 08:00"),
            isOnBreak = true,
            breakStartTime = at("2026-09-23 11:30")
        )
        val o = parse(state, "2026-09-23 12:00")
        assertTrue(o["onBreak"].asBoolean)
        assertEquals(sec("2026-09-23 11:30"), o["breakStart"].asLong)
    }

    @Test
    fun hiddenMoneyIsNull() {
        assertTrue(parse(TimeclockState(settings = AppSettings(hideMoneyAmounts = true)), "2026-09-23 12:00")["money"].isJsonNull)
        val money = parse(TimeclockState(sessions = listOf(wednesdayMorning)), "2026-09-23 12:00")["money"].asJsonObject
        assertEquals("gross", money["mode"].asString)
        assertEquals("USD", money["currency"].asString)
        assertTrue(money["today"].asDouble > 0)
    }

    /** Every field docs/OMALAUNCHER.md names is in the JSON, and nothing undocumented is. */
    @Test
    fun fieldsMatchTheDocs() {
        val o = parse(TimeclockState(), "2026-09-23 12:00")
        val doc = File("../docs/OMALAUNCHER.md").takeIf { it.exists() } ?: File("docs/OMALAUNCHER.md")
        val table = doc.readText().substringAfter("## The JSON").substringBefore("\n## ")
        val documented = Regex("^\\| `([\\w.]+)` \\|", RegexOption.MULTILINE).findAll(table).map { it.groupValues[1] }.toSet()
        val actual = o.keySet() +
            o["money"].asJsonObject.keySet().map { "money.$it" } +
            o["links"].asJsonObject.keySet().map { "links.$it" }
        assertEquals(actual.sorted(), documented.sorted())
    }

    @Test
    fun linksAreTheLauncherActions() {
        val links = parse(TimeclockState(), "2026-09-23 12:00")["links"].asJsonObject
        assertEquals("jokarz://launcher?action=clock_in", links["clockIn"].asString)
        assertEquals("jokarz://launcher?action=clock_out", links["clockOut"].asString)
        assertEquals("jokarz://launcher?action=toggle", links["toggle"].asString)
        assertEquals("jokarz://launcher?action=break", links["break"].asString)
        assertEquals("jokarz://timeclock", links["open"].asString)
        assertEquals("jokarz://timeclock?action=launchers", links["settings"].asString)
    }

    /** The manifest declares what the links and the launcher contract need. */
    @Test
    fun manifestDeclaresTheProviderAndTheActionActivity() {
        val manifest = (File("src/main/AndroidManifest.xml").takeIf { it.exists() } ?: File("app/src/main/AndroidManifest.xml")).readText()
        assertTrue(manifest.contains("android:name=\".launcher.LauncherDataProvider\""))
        assertTrue(manifest.contains("android:authorities=\"\${applicationId}${LauncherContract.AUTHORITY_SUFFIX}\""))
        val activity = manifest.substringAfter("android:name=\".launcher.LauncherActionActivity\"").substringBefore("</activity>")
        assertTrue(activity.contains("android:scheme=\"${LauncherContract.ACTION_SCHEME}\" android:host=\"${LauncherContract.ACTION_HOST}\""))
        assertTrue(activity.contains("android:exported=\"true\""))
    }
}
