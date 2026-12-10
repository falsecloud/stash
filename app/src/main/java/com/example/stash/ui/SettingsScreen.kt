package com.example.stash.ui

import android.app.TimePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.stash.data.Settings
import com.example.stash.reminder.Reminders
import com.example.stash.ui.theme.Ink
import com.example.stash.ui.theme.Line
import com.example.stash.ui.theme.Muted
import com.example.stash.ui.theme.Paper

@Composable
fun SettingsScreen(settings: Settings, onBack: () -> Unit) {
    val context = LocalContext.current

    var workerUrl by remember { mutableStateOf(settings.workerUrl) }
    var useAi by remember { mutableStateOf(settings.useAi) }
    var days by remember { mutableStateOf(settings.reminderDays) }
    var hour by remember { mutableStateOf(settings.reminderHour) }
    var minute by remember { mutableStateOf(settings.reminderMinute) }

    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 20.dp, top = 10.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(19.dp),
                    tint = Paper
                )
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleMedium,
                color = Paper,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        SectionLabel("Reminders")

        SettingRow(
            title = "Time",
            value = formatTime(hour, minute),
            onClick = {
                TimePickerDialog(
                    context,
                    { _, pickedHour, pickedMinute ->
                        hour = pickedHour
                        minute = pickedMinute
                        settings.reminderHour = pickedHour
                        settings.reminderMinute = pickedMinute
                        Reminders.schedule(context, settings)
                    },
                    hour,
                    minute,
                    true
                ).show()
            }
        )

        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            LabelChip(label = "Off", active = days == 0) {
                days = 0
                settings.reminderDays = 0
                Reminders.schedule(context, settings)
            }
            LabelChip(label = "Daily", active = days == 1) {
                days = 1
                settings.reminderDays = 1
                Reminders.schedule(context, settings)
            }
            LabelChip(label = "Every 3 days", active = days == 3) {
                days = 3
                settings.reminderDays = 3
                Reminders.schedule(context, settings)
            }
            LabelChip(label = "Weekly", active = days == 7) {
                days = 7
                settings.reminderDays = 7
                Reminders.schedule(context, settings)
            }
        }

        Hint("Stash nudges you about old, unopened saves at this time. Android may shift it a little to save battery.")

        SectionLabel("AI categories")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Use AI categories",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Paper
                )
                Text(
                    text = "Falls back to keywords",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
            }
            Switch(
                checked = useAi,
                onCheckedChange = {
                    useAi = it
                    settings.useAi = it
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Ink,
                    checkedTrackColor = Paper,
                    checkedBorderColor = Paper,
                    uncheckedThumbColor = Muted,
                    uncheckedTrackColor = Color.Transparent,
                    uncheckedBorderColor = Line
                )
            )
        }

        OutlinedTextField(
            value = workerUrl,
            onValueChange = {
                workerUrl = it
                settings.workerUrl = it
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            placeholder = {
                Text(
                    text = "https://stash.you.workers.dev",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
            },
            textStyle = MaterialTheme.typography.bodySmall,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Paper.copy(alpha = 0.45f),
                unfocusedBorderColor = Line,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                cursorColor = Paper
            )
        )

        Hint("Only the caption and link are sent. The Anthropic key stays in your worker. Applies to new saves.")

        Spacer(Modifier.height(44.dp))

        Text(
            text = "Stash 1.0  ·  links only, never your Instagram login",
            style = MaterialTheme.typography.labelSmall,
            color = Muted.copy(alpha = 0.7f),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = Muted,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 4.dp)
    )
}

@Composable
private fun SettingRow(title: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = Paper,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = Muted
        )
    }
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp),
        thickness = 0.5.dp,
        color = Line.copy(alpha = 0.7f)
    )
}

@Composable
private fun Hint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = Muted,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}
