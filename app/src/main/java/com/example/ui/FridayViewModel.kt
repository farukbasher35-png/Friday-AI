package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.FridayAction
import com.example.data.ai.FridayIntelligence
import com.example.data.local.FridayDatabase
import com.example.data.local.MissionEntity
import com.example.data.local.MissionPriority
import com.example.data.repository.MissionRepository
import com.example.data.telemetry.ArcReactorTelemetry
import com.example.data.telemetry.HardwareTelemetry
import com.example.data.telemetry.StarkProtocol
import com.example.data.telemetry.SystemTelemetryManager
import com.example.data.voice.FridayVoiceEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CommMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "USER" or "FRIDAY"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSpoken: Boolean = true
)

enum class FridayTab(val title: String, val iconLabel: String) {
    HUD("Core HUD", "ARC"),
    SCHEDULE("Missions", "TIMETABLE"),
    AUTOMATION("Automation", "SYSTEMS"),
    COMM_LINK("Comm-Link", "AI LOG")
}

class FridayViewModel(application: Application) : AndroidViewModel(application) {

    private val voiceEngine = FridayVoiceEngine(application.applicationContext)
    private val telemetryManager = SystemTelemetryManager(application.applicationContext)
    private val database = FridayDatabase.getDatabase(application.applicationContext)
    private val missionRepository = MissionRepository(database.missionDao())
    private val intelligence = FridayIntelligence()

    val arcTelemetry: StateFlow<ArcReactorTelemetry> = telemetryManager.arcTelemetry
    val hardwareTelemetry: StateFlow<HardwareTelemetry> = telemetryManager.hardwareTelemetry
    val activeProtocol: StateFlow<StarkProtocol> = telemetryManager.activeProtocol
    val isDiagnosticRunning: StateFlow<Boolean> = telemetryManager.isDiagnosticRunning
    val diagnosticProgress: StateFlow<Float> = telemetryManager.diagnosticProgress
    val diagnosticSteps = telemetryManager.diagnosticSteps

    val isSpeaking: StateFlow<Boolean> = voiceEngine.isSpeaking
    val isListening: StateFlow<Boolean> = voiceEngine.isListening
    val audioAmplitude: StateFlow<Float> = voiceEngine.audioAmplitude
    val recognizedText: StateFlow<String> = voiceEngine.recognizedText

    val missions: StateFlow<List<MissionEntity>> = missionRepository.allMissions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentTab = MutableStateFlow(FridayTab.HUD)
    val currentTab: StateFlow<FridayTab> = _currentTab.asStateFlow()

    private val _conversation = MutableStateFlow<List<CommMessage>>(
        listOf(
            CommMessage(
                sender = "FRIDAY",
                text = "F.R.I.D.A.Y. online. All Stark systems operational and standing by for voice or protocol command, Boss."
            )
        )
    )
    val conversation: StateFlow<List<CommMessage>> = _conversation.asStateFlow()

    private val _lastActionSummary = MutableStateFlow("Subsystems Nominal • Core Output Active")
    val lastActionSummary: StateFlow<String> = _lastActionSummary.asStateFlow()

    init {
        // Initial setup - populate with standard Stark starter missions if database is empty
        viewModelScope.launch {
            val count = missionRepository.getActiveCount()
            if (count == 0) {
                val now = System.currentTimeMillis()
                missionRepository.insertMission(
                    MissionEntity(
                        title = "Mark 85 Nanotech Armor Diagnostic",
                        description = "Verify vibranium-gold matrix alignment & flight thrusters",
                        scheduledTimeMillis = now + 3600_000L * 2, // 2 hrs
                        priority = MissionPriority.TACTICAL,
                        category = "Armor Systems"
                    )
                )
                missionRepository.insertMission(
                    MissionEntity(
                        title = "Stark Expo Keynote Address",
                        description = "Unveil clean arc reactor energy grid expansion to global council",
                        scheduledTimeMillis = now + 3600_000L * 5, // 5 hrs
                        priority = MissionPriority.CRITICAL,
                        category = "Stark Industries"
                    )
                )
                missionRepository.insertMission(
                    MissionEntity(
                        title = "Avengers Orbital Sentry Calibration",
                        description = "Synchronize defense satellites with Veronica sub-orbit platform",
                        scheduledTimeMillis = now + 3600_000L * 24, // Tomorrow
                        priority = MissionPriority.AVENGERS,
                        category = "Global Defense"
                    )
                )
            }
        }
    }

    fun selectTab(tab: FridayTab) {
        _currentTab.value = tab
    }

    // Voice recognition trigger
    fun toggleVoiceInput() {
        if (isListening.value) {
            voiceEngine.stopListening()
        } else {
            voiceEngine.startListening { query ->
                executeCommand(query)
            }
        }
    }

