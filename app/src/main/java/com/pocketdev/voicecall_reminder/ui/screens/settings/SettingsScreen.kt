package com.pocketdev.voicecall_reminder.ui.screens.settings

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.voicecall_reminder.R
import com.pocketdev.voicecall_reminder.alarm.ReminderScheduler
import com.pocketdev.voicecall_reminder.data.model.AppSettings
import com.pocketdev.voicecall_reminder.ui.components.NdotText
import com.pocketdev.voicecall_reminder.ui.components.NothingBadge
import com.pocketdev.voicecall_reminder.ui.components.NothingButtonVariant
import com.pocketdev.voicecall_reminder.ui.components.NothingCard
import com.pocketdev.voicecall_reminder.ui.components.NothingPillButton
import com.pocketdev.voicecall_reminder.ui.components.NothingSectionHeader
import com.pocketdev.voicecall_reminder.ui.theme.AccentMint
import com.pocketdev.voicecall_reminder.ui.theme.NothingBlack
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorder
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorderBright
import com.pocketdev.voicecall_reminder.ui.theme.NothingCardShape
import com.pocketdev.voicecall_reminder.ui.theme.NothingDarkSurface
import com.pocketdev.voicecall_reminder.ui.theme.NothingRed
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextMuted
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextSecondary
import com.pocketdev.voicecall_reminder.ui.theme.NothingWhite
import com.pocketdev.voicecall_reminder.ui.theme.PillShape
import com.pocketdev.voicecall_reminder.widget.ReminderAppWidgetProvider
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateTheme: (String) -> Unit,
    onUpdateDynamicColor: (Boolean) -> Unit,
    onUpdateSpeechRate: (Float) -> Unit,
    onUpdatePitch: (Float) -> Unit,
    onUpdateLanguage: (String) -> Unit,
    onUpdateDefaultSnooze: (Int) -> Unit,
    onUpdateDefaultSound: (String) -> Unit,
    onUpdateDefaultVibration: (Boolean) -> Unit,
    onTestVoiceAnnouncement: () -> Unit,
    onExportJson: (suspend () -> String)? = null,
    onImportJson: (suspend (String) -> Int)? = null,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var showExportDialog by remember { mutableStateOf(false) }
    var exportedJsonText by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonInput by remember { mutableStateOf("") }
    var importResultMessage by remember { mutableStateOf<String?>(null) }

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                        android.content.pm.PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    val canScheduleExact = remember {
        ReminderScheduler.getInstance(context).canScheduleExactAlarms()
    }

    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = NothingWhite,
        checkedTrackColor = NothingRed,
        uncheckedThumbColor = NothingTextSecondary,
        uncheckedTrackColor = NothingDarkSurface,
        uncheckedBorderColor = NothingBorder
    )

    Scaffold(
        containerColor = NothingBlack,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.smallTopAppBarColors(
                    containerColor = NothingBlack,
                    titleContentColor = NothingWhite,
                    navigationIconContentColor = NothingWhite
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(NothingRed, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        NdotText(
                            text = "SETTINGS // PREFERENCES",
                            fontSize = 15.sp,
                            letterSpacing = 2.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = NothingWhite)
                    }
                }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NothingBlack)
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(bottom = 36.dp)
        ) {
            // 01. Appearance Section
            NothingSectionHeader(title = "01 APPEARANCE & THEME")

            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                NothingCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "COLOR THEME",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp,
                            color = NothingWhite
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("system" to "SYSTEM", "light" to "LIGHT", "dark" to "DARK").forEach { (key, label) ->
                                val isSelected = settings.darkThemePreference == key
                                NothingSettingChip(
                                    label = label,
                                    isSelected = isSelected,
                                    onClick = { onUpdateTheme(key) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(NothingBorder)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "DYNAMIC WALLPAPER COLOR",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = NothingWhite
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Subtle tinting based on system wallpaper",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = NothingTextSecondary
                                    )
                                }
                                Switch(
                                    checked = settings.dynamicColorEnabled,
                                    onCheckedChange = onUpdateDynamicColor,
                                    colors = switchColors
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 02. Voice Announcement Section
            NothingSectionHeader(title = "02 VOICE ENGINE")

            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                NothingCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "TTS LANGUAGE",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp,
                            color = NothingWhite
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "default" to "DEFAULT",
                                "en-US" to "EN (US)",
                                "en-GB" to "EN (UK)"
                            ).forEach { (tag, label) ->
                                val isSelected = settings.ttsLanguageTag == tag
                                NothingSettingChip(
                                    label = label,
                                    isSelected = isSelected,
                                    onClick = { onUpdateLanguage(tag) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Speech Rate Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SPEECH RATE",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = NothingWhite
                            )
                            Text(
                                text = String.format("%.1fX", settings.ttsSpeechRate),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = NothingRed
                            )
                        }
                        Slider(
                            value = settings.ttsSpeechRate,
                            onValueChange = onUpdateSpeechRate,
                            valueRange = 0.5f..2.0f,
                            steps = 5,
                            colors = SliderDefaults.colors(
                                thumbColor = NothingWhite,
                                activeTrackColor = NothingWhite,
                                inactiveTrackColor = NothingBorder
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Voice Pitch Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "VOICE PITCH",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = NothingWhite
                            )
                            Text(
                                text = String.format("%.1fX", settings.ttsPitch),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = NothingRed
                            )
                        }
                        Slider(
                            value = settings.ttsPitch,
                            onValueChange = onUpdatePitch,
                            valueRange = 0.5f..2.0f,
                            steps = 5,
                            colors = SliderDefaults.colors(
                                thumbColor = NothingWhite,
                                activeTrackColor = NothingWhite,
                                inactiveTrackColor = NothingBorder
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Test Voice Announcement
                        NothingPillButton(
                            text = "TEST VOICE ANNOUNCEMENT",
                            onClick = onTestVoiceAnnouncement,
                            variant = NothingButtonVariant.OUTLINE,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 03. Reminder Defaults Section
            NothingSectionHeader(title = "03 REMINDER DEFAULTS")

            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                NothingCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "DEFAULT SNOOZE DURATION",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp,
                            color = NothingWhite
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(5, 10, 15, 30).forEach { mins ->
                                val isSelected = settings.defaultSnoozeMinutes == mins
                                NothingSettingChip(
                                    label = "${mins}M",
                                    isSelected = isSelected,
                                    onClick = { onUpdateDefaultSnooze(mins) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "DEFAULT ALERT SOUND",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp,
                            color = NothingWhite
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Default" to "DEFAULT", "Gentle Chime" to "GENTLE CHIME", "Radar" to "RADAR", "Classic Ring" to "CLASSIC RING").chunked(2).forEach { rowPair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowPair.forEach { (rawVal, label) ->
                                        val isSelected = settings.defaultSound == rawVal
                                        NothingSettingChip(
                                            label = label,
                                            isSelected = isSelected,
                                            onClick = { onUpdateDefaultSound(rawVal) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(NothingBorder)
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "VIBRATION BY DEFAULT",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = NothingWhite
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Enable haptic feedback on calls",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = NothingTextSecondary
                                )
                            }
                            Switch(
                                checked = settings.defaultVibration,
                                onCheckedChange = onUpdateDefaultVibration,
                                colors = switchColors
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 04. System Diagnostics
            NothingSectionHeader(title = "04 SYSTEM DIAGNOSTICS")

            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                NothingCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        PermissionStatusRow(
                            title = "NOTIFICATIONS",
                            description = "Required to show heads-up call alerts",
                            isGranted = hasNotificationPermission,
                            onFix = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(NothingBorder)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        PermissionStatusRow(
                            title = "EXACT ALARMS",
                            description = "Allows exact-minute scheduling during Doze",
                            isGranted = canScheduleExact,
                            onFix = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    try {
                                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                        val intent = Intent(Settings.ACTION_SETTINGS)
                                        context.startActivity(intent)
                                    }
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(NothingBorder)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(NothingDarkSurface, CircleShape)
                                    .border(BorderStroke(1.dp, NothingBorder), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = AccentMint, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "FULL-SCREEN INTENT FALLBACK",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NothingWhite
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Auto fallback to high-priority heads-up notification with action pills when locked or in DND.",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = NothingTextSecondary,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 05. Home Screen Widget
            NothingSectionHeader(title = "05 HOME SCREEN WIDGET")

            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                NothingCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(NothingDarkSurface, PillShape)
                                    .border(BorderStroke(1.dp, NothingBorder), PillShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📱", fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "INTERACTIVE WIDGET",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = NothingWhite
                                )
                                Text(
                                    text = "Calendar timeline & 1-tap scheduling",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = NothingTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Access your schedule right from your home launcher. Flip between upcoming alarms and a calendar view where you can tap any date to inspect details or quickly create a reminder.",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = NothingTextSecondary,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        NothingPillButton(
                            text = "+ ADD WIDGET TO HOME SCREEN",
                            onClick = { ReminderAppWidgetProvider.requestPinWidget(context) },
                            variant = NothingButtonVariant.PRIMARY,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 06. Data Backup & Restore
            NothingSectionHeader(title = "06 DATA BACKUP & RESTORE")

            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                NothingCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "OFFLINE JSON BACKUP",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = NothingWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Export reminders to JSON format or restore reminders from a previous backup without any cloud account.",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = NothingTextSecondary,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NothingPillButton(
                                text = "EXPORT JSON",
                                onClick = {
                                    if (onExportJson != null) {
                                        coroutineScope.launch {
                                            exportedJsonText = onExportJson()
                                            showExportDialog = true
                                        }
                                    }
                                },
                                variant = NothingButtonVariant.OUTLINE,
                                modifier = Modifier.weight(1f)
                            )

                            NothingPillButton(
                                text = "IMPORT JSON",
                                onClick = {
                                    importJsonInput = ""
                                    importResultMessage = null
                                    showImportDialog = true
                                },
                                variant = NothingButtonVariant.PRIMARY,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 07. About Section
            NothingSectionHeader(title = "07 ABOUT")

            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                NothingCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Nomatic Remind Logo",
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(BorderStroke(1.dp, NothingBorder), RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            NdotText(
                                text = "NOMATIC REMIND",
                                fontSize = 13.sp,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "BUILD 1.0.0 // NOTHING OS EDITION",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NothingRed
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Jetpack Compose, Room/SQLite persistence, AlarmManager, and on-device Android TextToSpeech. 100% offline privacy and reliable voice notifications.",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = NothingTextSecondary,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Export Dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = NothingDarkSurface,
            shape = NothingCardShape,
            title = {
                NdotText("EXPORTED JSON BACKUP", fontSize = 14.sp)
            },
            text = {
                Column {
                    Text(
                        text = "Copy this JSON payload to backup or transfer:",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = NothingTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(NothingBlack, RoundedCornerShape(8.dp))
                            .border(BorderStroke(1.dp, NothingBorder), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = exportedJsonText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = NothingWhite
                        )
                    }
                }
            },
            confirmButton = {
                NothingPillButton(
                    text = "COPY TO CLIPBOARD",
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Nomatic Remind Reminders", exportedJsonText)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied JSON to clipboard!", Toast.LENGTH_SHORT).show()
                        showExportDialog = false
                    },
                    variant = NothingButtonVariant.PRIMARY,
                    fontSize = 11.sp
                )
            },
            dismissButton = {
                NothingPillButton(
                    text = "CLOSE",
                    onClick = { showExportDialog = false },
                    variant = NothingButtonVariant.OUTLINE,
                    fontSize = 11.sp
                )
            }
        )
    }

    // Import Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = NothingDarkSurface,
            shape = NothingCardShape,
            title = {
                NdotText("IMPORT FROM JSON", fontSize = 14.sp)
            },
            text = {
                Column {
                    Text(
                        text = "Paste your exported reminders JSON below:",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = NothingTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = importJsonInput,
                        onValueChange = { importJsonInput = it },
                        placeholder = {
                            Text(
                                "[{\"title\":\"...\"}]",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = NothingTextMuted
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    )
                    importResultMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = msg,
                            fontFamily = FontFamily.Monospace,
                            color = NothingRed,
                            fontSize = 11.sp
                        )
                    }
                }
            },
            confirmButton = {
                NothingPillButton(
                    text = "IMPORT NOW",
                    onClick = {
                        if (importJsonInput.isNotBlank() && onImportJson != null) {
                            coroutineScope.launch {
                                try {
                                    val count = onImportJson(importJsonInput.trim())
                                    importResultMessage = "Imported $count reminders!"
                                    Toast.makeText(context, "Imported $count reminders successfully!", Toast.LENGTH_SHORT).show()
                                    showImportDialog = false
                                } catch (e: Exception) {
                                    importResultMessage = "Failed to parse JSON: ${e.message}"
                                }
                            }
                        }
                    },
                    variant = NothingButtonVariant.PRIMARY,
                    enabled = importJsonInput.isNotBlank(),
                    fontSize = 11.sp
                )
            },
            dismissButton = {
                NothingPillButton(
                    text = "CANCEL",
                    onClick = { showImportDialog = false },
                    variant = NothingButtonVariant.OUTLINE,
                    fontSize = 11.sp
                )
            }
        )
    }
}

@Composable
private fun NothingSettingChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = PillShape,
        color = if (isSelected) NothingWhite else NothingDarkSurface,
        border = BorderStroke(1.dp, if (isSelected) NothingWhite else NothingBorder),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = if (isSelected) NothingBlack else NothingTextSecondary
            )
        }
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    description: String,
    isGranted: Boolean,
    onFix: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NothingWhite
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = NothingTextSecondary
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (isGranted) {
            NothingBadge(
                text = "GRANTED",
                dotColor = AccentMint,
                textColor = AccentMint,
                borderColor = AccentMint.copy(alpha = 0.3f)
            )
        } else {
            NothingPillButton(
                text = "GRANT",
                onClick = onFix,
                variant = NothingButtonVariant.RED,
                modifier = Modifier.height(34.dp),
                fontSize = 10.sp
            )
        }
    }
}

