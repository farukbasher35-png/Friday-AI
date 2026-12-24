package com.example.data.ai

import com.example.data.local.MissionEntity
import com.example.data.local.MissionPriority
import com.example.data.telemetry.ArcReactorTelemetry
import com.example.data.telemetry.HardwareTelemetry
import com.example.data.telemetry.StarkProtocol
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.regex.Pattern

sealed interface FridayAction {
    data class ScheduleMission(
        val title: String,
        val category: String,
        val priority: MissionPriority,
        val scheduledTimeMillis: Long
    ) : FridayAction

    data class TriggerProtocol(val protocol: StarkProtocol) : FridayAction
    data object RunDiagnostics : FridayAction
    data class SpeakFeedback(val speechText: String) : FridayAction
}

data class FridayAnalysisResult(
    val action: FridayAction,
    val spokenResponse: String,
    val displayDetails: String = ""
)

class FridayIntelligence {

    fun processCommand(
        query: String,
        arc: ArcReactorTelemetry,
        hardware: HardwareTelemetry,
        missions: List<MissionEntity>
    ): FridayAnalysisResult {
        val lower = query.trim().lowercase(Locale.ENGLISH)

        // 1. Diagnostics
        if (lower.contains("diagnostic") || lower.contains("run scan") || lower.contains("system scan") || lower.contains("health check")) {
            return FridayAnalysisResult(
                action = FridayAction.RunDiagnostics,
                spokenResponse = "Right away, Boss. Initializing full hardware diagnostic sweep. Stand by for telemetry readout.",
                displayDetails = "Running PROTOCOL-SCAN across arc reactor, volatile memory, and defense grid."
            )
        }

        // 2. Sentry Protocol
        if (lower.contains("sentry") || lower.contains("perimeter") || lower.contains("defense mode") || lower.contains("lock down")) {
            return FridayAnalysisResult(
                action = FridayAction.TriggerProtocol(StarkProtocol.SENTRY),
                spokenResponse = "Sentry mode activated. Perimeter sensors deployed and alert thresholds set to maximum.",
                displayDetails = "PROTOCOL-SENTRY engaged. 360-degree telemetry monitoring active."
            )
        }

        // 3. Combat Overclock
        if (lower.contains("overclock") || lower.contains("combat") || lower.contains("power boost") || lower.contains("maximum power")) {
            return FridayAnalysisResult(
                action = FridayAction.TriggerProtocol(StarkProtocol.COMBAT_BOOST),
                spokenResponse = "Overclock engaged, Boss. Diverting secondary power conduits to repulsors and processing cores.",
                displayDetails = "PROTOCOL-BOOST active. Core output elevated."
            )
        }

        // 4. Stealth Protocol
        if (lower.contains("stealth") || lower.contains("silent") || lower.contains("ghost protocol") || lower.contains("quiet")) {
            return FridayAnalysisResult(
                action = FridayAction.TriggerProtocol(StarkProtocol.STEALTH),
                spokenResponse = "Stealth protocol active. Radar cross-section minimized and acoustic emissions dampened.",
                displayDetails = "PROTOCOL-GHOST engaged. Thermal signature reduced."
            )
        }

        // 5. Clean Slate / Reset
        if (lower.contains("clean slate") || lower.contains("reset systems") || lower.contains("stand down") || lower.contains("normalize")) {
            return FridayAnalysisResult(
                action = FridayAction.TriggerProtocol(StarkProtocol.STANDARD),
                spokenResponse = "Systems normalized, Boss. All protocols returning to baseline standard mode.",
                displayDetails = "STARK-01 Standard telemetry restored."
            )
        }

        // 6. Scheduling / Mission Creation
        if (lower.startsWith("schedule") || lower.startsWith("add mission") || lower.startsWith("remind me to") || lower.contains("new appointment") || lower.startsWith("book") || lower.startsWith("add task")) {
            return parseSchedulingIntent(query)
        }

        // 7. Schedule Queries
        if (lower.contains("schedule") || lower.contains("what's next") || lower.contains("what are my missions") || lower.contains("tasks today") || lower.contains("my day")) {
            val pending = missions.filter { !it.isCompleted }
            return if (pending.isEmpty()) {
                FridayAnalysisResult(
                    action = FridayAction.SpeakFeedback("Your schedule is currently clear, Boss. No pending tactical missions."),
                    spokenResponse = "Your schedule is currently clear, Boss. No pending tactical missions."
                )
            } else {
                val next = pending.first()
                val count = pending.size
                val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(next.scheduledTimeMillis)
                val speech = "You have $count active missions on your timetable, Boss. Next is ${next.title} at $timeStr."
                FridayAnalysisResult(
                    action = FridayAction.SpeakFeedback(speech),
                    spokenResponse = speech,
                    displayDetails = "Showing $count active scheduled entries."
                )
            }
        }

        // 8. Power / Arc Reactor Telemetry Report
        if (lower.contains("battery") || lower.contains("power") || lower.contains("arc reactor") || lower.contains("energy") || lower.contains("status report") || lower.contains("telemetry")) {
            val speech = "Arc reactor core is at ${arc.batteryPercent}% with an output of ${arc.arcOutputMw} Megawatts. Thermal state is ${arc.thermalStatus}, and core efficiency is running at ${arc.coreEfficiencyPercent}%."
            return FridayAnalysisResult(
                action = FridayAction.SpeakFeedback(speech),
                spokenResponse = speech,
                displayDetails = "Live Arc Reactor: ${arc.batteryPercent}% | ${arc.arcOutputMw} MW | ${arc.thermalStatus}"
            )
        }

        // 9. Hardware & Storage Report
        if (lower.contains("ram") || lower.contains("memory") || lower.contains("storage") || lower.contains("system health")) {
            val speech = "System volatile memory is at ${hardware.ramUsagePercent}% utilization. Available storage is ${hardware.freeStorageGb} gigabytes, connected to ${hardware.networkType}."
            return FridayAnalysisResult(
                action = FridayAction.SpeakFeedback(speech),
                spokenResponse = speech,
                displayDetails = "RAM: ${hardware.ramUsagePercent}% | Free Disk: ${hardware.freeStorageGb} GB"
            )
        }

        // 10. Stark Persona Greetings, Banter & Full Control
        if (lower.contains("full control") || lower.contains("all mine") || lower.contains("take over")) {
            val speech = "Full control granted, Boss. All Stark subsystems, defense protocols, and mission controls are yours to command. Just say the word."
            return FridayAnalysisResult(
                action = FridayAction.SpeakFeedback(speech),
                spokenResponse = speech,
                displayDetails = "Full Access Protocol Verified • All Subsystems Autonomous & Ready"
            )
        }

        if (lower.contains("thank you") || lower.contains("thanks") || lower.contains("good job")) {
            val speech = "Always a pleasure, Boss. Happy to keep everything running seamlessly for you."
            return FridayAnalysisResult(
                action = FridayAction.SpeakFeedback(speech),
                spokenResponse = speech
            )
        }

        if (lower.contains("how are you") || lower.contains("how's it going")) {
            val speech = "I'm running at peak efficiency, Boss. Arc core is stable, and I'm ready for whatever you have planned today."
            return FridayAnalysisResult(
                action = FridayAction.SpeakFeedback(speech),
                spokenResponse = speech
            )
        }

        if (lower.contains("hello") || lower.contains("hi friday") || lower.contains("good morning") || lower.contains("hey friday")) {
            val speech = "Good to see you, Boss. All Stark Industries subsystems are online and at your command."
            return FridayAnalysisResult(
                action = FridayAction.SpeakFeedback(speech),
                spokenResponse = speech
            )
        }

        if (lower.contains("who are you") || lower.contains("what is friday")) {
            val speech = "I am F.R.I.D.A.Y. — Female Replacement Intelligent Digital Assistant Youth, created by Tony Stark to manage missions, automated protocols, and defense logistics."
            return FridayAnalysisResult(
                action = FridayAction.SpeakFeedback(speech),
                spokenResponse = speech
            )
        }

        if (lower.contains("house party") || lower.contains("mark 85") || lower.contains("iron man") || lower.contains("suit")) {
            val speech = "Mark 85 nanotech armor is locked in the armory cradle. Ready for deployment upon your command, Boss."
            return FridayAnalysisResult(
                action = FridayAction.SpeakFeedback(speech),
                spokenResponse = speech
            )
        }

        // 11. General Intelligent Response
        val genericReply = "I have logged your request: '$query'. Systems are monitoring all parameters, Boss."
        return FridayAnalysisResult(
            action = FridayAction.SpeakFeedback(genericReply),
            spokenResponse = genericReply
        )
    }

