package com.example.core.common

import android.content.Context
import android.content.Intent
import android.provider.Settings

/**
 * Opens Android system settings screens safely without requiring root or privileged system permissions.
 */
object SystemIntentHelper {

    fun openHomeSettings(context: Context): Boolean =
        launchSettingsIntent(context, Settings.ACTION_HOME_SETTINGS)

    fun openWifiSettings(context: Context): Boolean =
        launchSettingsIntent(context, Settings.ACTION_WIFI_SETTINGS)

    fun openBluetoothSettings(context: Context): Boolean =
        launchSettingsIntent(context, Settings.ACTION_BLUETOOTH_SETTINGS)

    fun openSoundSettings(context: Context): Boolean =
        launchSettingsIntent(context, Settings.ACTION_SOUND_SETTINGS)

    fun openDisplaySettings(context: Context): Boolean =
        launchSettingsIntent(context, Settings.ACTION_DISPLAY_SETTINGS)

    fun openBatterySettings(context: Context): Boolean =
        launchSettingsIntent(context, Intent.ACTION_POWER_USAGE_SUMMARY)
            || launchSettingsIntent(context, Settings.ACTION_BATTERY_SAVER_SETTINGS)

    fun openStorageSettings(context: Context): Boolean =
        launchSettingsIntent(context, Settings.ACTION_INTERNAL_STORAGE_SETTINGS)

    fun openSystemSettings(context: Context): Boolean =
        launchSettingsIntent(context, Settings.ACTION_SETTINGS)

    private fun launchSettingsIntent(context: Context, action: String): Boolean {
        return try {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                false
            }
        }
    }
}
