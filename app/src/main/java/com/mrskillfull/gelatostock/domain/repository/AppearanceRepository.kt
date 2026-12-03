package com.mrskillfull.gelatostock.domain.repository

import com.mrskillfull.gelatostock.domain.model.AppFontScale
import com.mrskillfull.gelatostock.domain.model.AppThemeMode
import com.mrskillfull.gelatostock.domain.model.AppearanceSettings
import kotlinx.coroutines.flow.StateFlow

interface AppearanceRepository {
    val settings: StateFlow<AppearanceSettings>
    fun setThemeMode(mode: AppThemeMode)
    fun setFontScale(scale: AppFontScale)
}
