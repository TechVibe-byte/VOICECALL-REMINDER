package com.pocketdev.voicecall_reminder.ui.screens.reminders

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.model.ReminderCategory
import com.pocketdev.voicecall_reminder.ui.components.DeleteConfirmationDialog
import com.pocketdev.voicecall_reminder.ui.components.EmptyStateType
import com.pocketdev.voicecall_reminder.ui.components.EmptyStateView
import com.pocketdev.voicecall_reminder.ui.components.NdotText
import com.pocketdev.voicecall_reminder.ui.components.ReminderCard
import com.pocketdev.voicecall_reminder.ui.navigation.FilterTab
import com.pocketdev.voicecall_reminder.ui.theme.NothingBlack
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorder
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorderBright
import com.pocketdev.voicecall_reminder.ui.theme.NothingDarkSurface
import com.pocketdev.voicecall_reminder.ui.theme.NothingRed
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextMuted
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextSecondary
import com.pocketdev.voicecall_reminder.ui.theme.NothingWhite
import com.pocketdev.voicecall_reminder.ui.theme.PillShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderListScreen(
    reminders: List<Reminder>,
    selectedFilter: FilterTab,
    searchQuery: String,
    selectedCategory: ReminderCategory? = null,
    onFilterSelected: (FilterTab) -> Unit,
    onCategorySelected: (ReminderCategory?) -> Unit = {},
    onSearchQueryChanged: (String) -> Unit,
    onNavigateToCreate: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    onToggleComplete: (Reminder) -> Unit,
    onSnooze: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onTriggerTestCall: (Context, Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var reminderToDelete by remember { mutableStateOf<Reminder?>(null) }
    var isSearchExpanded by remember { mutableStateOf(searchQuery.isNotBlank()) }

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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(NothingRed, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        NdotText(
                            text = "REMINDERS",
                            fontSize = 15.sp,
                            letterSpacing = 2.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = NothingWhite)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        isSearchExpanded = !isSearchExpanded
                        if (!isSearchExpanded) onSearchQueryChanged("")
                    }) {
                        Icon(
                            imageVector = if (isSearchExpanded) Icons.Default.Clear else Icons.Default.Search,
                            contentDescription = if (isSearchExpanded) "Close Search" else "Search",
                            tint = if (isSearchExpanded) NothingRed else NothingWhite
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            Surface(
                onClick = onNavigateToCreate,
                shape = PillShape,
                color = NothingWhite,
                shadowElevation = 0.dp,
                border = BorderStroke(1.dp, NothingWhite)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = NothingBlack,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "NEW REMINDER",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.2.sp,
                        color = NothingBlack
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
        ) {
            // Search Bar (expandable Nothing OS styled pill)
            if (isSearchExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NothingDarkSurface, PillShape)
                            .border(BorderStroke(1.dp, NothingBorderBright), PillShape)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = NothingTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "SEARCH BY TITLE OR NOTE...",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    letterSpacing = 1.sp,
                                    color = NothingTextMuted
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChanged,
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    letterSpacing = 1.sp,
                                    color = NothingWhite
                                ),
                                cursorBrush = SolidColor(NothingRed),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = NothingTextSecondary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onSearchQueryChanged("") }
                            )
                        }
                    }
                }
            }

            // Filter Tabs Row (Nothing OS Pill Tabs)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 6.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FilterTab.values()) { tab ->
                    val isSelected = selectedFilter == tab
                    Surface(
                        shape = PillShape,
                        color = if (isSelected) NothingWhite else NothingDarkSurface,
                        border = BorderStroke(1.dp, if (isSelected) NothingWhite else NothingBorder),
                        modifier = Modifier.clickable { onFilterSelected(tab) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .background(NothingRed, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = tab.displayName.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = if (isSelected) NothingBlack else NothingTextSecondary
                            )
                        }
                    }
                }
            }

            // Category Filter Chips Row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    val isAll = selectedCategory == null
                    Surface(
                        shape = PillShape,
                        color = if (isAll) NothingDarkSurface else NothingBlack,
                        border = BorderStroke(1.dp, if (isAll) NothingWhite else NothingBorder),
                        modifier = Modifier.clickable { onCategorySelected(null) }
                    ) {
                        Text(
                            text = "ALL CATEGORIES",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp,
                            color = if (isAll) NothingWhite else NothingTextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                items(ReminderCategory.values()) { cat ->
                    val isCatSelected = selectedCategory == cat
                    Surface(
                        shape = PillShape,
                        color = if (isCatSelected) NothingDarkSurface else NothingBlack,
                        border = BorderStroke(1.dp, if (isCatSelected) NothingWhite else NothingBorder),
                        modifier = Modifier.clickable {
                            if (isCatSelected) onCategorySelected(null) else onCategorySelected(cat)
                        }
                    ) {
                        Text(
                            text = "${cat.emoji} ${cat.displayName.uppercase()}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp,
                            color = if (isCatSelected) NothingWhite else NothingTextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Reminders List
            if (reminders.isEmpty()) {
                val emptyType = when {
                    searchQuery.isNotBlank() -> EmptyStateType.NO_SEARCH_RESULTS
                    selectedFilter == FilterTab.UPCOMING -> EmptyStateType.NO_UPCOMING
                    selectedFilter == FilterTab.COMPLETED -> EmptyStateType.NO_COMPLETED
                    else -> EmptyStateType.NO_REMINDERS
                }

                EmptyStateView(
                    type = emptyType,
                    onActionClick = onNavigateToCreate,
                    modifier = Modifier.padding(top = 40.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(reminders, key = { it.id }) { reminder ->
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
}

