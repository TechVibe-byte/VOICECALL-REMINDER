package com.pocketdev.voicecall_reminder.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.voicecall_reminder.ui.theme.NothingBlack
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorder
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorderBright
import com.pocketdev.voicecall_reminder.ui.theme.NothingDarkSurface
import com.pocketdev.voicecall_reminder.ui.theme.NothingRed
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextSecondary
import com.pocketdev.voicecall_reminder.ui.theme.NothingWhite
import com.pocketdev.voicecall_reminder.ui.theme.PillShape

enum class EmptyStateType {
    NO_REMINDERS,
    NO_UPCOMING,
    NO_COMPLETED,
    NO_SEARCH_RESULTS
}

@Composable
fun EmptyStateView(
    type: EmptyStateType,
    modifier: Modifier = Modifier,
    showActionButton: Boolean = true,
    onActionClick: (() -> Unit)? = null
) {
    val icon: ImageVector = when (type) {
        EmptyStateType.NO_REMINDERS -> Icons.Default.DateRange
        EmptyStateType.NO_UPCOMING -> Icons.Default.DateRange
        EmptyStateType.NO_COMPLETED -> Icons.Default.CheckCircle
        EmptyStateType.NO_SEARCH_RESULTS -> Icons.Default.Search
    }

    val title: String = when (type) {
        EmptyStateType.NO_REMINDERS -> "( NO REMINDERS )"
        EmptyStateType.NO_UPCOMING -> "( ALL CAUGHT UP )"
        EmptyStateType.NO_COMPLETED -> "( NO COMPLETED )"
        EmptyStateType.NO_SEARCH_RESULTS -> "( NO MATCHES )"
    }

    val message: String = when (type) {
        EmptyStateType.NO_REMINDERS -> "Schedule your first voice reminder and let Nomatic Remind speak it aloud when it's time."
        EmptyStateType.NO_UPCOMING -> "Zero reminders currently in queue. Tap below to add a reminder."
        EmptyStateType.NO_COMPLETED -> "Completed voice calls and tasks will be archived here."
        EmptyStateType.NO_SEARCH_RESULTS -> "Try searching with different keywords."
    }

    val actionText: String? = when (type) {
        EmptyStateType.NO_REMINDERS -> "+ NEW REMINDER"
        EmptyStateType.NO_UPCOMING -> "+ ADD REMINDER"
        EmptyStateType.NO_COMPLETED -> null
        EmptyStateType.NO_SEARCH_RESULTS -> null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Nothing OS glyph wireframe circle
        Box(
            modifier = Modifier
                .size(76.dp)
                .background(color = NothingDarkSurface, shape = CircleShape)
                .border(BorderStroke(1.dp, NothingBorderBright), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = NothingWhite
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            fontFamily = FontFamily.Monospace,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            color = NothingWhite,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = NothingTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        if (showActionButton && actionText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onActionClick,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NothingWhite,
                    contentColor = NothingBlack
                ),
                modifier = Modifier.height(44.dp)
            ) {
                Text(
                    text = actionText,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
