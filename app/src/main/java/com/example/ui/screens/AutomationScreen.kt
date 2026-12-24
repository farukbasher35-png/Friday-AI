package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.telemetry.ArcReactorTelemetry
import com.example.data.telemetry.DiagnosticStep
import com.example.data.telemetry.HardwareTelemetry
import com.example.data.telemetry.StarkProtocol
import com.example.ui.components.MetricGaugeCard
import com.example.ui.components.ProtocolActionButton
import com.example.ui.theme.StarkAmber
import com.example.ui.theme.StarkBorder
import com.example.ui.theme.StarkCrimson
import com.example.ui.theme.StarkCyan
import com.example.ui.theme.StarkEmerald
import com.example.ui.theme.StarkGold
import com.example.ui.theme.StarkNavyDark
import com.example.ui.theme.StarkSurfaceDark
import com.example.ui.theme.StarkSurfaceVariant
import com.example.ui.theme.StarkTextMuted
import com.example.ui.theme.StarkTextPrimary
import com.example.ui.theme.StarkTextSecondary

@Composable
fun AutomationScreen(
    arc: ArcReactorTelemetry,
    hardware: HardwareTelemetry,
    activeProtocol: StarkProtocol,
    isDiagnosticRunning: Boolean,
    diagnosticProgress: Float,
    diagnosticSteps: List<DiagnosticStep>,
    onTriggerProtocol: (StarkProtocol) -> Unit,
    onRunDiagnostics: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header
        item {
            Column {
                Text(
                    text = "SYSTEM AUTOMATION & TELEMETRY",
                    color = StarkTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Real-time hardware status & active protocols",
                    color = StarkTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        // Live Telemetry Gauges Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricGaugeCard(
                    title = "Arc Output",
                    value = "${arc.arcOutputMw} MW",
                    subValue = "Efficiency: ${arc.coreEfficiencyPercent}%",
                    percent = arc.batteryPercent,
                    icon = Icons.Default.Bolt,
                    accentColor = StarkCyan,
                    modifier = Modifier.weight(1f).testTag("gauge_arc_output")
                )

                MetricGaugeCard(
                    title = "Memory Load",
                    value = "${hardware.usedRamMb} MB",
                    subValue = "Total: ${hardware.totalRamMb} MB",
                    percent = hardware.ramUsagePercent,
                    icon = Icons.Default.Memory,
                    accentColor = if (hardware.ramUsagePercent > 80) StarkCrimson else StarkGold,
                    modifier = Modifier.weight(1f).testTag("gauge_memory_load")
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricGaugeCard(
                    title = "Storage",
                    value = "${hardware.freeStorageGb} GB Free",
                    subValue = "Total: ${hardware.totalStorageGb} GB",
                    percent = hardware.storageUsagePercent,
                    icon = Icons.Default.Storage,
                    accentColor = StarkCyan,
                    modifier = Modifier.weight(1f).testTag("gauge_storage")
                )

                MetricGaugeCard(
                    title = "Core Thermal",
                    value = "${arc.batteryTempCelsius}°C",
                    subValue = arc.thermalStatus,
                    percent = ((arc.batteryTempCelsius / 50f) * 100).toInt().coerceIn(0, 100),
                    icon = Icons.Default.Thermostat,
                    accentColor = if (arc.batteryTempCelsius > 38f) StarkAmber else StarkCyan,
                    modifier = Modifier.weight(1f).testTag("gauge_thermal")
                )
            }
        }

        // Tactical Uplink Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(StarkSurfaceDark)
                    .border(1.dp, StarkBorder, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Wifi,
                    contentDescription = null,
                    tint = if (hardware.isOnline) StarkCyan else StarkCrimson,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TACTICAL TELEMETRY UPLINK",
                        color = StarkTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = hardware.networkType,
                        color = StarkTextPrimary,
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (hardware.isOnline) StarkEmerald.copy(alpha = 0.2f) else StarkCrimson.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (hardware.isOnline) "SYNCED" else "OFFLINE",
                        color = if (hardware.isOnline) StarkEmerald else StarkCrimson,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Deep Diagnostics Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deep_diagnostics_card"),
                colors = CardDefaults.cardColors(containerColor = StarkSurfaceDark),
                shape = RoundedCornerShape(12.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(StarkBorder)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SYSTEM INTEGRITY SWEEP",
                                color = StarkCyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Full 4-node automated diagnostic scan",
                                color = StarkTextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Button(
                            onClick = onRunDiagnostics,
                            enabled = !isDiagnosticRunning,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StarkGold,
                                contentColor = StarkNavyDark,
                                disabledContainerColor = StarkSurfaceVariant,
                                disabledContentColor = StarkTextMuted
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("run_diagnostics_sweep_btn")
                        ) {
                            if (isDiagnosticRunning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = StarkGold,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("RUN SWEEP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (isDiagnosticRunning || diagnosticSteps.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { diagnosticProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = StarkCyan,
                            trackColor = StarkSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        diagnosticSteps.forEach { step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (step.isCompleted) Icons.Default.CheckCircle else Icons.Default.Speed,
                                    contentDescription = null,
                                    tint = if (step.isCompleted) StarkEmerald else StarkGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = step.stepName,
                                        color = StarkTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = step.detail,
                                        color = if (step.isCompleted) StarkEmerald else StarkTextMuted,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Stark Automation Protocols Matrix
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "AUTOMATION PROTOCOL MATRIX",
                    color = StarkTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                ProtocolActionButton(
                    protocol = StarkProtocol.SENTRY,
                    isActive = activeProtocol == StarkProtocol.SENTRY,
                    onClick = {
                        onTriggerProtocol(
                            if (activeProtocol == StarkProtocol.SENTRY) StarkProtocol.STANDARD else StarkProtocol.SENTRY
                        )
                    }
                )

                ProtocolActionButton(
                    protocol = StarkProtocol.COMBAT_BOOST,
                    isActive = activeProtocol == StarkProtocol.COMBAT_BOOST,
                    onClick = {
                        onTriggerProtocol(
                            if (activeProtocol == StarkProtocol.COMBAT_BOOST) StarkProtocol.STANDARD else StarkProtocol.COMBAT_BOOST
                        )
                    }
                )

                ProtocolActionButton(
                    protocol = StarkProtocol.STEALTH,
                    isActive = activeProtocol == StarkProtocol.STEALTH,
                    onClick = {
                        onTriggerProtocol(
                            if (activeProtocol == StarkProtocol.STEALTH) StarkProtocol.STANDARD else StarkProtocol.STEALTH
                        )
                    }
                )

                ProtocolActionButton(
                    protocol = StarkProtocol.STANDARD,
                    isActive = activeProtocol == StarkProtocol.STANDARD,
                    onClick = { onTriggerProtocol(StarkProtocol.STANDARD) }
                )
            }
        }
    }
}
