package com.example.data.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SecureHubDao {
    // === DEVICES ===
    @Query("SELECT * FROM devices ORDER BY name ASC")
    fun getAllDevices(): Flow<List<DeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: DeviceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevices(devices: List<DeviceEntity>)

    @Delete
    suspend fun deleteDevice(device: DeviceEntity)

    @Query("UPDATE devices SET status = :status, lastActiveTime = :lastActive WHERE id = :deviceId")
    suspend fun updateDeviceStatus(deviceId: String, status: String, lastActive: Long)

    @Query("UPDATE devices SET location = :location WHERE id = :deviceId")
    suspend fun updateDeviceLocation(deviceId: String, location: String)

    @Query("UPDATE devices SET batteryPercent = :battery WHERE id = :deviceId")
    suspend fun updateDeviceBattery(deviceId: String, battery: Int)

    // === LOGS ===
    @Query("SELECT * FROM logs ORDER BY timestamp DESC LIMIT 100")
    fun getAllLogs(): Flow<List<LogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: LogEntity)

    @Query("DELETE FROM logs")
    suspend fun clearLogs()

    // === FILES ===
    @Query("SELECT * FROM secure_files ORDER BY timestamp DESC")
    fun getAllFiles(): Flow<List<FileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: FileEntity)

    @Delete
    suspend fun deleteFile(file: FileEntity)

    @Query("DELETE FROM secure_files WHERE id = :id")
    suspend fun deleteFileById(id: Int)

    @Query("UPDATE secure_files SET isEncrypted = :isEncrypted WHERE id = :id")
    suspend fun updateFileEncryption(id: Int, isEncrypted: Boolean)
}

@Database(
    entities = [DeviceEntity::class, LogEntity::class, FileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun secureHubDao(): SecureHubDao
}
