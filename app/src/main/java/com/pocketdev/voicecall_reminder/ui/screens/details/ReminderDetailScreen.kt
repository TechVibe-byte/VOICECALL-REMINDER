package com.pocketdev.voicecall_reminder.ui.screens.details

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.ui.graphics.Color
import com.pocketdev.voicecall_reminder.util.ContactActionHelper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.pocketdev.voicecall_reminder.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.model.ReminderStatus
import com.pocketdev.voicecall_reminder.ui.components.DeleteConfirmationDialog
import com.pocketdev.voicecall_reminder.ui.components.NdotText
import com.pocketdev.voicecall_reminder.ui.components.NothingBadge
import com.pocketdev.voicecall_reminder.ui.components.NothingButtonVariant
import com.pocketdev.voicecall_reminder.ui.components.NothingCard
import com.pocketdev.voicecall_reminder.ui.components.NothingPillButton
import com.pocketdev.voicecall_reminder.ui.components.NothingSectionHeader
import com.pocketdev.voicecall_reminder.ui.theme.AccentAmber
import com.pocketdev.voicecall_reminder.ui.theme.AccentMint
import com.pocketdev.voicecall_reminder.ui.theme.NothingBlack
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorder
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorderBright
import com.pocketdev.voicecall_reminder.ui.theme.NothingCardBackground
import com.pocketdev.voicecall_reminder.ui.theme.NothingDarkSurface
import com.pocketdev.voicecall_reminder.ui.theme.NothingRed
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextMuted
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextSecondary
import com.pocketdev.voicecall_reminder.ui.theme.NothingWhite
import com.pocketdev.voicecall_reminder.ui.theme.PillShape
import com.pocketdev.voicecall_reminder.util.AudioRecordingHelper
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderDetailScreen(
    reminder: Reminder?,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    onToggleComplete: (Reminder) -> Unit,
    onToggleSubtask: ((String) -> Unit)? = null,
    onSnooze: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onTriggerTestCall: (Context, Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    val audioHelper = remember { AudioRecordingHelper(context) }
    var isPlayingMemo by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            audioHelper.cleanup()
        }
    }

    if (reminder == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(NothingBlack)
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NdotText(text = "REMINDER NOT FOUND", fontSize = 16.sp, color = NothingTextMuted)
            Spacer(modifier = Modifier.height(16.dp))
            NothingPillButton(
                text = "GO BACK",
                onClick = onNavigateBack,
                variant = NothingButtonVariant.OUTLINE
            )
        }
        return
    }

    val isCompleted = reminder.isCompleted
    val statusDotColor = when {
        isCompleted -> AccentMint
        reminder.isMissed -> NothingRed
        reminder.status == ReminderStatus.SNOOZED -> AccentAmber
        else -> NothingWhite
    }

    Scaffold(
        containerColor = NothingBlack,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.smallTopAppBarColors(
                    containerColor = NothingBlack,
                    titleContentColor = NothingWhite,
                    navigationIconContentColor = NothingWhite,
                    actionIconContentColor = NothingWhite
                ),
                title = {
                    NdotText(
                        text = "REMINDER // DETAIL",
                        fontSize = 15.sp,
                        letterSpacing = 2.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = NothingWhite)
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToEdit(reminder.id) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = NothingWhite)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = NothingRed)
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = NothingBlack,
                border = BorderStroke(1.dp, NothingBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NothingPillButton(
                        text = "SNOOZE +${reminder.snoozeDurationMinutes}M",
                        onClick = { onSnooze(reminder.id) },
                        variant = NothingButtonVariant.OUTLINE,
                        modifier = Modifier.weight(1f)
                    )

                    NothingPillButton(
                        text = if (isCompleted) "RE-ACTIVATE" else "MARK DONE",
                        onClick = { onToggleComplete(reminder) },
                        variant = if (isCompleted) NothingButtonVariant.OUTLINE else NothingButtonVariant.PRIMARY,
                        icon = if (isCompleted) Icons.Default.Check else Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NothingBlack)
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Status, Category, and Mode Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NothingBadge(
                        text = reminder.status.name,
                        dotColor = statusDotColor
                    )

                    NothingBadge(
                        text = reminder.category.displayName.uppercase(),
                        dotColor = null,
                        textColor = NothingTextSecondary
                    )
                }

                if (reminder.isNagMode) {
                    NothingBadge(
                        text = "NAG MODE",
                        dotColor = NothingRed,
                        textColor = NothingRed,
                        borderColor = NothingRed.copy(alpha = 0.5f)
                    )
                } else if (reminder.isVoiceAnnouncementEnabled) {
                    NothingBadge(
                        text = "VOICE ON",
                        dotColor = AccentMint,
                        textColor = AccentMint,
                        borderColor = AccentMint.copy(alpha = 0.4f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Title
            Text(
                text = reminder.title.uppercase(),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                letterSpacing = 1.sp,
                color = NothingWhite
            )

            // Voice Memo Playback Bar (if present)
            if (!reminder.voiceMemoPath.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                NothingCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(NothingDarkSurface, PillShape)
                                    .border(BorderStroke(1.dp, NothingBorder), PillShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_mic),
                                    contentDescription = "Voice Memo",
                                    tint = NothingRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                NdotText(
                                    text = "ATTACHED VOICE MEMO",
                                    fontSize = 11.sp,
                                    letterSpacing = 1.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Plays during incoming voice call",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = NothingTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        NothingPillButton(
                            text = if (isPlayingMemo) "STOP" else "LISTEN",
                            onClick = {
                                if (isPlayingMemo) {
                                    audioHelper.stopPlayback()
                                    isPlayingMemo = false
                                } else {
                                    isPlayingMemo = true
                                    audioHelper.startPlayback(reminder.voiceMemoPath) {
                                        isPlayingMemo = false
                                    }
                                }
                            },
                            variant = if (isPlayingMemo) NothingButtonVariant.RED else NothingButtonVariant.PRIMARY,
                            icon = Icons.Default.PlayArrow,
                            modifier = Modifier.height(38.dp),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Subtasks / Checklist
            if (reminder.hasSubtasks) {
                Spacer(modifier = Modifier.height(20.dp))
                NothingSectionHeader(
                    title = "CHECKLIST (${reminder.completedSubtasksCount}/${reminder.totalSubtasksCount})",
                    modifier = Modifier.padding(horizontal = 0.dp, vertical = 0.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NothingCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        reminder.subtasks.forEachIndexed { index, task ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleSubtask?.invoke(task.id) }
                                    .padding(vertical = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .background(
                                            if (task.isCompleted) NothingWhite else NothingDarkSurface,
                                            RoundedCornerShape(4.dp)
                                        )
                                        .border(
                                            BorderStroke(
                                                1.dp,
                                                if (task.isCompleted) NothingWhite else NothingBorderBright
                                            ),
                                            RoundedCornerShape(4.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (task.isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = NothingBlack,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = task.title,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                                    color = if (task.isCompleted) NothingTextMuted else NothingWhite
                                )
                            }
                            if (index < reminder.subtasks.size - 1) {
                                Spacer(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(NothingBorder)
                                )
                            }
                        }
                    }
                }
            }

            // Full Description / Notes
            if (reminder.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(20.dp))
                NothingSectionHeader(
                    title = "VOICE SCRIPT & NOTES",
                    modifier = Modifier.padding(horizontal = 0.dp, vertical = 0.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NothingCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = reminder.description,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = NothingWhite
                        )
                    }
                }
            }

            // Attached Contact Card
            if (reminder.hasContact) {
                Spacer(modifier = Modifier.height(20.dp))
                NothingSectionHeader(
                    title = "ATTACHED CONTACT",
                    modifier = Modifier.padding(horizontal = 0.dp, vertical = 0.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                NothingCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(NothingBlack, CircleShape)
                                    .border(1.dp, AccentMint, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = AccentMint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reminder.contactDisplayName.uppercase(),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NothingWhite
                                )
                                if (!reminder.contactPhoneNumber.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = reminder.contactPhoneNumber,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = NothingTextSecondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Quick Call
                            NothingPillButton(
                                text = "CALL",
                                onClick = {
                                    ContactActionHelper.callContact(context, reminder.contactPhoneNumber)
                                },
                                variant = NothingButtonVariant.PRIMARY,
                                icon = Icons.Default.Call,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            )

                            // Quick WhatsApp
                            NothingPillButton(
                                text = "WHATSAPP",
                                onClick = {
                                    ContactActionHelper.openWhatsApp(context, reminder.contactPhoneNumber)
                                },
                                variant = NothingButtonVariant.OUTLINE,
                                icon = Icons.Default.Send,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "💡 When the reminder rings, swipe left to open WhatsApp or swipe right to call directly.",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = NothingTextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Timing & Configuration Card
            NothingSectionHeader(
                title = "SCHEDULE & CONFIG",
                modifier = Modifier.padding(horizontal = 0.dp, vertical = 0.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            NothingCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    NothingDetailRow(label = "DATE & TIME", value = reminder.formattedDateTime)
                    NothingDetailRow(label = "RECURRENCE", value = reminder.repeatLabel.uppercase())
                    NothingDetailRow(label = "CALLER PERSONA", value = reminder.callerPersona.callerTitle.uppercase())
                    NothingDetailRow(
                        label = "EARLY NOTICE",
                        value = reminder.preReminderLabel.uppercase()
                    )
                    NothingDetailRow(
                        label = "RINGTONE",
                        value = if (reminder.customRingtoneUri != null) "CUSTOM AUDIO" else reminder.alertSound.uppercase()
                    )
                    NothingDetailRow(
                        label = "VIBRATION",
                        value = reminder.vibrationPattern.displayName.uppercase(),
                        isLast = !reminder.isNagMode
                    )
                    if (reminder.isNagMode) {
                        NothingDetailRow(
                            label = "NAG ESCALATION",
                            value = "EVERY ${reminder.nagIntervalMinutes}M (${reminder.nagRemainingCount} LEFT)",
                            valueColor = NothingRed,
                            isLast = true
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Test Call Button
            NothingPillButton(
                text = "TEST VOICE CALL REMINDER",
                onClick = { onTriggerTestCall(context, reminder) },
                variant = NothingButtonVariant.PRIMARY,
                icon = Icons.Default.Call,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            reminderTitle = reminder.title,
            onConfirm = {
                onDelete(reminder.id)
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun NothingDetailRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = NothingWhite,
    isLast: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = NothingTextSecondary
            )
            Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = valueColor
            )
        }
        if (!isLast) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(NothingBorder)
            )
        }
    }
}

