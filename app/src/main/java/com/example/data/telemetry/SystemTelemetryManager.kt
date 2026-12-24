package com.example.data.telemetry

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

data class ArcReactorTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val batteryTempCelsius: Float = 28.5f,
    val batteryVoltageMv: Int = 4150,
    val arcOutputMw: Float = 3.2f, // Simulated Megawatts
    val coreEfficiencyPercent: Int = 98,
    val thermalStatus: String = "OPTIMAL"
)

data class HardwareTelemetry(
    val totalRamMb: Long = 0,
    val usedRamMb: Long = 0,
    val ramUsagePercent: Int = 0,
    val totalStorageGb: Float = 0f,
    val freeStorageGb: Float = 0f,
    val storageUsagePercent: Int = 0,
    val networkType: String = "Wi-Fi Uplink",
    val isOnline: Boolean = true
)

enum class StarkProtocol(val title: String, val code: String, val description: String) {
    STANDARD("Standard Operating Mode", "STARK-01", "All baseline subsystems nominal"),
    SENTRY("Sentry Defense Mode", "PROTOCOL-SENTRY", "Active perimeter monitoring & sensor watch"),
    COMBAT_BOOST("Mark Combat Overclock", "PROTOCOL-BOOST", "Repulsor capacitors & CPU hyper-thread engaged"),
    STEALTH("Stealth Mode", "PROTOCOL-GHOST", "Low thermal signature, silent telemetry"),
    DIAGNOSTICS("Diagnostic Scan", "PROTOCOL-SCAN", "Full system deep hardware integrity sweep")
}

data class DiagnosticStep(
    val stepName: String,
    val isCompleted: Boolean,
    val detail: String
)

class SystemTelemetryManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var telemetryJob: Job? = null

    private val _arcTelemetry = MutableStateFlow(ArcReactorTelemetry())
    val arcTelemetry: StateFlow<ArcReactorTelemetry> = _arcTelemetry.asStateFlow()

    private val _hardwareTelemetry = MutableStateFlow(HardwareTelemetry())
    val hardwareTelemetry: StateFlow<HardwareTelemetry> = _hardwareTelemetry.asStateFlow()

    private val _activeProtocol = MutableStateFlow(StarkProtocol.STANDARD)
    val activeProtocol: StateFlow<StarkProtocol> = _activeProtocol.asStateFlow()

    private val _diagnosticProgress = MutableStateFlow(0f)
    val diagnosticProgress: StateFlow<Float> = _diagnosticProgress.asStateFlow()

    private val _diagnosticSteps = MutableStateFlow<List<DiagnosticStep>>(emptyList())
    val diagnosticSteps: StateFlow<List<DiagnosticStep>> = _diagnosticSteps.asStateFlow()

    private val _isDiagnosticRunning = MutableStateFlow(false)
    val isDiagnosticRunning: StateFlow<Boolean> = _isDiagnosticRunning.asStateFlow()

    private var batteryReceiver: BroadcastReceiver? = null

    init {
        registerBatteryReceiver()
        startTelemetryLoop()
    }

    private fun registerBatteryReceiver() {
        batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.let { updateBatteryData(it) }
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(batteryReceiver, filter)
    }

    private fun updateBatteryData(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val batteryPct = if (level >= 0 && scale > 0) ((level / scale.toFloat()) * 100).toInt() else 85

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f
        val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4000)

        val thermalStatus = when {
            temp > 42f -> "CRITICAL HEAT"
            temp > 35f -> "ELEVATED"
            else -> "OPTIMAL"
        }

        val arcOutput = (batteryPct * 0.04f + if (isCharging) 1.2f else 0.4f)
        val efficiency = (94 + (batteryPct % 6)).coerceIn(90, 99)

        _arcTelemetry.value = ArcReactorTelemetry(
            batteryPercent = batteryPct,
            isCharging = isCharging,
            batteryTempCelsius = if (temp > 0f) temp else 28.5f,
            batteryVoltageMv = voltage,
            arcOutputMw = String.format(Locale.US, "%.1f", arcOutput).toFloat(),
            coreEfficiencyPercent = efficiency,
            thermalStatus = thermalStatus
        )
    }

    private fun startTelemetryLoop() {
        telemetryJob?.cancel()
        telemetryJob = scope.launch {
            while (isActive) {
                readHardwareMetrics()
                delay(3000)
            }
        }
    }

    private fun readHardwareMetrics() {
        // Read RAM
        val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actManager?.getMemoryInfo(memInfo)

        val totalRamMb = memInfo.totalMem / (1024 * 1024)
        val availRamMb = memInfo.availMem / (1024 * 1024)
        val usedRamMb = (totalRamMb - availRamMb).coerceAtLeast(0)
        val ramPercent = if (totalRamMb > 0) ((usedRamMb.toFloat() / totalRamMb) * 100).toInt() else 45

        // Read Storage
        val path: File = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        val blockSize = stat.blockSizeLong
        val totalBlocks = stat.blockCountLong
        val availBlocks = stat.availableBlocksLong

        val totalStorageGb = (totalBlocks * blockSize) / (1024f * 1024f * 1024f)
        val freeStorageGb = (availBlocks * blockSize) / (1024f * 1024f * 1024f)
        val usedStorageGb = totalStorageGb - freeStorageGb
        val storagePercent = if (totalStorageGb > 0f) ((usedStorageGb / totalStorageGb) * 100).toInt() else 50

        // Read Network
        val connManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = connManager?.activeNetwork
        val caps = connManager?.getNetworkCapabilities(activeNetwork)

        val isOnline = caps != null && (
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        )

        val netType = when {
            caps == null -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Stark Lab High-Speed Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular Satellite Uplink"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Stark Tower Fiber LAN"
            else -> "Tactical Uplink Connected"
        }

        _hardwareTelemetry.value = HardwareTelemetry(
            totalRamMb = totalRamMb,
            usedRamMb = usedRamMb,
            ramUsagePercent = ramPercent,
            totalStorageGb = String.format(Locale.US, "%.1f", totalStorageGb).toFloat(),
            freeStorageGb = String.format(Locale.US, "%.1f", freeStorageGb).toFloat(),
            storageUsagePercent = storagePercent,
            networkType = netType,
            isOnline = isOnline
        )
    }

    fun triggerProtocol(protocol: StarkProtocol) {
        _activeProtocol.value = protocol
        vibrateFeedback(if (protocol == StarkProtocol.SENTRY || protocol == StarkProtocol.COMBAT_BOOST) 200 else 60)
    }

    suspend fun runDiagnosticsSweep(onStepUpdated: (String) -> Unit): String {
        _isDiagnosticRunning.value = true
        _diagnosticProgress.value = 0f
        _activeProtocol.value = StarkProtocol.DIAGNOSTICS

        val steps = mutableListOf(
            DiagnosticStep("Arc Reactor Core Alignment", false, "Calibrating magnetic confinement rings"),
            DiagnosticStep("Volatile Memory Allocation", false, "Scanning L1/L2 cache and buffer pools"),
            DiagnosticStep("Nanotech Suit Storage Integrity", false, "Checking flash sectors and firmware checksums"),
            DiagnosticStep("Tactical Uplink & Sentry Grid", false, "Pinging orbital satellite link and defense node")
        )
        _diagnosticSteps.value = steps

        for (i in steps.indices) {
            onStepUpdated(steps[i].stepName)
            delay(1200)
            steps[i] = steps[i].copy(isCompleted = true, detail = "Passed • 100% nominal")
            _diagnosticSteps.value = steps.toList()
            _diagnosticProgress.value = (i + 1) / steps.size.toFloat()
            vibrateFeedback(40)
        }

        _isDiagnosticRunning.value = false
        _activeProtocol.value = StarkProtocol.STANDARD
        return "All systems operational. Arc reactor output stable at ${_arcTelemetry.value.arcOutputMw} Megawatts. Zero anomalies detected, Boss."
    }

    private fun vibrateFeedback(durationMs: Long) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    android.os.VibrationEffect.createOneShot(durationMs, android.os.VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {}
    }

    fun cleanUp() {
        telemetryJob?.cancel()
        batteryReceiver?.let {
            try {
                context.unregisterReceiver(it)
            } catch (_: Exception) {}
        }
    }
}
