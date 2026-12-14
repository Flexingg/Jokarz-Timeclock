package com.randallengineering.jokarztimeclock.launcher

import android.content.Context
import android.net.Uri

/**
 * Which launchers may read the shift. Empty at first: a launcher that asks is remembered and listed
 * in Settings ▸ Launchers with a switch, and reads nothing until the user turns it on.
 *
 * Kept in its own SharedPreferences, not in the state file, so it is neither in backups nor restored
 * onto another phone (where the same package might be a different app).
 */
class LauncherAccess(context: Context) {

    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun allowed(pkg: String): Boolean = pkg in prefs.getStringSet(KEY_ALLOWED, emptySet()).orEmpty()

    /** Remembers that [pkg] asked, so Settings can offer it by name. */
    fun asked(pkg: String) = synchronized(LOCK) {
        val asked = prefs.getStringSet(KEY_ASKED, emptySet()).orEmpty()
        if (pkg !in asked) prefs.edit().putStringSet(KEY_ASKED, asked + pkg).apply()
    }

    /** Every launcher that has asked or been allowed, sorted. */
    fun known(): List<String> =
        (prefs.getStringSet(KEY_ASKED, emptySet()).orEmpty() + prefs.getStringSet(KEY_ALLOWED, emptySet()).orEmpty()).sorted()

    fun setAllowed(pkg: String, allow: Boolean) {
        synchronized(LOCK) {
            val allowed = prefs.getStringSet(KEY_ALLOWED, emptySet()).orEmpty()
            prefs.edit().putStringSet(KEY_ALLOWED, if (allow) allowed + pkg else allowed - pkg).commit()
        }
        notifyChanged(app)
    }

    companion object {
        private const val PREFS = "launcher_access"
        private const val KEY_ALLOWED = "allowed"
        private const val KEY_ASKED = "asked"
        private val LOCK = Any()

        /** Tells launchers showing the shift to read it again now. */
        fun notifyChanged(context: Context) {
            try {
                context.contentResolver.notifyChange(Uri.parse(LauncherContract.dataUri(context.packageName)), null)
            } catch (e: Exception) {
                android.util.Log.w("LauncherAccess", "Could not notify launchers", e)
            }
        }
    }
}
