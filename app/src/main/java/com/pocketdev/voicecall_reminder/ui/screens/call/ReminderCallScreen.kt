package com.pocketdev.voicecall_reminder.ui.screens.call

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.voicecall_reminder.data.model.CallerPersona
import com.pocketdev.voicecall_reminder.data.model.ReminderCategory
import com.pocketdev.voicecall_reminder.data.model.SubTask
import com.pocketdev.voicecall_reminder.tts.SpeechState
import com.pocketdev.voicecall_reminder.ui.components.WaveformVisualizer
import com.pocketdev.voicecall_reminder.ui.theme.AccentMint
import com.pocketdev.voicecall_reminder.ui.theme.CallScreenBackground
import com.pocketdev.voicecall_reminder.ui.theme.NothingBlack
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorder
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorderBright
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorderSubtle
import com.pocketdev.voicecall_reminder.ui.theme.NothingCardBackground
import com.pocketdev.voicecall_reminder.ui.theme.NothingCardShape
import com.pocketdev.voicecall_reminder.ui.theme.NothingChipShape
import com.pocketdev.voicecall_reminder.ui.theme.NothingDarkSurface
import com.pocketdev.voicecall_reminder.ui.theme.NothingRed
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextMuted
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextSecondary
import com.pocketdev.voicecall_reminder.ui.theme.NothingWhite
import com.pocketdev.voicecall_reminder.ui.theme.PillShape
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun ReminderCallScreen(
    title: String,
    description: String,
    isAnswered: Boolean,
    speechState: SpeechState,
    currentSpeechPhrase: String,
    category: String = "GENERAL",
    callerPersona: String = "ASSISTANT",
    subtasks: List<SubTask> = emptyList(),
    onToggleSubtask: ((String) -> Unit)? = null,
    isVoiceListening: Boolean = false,
    voiceStatusText: String = "",
    hasVoiceMemo: Boolean = false,
    contactName: String? = null,
    contactPhoneNumber: String? = null,
    onAnswer: () -> Unit,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit,
    onCallContact: (() -> Unit)? = null,
    onOpenWhatsApp: (() -> Unit)? = null,
    onReplaySpeech: () -> Unit,
    onPauseSpeech: () -> Unit,
    onResumeSpeech: () -> Unit,
    onStopSpeech: () -> Unit,
    onMarkCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parsedCategory = remember(category) {
        try { ReminderCategory.valueOf(category) } catch (e: Exception) { ReminderCategory.GENERAL }
    }
    val parsedPersona = remember(callerPersona) {
        try { CallerPersona.valueOf(callerPersona) } catch (e: Exception) { CallerPersona.ASSISTANT }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NothingBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (!isAnswered) {
            // State A: Incoming Ringing Screen (Nothing OS Glyph Style)
            IncomingCallRingingView(
                title = title,
                description = description,
                category = parsedCategory,
                callerPersona = parsedPersona,
                contactName = contactName,
                contactPhoneNumber = contactPhoneNumber,
                onAnswer = onAnswer,
                onDismiss = onDismiss,
                onSnooze = onSnooze,
                onCallContact = onCallContact,
                onOpenWhatsApp = onOpenWhatsApp
            )
        } else {
            // State B: Answered Voice Announcement Player Screen (Nothing OS Style)
            InCallAnnouncementView(
                title = title,
                description = description,
                category = parsedCategory,
                callerPersona = parsedPersona,
                contactName = contactName,
                contactPhoneNumber = contactPhoneNumber,
                subtasks = subtasks,
                onToggleSubtask = onToggleSubtask,
                isVoiceListening = isVoiceListening,
                voiceStatusText = voiceStatusText,
                hasVoiceMemo = hasVoiceMemo,
                speechState = speechState,
                currentSpeechPhrase = currentSpeechPhrase,
                onCallContact = onCallContact,
                onOpenWhatsApp = onOpenWhatsApp,
                onReplay = onReplaySpeech,
                onPause = onPauseSpeech,
                onResume = onResumeSpeech,
                onStop = onStopSpeech,
                onMarkCompleted = onMarkCompleted,
                onSnooze = onSnooze,
                onClose = onDismiss
            )
        }
    }
}

/**
 * Nothing OS Slide to Answer Bar with stark white circular thumb and tracked monospace prompt.
 */
