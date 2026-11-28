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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

/**
 * Nothing OS styled text with dot-matrix / monospace feel, uppercase, and tracked letter spacing.
 */
@Composable
fun NdotText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    color: Color = NothingWhite,
    letterSpacing: TextUnit = 2.sp,
    uppercase: Boolean = true
) {
    Text(
        text = if (uppercase) text.uppercase() else text,
        fontFamily = FontFamily.Monospace,
        fontWeight = fontWeight,
        fontSize = fontSize,
        letterSpacing = letterSpacing,
        color = color,
        modifier = modifier
    )
}

/**
 * Section Header with Nothing OS prefix "// " and optional red dot accent.
 */
@Composable
fun NothingSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    hasRedDot: Boolean = true,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (hasRedDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(NothingRed, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = "// ${title.uppercase()}",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = NothingTextSecondary
            )
        }
        if (action != null) {
            action()
        }
    }
}

/**
 * Minimalist pill badge with optional colored dot status (Nothing OS style).
 */
@Composable
fun NothingBadge(
    text: String,
    modifier: Modifier = Modifier,
    dotColor: Color? = null,
    backgroundColor: Color = NothingDarkSurface,
    textColor: Color = NothingWhite,
    borderColor: Color = NothingBorder
) {
    Surface(
        shape = NothingChipShape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(dotColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text.uppercase(),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = textColor
            )
        }
    }
}

/**
 * Standard Nothing OS squircle card with 1dp border and obsidian dark surface.
 */
@Composable
fun NothingCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = NothingCardShape,
    backgroundColor: Color = NothingCardBackground,
    borderColor: Color = NothingBorder,
    borderWidth: Dp = 1.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = BorderStroke(borderWidth, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    ) {
        content()
    }
}

/**
 * Iconic Nothing OS Pill Button.
 * Variant:
 * - Primary: Solid white pill, jet black text
 * - Red: Solid Nothing Red, white text
 * - Outline: Translucent black pill, crisp border, white text
 */
enum class NothingButtonVariant {
    PRIMARY,
    RED,
    OUTLINE
}

@Composable
fun NothingPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: NothingButtonVariant = NothingButtonVariant.PRIMARY,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    fontSize: TextUnit = 13.sp
) {
    val containerColor = when (variant) {
        NothingButtonVariant.PRIMARY -> NothingWhite
        NothingButtonVariant.RED -> NothingRed
        NothingButtonVariant.OUTLINE -> Color.Transparent
    }
    val contentColor = when (variant) {
        NothingButtonVariant.PRIMARY -> NothingBlack
        NothingButtonVariant.RED -> NothingWhite
        NothingButtonVariant.OUTLINE -> NothingWhite
    }
    val border = when (variant) {
        NothingButtonVariant.OUTLINE -> BorderStroke(1.dp, NothingBorderBright)
        else -> null
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = NothingDarkSurface,
            disabledContentColor = NothingTextMuted
        ),
        border = border,
        modifier = modifier.height(48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = contentColor
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text.uppercase(),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                letterSpacing = 1.2.sp
            )
        }
    }
}

/**
 * Authentic Nothing OS Selectable Chip / Pill.
 * High contrast: stark white container with pitch-black text when selected,
 * dark surface with subtle 1dp wireframe border when unselected.
 */
@Composable
fun NothingSelectableChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    hasRedDot: Boolean = false
) {
    Surface(
        shape = NothingChipShape,
        color = if (selected) NothingWhite else NothingDarkSurface,
        border = BorderStroke(1.dp, if (selected) NothingWhite else NothingBorder),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            if (hasRedDot && selected) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(NothingRed, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) NothingBlack else NothingWhite,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label.uppercase(),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = if (selected) NothingBlack else NothingWhite,
                maxLines = 1
            )
        }
    }
}

