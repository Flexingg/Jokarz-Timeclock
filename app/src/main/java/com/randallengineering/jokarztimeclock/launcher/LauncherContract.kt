package com.randallengineering.jokarztimeclock.launcher

/**
 * What this app offers launchers (Omalauncher's `android.app("…")`, contract version 1): a
 * call-only provider at `<applicationId>.omalauncher` answering `read` with a JSON summary of the
 * shift, and `jokarz://launcher?action=…` links that clock in / out without opening the app.
 *
 * The JSON is documented in docs/OMALAUNCHER.md. Widgets on people's phones read its fields as they
 * are: only ever add fields, never rename or retype one.
 */
object LauncherContract {
    /** The launcher contract this provider answers. */
    const val CONTRACT = 1

    /** The version of the JSON in `json`; bump only for an addition widgets may want to check for. */
    const val DATA_VERSION = 1

    const val AUTHORITY_SUFFIX = ".omalauncher"
    const val METHOD_READ = "read"

    const val STATUS_OK = "ok"
    const val STATUS_ASK = "ask"

    /** Headless actions, handled by [LauncherActionActivity]. */
    const val ACTION_SCHEME = "jokarz"
    const val ACTION_HOST = "launcher"
    const val ACTION_CLOCK_IN = "clock_in"
    const val ACTION_CLOCK_OUT = "clock_out"
    const val ACTION_TOGGLE = "toggle"
    const val ACTION_BREAK = "break"

    /** Opens the app ([com.randallengineering.jokarztimeclock.MainActivity]'s deep link). */
    const val LINK_OPEN = "jokarz://timeclock"

    /** Opens the app on Settings, where the user allows a launcher. */
    const val LINK_ALLOW = "jokarz://timeclock?action=launchers"

    fun actionLink(action: String) = "$ACTION_SCHEME://$ACTION_HOST?action=$action"

    fun authority(packageName: String) = packageName + AUTHORITY_SUFFIX

    /** The URI the launcher watches; a change here makes widgets read again at once. */
    fun dataUri(packageName: String) = "content://${authority(packageName)}/data"
}
