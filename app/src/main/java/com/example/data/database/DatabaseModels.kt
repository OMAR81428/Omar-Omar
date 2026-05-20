package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val status: String,
    val location: String,
    val type: String,
    val batteryPercent: Int,
    val lastActiveTime: Long
)

@Entity(tableName = "logs")
data class LogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val tag: String,
    val message: String
)

@Entity(tableName = "secure_files")
data class FileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val size: String,
    val path: String,
    val isEncrypted: Boolean = false,
    val isZip: Boolean = false,
    val sourceDevice: String = "Local", // "Local" or Remote Device ID
    val timestamp: Long = System.currentTimeMillis()
)
