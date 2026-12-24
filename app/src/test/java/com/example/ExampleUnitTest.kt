package com.example

import com.example.data.ai.FridayAction
import com.example.data.ai.FridayIntelligence
import com.example.data.local.MissionPriority
import com.example.data.telemetry.ArcReactorTelemetry
import com.example.data.telemetry.HardwareTelemetry
import com.example.data.telemetry.StarkProtocol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  private val intelligence = FridayIntelligence()
  private val arc = ArcReactorTelemetry()
  private val hardware = HardwareTelemetry()

  @Test
  fun testDiagnosticsCommand() {
    val result = intelligence.processCommand("Friday, run diagnostic scan", arc, hardware, emptyList())
    assertEquals(FridayAction.RunDiagnostics, result.action)
    assertTrue(result.spokenResponse.contains("diagnostic sweep", ignoreCase = true))
  }

  @Test
  fun testSentryProtocolCommand() {
    val result = intelligence.processCommand("Activate sentry mode", arc, hardware, emptyList())
    assertEquals(FridayAction.TriggerProtocol(StarkProtocol.SENTRY), result.action)
    assertTrue(result.spokenResponse.contains("Sentry mode activated", ignoreCase = true))
  }

  @Test
  fun testSchedulingIntent() {
    val result = intelligence.processCommand("Schedule Avengers briefing tomorrow at 3 PM", arc, hardware, emptyList())
    assertTrue(result.action is FridayAction.ScheduleMission)
    val action = result.action as FridayAction.ScheduleMission
    assertTrue(action.title.contains("Avengers briefing", ignoreCase = true))
    assertEquals(MissionPriority.AVENGERS, action.priority)
  }
}
