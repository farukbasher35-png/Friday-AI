package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.FridayTab
import com.example.ui.FridayViewModel
import com.example.ui.screens.AutomationScreen
import com.example.ui.screens.HudCoreScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.TerminalScreen
import com.example.ui.theme.FridayTheme
import com.example.ui.theme.StarkAmber
import com.example.ui.theme.StarkBorder
import com.example.ui.theme.StarkCyan
import com.example.ui.theme.StarkGold
import com.example.ui.theme.StarkNavyDark
import com.example.ui.theme.StarkSurfaceDark
import com.example.ui.theme.StarkSurfaceVariant
import com.example.ui.theme.StarkTextMuted
import com.example.ui.theme.StarkTextPrimary
import com.example.ui.theme.StarkTextSecondary

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FridayTheme {
                val viewModel: FridayViewModel = viewModel()
                val context = LocalContext.current

                // Runtime permission for Speech Recognition
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                    if (isGranted) {
                        viewModel.toggleVoiceInput()
                    }
                }

                fun checkAndTriggerVoice() {
                    val hasPerm = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) {
                        viewModel.toggleVoiceInput()
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }

                val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
                val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
                val isListening by viewModel.isListening.collectAsStateWithLifecycle()
                val amplitude by viewModel.audioAmplitude.collectAsStateWithLifecycle()
                val recognizedText by viewModel.recognizedText.collectAsStateWithLifecycle()
                val arc by viewModel.arcTelemetry.collectAsStateWithLifecycle()
                val hardware by viewModel.hardwareTelemetry.collectAsStateWithLifecycle()
                val activeProtocol by viewModel.activeProtocol.collectAsStateWithLifecycle()
                val missions by viewModel.missions.collectAsStateWithLifecycle()
                val conversation by viewModel.conversation.collectAsStateWithLifecycle()
                val lastSummary by viewModel.lastActionSummary.collectAsStateWithLifecycle()
                val isDiagnosticRunning by viewModel.isDiagnosticRunning.collectAsStateWithLifecycle()
                val diagnosticProgress by viewModel.diagnosticProgress.collectAsStateWithLifecycle()
                val diagnosticSteps by viewModel.diagnosticSteps.collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = StarkNavyDark,
                    topBar = {
                        CenterAlignedTopAppBar(
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = StarkNavyDark,
                                titleContentColor = StarkCyan,
                                actionIconContentColor = StarkCyan
                            ),
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    // Animated Arc indicator dot
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (isListening) StarkAmber else if (isSpeaking) StarkGold else StarkCyan)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "F.R.I.D.A.Y.",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 2.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "STARK AI",
                                        color = StarkTextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            },
                            actions = {
                                if (isSpeaking) {
                                    IconButton(
                                        onClick = { viewModel.stopSpeaking() },
                                        modifier = Modifier.testTag("mute_tts_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeOff,
                                            contentDescription = "Mute Voice",
                                            tint = StarkGold
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { checkAndTriggerVoice() },
                                    modifier = Modifier.testTag("top_bar_mic_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                                        contentDescription = "Voice Input",
                                        tint = if (isListening) StarkAmber else StarkCyan
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = StarkSurfaceDark,
                            tonalElevation = 8.dp,
                            modifier = Modifier.navigationBarsPadding().testTag("bottom_nav_bar")
                        ) {
                            FridayTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    modifier = Modifier.testTag("nav_item_${tab.name.lowercase()}"),
                                    icon = {
                                        Icon(
                                            imageVector = when (tab) {
                                                FridayTab.HUD -> Icons.Default.FlashOn
                                                FridayTab.SCHEDULE -> Icons.Default.CalendarMonth
                                                FridayTab.AUTOMATION -> Icons.Default.Sensors
                                                FridayTab.COMM_LINK -> Icons.Default.ChatBubble
                                            },
                                            contentDescription = tab.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.title,
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = StarkNavyDark,
                                        selectedTextColor = StarkCyan,
                                        indicatorColor = StarkCyan,
                                        unselectedIconColor = StarkTextMuted,
                                        unselectedTextColor = StarkTextMuted
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = currentTab,
                            label = "TabContentTransition"
                        ) { targetTab ->
                            when (targetTab) {
                                FridayTab.HUD -> HudCoreScreen(
                                    arc = arc,
                                    hardware = hardware,
                                    activeProtocol = activeProtocol,
                                    isSpeaking = isSpeaking,
                                    isListening = isListening,
                                    amplitude = amplitude,
                                    recognizedText = recognizedText,
                                    lastSummary = lastSummary,
                                    missions = missions,
                                    onToggleVoice = { checkAndTriggerVoice() },
                                    onExecuteCommand = { viewModel.executeCommand(it) },
                                    onTriggerProtocol = { viewModel.triggerProtocol(it) },
                                    onRunDiagnostics = { viewModel.runFullDiagnostics() },
                                    onNavigateTab = { viewModel.selectTab(it) }
                                )

                                FridayTab.SCHEDULE -> ScheduleScreen(
                                    missions = missions,
                                    onAddMission = { title, desc, time, priority, cat ->
                                        viewModel.addMission(title, desc, time, priority, cat)
                                    },
                                    onToggleCompletion = { viewModel.toggleMissionCompletion(it) },
                                    onDeleteMission = { viewModel.deleteMission(it) },
                                    onSpeakMission = { viewModel.speakMissionDetails(it) },
                                    onVoiceSchedulePrompt = { checkAndTriggerVoice() }
                                )

                                FridayTab.AUTOMATION -> AutomationScreen(
                                    arc = arc,
                                    hardware = hardware,
                                    activeProtocol = activeProtocol,
                                    isDiagnosticRunning = isDiagnosticRunning,
                                    diagnosticProgress = diagnosticProgress,
                                    diagnosticSteps = diagnosticSteps,
                                    onTriggerProtocol = { viewModel.triggerProtocol(it) },
                                    onRunDiagnostics = { viewModel.runFullDiagnostics() }
                                )

                                FridayTab.COMM_LINK -> TerminalScreen(
                                    conversation = conversation,
                                    isListening = isListening,
                                    isSpeaking = isSpeaking,
                                    recognizedText = recognizedText,
                                    onSendCommand = { viewModel.executeCommand(it) },
                                    onToggleVoice = { checkAndTriggerVoice() },
                                    onReplaySpeech = { viewModel.executeCommand(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