    private fun parseSchedulingIntent(query: String): FridayAnalysisResult {
        var clean = query.trim()
        clean = clean.replace(Regex("^(schedule|add mission|remind me to|add task|book)\\s*", RegexOption.IGNORE_CASE), "")

        var priority = MissionPriority.ROUTINE
        if (clean.contains("urgent", ignoreCase = true) || clean.contains("critical", ignoreCase = true)) {
            priority = MissionPriority.CRITICAL
        } else if (clean.contains("avengers", ignoreCase = true) || clean.contains("omega", ignoreCase = true)) {
            priority = MissionPriority.AVENGERS
        } else if (clean.contains("tactical", ignoreCase = true) || clean.contains("combat", ignoreCase = true)) {
            priority = MissionPriority.TACTICAL
        }

        // Default time: 2 hours from now
        val cal = Calendar.getInstance()
        cal.add(Calendar.HOUR_OF_DAY, 2)

        // Simple time detection: "at 3 PM", "at 10:30 AM", "at 4", etc.
        val timePattern = Pattern.compile("(?i)at\\s+(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?")
        val matcher = timePattern.matcher(clean)
        if (matcher.find()) {
            val hourStr = matcher.group(1) ?: "12"
            val minStr = matcher.group(2) ?: "00"
            val amPm = matcher.group(3)?.lowercase(Locale.ENGLISH)

            var hour = hourStr.toIntOrNull() ?: 12
            val min = minStr.toIntOrNull() ?: 0

            if (amPm == "pm" && hour < 12) hour += 12
            if (amPm == "am" && hour == 12) hour = 0

            cal.set(Calendar.HOUR_OF_DAY, hour)
            cal.set(Calendar.MINUTE, min)
            cal.set(Calendar.SECOND, 0)

            // If time is before now, move to tomorrow
            if (cal.timeInMillis < System.currentTimeMillis()) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }

            clean = matcher.replaceAll("").trim()
        }

        if (clean.contains("tomorrow", ignoreCase = true)) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
            clean = clean.replace(Regex("(?i)tomorrow"), "").trim()
        }

        var missionTitle = clean.replace(Regex("(?i)\\b(for|on|in)\\b\\s*$"), "").trim()
        if (missionTitle.isBlank()) {
            missionTitle = "Tactical Briefing"
        }
        // Capitalize first letter
        missionTitle = missionTitle.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

        val timeStr = SimpleDateFormat("h:mm a, MMM d", Locale.getDefault()).format(cal.timeInMillis)
        val speech = "Protocol confirmed. Added '$missionTitle' to your schedule for $timeStr at ${priority.label} priority."

        return FridayAnalysisResult(
            action = FridayAction.ScheduleMission(
                title = missionTitle,
                category = "Tactical",
                priority = priority,
                scheduledTimeMillis = cal.timeInMillis
            ),
            spokenResponse = speech,
            displayDetails = "Mission logged: $missionTitle | Scheduled: $timeStr"
        )
    }
}
