package com.flstudios.a2lopes.domain.repository

import com.flstudios.a2lopes.domain.model.AppFontScale
import com.flstudios.a2lopes.domain.model.AppThemeMode
import com.flstudios.a2lopes.domain.model.AppearanceSettings
import kotlinx.coroutines.flow.StateFlow

interface AppearanceRepository {
    val settings: StateFlow<AppearanceSettings>
    fun setThemeMode(mode: AppThemeMode)
    fun setFontScale(scale: AppFontScale)
}
