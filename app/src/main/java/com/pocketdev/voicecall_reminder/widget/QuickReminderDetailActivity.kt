package com.pocketdev.voicecall_reminder.widget

import android.content.Intent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Send
import com.pocketdev.voicecall_reminder.util.ContactActionHelper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.voicecall_reminder.MainActivity
import com.pocketdev.voicecall_reminder.ReminderCallActivity
import com.pocketdev.voicecall_reminder.alarm.ReminderScheduler
import com.pocketdev.voicecall_reminder.data.database.ReminderDatabaseHelper
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.model.ReminderStatus
import com.pocketdev.voicecall_reminder.data.repository.ReminderRepository
import com.pocketdev.voicecall_reminder.ui.theme.AccentMint
import com.pocketdev.voicecall_reminder.ui.theme.VoiceCallReminderTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class QuickReminderDetailActivity : ComponentActivity() {

    companion object {
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_DATE_MILLIS = "extra_date_millis"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        val dateMillis = intent.getLongExtra(EXTRA_DATE_MILLIS, -1L)

        setContent {
            VoiceCallReminderTheme(darkTheme = true) {
                QuickDetailScreen(
                    reminderId = reminderId,
                    dateMillis = dateMillis,
                    onDismiss = { finish() },
                    onOpenInApp = { id ->
                        val mainIntent = Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(mainIntent)
                        finish()
                    },
                    onOpenAddForDate = { targetDateMillis ->
                        val addIntent = Intent(this, QuickAddReminderActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra(QuickAddReminderActivity.EXTRA_INITIAL_DATE_MILLIS, targetDateMillis)
                        }
                        startActivity(addIntent)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun QuickDetailScreen(
    reminderId: Long,
    dateMillis: Long,
    onDismiss: () -> Unit,
    onOpenInApp: (Long) -> Unit,
    onOpenAddForDate: (Long) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var singleReminder by remember { mutableStateOf<Reminder?>(null) }
    var dateReminders by remember { mutableStateOf<List<Reminder>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(reminderId, dateMillis) {
        withContext(Dispatchers.IO) {
            val db = ReminderDatabaseHelper.getInstance(context)
            if (reminderId != -1L) {
                singleReminder = db.getById(reminderId)
            } else if (dateMillis != -1L) {
                val all = db.getAll()
                val targetCal = Calendar.getInstance().apply { timeInMillis = dateMillis }
                dateReminders = all.filter {
                    val remCal = Calendar.getInstance().apply { timeInMillis = it.scheduledTimeEpochMillis }
                    remCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR) &&
                    remCal.get(Calendar.DAY_OF_YEAR) == targetCal.get(Calendar.DAY_OF_YEAR)
                }.sortedBy { it.scheduledTimeEpochMillis }
            }
            isLoading = false
        }
    }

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
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (singleReminder != null) {
                    SingleReminderView(
                        reminder = singleReminder!!,
                        onDismiss = onDismiss,
                        onComplete = { r ->
                            coroutineScope.launch {
                                val repo = ReminderRepository.getInstance(context)
                                repo.markCompleted(r.id)
                                ReminderAppWidgetProvider.updateAllWidgets(context)
                                Toast.makeText(context, "✅ Marked as completed!", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            }
                        },
                        onSnooze = { r ->
                            coroutineScope.launch {
                                val repo = ReminderRepository.getInstance(context)
                                repo.snoozeReminder(r.id, 10)
                                ReminderAppWidgetProvider.updateAllWidgets(context)
                                Toast.makeText(context, "⏰ Snoozed for 10 minutes", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            }
                        },
                        onTestCall = { r ->
                            val intent = Intent(context, ReminderCallActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                putExtra(ReminderScheduler.EXTRA_REMINDER_ID, r.id)
                                putExtra(ReminderScheduler.EXTRA_REMINDER_TITLE, r.title)
                                putExtra(ReminderScheduler.EXTRA_REMINDER_DESCRIPTION, r.description)
                                putExtra(ReminderScheduler.EXTRA_REMINDER_SOUND, r.alertSound)
                                putExtra(ReminderScheduler.EXTRA_REMINDER_VIBRATE, r.isVibrationEnabled)
                                putExtra(ReminderScheduler.EXTRA_REMINDER_VOICE, r.isVoiceAnnouncementEnabled)
                                putExtra(ReminderScheduler.EXTRA_REMINDER_CATEGORY, r.category.name)
                                putExtra(ReminderScheduler.EXTRA_REMINDER_CALLER, r.callerPersona.name)
                            }
                            context.startActivity(intent)
                            onDismiss()
                        },
                        onOpenInApp = { onOpenInApp(singleReminder!!.id) }
                    )
                } else if (dateMillis != -1L) {
                    DateRemindersListView(
                        dateMillis = dateMillis,
                        reminders = dateReminders,
                        onDismiss = onDismiss,
                        onAddReminder = { onOpenAddForDate(dateMillis) },
                        onSelectReminder = { r ->
                            singleReminder = r
                        }
                    )
                } else {
                    Text("No reminder details available", modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SingleReminderView(
    reminder: Reminder,
    onDismiss: () -> Unit,
    onComplete: (Reminder) -> Unit,
    onSnooze: (Reminder) -> Unit,
    onTestCall: (Reminder) -> Unit,
    onOpenInApp: () -> Unit
) {
    // Top Bar
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = "${reminder.category.emoji} ${reminder.category.displayName}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Title
    Text(
        text = reminder.title,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )

    // Description
    if (reminder.description.isNotBlank()) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = reminder.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Time & Persona Info Card
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${reminder.formattedDate} at ${reminder.formattedTime}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = null,
                    tint = AccentMint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Caller: ${reminder.callerPersona.callerTitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (reminder.hasContact) {
                val context = LocalContext.current
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "👤", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = reminder.contactDisplayName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { ContactActionHelper.callContact(context, reminder.contactPhoneNumber) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = AccentMint, modifier = Modifier.size(16.dp))
                        }
                        IconButton(
                            onClick = { ContactActionHelper.openWhatsApp(context, reminder.contactPhoneNumber) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "WhatsApp", tint = Color(0xFF25D366), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Action Buttons
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { onComplete(reminder) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Done", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = { onSnooze(reminder) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text("Snooze", fontSize = 12.sp)
        }

        OutlinedButton(
            onClick = { onTestCall(reminder) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1.1f)
        ) {
            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Test Call", fontSize = 11.sp)
        }
    }
}

@Composable
private fun DateRemindersListView(
    dateMillis: Long,
    reminders: List<Reminder>,
    onDismiss: () -> Unit,
    onAddReminder: () -> Unit,
    onSelectReminder: (Reminder) -> Unit
) {
    val dateStr = remember(dateMillis) {
        SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date(dateMillis))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = dateStr,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${reminders.size} scheduled reminder${if (reminders.size == 1) "" else "s"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    if (reminders.isEmpty()) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("📅", fontSize = 28.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "No reminders scheduled for this date",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            reminders.forEach { r ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectReminder(r) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = r.formattedTime,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = r.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (r.description.isNotBlank()) {
                                Text(
                                    text = r.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }

                        Text(r.category.emoji, fontSize = 16.sp)
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // Bottom Action Buttons
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text("Close")
        }

        Button(
            onClick = onAddReminder,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.weight(1.3f)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Reminder", fontWeight = FontWeight.Bold)
        }
    }
}
