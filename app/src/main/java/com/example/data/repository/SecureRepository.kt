package com.example.data.repository

import com.example.data.database.DeviceEntity
import com.example.data.database.FileEntity
import com.example.data.database.LogEntity
import com.example.data.database.SecureHubDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SecureRepository(private val dao: SecureHubDao) {

    val allDevices: Flow<List<DeviceEntity>> = dao.getAllDevices()
    val allLogs: Flow<List<LogEntity>> = dao.getAllLogs()
    val allFiles: Flow<List<FileEntity>> = dao.getAllFiles()

    suspend fun insertDevice(device: DeviceEntity) {
        dao.insertDevice(device)
    }

    suspend fun deleteDevice(device: DeviceEntity) {
        dao.deleteDevice(device)
    }

    suspend fun updateDeviceStatus(deviceId: String, status: String) {
        dao.updateDeviceStatus(deviceId, status, System.currentTimeMillis())
    }

    suspend fun updateDeviceLocation(deviceId: String, location: String) {
        dao.updateDeviceLocation(deviceId, location)
    }

    suspend fun updateDeviceBattery(deviceId: String, battery: Int) {
        dao.updateDeviceBattery(deviceId, battery)
    }

    suspend fun addLog(tag: String, message: String) {
        val log = LogEntity(tag = tag, message = message)
        dao.insertLog(log)
    }

    suspend fun clearLogs() {
        dao.clearLogs()
    }

    suspend fun insertFile(file: FileEntity) {
        dao.insertFile(file)
    }

    suspend fun deleteFileById(id: Int) {
        dao.deleteFileById(id)
    }

    suspend fun toggleFileEncryption(id: Int, currentStatus: Boolean) {
        dao.updateFileEncryption(id, !currentStatus)
    }

    // Call this during database setup or ViewModel initialization to fill default items if empty.
    suspend fun checkAndPrepopulate() {
        val existingDevices = allDevices.first()
        if (existingDevices.isEmpty()) {
            val defaultDevices = listOf(
                DeviceEntity(
                    id = "DEV-SYR-092",
                    name = "Nexus 9 Syrian Frame",
                    status = "Online",
                    location = "Damascus, Syria (33.5138, 36.2913)",
                    type = "Tablet",
                    batteryPercent = 78,
                    lastActiveTime = System.currentTimeMillis() - 10000
                ),
                DeviceEntity(
                    id = "DEV-GER-401",
                    name = "Workstation Berlin DE",
                    status = "Online",
                    location = "Berlin, Germany (52.5200, 13.4050)",
                    type = "PC",
                    batteryPercent = 100,
                    lastActiveTime = System.currentTimeMillis() - 5000
                ),
                DeviceEntity(
                    id = "DEV-SYR-442",
                    name = "Backup Server Damascus",
                    status = "Offline",
                    location = "Damascus, Syria (33.5102, 36.2825)",
                    type = "Server",
                    batteryPercent = 94,
                    lastActiveTime = System.currentTimeMillis() - 1200000
                )
            )
            dao.insertDevices(defaultDevices)

            val defaultFiles = listOf(
                FileEntity(
                    name = "system_config.cfg",
                    size = "24 KB",
                    path = "/remote/Nexus9/",
                    isEncrypted = false,
                    isZip = false,
                    sourceDevice = "DEV-SYR-092"
                ),
                FileEntity(
                    name = "aerial_backdrop.png",
                    size = "4.2 MB",
                    path = "/remote/BerlinWS/",
                    isEncrypted = false,
                    isZip = false,
                    sourceDevice = "DEV-GER-401"
                ),
                FileEntity(
                    name = "syria_recon_report.pdf",
                    size = "1.8 MB",
                    path = "/remote/DamascusSrv/",
                    isEncrypted = true,
                    isZip = false,
                    sourceDevice = "DEV-SYR-442"
                ),
                FileEntity(
                    name = "encrypted_credentials.key",
                    size = "256 B",
                    path = "/local/secure/",
                    isEncrypted = true,
                    isZip = false,
                    sourceDevice = "Local"
                ),
                FileEntity(
                    name = "traffic_dump_port_80.log",
                    size = "18.3 MB",
                    path = "/local/secure/",
                    isEncrypted = false,
                    isZip = false,
                    sourceDevice = "Local"
                )
            )
            for (file in defaultFiles) {
                dao.insertFile(file)
            }

            addLog("SYSTEM", "Secure Hub Initialized successfully.")
            addLog("SECURITY", "Calculated camouflage mask activated. Waiting for keypass entry.")
            addLog("DEVICES", "Discovered 3 configured paired remote terminals.")
        }
    }
}
