package com.mrskillfull.gelatostock.presentation.settings

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mrskillfull.gelatostock.domain.model.AppFontScale
import com.mrskillfull.gelatostock.domain.model.AppThemeMode
import com.mrskillfull.gelatostock.domain.model.AppearanceSettings
import com.mrskillfull.gelatostock.domain.repository.AppearanceRepository
import com.mrskillfull.gelatostock.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsViewModelTest {
    @Test
    fun selectingThemeAndFontScaleUpdatesStateAndRepository() {
        val settingsRepo = object : SettingsRepository {
            private val flow = MutableStateFlow(10L)
            override fun observeLowStockThreshold(): Flow<Long> = flow
            override suspend fun setLowStockThreshold(value: Long) { flow.value = value }
        }
        val appearanceRepo = object : AppearanceRepository {
            private val flow = MutableStateFlow(AppearanceSettings())
            override val settings = flow.asStateFlow()
            override fun setThemeMode(mode: AppThemeMode) {
                flow.value = flow.value.copy(themeMode = mode)
            }
            override fun setFontScale(scale: AppFontScale) {
                flow.value = flow.value.copy(fontScale = scale)
            }
        }

        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val store = ViewModelStore()
        try {
            instrumentation.runOnMainSync {
                val vm = ViewModelProvider(
                    store,
                    SettingsViewModel.Factory(settingsRepo, appearanceRepo)
                )[SettingsViewModel::class.java]

                assertEquals(AppThemeMode.LIGHT, vm.state.value.themeMode)
                assertEquals(AppFontScale.NORMAL, vm.state.value.fontScale)

                vm.selectThemeMode(AppThemeMode.DARK)
                vm.selectFontScale(AppFontScale.LARGE)

                assertEquals(AppThemeMode.DARK, vm.state.value.themeMode)
                assertEquals(AppFontScale.LARGE, vm.state.value.fontScale)
                assertEquals(AppThemeMode.DARK, appearanceRepo.settings.value.themeMode)
                assertEquals(AppFontScale.LARGE, appearanceRepo.settings.value.fontScale)
            }
        } finally {
            instrumentation.runOnMainSync { store.clear() }
        }
    }
}
