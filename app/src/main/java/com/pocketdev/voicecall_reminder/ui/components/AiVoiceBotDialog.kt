@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.ui.ExperimentalComposeUiApi::class
)

package com.pocketdev.voicecall_reminder.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.pocketdev.voicecall_reminder.R
import com.pocketdev.voicecall_reminder.data.model.RepeatInterval
import com.pocketdev.voicecall_reminder.ui.theme.*
import com.pocketdev.voicecall_reminder.util.NaturalLanguageParser
import com.pocketdev.voicecall_reminder.util.ParsedReminderInput
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Transparent floating AI Bot button designed for the Nothing OS design system.
 * Positioned in the corner directly above the + button.
 */
@Composable
fun AiBotFloatingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition()
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Surface(
        onClick = onClick,
        shape = PillShape,
        color = NothingBlack.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, NothingWhite.copy(alpha = 0.35f)),
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_ai_bot),
                contentDescription = "AI Voice Bot",
                tint = NothingWhite,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "AI BOT",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                color = NothingWhite
            )
            // Nothing Red pulsing indicator
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(pulseAlpha)
                    .background(NothingRed, CircleShape)
            )
        }
    }
}

sealed class AiBotVoiceState {
    object Idle : AiBotVoiceState()
    object Listening : AiBotVoiceState()
    object Analyzing : AiBotVoiceState()
    data class Confirmation(val parsed: ParsedReminderInput, val originalSpeech: String) : AiBotVoiceState()
    data class Error(val message: String) : AiBotVoiceState()
    object Success : AiBotVoiceState()
}

