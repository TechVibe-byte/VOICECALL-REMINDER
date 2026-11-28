package com.pocketdev.voicecall_reminder.widget

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.voicecall_reminder.data.model.CallerPersona
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.model.ReminderCategory
import com.pocketdev.voicecall_reminder.data.model.ReminderStatus
import com.pocketdev.voicecall_reminder.data.model.RepeatInterval
import com.pocketdev.voicecall_reminder.data.repository.ReminderRepository
import com.pocketdev.voicecall_reminder.ui.theme.VoiceCallReminderTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class QuickAddReminderActivity : ComponentActivity() {

    companion object {
        const val EXTRA_INITIAL_DATE_MILLIS = "extra_initial_date_millis"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val initialDateMillis = intent.getLongExtra(
            EXTRA_INITIAL_DATE_MILLIS,
            System.currentTimeMillis()
        )

        setContent {
            VoiceCallReminderTheme(darkTheme = true) {
                QuickAddScreen(
                    initialDateMillis = initialDateMillis,
                    onDismiss = { finish() },
                    onReminderSaved = { reminder ->
                        val repo = ReminderRepository.getInstance(applicationContext)
                        CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                            repo.saveReminder(reminder)
                            ReminderAppWidgetProvider.updateAllWidgets(applicationContext)
                        }
                        Toast.makeText(
                            applicationContext,
                            "✅ Reminder scheduled for ${reminder.formattedTime}!",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickAddScreen(
    initialDateMillis: Long,
    onDismiss: () -> Unit,
    onReminderSaved: (Reminder) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isTitleError by remember { mutableStateOf(false) }

    // Date & Time setup
    val calendar = remember {
        Calendar.getInstance().apply {
            timeInMillis = initialDateMillis
            // Default time to +30 minutes from now or next top of hour
            val now = Calendar.getInstance()
            if (timeInMillis <= now.timeInMillis) {
                now.add(Calendar.MINUTE, 30)
                set(Calendar.HOUR_OF_DAY, now.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, now.get(Calendar.MINUTE))
            } else {
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
            }
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    var selectedDateYear by remember { mutableStateOf(calendar.get(Calendar.YEAR)) }
    var selectedDateMonth by remember { mutableStateOf(calendar.get(Calendar.MONTH)) }
    var selectedDateDay by remember { mutableStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }

    var selectedHour by remember { mutableStateOf(calendar.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableStateOf(calendar.get(Calendar.MINUTE)) }

    var selectedCategory by remember { mutableStateOf(ReminderCategory.GENERAL) }
    var selectedPersona by remember { mutableStateOf(CallerPersona.ASSISTANT) }
    var selectedRepeat by remember { mutableStateOf(RepeatInterval.NONE) }
    var isVoiceEnabled by remember { mutableStateOf(true) }

    val displayDate = remember(selectedDateYear, selectedDateMonth, selectedDateDay) {
        val cal = Calendar.getInstance().apply {
            set(selectedDateYear, selectedDateMonth, selectedDateDay)
        }
        SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()).format(cal.time)
    }

    val displayTime = remember(selectedHour, selectedMinute) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, selectedHour)
            set(Calendar.MINUTE, selectedMinute)
        }
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
    }

    // Scrim overlay container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .clickable(enabled = false) {} // Prevent dismiss on card click
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(scrollState)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Quick Reminder",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Scheduled from Home Widget",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) isTitleError = false
                    },
                    label = { Text("What would you like to be reminded of? *") },
                    placeholder = { Text("e.g., Take evening medication") },
                    isError = isTitleError,
                    supportingText = {
                        if (isTitleError) {
                            Text("Title is required", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Description Input
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Announcement Notes / Voice Script (Optional)") },
                    placeholder = { Text("Spoken aloud during simulated incoming call") },
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Date & Time Summary Card with Quick Chips
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "📅 Schedule",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.clickable {
                                        DatePickerDialog(
                                            context,
                                            { _, y, m, d ->
                                                selectedDateYear = y
                                                selectedDateMonth = m
                                                selectedDateDay = d
                                            },
                                            selectedDateYear,
                                            selectedDateMonth,
                                            selectedDateDay
                                        ).show()
                                    }
                                ) {
                                    Text(
                                        text = displayDate,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.clickable {
                                        TimePickerDialog(
                                            context,
                                            { _, h, m ->
                                                selectedHour = h
                                                selectedMinute = m
                                            },
                                            selectedHour,
                                            selectedMinute,
                                            false
                                        ).show()
                                    }
                                ) {
                                    Text(
                                        text = displayTime,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Chips: Today, Tomorrow, In 15m, In 1h, Tonight
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    val now = Calendar.getInstance()
                                    selectedDateYear = now.get(Calendar.YEAR)
                                    selectedDateMonth = now.get(Calendar.MONTH)
                                    selectedDateDay = now.get(Calendar.DAY_OF_MONTH)
                                },
                                label = { Text("Today", fontSize = 11.sp) }
                            )

                            FilterChip(
                                selected = false,
                                onClick = {
                                    val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
                                    selectedDateYear = tomorrow.get(Calendar.YEAR)
                                    selectedDateMonth = tomorrow.get(Calendar.MONTH)
                                    selectedDateDay = tomorrow.get(Calendar.DAY_OF_MONTH)
                                },
                                label = { Text("Tomorrow", fontSize = 11.sp) }
                            )

                            FilterChip(
                                selected = false,
                                onClick = {
                                    val in15 = Calendar.getInstance().apply { add(Calendar.MINUTE, 15) }
                                    selectedDateYear = in15.get(Calendar.YEAR)
                                    selectedDateMonth = in15.get(Calendar.MONTH)
                                    selectedDateDay = in15.get(Calendar.DAY_OF_MONTH)
                                    selectedHour = in15.get(Calendar.HOUR_OF_DAY)
                                    selectedMinute = in15.get(Calendar.MINUTE)
                                },
                                label = { Text("+15m", fontSize = 11.sp) }
                            )

                            FilterChip(
                                selected = false,
                                onClick = {
                                    val in60 = Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 1) }
                                    selectedDateYear = in60.get(Calendar.YEAR)
                                    selectedDateMonth = in60.get(Calendar.MONTH)
                                    selectedDateDay = in60.get(Calendar.DAY_OF_MONTH)
                                    selectedHour = in60.get(Calendar.HOUR_OF_DAY)
                                    selectedMinute = in60.get(Calendar.MINUTE)
                                },
                                label = { Text("+1h", fontSize = 11.sp) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Category Selector
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(ReminderCategory.values()) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = cat
                                when (cat) {
                                    ReminderCategory.BIRTHDAY -> {
                                        selectedPersona = CallerPersona.CELEBRATION_HOST
                                        selectedRepeat = RepeatInterval.YEARLY
                                    }
                                    ReminderCategory.WEDDING -> {
                                        selectedPersona = CallerPersona.EVENT_PLANNER
                                    }
                                    ReminderCategory.ANNIVERSARY -> {
                                        selectedPersona = CallerPersona.CELEBRATION_HOST
                                        selectedRepeat = RepeatInterval.YEARLY
                                    }
                                    ReminderCategory.CELEBRATION -> {
                                        selectedPersona = CallerPersona.CELEBRATION_HOST
                                    }
                                    else -> {}
                                }
                            },
                            label = { Text("${cat.emoji} ${cat.displayName}", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Recurrence
                Text(
                    text = "Recurrence",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val repeatOptions = listOf(
                        RepeatInterval.NONE to "Once",
                        RepeatInterval.DAILY to "Daily",
                        RepeatInterval.WEEKDAYS to "Weekdays",
                        RepeatInterval.WEEKLY to "Weekly",
                        RepeatInterval.YEARLY to "Yearly (Annual)"
                    )
                    items(repeatOptions) { (interval, label) ->
                        FilterChip(
                            selected = selectedRepeat == interval,
                            onClick = { selectedRepeat = interval },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Voice Call toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Simulate Incoming Voice Call",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Speaks reminder upon answering",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isVoiceEnabled,
                        onCheckedChange = { isVoiceEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                isTitleError = true
                                return@Button
                            }

                            val scheduleCal = Calendar.getInstance().apply {
                                set(selectedDateYear, selectedDateMonth, selectedDateDay, selectedHour, selectedMinute, 0)
                                set(Calendar.MILLISECOND, 0)
                            }

                            // If scheduled in the past, bump to +1 min from now
                            var triggerTime = scheduleCal.timeInMillis
                            if (triggerTime <= System.currentTimeMillis()) {
                                triggerTime = System.currentTimeMillis() + 60_000L
                            }

                            val newReminder = Reminder(
                                title = title.trim(),
                                description = description.trim(),
                                scheduledTimeEpochMillis = triggerTime,
                                repeatInterval = selectedRepeat,
                                isVoiceAnnouncementEnabled = isVoiceEnabled,
                                status = ReminderStatus.SCHEDULED,
                                category = selectedCategory,
                                callerPersona = selectedPersona
                            )

                            onReminderSaved(newReminder)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text("Schedule Alarm", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
