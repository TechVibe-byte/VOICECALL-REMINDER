package com.pocketdev.voicecall_reminder.ui.screens.dashboard

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.model.ReminderCategory
import com.pocketdev.voicecall_reminder.ui.components.AiBotFloatingButton
import com.pocketdev.voicecall_reminder.ui.components.AiVoiceBotDialog
import com.pocketdev.voicecall_reminder.ui.components.DeleteConfirmationDialog
import com.pocketdev.voicecall_reminder.ui.components.EmptyStateType
import com.pocketdev.voicecall_reminder.ui.components.EmptyStateView
import com.pocketdev.voicecall_reminder.ui.components.MetricCard
import com.pocketdev.voicecall_reminder.ui.components.NothingBadge
import com.pocketdev.voicecall_reminder.ui.components.NothingButtonVariant
import com.pocketdev.voicecall_reminder.ui.components.NothingPillButton
import com.pocketdev.voicecall_reminder.ui.components.NothingSectionHeader
import com.pocketdev.voicecall_reminder.ui.components.ReminderCard
import com.pocketdev.voicecall_reminder.ui.navigation.FilterTab
import com.pocketdev.voicecall_reminder.ui.theme.AccentAmber
import com.pocketdev.voicecall_reminder.ui.theme.AccentMint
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
import com.pocketdev.voicecall_reminder.util.ParsedReminderInput
import com.pocketdev.voicecall_reminder.widget.ReminderAppWidgetProvider
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    nextReminder: Reminder?,
    allReminders: List<Reminder>,
    todayCount: Int,
    upcomingCount: Int,
    completedCount: Int,
    onQuickAdd: (ParsedReminderInput) -> Unit = {},
    onNavigateToCreate: (ReminderCategory?) -> Unit,
    onNavigateToList: (FilterTab) -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToSettings: () -> Unit,
    onToggleComplete: (Reminder) -> Unit,
    onSnooze: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onTriggerTestCall: (Context, Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var reminderToDelete by remember { mutableStateOf<Reminder?>(null) }
    var showAiBotVoiceDialog by remember { mutableStateOf(false) }

    // Dynamic Greeting in Nothing OS style
    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        currentHour in 4..11 -> "GOOD MORNING"
        currentHour in 12..16 -> "GOOD AFTERNOON"
        else -> "GOOD EVENING"
    }
    val formattedCurrentDate = SimpleDateFormat("EEEE, MMMM d // yyyy", Locale.getDefault()).format(Date())

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.smallTopAppBarColors(
                    containerColor = NothingBlack,
                    titleContentColor = NothingWhite,
                    actionIconContentColor = NothingWhite
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Iconic Nothing Red recording/status dot
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(NothingRed, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NOMATIC",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 2.sp,
                            color = NothingWhite
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(REMIND)",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.sp,
                            letterSpacing = 1.sp,
                            color = NothingTextSecondary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToList(FilterTab.ALL) }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Reminders",
                            tint = NothingWhite
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = NothingWhite
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Transparent AI Bot Button in right side corner above + button
                AiBotFloatingButton(
                    onClick = { showAiBotVoiceDialog = true }
                )

                // Nothing OS stark pill FAB (pure white container with pitch black bold tracked text)
                ExtendedFloatingActionButton(
                    onClick = { onNavigateToCreate(null) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = NothingBlack
                        )
                    },
                    text = {
                        Text(
                            text = "NEW REMINDER",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp,
                            color = NothingBlack
                        )
                    },
                    shape = PillShape,
                    containerColor = NothingWhite,
                    contentColor = NothingBlack
                )
            }
        },
        modifier = modifier
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(NothingBlack)
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 140.dp)
        ) {
            // 1. Personalized Greeting Section (Nothing dot-matrix style)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "// $greeting",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        letterSpacing = 2.sp,
                        color = NothingWhite
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formattedCurrentDate.uppercase(),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp,
                        color = NothingTextSecondary
                    )
                }
            }

            // 2. Next Reminder Hero Card (Nothing Squircle Widget)
            item {
                if (nextReminder != null) {
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                        NextReminderHeroCard(
                            reminder = nextReminder,
                            onCardClick = { onNavigateToDetail(nextReminder.id) },
                            onTestCall = { onTriggerTestCall(context, nextReminder) },
                            onMarkComplete = { onToggleComplete(nextReminder) }
                        )
                    }
                }
            }


            // 4. Metric Summary Cards (Nothing OS Widget Tiles)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        count = todayCount,
                        label = "Today",
                        icon = Icons.Default.DateRange,
                        accentColor = NothingWhite,
                        onClick = { onNavigateToList(FilterTab.TODAY) },
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        count = upcomingCount,
                        label = "Upcoming",
                        icon = Icons.Default.Call,
                        accentColor = AccentAmber,
                        onClick = { onNavigateToList(FilterTab.UPCOMING) },
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        count = completedCount,
                        label = "Done",
                        icon = Icons.Default.CheckCircle,
                        accentColor = AccentMint,
                        onClick = { onNavigateToList(FilterTab.COMPLETED) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Special Occasions (Birthdays & Weddings) Quick Card
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(NothingRed, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "SPECIAL OCCASIONS",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp,
                                        color = NothingWhite
                                    )
                                }
                                val occasionsCount = allReminders.count {
                                    (it.category == ReminderCategory.BIRTHDAY || it.category == ReminderCategory.WEDDING || it.category == ReminderCategory.ANNIVERSARY || it.category == ReminderCategory.CELEBRATION) && it.isUpcoming
                                }
                                if (occasionsCount > 0) {
                                    Text(
                                        text = "$occasionsCount UPCOMING",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentMint
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Never miss birthdays, weddings, or anniversaries with annual recurrence & early notice.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NothingTextSecondary,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                NothingPillButton(
                                    text = "+ BIRTHDAY",
                                    onClick = { onNavigateToCreate(ReminderCategory.BIRTHDAY) },
                                    variant = NothingButtonVariant.OUTLINE,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f).height(40.dp)
                                )

                                NothingPillButton(
                                    text = "+ WEDDING",
                                    onClick = { onNavigateToCreate(ReminderCategory.WEDDING) },
                                    variant = NothingButtonVariant.OUTLINE,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f).height(40.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Home Screen Widget Launcher Card Tile
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                    Card(
                        shape = NothingCardShape,
                        colors = CardDefaults.cardColors(containerColor = NothingCardBackground),
                        border = BorderStroke(1.dp, NothingBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(NothingDarkSurface, CircleShape)
                                    .border(BorderStroke(1.dp, NothingBorder), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = NothingWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "NOTHING OS WIDGET",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = NothingWhite
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "Interactive calendar & 1-tap launcher for your home screen",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NothingTextSecondary,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = {
                                        ReminderAppWidgetProvider.requestPinWidget(context)
                                    },
                                    shape = PillShape,
                                    border = BorderStroke(1.dp, NothingBorderBright),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text(
                                        text = "+ PIN TO HOME SCREEN",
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
            }

            // 6. Upcoming Reminders Header
            item {
                NothingSectionHeader(
                    title = "UPCOMING REMINDERS",
                    action = {
                        Text(
                            text = "VIEW ALL ❯",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = NothingWhite,
                            modifier = Modifier.clickable { onNavigateToList(FilterTab.ALL) }
                        )
                    }
                )
            }

            // 7. Reminders List or Empty State
            val upcomingReminders = allReminders.filter { it.isUpcoming }
            if (upcomingReminders.isEmpty()) {
                item {
                    EmptyStateView(
                        type = if (allReminders.isEmpty()) EmptyStateType.NO_REMINDERS else EmptyStateType.NO_UPCOMING,
                        showActionButton = false,
                        onActionClick = { onNavigateToCreate(null) },
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            } else {
                items(upcomingReminders.take(6), key = { it.id }) { reminder ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
                        ReminderCard(
                            reminder = reminder,
                            onCardClick = { onNavigateToDetail(reminder.id) },
                            onToggleComplete = { onToggleComplete(reminder) },
                            onPreviewCall = { onTriggerTestCall(context, reminder) },
                            onSnooze = { onSnooze(reminder.id) },
                            onEdit = { onNavigateToEdit(reminder.id) },
                            onDelete = { reminderToDelete = reminder }
                        )
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    reminderToDelete?.let { reminder ->
        DeleteConfirmationDialog(
            reminderTitle = reminder.title,
            onConfirm = {
                onDelete(reminder.id)
                reminderToDelete = null
            },
            onDismiss = {
                reminderToDelete = null
            }
        )
    }

    // AI Bot Voice Command Dialog
    if (showAiBotVoiceDialog) {
        AiVoiceBotDialog(
            onDismiss = { showAiBotVoiceDialog = false },
            onReminderConfirmed = { parsed ->
                onQuickAdd(parsed)
            }
        )
    }
}

@Composable
private fun NextReminderHeroCard(
    reminder: Reminder,
    onCardClick: () -> Unit,
    onTestCall: () -> Unit,
    onMarkComplete: () -> Unit
) {
    Card(
        shape = NothingCardShape,
        colors = CardDefaults.cardColors(
            containerColor = NothingCardBackground
        ),
        border = BorderStroke(1.dp, NothingBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row: Red indicator dot, NEXT UP, and persona
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(NothingRed, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "NEXT CALL // ${reminder.category.displayName.uppercase()}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = NothingRed
                    )
                }

                Text(
                    text = "${reminder.formattedDate.uppercase()} // ${reminder.formattedTime}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = NothingWhite
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title
            Text(
                text = reminder.title,
                fontFamily = FontFamily.SansSerif,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = NothingWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Description preview (if available)
            if (reminder.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = reminder.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = NothingTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Actions: "Test Call" & "Mark Done" (Nothing pill buttons)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onTestCall,
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NothingWhite,
                        contentColor = NothingBlack
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TEST CALL",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                }

                OutlinedButton(
                    onClick = onMarkComplete,
                    shape = PillShape,
                    border = BorderStroke(1.dp, NothingBorderBright),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = NothingWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MARK DONE",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = NothingWhite
                    )
                }
            }
        }
    }
}
