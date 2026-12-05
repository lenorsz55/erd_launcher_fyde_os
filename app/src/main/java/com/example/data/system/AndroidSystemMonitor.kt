package com.example.data.system

import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Location
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.example.core.permissions.PermissionManager
import com.example.domain.models.SystemStatus

/**
 * Reads genuine Android device telemetry without fabricated metrics.
 */
object AndroidSystemMonitor {

    fun captureSystemStatus(context: Context): SystemStatus {
        val batteryStatus = readBattery(context)
        val ramInfo = readRam(context)
        val storageInfo = readStorage()
        val wifiConnected = isWifiConnected(context)
        val bluetoothEnabled = isBluetoothEnabled(context)

        val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = Build.MODEL
        val displayModel = if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model"
        }

        return SystemStatus(
            deviceModel = displayModel,
            androidVersion = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
            batteryLevel = batteryStatus.first,
            isCharging = batteryStatus.second,
            wifiConnected = wifiConnected,
            bluetoothEnabled = bluetoothEnabled,
            ramUsedMb = ramInfo.first,
            ramTotalMb = ramInfo.second,
            storageUsedGb = storageInfo.first,
            storageTotalGb = storageInfo.second,
        )
    }

    private fun readBattery(context: Context): Pair<Int, Boolean> {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return pct to charging
    }

    private fun readRam(context: Context): Pair<Long, Long> {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return 0L to 0L
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val totalMb = memInfo.totalMem / (1024L * 1024L)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        return usedMb to totalMb
    }

    private fun readStorage(): Pair<Float, Float> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.totalBytes
            val availBytes = stat.availableBytes
            val usedBytes = (totalBytes - availBytes).coerceAtLeast(0L)
            val gbDivisor = 1024f * 1024f * 1024f
            (usedBytes / gbDivisor) to (totalBytes / gbDivisor)
        } catch (_: Exception) {
            0f to 0f
        }
    }

    private fun isWifiConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    private fun isBluetoothEnabled(context: Context): Boolean {
        return try {
            if (!PermissionManager.hasBluetoothConnectPermission(context) &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            ) {
                // On API 31+, adapter.isEnabled doesn't require BLUETOOTH_CONNECT on most builds,
                // guard defensively in case OEM enforces it.
                val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
                manager?.adapter?.isEnabled == true
            } else {
                val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
                manager?.adapter?.isEnabled == true
            }
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    @Suppress("MissingPermission")
    fun getBestLastKnownLocation(context: Context): Location? {
        if (!PermissionManager.hasCoarseLocationPermission(context)) return null
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return null
            lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
        } catch (_: Exception) {
            null
        }
    }
}
