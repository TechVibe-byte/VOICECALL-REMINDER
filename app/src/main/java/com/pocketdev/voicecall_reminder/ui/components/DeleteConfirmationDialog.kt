package com.pocketdev.voicecall_reminder.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorder
import com.pocketdev.voicecall_reminder.ui.theme.NothingCardBackground
import com.pocketdev.voicecall_reminder.ui.theme.NothingCardShape
import com.pocketdev.voicecall_reminder.ui.theme.NothingRed
import com.pocketdev.voicecall_reminder.ui.theme.NothingTextSecondary
import com.pocketdev.voicecall_reminder.ui.theme.NothingWhite
import com.pocketdev.voicecall_reminder.ui.theme.PillShape

@Composable
fun DeleteConfirmationDialog(
    reminderTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = NothingCardShape,
        containerColor = NothingCardBackground,
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = NothingRed
            )
        },
        title = {
            Text(
                text = "( DELETE REMINDER )",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                letterSpacing = 1.5.sp,
                color = NothingWhite
            )
        },
        text = {
            Text(
                text = "Are you sure you want to delete \"$reminderTitle\"? This scheduled alarm will be permanently removed.",
                style = MaterialTheme.typography.bodyMedium,
                color = NothingTextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NothingRed,
                    contentColor = NothingWhite
                )
            ) {
                Text(
                    text = "DELETE",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = PillShape,
                border = BorderStroke(1.dp, NothingBorder)
            ) {
                Text(
                    text = "CANCEL",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = NothingWhite
                )
            }
        }
    )
}
