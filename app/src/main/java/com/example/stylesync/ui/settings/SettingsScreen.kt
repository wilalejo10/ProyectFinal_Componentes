package com.example.stylesync.ui.settings

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.stylesync.R
import com.example.stylesync.ui.components.PrimaryButton
import com.example.stylesync.ui.theme.components.ConfirmDialog
import android.Manifest
import android.content.pm.PackageManager
import com.example.stylesync.notifications.ReminderScheduler

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onNotificationsChanged(granted)
    }

    LaunchedEffect(viewModel.notificationsEnabled, viewModel.reminderHour, viewModel.reminderMinute) {
        val permissionGranted = Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

        if (viewModel.notificationsEnabled && permissionGranted) {
            ReminderScheduler.schedule(context, viewModel.reminderHour, viewModel.reminderMinute)
        } else {
            ReminderScheduler.cancel(context)
        }
    }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    val time = "%02d:%02d".format(viewModel.reminderHour, viewModel.reminderMinute)
    val selectedLanguageLabel = when (viewModel.language) {
        "es" -> stringResource(R.string.language_spanish)
        "en" -> stringResource(R.string.language_english)
        else -> stringResource(R.string.language_system)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.settings_account), style = MaterialTheme.typography.labelLarge)
        Text(viewModel.userName, style = MaterialTheme.typography.titleLarge)
        Text(viewModel.userEmail, style = MaterialTheme.typography.bodyMedium)

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.settings_notifications))
            Switch(
                checked = viewModel.notificationsEnabled,
                onCheckedChange = { enabled ->
                    if (!enabled) {
                        viewModel.onNotificationsChanged(false)
                        ReminderScheduler.cancel(context)
                    } else if (Build.VERSION.SDK_INT >= 33 &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.onNotificationsChanged(true)
                    }
                }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = viewModel.notificationsEnabled) {
                    TimePickerDialog(
                        context,
                        { _, hour, minute -> viewModel.onReminderChanged(hour, minute) },
                        viewModel.reminderHour,
                        viewModel.reminderMinute,
                        DateFormat.is24HourFormat(context)
                    ).show()
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.settings_reminder_time),
                color = if (viewModel.notificationsEnabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.outline
            )
            Text(time, style = MaterialTheme.typography.titleMedium)
        }

        HorizontalDivider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showLanguageDialog = true }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.settings_language))
            Text(
                selectedLanguageLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        PrimaryButton(
            text = stringResource(R.string.settings_logout),
            onClick = { showLogoutDialog = true }
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.settings_language_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LanguageOption(
                        label = stringResource(R.string.language_system),
                        selected = viewModel.language == "system",
                        onClick = {
                            viewModel.onLanguageChanged("system")
                            showLanguageDialog = false
                            context.findActivity()?.recreate()
                        }
                    )
                    LanguageOption(
                        label = stringResource(R.string.language_spanish),
                        selected = viewModel.language == "es",
                        onClick = {
                            viewModel.onLanguageChanged("es")
                            showLanguageDialog = false
                            context.findActivity()?.recreate()
                        }
                    )
                    LanguageOption(
                        label = stringResource(R.string.language_english),
                        selected = viewModel.language == "en",
                        onClick = {
                            viewModel.onLanguageChanged("en")
                            showLanguageDialog = false
                            context.findActivity()?.recreate()
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    ConfirmDialog(
        showDialog = showLogoutDialog,
        title = stringResource(R.string.settings_logout),
        message = stringResource(R.string.settings_logout_confirm),
        onConfirm = {
            showLogoutDialog = false
            viewModel.logout()
            onLogout()
        },
        onDismiss = { showLogoutDialog = false }
    )
}

@Composable
private fun LanguageOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}