@Composable
private fun SlideToAnswerBar(
    onAnswer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val trackWidthDp = 290.dp
    val thumbSizeDp = 58.dp
    val maxDragPx = with(density) { (trackWidthDp - thumbSizeDp - 8.dp).toPx() }
    val offsetX = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .width(trackWidthDp)
            .height(66.dp)
            .background(NothingDarkSurface, PillShape)
            .border(BorderStroke(1.5.dp, NothingBorderBright), PillShape)
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        // Track text in Nothing Monospace
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 74.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SLIDE TO ANSWER ❯❯",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NothingWhite.copy(alpha = 0.85f),
                letterSpacing = 1.5.sp
            )
        }

        // Draggable stark white thumb with black icon (Nothing OS iconic high contrast)
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .size(thumbSizeDp)
                .background(NothingWhite, CircleShape)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (offsetX.value >= maxDragPx * 0.70f) {
                                coroutineScope.launch {
                                    offsetX.animateTo(maxDragPx, tween(120))
                                    onAnswer()
                                }
                            } else {
                                coroutineScope.launch {
                                    offsetX.animateTo(0f, tween(200))
                                }
                            }
                        },
                        onDragCancel = {
                            coroutineScope.launch {
                                offsetX.animateTo(0f, tween(200))
                            }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            val newOffset = (offsetX.value + dragAmount).coerceIn(0f, maxDragPx)
                            coroutineScope.launch {
                                offsetX.snapTo(newOffset)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = "Slide to Answer",
                tint = NothingBlack,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

/**
 * Interactive Dual Swipe Bar for contacting the person attached to the reminder.
 * Swiping RIGHT triggers direct Phone Call.
 * Swiping LEFT triggers opening the contact in WhatsApp.
 */
@Composable
fun DualSwipeContactBar(
    contactName: String,
    phoneNumber: String,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val trackWidthDp = 290.dp
    val thumbSizeDp = 54.dp
    val maxDragPx = with(density) { ((trackWidthDp - thumbSizeDp - 8.dp) / 2).toPx() }
    val offsetX = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .width(trackWidthDp)
            .height(60.dp)
            .background(NothingDarkSurface, PillShape)
            .border(BorderStroke(1.5.dp, NothingBorderBright), PillShape)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Track Background labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Swipe to WhatsApp
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onWhatsApp() }
            ) {
                Text(
                    text = "❮❮ SEND WA",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF25D366),
                    letterSpacing = 0.5.sp
                )
            }

            // Right: Swipe to Call
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onCall() }
            ) {
                Text(
                    text = "CALL ❯❯",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = NothingWhite,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // Center Draggable Thumb
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .size(thumbSizeDp)
                .background(
                    when {
                        offsetX.value > 15f -> AccentMint
                        offsetX.value < -15f -> Color(0xFF25D366)
                        else -> NothingWhite
                    },
                    CircleShape
                )
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            val current = offsetX.value
                            when {
                                current >= maxDragPx * 0.60f -> {
                                    coroutineScope.launch {
                                        offsetX.animateTo(maxDragPx, tween(100))
                                        onCall()
                                        offsetX.animateTo(0f, tween(200))
                                    }
                                }
                                current <= -maxDragPx * 0.60f -> {
                                    coroutineScope.launch {
                                        offsetX.animateTo(-maxDragPx, tween(100))
                                        onWhatsApp()
                                        offsetX.animateTo(0f, tween(200))
                                    }
                                }
                                else -> {
                                    coroutineScope.launch {
                                        offsetX.animateTo(0f, tween(200))
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            coroutineScope.launch {
                                offsetX.animateTo(0f, tween(200))
                            }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            val newOffset = (offsetX.value + dragAmount).coerceIn(-maxDragPx, maxDragPx)
                            coroutineScope.launch {
                                offsetX.snapTo(newOffset)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    offsetX.value > 15f -> Icons.Default.Call
                    offsetX.value < -15f -> Icons.Default.Send
                    else -> Icons.Default.Person
                },
                contentDescription = "Swipe to Call or WhatsApp",
                tint = NothingBlack,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Clean Nothing OS card displaying the attached contact with dual-swipe gestures and quick action pills.
 */
@Composable
fun ContactCallScreenCard(
    contactName: String,
    phoneNumber: String,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = NothingCardShape,
        colors = CardDefaults.cardColors(containerColor = NothingDarkSurface),
        border = BorderStroke(1.dp, NothingBorderBright),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(NothingBlack, CircleShape)
                            .border(1.dp, NothingBorderBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = NothingWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = contactName.ifBlank { "CONTACT" }.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NothingWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = phoneNumber,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = NothingTextSecondary,
                            maxLines = 1
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = PillShape,
                        color = NothingDarkSurface,
                        border = BorderStroke(1.dp, NothingBorderBright),
                        modifier = Modifier.clickable(onClick = onCall)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = NothingWhite, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("CALL", fontFamily = FontFamily.Monospace, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = NothingWhite)
                        }
                    }

                    Surface(
                        shape = PillShape,
                        color = NothingDarkSurface,
                        border = BorderStroke(1.dp, NothingBorderBright),
                        modifier = Modifier.clickable(onClick = onWhatsApp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "WhatsApp", tint = Color(0xFF25D366), modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WA", fontFamily = FontFamily.Monospace, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF25D366))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            DualSwipeContactBar(
                contactName = contactName,
                phoneNumber = phoneNumber,
                onCall = onCall,
                onWhatsApp = onWhatsApp
            )
        }
    }
}

@Composable
private fun IncomingCallRingingView(
    title: String,
    description: String,
    category: ReminderCategory,
    callerPersona: CallerPersona,
    contactName: String? = null,
    contactPhoneNumber: String? = null,
    onAnswer: () -> Unit,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit,
    onCallContact: (() -> Unit)? = null,
    onOpenWhatsApp: (() -> Unit)? = null
) {
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val currentTime = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

    val personaEmoji = callerPersona.emoji

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Section: Category & Digital Clock
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Surface(
                shape = NothingChipShape,
                color = NothingDarkSurface,
                border = BorderStroke(1.dp, NothingBorder)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(NothingRed, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "INCOMING // ${category.displayName.uppercase()}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NothingWhite,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = currentTime,
                fontFamily = FontFamily.Monospace,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = NothingWhite
            )
        }

        // Middle Section: Concentric Nothing Glyph Rings & Title
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(170.dp)
            ) {
                // Outer glyph pulse ring
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .scale(pulseScale)
                        .border(1.5.dp, NothingWhite.copy(alpha = pulseAlpha), CircleShape)
                )

                // Middle glyph ring
                Box(
                    modifier = Modifier
                        .size(126.dp)
                        .border(1.dp, NothingBorderBright, CircleShape)
                        .background(NothingDarkSurface, CircleShape)
                )

                // Center Icon disc
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .border(2.dp, NothingWhite, CircleShape)
                        .background(NothingBlack, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = personaEmoji,
                        fontSize = 38.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Caller Identity Title
            Text(
                text = "// ${callerPersona.callerTitle.uppercase()}",
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = NothingRed,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Reminder Title
            Text(
                text = title,
                fontFamily = FontFamily.SansSerif,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = NothingWhite,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            if (description.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NothingTextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }

        // Bottom Controls: Contact Actions + Slide-to-Answer + Direct Action Buttons
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            if (!contactPhoneNumber.isNullOrBlank() && onCallContact != null && onOpenWhatsApp != null) {
                ContactCallScreenCard(
                    contactName = contactName ?: "Contact",
                    phoneNumber = contactPhoneNumber,
                    onCall = onCallContact,
                    onWhatsApp = onOpenWhatsApp
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Slide-To-Answer Nothing style bar
            SlideToAnswerBar(onAnswer = onAnswer)

            Spacer(modifier = Modifier.height(18.dp))

            // Direct actions row: Dismiss (Red button), Snooze (Outline pill), Tap Answer (White button)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Dismiss Action (Nothing Red button)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledIconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = NothingRed
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss Reminder",
                            tint = NothingWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "DECLINE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = NothingTextSecondary
                    )
                }

                // Snooze Button (Nothing Outline Pill)
                OutlinedButton(
                    onClick = onSnooze,
                    shape = PillShape,
                    border = BorderStroke(1.dp, NothingBorderBright),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        text = "SNOOZE 5M",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = NothingWhite
                    )
                }

                // Tap Answer Action (Nothing White Button)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledIconButton(
                        onClick = onAnswer,
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = NothingWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Tap to Answer",
                            tint = NothingBlack,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ANSWER",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = NothingWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun InCallAnnouncementView(
    title: String,
    description: String,
    category: ReminderCategory,
    callerPersona: CallerPersona,
    contactName: String? = null,
    contactPhoneNumber: String? = null,
    speechState: SpeechState,
    currentSpeechPhrase: String,
    subtasks: List<SubTask> = emptyList(),
    onToggleSubtask: ((String) -> Unit)? = null,
    isVoiceListening: Boolean = false,
    voiceStatusText: String = "",
    hasVoiceMemo: Boolean = false,
    onCallContact: (() -> Unit)? = null,
    onOpenWhatsApp: (() -> Unit)? = null,
    onReplay: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onMarkCompleted: () -> Unit,
    onSnooze: () -> Unit,
    onClose: () -> Unit
) {
    val scrollState = rememberScrollState()
    val isSpeaking = speechState == SpeechState.SPEAKING

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top In-Call Header with Caller Persona & Category
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 10.dp)
        ) {
            Surface(
                shape = NothingChipShape,
                color = NothingDarkSurface,
                border = BorderStroke(1.dp, NothingBorder)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(if (isSpeaking) NothingRed else NothingWhite, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${category.emoji} ${callerPersona.callerTitle.uppercase()}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = NothingWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Glyph LED Matrix Audio Visualizer
            WaveformVisualizer(
                isSpeaking = isSpeaking,
                barColor = NothingWhite,
                modifier = Modifier.height(48.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (currentSpeechPhrase.isNotBlank()) currentSpeechPhrase else "CONNECTED",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = NothingTextSecondary,
                textAlign = TextAlign.Center
            )
        }

        // Center Content: Scrollable full reminder script in Nothing OS card
        Card(
            shape = NothingCardShape,
            colors = CardDefaults.cardColors(containerColor = NothingCardBackground),
            border = BorderStroke(1.dp, NothingBorder),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(scrollState)
            ) {
                Text(
                    text = "// REMINDER TITLE",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = NothingRed
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NothingWhite
                )

                if (description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "// DETAILS READ ALOUD",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = NothingRed
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NothingWhite.copy(alpha = 0.9f)
                    )
                }

                if (hasVoiceMemo) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = NothingChipShape,
                        color = NothingDarkSurface,
                        border = BorderStroke(1.dp, NothingBorderBright)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Box(modifier = Modifier.size(6.dp).background(NothingRed, CircleShape))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AUDIO VOICE MEMO ATTACHED",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = NothingWhite
                            )
                        }
                    }
                }

                if (subtasks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "// CHECKLIST (${subtasks.count { it.isCompleted }}/${subtasks.size})",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = NothingRed
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    subtasks.forEach { task ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleSubtask?.invoke(task.id) }
                                .padding(vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                                contentDescription = null,
                                tint = if (task.isCompleted) AccentMint else NothingBorderBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = task.title,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 14.sp,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                                color = if (task.isCompleted) NothingTextMuted else NothingWhite
                            )
                        }
                    }
                }

                if (!contactPhoneNumber.isNullOrBlank() && onCallContact != null && onOpenWhatsApp != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "// ATTACHED CONTACT ACTIONS",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = NothingRed
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ContactCallScreenCard(
                        contactName = contactName ?: "Contact",
                        phoneNumber = contactPhoneNumber,
                        onCall = onCallContact,
                        onWhatsApp = onOpenWhatsApp
                    )
                }
            }
        }

        // Bottom Controls: Voice Command Banner + Speech Controls + Pill Actions
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isVoiceListening) {
                Surface(
                    shape = NothingChipShape,
                    color = NothingDarkSurface,
                    border = BorderStroke(1.dp, NothingRed.copy(alpha = 0.6f)),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Box(modifier = Modifier.size(6.dp).background(NothingRed, CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (voiceStatusText.isNotBlank()) voiceStatusText.uppercase() else "LISTENING // SAY 'DONE' OR 'SNOOZE'",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = NothingWhite
                        )
                    }
                }
            }

            // Speech Playback Bar (Replay, Pause/Resume, Stop)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Replay Button
                FilledIconButton(
                    onClick = onReplay,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = NothingDarkSurface
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .border(BorderStroke(1.dp, NothingBorder), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Replay",
                        tint = NothingWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(18.dp))

                // Pause / Resume Toggle (Nothing Stark White Disc)
                FilledIconButton(
                    onClick = {
                        if (speechState == SpeechState.SPEAKING) onPause() else onResume()
                    },
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = NothingWhite
                    ),
                    modifier = Modifier.size(58.dp)
                ) {
                    Icon(
                        imageVector = if (speechState == SpeechState.SPEAKING) Icons.Default.Clear else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = NothingBlack,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(18.dp))

                // Stop Speech Button
                FilledIconButton(
                    onClick = onStop,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = NothingDarkSurface
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .border(BorderStroke(1.dp, NothingBorder), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Stop Speech",
                        tint = NothingWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons: "MARK DONE", "SNOOZE 5M", "CLOSE" (Nothing Pill Buttons)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onMarkCompleted,
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NothingWhite,
                        contentColor = NothingBlack
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "MARK DONE",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                }

                OutlinedButton(
                    onClick = onSnooze,
                    shape = PillShape,
                    border = BorderStroke(1.dp, NothingBorderBright),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Text(
                        text = "SNOOZE 5M",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = NothingWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onClose,
                shape = PillShape,
                border = BorderStroke(1.dp, NothingBorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
            ) {
                Text(
                    text = "CLOSE CALL",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = NothingTextSecondary
                )
            }
        }
    }
}
