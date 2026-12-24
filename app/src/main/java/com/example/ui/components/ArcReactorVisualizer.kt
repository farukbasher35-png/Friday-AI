package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.StarkAmber
import com.example.ui.theme.StarkCyan
import com.example.ui.theme.StarkCyanGlow
import com.example.ui.theme.StarkCyanVariant
import com.example.ui.theme.StarkGold
import com.example.ui.theme.StarkNavyDark
import com.example.ui.theme.StarkSurfaceDark
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArcReactorVisualizer(
    isSpeaking: Boolean,
    isListening: Boolean,
    amplitude: Float,
    onReactorClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ArcRotation")

    // Outer ring clockwise rotation
    val outerAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "OuterRingAngle"
    )

    // Inner ring counter-clockwise rotation (faster when active)
    val innerAngleSpeed = if (isSpeaking || isListening) 4000 else 8000
    val innerAngle by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = innerAngleSpeed, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "InnerRingAngle"
    )

    // Pulse glow animation
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseGlow"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Holographic Status Pill
        val statusText = when {
            isListening -> "• VOICE INPUT ACTIVE •"
            isSpeaking -> "• TRANSMITTING SPEECH •"
            else -> "• F.R.I.D.A.Y. CORE STANDBY •"
        }
        val statusColor = when {
            isListening -> StarkAmber
            isSpeaking -> StarkGold
            else -> StarkCyan
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(StarkSurfaceDark.copy(alpha = 0.85f))
                .border(1.dp, statusColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = statusText,
                color = statusColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.2.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Center Holographic Arc Reactor Canvas
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = StarkCyan),
                    onClick = onReactorClick
                )
                .testTag("arc_reactor_core"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseRadius = size.minDimension / 2f - 12.dp.toPx()
                val dynamicScale = 1f + (amplitude * 0.22f)

                // Background Radial Glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            if (isListening) StarkAmber.copy(alpha = 0.35f * pulseGlow)
                            else if (isSpeaking) StarkGold.copy(alpha = 0.35f * pulseGlow)
                            else StarkCyanGlow.copy(alpha = 0.28f * pulseGlow),
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseRadius * 1.15f
                    ),
                    radius = baseRadius * 1.15f,
                    center = center
                )

                // 1. Outermost guide circle
                drawCircle(
                    color = StarkCyan.copy(alpha = 0.25f),
                    radius = baseRadius,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )

                // 2. Rotating Segmented Outer Ring
                rotate(degrees = outerAngle, pivot = center) {
                    val segments = 12
                    val sweepAngle = 18f
                    for (i in 0 until segments) {
                        val startAngle = i * (360f / segments)
                        drawArc(
                            color = if (i % 3 == 0) StarkGold.copy(alpha = 0.8f) else StarkCyan.copy(alpha = 0.65f),
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            topLeft = Offset(center.x - baseRadius * 0.92f, center.y - baseRadius * 0.92f),
                            size = Size(baseRadius * 1.84f, baseRadius * 1.84f),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                // 3. Middle Counter-Rotating Ring (Repulsor Coil Segments)
                rotate(degrees = innerAngle, pivot = center) {
                    val middleRadius = baseRadius * 0.72f * dynamicScale
                    val coils = 8
                    for (i in 0 until coils) {
                        val startAngle = i * (360f / coils)
                        drawArc(
                            color = StarkCyanVariant.copy(alpha = 0.85f),
                            startAngle = startAngle,
                            sweepAngle = 26f,
                            useCenter = false,
                            topLeft = Offset(center.x - middleRadius, center.y - middleRadius),
                            size = Size(middleRadius * 2f, middleRadius * 2f),
                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Butt)
                        )
                    }

                    // Radiating tick marks
                    for (i in 0 until 16) {
                        val rad = Math.toRadians((i * (360.0 / 16.0)).toDouble())
                        val p1 = Offset(
                            (center.x + cos(rad) * middleRadius * 0.82f).toFloat(),
                            (center.y + sin(rad) * middleRadius * 0.82f).toFloat()
                        )
                        val p2 = Offset(
                            (center.x + cos(rad) * middleRadius * 0.98f).toFloat(),
                            (center.y + sin(rad) * middleRadius * 0.98f).toFloat()
                        )
                        drawLine(
                            color = StarkCyan.copy(alpha = 0.4f),
                            start = p1,
                            end = p2,
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                }

                // 4. Inner Confinement Ring
                val innerRadius = baseRadius * 0.48f * dynamicScale
                drawCircle(
                    color = StarkCyan.copy(alpha = 0.75f),
                    radius = innerRadius,
                    center = center,
                    style = Stroke(width = 2.5.dp.toPx())
                )

                // 5. Palladium / Nanotech Core Sphere
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            if (isListening) StarkAmber else StarkCyan,
                            if (isSpeaking) StarkGold else StarkCyanVariant.copy(alpha = 0.6f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = innerRadius * 0.85f
                    ),
                    radius = innerRadius * 0.85f,
                    center = center
                )
            }

            // Central Icon (Mic or Speaker indicator)
            val icon = when {
                isListening -> Icons.Default.Mic
                isSpeaking -> Icons.Default.VolumeUp
                else -> Icons.Default.Mic
            }
            val iconColor = when {
                isListening -> StarkAmber
                isSpeaking -> StarkGold
                else -> StarkCyan
            }

            Icon(
                imageVector = icon,
                contentDescription = "Arc Reactor Voice Core",
                tint = iconColor,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Multi-frequency Audio Waveform Visualizer
        AudioWaveformRow(
            amplitude = amplitude,
            isActive = isSpeaking || isListening,
            color = if (isListening) StarkAmber else if (isSpeaking) StarkGold else StarkCyan
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isListening) "Listening to voice input... Tap core to finish"
                   else if (isSpeaking) "Speaking... Tap core to mute"
                   else "Tap Arc Reactor or say 'Hey Friday'",
            color = StarkCyan.copy(alpha = 0.7f),
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun AudioWaveformRow(
    amplitude: Float,
    isActive: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(28.dp)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val bars = 24
        for (i in 0 until bars) {
            val factor = if (isActive) {
                // Wave pattern weighted by center
                val distFromCenter = Math.abs(i - bars / 2f) / (bars / 2f)
                val base = (1f - distFromCenter * 0.65f) * (amplitude + 0.15f)
                val varied = (base * (0.6f + ((i % 5) * 0.1f))).coerceIn(0.1f, 1f)
                varied
            } else {
                0.08f
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height((28f * factor).coerceAtLeast(3f).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color.copy(alpha = if (isActive) 0.85f else 0.25f))
            )
        }
    }
}
