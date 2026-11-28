package com.pocketdev.voicecall_reminder.ui.screens.onboarding

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.voicecall_reminder.R
import com.pocketdev.voicecall_reminder.alarm.ReminderScheduler
import com.pocketdev.voicecall_reminder.ui.components.NdotText
import com.pocketdev.voicecall_reminder.ui.components.NothingBadge
import com.pocketdev.voicecall_reminder.ui.components.NothingButtonVariant
import com.pocketdev.voicecall_reminder.ui.components.NothingCard
import com.pocketdev.voicecall_reminder.ui.components.NothingPillButton
import com.pocketdev.voicecall_reminder.ui.components.NothingSectionHeader
import com.pocketdev.voicecall_reminder.ui.theme.AccentMint
import com.pocketdev.voicecall_reminder.ui.theme.NothingBlack
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorder
import com.pocketdev.voicecall_reminder.ui.theme.NothingDarkSurface
import com.pocketdev.voicecall_reminder.ui.theme.NothingRed
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextMuted
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextSecondary
import com.pocketdev.voicecall_reminder.ui.theme.NothingWhite
import com.pocketdev.voicecall_reminder.ui.theme.PillShape

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    onTestVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NothingBlack)
            .padding(horizontal = 24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(44.dp))

        // Hero Icon (Nomatic Remind Logo with Nothing 1dp border)
        Box(
            modifier = Modifier
                .size(92.dp)
                .background(NothingDarkSurface, RoundedCornerShape(24.dp))
                .border(BorderStroke(1.dp, NothingBorder), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "Nomatic Remind Logo",
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Title with Nothing Red Dot Accent
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(NothingRed, CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            NdotText(
                text = "NOMATIC (REMIND)",
                fontSize = 20.sp,
                letterSpacing = 3.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "INCOMING-CALL REMINDER SYSTEM WITH ON-DEVICE SYNTHESIZED SPEECH",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NothingTextSecondary,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Feature 1: Voice Announcement Engine
        NothingSectionHeader(
            title = "01 VOICE ENGINE",
            modifier = Modifier.padding(horizontal = 0.dp, vertical = 0.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        NothingCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "ON-DEVICE SPEECH SYNTHESIS",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = NothingWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Powered entirely by on-device Android TextToSpeech. Zero internet connection, zero subscription, and 100% offline privacy.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = NothingTextSecondary,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                NothingPillButton(
                    text = "HEAR VOICE ANNOUNCEMENT",
                    onClick = onTestVoice,
                    variant = NothingButtonVariant.OUTLINE,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Feature 2: Permissions Configuration
        NothingSectionHeader(
            title = "02 SYSTEM PERMISSIONS",
            modifier = Modifier.padding(horizontal = 0.dp, vertical = 0.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Notification Permission Card
        NothingPermissionItemCard(
            title = "NOTIFICATIONS",
            description = "Allows high-priority alerts and heads-up reminder notifications.",
            icon = Icons.Default.Notifications,
            isGranted = hasNotificationPermission,
            onAction = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Exact Alarms Card
        NothingPermissionItemCard(
            title = "EXACT ALARMS",
            description = "Guarantees reminders ring precisely on time down to the exact minute.",
            icon = Icons.Default.DateRange,
            isGranted = canScheduleExact,
            onAction = {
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

        Spacer(modifier = Modifier.height(32.dp))

        // Continue Button
        NothingPillButton(
            text = "GET STARTED",
            onClick = onComplete,
            variant = NothingButtonVariant.PRIMARY,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onComplete) {
            Text(
                text = "CONTINUE WITHOUT OPTIONAL PERMISSIONS",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                color = NothingTextMuted
            )
        }

        Spacer(modifier = Modifier.height(36.dp))
    }
}

@Composable
private fun NothingPermissionItemCard(
    title: String,
    description: String,
    icon: ImageVector,
    isGranted: Boolean,
    onAction: () -> Unit
) {
    NothingCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(NothingDarkSurface, CircleShape)
                        .border(
                            BorderStroke(
                                1.dp,
                                if (isGranted) AccentMint.copy(alpha = 0.4f) else NothingBorder
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isGranted) Icons.Default.Check else icon,
                        contentDescription = null,
                        tint = if (isGranted) AccentMint else NothingWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NothingWhite
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = NothingTextSecondary,
                        lineHeight = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            if (isGranted) {
                NothingBadge(
                    text = "ACTIVE",
                    dotColor = AccentMint,
                    textColor = AccentMint,
                    borderColor = AccentMint.copy(alpha = 0.4f)
                )
            } else {
                NothingPillButton(
                    text = "GRANT",
                    onClick = onAction,
                    variant = NothingButtonVariant.RED,
                    modifier = Modifier.height(34.dp),
                    fontSize = 10.sp
                )
            }
        }
    }
}

