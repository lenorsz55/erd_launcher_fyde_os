package com.example.core.common

import android.content.Context
import androidx.room.Room
import com.example.data.applications.AndroidPackageAppRepository
import com.example.data.local.ErdLauncherDatabase
import com.example.data.settings.DataStorePreferencesRepository
import com.example.data.weather.WeatherRepository
import com.example.data.widgets.LauncherAppWidgetHostManager

/**
 * Lightweight singleton service locator providing constructor-injected repositories.
 */
class ErdLauncherContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: ErdLauncherDatabase by lazy {
        Room.databaseBuilder(
            appContext,
            ErdLauncherDatabase::class.java,
            "erd_launcher.db",
        ).build()
    }

    val preferencesRepository: DataStorePreferencesRepository by lazy {
        DataStorePreferencesRepository(appContext)
    }

    val appRepository: AndroidPackageAppRepository by lazy {
        AndroidPackageAppRepository(
            context = appContext,
            appMetaDao = database.appMetaDao(),
        )
    }

    val widgetHostManager: LauncherAppWidgetHostManager by lazy {
        LauncherAppWidgetHostManager(
            context = appContext,
            contentDao = database.launcherContentDao(),
        )
    }

    val weatherRepository: WeatherRepository by lazy {
        WeatherRepository()
    }

    companion object {
        @Volatile
        private var INSTANCE: ErdLauncherContainer? = null

        fun getInstance(context: Context): ErdLauncherContainer {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ErdLauncherContainer(context).also { INSTANCE = it }
            }
        }
    }
}
