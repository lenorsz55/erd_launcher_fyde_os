package com.example

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.theme.ErdLauncherTheme
import com.example.presentation.home.ErdLauncherRootScreen
import com.example.presentation.home.ErdLauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ErdLauncherViewModel by viewModels()
    private var pendingWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    private lateinit var pickWidgetLauncher: ActivityResultLauncher<Intent>
    private lateinit var configureWidgetLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        configureWidgetLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val widgetId = result.data?.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                pendingWidgetId,
            ) ?: pendingWidgetId

            if (result.resultCode == RESULT_OK && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                viewModel.addAndroidAppWidget(widgetId)
            } else if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                viewModel.widgetHostManager.deallocateWidgetId(widgetId)
            }
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        }

        pickWidgetLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val widgetId = result.data?.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                pendingWidgetId,
            ) ?: pendingWidgetId

            if (result.resultCode == RESULT_OK && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                val info = viewModel.widgetHostManager.getProviderInfo(widgetId)
                if (info?.configure != null) {
                    pendingWidgetId = widgetId
                    val configIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                        component = info.configure
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    }
                    configureWidgetLauncher.launch(configIntent)
                } else {
                    viewModel.addAndroidAppWidget(widgetId)
                    pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                }
            } else {
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    viewModel.widgetHostManager.deallocateWidgetId(widgetId)
                }
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            }
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val prefs = uiState.preferences

            ErdLauncherTheme(
                darkTheme = prefs.darkMode,
                accentPreset = prefs.accentPreset,
                panelAlpha = prefs.panelTransparency,
                fontScaleMultiplier = prefs.fontScale,
                animationMultiplier = prefs.animationSpeed.multiplier,
            ) {
                ErdLauncherRootScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    onLaunchSystemWidgetPicker = ::launchSystemWidgetPicker,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.widgetHostManager.startListening()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshTelemetryNow()
    }

    override fun onStop() {
        super.onStop()
        viewModel.widgetHostManager.stopListening()
    }

    private fun launchSystemWidgetPicker() {
        try {
            val allocatedId = viewModel.widgetHostManager.allocateWidgetId()
            pendingWidgetId = allocatedId
            val pickIntent = viewModel.widgetHostManager.createPickWidgetIntent(allocatedId)
            pickWidgetLauncher.launch(pickIntent)
        } catch (_: Exception) {
            if (pendingWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                viewModel.widgetHostManager.deallocateWidgetId(pendingWidgetId)
                pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            }
            viewModel.showBanner("Sistem widget seçicisi bu cihazda açılamadı.")
        }
    }
}
