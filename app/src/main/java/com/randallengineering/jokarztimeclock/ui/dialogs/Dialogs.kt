package com.randallengineering.jokarztimeclock.ui.dialogs

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Location
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerDefaults
import com.randallengineering.jokarztimeclock.ui.components.FluidSwitch
import com.randallengineering.jokarztimeclock.ui.components.DialogBackdropBlur
import com.randallengineering.jokarztimeclock.ui.components.fluidGlassFill
import com.randallengineering.jokarztimeclock.ui.theme.FluidGlass
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.gms.location.LocationServices
import com.randallengineering.jokarztimeclock.data.backup.BackupCodec
import com.randallengineering.jokarztimeclock.data.backup.ImportMode
import com.randallengineering.jokarztimeclock.data.backup.ImportPlan
import com.randallengineering.jokarztimeclock.data.csv.AnomalyKind
import com.randallengineering.jokarztimeclock.data.csv.CsvFileReader
import com.randallengineering.jokarztimeclock.data.csv.CsvImportPreview
import com.randallengineering.jokarztimeclock.data.csv.CsvParseResult
import com.randallengineering.jokarztimeclock.data.models.AppSettings
import com.randallengineering.jokarztimeclock.data.models.PaySchedule
import com.randallengineering.jokarztimeclock.data.models.PeriodTotals
import com.randallengineering.jokarztimeclock.data.models.PtoEntry
import com.randallengineering.jokarztimeclock.data.models.PtoType
import com.randallengineering.jokarztimeclock.data.models.ThemeMode
import com.randallengineering.jokarztimeclock.data.models.TimeclockState
import com.randallengineering.jokarztimeclock.engine.PayrollEngine
import com.randallengineering.jokarztimeclock.engine.PermissionHelper
import com.randallengineering.jokarztimeclock.engine.ShiftTimeMath
import com.randallengineering.jokarztimeclock.ui.components.WeeklyChart
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.randallengineering.jokarztimeclock.ui.components.ScaledButton
import com.randallengineering.jokarztimeclock.ui.components.ScaledFilledTonalButton
import com.randallengineering.jokarztimeclock.ui.components.ScaledIconButton
import com.randallengineering.jokarztimeclock.ui.components.ScaledOutlinedButton
import com.randallengineering.jokarztimeclock.ui.components.ScaledTextButton
import com.randallengineering.jokarztimeclock.ui.components.expressiveClickable
import com.randallengineering.jokarztimeclock.ui.components.ExpressiveAlertDialog
import com.randallengineering.jokarztimeclock.ui.components.DialogBackButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.randallengineering.jokarztimeclock.engine.InputValidation
import com.randallengineering.jokarztimeclock.ui.components.ConnectedAction
import com.randallengineering.jokarztimeclock.ui.components.ConnectedButtonGroup
import com.randallengineering.jokarztimeclock.ui.components.ConnectedToggleGroup
import com.randallengineering.jokarztimeclock.ui.theme.ExpressiveButtonSize
import com.randallengineering.jokarztimeclock.ui.theme.Transparent
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialTimePickerDialog(
    title: String = "Select Time",
    initialHour: Int = 8,
    initialMinute: Int = 0,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val timeState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )

    ExpressiveAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                TimePicker(state = timeState)
            }
        },
        confirmButton = {
            ScaledButton(onClick = {
                onConfirm(timeState.hour, timeState.minute)
            }) {
                Text("Confirm")
            }
        },
        dismissButton = {
            DialogBackButton(onClick = onDismiss)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialDatePickerDialog(
    initialDateMs: Long = System.currentTimeMillis(),
    onDismiss: () -> Unit,
    onConfirm: (selectedDateMs: Long) -> Unit
) {
    val dateState = rememberDatePickerState(
        initialSelectedDateMillis = initialDateMs
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        colors = DatePickerDefaults.colors(containerColor = fluidGlassFill(FluidGlass.thick)),
        confirmButton = {
            ScaledButton(onClick = {
                dateState.selectedDateMillis?.let { onConfirm(it) }
            }) {
                Text("Confirm")
            }
        },
        dismissButton = {
            DialogBackButton(onClick = onDismiss)
        }
    ) {
        DialogBackdropBlur()
        DatePicker(state = dateState)
    }
}

/**
 * Adds a shift that was worked but not clocked. Same controls and rules as [EditSessionDialog]:
 * both ends get their own date AND time (M3 pickers, never free text), an overnight shift is one tap
 * away, and the pair is validated by [ShiftTimeMath] with the reason shown inline before Save.
 */
@Composable
fun AddManualShiftDialog(
    standardShiftHours: Double = 10.0,
    onDismiss: () -> Unit,
    onSave: (startMs: Long, endMs: Long, note: String, isPutInSystem: Boolean) -> Unit
) {
    // Default: a standard shift that ends now.
    var endMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var startMs by remember { mutableLongStateOf(endMs - (standardShiftHours * 3_600_000.0).toLong()) }
    var noteText by remember { mutableStateOf("") }
    var isPutInSystem by remember { mutableStateOf(false) }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val sdfDate = remember { SimpleDateFormat("EEE, MMM d, yyyy", Locale.US) }
    val sdfTime = remember { SimpleDateFormat("h:mm a", Locale.US) }

    val errorText = ShiftTimeMath.errorMessage(ShiftTimeMath.validate(startMs, endMs))
    val durationMs = ShiftTimeMath.durationMs(startMs, endMs)
    val crossesMidnight = ShiftTimeMath.isOvernight(startMs, endMs)
    val endsOnSameDayAsStart = ShiftTimeMath.startOfDayMs(startMs) == ShiftTimeMath.startOfDayMs(endMs)

    if (showStartDatePicker) {
        MaterialDatePickerDialog(
            initialDateMs = ShiftTimeMath.toPickerDateMs(startMs),
            onDismiss = { showStartDatePicker = false },
            onConfirm = { pickedUtcDate ->
                // The picker reports UTC midnight: re-anchor through ShiftTimeMath so a US time zone
                // never lands on the previous day. The stop moves with the start (keeps the length).
                val keepDuration = endMs - startMs
                startMs = ShiftTimeMath.applyPickedDate(startMs, pickedUtcDate)
                if (keepDuration > 0L) endMs = startMs + keepDuration
                showStartDatePicker = false
            }
        )
    }

    if (showStartTimePicker) {
        val c = Calendar.getInstance().apply { timeInMillis = startMs }
        MaterialTimePickerDialog(
            title = "Shift Start Time",
            initialHour = c.get(Calendar.HOUR_OF_DAY),
            initialMinute = c.get(Calendar.MINUTE),
            onDismiss = { showStartTimePicker = false },
            onConfirm = { h, m ->
                startMs = ShiftTimeMath.applyPickedTime(startMs, h, m)
                showStartTimePicker = false
            }
        )
    }

    if (showEndDatePicker) {
        MaterialDatePickerDialog(
            initialDateMs = ShiftTimeMath.toPickerDateMs(endMs),
            onDismiss = { showEndDatePicker = false },
            onConfirm = { pickedUtcDate ->
                endMs = ShiftTimeMath.applyPickedDate(endMs, pickedUtcDate)
                showEndDatePicker = false
            }
        )
    }

    if (showEndTimePicker) {
        val c = Calendar.getInstance().apply { timeInMillis = endMs }
        MaterialTimePickerDialog(
            title = "Shift End Time",
            initialHour = c.get(Calendar.HOUR_OF_DAY),
            initialMinute = c.get(Calendar.MINUTE),
            onDismiss = { showEndTimePicker = false },
            onConfirm = { h, m ->
                endMs = ShiftTimeMath.applyPickedTime(endMs, h, m)
                showEndTimePicker = false
            }
        )
    }

    ExpressiveAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Past Shift", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                ShiftEndField(
                    label = "START",
                    dateText = sdfDate.format(Date(startMs)),
                    timeText = sdfTime.format(Date(startMs)),
                    onPickDate = { showStartDatePicker = true },
                    onPickTime = { showStartTimePicker = true }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ShiftEndField(
                    label = "STOP",
                    dateText = sdfDate.format(Date(endMs)),
                    timeText = sdfTime.format(Date(endMs)),
                    onPickDate = { showEndDatePicker = true },
                    onPickTime = { showEndTimePicker = true }
                )

                if (endsOnSameDayAsStart && errorText != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    ScaledTextButton(onClick = { endMs = ShiftTimeMath.nextDaySameTime(endMs) }) {
                        Icon(Icons.Rounded.NightsStay, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("This shift ends the next morning", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (errorText == null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorText ?: ("Duration ${ShiftTimeMath.formatDurationShort(durationMs)}" +
                            if (crossesMidnight) " • crosses midnight" else ""),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (errorText == null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Notes / Job Code") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth().expressiveClickable { isPutInSystem = !isPutInSystem }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Entered into Payroll System", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Text("Check if overtime already submitted", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        FluidSwitch(checked = isPutInSystem, onCheckedChange = { isPutInSystem = it })
                    }
                }
            }
        },
        confirmButton = {
            ScaledButton(
                enabled = errorText == null,
                onClick = { onSave(startMs, endMs, noteText.trim(), isPutInSystem) }
            ) {
                Text("Add Shift")
            }
        },
        dismissButton = {
            DialogBackButton(onClick = onDismiss)
        }
    )
}

@Composable
fun PtoManagementDialog(
    ptoEntries: List<PtoEntry>,
    standardShiftHours: Double = 10.0,
    onDismiss: () -> Unit,
    onAddPto: (dateMs: Long, hours: Double, type: PtoType, note: String) -> Unit,
    onDeletePto: (id: String) -> Unit
) {
    var dateMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var hoursText by remember { mutableStateOf(String.format(Locale.US, "%.1f", standardShiftHours)) }
    var selectedType by remember { mutableStateOf(PtoType.PTO) }
    var noteText by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val sdfDate = SimpleDateFormat("EEE, MMM d, yyyy", Locale.US)

    val hoursCheck = InputValidation.ptoHours(hoursText)
    var pendingDelete by remember { mutableStateOf<PtoEntry?>(null) }

    if (showDatePicker) {
        MaterialDatePickerDialog(
            // The picker speaks UTC-midnight dates; PTO is bucketed by LOCAL day (PayrollEngine), so
            // convert both ways or a US time zone books the hours on the previous day.
            initialDateMs = ShiftTimeMath.toPickerDateMs(dateMs),
            onDismiss = { showDatePicker = false },
            onConfirm = {
                dateMs = ShiftTimeMath.applyPickedDate(dateMs, it)
                showDatePicker = false
            }
        )
    }

    pendingDelete?.let { entry ->
        ExpressiveAlertDialog(
            onDismissRequest = { pendingDelete = null },
            icon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete this entry?") },
            text = {
                Text(
                    "${entry.type}: ${entry.hours}h on ${sdfDate.format(Date(entry.date))}" +
                        (if (entry.note.isNotBlank()) " (${entry.note})" else "") +
                        ". PTO deletions cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                ScaledButton(
                    onClick = {
                        onDeletePto(entry.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Delete") }
            },
            dismissButton = { DialogBackButton("Keep", onClick = { pendingDelete = null }) }
        )
    }

    ExpressiveAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log PTO / Holiday Hours", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("DATE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth().expressiveClickable { showDatePicker = true }
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(sdfDate.format(Date(dateMs)), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { hoursText = it },
                    label = { Text("Hours") },
                    isError = !hoursCheck.ok,
                    supportingText = hoursCheck.error?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                ConnectedToggleGroup(
                    options = PtoType.values().toList(),
                    selected = selectedType,
                    onSelect = { selectedType = it },
                    label = { it.name },
                    size = ExpressiveButtonSize.ExtraSmall,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Notes (e.g. Labor Day)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
                ScaledButton(
                    enabled = hoursCheck.ok,
                    onClick = {
                        hoursCheck.value?.let { hours ->
                            onAddPto(dateMs, hours, selectedType, noteText.trim())
                            noteText = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Entry")
                }

                if (ptoEntries.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("LOGGED PTO / HOLIDAYS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    ptoEntries.reversed().forEach { entry ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column {
                                Text("${entry.type}: ${entry.hours}h", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text("${sdfDate.format(Date(entry.date))} ${if (entry.note.isNotBlank()) "• " + entry.note else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            ScaledIconButton(onClick = { pendingDelete = entry }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            DialogBackButton("Close", onClick = onDismiss)
        }
    )
}

@SuppressLint("MissingPermission")
@Composable
fun SettingsDialog(
    currentSettings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (AppSettings) -> Unit,
    onExportBackup: () -> String,
    onPlanImport: (TimeclockState, ImportMode) -> ImportPlan,
    onConfirmImport: (TimeclockState, ImportMode) -> Unit,
    onPlanCsvImport: (CsvParseResult.Success, ImportMode) -> CsvImportPreview,
    onConfirmCsvImport: (CsvParseResult.Success, ImportMode) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var importError by remember { mutableStateOf<String?>(null) }
    var pendingImport by remember { mutableStateOf<BackupCodec.Decoded.Valid?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val text = onExportBackup()
        scope.launch {
            val ok = withContext(Dispatchers.IO) { writeBackup(context, uri, text) }
            android.widget.Toast.makeText(
                context,
                if (ok) "Backup exported." else "Export failed — the backup was not saved.",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            when (val decoded = withContext(Dispatchers.IO) { readBackup(context, uri) }) {
                is BackupCodec.Decoded.Invalid -> importError = decoded.reason
                is BackupCodec.Decoded.Valid -> pendingImport = decoded
            }
        }
    }
    var pendingCsv by remember { mutableStateOf<PendingCsv?>(null) }
    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val (name, result) = withContext(Dispatchers.IO) { displayName(context, uri) to readCsv(context, uri) }
            when (result) {
                is CsvFileReader.Result.Refused -> importError = result.reason
                is CsvFileReader.Result.Ready -> pendingCsv = PendingCsv(name, result.parsed)
            }
        }
    }
    var schedule by remember { mutableStateOf(currentSettings.paySchedule) }
    // Typed as text and validated (InputValidation): the old Double-backed fields could not even be
    // cleared, and accepted an OT cliff inside the standard shift.
    var standardText by remember { mutableStateOf(currentSettings.standardShiftHours.toString()) }
    var cliffText by remember { mutableStateOf(currentSettings.effectiveCliffHours.toString()) }
    var otMultiplier by remember { mutableDoubleStateOf(currentSettings.otMultiplier) }
    var theme by remember { mutableStateOf(currentSettings.theme) }
    var soundEnabled by remember { mutableStateOf(currentSettings.soundEnabled) }
    var hapticEnabled by remember { mutableStateOf(currentSettings.hapticEnabled) }
    var reduceTransparency by remember { mutableStateOf(currentSettings.reduceTransparency) }
    var notificationsEnabled by remember { mutableStateOf(currentSettings.notificationsEnabled) }
    var liveNotificationEnabled by remember { mutableStateOf(currentSettings.liveNotificationEnabled) }
    var hideMoneyAmounts by remember { mutableStateOf(currentSettings.hideMoneyAmounts) }
    var autoBreak by remember { mutableStateOf(currentSettings.autoBreakDeduction) }

    // Geofencing Settings
    var geofenceEnabled by remember { mutableStateOf(currentSettings.geofenceEnabled) }
    fun coordText(v: Double) = if (v != 0.0) String.format(Locale.US, "%.6f", v) else ""
    var latText by remember { mutableStateOf(coordText(currentSettings.workLatitude)) }
    var lngText by remember { mutableStateOf(coordText(currentSettings.workLongitude)) }
    var radiusMeters by remember { mutableFloatStateOf(currentSettings.geofenceRadiusMeters) }
    var addressName by remember { mutableStateOf(currentSettings.workAddressName) }
    var useTaskerFallback by remember { mutableStateOf(currentSettings.useTaskerFallback) }
    var runTaskerTask by remember { mutableStateOf(currentSettings.runTaskerTaskOnClock) }
    var taskerTaskName by remember { mutableStateOf(currentSettings.taskerTaskName) }

    val standardCheck = InputValidation.standardShiftHours(standardText)
    val cliffCheck = InputValidation.cliffHours(cliffText, standardCheck.value)
    val latCheck = InputValidation.latitude(latText)
    val lngCheck = InputValidation.longitude(lngText)
    // Coordinates only matter (and only block Save) while the geofence is on.
    val launcherWaitingAtOpen = remember { com.randallengineering.jokarztimeclock.ui.components.launcherWaiting(context) }
    val settingsValid = standardCheck.ok && cliffCheck.ok && (!geofenceEnabled || (latCheck.ok && lngCheck.ok))

    ExpressiveAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp))
                Text("App Settings & Geofence", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                // A launcher's "allow" link opens Settings: put its switch first while one is waiting.
                if (launcherWaitingAtOpen) {
                    com.randallengineering.jokarztimeclock.ui.components.LauncherAccessSection(context)
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // GOOGLE MAPS GEOFENCE SECTION
                Text("GOOGLE MAPS AUTO-CLOCK GEOFENCE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Auto Clock In/Out with Geofence", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    FluidSwitch(checked = geofenceEnabled, onCheckedChange = { geofenceEnabled = it })
                }

                if (geofenceEnabled) {
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = addressName,
                        onValueChange = { addressName = it },
                        label = { Text("Work Site Name / Address") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = latText,
                            onValueChange = { latText = it },
                            label = { Text("Latitude") },
                            isError = !latCheck.ok,
                            supportingText = latCheck.error?.let { { Text(it) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lngText,
                            onValueChange = { lngText = it },
                            label = { Text("Longitude") },
                            isError = !lngCheck.ok,
                            supportingText = lngCheck.error?.let { { Text(it) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    ScaledFilledTonalButton(
                        onClick = {
                            try {
                                val fused = LocationServices.getFusedLocationProviderClient(context)
                                fused.lastLocation.addOnSuccessListener { loc: Location? ->
                                    if (loc != null) {
                                        latText = coordText(loc.latitude)
                                        lngText = coordText(loc.longitude)
                                        if (addressName.isBlank()) addressName = "Randall Engineering Work Site"
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Set to Current GPS Location", style = MaterialTheme.typography.bodySmall)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Geofence Radius: ${radiusMeters.toInt()} meters", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = radiusMeters,
                        onValueChange = { radiusMeters = it },
                        valueRange = 50f..500f,
                        steps = 8
                    )
                }

                // TASKER & BACKGROUND LOCATION SECTION
                if (geofenceEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("GEOFENCE OPTIONS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))

                    // Tasker fallback toggle
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Use Tasker for Clock-In/Out", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Bypass native geofence, use Tasker automation instead",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FluidSwitch(checked = useTaskerFallback, onCheckedChange = { useTaskerFallback = it })
                    }

                    if (useTaskerFallback) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Set up the Tasker tasks with \"Tasker Setup Instructions\" in the TASKER section below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Background location permission button
                    val bgLocationGranted = com.randallengineering.jokarztimeclock.engine.PermissionHelper.hasLocationPermissions(context)
                    if (!bgLocationGranted) {
                        ScaledFilledTonalButton(
                            onClick = {
                                // Open app settings so user can grant "Allow all the time"
                                val intent = android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = android.net.Uri.fromParts("package", context.packageName, null)
                                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Grant Background Location Permission", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "⚠ Background location required. Tap above → Location → select \"Allow all the time\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text(
                            "✓ Background location permission granted",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                if (!launcherWaitingAtOpen) {
                    com.randallengineering.jokarztimeclock.ui.components.LauncherAccessSection(context)
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // TASKER SECTION
                Text("TASKER", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                ScaledFilledTonalButton(
                    onClick = { com.randallengineering.jokarztimeclock.engine.TaskerHelper.launchTaskerSetup(context) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tasker Setup Instructions", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(4.dp))
                ScaledFilledTonalButton(
                    onClick = { com.randallengineering.jokarztimeclock.engine.TaskerHelper.exportProfileFile(context) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    // Writes a real .prf.xml to Downloads, then shows the import steps. The old
                    // button "imported" the profile with an undocumented tasker://... URI and no file.
                    Text("Export Tasker profile (.prf.xml)", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    "Tasker never imports this task's file for you — the button writes " +
                        "Downloads/${com.randallengineering.jokarztimeclock.engine.TaskerProfileExport.FILE_NAME} " +
                        "and then you import it in Tasker.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Run Tasker task on clock in/out", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Optional. Needs Tasker ▸ Preferences ▸ Misc ▸ Allow External Access",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FluidSwitch(
                        checked = runTaskerTask,
                        onCheckedChange = { checked ->
                            runTaskerTask = checked
                            val granted = context.checkSelfPermission(
                                com.randallengineering.jokarztimeclock.engine.TaskerContract.PERMISSION_TASKER_RUN_TASKS
                            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                            if (checked && !granted &&
                                com.randallengineering.jokarztimeclock.engine.TaskerBridge.isTaskerInstalled(context)
                            ) {
                                // This permission belongs to Tasker, not to Android, so there is no
                                // system runtime-permission dialog to launch — asking for one would be
                                // a silent no-op. Tasker itself grants it once external access is on.
                                android.widget.Toast.makeText(
                                    context,
                                    "Turn on Tasker ▸ Preferences ▸ Misc ▸ Allow External Access. Tasker will then ask you to allow Jokarz Timeclock.",
                                    android.widget.Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    )
                }
                if (runTaskerTask) {
                    OutlinedTextField(
                        value = taskerTaskName,
                        onValueChange = { taskerTaskName = it },
                        label = { Text("Exact Tasker task name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Text("PAY SCHEDULE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                PaySchedule.values().forEach { s ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .expressiveClickable { schedule = s }
                            .padding(vertical = 4.dp)
                    ) {
                        androidx.compose.material3.RadioButton(selected = schedule == s, onClick = { schedule = s })
                        Text(s.label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 6.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = standardText,
                        onValueChange = { newStandard ->
                            standardText = newStandard
                            val newStandardVal = InputValidation.parseDecimal(newStandard)
                            if (newStandardVal != null && newStandardVal in 1.0..24.0) {
                                val meal = if (autoBreak) currentSettings.unpaidMealDuration else 0.0
                                val currentCliffVal = InputValidation.parseDecimal(cliffText) ?: currentSettings.effectiveCliffHours
                                val currentStandardVal = InputValidation.parseDecimal(currentSettings.standardShiftHours.toString()) ?: currentSettings.standardShiftHours
                                val buffer = maxOf(0.0, currentCliffVal - (currentStandardVal + meal))
                                val newCliff = newStandardVal + meal + (if (buffer > 0.0) buffer else 2.0)
                                cliffText = String.format(Locale.US, "%.1f", newCliff)
                            }
                        },
                        label = { Text("Standard Shift") },
                        suffix = { Text("h") },
                        isError = !standardCheck.ok,
                        supportingText = standardCheck.error?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cliffText,
                        onValueChange = { cliffText = it },
                        label = { Text("OT Cliff Target") },
                        suffix = { Text("h") },
                        isError = !cliffCheck.ok,
                        supportingText = cliffCheck.error?.let { { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("OVERTIME MULTIPLIER", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val multipliers = listOf(1.0, 1.5, 2.0)
                ConnectedToggleGroup(
                    // A multiplier saved by an older build that is not one of the three still shows
                    // (nothing selected) and is kept unless the owner picks another.
                    options = multipliers,
                    selected = otMultiplier,
                    onSelect = { otMultiplier = it },
                    label = { "${it}x" },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("THEME & VISUALS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ThemeMode.values().forEach { t ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .expressiveClickable { theme = t }
                            .padding(vertical = 2.dp)
                    ) {
                        androidx.compose.material3.RadioButton(selected = theme == t, onClick = { theme = t })
                        Text(t.label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 6.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Privacy Mode (Hide Dollar Amounts)", style = MaterialTheme.typography.bodySmall)
                    FluidSwitch(checked = hideMoneyAmounts, onCheckedChange = { hideMoneyAmounts = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Live Ongoing Notification (Android Bar)", style = MaterialTheme.typography.bodySmall)
                    FluidSwitch(checked = liveNotificationEnabled, onCheckedChange = { liveNotificationEnabled = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Sound Chimes & Clicks", style = MaterialTheme.typography.bodySmall)
                    FluidSwitch(checked = soundEnabled, onCheckedChange = { soundEnabled = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Haptic Vibration Feedback", style = MaterialTheme.typography.bodySmall)
                    FluidSwitch(checked = hapticEnabled, onCheckedChange = { hapticEnabled = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Reduce Transparency (solid, no glass blur)", style = MaterialTheme.typography.bodySmall)
                    FluidSwitch(checked = reduceTransparency, onCheckedChange = { reduceTransparency = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Shift Milestone Notifications", style = MaterialTheme.typography.bodySmall)
                    FluidSwitch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("LIVE CHIP & COLOROS BACKGROUND", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "The status bar timer is drawn by Android. If it ever stops moving, these are the " +
                        "phone settings that control it — ColorOS can freeze a background app unless it " +
                        "is exempt from battery optimisation and allowed to run at startup.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                ConnectedButtonGroup(
                    actions = listOf(
                        ConnectedAction("Notifications", onClick = {
                            (context as? android.app.Activity)?.let { PermissionHelper.openNotificationSettings(it) }
                        }),
                        ConnectedAction("Battery", onClick = {
                            val act = context as? android.app.Activity
                            if (act != null) {
                                if (!PermissionHelper.requestIgnoreBatteryOptimizations(act)) {
                                    PermissionHelper.openAutostartSettings(act)
                                }
                            }
                        }),
                        ConnectedAction("Autostart", onClick = {
                            (context as? android.app.Activity)?.let { PermissionHelper.openAutostartSettings(it) }
                        })
                    ),
                    size = ExpressiveButtonSize.ExtraSmall,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Auto-Deduct 30m Meal After 4h", style = MaterialTheme.typography.bodySmall)
                    FluidSwitch(checked = autoBreak, onCheckedChange = { autoBreak = it })
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Text("BACKUP & RESTORE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "Export every shift, PTO entry and setting to a file, or restore from one. " +
                        "You will see exactly what an import changes before anything is applied.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                ConnectedButtonGroup(
                    actions = listOf(
                        ConnectedAction("Export", icon = Icons.Rounded.FileUpload, onClick = {
                            val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                            exportLauncher.launch("jokarz-timeclock-backup-$day.json")
                        }),
                        // Some file managers label .json as octet-stream, so */* keeps those files pickable.
                        ConnectedAction("Import", icon = Icons.Rounded.FileDownload, onClick = {
                            importLauncher.launch(arrayOf("application/json", "*/*"))
                        })
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Text("IMPORT AN OLD PAYROLL CSV", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "Bring in shifts from an old CSV export, e.g. a 'Transfer Dock' timesheet. " +
                        "Durations are recalculated from the start and end times.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                ScaledFilledTonalButton(
                    // Providers label a .csv/.txt inconsistently: text/csv, text/comma-separated-values,
                    // text/plain, or application/octet-stream for a file with no known extension. The
                    // named types sort real text first in pickers that honour them; */* keeps a file
                    // with any other label pickable. The parser refuses anything that is not his CSV.
                    onClick = { csvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Choose CSV file", style = MaterialTheme.typography.bodySmall)
                }

            }
        },
        confirmButton = {
            ScaledButton(
                enabled = settingsValid,
                onClick = {
                    onSave(
                        currentSettings.copy(
                            paySchedule = schedule,
                            standardShiftHours = standardCheck.value ?: currentSettings.standardShiftHours,
                            cliffHours = cliffCheck.value ?: currentSettings.cliffHours,
                            otMultiplier = otMultiplier,
                            theme = theme,
                            soundEnabled = soundEnabled,
                            hapticEnabled = hapticEnabled,
                            reduceTransparency = reduceTransparency,
                            notificationsEnabled = notificationsEnabled,
                            liveNotificationEnabled = liveNotificationEnabled,
                            hideMoneyAmounts = hideMoneyAmounts,
                            autoBreakDeduction = autoBreak,
                            geofenceEnabled = geofenceEnabled,
                            useTaskerFallback = useTaskerFallback,
                            runTaskerTaskOnClock = runTaskerTask,
                            taskerTaskName = taskerTaskName.trim(),
                            // An invalid coordinate (possible only with the geofence off) keeps the saved one.
                            workLatitude = latCheck.value ?: currentSettings.workLatitude,
                            workLongitude = lngCheck.value ?: currentSettings.workLongitude,
                            geofenceRadiusMeters = radiusMeters,
                            workAddressName = addressName
                        )
                    )
                }
            ) {
                Text("Save Settings")
            }
        },
        dismissButton = {
            DialogBackButton(onClick = onDismiss)
        }
    )

    importError?.let { reason ->
        ExpressiveAlertDialog(
            onDismissRequest = { importError = null },
            title = { Text("Import refused", fontWeight = FontWeight.Bold) },
            text = { Text(reason + "\n\nNothing was changed.", style = MaterialTheme.typography.bodyMedium) },
            confirmButton = { DialogBackButton("OK", onClick = { importError = null }) }
        )
    }

    pendingImport?.let { valid ->
        ImportBackupConfirmDialog(
            backup = valid,
            onPlanImport = onPlanImport,
            onConfirm = { mode ->
                pendingImport = null
                onConfirmImport(valid.state, mode)
            },
            onDismiss = { pendingImport = null }
        )
    }

    pendingCsv?.let { pending ->
        CsvImportPreviewDialog(
            fileName = pending.fileName,
            parsed = pending.parsed,
            onPlanCsvImport = onPlanCsvImport,
            onConfirm = { mode ->
                pendingCsv = null
                onConfirmCsvImport(pending.parsed, mode)
            },
            onDismiss = { pendingCsv = null }
        )
    }
}

/** A CSV that parsed completely and is waiting for the owner to read its preview. */
private class PendingCsv(val fileName: String, val parsed: CsvParseResult.Success)

/** Largest file we will read into memory; a real backup of years of shifts is well under 1 MB. */
private const val MAX_BACKUP_BYTES = 20 * 1024 * 1024

private fun writeBackup(context: Context, uri: Uri, text: String): Boolean = try {
    context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray(Charsets.UTF_8)) } != null
} catch (e: Exception) {
    false
}

private fun readBackup(context: Context, uri: Uri): BackupCodec.Decoded = try {
    val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
        val buffer = ByteArray(MAX_BACKUP_BYTES + 1)
        var total = 0
        while (total < buffer.size) {
            val n = input.read(buffer, total, buffer.size - total)
            if (n < 0) break
            total += n
        }
        buffer.copyOf(total)
    }
    when {
        bytes == null -> BackupCodec.Decoded.Invalid("The file could not be opened.")
        bytes.size > MAX_BACKUP_BYTES -> BackupCodec.Decoded.Invalid("The file is too large to be a Jokarz Timeclock backup.")
        else -> BackupCodec.decode(String(bytes, Charsets.UTF_8))
    }
} catch (e: Exception) {
    BackupCodec.Decoded.Invalid("The file could not be read.")
}

@Composable
private fun ImportBackupConfirmDialog(
    backup: BackupCodec.Decoded.Valid,
    onPlanImport: (TimeclockState, ImportMode) -> ImportPlan,
    onConfirm: (ImportMode) -> Unit,
    onDismiss: () -> Unit
) {
    // MERGE is the default because it can never end a running shift or overwrite settings.
    var mode by remember { mutableStateOf(ImportMode.MERGE) }
    val plan = remember(mode) { onPlanImport(backup.state, mode) }
    val source = if (backup.sourceVersion == 0) {
        "Legacy export (no app version or export date recorded)."
    } else {
        val exported = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(backup.exportedAtMs))
        "Made by Jokarz Timeclock v${backup.appVersionName ?: "?"} on $exported (backup format v${backup.sourceVersion})."
    }

    ExpressiveAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import backup?", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(source, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                backup.warnings.forEach { warning ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("⚠ $warning", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                Spacer(modifier = Modifier.height(10.dp))
                ConnectedToggleGroup(
                    options = listOf(ImportMode.REPLACE, ImportMode.MERGE),
                    selected = mode,
                    onSelect = { mode = it },
                    label = { if (it == ImportMode.REPLACE) "Replace all" else "Merge by id" },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Selected: " + (if (mode == ImportMode.REPLACE) "Replace everything" else "Merge by id"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(plan.summary, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            ScaledButton(onClick = { onConfirm(mode) }) {
                Text(if (mode == ImportMode.REPLACE) "Replace" else "Merge")
            }
        },
        dismissButton = {
            DialogBackButton(onClick = onDismiss)
        }
    )
}

private fun readCsv(context: Context, uri: Uri): CsvFileReader.Result = try {
    context.contentResolver.openInputStream(uri).use { CsvFileReader.read(it) }
} catch (e: Exception) {
    CsvFileReader.Result.Refused("The file could not be read. Nothing was imported.")
}

private fun displayName(context: Context, uri: Uri): String = try {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
    }
} catch (e: Exception) {
    null
} ?: uri.lastPathSegment ?: "the chosen file"

/**
 * Everything a CSV import would bring in, shown before anything is written: every entry (none are
 * summarised away), every flag in the importer's own words, and the planner's statement of the
 * selected mode. Only a fully parsed file ever reaches this dialog.
 */
@Composable
private fun CsvImportPreviewDialog(
    fileName: String,
    parsed: CsvParseResult.Success,
    onPlanCsvImport: (CsvParseResult.Success, ImportMode) -> CsvImportPreview,
    onConfirm: (ImportMode) -> Unit,
    onDismiss: () -> Unit
) {
    // MERGE is the default for the same reason as a backup import: it keeps every existing shift.
    var mode by remember { mutableStateOf(ImportMode.MERGE) }
    val preview = remember(mode) { onPlanCsvImport(parsed, mode) }
    val modeLabel = if (mode == ImportMode.REPLACE) "Replace my shifts" else "Merge by id"

    ExpressiveAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import CSV?", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(fileName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "${preview.entriesParsed} ${if (preview.entriesParsed == 1) "entry" else "entries"} will be imported" +
                        if (preview.entriesNeedingAttention > 0) ", ${preview.entriesNeedingAttention} need a look." else ".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))
                ConnectedToggleGroup(
                    options = listOf(ImportMode.REPLACE, ImportMode.MERGE),
                    selected = mode,
                    onSelect = { mode = it },
                    label = { if (it == ImportMode.REPLACE) "Replace shifts" else "Merge by id" },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("Selected: $modeLabel", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Text(preview.modeStatement, style = MaterialTheme.typography.bodySmall)
                Text(preview.keepsStatement, style = MaterialTheme.typography.bodySmall)

                if (preview.anomalies.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("FLAGGED — READ BEFORE IMPORTING", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    preview.anomalies.forEach { anomaly ->
                        Spacer(modifier = Modifier.height(4.dp))
                        if (anomaly.kind.informational) {
                            Text("ℹ ${anomaly.message}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "⚠ ${anomaly.message}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("EVERY ENTRY IN THE FILE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                preview.rows.forEach { row -> CsvPreviewRow(row) }
            }
        },
        confirmButton = {
            ScaledButton(onClick = { onConfirm(mode) }) {
                Text(if (mode == ImportMode.REPLACE) "Replace" else "Merge")
            }
        },
        dismissButton = {
            DialogBackButton(onClick = onDismiss)
        }
    )
}

@Composable
private fun CsvPreviewRow(row: CsvImportPreview.PreviewRow) {
    val needsAttention = row.anomalyKinds.any { !it.informational }
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = if (needsAttention) MaterialTheme.colorScheme.errorContainer else Transparent,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(row.localDate, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(row.durationText, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
            val end = if (row.localEndDate != row.localDate) "${row.localEndDate} ${row.localEnd}" else row.localEnd
            Text(
                "${row.localStart} – $end · break ${row.breakText} · line ${row.line}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (row.note.isNotBlank()) {
                Text(row.note, style = MaterialTheme.typography.bodySmall)
            }
            if (row.anomalyKinds.isNotEmpty()) {
                Text(
                    (if (needsAttention) "⚠ " else "ℹ ") + row.anomalyKinds.joinToString { anomalyLabel(it) },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (needsAttention) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun anomalyLabel(kind: AnomalyKind): String = when (kind) {
    AnomalyKind.MISSED_CLOCK_OUT -> "missed clock-out?"
    AnomalyKind.IMPLAUSIBLE_DURATION -> "very long shift"
    AnomalyKind.OVERNIGHT_ROLLED -> "ends the next day"
    AnomalyKind.VERY_SHORT_ENTRY -> "very short entry"
    AnomalyKind.OVERLAPPING_ENTRIES -> "overlaps another shift"
}

@Composable
fun AnalyticsDialog(
    state: TimeclockState,
    onDismiss: () -> Unit
) {
    ExpressiveAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp))
                Text("Weekly Analytics", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column {
                WeeklyChart(state = state)
            }
        },
        confirmButton = {
            DialogBackButton("Done", filled = true, onClick = onDismiss)
        }
    )
}

@Composable
fun TimesheetReportDialog(
    state: TimeclockState,
    totals: PeriodTotals,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val sdfTime = SimpleDateFormat("h:mm a", Locale.US)

    ExpressiveAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(end = 8.dp))
                    Text("Timesheet Summary", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
                ScaledIconButton(onClick = {
                    shareCsvTimesheet(context, state)
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share CSV")
                }
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Total Period Payable:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${String.format("%.1f", totals.totalPayableHoursPeriod)} hrs", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            Text("Total Overtime:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${String.format("%.1f", totals.totalOtHoursPeriod)} hrs", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            Text("Estimated Total (${state.displayMode.name}):", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(PayrollEngine.formatMoney(totals.periodEarnings), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }

                Text("SHIFTS LOG", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                state.sessions.reversed().forEach { s ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column {
                            Text(sdfDate.format(Date(s.start)), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text("${sdfTime.format(Date(s.start))} - ${sdfTime.format(Date(s.end))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(PayrollEngine.formatDurationShort(s.end - s.start), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            DialogBackButton("Close", filled = true, onClick = onDismiss)
        }
    )
}

fun shareCsvTimesheet(context: Context, state: TimeclockState) {
    try {
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val sdfTime = SimpleDateFormat("HH:mm:ss", Locale.US)
        val sdfDay = SimpleDateFormat("EEE", Locale.US)

        val csv = StringBuilder("Date,Day,Start Time,End Time,Break (Mins),Tech Duration (Hours),Tech Duration (Formatted),Notes\n")
        state.sessions.forEach { s ->
            val dStart = Date(s.start)
            val dEnd = Date(s.end)
            val breakMins = s.breakMs / 60000L
            val durHours = (s.end - s.start) / 3600000.0
            val durFmt = PayrollEngine.formatDurationShort(s.end - s.start)
            csv.append("\"${sdfDate.format(dStart)}\",\"${sdfDay.format(dStart)}\",\"${sdfTime.format(dStart)}\",\"${sdfTime.format(dEnd)}\",$breakMins,${String.format(Locale.US, "%.2f", durHours)},\"$durFmt\",\"${s.note.replace("\"", "\"\"")}\"\n")
        }

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, csv.toString())
            type = "text/csv"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Share Timesheet CSV")
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
