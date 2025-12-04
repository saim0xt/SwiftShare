package com.swiftshare.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transfer_history")
data class TransferHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fileName: String,
    val fileSize: Long,
    val filePath: String,
    val isSent: Boolean,
    val isSuccess: Boolean,
    val deviceName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val transferSpeed: Double = 0.0 // in MB/s
)
