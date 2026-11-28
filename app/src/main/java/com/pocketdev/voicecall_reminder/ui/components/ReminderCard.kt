package com.pocketdev.voicecall_reminder.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.pocketdev.voicecall_reminder.util.ContactActionHelper
import com.pocketdev.voicecall_reminder.ui.theme.PillShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.pocketdev.voicecall_reminder.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.model.ReminderStatus
import com.pocketdev.voicecall_reminder.data.model.RepeatInterval
import com.pocketdev.voicecall_reminder.ui.theme.AccentAmber
import com.pocketdev.voicecall_reminder.ui.theme.AccentMint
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

@Composable
fun ReminderCard(
    reminder: Reminder,
    onCardClick: () -> Unit,
    onToggleComplete: () -> Unit,
    onPreviewCall: () -> Unit,
    onSnooze: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = reminder.isCompleted
    val isMissed = reminder.isMissed

    val statusDotColor = when {
        isCompleted -> AccentMint
        isMissed -> NothingRed
        reminder.status == ReminderStatus.SNOOZED -> AccentAmber
        else -> NothingWhite
    }

    val statusText = when {
        isCompleted -> "COMPLETED"
        isMissed -> "MISSED"
        reminder.status == ReminderStatus.SNOOZED -> "SNOOZED"
        reminder.isToday -> "TODAY"
        else -> "SCHEDULED"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
        shape = NothingCardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) NothingDarkSurface.copy(alpha = 0.6f) else NothingCardBackground
        ),
        border = BorderStroke(1.dp, if (isCompleted) NothingBorderSubtle else NothingBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row 1: Primary Status & Category on left, Checklist/Nag/Memo on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Status Badge with Dot
                    Surface(
                        shape = NothingChipShape,
                        color = NothingDarkSurface,
                        border = BorderStroke(1.dp, NothingBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .background(statusDotColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = statusText,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                maxLines = 1,
                                softWrap = false,
                                color = if (isCompleted) NothingTextSecondary else NothingWhite
                            )
                        }
                    }

                    // Category Badge
                    Surface(
                        shape = NothingChipShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, NothingBorderSubtle)
                    ) {
                        Text(
                            text = reminder.category.displayName.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            softWrap = false,
                            color = NothingTextSecondary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                // Right Badges: Checklist / Nag / Audio
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (reminder.hasSubtasks) {
                        Surface(
                            shape = NothingChipShape,
                            color = NothingDarkSurface,
                            border = BorderStroke(1.dp, NothingBorder)
                        ) {
                            Text(
                                text = "[ ✓ ${reminder.completedSubtasksCount}/${reminder.totalSubtasksCount} ]",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                softWrap = false,
                                color = AccentMint,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (reminder.isNagMode) {
                        Surface(
                            shape = NothingChipShape,
                            color = NothingRed.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, NothingRed.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "NAG",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                                softWrap = false,
                                color = NothingRed,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (!reminder.voiceMemoPath.isNullOrBlank()) {
                        Surface(
                            shape = NothingChipShape,
                            color = NothingDarkSurface,
                            border = BorderStroke(1.dp, NothingBorder)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_mic),
                                    contentDescription = null,
                                    tint = NothingRed,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "MEMO",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = NothingWhite
                                )
                            }
                        }
                    }
                }
            }

            // Header Row 2: Secondary Schedule Metadata (Recurrence & Early Notice)
            if (reminder.repeatInterval != RepeatInterval.NONE || reminder.preReminderMinutes > 0) {
                val compactPreReminder = when (reminder.preReminderMinutes) {
                    15 -> "[-15M]"
                    30 -> "[-30M]"
                    60 -> "[-1H]"
                    120 -> "[-2H]"
                    1440 -> "[-1D]"
                    2880 -> "[-2D]"
                    10080 -> "[-1W]"
                    else -> "[-${reminder.preReminderMinutes}M]"
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (reminder.repeatInterval != RepeatInterval.NONE) {
                        Surface(
                            shape = NothingChipShape,
                            color = NothingDarkSurface,
                            border = BorderStroke(1.dp, NothingBorder)
                        ) {
                            Text(
                                text = "↻ ${reminder.repeatLabel.uppercase()}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                                maxLines = 1,
                                softWrap = false,
                                color = NothingWhite,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    if (reminder.preReminderMinutes > 0) {
                        Surface(
                            shape = NothingChipShape,
                            color = NothingDarkSurface,
                            border = BorderStroke(1.dp, NothingBorderBright)
                        ) {
                            Text(
                                text = "⏱ $compactPreReminder",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                maxLines = 1,
                                softWrap = false,
                                color = AccentMint,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Reminder Title
            Text(
                text = reminder.title,
                fontFamily = FontFamily.SansSerif,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) NothingTextMuted else NothingWhite,
                textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Description preview (if present)
            if (reminder.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = reminder.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = NothingTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Attached Contact Row (Call & WhatsApp Quick Actions)
            if (reminder.hasContact) {
                val context = LocalContext.current
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = NothingChipShape,
                    color = NothingDarkSurface,
                    border = BorderStroke(1.dp, NothingBorderBright)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = NothingTextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = reminder.contactDisplayName.uppercase(),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NothingWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!reminder.contactPhoneNumber.isNullOrBlank() && reminder.contactName != null) {
                                    Text(
                                        text = reminder.contactPhoneNumber,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = NothingTextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Call pill button
                            Surface(
                                shape = PillShape,
                                color = AccentMint.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, AccentMint),
                                modifier = Modifier.clickable {
                                    ContactActionHelper.callContact(context, reminder.contactPhoneNumber)
                                }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = "Call",
                                        tint = AccentMint,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "CALL",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentMint
                                    )
                                }
                            }

                            // WhatsApp pill button
                            Surface(
                                shape = PillShape,
                                color = Color(0xFF25D366).copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, Color(0xFF25D366)),
                                modifier = Modifier.clickable {
                                    ContactActionHelper.openWhatsApp(context, reminder.contactPhoneNumber)
                                }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = "WhatsApp",
                                        tint = Color(0xFF25D366),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "WA",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF25D366)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Row: Time in Nothing Monospace & Minimalist Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Scheduled Date & Time (Stacked to ensure full visibility without truncation)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(if (isCompleted) NothingTextMuted else statusDotColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = reminder.formattedDate.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (isCompleted) NothingTextMuted else NothingWhite
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "// ${reminder.formattedTime}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        color = if (isCompleted) NothingTextMuted else NothingWhite,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }

                // Action buttons (Clean Nothing wireframe style: Call, Done, More Menu)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Preview Incoming Call Button
                    IconButton(
                        onClick = onPreviewCall,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Test Voice Call",
                            tint = NothingWhite,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    // Complete Toggle Button
                    IconButton(
                        onClick = onToggleComplete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                            contentDescription = if (isCompleted) "Mark Incomplete" else "Mark Done",
                            tint = if (isCompleted) AccentMint else NothingWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // More Options Dropdown Menu (Snooze, Edit, Delete)
                    var showMoreMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(
                            onClick = { showMoreMenu = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More Options",
                                tint = NothingTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false },
                            modifier = Modifier
                                .background(NothingDarkSurface)
                                .border(BorderStroke(1.dp, NothingBorder), RoundedCornerShape(12.dp))
                        ) {
                            if (!isCompleted) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "SNOOZE 15M",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            color = NothingWhite
                                        )
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        onSnooze()
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = null,
                                            tint = AccentAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "EDIT REMINDER",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        color = NothingWhite
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onEdit()
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = NothingWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "DELETE",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        color = NothingRed
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    onDelete()
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = NothingRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
