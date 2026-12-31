package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CelestialCyanGlow
import com.example.ui.theme.ElectricVioletGlow
import com.example.ui.theme.NeonAquaGlow
import kotlin.math.sin

@Composable
fun AudioWaveform(
    isActive: Boolean,
    rmsDb: Float,
    modifier: Modifier = Modifier,
    height: Dp = 28.dp,
    barCount: Int = 21
) {
    val infiniteTransition = rememberInfiniteTransition(label = "audio_waveform_motion")

    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f, // 2 * PI
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase_motion"
    )

    val energyPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "energy_pulse"
    )

    val normalizedRms = remember(rmsDb, isActive) {
        if (isActive) {
            ((rmsDb + 45f) / 50f).coerceIn(0.15f, 1.0f)
        } else {
            0.08f
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .padding(horizontal = 32.dp)
            .testTag("audio_waveform")
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
            val totalWidth = size.width
            val maxHeight = size.height
            val barWidth = 3.dp.toPx()
            val spacing = (totalWidth - (barCount * barWidth)) / (barCount - 1).coerceAtLeast(1)

            val gradient = Brush.horizontalGradient(
                colors = listOf(
                    ElectricVioletGlow.copy(alpha = 0.6f),
                    NeonAquaGlow,
                    CelestialCyanGlow,
                    ElectricVioletGlow.copy(alpha = 0.6f)
                )
            )

            for (i in 0 until barCount) {
                val x = i * (barWidth + spacing)
                val centerDist = kotlin.math.abs(i - (barCount / 2f)) / (barCount / 2f)
                val bellCurve = 1f - (centerDist * 0.65f)

                val waveHarmonic = sin(phase + i * 0.45f)
                val targetFrac = if (isActive) {
                    val rawAmp = (0.25f + 0.75f * kotlin.math.abs(waveHarmonic)) * normalizedRms * energyPulse
                    (rawAmp * bellCurve).coerceIn(0.12f, 1.0f)
                } else {
                    0.1f * bellCurve
                }

                val barH = maxHeight * targetFrac
                val y = (maxHeight - barH) / 2f

                drawRoundRect(
                    brush = gradient,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                    alpha = if (isActive) 0.95f else 0.3f
                )
            }
        }
    }
}
