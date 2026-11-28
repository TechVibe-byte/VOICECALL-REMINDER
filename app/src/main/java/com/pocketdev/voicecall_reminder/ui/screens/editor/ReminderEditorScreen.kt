package com.pocketdev.voicecall_reminder.ui.screens.editor

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Send
import com.pocketdev.voicecall_reminder.util.ContactActionHelper
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import com.pocketdev.voicecall_reminder.R
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.pocketdev.voicecall_reminder.data.model.CallerPersona
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.model.ReminderCategory
import com.pocketdev.voicecall_reminder.data.model.ReminderStatus
import com.pocketdev.voicecall_reminder.data.model.RepeatInterval
import com.pocketdev.voicecall_reminder.data.model.SubTask
import com.pocketdev.voicecall_reminder.data.model.VibrationPattern
import com.pocketdev.voicecall_reminder.ui.components.NothingButtonVariant
import com.pocketdev.voicecall_reminder.ui.components.NothingPillButton
import com.pocketdev.voicecall_reminder.ui.components.NothingSelectableChip
import com.pocketdev.voicecall_reminder.ui.components.NothingSectionHeader
import com.pocketdev.voicecall_reminder.ui.theme.AccentMint
import com.pocketdev.voicecall_reminder.ui.theme.NothingBlack
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorder
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorderBright
import com.pocketdev.voicecall_reminder.ui.theme.NothingCardBackground
import com.pocketdev.voicecall_reminder.ui.theme.NothingCardShape
import com.pocketdev.voicecall_reminder.ui.theme.NothingChipShape
import com.pocketdev.voicecall_reminder.ui.theme.NothingDarkSurface
import com.pocketdev.voicecall_reminder.ui.theme.NothingRed
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextMuted
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextSecondary
import com.pocketdev.voicecall_reminder.ui.theme.NothingWhite
import com.pocketdev.voicecall_reminder.ui.theme.PillShape
import com.pocketdev.voicecall_reminder.util.AudioRecordingHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderEditorScreen(
    existingReminder: Reminder?,
    initialCategory: ReminderCategory? = null,
    onSave: (Reminder) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    val isEditing = existingReminder != null

    val initialTitle = when {
        existingReminder != null -> existingReminder.title
        initialCategory == ReminderCategory.BIRTHDAY -> "Birthday Celebration"
        initialCategory == ReminderCategory.WEDDING -> "Wedding Ceremony"
        initialCategory == ReminderCategory.ANNIVERSARY -> "Wedding Anniversary"
        initialCategory == ReminderCategory.CELEBRATION -> "Party Celebration"
        else -> ""
    }

    val initialDescription = when {
        existingReminder != null -> existingReminder.description
        initialCategory == ReminderCategory.BIRTHDAY -> "Wish them a happy birthday and celebrate their special day!"
        initialCategory == ReminderCategory.WEDDING -> "Wedding ceremony & reception celebration today. Remember gift and formal dress."
        initialCategory == ReminderCategory.ANNIVERSARY -> "Happy wedding anniversary! Celebrate love and togetherness."
        initialCategory == ReminderCategory.CELEBRATION -> "Party gathering and celebration."
        else -> ""
    }

    val initialCat = existingReminder?.category ?: initialCategory ?: ReminderCategory.GENERAL
    val initialPersona = existingReminder?.callerPersona ?: when (initialCategory) {
        ReminderCategory.BIRTHDAY, ReminderCategory.ANNIVERSARY, ReminderCategory.CELEBRATION -> CallerPersona.CELEBRATION_HOST
        ReminderCategory.WEDDING -> CallerPersona.EVENT_PLANNER
        else -> CallerPersona.ASSISTANT
    }
    val initialRepeat = existingReminder?.repeatInterval ?: when (initialCategory) {
        ReminderCategory.BIRTHDAY, ReminderCategory.ANNIVERSARY -> RepeatInterval.YEARLY
        else -> RepeatInterval.NONE
    }
    val initialPreReminder = existingReminder?.preReminderMinutes ?: when (initialCategory) {
        ReminderCategory.BIRTHDAY, ReminderCategory.ANNIVERSARY -> 1440
        ReminderCategory.WEDDING -> 2880
        ReminderCategory.CELEBRATION -> 60
        else -> 0
    }
    val initialSubtasks = existingReminder?.subtasks ?: when (initialCategory) {
        ReminderCategory.BIRTHDAY -> listOf(
            SubTask(title = "Buy birthday gift & card"),
            SubTask(title = "Order cake or celebratory flowers"),
            SubTask(title = "Call / send birthday wishes")
        )
        ReminderCategory.WEDDING -> listOf(
            SubTask(title = "Confirm RSVP & venue location"),
            SubTask(title = "Prepare wedding gift or envelope"),
            SubTask(title = "Pick up formal attire & shoes"),
            SubTask(title = "Congratulate newlyweds")
        )
        ReminderCategory.ANNIVERSARY -> listOf(
            SubTask(title = "Book special dinner reservation"),
            SubTask(title = "Get anniversary gift & flowers"),
            SubTask(title = "Write anniversary card")
        )
        else -> emptyList()
    }

    // Form State
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var description by rememberSaveable { mutableStateOf(initialDescription) }
    var titleError by rememberSaveable { mutableStateOf(false) }

    // Category, Persona & Pre-reminder State
    var selectedCategory by rememberSaveable {
        mutableStateOf(initialCat)
    }
    var selectedPersona by rememberSaveable {
        mutableStateOf(initialPersona)
    }
    var preReminderMinutes by rememberSaveable {
        mutableStateOf(initialPreReminder)
    }

    // Subtasks / Checklist
    var subtasks by remember {
        mutableStateOf(initialSubtasks)
    }
    var newSubtaskInput by rememberSaveable { mutableStateOf("") }

    // Nag Mode
    var isNagMode by rememberSaveable {
        mutableStateOf(existingReminder?.isNagMode ?: false)
    }
    var nagIntervalMinutes by rememberSaveable {
        mutableStateOf(existingReminder?.nagIntervalMinutes ?: 2)
    }
    var nagRemainingCount by rememberSaveable {
        mutableStateOf(existingReminder?.nagRemainingCount ?: 3)
    }

    // Vibration Pattern
    var selectedVibrationPattern by rememberSaveable {
        mutableStateOf(existingReminder?.vibrationPattern ?: VibrationPattern.STANDARD)
    }

    // Custom Ringtone URI
    var customRingtoneUri by rememberSaveable {
        mutableStateOf(existingReminder?.customRingtoneUri)
    }

    // Voice Memo State
    val audioHelper = remember { AudioRecordingHelper(context) }
    var voiceMemoPath by rememberSaveable {
        mutableStateOf(existingReminder?.voiceMemoPath)
    }
    var isRecordingMemo by remember { mutableStateOf(false) }
    var isPlayingMemo by remember { mutableStateOf(false) }
    var recordingTargetFile by remember { mutableStateOf<File?>(null) }

    // Contact Details State
    var contactName by rememberSaveable { mutableStateOf(existingReminder?.contactName) }
    var contactPhoneNumber by rememberSaveable { mutableStateOf(existingReminder?.contactPhoneNumber) }

    // Contact Picker Launcher (Default System Contacts App)
    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val contactUri: Uri? = result.data?.data
            if (contactUri != null) {
                ContactActionHelper.extractContactFromUri(context, contactUri)?.let { (name, phone) ->
                    contactName = name
                    contactPhoneNumber = phone
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            audioHelper.cleanup()
        }
    }

    // Speech Dictation Launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val results = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spoken = results?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            if (title.isBlank()) {
                title = spoken
            } else {
                description = if (description.isBlank()) spoken else "$description $spoken"
            }
        }
    }

    // Ringtone Picker Launcher
    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val uri: Uri? = result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            customRingtoneUri = uri?.toString()
        }
    }

    // Microphone Permission Launcher for Recording
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = audioHelper.generateVoiceNoteFile()
            recordingTargetFile = file
            if (audioHelper.startRecording(file)) {
                isRecordingMemo = true
            }
        }
    }

    // Date & Time State
    val initialCal = remember {
        Calendar.getInstance().apply {
            if (existingReminder != null) {
                timeInMillis = existingReminder.scheduledTimeEpochMillis
            } else {
                add(Calendar.HOUR_OF_DAY, 1)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
    }
    var scheduledCalendar by remember { mutableStateOf(initialCal) }

    // Recurrence State
    var repeatInterval by rememberSaveable {
        mutableStateOf(initialRepeat)
    }
    var customDays by remember {
        mutableStateOf(existingReminder?.customDaysOfWeek?.toSet() ?: emptySet())
    }

    // Voice & Alert State
    var isVoiceEnabled by rememberSaveable {
        mutableStateOf(existingReminder?.isVoiceAnnouncementEnabled ?: true)
    }
    var alertSound by rememberSaveable {
        mutableStateOf(existingReminder?.alertSound ?: "Default")
    }
    var isVibrationEnabled by rememberSaveable {
        mutableStateOf(existingReminder?.isVibrationEnabled ?: true)
    }
    var snoozeDuration by rememberSaveable {
        mutableStateOf(existingReminder?.snoozeDurationMinutes ?: 5)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.smallTopAppBarColors(
                    containerColor = NothingBlack,
                    titleContentColor = NothingWhite,
                    navigationIconContentColor = NothingWhite
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(7.dp).background(NothingRed, CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEditing) "EDIT REMINDER" else "NEW VOICE REMINDER",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            letterSpacing = 1.5.sp,
                            color = NothingWhite
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = NothingWhite)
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
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NothingPillButton(
                        text = "CANCEL",
                        onClick = onCancel,
                        variant = NothingButtonVariant.OUTLINE,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )

                    NothingPillButton(
                        text = if (isEditing) "SAVE" else "CREATE",
                        onClick = {
                            if (title.trim().isBlank()) {
                                titleError = true
                            } else {
                                titleError = false
                                val reminderToSave = (existingReminder ?: Reminder(
                                    title = "",
                                    scheduledTimeEpochMillis = 0L
                                )).copy(
                                    title = title.trim(),
                                    description = description.trim(),
                                    scheduledTimeEpochMillis = scheduledCalendar.timeInMillis,
                                    repeatInterval = repeatInterval,
                                    customDaysOfWeek = if (repeatInterval == RepeatInterval.CUSTOM_DAYS) customDays.toList() else emptyList(),
                                    isVoiceAnnouncementEnabled = isVoiceEnabled,
                                    alertSound = alertSound,
                                    isVibrationEnabled = isVibrationEnabled,
                                    snoozeDurationMinutes = snoozeDuration,
                                    category = selectedCategory,
                                    callerPersona = selectedPersona,
                                    preReminderMinutes = preReminderMinutes,
                                    subtasks = subtasks,
                                    isNagMode = isNagMode,
                                    nagIntervalMinutes = nagIntervalMinutes,
                                    nagRemainingCount = nagRemainingCount,
                                    customRingtoneUri = customRingtoneUri,
                                    vibrationPattern = selectedVibrationPattern,
                                    voiceMemoPath = voiceMemoPath,
                                    contactName = contactName?.trim()?.takeIf { it.isNotBlank() },
                                    contactPhoneNumber = contactPhoneNumber?.trim()?.takeIf { it.isNotBlank() },
                                    status = if (existingReminder?.status == ReminderStatus.COMPLETED) ReminderStatus.SCHEDULED else (existingReminder?.status ?: ReminderStatus.SCHEDULED)
                                )
                                onSave(reminderToSave)
                            }
                        },
                        variant = NothingButtonVariant.PRIMARY,
                        enabled = title.trim().isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )
                }
            }
        },
        modifier = modifier.imePadding()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NothingBlack)
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {
            // Quick Event Templates Section
            Text(
                text = "// QUICK EVENT PRESETS",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = NothingRed
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "1-tap autofill recommended category, persona, yearly repeat & checklist:",
                style = MaterialTheme.typography.bodySmall,
                color = NothingTextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NothingSelectableChip(
                    selected = selectedCategory == ReminderCategory.BIRTHDAY,
                    onClick = {
                        if (title.isBlank() || title.startsWith("Birthday") || title.startsWith("Wedding") || title.startsWith("Anniversary") || title.startsWith("Party")) {
                            title = "Birthday Celebration"
                        }
                        if (description.isBlank() || description.contains("celebrat") || description.contains("wedding") || description.contains("anniversary") || description.contains("birthday")) {
                            description = "Wish them a happy birthday and celebrate their special day!"
                        }
                        selectedCategory = ReminderCategory.BIRTHDAY
                        selectedPersona = CallerPersona.CELEBRATION_HOST
                        repeatInterval = RepeatInterval.YEARLY
                        preReminderMinutes = 1440 // 1 day before
                        if (subtasks.isEmpty()) {
                            subtasks = listOf(
                                SubTask(title = "Buy birthday gift & card"),
                                SubTask(title = "Order cake or celebratory flowers"),
                                SubTask(title = "Call / send birthday wishes")
                            )
                        }
                    },
                    label = "BIRTHDAY",
                    modifier = Modifier.weight(1f)
                )

                NothingSelectableChip(
                    selected = selectedCategory == ReminderCategory.WEDDING,
                    onClick = {
                        if (title.isBlank() || title.startsWith("Birthday") || title.startsWith("Wedding") || title.startsWith("Anniversary") || title.startsWith("Party")) {
                            title = "Wedding Ceremony"
                        }
                        if (description.isBlank() || description.contains("celebrat") || description.contains("wedding") || description.contains("anniversary") || description.contains("birthday")) {
                            description = "Wedding ceremony & reception celebration today. Remember gift and formal dress."
                        }
                        selectedCategory = ReminderCategory.WEDDING
                        selectedPersona = CallerPersona.EVENT_PLANNER
                        repeatInterval = RepeatInterval.NONE
                        preReminderMinutes = 2880 // 2 days before
                        if (subtasks.isEmpty()) {
                            subtasks = listOf(
                                SubTask(title = "Confirm RSVP & venue location"),
                                SubTask(title = "Prepare wedding gift / envelope"),
                                SubTask(title = "Pick up formal attire & shoes"),
                                SubTask(title = "Congratulate newlyweds")
                            )
                        }
                    },
                    label = "WEDDING",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NothingSelectableChip(
                    selected = selectedCategory == ReminderCategory.ANNIVERSARY,
                    onClick = {
                        if (title.isBlank() || title.startsWith("Birthday") || title.startsWith("Wedding") || title.startsWith("Anniversary") || title.startsWith("Party")) {
                            title = "Wedding Anniversary"
                        }
                        if (description.isBlank() || description.contains("celebrat") || description.contains("wedding") || description.contains("anniversary") || description.contains("birthday")) {
                            description = "Happy wedding anniversary! Celebrate love and togetherness."
                        }
                        selectedCategory = ReminderCategory.ANNIVERSARY
                        selectedPersona = CallerPersona.CELEBRATION_HOST
                        repeatInterval = RepeatInterval.YEARLY
                        preReminderMinutes = 1440 // 1 day before
                        if (subtasks.isEmpty()) {
                            subtasks = listOf(
                                SubTask(title = "Book special dinner reservation"),
                                SubTask(title = "Get anniversary gift & flowers"),
                                SubTask(title = "Write anniversary card")
                            )
                        }
                    },
                    label = "ANNIVERSARY",
                    modifier = Modifier.weight(1f)
                )

                NothingSelectableChip(
                    selected = selectedCategory == ReminderCategory.CELEBRATION,
                    onClick = {
                        if (title.isBlank() || title.startsWith("Birthday") || title.startsWith("Wedding") || title.startsWith("Anniversary") || title.startsWith("Party")) {
                            title = "Party Celebration"
                        }
                        if (description.isBlank() || description.contains("celebrat") || description.contains("wedding") || description.contains("birthday")) {
                            description = "Party gathering and celebration."
                        }
                        selectedCategory = ReminderCategory.CELEBRATION
                        selectedPersona = CallerPersona.CELEBRATION_HOST
                        repeatInterval = RepeatInterval.NONE
                        preReminderMinutes = 60 // 1 hour before
                        if (subtasks.isEmpty()) {
                            subtasks = listOf(
                                SubTask(title = "Confirm event address & time"),
                                SubTask(title = "Bring gift or party snacks")
                            )
                        }
                    },
                    label = "CELEBRATION",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 1: Title Input with Voice Dictation
            Text(
                text = "// 01 TITLE & DETAILS",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = NothingRed
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (titleError && it.isNotBlank()) titleError = false
                },
                label = { Text("Reminder Title *", fontFamily = FontFamily.Monospace, fontSize = 12.sp) },
                placeholder = { Text("e.g. Call Dr. Miller for lab results", color = NothingTextMuted) },
                trailingIcon = {
                    IconButton(onClick = {
                        val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak reminder title or notes...")
                        }
                        try {
                            speechLauncher.launch(speechIntent)
                        } catch (_: Exception) {}
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_mic),
                            contentDescription = "Voice Dictation",
                            tint = NothingWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                isError = titleError,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                shape = PillShape,
                modifier = Modifier.fillMaxWidth()
            )

            if (titleError) {
                Text(
                    text = "Title is required",
                    color = NothingRed,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Description Input
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Voice Details & Notes (Spoken Aloud)", fontFamily = FontFamily.Monospace, fontSize = 12.sp) },
                placeholder = { Text("Full notes will be read aloud when you answer the phone call.", color = NothingTextMuted) },
                maxLines = 5,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: Subtasks / Checklist
            Text(
                text = "// 02 CHECKLIST (${subtasks.count { it.isCompleted }}/${subtasks.size})",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = NothingRed
            )
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                shape = NothingCardShape,
                colors = CardDefaults.cardColors(containerColor = NothingCardBackground),
                border = BorderStroke(1.dp, NothingBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    subtasks.forEachIndexed { index, subtask ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    subtasks = subtasks.toMutableList().also {
                                        it[index] = subtask.copy(isCompleted = !subtask.isCompleted)
                                    }
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = if (subtask.isCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (subtask.isCompleted) AccentMint else NothingBorderBright
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = subtask.title,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 14.sp,
                                textDecoration = if (subtask.isCompleted) TextDecoration.LineThrough else null,
                                color = if (subtask.isCompleted) NothingTextMuted else NothingWhite,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    subtasks = subtasks.filterIndexed { i, _ -> i != index }
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Remove", tint = NothingRed, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newSubtaskInput,
                            onValueChange = { newSubtaskInput = it },
                            placeholder = { Text("Add checklist item...", color = NothingTextMuted) },
                            singleLine = true,
                            shape = PillShape,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (newSubtaskInput.isNotBlank()) {
                                    subtasks = subtasks + SubTask(title = newSubtaskInput.trim())
                                    newSubtaskInput = ""
                                }
                            },
                            enabled = newSubtaskInput.isNotBlank(),
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    if (newSubtaskInput.isNotBlank()) NothingWhite else NothingDarkSurface,
                                    CircleShape
                                )
                                .border(
                                    BorderStroke(1.dp, if (newSubtaskInput.isNotBlank()) NothingWhite else NothingBorderBright),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Checklist Item",
                                tint = if (newSubtaskInput.isNotBlank()) NothingBlack else NothingTextMuted
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 3: Voice Memo Recording
            Text(
                text = "// 03 AUDIO MEMO",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = NothingRed
            )
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                shape = NothingCardShape,
                colors = CardDefaults.cardColors(containerColor = NothingCardBackground),
                border = BorderStroke(1.dp, NothingBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Attach personal audio recorded with microphone, played during reminder call",
                        style = MaterialTheme.typography.bodySmall,
                        color = NothingTextSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!voiceMemoPath.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NothingDarkSurface, RoundedCornerShape(14.dp))
                                .border(BorderStroke(1.dp, NothingBorder), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Box(modifier = Modifier.size(6.dp).background(NothingRed, CircleShape))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "AUDIO MEMO ATTACHED",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NothingWhite,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    if (isPlayingMemo) {
                                        audioHelper.stopPlayback()
                                        isPlayingMemo = false
                                    } else {
                                        isPlayingMemo = true
                                        audioHelper.startPlayback(voiceMemoPath!!) {
                                            isPlayingMemo = false
                                        }
                                    }
                                },
                                shape = PillShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPlayingMemo) NothingRed else NothingWhite,
                                    contentColor = if (isPlayingMemo) NothingWhite else NothingBlack
                                ),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = if (isPlayingMemo) "STOP" else "PLAY",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(onClick = {
                                audioHelper.stopPlayback()
                                isPlayingMemo = false
                                voiceMemoPath = null
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = NothingRed)
                            }
                        }
                    } else if (isRecordingMemo) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NothingRed.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                                .border(BorderStroke(1.dp, NothingRed.copy(alpha = 0.5f)), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(NothingRed, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "● RECORDING AUDIO NOTE...",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NothingRed,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    audioHelper.stopRecording()
                                    isRecordingMemo = false
                                    voiceMemoPath = recordingTargetFile?.absolutePath
                                },
                                shape = PillShape,
                                colors = ButtonDefaults.buttonColors(containerColor = NothingRed, contentColor = NothingWhite),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("STOP", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                    val file = audioHelper.generateVoiceNoteFile()
                                    recordingTargetFile = file
                                    if (audioHelper.startRecording(file)) {
                                        isRecordingMemo = true
                                    }
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            shape = PillShape,
                            border = BorderStroke(1.dp, NothingBorderBright),
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_mic),
                                    contentDescription = null,
                                    tint = NothingRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "RECORD AUDIO NOTE",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = NothingWhite
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 04: Attached Contact (Call & WhatsApp)
            Text(
                text = "// 04 ATTACHED CONTACT (CALL & WHATSAPP)",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = NothingRed
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Attach a person to enable swipe-to-call and swipe-to-WhatsApp when the reminder rings:",
                style = MaterialTheme.typography.bodySmall,
                color = NothingTextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                shape = NothingCardShape,
                colors = CardDefaults.cardColors(containerColor = NothingCardBackground),
                border = BorderStroke(1.dp, if (!contactPhoneNumber.isNullOrBlank()) NothingRed.copy(alpha = 0.5f) else NothingBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Button to pick contact from system contacts app
                    Button(
                        onClick = {
                            contactPickerLauncher.launch(ContactActionHelper.createContactPickerIntent())
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = PillShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NothingWhite.copy(alpha = 0.12f),
                            contentColor = NothingWhite
                        ),
                        border = BorderStroke(1.dp, NothingBorderBright)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = NothingWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CHOOSE FROM CONTACTS APP",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Contact Name Field
                    OutlinedTextField(
                        value = contactName ?: "",
                        onValueChange = { contactName = it },
                        label = { Text("Contact Name (Optional)", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                        placeholder = { Text("e.g. Mom, Alex, Dr. Miller", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = NothingTextMuted) },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = NothingTextSecondary, modifier = Modifier.size(16.dp))
                        },
                        trailingIcon = if (!contactName.isNullOrEmpty()) {
                            {
                                IconButton(onClick = { contactName = null }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear Name", tint = NothingTextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        } else null,
                        shape = PillShape,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Contact Phone Number Field
                    OutlinedTextField(
                        value = contactPhoneNumber ?: "",
                        onValueChange = { contactPhoneNumber = it },
                        label = { Text("Phone Number", fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                        placeholder = { Text("+1 555-0199 or 9876543210", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = NothingTextMuted) },
                        leadingIcon = {
                            Icon(Icons.Default.Call, contentDescription = null, tint = NothingTextSecondary, modifier = Modifier.size(16.dp))
                        },
                        trailingIcon = if (!contactPhoneNumber.isNullOrEmpty()) {
                            {
                                IconButton(onClick = { contactPhoneNumber = null }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear Number", tint = NothingTextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        } else null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        shape = PillShape,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // If contact number is present, show quick test buttons and clear all
                    val phoneToTest = contactPhoneNumber
                    if (!phoneToTest.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Test Call
                            OutlinedButton(
                                onClick = {
                                    ContactActionHelper.callContact(context, phoneToTest)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp),
                                shape = PillShape,
                                border = BorderStroke(1.dp, Color(0xFF22C55E).copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color(0xFF22C55E)
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "TEST CALL",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Test WhatsApp
                            OutlinedButton(
                                onClick = {
                                    ContactActionHelper.openWhatsApp(context, phoneToTest)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp),
                                shape = PillShape,
                                border = BorderStroke(1.dp, Color(0xFF25D366).copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color(0xFF25D366)
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "WHATSAPP",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Clear Contact
                            IconButton(
                                onClick = {
                                    contactName = null
                                    contactPhoneNumber = null
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Remove Contact",
                                    tint = NothingRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "💡 Swipe left to open WhatsApp, swipe right to call directly during reminder screen.",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = NothingTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 5: Category & Identity
            Text(
                text = "// 05 CATEGORY & IDENTITY",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = NothingRed
            )
            Spacer(modifier = Modifier.height(10.dp))

            val categoryChunks = ReminderCategory.values().toList().chunked(2)
            categoryChunks.forEachIndexed { index, chunk ->
                if (index > 0) Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chunk.forEach { cat ->
                        NothingSelectableChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = cat.displayName.uppercase(),
                            hasRedDot = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (chunk.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "// CALLER PERSONA",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = NothingTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            val personaChunks = CallerPersona.values().toList().chunked(2)
            personaChunks.forEachIndexed { index, chunk ->
                if (index > 0) Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chunk.forEach { persona ->
                        NothingSelectableChip(
                            selected = selectedPersona == persona,
                            onClick = { selectedPersona = persona },
                            label = persona.displayName.uppercase(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (chunk.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 5: Date & Time Picker
            Text(
                text = "// 06 SCHEDULE & RECURRENCE",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = NothingRed
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Date Selector Card
                val formattedDate = SimpleDateFormat("EEE, MMM d // yyyy", Locale.getDefault())
                    .format(scheduledCalendar.time)

                Card(
                    shape = NothingCardShape,
                    colors = CardDefaults.cardColors(containerColor = NothingCardBackground),
                    border = BorderStroke(1.dp, NothingBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    val newCal = Calendar.getInstance().apply {
                                        timeInMillis = scheduledCalendar.timeInMillis
                                        set(Calendar.YEAR, year)
                                        set(Calendar.MONTH, month)
                                        set(Calendar.DAY_OF_MONTH, dayOfMonth)
                                    }
                                    scheduledCalendar = newCal
                                },
                                scheduledCalendar.get(Calendar.YEAR),
                                scheduledCalendar.get(Calendar.MONTH),
                                scheduledCalendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "// DATE",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NothingTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formattedDate.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = NothingWhite
                        )
                    }
                }

                // Time Selector Card
                val formattedTime = SimpleDateFormat("h:mm a", Locale.getDefault())
                    .format(scheduledCalendar.time)

                Card(
                    shape = NothingCardShape,
                    colors = CardDefaults.cardColors(containerColor = NothingCardBackground),
                    border = BorderStroke(1.dp, NothingBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            TimePickerDialog(
                                context,
                                { _, hourOfDay, minute ->
                                    val newCal = Calendar.getInstance().apply {
                                        timeInMillis = scheduledCalendar.timeInMillis
                                        set(Calendar.HOUR_OF_DAY, hourOfDay)
                                        set(Calendar.MINUTE, minute)
                                        set(Calendar.SECOND, 0)
                                    }
                                    scheduledCalendar = newCal
                                },
                                scheduledCalendar.get(Calendar.HOUR_OF_DAY),
                                scheduledCalendar.get(Calendar.MINUTE),
                                false
                            ).show()
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "// TIME",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NothingTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formattedTime.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = NothingWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Recurrence Frequency Chips
            val repeatRow1 = listOf(
                RepeatInterval.NONE to "ONCE",
                RepeatInterval.DAILY to "DAILY",
                RepeatInterval.WEEKDAYS to "WEEKDAYS"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeatRow1.forEach { (interval, label) ->
                    NothingSelectableChip(
                        selected = repeatInterval == interval,
                        onClick = { repeatInterval = interval },
                        label = label,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val repeatRow2 = listOf(
                RepeatInterval.WEEKLY to "WEEKLY",
                RepeatInterval.YEARLY to "YEARLY (ANNUAL)",
                RepeatInterval.CUSTOM_DAYS to "CUSTOM"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeatRow2.forEach { (interval, label) ->
                    NothingSelectableChip(
                        selected = repeatInterval == interval,
                        onClick = { repeatInterval = interval },
                        label = label,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Custom Days of Week Selector
            if (repeatInterval == RepeatInterval.CUSTOM_DAYS) {
                Spacer(modifier = Modifier.height(10.dp))
                val daysMap = listOf(
                    Calendar.MONDAY to "M",
                    Calendar.TUESDAY to "T",
                    Calendar.WEDNESDAY to "W",
                    Calendar.THURSDAY to "T",
                    Calendar.FRIDAY to "F",
                    Calendar.SATURDAY to "S",
                    Calendar.SUNDAY to "S"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    daysMap.forEach { (calDay, shortName) ->
                        val isSelected = customDays.contains(calDay)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = if (isSelected) NothingWhite else NothingDarkSurface,
                                    shape = CircleShape
                                )
                                .border(BorderStroke(1.dp, NothingBorder), CircleShape)
                                .clickable {
                                    customDays = if (isSelected) customDays - calDay else customDays + calDay
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = shortName,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) NothingBlack else NothingWhite
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Advance Notice (Pre-Reminder) for Birthdays & Weddings & Important Events
            Text(
                text = "// ADVANCE HEADS-UP (EARLY NOTICE)",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = NothingTextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Receive early alert before call (crucial for buying gifts, cakes & RSVP)",
                style = MaterialTheme.typography.bodySmall,
                color = NothingTextMuted
            )
            Spacer(modifier = Modifier.height(6.dp))

            val preNoticeRow1 = listOf(
                0 to "AT TIME",
                15 to "15M PRIOR",
                60 to "1 HR PRIOR"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                preNoticeRow1.forEach { (mins, label) ->
                    NothingSelectableChip(
                        selected = preReminderMinutes == mins,
                        onClick = { preReminderMinutes = mins },
                        label = label,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            val preNoticeRow2 = listOf(
                1440 to "1 DAY PRIOR",
                2880 to "2 DAYS PRIOR",
                10080 to "1 WK PRIOR"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                preNoticeRow2.forEach { (mins, label) ->
                    NothingSelectableChip(
                        selected = preReminderMinutes == mins,
                        onClick = { preReminderMinutes = mins },
                        label = label,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 6: Persistent Nag Mode
            Text(
                text = "// 07 NAG MODE & ESCALATION",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = NothingRed
            )
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                shape = NothingCardShape,
                colors = CardDefaults.cardColors(containerColor = NothingCardBackground),
                border = BorderStroke(1.dp, NothingBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PERSISTENT NAG MODE",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isNagMode) NothingRed else NothingWhite
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Re-rings aggressively every few minutes if call is missed or dismissed",
                                style = MaterialTheme.typography.bodySmall,
                                color = NothingTextSecondary
                            )
                        }
                        Switch(
                            checked = isNagMode,
                            onCheckedChange = { isNagMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NothingWhite,
                                checkedTrackColor = NothingRed,
                                uncheckedThumbColor = NothingTextMuted,
                                uncheckedTrackColor = NothingDarkSurface
                            )
                        )
                    }

                    AnimatedVisibility(visible = isNagMode) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = "// NAG INTERVAL",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = NothingTextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(1 to "1 MIN", 2 to "2 MINS", 5 to "5 MINS", 10 to "10 MINS").forEach { (mins, label) ->
                                    NothingSelectableChip(
                                        selected = nagIntervalMinutes == mins,
                                        onClick = { nagIntervalMinutes = mins },
                                        label = label,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "// MAX RE-RINGS",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = NothingTextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(3 to "3X", 5 to "5X", 10 to "10X").forEach { (count, label) ->
                                    NothingSelectableChip(
                                        selected = nagRemainingCount == count,
                                        onClick = { nagRemainingCount = count },
                                        label = label,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 7: Audio & Call Configuration
            Text(
                text = "// 08 AUDIO & HAPTICS",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = NothingRed
            )
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                shape = NothingCardShape,
                colors = CardDefaults.cardColors(containerColor = NothingCardBackground),
                border = BorderStroke(1.dp, NothingBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Voice Announcement Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "VOICE ANNOUNCEMENT",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = NothingWhite
                            )
                            Text(
                                text = "Read title and full details aloud with TTS upon answering",
                                style = MaterialTheme.typography.bodySmall,
                                color = NothingTextSecondary
                            )
                        }
                        Switch(
                            checked = isVoiceEnabled,
                            onCheckedChange = { isVoiceEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NothingWhite,
                                checkedTrackColor = NothingRed
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Vibration Waveform
                    Text(
                        text = "// HAPTIC VIBRATION WAVEFORM",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NothingTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VibrationPattern.values().take(3).forEach { pattern ->
                            NothingSelectableChip(
                                selected = selectedVibrationPattern == pattern,
                                onClick = { selectedVibrationPattern = pattern },
                                label = pattern.displayName.uppercase(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VibrationPattern.values().drop(3).forEach { pattern ->
                            NothingSelectableChip(
                                selected = selectedVibrationPattern == pattern,
                                onClick = { selectedVibrationPattern = pattern },
                                label = pattern.displayName.uppercase(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Ringtone Selection
                    Text(
                        text = "// RINGTONE SOUND",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NothingTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val ringtoneChunks = listOf("Default", "Gentle Chime", "Radar", "Classic Ring").chunked(2)
                    ringtoneChunks.forEachIndexed { index, chunk ->
                        if (index > 0) Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            chunk.forEach { sound ->
                                NothingSelectableChip(
                                    selected = customRingtoneUri == null && alertSound == sound,
                                    onClick = {
                                        alertSound = sound
                                        customRingtoneUri = null
                                    },
                                    label = sound.uppercase(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    NothingPillButton(
                        text = if (!customRingtoneUri.isNullOrBlank()) "CUSTOM AUDIO SELECTED" else "+ PICK CUSTOM RINGTONE...",
                        onClick = {
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            }
                            ringtonePickerLauncher.launch(intent)
                        },
                        variant = NothingButtonVariant.OUTLINE,
                        fontSize = 10.sp,
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Snooze Duration
                    Text(
                        text = "// SNOOZE DURATION",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NothingTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 15, 30).forEach { mins ->
                            NothingSelectableChip(
                                selected = snoozeDuration == mins,
                                onClick = { snoozeDuration = mins },
                                label = "${mins}M",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
