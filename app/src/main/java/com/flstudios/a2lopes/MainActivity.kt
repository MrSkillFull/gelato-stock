package com.flstudios.a2lopes

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flstudios.a2lopes.domain.model.AppThemeMode
import com.flstudios.a2lopes.presentation.TwoLopesApp
import com.flstudios.a2lopes.presentation.UpdateChecker
import com.flstudios.a2lopes.presentation.corrections.CorrectionViewModel
import com.flstudios.a2lopes.presentation.flavors.FlavorsViewModel
import com.flstudios.a2lopes.presentation.history.HistoryViewModel
import com.flstudios.a2lopes.presentation.production.ProductionViewModel
import com.flstudios.a2lopes.presentation.sales.SalesViewModel
import com.flstudios.a2lopes.presentation.settings.SettingsViewModel
import com.flstudios.a2lopes.presentation.stock.StockViewModel
import com.flstudios.a2lopes.ui.theme.BackgroundDark
import com.flstudios.a2lopes.ui.theme.BackgroundLight
import com.flstudios.a2lopes.ui.theme._2LopesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        hideSystemNavigationBar()

        val container = (application as TwoLopesApplication).container
        val viewModel = ViewModelProvider(this, FlavorsViewModel.Factory(container.flavorRepository))[
            FlavorsViewModel::class.java,
        ]
        val production = ViewModelProvider(this, ProductionViewModel.Factory(container.flavorRepository, container.productionRepository))[
            ProductionViewModel::class.java,
        ]
        val stock = ViewModelProvider(this, StockViewModel.Factory(container.stockRepository, container.settingsRepository))[StockViewModel::class.java]
        val settings = ViewModelProvider(
            this,
            SettingsViewModel.Factory(container.settingsRepository, container.appearanceRepository)
        )[SettingsViewModel::class.java]
        val sales = ViewModelProvider(this, SalesViewModel.Factory(container.flavorRepository, container.stockRepository, container.saleRepository))[
            SalesViewModel::class.java,
        ]
        val history = ViewModelProvider(this, HistoryViewModel.Factory(container.historyRepository))[HistoryViewModel::class.java]
        val corrections = ViewModelProvider(this, CorrectionViewModel.Factory(container.correctionRepository))[CorrectionViewModel::class.java]
        val backup = ViewModelProvider(this, com.flstudios.a2lopes.presentation.backup.BackupViewModel.Factory(container.backupRepository))[com.flstudios.a2lopes.presentation.backup.BackupViewModel::class.java]
        setContent {
            val appearance by container.appearanceRepository.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (appearance.themeMode) {
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
                AppThemeMode.SYSTEM -> systemDark
            }

            SideEffect {
                val barStyle = SystemBarStyle.auto(
                    lightScrim = Color.TRANSPARENT,
                    darkScrim = Color.TRANSPARENT,
                    detectDarkMode = { isDarkTheme }
                )
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                window.decorView.setBackgroundColor(
                    (if (isDarkTheme) BackgroundDark else BackgroundLight).toArgb()
                )
                hideSystemNavigationBar()
            }

            val snackbarHostState = remember { SnackbarHostState() }
            _2LopesTheme(
                darkTheme = isDarkTheme,
                fontScale = appearance.fontScale.multiplier
            ) {
                UpdateChecker(this@MainActivity, snackbarHostState)
                TwoLopesApp(
                    flavors = viewModel,
                    production = production,
                    stock = stock,
                    sales = sales,
                    history = history,
                    corrections = corrections,
                    backup = backup,
                    settings = settings,
                    snackbarHostState = snackbarHostState,
                    darkTheme = isDarkTheme,
                    onRestored = {
                        // Discard drafts, detail caches and uncertain operation keys from the replaced dataset.
                        viewModelStore.clear()
                        recreate()
                        android.widget.Toast.makeText(this, "Backup restaurado com sucesso.", android.widget.Toast.LENGTH_LONG).show()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemNavigationBar()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemNavigationBar()
    }

    private fun hideSystemNavigationBar() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.navigationBars())
    }
}