/**
 * Interactive Nothing OS AI Voice Bot Dialog.
 * Allows user to set reminders instantly via voice commands or quick natural language prompts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiVoiceBotDialog(
    onDismiss: () -> Unit,
    onReminderConfirmed: (ParsedReminderInput) -> Unit
) {
    val context = LocalContext.current
    var botState by remember { mutableStateOf<AiBotVoiceState>(AiBotVoiceState.Idle) }
    var partialTranscript by remember { mutableStateOf("") }
    var manualTextInput by remember { mutableStateOf("") }
    var showManualInput by remember { mutableStateOf(false) }

    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    fun processRecognizedText(text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank()) {
            botState = AiBotVoiceState.Error("No speech detected. Please speak clearly or type below.")
            return
        }
        botState = AiBotVoiceState.Analyzing
        val parsed = NaturalLanguageParser.parse(trimmed)
        if (parsed != null) {
            botState = AiBotVoiceState.Confirmation(parsed = parsed, originalSpeech = trimmed)
        } else {
            botState = AiBotVoiceState.Error("Could not recognize reminder time or task from: \"$trimmed\"")
        }
    }

    // System Speech Recognizer Activity Launcher (100% reliable fallback)
    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val text = matches?.firstOrNull() ?: ""
            if (text.isNotBlank()) {
                processRecognizedText(text)
            } else {
                botState = AiBotVoiceState.Error("No voice input received. Tap mic to retry.")
            }
        } else {
            if (botState is AiBotVoiceState.Listening || botState is AiBotVoiceState.Analyzing) {
                botState = AiBotVoiceState.Idle
            }
        }
    }

    fun launchSystemSpeechFallback() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak reminder (e.g. 'Call John in 15 minutes')")
        }
        try {
            systemSpeechLauncher.launch(intent)
        } catch (_: Exception) {
            botState = AiBotVoiceState.Error("Speech recognition is not available. You can type your command below.")
            showManualInput = true
        }
    }

    fun stopListeningSafely() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
        } catch (_: Exception) {}
    }

    fun startListening() {
        val hasAudioPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasAudioPermission) {
            botState = AiBotVoiceState.Error("Microphone permission required to use voice commands.")
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            launchSystemSpeechFallback()
            return
        }

        try {
            stopListeningSafely()
            speechRecognizer?.destroy()
            speechRecognizer = null

            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer = recognizer

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    mainHandler.post {
                        botState = AiBotVoiceState.Listening
                        partialTranscript = ""
                    }
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    mainHandler.post {
                        botState = AiBotVoiceState.Analyzing
                    }
                }

                override fun onError(error: Int) {
                    mainHandler.post {
                        val message = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Tap mic to speak again."
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timed out. Please try again."
                            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Check microphone."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required."
                            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network connection needed for speech service."
                            else -> "Could not hear command. Tap mic or type below."
                        }
                        botState = AiBotVoiceState.Error(message)
                    }
                }

                override fun onResults(results: Bundle?) {
                    mainHandler.post {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val spoken = matches?.firstOrNull() ?: ""
                        if (spoken.isNotBlank()) {
                            processRecognizedText(spoken)
                        } else {
                            botState = AiBotVoiceState.Error("No command heard. Please try again.")
                        }
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    mainHandler.post {
                        val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                        if (!partial.isNullOrBlank()) {
                            partialTranscript = partial
                        }
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Tell AI Bot your reminder...")
            }
            recognizer.startListening(intent)
            botState = AiBotVoiceState.Listening
        } catch (_: Exception) {
            launchSystemSpeechFallback()
        }
    }

    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startListening()
        } else {
            botState = AiBotVoiceState.Error("Microphone permission denied. Grant permission or type your command below.")
            showManualInput = true
        }
    }

    fun requestVoiceCommand() {
        val hasAudioPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasAudioPermission) {
            startListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Start listening on dialog opening if permission is already granted
    LaunchedEffect(Unit) {
        val hasAudioPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasAudioPermission) {
            startListening()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                speechRecognizer?.stopListening()
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
                speechRecognizer = null
            } catch (_: Exception) {}
        }
    }

    Dialog(
        onDismissRequest = {
            stopListeningSafely()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
                .clickable(onClick = {
                    stopListeningSafely()
                    onDismiss()
                })
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = NothingCardShape,
                colors = CardDefaults.cardColors(containerColor = NothingDarkSurface),
                border = BorderStroke(1.dp, NothingBorderBright),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ai_bot),
                                contentDescription = null,
                                tint = NothingWhite,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .background(
                                                if (botState is AiBotVoiceState.Listening) NothingRed else AccentMint,
                                                CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "NOMATIC AI BOT",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        letterSpacing = 1.5.sp,
                                        color = NothingWhite
                                    )
                                }
                                Text(
                                    text = "// VOICE REMINDER COMMAND",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    color = NothingTextSecondary
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                stopListeningSafely()
                                onDismiss()
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = NothingTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(NothingBorderSubtle)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Dynamic State Views
                    when (val state = botState) {
                        is AiBotVoiceState.Idle -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "TAP MIC TO SPEAK YOUR REMINDER",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    letterSpacing = 1.sp,
                                    color = NothingWhite,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Natural language AI automatically detects title, date, time & persona.",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = NothingTextSecondary,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                // Large Glowing Mic Orb
                                Surface(
                                    onClick = { requestVoiceCommand() },
                                    shape = CircleShape,
                                    color = Color(0x22FFFFFF),
                                    border = BorderStroke(2.dp, NothingWhite),
                                    modifier = Modifier.size(80.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_mic),
                                            contentDescription = "Start Listening",
                                            tint = NothingWhite,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // Quick Natural Language Examples
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(NothingCardBackground, NothingCardShape)
                                        .border(BorderStroke(1.dp, NothingBorder), NothingCardShape)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = "// EXAMPLE VOICE COMMANDS",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        color = NothingTextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    val examples = listOf(
                                        "Mom's birthday tomorrow at 10 AM",
                                        "Sarah and John's wedding on Saturday at 4 PM",
                                        "Wedding anniversary every year on June 15",
                                        "Doctor appointment tomorrow at 10 AM",
                                        "Drink water in 15 minutes"
                                    )

                                    examples.forEach { example ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { processRecognizedText(example) }
                                                .padding(vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "›",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 14.sp,
                                                color = NothingRed,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "\"$example\"",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.sp,
                                                color = NothingWhite
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NothingPillButton(
                                        text = if (showManualInput) "HIDE TYPE" else "TYPE COMMAND",
                                        onClick = { showManualInput = !showManualInput },
                                        variant = NothingButtonVariant.OUTLINE,
                                        modifier = Modifier.weight(1f),
                                        fontSize = 11.sp
                                    )
                                    NothingPillButton(
                                        text = "SYSTEM MIC",
                                        onClick = { launchSystemSpeechFallback() },
                                        variant = NothingButtonVariant.OUTLINE,
                                        modifier = Modifier.weight(1f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        is AiBotVoiceState.Listening -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(NothingRed, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "LISTENING...",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        letterSpacing = 2.sp,
                                        color = NothingRed
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Nothing OS Glyph Segmented Audio Visualizer
                                WaveformVisualizer(
                                    isSpeaking = true,
                                    barColor = NothingWhite,
                                    modifier = Modifier.height(50.dp)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(NothingBlack, NothingCardShape)
                                        .border(BorderStroke(1.dp, NothingBorder), NothingCardShape)
                                        .padding(14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (partialTranscript.isNotBlank()) {
                                            "\"$partialTranscript...\""
                                        } else {
                                            "Speak clearly into your microphone..."
                                        },
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 13.sp,
                                        fontStyle = if (partialTranscript.isBlank()) FontStyle.Italic else FontStyle.Normal,
                                        color = if (partialTranscript.isNotBlank()) NothingWhite else NothingTextMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    NothingPillButton(
                                        text = "STOP & PARSE",
                                        onClick = {
                                            stopListeningSafely()
                                            if (partialTranscript.isNotBlank()) {
                                                processRecognizedText(partialTranscript)
                                            } else {
                                                botState = AiBotVoiceState.Error("No speech heard before stopping.")
                                            }
                                        },
                                        variant = NothingButtonVariant.PRIMARY,
                                        modifier = Modifier.weight(1f)
                                    )
                                    NothingPillButton(
                                        text = "CANCEL",
                                        onClick = {
                                            stopListeningSafely()
                                            botState = AiBotVoiceState.Idle
                                        },
                                        variant = NothingButtonVariant.OUTLINE,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        is AiBotVoiceState.Analyzing -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(
                                    color = NothingWhite,
                                    modifier = Modifier.size(36.dp),
                                    strokeWidth = 3.dp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "// ANALYZING WITH NATURAL LANGUAGE AI...",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = NothingTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        is AiBotVoiceState.Confirmation -> {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "// RECOGNIZED VOICE COMMAND",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = NothingTextSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "\"${state.originalSpeech}\"",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = NothingWhite
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // AI Extracted Details Card
                                Card(
                                    shape = NothingCardShape,
                                    colors = CardDefaults.cardColors(containerColor = NothingCardBackground),
                                    border = BorderStroke(1.dp, NothingBorderBright),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "// AI EXTRACTED DETAILS",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp,
                                                color = AccentMint
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .background(AccentMint, CircleShape)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Title
                                        Text(
                                            text = state.parsed.title,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            color = NothingWhite,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Time / Due
                                        val formattedDate = SimpleDateFormat("EEE, MMM d // h:mm a", Locale.getDefault())
                                            .format(Date(state.parsed.targetEpochMillis))

                                        val diffMillis = state.parsed.targetEpochMillis - System.currentTimeMillis()
                                        val diffMins = (diffMillis / (60 * 1000L)).coerceAtLeast(0)
                                        val relativeText = when {
                                            diffMins < 60 -> "in $diffMins mins"
                                            diffMins < 1440 -> "in ${diffMins / 60}h ${diffMins % 60}m"
                                            else -> "in ${diffMins / 1440} days"
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.DateRange,
                                                contentDescription = null,
                                                tint = NothingWhite,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = formattedDate.uppercase(),
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = NothingWhite
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = PillShape,
                                                color = NothingBlack,
                                                border = BorderStroke(1.dp, NothingBorder),
                                                modifier = Modifier.padding(2.dp)
                                            ) {
                                                Text(
                                                    text = relativeText.uppercase(),
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AccentMint,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Badges: Category & Caller Persona & Repeat
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            NothingBadge(
                                                text = "${state.parsed.category.emoji} ${state.parsed.category.displayName}",
                                                borderColor = NothingBorderSubtle
                                            )
                                            NothingBadge(
                                                text = "${state.parsed.callerPersona.emoji} ${state.parsed.callerPersona.displayName}",
                                                borderColor = NothingBorderSubtle
                                            )
                                            if (state.parsed.repeatInterval != RepeatInterval.NONE) {
                                                NothingBadge(
                                                    text = state.parsed.repeatInterval.name,
                                                    dotColor = AccentAmber,
                                                    borderColor = NothingBorderSubtle
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                // Primary Confirm Button
                                NothingPillButton(
                                    text = "SET REMINDER",
                                    icon = Icons.Default.Check,
                                    onClick = {
                                        onReminderConfirmed(state.parsed)
                                        botState = AiBotVoiceState.Success
                                        Toast.makeText(context, "Reminder set: ${state.parsed.title}", Toast.LENGTH_SHORT).show()
                                        mainHandler.postDelayed({ onDismiss() }, 800)
                                    },
                                    variant = NothingButtonVariant.PRIMARY,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NothingPillButton(
                                        text = "SPEAK AGAIN",
                                        icon = Icons.Default.Refresh,
                                        onClick = { requestVoiceCommand() },
                                        variant = NothingButtonVariant.OUTLINE,
                                        modifier = Modifier.weight(1f),
                                        fontSize = 11.sp
                                    )
                                    NothingPillButton(
                                        text = "CANCEL",
                                        icon = Icons.Default.Close,
                                        onClick = onDismiss,
                                        variant = NothingButtonVariant.OUTLINE,
                                        modifier = Modifier.weight(1f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        is AiBotVoiceState.Error -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Error",
                                    tint = NothingRed,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = state.message,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    color = NothingWhite,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NothingPillButton(
                                        text = "RETRY VOICE",
                                        icon = Icons.Default.Refresh,
                                        onClick = { requestVoiceCommand() },
                                        variant = NothingButtonVariant.PRIMARY,
                                        modifier = Modifier.weight(1f),
                                        fontSize = 11.sp
                                    )
                                    NothingPillButton(
                                        text = "TYPE INSTEAD",
                                        onClick = {
                                            showManualInput = true
                                            botState = AiBotVoiceState.Idle
                                        },
                                        variant = NothingButtonVariant.OUTLINE,
                                        modifier = Modifier.weight(1f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        is AiBotVoiceState.Success -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Success",
                                    tint = AccentMint,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "// REMINDER SCHEDULED",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    letterSpacing = 1.5.sp,
                                    color = AccentMint
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Scheduled with alarm & call notification.",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = NothingTextSecondary
                                )
                            }
                        }
                    }

                    // Collapsible Manual Text Command Input
                    AnimatedVisibility(visible = showManualInput && botState !is AiBotVoiceState.Success) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(NothingBorderSubtle)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "// TYPE NATURAL LANGUAGE COMMAND",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = NothingTextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = manualTextInput,
                                onValueChange = { manualTextInput = it },
                                placeholder = {
                                    Text(
                                        text = "e.g. Call dentist tomorrow at 3pm",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = NothingTextMuted
                                    )
                                },
                                shape = NothingCardShape,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = {
                                    if (manualTextInput.isNotBlank()) {
                                        processRecognizedText(manualTextInput)
                                    }
                                }),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            NothingPillButton(
                                text = "PARSE & SCHEDULE",
                                icon = Icons.Default.PlayArrow,
                                onClick = {
                                    if (manualTextInput.isNotBlank()) {
                                        processRecognizedText(manualTextInput)
                                    }
                                },
                                enabled = manualTextInput.isNotBlank(),
                                variant = NothingButtonVariant.PRIMARY,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
