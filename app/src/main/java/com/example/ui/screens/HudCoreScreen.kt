package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MissionEntity
import com.example.data.telemetry.ArcReactorTelemetry
import com.example.data.telemetry.HardwareTelemetry
import com.example.data.telemetry.StarkProtocol
import com.example.ui.FridayTab
import com.example.ui.components.ArcReactorVisualizer
import com.example.ui.components.TopTelemetryHeader
import com.example.ui.theme.StarkAmber
import com.example.ui.theme.StarkBorder
import com.example.ui.theme.StarkCrimson
import com.example.ui.theme.StarkCyan
import com.example.ui.theme.StarkGold
import com.example.ui.theme.StarkNavyDark
import com.example.ui.theme.StarkSurfaceDark
import com.example.ui.theme.StarkSurfaceVariant
import com.example.ui.theme.StarkTextMuted
import com.example.ui.theme.StarkTextPrimary
import com.example.ui.theme.StarkTextSecondary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun HudCoreScreen(
    arc: ArcReactorTelemetry,
    hardware: HardwareTelemetry,
    activeProtocol: StarkProtocol,
    isSpeaking: Boolean,
    isListening: Boolean,
    amplitude: Float,
    recognizedText: String,
    lastSummary: String,
    missions: List<MissionEntity>,
    onToggleVoice: () -> Unit,
    onExecuteCommand: (String) -> Unit,
    onTriggerProtocol: (StarkProtocol) -> Unit,
    onRunDiagnostics: () -> Unit,
    onNavigateTab: (FridayTab) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top HUD Telemetry
        item {
            TopTelemetryHeader(arc = arc, activeProtocol = activeProtocol)
        }

        // Live FRIDAY Speech Banner / Transcript
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(StarkSurfaceDark, StarkSurfaceVariant)
                        )
                    )
                    .border(
                        1.dp,
                        if (isListening) StarkAmber.copy(alpha = 0.8f) else StarkCyan.copy(alpha = 0.4f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Mic else Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = if (isListening) StarkAmber else StarkCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isListening) "VOICE TRANSCRIPT" else "FRIDAY PROTOCOL STATUS",
                            color = StarkTextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = if (isListening && recognizedText.isNotBlank()) "\"$recognizedText\"" else lastSummary,
                            color = StarkTextPrimary,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Central Holographic Arc Reactor Core
        item {
            ArcReactorVisualizer(
                isSpeaking = isSpeaking,
                isListening = isListening,
                amplitude = amplitude,
                onReactorClick = onToggleVoice
            )
        }

        // Quick Stark Voice Command Chips
        item {
            Column {
                Text(
                    text = "RAPID PROTOCOLS",
                    color = StarkTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val commands = listOf(
                        "Status report",
                        "Run diagnostic scan",
                        "Schedule Avengers briefing at 3 PM",
                        "Activate Sentry Mode",
                        "Combat Overclock",
                        "Stealth Protocol",
                        "Clean Slate"
                    )
                    items(commands) { cmd ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(StarkSurfaceDark)
                                .border(1.dp, StarkBorder, RoundedCornerShape(20.dp))
                                .clickable { onExecuteCommand(cmd) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("chip_${cmd.take(10).replace(" ", "_").lowercase()}")
                        ) {
                            Text(
                                text = cmd,
                                color = StarkCyan,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions Grid: Sentry Mode & Diagnostics Sweep
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sentry Trigger
                val sentryActive = activeProtocol == StarkProtocol.SENTRY
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onTriggerProtocol(if (sentryActive) StarkProtocol.STANDARD else StarkProtocol.SENTRY)
                        }
                        .testTag("sentry_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (sentryActive) StarkSurfaceVariant else StarkSurfaceDark
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.linearGradient(
                            listOf(if (sentryActive) StarkCrimson else StarkBorder, StarkBorder)
                        )
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = if (sentryActive) StarkCrimson else StarkCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (sentryActive) StarkCrimson else StarkSurfaceDark)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (sentryActive) "ARMED" else "OFF",
                                    color = if (sentryActive) Color.White else StarkTextMuted,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "SENTRY DEFENSE",
                            color = StarkTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (sentryActive) "Perimeter Watch Active" else "Tap to arm sensors",
                            color = StarkTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                // Diagnostics Trigger
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onRunDiagnostics() }
                        .testTag("diagnostic_card"),
                    colors = CardDefaults.cardColors(containerColor = StarkSurfaceDark),
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.linearGradient(listOf(StarkBorder, StarkCyan.copy(alpha = 0.5f)))
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = StarkGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "DEEP SCAN",
                                color = StarkGold,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "DIAGNOSTICS",
                            color = StarkTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Full system sweep",
                            color = StarkTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Active Missions Preview Section
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = StarkCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "MISSION TIMETABLE",
                            color = StarkTextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "VIEW ALL",
                        color = StarkCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .clickable { onNavigateTab(FridayTab.SCHEDULE) }
                            .padding(4.dp)
                            .testTag("view_all_missions")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val activeMissions = missions.filter { !it.isCompleted }.take(2)
                if (activeMissions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(StarkSurfaceDark)
                            .border(1.dp, StarkBorder, RoundedCornerShape(10.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No pending missions. Say 'Hey Friday, schedule briefing' to add one.",
                            color = StarkTextMuted,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    activeMissions.forEach { mission ->
                        val timeStr = SimpleDateFormat("h:mm a, MMM d", Locale.getDefault())
                            .format(mission.scheduledTimeMillis)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(StarkSurfaceDark)
                                .border(1.dp, StarkBorder, RoundedCornerShape(10.dp))
                                .clickable { onNavigateTab(FridayTab.SCHEDULE) }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mission.title,
                                    color = StarkTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "$timeStr • ${mission.priority.label}",
                                    color = StarkCyan,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = StarkTextMuted
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
