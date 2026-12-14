package com.randallengineering.jokarztimeclock.ui.components

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.randallengineering.jokarztimeclock.launcher.LauncherAccess

/** True while a launcher has asked to read the shift and is not allowed yet. */
fun launcherWaiting(context: Context): Boolean {
    val access = LauncherAccess(context)
    return access.known().any { !access.allowed(it) }
}

/**
 * Settings ▸ LAUNCHERS: one switch per launcher that asked to show the shift (Omalauncher's
 * Jokarz Timeclock widget). A switch applies at once, not on Save, and the widget updates with it.
 */
@Composable
fun LauncherAccessSection(context: Context) {
    val access = remember { LauncherAccess(context) }
    val allowed = remember { mutableStateMapOf<String, Boolean>().apply { access.known().forEach { put(it, access.allowed(it)) } } }

    Text("LAUNCHERS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    Spacer(modifier = Modifier.height(4.dp))
    if (allowed.isEmpty()) {
        Text(
            "Add the Jokarz Timeclock widget in Omalauncher and it appears here, to allow it to show your shift " +
                "and clock you in and out from the home screen.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    Text(
        "These launchers asked to show your shift, hours and pay on their home screen. Applies at once.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    allowed.keys.sorted().forEach { pkg ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(appLabel(context, pkg), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Text(pkg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FluidSwitch(
                checked = allowed[pkg] == true,
                onCheckedChange = { on ->
                    access.setAllowed(pkg, on)
                    allowed[pkg] = on
                }
            )
        }
    }
}

private fun appLabel(context: Context, pkg: String): String = try {
    val pm = context.packageManager
    pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
} catch (e: PackageManager.NameNotFoundException) {
    pkg
}
