package com.pocketdev.voicecall_reminder.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pocketdev.voicecall_reminder.ui.theme.NothingBorderSubtle
import com.pocketdev.voicecall_reminder.ui.theme.NothingRed
import com.pocketdev.voicecall_reminder.ui.theme.NothingWhite

/**
 * Nothing OS Glyph LED Matrix Audio Visualizer.
 * Displays segmented square LED blocks that illuminate dynamically, mimicking the Nothing Phone glyph interface.
 */
@Composable
fun WaveformVisualizer(
    isSpeaking: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = NothingWhite
) {
    val transition = rememberInfiniteTransition()

    val anim1 by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(380, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val anim2 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val anim3 by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(320, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val anim4 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(450, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val anim5 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(360, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val factors = if (isSpeaking) {
        listOf(anim1, anim2, anim3, anim4, anim5, anim4, anim3, anim2, anim1)
    } else {
        listOf(0.2f, 0.2f, 0.2f, 0.2f, 0.2f, 0.2f, 0.2f, 0.2f, 0.2f)
    }

    val totalSegments = 6

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        factors.forEachIndexed { colIndex, factor ->
            val activeSegments = if (isSpeaking) {
                (factor * totalSegments).toInt().coerceIn(1, totalSegments)
            } else 1

            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (seg in (totalSegments - 1) downTo 0) {
                    val isLit = seg < activeSegments
                    val segColor = when {
                        !isLit -> NothingBorderSubtle.copy(alpha = 0.6f)
                        colIndex == factors.size / 2 -> NothingRed // Center peak Nothing Red LED
                        else -> barColor
                    }

                    Box(
                        modifier = Modifier
                            .size(width = 6.dp, height = 5.dp)
                            .background(
                                color = segColor,
                                shape = RoundedCornerShape(1.dp)
                            )
                    )
                }
            }
        }
    }
}