    fun stopSpeaking() {
        voiceEngine.stopSpeaking()
    }

    fun executeCommand(query: String) {
        if (query.isBlank()) return

        // Add user message to conversation log
        val userMsg = CommMessage(sender = "USER", text = query)
        _conversation.value = _conversation.value + userMsg

        val analysis = intelligence.processCommand(
            query = query,
            arc = arcTelemetry.value,
            hardware = hardwareTelemetry.value,
            missions = missions.value
        )

        // Add FRIDAY message
        val fridayMsg = CommMessage(sender = "FRIDAY", text = analysis.spokenResponse)
        _conversation.value = _conversation.value + fridayMsg

        if (analysis.displayDetails.isNotBlank()) {
            _lastActionSummary.value = analysis.displayDetails
        } else {
            _lastActionSummary.value = analysis.spokenResponse
        }

        // Real-time voice feedback
        voiceEngine.speak(analysis.spokenResponse)

        // Execute corresponding action
        when (val action = analysis.action) {
            is FridayAction.ScheduleMission -> {
                viewModelScope.launch {
                    missionRepository.insertMission(
                        MissionEntity(
                            title = action.title,
                            description = "Voice scheduled via FRIDAY",
                            scheduledTimeMillis = action.scheduledTimeMillis,
                            priority = action.priority,
                            category = action.category
                        )
                    )
                }
            }
            is FridayAction.TriggerProtocol -> {
                telemetryManager.triggerProtocol(action.protocol)
            }
            is FridayAction.RunDiagnostics -> {
                runFullDiagnostics()
            }
            is FridayAction.SpeakFeedback -> {
                // Already spoken
            }
        }
    }

    fun runFullDiagnostics() {
        viewModelScope.launch {
            voiceEngine.speak("Initiating diagnostic protocols. Scanning all Stark telemetry nodes.")
            val result = telemetryManager.runDiagnosticsSweep { stepName ->
                _lastActionSummary.value = "Scanning: $stepName"
            }
            _lastActionSummary.value = "Diagnostics Complete: 100% Nominal"
            voiceEngine.speak(result)
        }
    }

    fun triggerProtocol(protocol: StarkProtocol) {
        telemetryManager.triggerProtocol(protocol)
        val speech = when (protocol) {
            StarkProtocol.SENTRY -> "Sentry mode activated. Perimeter sensors deployed, Boss."
            StarkProtocol.COMBAT_BOOST -> "Combat overclock engaged. Diverting all power to tactical subsystems."
            StarkProtocol.STEALTH -> "Stealth protocol active. Low emission telemetry mode."
            StarkProtocol.STANDARD -> "Systems normalized to standard baseline."
            StarkProtocol.DIAGNOSTICS -> "Diagnostic sweep started."
        }
        _lastActionSummary.value = "${protocol.code} Engaged"
        val msg = CommMessage(sender = "FRIDAY", text = speech)
        _conversation.value = _conversation.value + msg
        voiceEngine.speak(speech)
    }

    fun addMission(title: String, description: String, timeMillis: Long, priority: MissionPriority, category: String) {
        viewModelScope.launch {
            missionRepository.insertMission(
                MissionEntity(
                    title = title,
                    description = description,
                    scheduledTimeMillis = timeMillis,
                    priority = priority,
                    category = category
                )
            )
            val speech = "Mission '$title' registered to your timetable, Boss."
            voiceEngine.speak(speech)
            _lastActionSummary.value = "Scheduled: $title (${priority.label})"
        }
    }

    fun toggleMissionCompletion(mission: MissionEntity) {
        viewModelScope.launch {
            val newStatus = !mission.isCompleted
            missionRepository.setMissionCompleted(mission.id, newStatus)
            if (newStatus) {
                voiceEngine.playProtocolSound()
                voiceEngine.speak("Mission '${mission.title}' marked as completed.")
            }
        }
    }

    fun deleteMission(mission: MissionEntity) {
        viewModelScope.launch {
            missionRepository.deleteMission(mission)
            voiceEngine.speak("Mission removed from registry.")
        }
    }

    fun speakMissionDetails(mission: MissionEntity) {
        val dateStr = java.text.SimpleDateFormat("h:mm a, MMMM d", java.util.Locale.getDefault())
            .format(mission.scheduledTimeMillis)
        val speech = "Mission: ${mission.title}. Priority level: ${mission.priority.label}. Scheduled for $dateStr. Details: ${mission.description.ifEmpty { "No extra notes" }}."
        voiceEngine.speak(speech)
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.destroy()
        telemetryManager.cleanUp()
    }
}
