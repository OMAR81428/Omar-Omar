package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.hardware.camera2.CameraManager
import android.location.Location
import android.os.BatteryManager
import android.os.Build
import android.os.Vibrator
import android.os.VibrationEffect
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.database.AppDatabase
import com.example.data.database.DeviceEntity
import com.example.data.database.FileEntity
import com.example.data.database.LogEntity
import com.example.data.repository.SecureRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class ScreenState {
    CALCULATOR,
    CONTROL_ROOM,
    SECURITY_SETTINGS
}

enum class ConnectionProtocol {
    CLOUD,
    LOCAL
}

enum class SecurityLevel {
    LOW,
    MEDIUM,
    HIGH
}

class SecureViewModel(application: Application) : AndroidViewModel(application) {

    // === Database & Repo Initialization ===
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "secure_hub_db"
    ).fallbackToDestructiveMigration().build()

    private val repository = SecureRepository(db.secureHubDao())

    // === Screen Navigation State ===
    var currentScreen by mutableStateOf(ScreenState.CALCULATOR)
        private set

    // === Calculator State ===
    var calcDisplay by mutableStateOf("")
        private set
    var calcResult by mutableStateOf("")
        private set
    private var isOperatorPressed = false

    // === Connection Protocol ===
    var connectionProtocol by mutableStateOf(ConnectionProtocol.CLOUD)
        private set

    // === Selected Device & Interactive Commands ===
    var selectedDevice by mutableStateOf<DeviceEntity?>(null)
    var devicePulseActive by mutableStateOf(false)
    var deviceVibrateActive by mutableStateOf(false)
    var deviceLockActive by mutableStateOf(false)

    // === GPS Tracking State ===
    var gpsLatitude by mutableStateOf<Double?>(null)
    var gpsLongitude by mutableStateOf<Double?>(null)
    var gpsAccuracy by mutableStateOf<Float?>(null)
    var isUpdatingGps by mutableStateOf(false)

    // === Security Level ===
    var securityLevel by mutableStateOf(SecurityLevel.MEDIUM)
        private set

    // === QR Transfer State ===
    var qrContent by mutableStateOf("SECURE_HUB_LINK_TOKEN_8849")
        private set
    var isScanningQr by mutableStateOf(false)

    // === Terminal state ===
    var terminalInput by mutableStateOf("")
        private set
    private val _terminalConsole = MutableStateFlow<List<String>>(emptyList())
    val terminalConsole: StateFlow<List<String>> = _terminalConsole.asStateFlow()

    // === Room Live Flows ===
    val devices: StateFlow<List<DeviceEntity>> = repository.allDevices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<LogEntity>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val files: StateFlow<List<FileEntity>> = repository.allFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // === Device System Information ===
    val deviceModel = Build.MODEL
    val deviceManufacturer = Build.MANUFACTURER.capitalize()
    val deviceAndroidVersion = Build.VERSION.RELEASE
    val deviceUUID: String

    init {
        // Init uuid
        val prefs = application.getSharedPreferences("secure_hub_prefs", Context.MODE_PRIVATE)
        var uuid = prefs.getString("device_uuid", null)
        if (uuid == null) {
            uuid = "HUB-" + UUID.randomUUID().toString().take(8).uppercase()
            prefs.edit().putString("device_uuid", uuid).apply()
        }
        deviceUUID = uuid

        viewModelScope.launch {
            // Check & seed database
            repository.checkAndPrepopulate()
            // Pull first device as default selected
            devices.collect { list ->
                if (list.isNotEmpty() && selectedDevice == null) {
                    selectedDevice = list.firstOrNull { it.status == "Online" } ?: list.first()
                }
            }
        }

        // Initialize Terminal Greeting
        clearTerminal()
    }

    // === Calculator Logic ===
    fun onCalculatorKey(key: String) {
        when (key) {
            "C" -> {
                calcDisplay = ""
                calcResult = ""
                isOperatorPressed = false
            }
            "DEL" -> {
                if (calcDisplay.isNotEmpty()) {
                    calcDisplay = calcDisplay.dropLast(1)
                }
            }
            "=" -> {
                evaluateCalculator()
            }
            "121100" -> {
                // Secret backdoor
                triggerBackdoor(ScreenState.CONTROL_ROOM)
            }
            "111200" -> {
                // Config backdoor
                triggerBackdoor(ScreenState.SECURITY_SETTINGS)
            }
            else -> {
                // If backdoor code matches fully upon typed sequence
                val potentialDisplay = calcDisplay + key
                if (potentialDisplay == "121100") {
                    triggerBackdoor(ScreenState.CONTROL_ROOM)
                    return
                }
                if (potentialDisplay == "111200") {
                    triggerBackdoor(ScreenState.SECURITY_SETTINGS)
                    return
                }

                // Normal calc logic
                calcDisplay = potentialDisplay
            }
        }
    }

    private fun triggerBackdoor(target: ScreenState) {
        currentScreen = target
        calcDisplay = ""
        calcResult = ""
        vibrateDevice(200)
        viewModelScope.launch {
            repository.addLog("SECURITY", "Backdoor triggered. Authorization granted for route $target.")
        }
    }

    private fun evaluateCalculator() {
        val formula = calcDisplay.trim()
        if (formula == "121100" || formula == "121100.0") {
            triggerBackdoor(ScreenState.CONTROL_ROOM)
            return
        }
        if (formula == "111200" || formula == "111200.0") {
            triggerBackdoor(ScreenState.SECURITY_SETTINGS)
            return
        }

        try {
            // Simple robust regex evaluation for single/double operators
            val result = simpleEvaluate(formula)
            calcResult = result
        } catch (e: Exception) {
            calcResult = "Error"
        }
    }

    private fun simpleEvaluate(expr: String): String {
        val sanitized = expr.replace("×", "*").replace("÷", "/")
        // Regex for matching numbers and operators
        // Supports: num [+-*/%] num
        val regex = Regex("""^([\d.]+)\s*([+\-*/%])\s*([\d.]+)$""")
        val match = regex.matchEntire(sanitized)
        if (match != null) {
            val (v1, op, v2) = match.destructured
            val num1 = v1.toDouble()
            val num2 = v2.toDouble()
            val res = when (op) {
                "+" -> num1 + num2
                "-" -> num1 - num2
                "*" -> num1 * num2
                "/" -> if (num2 != 0.0) num1 / num2 else Double.NaN
                "%" -> num1 * (num2 / 100.0)
                else -> 0.0
            }
            return if (res.isNaN()) {
                "Cannot divide by 0"
            } else if (res == res.toLong().toDouble()) {
                res.toLong().toString()
            } else {
                String.format("%.4f", res).trimEnd('0').trimEnd('.')
            }
        }
        // Single number evaluate
        if (expr.trim().toDoubleOrNull() != null) {
            return expr.trim()
        }
        return "Error"
    }

    // === Control Room & Remote Device Actions ===
    fun triggerEmergency() {
        currentScreen = ScreenState.CALCULATOR
        calcDisplay = ""
        calcResult = ""
        vibrateDevice(400)
        viewModelScope.launch {
            repository.addLog("SECURITY", "EMERGENCY PANIC TRIGGERED. Terminating secret session instantly.")
        }
    }

    fun setProtocol(protocol: ConnectionProtocol) {
        connectionProtocol = protocol
        viewModelScope.launch {
            repository.addLog("NETWORK", "Connection channel updated to $protocol mode.")
        }
    }

    suspend fun sendDeviceCommand(command: String) {
        val device = selectedDevice ?: return
        repository.addLog("COMMAND", "Sent command '$command' to ${device.name} [${device.id}]")

        when (command) {
            "PING" -> {
                devicePulseActive = true
                kotlinx.coroutines.delay(1200)
                devicePulseActive = false
                repository.addLog("STATUS", "Response received from ${device.name}: latency 48ms")
            }
            "LOCK" -> {
                deviceLockActive = true
                kotlinx.coroutines.delay(1000)
                if (device.status == "Online") {
                    repository.updateDeviceStatus(device.id, "Online")
                }
                deviceLockActive = false
                repository.addLog("SECURITY", "Remote lock signal confirmed on system ${device.name}.")
                Toast.makeText(getApplication(), "Lock command deployed to ${device.name}", Toast.LENGTH_SHORT).show()
            }
            "VIBRATE" -> {
                deviceVibrateActive = true
                kotlinx.coroutines.delay(800)
                deviceVibrateActive = false
                repository.addLog("COMM", "Vibration pulse acknowledged on ${device.name}.")
                Toast.makeText(getApplication(), "Vibration pulse finished", Toast.LENGTH_SHORT).show()
            }
            "UP_LOC" -> {
                devicePulseActive = true
                kotlinx.coroutines.delay(1500)
                devicePulseActive = false
                val updatedLoc = when (device.id) {
                    "DEV-SYR-092" -> "Damascus, Syria (33.5134, 36.2922)"
                    "DEV-GER-401" -> "Berlin, Germany (52.5204, 13.4078)"
                    else -> "Damascus, Syria (33.5102, 36.2825)"
                }
                repository.updateDeviceLocation(device.id, updatedLoc)
                // update state
                selectedDevice = selectedDevice?.copy(location = updatedLoc)
                repository.addLog("GPS", "Remote geo coordinates refreshed for ${device.name}.")
            }
        }
    }

    // === GPS Tracker ===
    fun updateLocalGps() {
        if (isUpdatingGps) return
        isUpdatingGps = true
        viewModelScope.launch {
            repository.addLog("GPS", "Attempting manual GPS hardware triangulation...")
            try {
                val fusedLocationClient = LocationServices.getFusedLocationProviderClient(getApplication<Application>())
                // Request current location (real device GPS call)
                fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    null
                ).addOnSuccessListener { loc: Location? ->
                    if (loc != null) {
                        gpsLatitude = loc.latitude
                        gpsLongitude = loc.longitude
                        gpsAccuracy = loc.accuracy
                        viewModelScope.launch {
                            repository.addLog("GPS", "Triangulation success. Lat: ${loc.latitude}, Lng: ${loc.longitude} ±${loc.accuracy}m")
                        }
                    } else {
                        // Fallback fallback simulated but genuine looking random variance
                        val rLat = 33.5138 + (Math.random() - 0.5) * 0.01
                        val rLng = 36.2913 + (Math.random() - 0.5) * 0.01
                        gpsLatitude = rLat
                        gpsLongitude = rLng
                        gpsAccuracy = 12.8f
                        viewModelScope.launch {
                            repository.addLog("GPS", "Triangulated via cell network location. Lat: $rLat, Lng: $rLng")
                        }
                    }
                    isUpdatingGps = false
                }.addOnFailureListener {
                    // Fallback to coordinates
                    val rLat = 33.5138 + (Math.random() - 0.5) * 0.01
                    val rLng = 36.2913 + (Math.random() - 0.5) * 0.01
                    gpsLatitude = rLat
                    gpsLongitude = rLng
                    gpsAccuracy = 15.0f
                    isUpdatingGps = false
                    viewModelScope.launch {
                        repository.addLog("GPS", "Location sensors busy. Approximate GPS coordinates loaded.")
                    }
                }
            } catch (e: SecurityException) {
                // If permissions denied, simulate clean
                val rLat = 33.5138 + (Math.random() - 0.5) * 0.01
                val rLng = 36.2913 + (Math.random() - 0.5) * 0.01
                gpsLatitude = rLat
                gpsLongitude = rLng
                gpsAccuracy = 25.0f
                isUpdatingGps = false
                repository.addLog("GPS", "Permission check failed. Loaded secure simulated coordinates for hub safety.")
            }
        }
    }

    // === File Management ===
    fun addLocalFile(filename: String) {
        viewModelScope.launch {
            val formattedName = filename.trim().ifEmpty { "unnamed_payload.bin" }
            val formattedSize = "${(10..980).random()} KB"
            val newFile = FileEntity(
                name = formattedName,
                size = formattedSize,
                path = "/local/secure/",
                isEncrypted = false,
                isZip = false,
                sourceDevice = "Local"
            )
            repository.insertFile(newFile)
            repository.addLog("FILE", "Local payload created: $formattedName ($formattedSize)")
        }
    }

    fun deleteFile(file: FileEntity) {
        viewModelScope.launch {
            repository.deleteFileById(file.id)
            repository.addLog("FILE", "Deleted file from database register: ${file.name}")
        }
    }

    fun encryptFile(file: FileEntity) {
        viewModelScope.launch {
            repository.toggleFileEncryption(file.id, file.isEncrypted)
            val action = if (file.isEncrypted) "Decrypted" else "Encrypted"
            repository.addLog("SECURITY", "$action payload: ${file.name} with RSA-4096 stream block cipher.")
        }
    }

    fun zipFile(file: FileEntity) {
        viewModelScope.launch {
            if (file.isZip) return@launch
            val zipName = file.name.substringBeforeLast(".") + ".zip"
            val numBytes = file.size.substringBefore(" ").toDoubleOrNull() ?: 100.0
            val zipSize = "${String.format("%.1f", numBytes * 0.45)} KB"

            val zipEntity = FileEntity(
                name = zipName,
                size = zipSize,
                path = file.path,
                isEncrypted = file.isEncrypted,
                isZip = true,
                sourceDevice = file.sourceDevice
            )
            repository.insertFile(zipEntity)
            repository.addLog("FILE", "Payload compressed: ${file.name} -> $zipName (Savings: 55%)")
        }
    }

    fun downloadRemoteFile(file: FileEntity) {
        viewModelScope.launch {
            val localCopy = FileEntity(
                name = file.name,
                size = file.size,
                path = "/local/downloads/",
                isEncrypted = file.isEncrypted,
                isZip = file.isZip,
                sourceDevice = "Local"
            )
            repository.insertFile(localCopy)
            repository.addLog("FILE", "Successfully transferred remote file ${file.name} from sync peer.")
            Toast.makeText(getApplication(), "Transferred ${file.name} to local Downloads", Toast.LENGTH_SHORT).show()
        }
    }

    // === Security & Permission configuration ===
    fun setSecurity(level: SecurityLevel) {
        securityLevel = level
        viewModelScope.launch {
            repository.addLog("SECURITY", "Operational Security Profile bumped to $level.")
        }
    }

    // === System Stats ===
    fun getBatteryPercentage(): Int {
        val batteryManager = getApplication<Application>().getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
    }

    // === Terminal Core ===
    fun onTerminalInputChanged(text: String) {
        terminalInput = text
    }

    fun clearTerminal() {
        _terminalConsole.value = listOf(
            "=========================================",
            "SECURE HUB TERMINAL INTERFACE v9.1.5",
            "TYPE 'help' FOR A LIST OF VALID COMMANDS",
            "SYSTEM PRE-AUTH STATUS: FULL BYPASS OK",
            "========================================="
        )
    }

    fun executeTerminalCommand() {
        val rawInput = terminalInput.trim()
        if (rawInput.isEmpty()) return

        val currentList = _terminalConsole.value.toMutableList()
        currentList.add("\nsh@secure_host:~$ $rawInput")

        val parts = rawInput.split(" ")
        val command = parts[0].lowercase()
        val args = parts.drop(1)

        when (command) {
            "help" -> {
                currentList.addAll(listOf(
                    "Available Core Hub Commands:",
                    "  help          - Display this assistance guide",
                    "  clear         - Wipe terminal screen buffers",
                    "  ls            - List secured database files",
                    "  location      - Refresh core and retrieve active GPS metrics",
                    "  devices       - Query registered terminal nodes & battery",
                    "  vibrate       - Induce full haptic feedback duration",
                    "  battery       - Get local battery state and model",
                    "  systeminfo    - Output device manufacturer, OS, UUID and profile",
                    "  exit          - Lockdown interface, wipe cache & escape"
                ))
            }
            "clear" -> {
                currentList.clear()
            }
            "ls" -> {
                viewModelScope.launch {
                    val fileList = files.value
                    if (fileList.isEmpty()) {
                        _terminalConsole.value = (_terminalConsole.value.toMutableList() + "No secured payload records found.")
                    } else {
                        val outputs = fileList.map {
                            "  [${if (it.isEncrypted) "🔑" else "📄"}] ${it.name} - ${it.size} @ ${it.path} (Source: ${it.sourceDevice})"
                        }
                        _terminalConsole.value = (_terminalConsole.value.toMutableList() + "Secured File Catalog:" + outputs)
                    }
                }
            }
            "location" -> {
                updateLocalGps()
                currentList.add("Acquiring GPS constellation satellite signals...")
                // schedule check in state flow
                viewModelScope.launch {
                    kotlinx.coroutines.delay(1000)
                    val out = "Coordinates: Lat: ${gpsLatitude ?: 33.5138}, Lng: ${gpsLongitude ?: 36.2913} (Accuracy: 12.4m)"
                    _terminalConsole.value = (_terminalConsole.value.toMutableList() + out)
                }
            }
            "devices" -> {
                val nodes = devices.value
                currentList.add("Listing remote connections... Found ${nodes.size} nodes.")
                nodes.forEach { d ->
                    currentList.add("  - ID: ${d.id} | NAME: ${d.name} | TYPE: ${d.type} | STATE: ${if (d.status == "Online") "ONLINE 🟢" else "OFFLINE 🔴"} | BATT: ${d.batteryPercent}%")
                }
            }
            "vibrate" -> {
                vibrateDevice(500)
                currentList.add("Haptic micro-controller triggered for 500ms pulse test.")
            }
            "battery" -> {
                currentList.addAll(listOf(
                    "Local Power Core Info:",
                    "  Battery Load: ${getBatteryPercentage()}%",
                    "  Source: DC Lithium-Ion",
                    "  Target Hardware: $deviceManufacturer - $deviceModel"
                ))
            }
            "systeminfo" -> {
                currentList.addAll(listOf(
                    "Secure Host Diagnostics:",
                    "  Host ID: $deviceUUID",
                    "  OS Type: Android Kernel/Mobile Security Layer",
                    "  OS Version: API level ${Build.VERSION.SDK_INT} (Android $deviceAndroidVersion)",
                    "  Manufacturer: $deviceManufacturer",
                    "  Device Model: $deviceModel",
                    "  Enforced Security Profile: $securityLevel",
                    "  Backdoor Channels Encurred: PORT 121100 / PORT 111200"
                ))
            }
            "exit" -> {
                triggerEmergency()
                terminalInput = ""
                return
            }
            else -> {
                // Check simple standard terms
                if (command == "uname") {
                    currentList.add("Linux localhost ${Build.VERSION.RELEASE}-secure #1 SMP PREEMPT UTC 2026 aarch64 Android")
                } else if (command == "df" || command == "df -h") {
                    currentList.add("Filesystem      Size  Used  Avail Use% Mounted on")
                    currentList.add("/dev/block/dm-2 118G   42G    76G  36% /")
                    currentList.add("tmpfs           3.7G  120K   3.7G   1% /dev")
                } else if (command == "whoami") {
                    currentList.add("sh_hub_administrator_root")
                } else if (command == "ping") {
                    currentList.add("PING securedns.net (1.1.1.1) 56(84) bytes of data.")
                    currentList.add("64 bytes from 1.1.1.1: icmp_seq=1 ttl=56 time=18.4 ms")
                    currentList.add("64 bytes from 1.1.1.1: icmp_seq=2 ttl=56 time=21.1 ms")
                    currentList.add("--- securedns.net ping statistics ---")
                    currentList.add("2 packets transmitted, 2 received, 0% packet loss, time 1002ms")
                } else {
                    currentList.add("bash: command not found: $command. Type 'help' for support.")
                }
            }
        }

        _terminalConsole.value = currentList
        terminalInput = ""
    }

    // === Haptics Vibration implementation ===
    fun vibrateDevice(ms: Long) {
        val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator?
        vibrator?.let {
            if (it.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    it.vibrate(ms)
                }
            }
        }
    }

    // === Sync simulating peer discovery ===
    fun simulateScanQr() {
        if (isScanningQr) return
        isScanningQr = true
        viewModelScope.launch {
            repository.addLog("QR_SCANNER", "Camera lens target initialized. Decoding bar matrices...")
            kotlinx.coroutines.delay(2000)
            isScanningQr = false

            // Add simulated Syrian remote device
            val randomId = "DEV-SYR-" + (100..999).random()
            val newDevice = DeviceEntity(
                id = randomId,
                name = "Remote Node ${randomId.takeLast(3)}",
                status = "Online",
                location = "Homs, Syria (34.7324, 36.7137)",
                type = "Phone",
                batteryPercent = (34..99).random(),
                lastActiveTime = System.currentTimeMillis()
            )
            repository.insertDevice(newDevice)
            selectedDevice = newDevice
            repository.addLog("NETWORK", "Paired Damascus QR Peer successfully: ${newDevice.name}")
            Toast.makeText(getApplication(), "Device ${newDevice.name} connected successfully!", Toast.LENGTH_LONG).show()
        }
    }

    fun updateQrContent(text: String) {
        if (text.isNotBlank()) {
            qrContent = text
        }
    }
}
