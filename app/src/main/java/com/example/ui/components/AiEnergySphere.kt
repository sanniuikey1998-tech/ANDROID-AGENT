package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AgentState
import com.example.ui.theme.CelestialCyanGlow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepVioletCore
import com.example.ui.theme.ElectricVioletGlow
import com.example.ui.theme.NeonAquaGlow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.QuantumBlueCore
import com.example.ui.theme.QuantumBlueGlow
import com.example.ui.theme.RadiantMagentaGlow
import com.example.voice.MicState
import com.example.voice.VoiceMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class AiSphereVisualState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    EXECUTING,
    LEARNING,
    ERROR,
    OFF
}

data class QuantumParticle(
    val initialAngle: Float,
    val orbitRadiusFraction: Float,
    val speedMultiplier: Float,
    val size: Float,
    val colorType: Int, // 0 = cyan, 1 = violet, 2 = white, 3 = magenta
    val tiltAngleDeg: Float,
    val zOffset: Float
)

@Composable
fun AiEnergySphere(
    agentState: AgentState,
    micState: MicState,
    voiceMode: VoiceMode,
    rmsDb: Float,
    isLearningActive: Boolean,
    onSphereTapped: () -> Unit,
    modifier: Modifier = Modifier,
    sphereSize: Dp = 270.dp
) {
    val sphereState = remember(agentState, micState, voiceMode, isLearningActive) {
        when {
            voiceMode == VoiceMode.OFF && agentState == AgentState.IDLE -> AiSphereVisualState.OFF
            agentState == AgentState.FAILED || agentState == AgentState.RECOVERING -> AiSphereVisualState.ERROR
            agentState == AgentState.EXECUTING -> AiSphereVisualState.EXECUTING
            agentState == AgentState.PLANNING -> AiSphereVisualState.THINKING
            isLearningActive -> AiSphereVisualState.LEARNING
            micState == MicState.LISTENING -> AiSphereVisualState.LISTENING
            micState == MicState.PROCESSING -> AiSphereVisualState.THINKING
            agentState == AgentState.VERIFYING -> AiSphereVisualState.THINKING
            else -> AiSphereVisualState.IDLE
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sphere_ambient_motion")

    // Continuous smooth rotation for orbital rings
    val rotationFast by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_fast"
    )

    val rotationSlow by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_slow"
    )

    // Breathing pulse
    val breathingPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (sphereState == AiSphereVisualState.LISTENING || sphereState == AiSphereVisualState.SPEAKING) 1200 else 3200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing_pulse"
    )

    // Wave ripples expansion
    val rippleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (sphereState == AiSphereVisualState.THINKING) 1400 else 2400,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple_progress"
    )

    // Dynamic reactive audio amplitude smoothing
    val smoothRms = remember { Animatable(0f) }
    LaunchedEffect(rmsDb, micState) {
        val targetAmp = if (micState == MicState.LISTENING) {
            ((rmsDb + 40f) / 50f).coerceIn(0.05f, 1f)
        } else {
            0.05f
        }
        smoothRms.animateTo(
            targetValue = targetAmp,
            animationSpec = tween(durationMillis = 80, easing = LinearEasing)
        )
    }

    // Static particle definitions for GPU efficiency
    val particles = remember {
        List(24) { i ->
            val angle = (i * (360f / 24f))
            val radiusFrac = 0.55f + (i % 5) * 0.11f
            val speed = if (i % 2 == 0) 1.2f else -0.9f
            val pSize = 2.5f + (i % 3) * 1.5f
            val colorType = i % 4
            val tilt = 20f + (i % 4) * 28f
            QuantumParticle(angle, radiusFrac, speed, pSize, colorType, tilt, (i % 3 - 1) * 0.2f)
        }
    }

    val primaryCoreGlow = when (sphereState) {
        AiSphereVisualState.IDLE -> listOf(DeepVioletCore, QuantumBlueCore, Color(0xFF0F172A))
        AiSphereVisualState.LISTENING -> listOf(NeonAquaGlow, QuantumBlueGlow, DeepVioletCore)
        AiSphereVisualState.THINKING -> listOf(ElectricVioletGlow, RadiantMagentaGlow, QuantumBlueCore)
        AiSphereVisualState.SPEAKING -> listOf(CelestialCyanGlow, ElectricVioletGlow, DeepVioletCore)
        AiSphereVisualState.EXECUTING -> listOf(NeonAquaGlow, CelestialCyanGlow, QuantumBlueCore)
        AiSphereVisualState.LEARNING -> listOf(NeonGreen, CelestialCyanGlow, DeepVioletCore)
        AiSphereVisualState.ERROR -> listOf(DangerRed, NeonOrange, DeepVioletCore)
        AiSphereVisualState.OFF -> listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF020617))
    }

    val accentRingColor = when (sphereState) {
        AiSphereVisualState.IDLE -> ElectricVioletGlow
        AiSphereVisualState.LISTENING -> NeonAquaGlow
        AiSphereVisualState.THINKING -> RadiantMagentaGlow
        AiSphereVisualState.SPEAKING -> CelestialCyanGlow
        AiSphereVisualState.EXECUTING -> NeonAquaGlow
        AiSphereVisualState.LEARNING -> NeonGreen
        AiSphereVisualState.ERROR -> DangerRed
        AiSphereVisualState.OFF -> Color(0xFF475569)
    }

    Box(
        modifier = modifier
            .size(sphereSize)
            .testTag("ai_energy_sphere")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = sphereSize / 2),
                onClick = onSphereTapped
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerOffset = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.22f
            val currentRmsAmp = smoothRms.value

            // 1. Atmospheric Radial Bloom Background
            val bloomRadius = baseRadius * (if (sphereState == AiSphereVisualState.LISTENING) 2.6f + currentRmsAmp * 0.5f else 2.2f * breathingPulse)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentRingColor.copy(alpha = if (sphereState == AiSphereVisualState.OFF) 0.05f else 0.25f + currentRmsAmp * 0.2f),
                        primaryCoreGlow[0].copy(alpha = if (sphereState == AiSphereVisualState.OFF) 0.02f else 0.12f),
                        Color.Transparent
                    ),
                    center = centerOffset,
                    radius = bloomRadius
                ),
                radius = bloomRadius,
                center = centerOffset
            )

            // 2. Expanding Wave Ripples (Thinking & Speaking waves)
            if (sphereState != AiSphereVisualState.OFF) {
                val waveAlpha = (1f - rippleProgress) * (if (sphereState == AiSphereVisualState.THINKING || sphereState == AiSphereVisualState.SPEAKING) 0.6f else 0.3f)
                val waveRadius = baseRadius + rippleProgress * baseRadius * 1.5f
                drawCircle(
                    color = accentRingColor.copy(alpha = waveAlpha),
                    radius = waveRadius,
                    center = centerOffset,
                    style = Stroke(width = 1.5f, cap = StrokeCap.Round)
                )

                // Secondary offset wave
                val waveProgress2 = (rippleProgress + 0.5f) % 1f
                val waveAlpha2 = (1f - waveProgress2) * 0.35f
                val waveRadius2 = baseRadius + waveProgress2 * baseRadius * 1.5f
                drawCircle(
                    color = primaryCoreGlow[1].copy(alpha = waveAlpha2),
                    radius = waveRadius2,
                    center = centerOffset,
                    style = Stroke(width = 1.2f, cap = StrokeCap.Round)
                )
            }

            // 3. Orbital Rings with 3D Angles
            val speedFactor = when (sphereState) {
                AiSphereVisualState.THINKING -> 2.4f
                AiSphereVisualState.LISTENING -> 1.8f
                AiSphereVisualState.EXECUTING -> 2.0f
                AiSphereVisualState.OFF -> 0.2f
                else -> 1.0f
            }

            drawOrbitalRing(
                center = centerOffset,
                radiusX = baseRadius * 1.55f * (1f + currentRmsAmp * 0.1f),
                radiusY = baseRadius * 0.65f,
                rotationDeg = (rotationFast * speedFactor) % 360f,
                tiltDeg = -25f,
                color = accentRingColor.copy(alpha = 0.55f),
                strokeWidth = 1.6f,
                dashPattern = floatArrayOf(24f, 16f, 8f, 16f)
            )

            drawOrbitalRing(
                center = centerOffset,
                radiusX = baseRadius * 1.75f,
                radiusY = baseRadius * 0.75f,
                rotationDeg = (rotationSlow * speedFactor) % 360f,
                tiltDeg = 40f,
                color = primaryCoreGlow[0].copy(alpha = 0.45f),
                strokeWidth = 1.4f,
                dashPattern = floatArrayOf(36f, 20f)
            )

            drawOrbitalRing(
                center = centerOffset,
                radiusX = baseRadius * 1.95f,
                radiusY = baseRadius * 0.90f,
                rotationDeg = ((rotationFast * 0.7f + 60f) * speedFactor) % 360f,
                tiltDeg = 75f,
                color = CelestialCyanGlow.copy(alpha = 0.35f),
                strokeWidth = 1.0f,
                dashPattern = floatArrayOf(16f, 28f)
            )

            // 4. Orbiting Quantum Particles / Electrons
            particles.forEach { p ->
                val currentParticleAngle = (p.initialAngle + (rotationFast * p.speedMultiplier * speedFactor)) * (PI.toFloat() / 180f)
                val orbitR = baseRadius * p.orbitRadiusFraction * (1f + currentRmsAmp * 0.15f)

                // 2D projection of tilted circular orbit
                val tiltRad = p.tiltAngleDeg * (PI.toFloat() / 180f)
                val localX = orbitR * cos(currentParticleAngle)
                val localY = orbitR * sin(currentParticleAngle) * 0.45f // flatten for perspective

                // Rotate by tilt angle
                val projX = centerOffset.x + (localX * cos(tiltRad) - localY * sin(tiltRad))
                val projY = centerOffset.y + (localX * sin(tiltRad) + localY * cos(tiltRad))

                val pColor = when (p.colorType) {
                    0 -> NeonAquaGlow
                    1 -> ElectricVioletGlow
                    2 -> Color.White
                    else -> RadiantMagentaGlow
                }

                // If Learning state, draw subtle constellation line to center
                if (sphereState == AiSphereVisualState.LEARNING && p.orbitRadiusFraction < 0.8f) {
                    drawLine(
                        color = NeonGreen.copy(alpha = 0.25f),
                        start = centerOffset,
                        end = Offset(projX, projY),
                        strokeWidth = 0.8f
                    )
                }

                // Particle outer glow
                drawCircle(
                    color = pColor.copy(alpha = 0.35f),
                    radius = p.size * 2f,
                    center = Offset(projX, projY)
                )

                // Particle solid core
                drawCircle(
                    color = pColor.copy(alpha = if (sphereState == AiSphereVisualState.OFF) 0.3f else 0.9f),
                    radius = p.size,
                    center = Offset(projX, projY)
                )
            }

            // 5. Intelligent Glowing Core Sphere
            val activeCoreRadius = baseRadius * (breathingPulse + currentRmsAmp * 0.35f)

            // Outer core glow halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentRingColor.copy(alpha = 0.6f),
                        primaryCoreGlow[0].copy(alpha = 0.4f),
                        Color.Transparent
                    ),
                    center = centerOffset,
                    radius = activeCoreRadius * 1.35f
                ),
                radius = activeCoreRadius * 1.35f,
                center = centerOffset
            )

            // Solid high-intensity plasma core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (sphereState == AiSphereVisualState.OFF) 0.4f else 0.95f),
                        accentRingColor.copy(alpha = 0.85f),
                        primaryCoreGlow[0],
                        primaryCoreGlow[1],
                        DeepVioletCore.copy(alpha = 0.7f)
                    ),
                    center = Offset(centerOffset.x - activeCoreRadius * 0.15f, centerOffset.y - activeCoreRadius * 0.15f),
                    radius = activeCoreRadius
                ),
                radius = activeCoreRadius,
                center = centerOffset
            )

            // Inner core energy filigree
            val innerRingRadius = activeCoreRadius * 0.65f
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        NeonAquaGlow.copy(alpha = 0.8f),
                        ElectricVioletGlow.copy(alpha = 0.8f),
                        RadiantMagentaGlow.copy(alpha = 0.8f),
                        NeonAquaGlow.copy(alpha = 0.8f)
                    ),
                    center = centerOffset
                ),
                radius = innerRingRadius,
                center = centerOffset,
                style = Stroke(width = 2.0f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawOrbitalRing(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    rotationDeg: Float,
    tiltDeg: Float,
    color: Color,
    strokeWidth: Float,
    dashPattern: FloatArray? = null
) {
    rotate(degrees = tiltDeg + rotationDeg, pivot = center) {
        val pathEffect = dashPattern?.let { PathEffect.dashPathEffect(it, 0f) }
        drawOval(
            color = color,
            topLeft = Offset(center.x - radiusX, center.y - radiusY),
            size = Size(radiusX * 2, radiusY * 2),
            style = Stroke(width = strokeWidth, pathEffect = pathEffect, cap = StrokeCap.Round)
        )
    }
}
