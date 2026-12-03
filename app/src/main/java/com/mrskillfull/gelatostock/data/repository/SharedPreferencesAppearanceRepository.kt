package com.mrskillfull.gelatostock.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.mrskillfull.gelatostock.domain.model.AppFontScale
import com.mrskillfull.gelatostock.domain.model.AppThemeMode
import com.mrskillfull.gelatostock.domain.model.AppearanceSettings
import com.mrskillfull.gelatostock.domain.repository.AppearanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedPreferencesAppearanceRepository(
    private val preferences: SharedPreferences
) : AppearanceRepository {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    private val mutableSettings = MutableStateFlow(read())
    override val settings: StateFlow<AppearanceSettings> = mutableSettings.asStateFlow()

    override fun setThemeMode(mode: AppThemeMode) {
        preferences.edit { putString(KEY_THEME_MODE, mode.key) }
        mutableSettings.value = mutableSettings.value.copy(themeMode = mode)
    }

    override fun setFontScale(scale: AppFontScale) {
        preferences.edit { putString(KEY_FONT_SCALE, scale.key) }
        mutableSettings.value = mutableSettings.value.copy(fontScale = scale)
    }

    private fun read(): AppearanceSettings = AppearanceSettings(
        themeMode = AppThemeMode.fromKey(preferences.getString(KEY_THEME_MODE, null)),
        fontScale = AppFontScale.fromKey(preferences.getString(KEY_FONT_SCALE, null)),
    )

    companion object {
        const val PREFS_NAME = "gelatostock_appearance"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_FONT_SCALE = "font_scale"
    }
}
