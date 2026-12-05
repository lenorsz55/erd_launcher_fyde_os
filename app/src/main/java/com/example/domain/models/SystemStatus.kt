package com.example.domain.models

data class SystemStatus(
    val deviceModel: String,
    val androidVersion: String,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val wifiConnected: Boolean,
    val bluetoothEnabled: Boolean,
    val ramUsedMb: Long,
    val ramTotalMb: Long,
    val storageUsedGb: Float,
    val storageTotalGb: Float,
)
