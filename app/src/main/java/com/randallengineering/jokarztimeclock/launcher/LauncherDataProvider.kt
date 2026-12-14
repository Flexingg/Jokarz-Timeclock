package com.randallengineering.jokarztimeclock.launcher

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import com.randallengineering.jokarztimeclock.data.repository.TimeclockRepository

/**
 * Shares the shift with launchers the user allowed (Omalauncher's `android.app(…)`, contract 1).
 * Call-only, no rows. It answers from the in-memory state, never the network: `call` runs on a
 * binder thread while a widget waits.
 */
class LauncherDataProvider : ContentProvider() {

    override fun onCreate() = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        if (method != LauncherContract.METHOD_READ) return null
        val context = context ?: return null
        // Android checks callingPackage against the caller's uid, so it can't be spoofed.
        val caller = callingPackage ?: return null
        val access = LauncherAccess(context)
        val out = Bundle().apply {
            putInt("contract", LauncherContract.CONTRACT)
            putString("allow", LauncherContract.LINK_ALLOW)
        }
        if (!access.allowed(caller)) {
            access.asked(caller)
            return out.apply { putString("status", LauncherContract.STATUS_ASK) }
        }
        val now = System.currentTimeMillis()
        val state = TimeclockRepository.get(context).state.value
        return out.apply {
            putString("status", LauncherContract.STATUS_OK)
            putString("json", LauncherSnapshot.json(state, now))
            putLong("updated", now)
        }
    }

    override fun query(uri: Uri, projection: Array<String>?, selection: String?, selectionArgs: Array<String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?) = 0
}
